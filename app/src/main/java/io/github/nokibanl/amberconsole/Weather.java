package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;

/**
 * Weather from open-meteo.com, which needs no account.
 * The user types a place, so the app never asks for the location of the phone.
 */
final class Weather {
    /** The most bytes to read. A normal answer is about 1000. */
    private static final int LIMIT = 100_000;
    /** More days than this never fit in a widget. */
    private static final int MOST_DAYS = 7;
    /** After three hours the widgets show that the weather is old. */
    private static final long STALE = 3 * 60 * 60 * 1000L;

    static final class Day {
        long date;
        /** Weather code, highest temperature and chance of rain in percent. */
        int code, high, rain;
    }

    String place;
    long updated;
    int temperature, code;
    boolean daylight;
    Day[] days;

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("weather", Context.MODE_PRIVATE);
    }

    /** The name of the chosen place, or null. */
    static String place(Context context) {
        return store(context).getString("place", null);
    }

    /** The last known weather, or null when there is none yet. */
    static Weather last(Context context) {
        SharedPreferences store = store(context);
        String json = store.getString("json", null);
        if (json == null) return null;
        try {
            return parse(json, store.getString("place", ""), store.getLong("updated", 0));
        } catch (JSONException e) {
            return null;
        }
    }

    boolean stale() {
        return System.currentTimeMillis() - updated > STALE;
    }

    /** Reads the answer of Open-Meteo. Anything unexpected gives a JSONException, never half a result. */
    static Weather parse(String json, String place, long updated) throws JSONException {
        JSONObject root = new JSONObject(json), now = root.getJSONObject("current"), daily = root.getJSONObject("daily");
        Weather weather = new Weather();
        weather.place = place;
        weather.updated = updated;
        weather.temperature = (int) Math.round(now.getDouble("temperature_2m"));
        weather.code = now.getInt("weather_code");
        weather.daylight = now.getInt("is_day") == 1;
        JSONArray time = daily.getJSONArray("time"), codes = daily.getJSONArray("weather_code");
        JSONArray high = daily.getJSONArray("temperature_2m_max"), rain = daily.getJSONArray("precipitation_probability_max");
        weather.days = new Day[Math.min(MOST_DAYS, time.length())];
        for (int i = 0; i < weather.days.length; i++) {
            Day day = weather.days[i] = new Day();
            // Noon, so that a shift of a few hours never lands on another day
            day.date = (time.getLong(i) + 12 * 3600) * 1000;
            day.code = codes.optInt(i);
            day.high = (int) Math.round(high.optDouble(i, 0));
            day.rain = Math.max(0, Math.min(100, rain.optInt(i)));
        }
        return weather;
    }

    /**
     * Looks up a place, gets its weather and remembers both. Returns false when the place does not exist.
     * Nothing changes until everything has worked, so a lost connection keeps the old place and its weather.
     * Call this off the main thread.
     */
    static synchronized boolean choose(Context context, String name) throws IOException, JSONException {
        String language = Locale.getDefault().getLanguage();
        JSONArray results = new JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?count=1&language="
                + language + "&name=" + URLEncoder.encode(name, "UTF-8"))).optJSONArray("results");
        if (results == null || results.length() == 0) return false;
        JSONObject found = results.getJSONObject(0);
        // Two decimals is about a kilometre: enough for the weather, and it does not point to a house
        String latitude = String.format(Locale.ROOT, "%.2f", found.getDouble("latitude"));
        String longitude = String.format(Locale.ROOT, "%.2f", found.getDouble("longitude"));
        String json = forecast(latitude, longitude);
        store(context).edit()
                .putString("place", found.getString("name"))
                .putString("latitude", latitude)
                .putString("longitude", longitude)
                .putString("json", json)
                .putLong("updated", System.currentTimeMillis())
                .commit();
        return true;
    }

    /**
     * Gets new weather for the chosen place. Synchronized with choose(), because otherwise
     * a slow answer for the old place could end up under the name of the new one.
     * Call this off the main thread.
     */
    static synchronized void refresh(Context context) throws IOException, JSONException {
        SharedPreferences store = store(context);
        String latitude = store.getString("latitude", null);
        if (latitude == null) return;
        String json = forecast(latitude, store.getString("longitude", ""));
        store.edit().putString("json", json).putLong("updated", System.currentTimeMillis()).commit();
    }

    private static String forecast(String latitude, String longitude) throws IOException, JSONException {
        String json = get("https://api.open-meteo.com/v1/forecast?timezone=auto&timeformat=unixtime&forecast_days=5"
                + "&current=temperature_2m,weather_code,is_day"
                + "&daily=weather_code,temperature_2m_max,precipitation_probability_max"
                + "&latitude=" + latitude + "&longitude=" + longitude);
        parse(json, "", 0); // Never keep an answer that cannot be read
        return json;
    }

    /** Gets a text over HTTPS. The size is limited, because a server is never fully trusted. */
    private static String get(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        // Both services answer directly. A redirect would send the place somewhere else.
        connection.setInstanceFollowRedirects(false);
        try {
            if (connection.getResponseCode() != 200) throw new IOException("HTTP " + connection.getResponseCode());
            ByteArrayOutputStream all = new ByteArrayOutputStream();
            byte[] part = new byte[4096];
            try (InputStream in = connection.getInputStream()) {
                for (int read; (read = in.read(part)) > 0; ) {
                    all.write(part, 0, read);
                    if (all.size() > LIMIT) throw new IOException("The answer is too large");
                }
            }
            return all.toString("UTF-8");
        } finally {
            connection.disconnect();
        }
    }

    // Codes of the World Meteorological Organization, as used by Open-Meteo
    static String glyph(int code, boolean daylight) {
        if (code == 0) return daylight ? Glyphs.SUN : Glyphs.NIGHT;
        if (code <= 2) return daylight ? Glyphs.PARTLY : Glyphs.CLOUD;
        if (code == 3) return Glyphs.CLOUD;
        if (code == 45 || code == 48) return Glyphs.FOG;
        if (code >= 95) return Glyphs.STORM;
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return Glyphs.SNOW;
        return Glyphs.RAIN;
    }

    static int name(int code) {
        if (code == 0) return R.string.weather_clear;
        if (code <= 2) return R.string.weather_partly;
        if (code == 3) return R.string.weather_cloudy;
        if (code == 45 || code == 48) return R.string.weather_fog;
        if (code >= 95) return R.string.weather_storm;
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return R.string.weather_snow;
        return R.string.weather_rain;
    }
}
