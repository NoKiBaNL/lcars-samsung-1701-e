package io.github.nokibanl.amberconsole;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.PowerManager;
import android.os.SystemClock;

/** Tells whether things may move now. */
final class MotionPermission {
    /** Android looks this up in another process, so asking for every image would cost power. */
    private static final long REMEMBER = 2000;
    private static long asked = -REMEMBER;
    private static boolean may;

    private MotionPermission() {}

    /** Not in power saving, and not with animations off, because that is also how people ask for less motion. */
    static synchronized boolean given(Context context) {
        long now = SystemClock.uptimeMillis();
        if (now - asked < REMEMBER) return may;
        asked = now;
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        may = ValueAnimator.areAnimatorsEnabled() && !power.isPowerSaveMode();
        return may;
    }
}
