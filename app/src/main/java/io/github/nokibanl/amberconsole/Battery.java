package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

/** The state of the battery. */
final class Battery {
    private Battery() {}

    // The system keeps the last battery message, so no receiver is needed
    private static Intent state(Context context) {
        return context.getApplicationContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    /** From 0 to 100. */
    static int level(Context context) {
        Intent state = state(context);
        if (state == null) return 0;
        int scale = Math.max(1, state.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        return Math.round(100f * state.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) / scale);
    }

    /** Also true when the phone is full and still connected. */
    static boolean charging(Context context) {
        Intent state = state(context);
        return state != null && state.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
    }
}
