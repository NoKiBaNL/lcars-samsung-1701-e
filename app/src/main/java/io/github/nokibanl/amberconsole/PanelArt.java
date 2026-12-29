package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Canvas;

/**
 * Pictures for the quick panel, which QuickStar can put behind its large parts from One UI 8.5.
 * One UI draws its icons and text on top, so the middle stays dark and empty.
 */
final class PanelArt {
    /** File name, width and height in dp. QuickStar lets people move and zoom the picture to fit. */
    static final String[] NAMES = {"slider", "media", "buttons"};
    static final int[][] SIZES = {{340, 60}, {340, 130}, {340, 190}};

    private PanelArt() {}

    static void draw(Context context, Canvas canvas, int kind, float scale) {
        float w = SIZES[kind][0], h = SIZES[kind][1];
        canvas.drawColor(SURFACE);
        canvas.save();
        canvas.scale(scale, scale);
        Console c = new Console(context, canvas);
        if (kind == 0) {
            // The slider covers the picture from the left as it goes up
            c.bar(0, 0, w, 7, new float[] {5, 1, 3}, new int[] {FRAME, ACTIVE, BLOCK}, false);
            c.bar(0, h - 7, w, 7, new float[] {2, 5, 1}, new int[] {AUX, DEEP, FRAME}, false);
        } else {
            c.elbowUp(h, 12, 0, 10, w * 0.4f, 30, 14, FRAME);
            c.bar(w * 0.4f + 4, 0, w * 0.6f - 4, 10, new float[] {1, 4, 3}, new int[] {DEEP, FRAME, BLOCK}, false);
            c.bar(16, h - 7, w - 16, 7, new float[] {3, 1, 5}, new int[] {DEEP, ACTIVE, AUX}, false);
        }
        canvas.restore();
    }
}
