package io.github.nokibanl.amberconsole;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.json.JSONException;
import org.junit.Test;

import java.util.Random;
import java.util.TimeZone;

public class ForecastTest {
    private static final TimeZone ZONE = TimeZone.getTimeZone("Europe/Amsterdam");
    /** 30 December 2026, 09:40 in Amsterdam. */
    private static final long NOW = 1_798_620_000_000L;

    private static String moment(String time, double temperature, String periods) {
        return "{\"time\":\"" + time + "\",\"data\":{\"instant\":{\"details\":{\"air_temperature\":" + temperature + "}}" + periods + "}}";
    }

    private static String period(int hours, String symbol, String chance) {
        return ",\"next_" + hours + "_hours\":{\"summary\":{\"symbol_code\":\"" + symbol + "\"},\"details\":{\"precipitation_amount\":1.2" + chance + "}}";
    }

    private static String answer(String... moments) {
        return "{\"type\":\"Feature\",\"properties\":{\"meta\":{},\"timeseries\":[" + String.join(",", moments) + "]}}";
    }

    private static final String NORMAL = answer(
            moment("2026-12-30T07:00:00Z", 3.1, period(1, "clearsky_night", "")),
            moment("2026-12-30T08:00:00Z", 4.6, period(1, "lightrain", ",\"probability_of_precipitation\":60.4") + period(6, "rain", "")),
            moment("2026-12-30T11:00:00Z", 7.4, period(1, "cloudy", ",\"probability_of_precipitation\":20") + period(6, "heavyrain", "")),
            // 00:00 in Amsterdam, so this is already the next day
            moment("2026-12-30T23:00:00Z", 9.0, period(6, "fog", "")),
            moment("2026-12-31T12:00:00Z", -2.6, period(6, "lightsnowshowers_day", ",\"probability_of_precipitation\":130")),
            moment("2027-01-01T12:00:00Z", 1, period(6, "partlycloudy_day", "")),
            moment("2027-01-02T12:00:00Z", 1, ""));

    @Test
    public void readsNowAndTheDays() throws JSONException {
        Weather weather = Forecast.parse(NORMAL, NOW, ZONE);
        assertEquals(5, weather.temperature);
        assertEquals(61, weather.code);
        assertTrue(weather.daylight);
        assertEquals(4, weather.days.length);
        assertEquals(7, weather.days[0].high);
        assertEquals(60, weather.days[0].rain);
        assertEquals(61, weather.days[0].code);
        assertEquals("the day changes at midnight of the place", 9, weather.days[1].high);
        assertEquals("the weather of noon counts", 71, weather.days[1].code);
        assertEquals("never more than 100 percent", 100, weather.days[1].rain);
        assertEquals("no chance given", -1, weather.days[2].rain);
        assertEquals(2, weather.days[2].code);
    }

    @Test
    public void knowsNightAndEverySymbol() throws JSONException {
        assertFalse(Forecast.parse(answer(moment("2026-12-30T08:00:00Z", 1, period(1, "clearsky_night", ""))), NOW, ZONE).daylight);
        String[] symbols = {"clearsky_day", "fair_night", "partlycloudy_day", "cloudy", "fog", "lightrainshowers_day", "heavysleet", "snow", "rainandthunder"};
        int[] codes = {0, 1, 2, 3, 45, 61, 71, 71, 95};
        for (int i = 0; i < symbols.length; i++) assertEquals(symbols[i], codes[i], Forecast.code(symbols[i]));
    }

    @Test
    public void whatIsKeptReadsBackTheSame() throws JSONException {
        String report = Forecast.parse(NORMAL, NOW, ZONE).write();
        assertEquals(report, Weather.read(report).write());
        assertTrue(report.length() < 1000);
    }

    @Test
    public void refusesAnEmptyForecast() {
        for (String wrong : new String[] {"", "{}", answer(), answer(moment("yesterday", 1, "")), answer(moment("2026-12-30T08:00:00Z", 1, ""))}) {
            try {
                Forecast.parse(wrong, NOW, ZONE);
                fail("accepted " + wrong);
            } catch (JSONException e) {
                // As it should be
            }
        }
    }

    /** A damaged answer may only give a JSONException, because that is the one the app expects. */
    @Test
    public void damagedAnswersNeverCrash() {
        Random random = new Random(7);
        String letters = "0123456789{}[]:,\"-.enultrafsZT";
        for (int i = 0; i < 40_000; i++) {
            StringBuilder text = new StringBuilder(NORMAL);
            for (int change = random.nextInt(5); change >= 0; change--) {
                int at = random.nextInt(text.length());
                char letter = letters.charAt(random.nextInt(letters.length()));
                if (random.nextInt(3) == 0) text.deleteCharAt(at);
                else if (random.nextBoolean()) text.insert(at, letter);
                else text.setCharAt(at, letter);
            }
            try {
                Forecast.parse(text.toString(), NOW, ZONE).write();
            } catch (JSONException e) {
                // Refused, and the old weather stays
            }
        }
    }
}
