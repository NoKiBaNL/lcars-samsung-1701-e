package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.provider.Settings;
import android.view.View;

/**
 * The touch sound of this app. Android has one touch sound for the whole phone that no app can replace,
 * so this only plays on the buttons of the app itself.
 */
final class TouchSound {
    private final Context context;
    private final SoundPool pool;
    private final int sound;

    TouchSound(Context context) {
        this.context = context;
        pool = new SoundPool.Builder().setMaxStreams(2).setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        sound = pool.load(context, R.raw.touch, 1);
    }

    /** Switches off the normal touch sound of a button, because otherwise both would play. */
    static void quiet(View view) {
        view.setSoundEffectsEnabled(false);
    }

    /** Follows the setting of the phone: who has touch sounds off, hears nothing here either. */
    void play() {
        if (Settings.System.getInt(context.getContentResolver(), Settings.System.SOUND_EFFECTS_ENABLED, 1) == 1) pool.play(sound, 0.5f, 0.5f, 0, 0, 1);
    }

    void release() {
        pool.release();
    }
}
