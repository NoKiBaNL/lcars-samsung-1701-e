package io.github.nokibanl.amberconsole;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import java.util.Random;

/** The moving wallpaper: now and then one segment dims and lights up again. During Red Alert the whole console does. */
public class ConsoleWallpaper extends WallpaperService {
    /** All times are in milliseconds. A change every 10 seconds is calm and uses little power. */
    private static final long PAUSE = 9000;
    private static final long ALERT_PAUSE = 1200;
    private static final long FRAME = 60;
    /** Which design moves, in the file of Look. */
    static final String DESIGN = "moving_design";
    /** Number of images in which a block dims and lights up again. This takes 1.4 seconds, so it is a slow pulse and never a flash. */
    private static final int STEPS = 24;

    @Override
    public Engine onCreateEngine() {
        return new ConsoleEngine();
    }

    private class ConsoleEngine extends Engine implements Runnable, SharedPreferences.OnSharedPreferenceChangeListener {
        private final Handler handler = new Handler(Looper.getMainLooper());
        // Only chooses a block, so it does not have to be unpredictable
        private final Random random = new Random();
        private int width, height, segments, dimmed = WallpaperArt.NONE, step;

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            Look.store(ConsoleWallpaper.this).registerOnSharedPreferenceChangeListener(this);
        }

        /** Other colours or another design. While hidden there is nothing to draw, and showing draws anyway. */
        @Override
        public void onSharedPreferenceChanged(SharedPreferences store, String key) {
            if (isVisible()) onVisibilityChanged(true);
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int w, int h) {
            width = w;
            height = h;
            step = 0;
            paint(0);
        }

        @Override
        public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            paint(0);
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            handler.removeCallbacks(this);
            if (!visible) return;
            step = 0;
            paint(0);
            handler.postDelayed(this, pause());
        }

        private long pause() {
            return Look.alert(ConsoleWallpaper.this) ? ALERT_PAUSE : PAUSE;
        }

        @Override
        public void onDestroy() {
            Look.store(ConsoleWallpaper.this).unregisterOnSharedPreferenceChangeListener(this);
            handler.removeCallbacks(this);
            super.onDestroy();
        }

        @Override
        public void run() {
            if (!isVisible()) return;
            if (step == 0) {
                PowerManager power = (PowerManager) getSystemService(Context.POWER_SERVICE);
                // Animations off is also how people ask for less motion
                if (power.isPowerSaveMode() || animationsOff() || segments == 0) {
                    handler.postDelayed(this, PAUSE);
                    return;
                }
                dimmed = Look.alert(ConsoleWallpaper.this) ? WallpaperArt.ALL : random.nextInt(segments);
            }
            step++;
            paint(0.6f * (float) Math.sin(Math.PI * step / STEPS));
            boolean done = step >= STEPS;
            if (done) step = 0;
            handler.postDelayed(this, done ? pause() : FRAME);
        }

        private boolean animationsOff() {
            return !ValueAnimator.areAnimatorsEnabled();
        }

        /** Draws the whole wallpaper. The surface can already be gone, and then nothing happens. */
        private void paint(float dimming) {
            if (width == 0) return;
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    segments = WallpaperArt.draw(ConsoleWallpaper.this, canvas, width, height,
                            getResources().getDisplayMetrics().density, false,
                            Look.store(ConsoleWallpaper.this).getInt(DESIGN, 0), dimming > 0 ? dimmed : WallpaperArt.NONE, dimming);
                }
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }
    }
}
