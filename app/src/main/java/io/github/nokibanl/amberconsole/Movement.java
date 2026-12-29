package io.github.nokibanl.amberconsole;

import java.util.Random;

/**
 * Decides what the moving wallpaper shows at a certain time. The wallpaper and the example in the app both use this.
 * Calm: now and then one segment dims and lights up again.
 * Lively: a light travels through the console all the time.
 * During Red Alert the whole console pulses slowly. Nothing ever flashes.
 *
 * It only depends on the time, so a late or skipped image never makes it run slower. All times are in milliseconds.
 */
final class Movement {
    /** One round of the lively version. */
    static final long LOOP = 12_000;
    /** The rest between two changes of the calm version, normally and during Red Alert. */
    static final long REST = 9000, ALERT_REST = 1200;
    /** How long a segment takes to dim and light up again. */
    static final long DIM = 1440;
    /** The time between two images. The light glides, so the lively version needs more of them. */
    private static final long CALM_FRAME = 60, LIVELY_FRAME = 33;
    /** While movement is not allowed: how long to wait before asking again. */
    private static final long RETRY = 5000;
    /** How often the lively version pulses in one round during Red Alert: once in 2.4 seconds. */
    private static final int PULSES = 5;

    final WallpaperArt.Motion motion = new WallpaperArt.Motion();
    private final boolean lively, alert;
    private final long start, rest;
    // Only chooses a segment, so it does not have to be unpredictable
    private final Random random = new Random();
    private long round = -1;
    private int chosen;

    /**
     * @param start the time at which this begins
     * @param rest  the rest of the calm version. The example in the app uses a short one.
     */
    Movement(boolean lively, boolean alert, long start, long rest) {
        this.lively = lively;
        this.alert = alert;
        this.start = start;
        this.rest = rest;
    }

    /** Prepares "motion" for one image and returns how long that image can stay. */
    long at(long now, boolean allowed) {
        motion.dimmed = WallpaperArt.NONE;
        motion.dimming = 0;
        motion.turn = -1;
        if (!allowed) return RETRY;
        long passed = Math.max(0, now - start);
        if (lively) {
            motion.turn = passed % LOOP / (float) LOOP;
            if (alert) {
                motion.dimmed = WallpaperArt.ALL;
                motion.dimming = 0.25f - 0.25f * (float) Math.cos(2 * Math.PI * PULSES * motion.turn);
            }
            return LIVELY_FRAME;
        }
        long inRound = passed % (rest + DIM);
        if (inRound < rest) return rest - inRound;
        if (round != passed / (rest + DIM)) {
            round = passed / (rest + DIM);
            chosen = random.nextInt(Math.max(1, motion.total));
        }
        motion.dimmed = alert ? WallpaperArt.ALL : chosen;
        motion.dimming = 0.6f * (float) Math.sin(Math.PI * (inRound - rest) / DIM);
        return CALM_FRAME;
    }
}
