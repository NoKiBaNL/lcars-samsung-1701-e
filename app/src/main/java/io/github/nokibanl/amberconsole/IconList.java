package io.github.nokibanl.amberconsole;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** What is in the icon pack, and which apps on this phone are not. It reads the same files as Theme Park does. */
final class IconList {
    static final class Entry {
        final String name;
        /** The file in the icon pack, or 0 for an app without an icon. */
        final int icon;
        /** The icon that an app without one brought itself, else null. */
        final Drawable own;
        /** The technical name of an app without an icon, else null. */
        final String component;

        Entry(String name, int icon, Drawable own, String component) {
            this.name = name;
            this.icon = icon;
            this.own = own;
            this.component = component;
        }
    }

    private IconList() {}

    /** All icons, in the order of the pack. */
    static List<Entry> all(Context context) throws IOException, XmlPullParserException {
        List<Entry> icons = new ArrayList<>();
        try (android.content.res.XmlResourceParser xml = context.getResources().getXml(R.xml.drawable)) {
            for (int event = xml.next(); event != XmlPullParser.END_DOCUMENT; event = xml.next()) {
                if (event != XmlPullParser.START_TAG || !"item".equals(xml.getName())) continue;
                String file = xml.getAttributeValue(null, "drawable");
                // The files are found by name, because that is how an icon pack works
                int id = context.getResources().getIdentifier(file, "drawable", context.getPackageName());
                if (id != 0) icons.add(new Entry(xml.getAttributeValue(null, "name"), id, null, null));
            }
        }
        return icons;
    }

    /** Icons whose name holds every word of the search, in any order and without looking at capitals. */
    static List<Entry> search(List<Entry> icons, String words) {
        List<Entry> found = new ArrayList<>();
        String[] parts = words.trim().toLowerCase(Locale.ROOT).split("\\s+");
        for (Entry icon : icons) {
            String name = icon.name.toLowerCase(Locale.ROOT);
            boolean all = true;
            for (String part : parts) all &= name.contains(part);
            if (all) found.add(icon);
        }
        return found;
    }

    /**
     * The apps on this phone that the pack does not know, by name.
     *
     * @param count gets the number of all apps in its first place
     */
    static List<Entry> missing(Context context, int[] count) throws IOException, XmlPullParserException {
        Set<ComponentName> known = known(context);
        PackageManager packages = context.getPackageManager();
        List<Entry> missing = new ArrayList<>();
        count[0] = 0;
        for (ResolveInfo app : packages.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
            if (app.activityInfo.packageName.equals(context.getPackageName())) continue;
            count[0]++;
            ComponentName component = new ComponentName(app.activityInfo.packageName, app.activityInfo.name);
            if (!known.contains(component)) {
                missing.add(new Entry(app.loadLabel(packages).toString(), 0, app.loadIcon(packages), component.flattenToString()));
            }
        }
        final Collator order = Collator.getInstance();
        Collections.sort(missing, new Comparator<Entry>() {
            @Override
            public int compare(Entry one, Entry other) {
                return order.compare(one.name, other.name);
            }
        });
        return missing;
    }

    private static Set<ComponentName> known(Context context) throws IOException, XmlPullParserException {
        Set<ComponentName> known = new HashSet<>();
        try (android.content.res.XmlResourceParser xml = context.getResources().getXml(R.xml.appfilter)) {
            for (int event = xml.next(); event != XmlPullParser.END_DOCUMENT; event = xml.next()) {
                if (event != XmlPullParser.START_TAG) continue;
                ComponentName component = component(xml.getAttributeValue(null, "component"));
                if (component != null) known.add(component);
            }
        }
        return known;
    }

    /** Reads "ComponentInfo{package/class}", also when the class starts with a dot. */
    static ComponentName component(String text) {
        String start = "ComponentInfo{";
        if (text == null || !text.startsWith(start) || !text.endsWith("}")) return null;
        return ComponentName.unflattenFromString(text.substring(start.length(), text.length() - 1));
    }
}
