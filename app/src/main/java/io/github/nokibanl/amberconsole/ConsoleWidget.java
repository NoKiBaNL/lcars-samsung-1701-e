package io.github.nokibanl.amberconsole;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.CalendarContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.widget.RemoteViews;

import java.util.Locale;

/** Shared behaviour of all widgets. Each widget is a small class of its own, because Android lists them by class. */
public abstract class ConsoleWidget extends AppWidgetProvider {
    public static class Clock extends ConsoleWidget {}
    public static class SmallClock extends ConsoleWidget {}
    public static class Battery extends ConsoleWidget {}
    public static class AgendaList extends ConsoleWidget {}
    public static class Forecast extends ConsoleWidget {}
    public static class Shortcuts extends ConsoleWidget {}
    public static class Bar extends ConsoleWidget {}

    /** In the order of the constants in WidgetArt. */
    static final Class<?>[] ALL = {Clock.class, SmallClock.class, Battery.class, AgendaList.class, Forecast.class, Shortcuts.class, Bar.class};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) show(context, manager, id, kind(getClass()));
        RefreshJob.plan(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle options) {
        show(context, manager, id, kind(getClass()));
    }

    @Override
    public void onDisabled(Context context) {
        RefreshJob.plan(context);
    }

    /** Which drawing belongs to this widget. */
    private static int kind(Class<?> type) {
        for (int i = 0; i < ALL.length; i++) if (ALL[i] == type) return i;
        throw new IllegalStateException(type.getName());
    }

    /** The widgets of one kind that are in use now. */
    static int[] ids(Context context, int kind) {
        return AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, ALL[kind]));
    }

    /** Draws every widget again, for example after new weather. */
    static void showAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (int kind = 0; kind < ALL.length; kind++) for (int id : ids(context, kind)) show(context, manager, id, kind);
    }

    private static void show(Context context, AppWidgetManager manager, int id, int kind) {
        Bundle options = manager.getAppWidgetOptions(id);
        // Android gives two sizes: narrow and high for portrait, wide and low for landscape
        boolean portrait = context.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE;
        int width = options.getInt(portrait ? AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH);
        int height = options.getInt(portrait ? AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT);
        if (width <= 0) width = kind == WidgetArt.SMALL_CLOCK || kind == WidgetArt.BATTERY ? 150 : 320;
        if (height <= 0) height = kind == WidgetArt.CLOCK ? 140 : kind == WidgetArt.AGENDA || kind == WidgetArt.WEATHER ? 200 : 70;
        manager.updateAppWidget(id, views(context, kind, width, height));
    }

    /** Combines the image with the running clock and with what a tap does. */
    static RemoteViews views(Context context, int kind, float width, float height) {
        WidgetArt art = new WidgetArt(context, kind, width, height);
        boolean clock = kind == WidgetArt.CLOCK || kind == WidgetArt.SMALL_CLOCK;
        RemoteViews views = new RemoteViews(context.getPackageName(),
                clock ? R.layout.widget_clock : kind == WidgetArt.SHORTCUTS ? R.layout.widget_shortcuts : R.layout.widget_plain);
        views.setImageViewBitmap(R.id.art, art.bitmap);
        views.setContentDescription(R.id.art, art.description);
        if (clock) {
            float side = kind == WidgetArt.CLOCK ? WidgetArt.side(width) + Console.GAP : 0;
            float room = width - side - 30;
            // "00:00" is about 2.3 times as wide as the text is high in the narrow system font
            float time = Math.min(room / 2.5f, height * (height > 100 ? 0.48f : 0.42f));
            float date = Math.min(18, Math.max(12, time * 0.32f));
            views.setTextViewTextSize(R.id.time, TypedValue.COMPLEX_UNIT_DIP, time);
            views.setTextViewTextSize(R.id.date, TypedValue.COMPLEX_UNIT_DIP, date);
            // The layout holds the first scheme, so the colours of now are set here
            views.setTextColor(R.id.time, Palette.ACTIVE);
            views.setTextColor(R.id.date, Palette.TEXT);
            String pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEdMMMM");
            views.setCharSequence(R.id.date, "setFormat12Hour", pattern);
            views.setCharSequence(R.id.date, "setFormat24Hour", pattern);
            float density = context.getResources().getDisplayMetrics().density;
            views.setViewPadding(R.id.times, Math.round(20 * density), 0, Math.round((side + 8) * density), 0);
            views.setOnClickPendingIntent(R.id.root, open(context, kind, new Intent(AlarmClock.ACTION_SHOW_ALARMS)));
        } else if (kind == WidgetArt.SHORTCUTS) {
            int[] zones = {R.id.zone_call, R.id.zone_camera, R.id.zone_torch, R.id.zone_home};
            views.setOnClickPendingIntent(zones[0], open(context, 10, new Intent(Intent.ACTION_DIAL)));
            views.setOnClickPendingIntent(zones[1], open(context, 11, new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)));
            views.setOnClickPendingIntent(zones[2], PendingIntent.getBroadcast(context, 12, new Intent(context, TorchReceiver.class),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            views.setOnClickPendingIntent(zones[3], open(context, 13, smartHome(context)));
        } else if (kind == WidgetArt.AGENDA && !art.needsApp) {
            views.setOnClickPendingIntent(R.id.root, open(context, kind, new Intent(Intent.ACTION_VIEW,
                    ContentUris.withAppendedId(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build(), System.currentTimeMillis()))));
        } else if (kind == WidgetArt.BATTERY) {
            views.setOnClickPendingIntent(R.id.root, open(context, kind, new Intent(Intent.ACTION_POWER_USAGE_SUMMARY)));
        } else if (kind != WidgetArt.BAR) {
            views.setOnClickPendingIntent(R.id.root, open(context, kind, new Intent(context, MainActivity.class)
                    .putExtra(MainActivity.ASK_CALENDAR, kind == WidgetArt.AGENDA)));
        }
        return views;
    }

    /** Home Assistant, else SmartThings, else the settings, so the button always does something. */
    private static Intent smartHome(Context context) {
        PackageManager packages = context.getPackageManager();
        for (String name : new String[] {"io.homeassistant.companion.android", "com.samsung.android.oneconnect"}) {
            Intent intent = packages.getLaunchIntentForPackage(name);
            if (intent != null) return intent;
        }
        return new Intent(Settings.ACTION_SETTINGS);
    }

    /** Immutable, so the launcher that holds this cannot change what it opens. */
    private static PendingIntent open(Context context, int code, Intent intent) {
        return PendingIntent.getActivity(context, code, intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
