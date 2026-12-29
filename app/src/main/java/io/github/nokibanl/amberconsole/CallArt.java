package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Locale;

/**
 * The background for phone calls. One UI uses the same one for incoming and outgoing calls,
 * so the words fit both. The Phone app puts the name at the top and its buttons at the bottom,
 * so the drawing stays in the middle and at the edges.
 */
final class CallArt {
    private CallArt() {}

    /**
     * @param title the large word, for example a rank
     * @param light 1 shows the title, 0 hides it. In between it fades, for a title that changes.
     * @param turn  from 0 to 1: the place in the loop. 0 and 1 look the same, so a video repeats without a jump.
     */
    static void draw(Context context, Canvas canvas, int width, int height, float density, String title, float light, float turn) {
        canvas.drawColor(BACKGROUND);
        canvas.save();
        canvas.scale(density, density);
        float w = width / density, h = height / density;
        Console c = new Console(context, canvas);
        bars(c, context.getString(R.string.call_label), w, h);
        emblem(c, w / 2, h * 0.44f, Math.min(92, w * 0.26f), turn);
        c.text(title.toUpperCase(Locale.ROOT), w / 2, h * 0.44f + 134, 44, Console.mix(BACKGROUND, ACTIVE, light), Paint.Align.CENTER, w - 40);
        c.text(context.getString(R.string.call_line), w / 2, h * 0.44f + 174, 20, TEXT, Paint.Align.CENTER, w - 40);
        canvas.restore();
    }

    /** A bar with a name at the top and one without at the bottom, both with round ends. */
    private static void bars(Console c, String label, float w, float h) {
        float left = 16, thick = 16, top = 48, bottom = h - 48, cap = 14, gap = Console.GAP;
        c.block(left, top, cap, thick, BLOCK, 8, 0, 0, 8);
        float x = left + cap + 6;
        c.text(label, x, top + thick / 2, 19, ACTIVE, Paint.Align.LEFT, w / 2);
        x += c.textWidth(label, 19) + 6;
        c.segment(x, top, w - left - cap - gap - x, thick, FRAME);
        c.block(w - left - cap, top, cap, thick, AUX, 0, 8, 8, 0);
        c.block(left, bottom, cap, thick, AUX, 8, 0, 0, 8);
        c.segment(left + cap + gap, bottom, w - 2 * (left + cap + gap), thick, FRAME);
        c.block(w - left - cap, bottom, cap, thick, BLOCK, 0, 8, 8, 0);
    }

    /** An emblem of our own: a signal that travels around a ring of blocks. */
    private static void emblem(Console c, float x, float y, float radius, float turn) {
        int blocks = 12;
        int[] colors = {FRAME, BLOCK, FRAME, AUX};
        for (int i = 0; i < blocks; i++) {
            // The light fades out behind the signal, so nothing ever flashes
            float behind = ((turn - (float) i / blocks) % 1 + 1) % 1;
            float light = Math.max(0, 1 - behind * 3) + Math.max(0, 1 - (1 - behind) * 12);
            c.arc(x, y, radius, 16, i * 30 - 88, 26, Console.mix(Console.mix(colors[i % 4], BACKGROUND, 0.45f), colors[i % 4], Math.min(1, light)));
        }
        // Two pairs of waves, left and right of the source
        for (int side = 0; side < 2; side++) {
            for (int wave = 0; wave < 2; wave++) {
                float strength = 0.5f + 0.5f * (float) Math.cos(2 * Math.PI * (2 * turn - wave * 0.25f));
                c.arc(x, y, radius * (0.42f + wave * 0.22f), 7, side * 180 - 40, 80, Console.mix(DEEP, ACTIVE, strength));
            }
        }
        c.block(x - 9, y - 9, 18, 18, ACTIVE, 9, 9, 9, 9);
    }
}
