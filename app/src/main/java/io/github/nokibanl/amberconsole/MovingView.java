package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;

/** Something in the app that moves. While it is scrolled off the screen it only looks now and then whether it is back. */
abstract class MovingView extends View {
    private static final long AWAY = 400;
    private final Rect visible = new Rect();

    MovingView(Context context) {
        super(context);
    }

    /** Draws one image and returns after how many milliseconds the next one must come. */
    abstract long draw(Canvas canvas, long now, boolean allowed);

    @Override
    protected void onDraw(Canvas canvas) {
        long next = draw(canvas, SystemClock.uptimeMillis(), MotionPermission.given(getContext()));
        // Android also draws the parts of a scrolling page that nobody sees
        postInvalidateDelayed(getGlobalVisibleRect(visible) ? next : Math.max(next, AWAY));
    }

    /** Decorative bars through which a light travels. */
    abstract static class Bars extends MovingView {
        private static final long FRAME = 33, ROUND = 6000, STILL = 5000;
        private int total;

        Bars(Context context) {
            super(context);
            // Only decoration, so TalkBack skips it
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        /** Draws the shapes. All sizes are in dp. */
        abstract void shapes(Console console, float width);

        @Override
        long draw(Canvas canvas, long now, boolean allowed) {
            float density = getResources().getDisplayMetrics().density;
            canvas.scale(density, density);
            Console console = new Console(getContext(), canvas);
            if (allowed) console.signal = now % ROUND / (float) ROUND;
            console.total = total;
            shapes(console, getWidth() / density);
            total = console.segments();
            return allowed ? FRAME : STILL;
        }
    }

    /** The moving wallpaper at a small size. */
    static final class Example extends MovingView {
        /** Shorter than on the real wallpaper, so that nobody has to wait to see what it does. */
        private static final long SHORT_REST = 900;
        private final Movement movement;
        private final int design;
        private final float shrink;

        /** @param shrink how much smaller this is than the screen */
        Example(Context context, int design, boolean lively, float shrink) {
            super(context);
            this.design = design;
            this.shrink = shrink;
            movement = new Movement(lively, Look.alert(context), SystemClock.uptimeMillis(), SHORT_REST);
        }

        @Override
        long draw(Canvas canvas, long now, boolean allowed) {
            long stay = movement.at(now, allowed);
            movement.motion.total = WallpaperArt.draw(getContext(), canvas, getWidth(), getHeight(),
                    getResources().getDisplayMetrics().density * shrink, false, design, movement.motion);
            return stay;
        }
    }
}
