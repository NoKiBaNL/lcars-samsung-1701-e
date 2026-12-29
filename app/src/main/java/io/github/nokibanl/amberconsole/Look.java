package io.github.nokibanl.amberconsole;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.service.quicksettings.TileService;

/** Remembers the chosen colours and Red Alert, and passes a change on to everything that is on the screen. */
final class Look {
    /** The names on the screen, in the order of the schemes in Palette. */
    static final int[] NAMES = {R.string.scheme_amber, R.string.scheme_classic, R.string.scheme_blue, R.string.scheme_slate, R.string.scheme_steel,
            R.string.red_alert};
    private static final String SCHEME = "scheme", ALERT = "alert";
    /** Kept here until it ends, because Android could otherwise clean it up while it plays. */
    private static MediaPlayer signal;

    private Look() {}

    /** The moving wallpaper listens to this file to know when it must draw again. */
    static SharedPreferences store(Context context) {
        return context.getSharedPreferences("look", Context.MODE_PRIVATE);
    }

    static void load(Context context) {
        Palette.use(current(context));
    }

    /** The scheme that the user chose, also while Red Alert is on. */
    static int scheme(Context context) {
        int scheme = store(context).getInt(SCHEME, 0);
        return scheme >= 0 && scheme < Palette.CHOICES ? scheme : 0;
    }

    static boolean alert(Context context) {
        return store(context).getBoolean(ALERT, false);
    }

    /** The scheme that shows now. */
    static int current(Context context) {
        return alert(context) ? Palette.ALERT : scheme(context);
    }

    /** Choosing colours also ends Red Alert, because otherwise nothing would seem to happen. */
    static void choose(Context context, int scheme) {
        change(context, scheme, false);
    }

    static void setAlert(Context context, boolean on) {
        change(context, scheme(context), on);
        if (on) sound(context);
    }

    private static void change(Context context, int scheme, boolean alert) {
        final Context app = context.getApplicationContext();
        // The new colours must be in use before the wallpaper hears about the change
        Palette.use(alert ? Palette.ALERT : scheme);
        store(app).edit().putInt(SCHEME, scheme).putBoolean(ALERT, alert).apply();
        for (Class<?> tile : new Class<?>[] {Tiles.Alert.class, Tiles.Colours.class}) TileService.requestListeningState(app, new ComponentName(app, tile));
        new Thread("look") {
            @Override
            public void run() {
                ConsoleWidget.showAll(app);
                Wallpapers.refresh(app);
            }
        }.start();
    }

    /** Plays as a notification, so it stays quiet when the phone is on silent. */
    private static synchronized void sound(Context context) {
        if (signal != null) signal.release();
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        signal = MediaPlayer.create(context.getApplicationContext(), R.raw.alert, new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(), audio.generateAudioSessionId());
        if (signal == null) return;
        signal.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer player) {
                end(player);
            }
        });
        signal.start();
    }

    private static synchronized void end(MediaPlayer player) {
        player.release();
        if (signal == player) signal = null;
    }
}
