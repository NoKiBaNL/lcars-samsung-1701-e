package io.github.nokibanl.amberconsole;

import android.app.Application;

/** Android starts this before every widget, tile, wallpaper and screen, so all of them have the right colours. */
public class AmberConsole extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Look.load(this);
    }
}
