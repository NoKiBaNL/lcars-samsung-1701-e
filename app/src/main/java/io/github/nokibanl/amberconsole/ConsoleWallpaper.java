package io.github.nokibanl.amberconsole;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import java.util.Random;

/** The moving wallpaper: now and then one segment dims and lights up again. */
public class ConsoleWallpaper extends WallpaperService {
    /** All times are in milliseconds. A change every 10 seconds is calm and uses little power. */
    private static final long PAUSE = 9000;
    private static final long FRAME = 60;
    /** Number of images in which one block dims and lights up again. */
    private static final int STEPS = 24;

    @Override
    public Engine onCreateEngine() {
        return new ConsoleEngine();
    }

    private class ConsoleEngine extends Engine implements Runnable {
        private final Handler handler = new Handler(Looper.getMainLooper());
        // Only chooses a block, so it does not have to be unpredictable
        private final Random random = new Random();
        private int width, height, segments, dimmed = -1, step;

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
            handler.postDelayed(this, PAUSE);
        }

        @Override
        public void onDestroy() {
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
                dimmed = random.nextInt(segments);
            }
            step++;
            paint(0.6f * (float) Math.sin(Math.PI * step / STEPS));
            boolean done = step >= STEPS;
            if (done) step = 0;
            handler.postDelayed(this, done ? PAUSE : FRAME);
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
                            getResources().getDisplayMetrics().density, false, dimming > 0 ? dimmed : -1, dimming);
                }
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }
    }
}
