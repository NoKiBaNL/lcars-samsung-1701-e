package io.github.nokibanl.amberconsole;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;

import java.io.IOException;

/** Sets the wallpapers, and gives them new colours later without ever replacing a wallpaper of the user. */
final class Wallpapers {
    private Wallpapers() {}

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("wallpapers", Context.MODE_PRIVATE);
    }

    private static String key(boolean lock) {
        return lock ? "lock" : "home";
    }

    static Bitmap image(Context context, boolean lock, int design, int width, int height) {
        Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        WallpaperArt.draw(context, new Canvas(image), width, height, context.getResources().getDisplayMetrics().density, lock, design, WallpaperArt.STILL);
        return image;
    }

    /** Synchronized, so that two quick changes of colour end with the last one. */
    static synchronized void set(Context context, boolean lock, int design, int width, int height) throws IOException {
        int id = WallpaperManager.getInstance(context).setBitmap(image(context, lock, design, width, height), null, true, flag(lock));
        // Zero means that Android refused, for example because an employer manages the phone
        if (id <= 0) throw new IOException("The wallpaper was not accepted");
        // Android numbers every wallpaper. With this number the app knows later whether its own is still there.
        store(context).edit().putInt(key(lock) + "_id", id).putInt(key(lock) + "_design", design).putInt("width", width).putInt("height", height).apply();
    }

    /** Draws the wallpapers of this app again in the colours of now. Every other wallpaper stays as it is. */
    static synchronized void refresh(Context context) {
        SharedPreferences store = store(context);
        int width = store.getInt("width", 0), height = store.getInt("height", 0);
        if (width <= 0 || height <= 0) return;
        for (boolean lock : new boolean[] {false, true}) {
            int id = store.getInt(key(lock) + "_id", 0);
            if (id <= 0 || id != WallpaperManager.getInstance(context).getWallpaperId(flag(lock))) continue;
            try {
                set(context, lock, store.getInt(key(lock) + "_design", 0), width, height);
            } catch (IOException | RuntimeException e) {
                // The old colours stay, and the next change tries again
            }
        }
    }

    private static int flag(boolean lock) {
        return lock ? WallpaperManager.FLAG_LOCK : WallpaperManager.FLAG_SYSTEM;
    }
}
