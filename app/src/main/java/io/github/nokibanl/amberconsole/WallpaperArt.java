package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

/** Composes the wallpapers for the exact size of the screen, so nothing is ever stretched. */
final class WallpaperArt {
    private WallpaperArt() {}

    /** Returns the number of segments, so the moving wallpaper can choose one. */
    static int draw(Context context, Canvas canvas, int width, int height, float density, boolean lock, int dimmed, float dimming) {
        canvas.save();
        canvas.drawColor(BACKGROUND);
        canvas.scale(density, density);
        Console console = new Console(context, canvas);
        console.dimmed = dimmed;
        console.dimming = dimming;
        float w = width / density, h = height / density;
        boolean wide = Math.min(w, h) >= 600;
        if (wide) {
            frame(console, w, h, Math.min(w, h) * 0.1f, h * (w > h ? 0.33f : 0.39f), 24, 12, true);
        } else if (lock) {
            // The clock of One UI fits above the bars, notifications go under them
            frame(console, w, h, 72, h * 0.34f, 18, 10, true);
        } else {
            // A narrow column, because the icons need the width
            frame(console, w, h, 20, h * 0.275f, 16, 8, false);
        }
        canvas.restore();
        return console.segments();
    }

    /**
     * Two elbows that face each other, with a column and two bars.
     *
     * @param column width of the column
     * @param y      top of the upper bar
     * @param thick  height of the upper bar
     * @param thin   height of the lower bar
     * @param codes  whether the column is wide enough for number codes
     */
    private static void frame(Console c, float w, float h, float column, float y, float thick, float thin, boolean codes) {
        float gap = Console.GAP;
        float outer = Math.min(64, thick + column * 0.55f), inner = Math.max(14, column * 0.36f);
        float first = h * 0.11f;
        c.segment(0, 0, column, first, AUX);
        float end = Math.max(column + inner + 20, w * 0.42f);
        c.elbowDown(first + gap, column, y, thick, end, outer, inner, FRAME);
        c.bar(end + gap, y, w - end - gap - (codes ? 0 : 4), thick, new float[] {24, 110, 60}, new int[] {DEEP, FRAME, BLOCK}, !codes);

        float y2 = y + thick + 6;
        float below = y2 + thin + (h - y2) * 0.16f;
        float end2 = Math.max(column + inner + 10, w * 0.29f);
        c.elbowUp(below, column, y2, thin, end2, outer, inner, FRAME);
        c.bar(end2 + gap, y2, w - end2 - gap - (codes ? 0 : 4), thin, new float[] {90, 20, 134}, new int[] {DEEP, ACTIVE, AUX}, !codes);

        float[] shares = {0.18f, 0.11f, 0.36f, 0.35f};
        int[] colors = {BLOCK, AUX, DEEP, BLOCK};
        String[] numbers = {"45678", "06-22", "19964", "30418"};
        float top = below + gap, room = h - top - gap * 3;
        if (codes) {
            code(c, "34587", column, first - 14);
            code(c, "02740", column, first + gap + 14);
            code(c, "78878", column, below - 14);
        }
        for (int i = 0; i < shares.length; i++) {
            float part = room * shares[i];
            c.segment(0, top, column, part, colors[i]);
            // The last block runs behind the navigation bar, so it has no number
            if (codes && i < 3) code(c, numbers[i], column, top + part - 14);
            top += part + gap;
        }
    }

    /** A number without a meaning, as decoration. */
    private static void code(Console c, String number, float column, float middle) {
        c.text(number, column - 8, middle, 12, ON_BLOCK, Paint.Align.RIGHT, column);
    }
}
