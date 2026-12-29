package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Address;
import android.location.Geocoder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Weather from MET Norway (api.met.no), which allows paid apps and needs no account.
 * The user types a place, so the app never asks for the location of the phone.
 *
 * The rules of MET Norway: say which app this is, use at most four decimals, and never ask again before the time in "Expires".
 */
final class Weather {
    /** The most bytes to read. A normal answer is about 100,000. */
    private static final int LIMIT = 1_000_000;
    /** After three hours the widgets show that the weather is old. */
    private static final long STALE = 3 * 60 * 60 * 1000L;
    private static final String FORECAST = "https://api.met.no/weatherapi/locationforecast/2.0/complete";
    private static final String PROJECT = "github.com/NoKiBaNL/lcars-samsung-1701-e";

    static final class Day {
        long date;
        /** Weather code, highest temperature and chance of rain in percent, or -1 when the chance is not known. */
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
        String report = store.getString("report", null);
        if (report == null) return null;
        try {
            Weather weather = read(report);
            weather.place = store.getString("place", "");
            weather.updated = store.getLong("updated", 0);
            return weather;
        } catch (JSONException e) {
            return null;
        }
    }

    boolean stale() {
        return System.currentTimeMillis() - updated > STALE;
    }

    /** The few numbers that the widgets need, because the whole forecast is far too large to keep. */
    String write() throws JSONException {
        JSONArray list = new JSONArray();
        for (Day day : days) list.put(new JSONObject().put("date", day.date).put("code", day.code).put("high", day.high).put("rain", day.rain));
        return new JSONObject().put("temperature", temperature).put("code", code).put("daylight", daylight).put("days", list).toString();
    }

    static Weather read(String report) throws JSONException {
        JSONObject root = new JSONObject(report);
        Weather weather = new Weather();
        weather.temperature = root.getInt("temperature");
        weather.code = root.getInt("code");
        weather.daylight = root.getBoolean("daylight");
        JSONArray list = root.getJSONArray("days");
        weather.days = new Day[list.length()];
        for (int i = 0; i < weather.days.length; i++) {
            JSONObject from = list.getJSONObject(i);
            Day day = weather.days[i] = new Day();
            day.date = from.getLong("date");
            day.code = from.getInt("code");
            day.high = from.getInt("high");
            day.rain = from.getInt("rain");
        }
        return weather;
    }

    /**
     * Looks up a place, gets its weather and remembers both. Returns false when the place does not exist.
     * Nothing changes until everything has worked, so a lost connection keeps the old place and its weather.
     * Call this off the main thread.
     */
    @SuppressWarnings("deprecation") // The newer version of this call only adds a listener, and this already runs beside the screen
    static synchronized boolean choose(Context context, String name) throws IOException, JSONException {
        List<Address> found = new Geocoder(context, Locale.getDefault()).getFromLocationName(name, 1);
        if (found == null || found.isEmpty()) return false;
        Address address = found.get(0);
        // Two decimals is about a kilometre: enough for the weather, and it does not point to a house
        String latitude = String.format(Locale.ROOT, "%.2f", address.getLatitude());
        String longitude = String.format(Locale.ROOT, "%.2f", address.getLongitude());
        String place = address.getLocality() != null ? address.getLocality() : address.getFeatureName() != null ? address.getFeatureName() : name;
        Answer answer = get(context, latitude, longitude, null);
        store(context).edit().clear()
                .putString("place", place)
                .putString("latitude", latitude)
                .putString("longitude", longitude)
                .commit();
        keep(context, answer);
        return true;
    }

    /**
     * Gets new weather for the chosen place, unless MET Norway has said that there is nothing new yet.
     * Synchronized with choose(), because otherwise a slow answer for the old place could end up under the name of the new one.
     * Call this off the main thread.
     */
    static synchronized void refresh(Context context) throws IOException, JSONException {
        SharedPreferences store = store(context);
        String latitude = store.getString("latitude", null);
        if (latitude == null || System.currentTimeMillis() < store.getLong("expires", 0)) return;
        keep(context, get(context, latitude, store.getString("longitude", ""), store.getString("modified", null)));
    }

    /** What came back from MET Norway. */
    private static final class Answer {
        /** Null when nothing has changed since the last time. */
        String report;
        String modified;
        long expires;
    }

    private static void keep(Context context, Answer answer) {
        SharedPreferences.Editor store = store(context).edit().putLong("updated", System.currentTimeMillis()).putLong("expires", answer.expires);
        if (answer.report != null) store.putString("report", answer.report).putString("modified", answer.modified);
        store.commit();
    }

    /** Gets the forecast over HTTPS. The size is limited, because a server is never fully trusted. */
    private static Answer get(Context context, String latitude, String longitude, String modified) throws IOException, JSONException {
        HttpURLConnection connection = (HttpURLConnection) new URL(FORECAST + "?lat=" + latitude + "&lon=" + longitude).openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(10_000);
        // The service answers directly. A redirect would send the place somewhere else.
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("User-Agent", "AmberConsole/" + version(context) + " " + PROJECT);
        if (modified != null) connection.setRequestProperty("If-Modified-Since", modified);
        try {
            int status = connection.getResponseCode();
            Answer answer = new Answer();
            // A clock that is far off must not keep the weather old for days
            answer.expires = Math.min(connection.getHeaderFieldDate("Expires", 0), System.currentTimeMillis() + STALE);
            if (status == 304 && modified != null) return answer;
            // 203 is a normal answer too. It only warns that this version of the service will stop one day.
            if (status != 200 && status != 203) throw new IOException("HTTP " + status);
            ByteArrayOutputStream all = new ByteArrayOutputStream();
            byte[] part = new byte[8192];
            try (InputStream in = connection.getInputStream()) {
                for (int read; (read = in.read(part)) > 0; ) {
                    all.write(part, 0, read);
                    if (all.size() > LIMIT) throw new IOException("The answer is too large");
                }
            }
            answer.modified = connection.getHeaderField("Last-Modified");
            answer.report = Forecast.parse(all.toString("UTF-8"), System.currentTimeMillis(), TimeZone.getDefault()).write();
            return answer;
        } finally {
            connection.disconnect();
        }
    }

    private static String version(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return "0"; // Cannot happen: this app is always there while it runs
        }
    }

    // The codes are those of the World Meteorological Organization. Forecast translates the names of MET Norway to them.
    static String glyph(int code, boolean daylight) {
        if (code == 0) return daylight ? Glyphs.SUN : Glyphs.NIGHT;
        if (code <= 2) return daylight ? Glyphs.PARTLY : Glyphs.CLOUD;
        if (code == 3) return Glyphs.CLOUD;
        if (code == 45) return Glyphs.FOG;
        if (code == 95) return Glyphs.STORM;
        if (code == 71) return Glyphs.SNOW;
        return Glyphs.RAIN;
    }

    static int name(int code) {
        if (code == 0) return R.string.weather_clear;
        if (code <= 2) return R.string.weather_partly;
        if (code == 3) return R.string.weather_cloudy;
        if (code == 45) return R.string.weather_fog;
        if (code == 95) return R.string.weather_storm;
        if (code == 71) return R.string.weather_snow;
        return R.string.weather_rain;
    }
}
