package io.github.nokibanl.amberconsole;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.text.DecimalFormatSymbols;

/** A calculator in the style of the console, because the one of Samsung only takes over a few colours. */
public class CalculatorActivity extends Activity {
    /** Rows of keys, as the characters that Sum knows. C = clear, B = delete one, = answers. */
    private static final String[] ROWS = {"CB%/", "789*", "456-", "123+", "0.="};

    private String sum = "";
    private TextView line, answer;
    private TouchSound touch;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        touch = new TouchSound(this);
        if (state != null) sum = state.getString("sum", "");
        setContentView(build());
        show();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("sum", sum);
    }

    @Override
    protected void onDestroy() {
        touch.release();
        super.onDestroy();
    }

    private View build() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft() + dp(12), insets.getSystemWindowInsetTop() + dp(8),
                        insets.getSystemWindowInsetRight() + dp(12), insets.getSystemWindowInsetBottom() + dp(12));
                return insets;
            }
        });
        line = display(26, Palette.TEXT);
        answer = display(60, Palette.ACTIVE);
        // TalkBack reads a new answer by itself
        answer.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.8f));
        page.addView(answer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.2f));
        page.addView(new Frame(this), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        for (int row = 0; row < ROWS.length; row++) {
            LinearLayout keys = new LinearLayout(this);
            // Numbers and signs keep their place in languages that read from right to left
            keys.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            for (int i = 0; i < ROWS[row].length(); i++) {
                char key = ROWS[row].charAt(i);
                LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, key == '0' ? 2 : 1);
                if (i > 0) place.leftMargin = dp(4);
                keys.addView(key(key, i == 0, i == ROWS[row].length() - 1), place);
            }
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
            place.topMargin = dp(4);
            page.addView(keys, place);
        }
        return page;
    }

    private TextView display(float size, int color) {
        TextView view = new TextView(this);
        view.setTypeface(Console.font(this));
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        view.setGravity(Gravity.BOTTOM | Gravity.RIGHT);
        view.setTextDirection(View.TEXT_DIRECTION_LTR);
        view.setSingleLine(true);
        return view;
    }

    private Button key(final char key, boolean first, boolean last) {
        Button button = new Button(this);
        boolean number = Character.isDigit(key) || key == '.';
        int color = key == '=' ? Palette.ACTIVE : number ? Palette.BLOCK : key == 'C' || key == 'B' || key == '%' ? Palette.AUX : Palette.FRAME;
        float big = dp(28), small = dp(6);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        float left = first ? big : small, right = last ? big : small;
        shape.setCornerRadii(new float[] {left, left, right, right, right, right, left, left});
        button.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x66000000), shape, null));
        button.setStateListAnimator(null);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setTypeface(Console.font(this));
        button.setTextColor(Palette.ON_BLOCK);
        button.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 32);
        button.setText(key == 'B' ? "DEL" : shown(String.valueOf(key)));
        int name = name(key);
        if (name != 0) button.setContentDescription(getString(name));
        TouchSound.quiet(button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                touch.play();
                press(key);
            }
        });
        return button;
    }

    /** Names for TalkBack, for keys that are not a number. */
    private static int name(char key) {
        switch (key) {
            case 'C': return R.string.key_clear;
            case 'B': return R.string.key_delete;
            case '/': return R.string.key_divide;
            case '*': return R.string.key_times;
            case '-': return R.string.key_minus;
            case '+': return R.string.key_plus;
            case '=': return R.string.key_equals;
            default: return 0;
        }
    }

    private void press(char key) {
        if (key == 'C') {
            sum = "";
        } else if (key == 'B') {
            if (!sum.isEmpty()) sum = sum.substring(0, sum.length() - 1);
        } else if (key == '=') {
            BigDecimal result = Sum.solve(sum);
            if (result == null) {
                if (!sum.isEmpty()) answer.setText(R.string.sum_impossible);
                return;
            }
            // The answer becomes the start of the next sum. Very large ones cannot be typed further, so they stay an answer.
            String plain = result.stripTrailingZeros().toPlainString();
            if (plain.length() <= 20) sum = plain;
        } else {
            sum = Sum.press(sum, key);
        }
        show();
    }

    private void show() {
        line.setText(shown(sum));
        BigDecimal result = Sum.solve(sum);
        String text = result == null ? "" : result.stripTrailingZeros().toPlainString();
        if (text.length() > 20) text = result.round(new java.math.MathContext(10)).toString();
        // Long numbers get smaller, so that no digit falls off the screen
        answer.setTextSize(TypedValue.COMPLEX_UNIT_DIP, text.length() <= 10 ? 60 : text.length() <= 15 ? 42 : 30);
        line.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sum.length() <= 22 ? 26 : sum.length() <= 36 ? 18 : 12);
        answer.setText(shown(text));
    }

    /** Signs as people write them, with the decimal comma or point of the language. */
    private static String shown(String text) {
        return text.replace('*', '×').replace('/', '÷').replace('-', '−').replace('.', DecimalFormatSymbols.getInstance().getDecimalSeparator());
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** The bars between the display and the keys. */
    private static final class Frame extends View {
        Frame(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float density = getResources().getDisplayMetrics().density;
            canvas.scale(density, density);
            Console c = new Console(getContext(), canvas);
            float w = getWidth() / density;
            c.bar(0, 12, w, 14, new float[] {3, 1, 4, 2}, new int[] {Palette.FRAME, Palette.DEEP, Palette.FRAME, Palette.BLOCK}, true);
            c.bar(0, 30, w, 7, new float[] {2, 1, 5}, new int[] {Palette.DEEP, Palette.ACTIVE, Palette.AUX}, true);
        }
    }
}
