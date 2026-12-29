package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.format.DateFormat;

import java.util.Date;
import java.util.Locale;

/** Draws the screen saver with thin shapes only, to save power. */
final class DreamArt {
    private DreamArt() {}

    /** Draws one image. The minute decides the place on the screen. */
    static void draw(Context context, Canvas canvas, int width, int height, float density, Date now) {
        canvas.drawColor(BACKGROUND);
        canvas.save();
        canvas.scale(density, density);
        long minute = now.getTime() / 60000;
        float w = width / density, h = height / density;
        float room = Math.min(w - 32, 420), total = 230;
        // Walks over the free space in steps that do not repeat for hours
        float x = 16 + (w - 32 - room) * (minute * 7 % 23) / 23f;
        float y = 24 + (h - 48 - total) * (minute * 11 % 29) / 29f;
        canvas.translate(x, y);
        Console c = new Console(context, canvas);
        c.elbowDown(0, 14, 170, 6, room * 0.55f, 34, 28, AUX);
        c.bar(room * 0.55f + 4, 170, room * 0.45f - 4, 6, new float[] {2, 3}, new int[] {DEEP, AUX}, true);
        c.elbowUp(total, 14, 182, 3, room, 34, 28, DEEP);
        Locale locale = Locale.getDefault();
        String time = DateFormat.getTimeFormat(context).format(now);
        float size = Math.min(110, 110 * (room - 40) / Math.max(1, c.textWidth(time, 110)));
        c.text(time, room, 70, size, TEXT, Paint.Align.RIGHT, room);
        String date = DateFormat.format(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), now).toString();
        c.text(date.toUpperCase(locale), room, 142, 20, AUX, Paint.Align.RIGHT, room - 40);
        c.text(Battery.level(context) + "%", room, 210, 20, AUX, Paint.Align.RIGHT, room);
        canvas.restore();
    }
}
