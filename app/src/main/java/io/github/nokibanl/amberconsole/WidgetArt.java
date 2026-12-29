package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.format.DateFormat;
import android.text.format.DateUtils;

import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Draws the widgets. Android ignores fonts of the app in widget layouts,
 * so everything except the running clock is drawn as an image with a description for TalkBack.
 */
final class WidgetArt {
    /** The kinds of widget, in the same order as ConsoleWidget.ALL. */
    static final int CLOCK = 0, SMALL_CLOCK = 1, BATTERY = 2, AGENDA = 3, WEATHER = 4, SHORTCUTS = 5, BAR = 6;
    private static final float GAP = Console.GAP;
    private static final int MOST_PIXELS = 2_000_000;

    final Bitmap bitmap;
    /** What TalkBack reads instead of the image. */
    String description = "";
    /** The widget needs something from the user, so a tap must open the app. */
    boolean needsApp;

    private final Context context;
    private final Console c;
    private final float w, h, scale;

    WidgetArt(Context context, int kind, float width, float height) {
        this.context = context;
        w = width;
        h = height;
        // People who choose larger text get it, up to what still fits in a block
        scale = Math.min(1.3f, Math.max(1, context.getResources().getConfiguration().fontScale));
        float density = context.getResources().getDisplayMetrics().density;
        // All widgets of one update must fit in a limited amount of memory
        density = Math.min(density, (float) Math.sqrt(MOST_PIXELS / (w * h)));
        bitmap = Bitmap.createBitmap(Math.max(1, Math.round(w * density)), Math.max(1, Math.round(h * density)), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(density, density);
        c = new Console(context, canvas);
        switch (kind) {
            case CLOCK: clock(); break;
            case SMALL_CLOCK: c.block(0, 0, w, h, SURFACE, round(), 6, 6, round()); break;
            case BATTERY: battery(); break;
            case AGENDA: agenda(); break;
            case WEATHER: weather(); break;
            case SHORTCUTS: shortcuts(); break;
            default: bar();
        }
    }

    /** The large corner. It follows the height, so low widgets keep their shape. */
    private float round() {
        return Math.min(30, h * 0.36f);
    }

    /** Width of the two blocks next to the clock. The clock itself keeps the rest. */
    static float side(float width) {
        return Math.min(180, width * 0.34f);
    }

    /** The surface behind the clock, with the weather and the battery beside it. */
    private void clock() {
        float side = side(w), x = w - side, half = (h - GAP) / 2, r = Math.min(24, half * 0.4f);
        c.block(0, 0, w - side - GAP, h, SURFACE, round(), 6, 6, round());
        c.block(x, 0, side, half, BLOCK, 6, r, 6, 6);
        c.block(x, half + GAP, side, half, ACTIVE, 6, 6, r, 6);
        float icon = Math.min(30, half * 0.5f), size = Math.min(28 * scale, half * 0.5f), room = side - icon - 26;
        Weather weather = Weather.last(context);
        boolean known = weather != null && !weather.stale();
        c.glyph(known ? Weather.glyph(weather.code, weather.daylight) : Weather.place(context) == null ? Glyphs.PLACE : Glyphs.OFFLINE,
                x + 12 + icon / 2, half / 2, icon, ON_BLOCK);
        c.text(known ? weather.temperature + "°" : "–", w - 10, half / 2, size, ON_BLOCK, Paint.Align.RIGHT, room);
        int level = Battery.level(context);
        c.glyph(Battery.charging(context) ? Glyphs.CHARGING : Glyphs.BATTERY, x + 12 + icon / 2, half * 1.5f + GAP, icon, ON_BLOCK);
        c.text(level + "%", w - 10, half * 1.5f + GAP, size, ON_BLOCK, Paint.Align.RIGHT, room);
        description = (known ? context.getString(R.string.say_weather, weather.temperature, context.getString(Weather.name(weather.code))) + ". " : "")
                + context.getString(R.string.say_battery, level);
    }

    private void battery() {
        float left = (w - GAP) / 2, r = round();
        int level = Battery.level(context);
        c.block(0, 0, left, h, FRAME, r, 4, 4, r);
        c.block(left + GAP, 0, left, h, ACTIVE, 4, r, r, 4);
        c.glyph(Battery.charging(context) ? Glyphs.CHARGING : Glyphs.BATTERY, left / 2, h / 2, Math.min(left, h) * 0.45f, ON_BLOCK);
        c.text(level + "%", left * 1.5f + GAP, h / 2, Math.min(h * 0.4f, 30 * scale), ON_BLOCK, Paint.Align.CENTER, left - 12);
        description = context.getString(R.string.say_battery, level);
    }

    /** As many appointments as fit. Those of today show their time, later ones their day. */
    private void agenda() {
        if (!Agenda.allowed(context)) {
            needsApp = true;
            message(Glyphs.LOCK, BLOCK, R.string.access_title, context.getString(R.string.access_text));
            return;
        }
        boolean title = h >= 120;
        float head = title ? 26 * scale : 0, row = 38 * Math.min(scale, 1.15f) + 10, top = title ? 16 : 10;
        int rows = Math.max(1, (int) ((h - top - head - 4) / row));
        List<Agenda.Event> events = Agenda.next(context, rows);
        if (events.isEmpty()) {
            message(Glyphs.FREE, AUX, R.string.free_title, context.getString(R.string.free_text));
            return;
        }
        c.block(0, 0, w, h, SURFACE, round(), 6, 6, round());
        Locale locale = Locale.getDefault();
        if (title) c.text(context.getString(R.string.agenda).toUpperCase(locale), 26, top + head / 2, 20 * scale, ACTIVE, Paint.Align.LEFT, w - 46);
        int[] colors = {BLOCK, FRAME, AUX, DEEP};
        StringBuilder say = new StringBuilder(context.getString(R.string.agenda));
        float box = row - 10, y = title ? top + head + 8 : (h - Math.min(rows, events.size()) * row + 10) / 2, label = Math.min(82 * scale, w * 0.36f);
        for (int i = 0; i < events.size(); i++) {
            Agenda.Event event = events.get(i);
            Date start = new Date(event.start);
            String day = DateFormat.format("EEE", start).toString();
            String time = event.allDay ? context.getString(R.string.all_day) : DateFormat.getTimeFormat(context).format(start);
            boolean today = DateUtils.isToday(event.start) || event.start < System.currentTimeMillis();
            String name = event.title == null || event.title.isEmpty() ? context.getString(R.string.no_title) : event.title;
            c.block(20, y, label, box, colors[i % colors.length], box / 2, 4, 4, box / 2);
            c.text(today ? time : day.toUpperCase(locale), 20 + label / 2 + 2, y + box / 2, 18 * scale, ON_BLOCK, Paint.Align.CENTER, label - 14);
            c.segment(20 + label + GAP, y + box - 2, w - 40 - label - GAP, 2, DEEP);
            c.text(today || event.allDay ? name : time + "  " + name, 20 + label + 16, y + box / 2, 18 * scale, TEXT, Paint.Align.LEFT, w - 56 - label);
            say.append(". ").append(today ? "" : day + " ").append(time).append(", ").append(name);
            y += row;
        }
        description = say.toString();
    }

    /** The weather now, and next to it the coming days when there is room. */
    private void weather() {
        if (Weather.place(context) == null) {
            needsApp = true;
            message(Glyphs.PLACE, BLOCK, R.string.place_title, context.getString(R.string.place_text));
            return;
        }
        Weather weather = Weather.last(context);
        if (weather == null) {
            message(Glyphs.SYNC, DEEP, R.string.loading_title, context.getString(R.string.loading_text));
            return;
        }
        boolean stale = weather.stale(), list = w >= 220 && h >= 90;
        float left = list ? Math.min(130, w * 0.36f) : w, r = round(), icon = Math.min(48, h * 0.24f);
        c.block(0, 0, left, h, stale ? WARNING : BLOCK, r, list ? 4 : r, list ? 4 : r, r);
        String name = context.getString(Weather.name(weather.code));
        if (h >= 120) {
            c.glyph(stale ? Glyphs.OFFLINE : Weather.glyph(weather.code, weather.daylight), left / 2, h * 0.26f, icon, ON_BLOCK);
            c.text(weather.temperature + "°", left / 2, h * 0.56f, Math.min(46 * scale, h * 0.24f), ON_BLOCK, Paint.Align.CENTER, left - 12);
            // Old weather shows its time, so nobody takes it for the current weather
            String under = stale ? DateFormat.getTimeFormat(context).format(new Date(weather.updated)) : name.toUpperCase(Locale.getDefault());
            c.text(under, left / 2, h * 0.8f, 16 * scale, ON_BLOCK, Paint.Align.CENTER, left - 16);
        } else {
            c.glyph(stale ? Glyphs.OFFLINE : Weather.glyph(weather.code, weather.daylight), left * 0.32f, h / 2, Math.min(h * 0.45f, left * 0.3f), ON_BLOCK);
            c.text(weather.temperature + "°", left * 0.7f, h / 2, Math.min(h * 0.4f, 30 * scale), ON_BLOCK, Paint.Align.CENTER, left * 0.45f);
        }
        StringBuilder say = new StringBuilder(weather.place).append(": ").append(context.getString(R.string.say_weather, weather.temperature, name));
        if (stale) say.append(". ").append(context.getString(R.string.say_old, DateFormat.getTimeFormat(context).format(new Date(weather.updated))));
        if (list) {
            float x = left + GAP, right = w - 18;
            c.block(x, 0, w - x, h, SURFACE, 6, r, r, 6);
            float row = 34 * scale;
            int rows = Math.min(weather.days.length - 1, Math.max(1, (int) ((h - 16) / row)));
            float step = (h - 16) / rows, number = 28 * scale;
            for (int i = 0; i < rows; i++) {
                Weather.Day day = weather.days[i + 1];
                float middle = 8 + step * (i + 0.5f), size = 18 * scale;
                String label = DateFormat.format("EEE", day.date).toString();
                c.text(label.replace(".", "").toUpperCase(Locale.getDefault()), x + 16, middle, size, TEXT, Paint.Align.LEFT, 40 * scale);
                c.glyph(Weather.glyph(day.code, true), x + 32 + 34 * scale, middle, 24, ACTIVE);
                c.text(day.high + "°", right, middle, size, TEXT, Paint.Align.RIGHT, number);
                float from = x + 50 + 34 * scale, to = right - number - 6;
                // The bar is the chance of rain, with the number beside it
                if (day.rain >= 0 && to - from > 64) {
                    c.text(day.rain + "%", to, middle, 15 * scale, TEXT, Paint.Align.RIGHT, number);
                    to -= number + 4;
                    c.block(from, middle - 5, to - from, 10, DEEP, 5, 5, 5, 5);
                    if (day.rain > 0) c.block(from, middle - 5, Math.max(10, (to - from) * day.rain / 100f), 10, FRAME, 5, 5, 5, 5);
                }
                say.append(". ").append(DateFormat.format("EEEE", day.date)).append(": ")
                        .append(day.rain < 0 ? context.getString(R.string.say_weather, day.high, context.getString(Weather.name(day.code)))
                                : context.getString(R.string.say_day, day.high, context.getString(Weather.name(day.code)), day.rain));
            }
        }
        description = say.toString();
    }

    /** Four buttons. The layout lays four zones over them that can be tapped. */
    private void shortcuts() {
        String[] glyphs = {Glyphs.CALL, Glyphs.CAMERA, Glyphs.TORCH, Glyphs.HOME};
        int[] colors = {BLOCK, FRAME, ACTIVE, AUX};
        float part = (w - 3 * GAP) / 4, r = round();
        for (int i = 0; i < 4; i++) {
            float x = i * (part + GAP);
            c.block(x, 0, part, h, colors[i], i == 0 ? r : 4, i == 3 ? r : 4, i == 3 ? r : 4, i == 0 ? r : 4);
            c.glyph(glyphs[i], x + part / 2, h / 2, Math.min(36, Math.min(part, h) * 0.5f), ON_BLOCK);
        }
    }

    /** Decoration only, except that it names Red Alert while that is on. */
    private void bar() {
        float column = Math.min(90, w * 0.2f), thick = Math.min(30, h * 0.4f), thin = thick * 0.45f;
        float end = column + (w - column) * 0.32f, y = thick + 8;
        c.elbowUp(h, column, 0, thick, end, Math.min(48, h * 0.62f), Math.min(20, h * 0.26f), FRAME);
        c.bar(end + GAP, 0, w - end - GAP, thick, new float[] {60, 230, 200}, new int[] {DEEP, FRAME, BLOCK}, true);
        float from = column + Math.min(20, h * 0.26f) + 8;
        if (y + thin <= h) c.bar(from, y, w - from, thin, new float[] {180, 40, 280, 172}, new int[] {DEEP, ACTIVE, AUX, DEEP}, true);
        float left = h - y - thin;
        if (Look.alert(context) && left >= 14) {
            description = context.getString(R.string.red_alert);
            c.text(description.toUpperCase(Locale.getDefault()), w, h - left / 2, Math.min(24, left * 0.9f), ACTIVE, Paint.Align.RIGHT, w - from);
        }
    }

    /** Shown when there is nothing to show yet, so that a widget is never empty without a reason. */
    private void message(String glyph, int color, int title, String text) {
        float left = Math.min(64, w * 0.25f), r = round();
        c.block(0, 0, left, h, color, r, 4, 4, r);
        c.block(left + GAP, 0, w - left - GAP, h, SURFACE, 6, 6, 6, 6);
        c.glyph(glyph, left / 2, h / 2, left * 0.5f, ON_BLOCK);
        String head = context.getString(title);
        float x = left + GAP + 14, room = w - x - 12;
        boolean two = h >= 60;
        c.text(head.toUpperCase(Locale.getDefault()), x, h / 2 - (two ? 13 * scale : 0), 19 * scale, ACTIVE, Paint.Align.LEFT, room);
        if (two) c.text(text, x, h / 2 + 13 * scale, 16 * scale, TEXT, Paint.Align.LEFT, room);
        description = head + ". " + text;
    }
}
