package io.github.nokibanl.amberconsole;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;

/** The parts that all screens of this app are built from, so that they look and sound the same everywhere. */
final class Ui {
    private static final int RIPPLE = 0x66000000;
    private final Context context;
    private final TouchSound touch;

    Ui(Activity activity) {
        context = activity;
        touch = new TouchSound(activity);
    }

    /** Call this when the screen closes. */
    void release() {
        touch.release();
    }

    /** From dp to pixels. */
    int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Makes something a button, with the touch sound of this app instead of that of the phone. */
    void tap(View view, final View.OnClickListener action) {
        view.setSoundEffectsEnabled(false);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                touch.play();
                action.onClick(clicked);
            }
        });
    }

    /** The block of this style: round on the left, nearly straight on the right. */
    Button button(int color, View.OnClickListener action) {
        Button view = new Button(context);
        view.setTextColor(Palette.ON_BLOCK);
        view.setTypeface(Console.font(context));
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        view.setAllCaps(false);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        view.setPadding(dp(24), dp(8), dp(24), dp(8));
        view.setMinHeight(dp(52));
        press(view, shape(color, 26, 6));
        tap(view, action);
        return view;
    }

    /** Gives a button its shape, which darkens while it is pressed. */
    static void press(Button view, GradientDrawable shape) {
        view.setStateListAnimator(null);
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(RIPPLE), shape, null));
    }

    /** A block with one rounding on the left and one on the right, both in dp. */
    GradientDrawable shape(int color, float left, float right) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        float l = dp(left), r = dp(right);
        shape.setCornerRadii(new float[] {l, l, r, r, r, r, l, l});
        return shape;
    }

    /** Only a line around something. */
    GradientDrawable edge(int color) {
        GradientDrawable edge = new GradientDrawable();
        edge.setCornerRadius(dp(4));
        edge.setStroke(dp(2), color);
        return edge;
    }

    /** As wide as the screen, with some space above it in dp. */
    LinearLayout.LayoutParams wide(int top) {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.topMargin = dp(top);
        return place;
    }

    /** Keeps the content out of the camera cut-out and the system bars. The extra space is in dp. */
    void keepClear(View view, int sides, int top, int bottom) {
        final int extraSides = dp(sides), extraTop = dp(top), extraBottom = dp(bottom);
        view.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View changed, WindowInsets insets) {
                changed.setPadding(insets.getSystemWindowInsetLeft() + extraSides, insets.getSystemWindowInsetTop() + extraTop,
                        insets.getSystemWindowInsetRight() + extraSides, insets.getSystemWindowInsetBottom() + extraBottom);
                return insets;
            }
        });
    }
}
