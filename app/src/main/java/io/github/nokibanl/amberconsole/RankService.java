package io.github.nokibanl.amberconsole;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract.PhoneLookup;
import android.telecom.Call;
import android.telecom.CallScreeningService;

/**
 * Shows the rank and name of a contact when a call starts.
 *
 * Android made this service for apps that block calls. This app never blocks, silences or changes a call:
 * it lets every call through first, and only then looks for the name. It stores and sends nothing about calls.
 */
public class RankService extends CallScreeningService {
    private static final String CHANNEL = "ranks";
    private static final int ID = 1;
    /** The notification removes itself after this time in milliseconds. */
    private static final long SHOWN = 45_000;

    @Override
    public void onScreenCall(Call.Details call) {
        boolean incoming = call.getCallDirection() == Call.Details.DIRECTION_INCOMING;
        // An empty answer means: let it ring as usual. This comes first, so nothing below can delay a call.
        if (incoming) respondToCall(call, new CallResponse.Builder().build());
        if (!Ranks.active(this)) return;
        Uri handle = call.getHandle();
        // Hidden numbers have no handle, and only "tel:" is a phone number
        if (handle == null || !"tel".equals(handle.getScheme())) return;
        try {
            show(handle.getSchemeSpecificPart(), incoming);
        } catch (RuntimeException e) {
            // A decoration must never get in the way of a phone call
        }
    }

    private void show(String number, boolean incoming) {
        if (number == null || number.isEmpty()) return;
        String name = null;
        boolean favourite = false;
        Uri lookup = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number));
        try (Cursor cursor = getContentResolver().query(lookup, new String[] {PhoneLookup.DISPLAY_NAME, PhoneLookup.STARRED}, null, null, null)) {
            // Two contacts can share a number. If one is a favourite, that one counts.
            while (cursor != null && cursor.moveToNext() && !favourite) {
                favourite = cursor.getInt(1) == 1;
                if (name == null || favourite) name = cursor.getString(0);
            }
        }
        if (name == null || name.isEmpty()) return; // Not a contact, so no rank

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        NotificationChannel channel = new NotificationChannel(CHANNEL, getString(R.string.ranks_channel), NotificationManager.IMPORTANCE_HIGH);
        // The phone already rings
        channel.setSound(null, null);
        channel.enableVibration(false);
        manager.createNotificationChannel(channel);
        String line = getString(incoming ? R.string.incoming : R.string.outgoing);
        manager.notify(ID, notification(line, null)
                .setContentTitle(Ranks.of(this, favourite) + " " + name)
                // On a locked screen only the line without the name shows
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setPublicVersion(notification(line, line).build())
                .build());
    }

    private Notification.Builder notification(String line, String title) {
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.app_monochrome)
                .setColor(Palette.FRAME)
                .setContentTitle(title)
                .setContentText(title == null ? line : null)
                .setLocalOnly(true) // Not to a watch or other device
                .setTimeoutAfter(SHOWN);
    }
}
