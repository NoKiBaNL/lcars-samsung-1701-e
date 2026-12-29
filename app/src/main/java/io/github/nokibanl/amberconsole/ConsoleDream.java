package io.github.nokibanl.amberconsole;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.service.dreams.DreamService;
import android.view.View;

import java.util.Date;

/** The screen saver. Everything moves a little every minute, so no shape burns into the screen. */
public class ConsoleDream extends DreamService {
    private Face face;
    private final BroadcastReceiver tick = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            face.invalidate();
        }
    };

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        face = new Face(this);
        setContentView(face);
        // Only the system can send this action, and it arrives once a minute
        registerReceiver(tick, new IntentFilter(Intent.ACTION_TIME_TICK));
    }

    @Override
    public void onDetachedFromWindow() {
        unregisterReceiver(tick);
        super.onDetachedFromWindow();
    }

    static final class Face extends View {
        Face(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float density = getResources().getDisplayMetrics().density;
            DreamArt.draw(getContext(), canvas, getWidth(), getHeight(), density, new Date());
        }
    }
}
