package io.github.nokibanl.amberconsole;

import static io.github.nokibanl.amberconsole.Palette.*;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

/** Composes the wallpapers for the exact size of the screen, so nothing is ever stretched. */
final class WallpaperArt {
    /** The designs. Their names on the screen are in the string array "designs". */
    static final int FRAME_DESIGN = 0, RAIL = 1, RINGS = 2, LINES = 3, DESIGNS = 4;
    /** For "dimmed": no segment, or all of them. */
    static final int NONE = -1, ALL = Console.ALL;

    /** What moves in one image. A new one moves nothing. */
    static final class Motion {
        int dimmed = NONE;
        /** 0 is the normal colour, 1 is black. */
        float dimming;
        /** From 0 to 1: the place in the loop of the lively version, or -1. 0 and 1 look the same, so it repeats without a jump. */
        float turn = -1;
        /** The number of segments that an earlier image returned. */
        int total;
    }

    static final Motion STILL = new Motion();

    private WallpaperArt() {}

    /** Returns the number of segments, so the moving wallpaper can choose one. */
    static int draw(Context context, Canvas canvas, int width, int height, float density, boolean lock, int design, Motion motion) {
        canvas.save();
        canvas.drawColor(BACKGROUND);
        canvas.scale(density, density);
        Console console = new Console(context, canvas);
        console.dimmed = motion.dimmed;
        console.dimming = motion.dimming;
        console.signal = motion.turn;
        console.total = motion.total;
        float turn = Math.max(0, motion.turn);
        float w = width / density, h = height / density;
        boolean wide = Math.min(w, h) >= 600;
        if (design == RAIL) {
            rail(console, w, h, wide ? 48 : lock ? 30 : 14, wide ? 24 : lock ? 18 : 12, motion.turn);
        } else if (design == RINGS) {
            rings(console, w, h, lock, turn);
        } else if (design == LINES) {
            lines(console, w, h, h * (lock ? 0.34f : 0.275f), motion.turn);
        } else if (wide) {
            frame(console, w, h, Math.min(w, h) * 0.1f, h * (w > h ? 0.33f : 0.39f), 24, 12, true, motion.turn);
        } else if (lock) {
            // The clock of One UI fits above the bars, notifications go under them
            frame(console, w, h, 72, h * 0.34f, 18, 10, true, motion.turn);
        } else {
            // A narrow column, because the icons need the width
            frame(console, w, h, 20, h * 0.275f, 16, 8, false, motion.turn);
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
     * @param turn   the place in the loop, or -1 for a still image
     */
    private static void frame(Console c, float w, float h, float column, float y, float thick, float thin, boolean codes, float turn) {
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
        float glide = glide(turn);
        if (turn >= 0) c.light(end2 + 12 + (w - end2 - 60) * glide, y2, 32, thin);

        float[] shares = {0.18f, 0.11f, 0.36f, 0.35f};
        int[] colors = {BLOCK, AUX, DEEP, BLOCK};
        String[] numbers = {number(45678, 0, turn), "06-22", number(19964, 2, turn), "30418"};
        float top = below + gap, room = h - top - gap * 3;
        if (codes) {
            code(c, number(34587, 4, turn), column, first - 14);
            code(c, "02740", column, first + gap + 14);
            code(c, number(78878, 6, turn), column, below - 14);
        }
        for (int i = 0; i < shares.length; i++) {
            float part = room * shares[i];
            c.segment(0, top, column, part, colors[i]);
            // The last block runs behind the navigation bar, so it has no number
            if (codes && i < 3) code(c, numbers[i], column, top + part - 14);
            top += part + gap;
        }
    }

    /** From 0 to 1 and back in one loop, slower near the ends. */
    private static float glide(float turn) {
        return 0.5f - 0.5f * (float) Math.cos(2 * Math.PI * Math.max(0, turn));
    }

    /** A number that changes twice in the loop. "phase" keeps the numbers from changing at the same time. */
    private static String number(int start, int phase, float turn) {
        int step = turn < 0 ? 0 : (int) (turn * 16 + 16 - phase) % 16 / 8;
        return String.valueOf(start + step * 2041);
    }

    /** One frame along the right edge, open on the left. It stays clear of the clock and the icons. */
    private static void rail(Console c, float w, float h, float column, float thick, float turn) {
        float gap = Console.GAP, outer = thick + column * 0.9f, inner = Math.max(12, column * 0.6f);
        float top = 40, bottom = h - 34 - thick, end = w * 0.46f, middle = h * 0.5f;
        c.canvas.save();
        // The elbows of the console bend to the left, so the whole drawing is mirrored
        c.canvas.scale(-1, 1, w / 2, 0);
        c.elbowUp(h * 0.3f, column, top, thick, end, outer, inner, FRAME);
        c.bar(end + gap, top, w - end - gap - 6, thick, new float[] {20, 90, 50}, new int[] {ACTIVE, BLOCK, DEEP}, true);
        c.segment(0, h * 0.3f + gap, column, h * 0.08f, ACTIVE);
        c.segment(0, h * 0.38f + 2 * gap, column, middle - h * 0.38f - 2 * gap, DEEP);
        c.segment(0, middle + gap, column, h * 0.2f, BLOCK);
        c.elbowDown(middle + h * 0.2f + 2 * gap, column, bottom, thick, end, outer, inner, AUX);
        c.bar(end + gap, bottom, w - end - gap - 6, thick, new float[] {70, 20, 70}, new int[] {FRAME, DEEP, BLOCK}, true);
        if (turn >= 0) c.light(0, h * 0.14f + h * 0.66f * glide(turn), column, 40);
        c.canvas.restore();
    }

    /** Rings of blocks. Behind the icons they are darker and partly off the screen, so that names stay readable. */
    private static void rings(Console c, float w, float h, boolean lock, float turn) {
        float size = Math.min(w, h), x = lock ? w / 2 : w, y = h * (lock ? 0.6f : 0.56f), dark = lock ? 0.15f : 0.5f;
        float[] radius = {0.46f, 0.38f, 0.27f, 0.2f}, thick = {0.045f, 0.075f, 0.022f, 0.06f};
        int[][] shares = {{70, 20, 110, 40, 120}, {30, 100, 50, 130, 50}, {180, 60, 120}, {90, 40, 150, 80}};
        int[] colors = {FRAME, BLOCK, AUX, ACTIVE, DEEP};
        // Whole turns only, because the loop must end where it began. The largest ring stands still.
        int[] turns = {0, 1, -1, -2};
        for (int ring = 0; ring < radius.length; ring++) {
            float r = size * radius[ring] * (lock ? 1 : 1.75f), angle = ring * 47 + 360 * turn * turns[ring];
            // The same gap in every ring, whatever its size
            float gap = (float) Math.toDegrees(Console.GAP / r);
            for (int i = 0; i < shares[ring].length; i++) {
                c.arc(x, y, r, size * thick[ring] * (lock ? 1 : 1.4f), angle, shares[ring][i] - gap,
                        Console.mix(colors[(i + ring) % colors.length], BACKGROUND, dark));
                angle += shares[ring][i];
            }
        }
    }

    /** Only thin lines on black: the calmest design, and the one that uses the least power. */
    private static void lines(Console c, float w, float h, float y, float turn) {
        float gap = Console.GAP, end = w * 0.55f;
        c.elbowDown(0, 3, y, 3, end, 36, 33, AUX);
        c.bar(end + gap, y, w - end - gap - 16, 3, new float[] {1, 4}, new int[] {ACTIVE, DEEP}, true);
        c.elbowUp(h * 0.62f, 3, y + 9, 3, w * 0.35f, 36, 33, DEEP);
        c.bar(w * 0.35f + gap, y + 9, w * 0.4f, 3, new float[] {3, 1}, new int[] {FRAME, BLOCK}, true);
        c.segment(0, h * 0.62f + gap, 3, h * 0.1f, BLOCK);
        c.segment(0, h * 0.72f + 2 * gap, 3, h * 0.28f, FRAME);
        if (turn < 0) return;
        c.light(44 + (w - 110) * glide(turn), y, 50, 3);
        c.light(0, h * (0.95f - 0.55f * glide(turn)), 3, 50);
    }

    /** A number without a meaning, as decoration. */
    private static void code(Console c, String number, float column, float middle) {
        c.text(number, column - 8, middle, 12, ON_BLOCK, Paint.Align.RIGHT, column);
    }
}
