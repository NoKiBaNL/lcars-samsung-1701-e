package io.github.nokibanl.amberconsole;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract.Instances;
import android.text.format.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/** The next appointments. They are read on the phone and never leave it. */
final class Agenda {
    static final class Event {
        String title;
        long start;
        boolean allDay;
    }

    private Agenda() {}

    /** Whether the user lets the app read the calendar. */
    static boolean allowed(Context context) {
        return context.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    /** Appointments of the coming seven days that have not ended yet. */
    static List<Event> next(Context context, int most) {
        List<Event> events = new ArrayList<>();
        if (!allowed(context)) return events;
        long now = System.currentTimeMillis();
        Uri.Builder range = Instances.CONTENT_URI.buildUpon();
        ContentUris.appendId(range, now);
        ContentUris.appendId(range, now + 7 * DateUtils.DAY_IN_MILLIS);
        String[] columns = {Instances.TITLE, Instances.BEGIN, Instances.ALL_DAY, Instances.END};
        try (Cursor cursor = context.getContentResolver().query(range.build(), columns,
                Instances.VISIBLE + " = 1", null, Instances.BEGIN + " ASC")) {
            while (cursor != null && cursor.moveToNext() && events.size() < most) {
                Event event = new Event();
                event.title = cursor.getString(0);
                event.start = cursor.getLong(1);
                event.allDay = cursor.getInt(2) == 1;
                long end = cursor.getLong(3);
                if (event.allDay) {
                    // The calendar stores whole days in UTC
                    event.start -= TimeZone.getDefault().getOffset(event.start);
                    end -= TimeZone.getDefault().getOffset(end);
                }
                if (end > now) events.add(event);
            }
        }
        return events;
    }
}
