package io.github.nokibanl.amberconsole;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import java.util.Random;

/**
 * The moving wallpaper, in two versions. Calm: now and then one segment dims and lights up again.
 * Lively: a light travels through the console all the time. During Red Alert the whole console pulses slowly.
 */
public class ConsoleWallpaper extends WallpaperService {
    /** What the user chose, in the file of Look. */
    static final String DESIGN = "moving_design", LIVELY = "moving_lively";
    /** One round of the lively version. All times are in milliseconds. */
    static final long LOOP = 12_000;
    /** A change every 10 seconds is calm and uses little power. */
    private static final long PAUSE = 9000;
    private static final long ALERT_PAUSE = 1200;
    /** The time between two images: the light glides, so it needs more of them. */
    private static final long CALM_FRAME = 60, LIVELY_FRAME = 33;
    /** Number of images in which a block dims and lights up again. This takes 1.4 seconds, so it is a slow pulse and never a flash. */
    private static final int STEPS = 24;
    /** How often the lively version pulses in one round during Red Alert: once in 2.4 seconds. */
    private static final int PULSES = 5;

    @Override
    public Engine onCreateEngine() {
        return new ConsoleEngine();
    }

    /** The lively movement at this moment. Also used by the example in the app. */
    static void lively(WallpaperArt.Motion motion, boolean alert) {
        motion.turn = SystemClock.uptimeMillis() % LOOP / (float) LOOP;
        motion.dimmed = alert ? WallpaperArt.ALL : WallpaperArt.NONE;
        motion.dimming = alert ? 0.25f - 0.25f * (float) Math.cos(2 * Math.PI * PULSES * motion.turn) : 0;
    }

    /** Saving power counts, and animations off is also how people ask for less motion. */
    static boolean mayMove(Context context) {
        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return ValueAnimator.areAnimatorsEnabled() && !power.isPowerSaveMode();
    }

    private class ConsoleEngine extends Engine implements Runnable, SharedPreferences.OnSharedPreferenceChangeListener {
        private final Handler handler = new Handler(Looper.getMainLooper());
        // Only chooses a block, so it does not have to be unpredictable
        private final Random random = new Random();
        private final WallpaperArt.Motion motion = new WallpaperArt.Motion();
        private int width, height, step, dimmed;
        // Read once per showing, because the lively version draws 30 times a second
        private boolean lively, alert, moving;
        private int design;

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
            still();
        }

        @Override
        public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            still();
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            handler.removeCallbacks(this);
            if (!visible) return;
            still();
            handler.postDelayed(this, lively ? LIVELY_FRAME : pause());
        }

        @Override
        public void onDestroy() {
            Look.store(ConsoleWallpaper.this).unregisterOnSharedPreferenceChangeListener(this);
            handler.removeCallbacks(this);
            super.onDestroy();
        }

        /** Reads the choices and shows the console without movement. */
        private void still() {
            SharedPreferences store = Look.store(ConsoleWallpaper.this);
            design = store.getInt(DESIGN, 0);
            lively = store.getBoolean(LIVELY, false);
            alert = Look.alert(ConsoleWallpaper.this);
            moving = mayMove(ConsoleWallpaper.this);
            step = 0;
            motion.dimmed = WallpaperArt.NONE;
            motion.turn = -1;
            // The lively version starts with its first image, else it would jump
            if (lively && moving) lively(motion, alert);
            paint();
        }

        @Override
        public void run() {
            if (!isVisible()) return;
            // Power saving can start at any moment, and asking now and then is enough
            if (!lively && step == 0 || lively && ++step % 60 == 0) {
                boolean before = moving;
                moving = mayMove(ConsoleWallpaper.this);
                if (before && !moving) still();
            }
            if (!moving) {
                handler.postDelayed(this, PAUSE);
            } else if (lively) {
                lively(motion, alert);
                paint();
                handler.postDelayed(this, LIVELY_FRAME);
            } else {
                calm();
            }
        }

        private void calm() {
            if (step == 0) dimmed = alert ? WallpaperArt.ALL : random.nextInt(Math.max(1, motion.total));
            step++;
            boolean done = step >= STEPS;
            motion.dimmed = done ? WallpaperArt.NONE : dimmed;
            motion.dimming = 0.6f * (float) Math.sin(Math.PI * step / STEPS);
            if (done) step = 0;
            paint();
            handler.postDelayed(this, done ? pause() : CALM_FRAME);
        }

        private long pause() {
            return alert ? ALERT_PAUSE : PAUSE;
        }

        /** Draws the whole wallpaper with the graphics chip. The surface can already be gone, and then nothing happens. */
        private void paint() {
            if (width == 0) return;
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockHardwareCanvas();
                if (canvas != null) {
                    motion.total = WallpaperArt.draw(ConsoleWallpaper.this, canvas, width, height,
                            getResources().getDisplayMetrics().density, false, design, motion);
                }
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }
    }
}
