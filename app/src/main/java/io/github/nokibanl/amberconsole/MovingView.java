package io.github.nokibanl.amberconsole;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;

/** A decoration in the app through which the light travels. It draws nothing while it is not on the screen. */
abstract class MovingView extends View {
    private static final long FRAME = 33, ROUND = 6000;
    private int total;

    MovingView(Context context) {
        super(context);
        // Only decoration, so TalkBack skips it
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** Draws the shapes. All sizes are in dp. */
    abstract void draw(Console console, float width);

    @Override
    protected void onDraw(Canvas canvas) {
        float density = getResources().getDisplayMetrics().density;
        boolean moving = ConsoleWallpaper.mayMove(getContext());
        canvas.scale(density, density);
        Console console = new Console(getContext(), canvas);
        if (moving) console.signal = SystemClock.uptimeMillis() % ROUND / (float) ROUND;
        console.total = total;
        draw(console, getWidth() / density);
        total = console.segments();
        // Android only calls onDraw again for a view that shows, so this stops by itself
        if (moving) postInvalidateDelayed(FRAME);
    }
}
