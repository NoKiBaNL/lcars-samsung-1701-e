package io.github.nokibanl.amberconsole;

import android.Manifest;
import android.app.role.RoleManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.util.Random;

/** Gives people a rank. Favourites are always admiral, everyone else gets another rank each time. */
final class Ranks {
    /** Ranks are names from the series, so they are the same in every language. */
    static final String ADMIRAL = "Admiral";
    static final String[] OTHERS = {"Captain", "Commander", "Lieutenant Commander", "Lieutenant", "Ensign", "Commodore", "Chief Petty Officer", "Cadet"};

    private Ranks() {}

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("ranks", Context.MODE_PRIVATE);
    }

    /** The rank for one call. Only the last rank is remembered, never who had it. */
    static String of(Context context, boolean favourite) {
        if (favourite) return ADMIRAL;
        int last = store(context).getInt("last", -1);
        int next = choose(last, new Random());
        store(context).edit().putInt("last", next).apply();
        return OTHERS[next];
    }

    /** Any rank except the last one, because the same rank twice looks as if nothing changes. */
    static int choose(int last, Random random) {
        if (last < 0 || last >= OTHERS.length) return random.nextInt(OTHERS.length);
        int next = random.nextInt(OTHERS.length - 1);
        return next >= last ? next + 1 : next;
    }

    static boolean mayReadContacts(Context context) {
        return context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED;
    }

    /** Whether Android tells this app about calls. The user decides this in a question of Android itself. */
    static boolean hasRole(Context context) {
        RoleManager roles = (RoleManager) context.getSystemService(Context.ROLE_SERVICE);
        return roles != null && roles.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);
    }

    /** Everything that is needed is in place and the user has not switched it off. */
    static boolean active(Context context) {
        return store(context).getBoolean("on", false) && mayReadContacts(context) && hasRole(context);
    }

    static void set(Context context, boolean on) {
        store(context).edit().putBoolean("on", on).apply();
    }
}
