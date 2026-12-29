package io.github.nokibanl.amberconsole;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Puts pictures and videos in the Gallery, because the apps of Samsung pick them there. */
final class Gallery {
    /** Something that writes a file. */
    private interface Writer {
        void write(OutputStream out) throws IOException;
    }

    private Gallery() {}

    /** Copies everything from one stream to another. The caller closes both. */
    static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] part = new byte[8192];
        for (int read; (read = in.read(part)) > 0; ) out.write(part, 0, read);
    }

    /** @param name part of the file name, so the videos stay apart in the Gallery */
    static void saveVideo(final Context context, final int file, String name) throws IOException {
        save(context, "video_" + name, MediaStore.Video.Media.EXTERNAL_CONTENT_URI, "amber_console_" + name + ".mp4",
                "video/mp4", "Movies/Amber Console", new Writer() {
            @Override
            public void write(OutputStream out) throws IOException {
                try (InputStream in = context.getResources().openRawResource(file)) {
                    copy(in, out);
                }
            }
        });
    }

    /**
     * The still image is drawn here, for the exact size of the screen and in the colours of now.
     *
     * @param name  part of the file name
     * @param title the large word in the image
     */
    static void saveCallImage(Context context, String name, String title, int width, int height) throws IOException {
        Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        CallArt.draw(context, new Canvas(image), width, height, context.getResources().getDisplayMetrics().density,
                title, 1, 0);
        saveImage(context, name, image);
    }

    /** Both wallpapers in the colours of now, for Modes and Routines. Every scheme gets files of its own. */
    static void saveWallpapers(Context context, int design, int width, int height) throws IOException {
        String[] schemes = {"amber", "classic", "blue", "slate", "steel", "red_alert"};
        String scheme = schemes[Look.current(context)];
        saveImage(context, "home_" + scheme, Wallpapers.image(context, false, design, width, height));
        saveImage(context, "lock_" + scheme, Wallpapers.image(context, true, design, width, height));
    }

    /** The three pictures for the quick panel. */
    static void savePanel(Context context) throws IOException {
        float scale = 4; // Sharp enough for every S25
        for (int i = 0; i < PanelArt.NAMES.length; i++) {
            Bitmap image = Bitmap.createBitmap(Math.round(PanelArt.SIZES[i][0] * scale), Math.round(PanelArt.SIZES[i][1] * scale), Bitmap.Config.ARGB_8888);
            PanelArt.draw(context, new Canvas(image), i, scale);
            saveImage(context, "panel_" + PanelArt.NAMES[i], image);
        }
    }

    static void saveImage(Context context, String name, final Bitmap image) throws IOException {
        save(context, "image_" + name, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "amber_console_" + name + ".png",
                "image/png", "Pictures/Amber Console", new Writer() {
            @Override
            public void write(OutputStream out) throws IOException {
                if (!image.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new IOException("The image could not be saved");
            }
        });
    }

    /** Synchronized, because two quick taps on the same button would otherwise leave two files. */
    private static synchronized void save(Context context, String key, Uri collection, String name, String type, String folder, Writer writer) throws IOException {
        SharedPreferences store = context.getSharedPreferences("gallery", Context.MODE_PRIVATE);
        ContentResolver resolver = context.getContentResolver();
        delete(resolver, store.getString(key, null)); // Saving twice must not leave two files
        ContentValues values = new ContentValues();
        values.put("_display_name", name);
        values.put("mime_type", type);
        values.put("relative_path", folder);
        // Other apps see the file only when it is complete
        values.put("is_pending", 1);
        Uri uri = resolver.insert(collection, values);
        if (uri == null) throw new IOException("No place for the file");
        boolean done = false;
        try (OutputStream out = resolver.openOutputStream(uri)) {
            if (out == null) throw new IOException("No place for the file");
            writer.write(out);
            done = true;
        } finally {
            if (!done) delete(resolver, uri.toString());
        }
        values.clear();
        values.put("is_pending", 0);
        resolver.update(uri, values, null, null);
        store.edit().putString(key, uri.toString()).apply();
    }

    private static void delete(ContentResolver resolver, String uri) {
        if (uri == null) return;
        try {
            resolver.delete(Uri.parse(uri), null, null);
        } catch (SecurityException | IllegalArgumentException e) {
            // The user already removed the file
        }
    }
}
