package io.github.nokibanl.amberconsole;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Turns the forecast of MET Norway, a long list of moments, into the weather now and one line for each day. */
final class Forecast {
    /** Later days are not in the widgets. */
    private static final int MOST_DAYS = 5;
    private static final long HOUR = 3_600_000;

    private Forecast() {}

    /** Reads the answer. Anything unexpected gives a JSONException, never half a result. */
    static Weather parse(String json, long now, TimeZone zone) throws JSONException {
        JSONArray moments = new JSONObject(json).getJSONObject("properties").getJSONArray("timeseries");
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        Weather weather = new Weather();
        List<Weather.Day> days = new ArrayList<>();
        Weather.Day day = null;
        String nowSymbol = null;
        double high = 0;
        long nearest = 0;
        for (int i = 0; i < moments.length(); i++) {
            JSONObject moment = moments.getJSONObject(i), data = moment.getJSONObject("data");
            long time = time(format, moment.getString("time"));
            double temperature = data.getJSONObject("instant").getJSONObject("details").getDouble("air_temperature");
            JSONObject hour = data.optJSONObject("next_1_hours"), six = data.optJSONObject("next_6_hours"), next = hour != null ? hour : six;
            // The last moment that has already begun is now. Without one, it is the first of the list.
            if (i == 0 || time <= now) {
                weather.temperature = (int) Math.round(temperature);
                if (symbol(next) != null) nowSymbol = symbol(next);
            }
            if (time < now - HOUR) continue;
            long noon = noon(time, zone);
            if (day == null || day.date != noon) {
                if (days.size() == MOST_DAYS) break;
                day = new Weather.Day();
                day.date = noon;
                day.rain = -1;
                day.code = 3;
                days.add(day);
                high = Double.NEGATIVE_INFINITY;
                nearest = Long.MAX_VALUE;
            }
            high = Math.max(high, temperature);
            day.high = (int) Math.round(high);
            if (next != null) day.rain = Math.max(day.rain, chance(next));
            // The weather around noon stands for the whole day
            String symbol = symbol(six != null ? six : hour);
            if (symbol != null && Math.abs(time - noon) < nearest) {
                nearest = Math.abs(time - noon);
                day.code = code(symbol);
            }
        }
        if (days.isEmpty() || nowSymbol == null) throw new JSONException("No forecast for now");
        weather.code = code(nowSymbol);
        weather.daylight = !nowSymbol.endsWith("_night");
        weather.days = days.toArray(new Weather.Day[0]);
        return weather;
    }

    private static long time(SimpleDateFormat format, String text) throws JSONException {
        try {
            return format.parse(text).getTime();
        } catch (ParseException e) {
            throw new JSONException("Not a time: " + text);
        }
    }

    /** Noon of the same day, so that a day keeps its name when a clock shifts a few hours. */
    private static long noon(long time, TimeZone zone) {
        Calendar calendar = Calendar.getInstance(zone, Locale.ROOT);
        calendar.setTimeInMillis(time);
        calendar.set(Calendar.HOUR_OF_DAY, 12);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private static String symbol(JSONObject period) {
        JSONObject summary = period == null ? null : period.optJSONObject("summary");
        String symbol = summary == null ? "" : summary.optString("symbol_code", "");
        return symbol.isEmpty() ? null : symbol;
    }

    /** The chance of rain in percent. MET Norway does not give it everywhere, and then this is -1. */
    private static int chance(JSONObject period) {
        JSONObject details = period.optJSONObject("details");
        double chance = details == null ? Double.NaN : details.optDouble("probability_of_precipitation");
        return Double.isNaN(chance) ? -1 : (int) Math.round(Math.max(0, Math.min(100, chance)));
    }

    /** From a name such as "lightrainshowers_day" to the code that Weather uses. */
    static int code(String symbol) {
        if (symbol.contains("thunder")) return 95;
        if (symbol.contains("snow") || symbol.contains("sleet")) return 71;
        if (symbol.contains("rain")) return 61;
        if (symbol.startsWith("clearsky")) return 0;
        if (symbol.startsWith("fair")) return 1;
        if (symbol.startsWith("partlycloudy")) return 2;
        if (symbol.startsWith("fog")) return 45;
        return 3;
    }
}
