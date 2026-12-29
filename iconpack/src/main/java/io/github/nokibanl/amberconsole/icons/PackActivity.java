package io.github.nokibanl.amberconsole.icons;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** The only screen of an icon pack: how to use the icons, and a button to the app that applies them. */
public class PackActivity extends Activity {
    private static final String THEME_PARK = "com.samsung.android.themedesigner";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        final int space = Math.round(20 * getResources().getDisplayMetrics().density);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft() + space, insets.getSystemWindowInsetTop() + space,
                        insets.getSystemWindowInsetRight() + space, insets.getSystemWindowInsetBottom() + space);
                return insets;
            }
        });
        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(28);
        title.setTextColor(getColor(R.color.active));
        title.setAccessibilityHeading(true);
        page.addView(title);
        for (int line : new int[] {R.string.steps, R.string.about}) {
            TextView text = new TextView(this);
            text.setText(line);
            text.setTextSize(16);
            text.setLineSpacing(0, 1.2f);
            text.setTextColor(getColor(R.color.text));
            text.setPadding(0, space, 0, space);
            page.addView(text);
        }
        Button open = new Button(this);
        open.setText(R.string.open);
        open.setAllCaps(false);
        open.setTextColor(0xFF000000);
        open.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.frame)));
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                open();
            }
        });
        page.addView(open, 2);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF000000);
        scroll.addView(page);
        setContentView(scroll);
    }

    /** Theme Park, or else its page in the Galaxy Store. */
    private void open() {
        Intent app = getPackageManager().getLaunchIntentForPackage(THEME_PARK);
        try {
            startActivity(app != null ? app : new Intent(Intent.ACTION_VIEW, Uri.parse("samsungapps://ProductDetail/" + THEME_PARK)));
        } catch (ActivityNotFoundException e) {
            // Not a Samsung phone. Another launcher finds the icons by itself.
        }
    }
}
