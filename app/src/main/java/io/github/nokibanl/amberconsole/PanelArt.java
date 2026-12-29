package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Canvas;

/**
 * Pictures for the quick panel, which QuickStar can put behind its large parts from One UI 8.5,
 * and for the side panel and the dock, which Home Up can do from One UI 9.
 * One UI draws its icons and text on top, so the middle stays dark and empty.
 */
final class PanelArt {
    /** File name, width and height in dp. QuickStar lets people move and zoom the picture to fit. */
    static final String[] NAMES = {"slider", "media", "buttons", "side", "dock"};
    static final int[][] SIZES = {{340, 60}, {340, 130}, {340, 190}, {110, 560}, {360, 96}};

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
        } else if (kind == 3) {
            // The apps stand in one row in the middle, so only the edges carry colour
            c.elbowUp(h * 0.4f, 8, 0, 10, w, 26, 16, FRAME);
            c.segment(0, h * 0.4f + 4, 8, h * 0.08f, ACTIVE);
            c.segment(0, h * 0.48f + 8, 8, h * 0.2f - 8, BLOCK);
            c.elbowDown(h * 0.68f + 4, 8, h - 10, 10, w * 0.62f, 26, 16, AUX);
            c.bar(w * 0.62f + 4, h - 10, w * 0.38f - 4, 10, new float[] {1, 2}, new int[] {ACTIVE, DEEP}, false);
        } else if (kind == 4) {
            c.elbowUp(h, 10, 0, 8, w * 0.36f, 28, 14, FRAME);
            c.bar(w * 0.36f + 4, 0, w * 0.64f - 4, 8, new float[] {1, 4, 3}, new int[] {ACTIVE, BLOCK, DEEP}, false);
        } else {
            c.elbowUp(h, 12, 0, 10, w * 0.4f, 30, 14, FRAME);
            c.bar(w * 0.4f + 4, 0, w * 0.6f - 4, 10, new float[] {1, 4, 3}, new int[] {DEEP, FRAME, BLOCK}, false);
            c.bar(16, h - 7, w - 16, 7, new float[] {3, 1, 5}, new int[] {DEEP, ACTIVE, AUX}, false);
        }
        canvas.restore();
    }
}
