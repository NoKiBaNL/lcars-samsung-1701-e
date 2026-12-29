package io.github.nokibanl.amberconsole;

import android.app.WallpaperInfo;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

/** The moving wallpaper. What moves is in Movement, and what it looks like in WallpaperArt. */
public class ConsoleWallpaper extends WallpaperService {
    /** What the user chose, in the file of Look. The wallpaper hears about a change at once. */
    private static final String DESIGN = "moving_design", LIVELY = "moving_lively";

    static int design(Context context) {
        return Look.store(context).getInt(DESIGN, WallpaperArt.FRAME_DESIGN);
    }

    static void setDesign(Context context, int design) {
        Look.store(context).edit().putInt(DESIGN, design).apply();
    }

    /** True for the lively version, false for the calm one. */
    static boolean lively(Context context) {
        return Look.store(context).getBoolean(LIVELY, false);
    }

    static void setLively(Context context, boolean lively) {
        Look.store(context).edit().putBoolean(LIVELY, lively).apply();
    }

    /** Whether this wallpaper is on the home screen or the lock screen now. */
    static boolean inUse(Context context) {
        WallpaperManager manager = WallpaperManager.getInstance(context);
        for (int screen : new int[] {WallpaperManager.FLAG_SYSTEM, WallpaperManager.FLAG_LOCK}) {
            WallpaperInfo info = manager.getWallpaperInfo(screen);
            if (info != null && info.getPackageName().equals(context.getPackageName())) return true;
        }
        return false;
    }

    @Override
    public Engine onCreateEngine() {
        return new ConsoleEngine();
    }

    private class ConsoleEngine extends Engine implements Runnable, SharedPreferences.OnSharedPreferenceChangeListener {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private Movement movement;
        private int width, height, design;

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            Look.store(ConsoleWallpaper.this).registerOnSharedPreferenceChangeListener(this);
        }

        @Override
        public void onDestroy() {
            Look.store(ConsoleWallpaper.this).unregisterOnSharedPreferenceChangeListener(this);
            handler.removeCallbacks(this);
            super.onDestroy();
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
            width = w;
            height = h;
            begin();
        }

        @Override
        public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            run();
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            if (visible) begin();
            else handler.removeCallbacks(this);
        }

        /** Other colours, another design or the other version. While hidden nothing is needed, because showing begins again. */
        @Override
        public void onSharedPreferenceChanged(SharedPreferences store, String key) {
            if (isVisible()) begin();
        }

        /** Reads the choices once and starts from the beginning. */
        private void begin() {
            boolean alert = Look.alert(ConsoleWallpaper.this);
            design = design(ConsoleWallpaper.this);
            movement = new Movement(lively(ConsoleWallpaper.this), alert, SystemClock.uptimeMillis(), alert ? Movement.ALERT_REST : Movement.REST);
            run();
        }

        /** Draws one image and plans the next. */
        @Override
        public void run() {
            handler.removeCallbacks(this);
            if (movement == null) return;
            long stay = movement.at(SystemClock.uptimeMillis(), MotionPermission.given(ConsoleWallpaper.this));
            paint();
            if (isVisible()) handler.postDelayed(this, stay);
        }

        /** Draws with the graphics chip. The surface can already be gone, and then nothing happens. */
        private void paint() {
            if (width == 0) return;
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockHardwareCanvas();
                if (canvas != null) {
                    movement.motion.total = WallpaperArt.draw(ConsoleWallpaper.this, canvas, width, height,
                            getResources().getDisplayMetrics().density, false, design, movement.motion);
                }
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }
    }
}
