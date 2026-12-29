package io.github.nokibanl.amberconsole;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Set;

/** Puts the sounds in the normal lists of the phone, and takes them out again. */
final class Sounds {
    /** The files, their names on the screen and their names in the phone, all in the same order. */
    static final int[] FILES = {R.raw.ringtone, R.raw.notification, R.raw.message, R.raw.alarm, R.raw.confirm,
            R.raw.error, R.raw.timer, R.raw.hail, R.raw.channel, R.raw.touch, R.raw.alert};
    static final int[] NAMES = {R.string.sound_ringtone, R.string.sound_notification, R.string.sound_message, R.string.sound_alarm,
            R.string.sound_confirm, R.string.sound_error, R.string.sound_timer, R.string.sound_hail, R.string.sound_channel, R.string.sound_touch, R.string.red_alert};
    private static final String[] TITLES = {"Ringtone", "Notification", "Message", "Alarm", "Confirm",
            "Error", "Timer", "Hail", "Channel", "Touch", "Red Alert"};
    /** In which list of the phone each sound belongs: r = ringtone, a = alarm, n = notification. */
    private static final String LISTS = "rnnannarnnn";
    /** Where the addresses of the added files are kept, so that exactly those can be removed. */
    private static final String ADDED = "added";

    private Sounds() {}

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("sounds", Context.MODE_PRIVATE);
    }

    /** Whether all sounds are in the phone. After an update with a new sound this is false, and then all are added again. */
    static boolean installed(Context context) {
        return store(context).getStringSet(ADDED, new HashSet<String>()).size() >= FILES.length;
    }

    /** Adds all sounds. This needs no permission, because an app may always add files of its own. */
    static synchronized void install(Context context) throws IOException {
        remove(context);
        ContentResolver resolver = context.getContentResolver();
        Set<String> added = new HashSet<>();
        try {
            for (int i = 0; i < FILES.length; i++) {
                boolean ringtone = LISTS.charAt(i) == 'r', alarm = LISTS.charAt(i) == 'a';
                ContentValues values = new ContentValues();
                values.put("_display_name", "amber_console_" + TITLES[i].toLowerCase(java.util.Locale.ROOT).replace(' ', '_') + ".ogg");
                values.put("title", "Amber Console " + TITLES[i]);
                values.put("mime_type", "audio/ogg");
                values.put("relative_path", ringtone ? "Ringtones/Amber Console" : alarm ? "Alarms/Amber Console" : "Notifications/Amber Console");
                values.put("is_ringtone", ringtone);
                values.put("is_alarm", alarm);
                values.put("is_notification", !ringtone && !alarm);
                values.put("is_music", false);
                // Other apps see the file only when it is complete
                values.put("is_pending", 1);
                Uri uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IOException("No place for the sound");
                added.add(uri.toString());
                try (InputStream in = context.getResources().openRawResource(FILES[i]); OutputStream out = resolver.openOutputStream(uri)) {
                    if (out == null) throw new IOException("No place for the sound");
                    Gallery.copy(in, out);
                }
                values.clear();
                values.put("is_pending", 0);
                resolver.update(uri, values, null, null);
            }
        } finally {
            // Also after a failure, so that "remove" can clean up
            store(context).edit().putStringSet(ADDED, added).apply();
        }
    }

    /** Removes only the files that this app has added. */
    static synchronized void remove(Context context) {
        for (String uri : store(context).getStringSet(ADDED, new HashSet<String>())) {
            try {
                context.getContentResolver().delete(Uri.parse(uri), null, null);
            } catch (SecurityException | IllegalArgumentException e) {
                // The user already removed the file
            }
        }
        store(context).edit().clear().apply();
    }
}
