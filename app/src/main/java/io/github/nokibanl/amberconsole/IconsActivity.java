package io.github.nokibanl.amberconsole;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Searches the icons, and shows which apps on this phone have none yet. */
public class IconsActivity extends Activity {
    /** Null until they are read. */
    private List<IconList.Entry> icons, missing;
    /** What the list shows now. */
    private List<IconList.Entry> shown = Collections.emptyList();
    private boolean showMissing;
    /** The number of apps on this phone. */
    private int apps;

    private final Rows rows = new Rows();
    private EditText search;
    private TextView note;
    private Button change, share;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) showMissing = state.getBoolean("missing");
        setContentView(build());
        show();
        load();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("missing", showMissing);
    }

    private View build() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft() + dp(20), insets.getSystemWindowInsetTop() + dp(16),
                        insets.getSystemWindowInsetRight() + dp(20), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        TextView title = text(28, Palette.ACTIVE);
        title.setText(R.string.icons);
        title.setAllCaps(true);
        title.setTypeface(Console.font(this));
        title.setAccessibilityHeading(true);
        page.addView(title);
        search = new EditText(this);
        search.setHint(R.string.search_icons);
        search.setTextColor(Palette.TEXT);
        search.setHintTextColor(Palette.AUX);
        search.setSingleLine(true);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable text) {
                show();
            }
        });
        page.addView(search, wide(8));
        change = button(Palette.FRAME, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showMissing = !showMissing;
                show();
            }
        });
        page.addView(change, wide(6));
        share = button(Palette.BLOCK, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareMissing();
            }
        });
        share.setText(R.string.share_missing);
        page.addView(share, wide(6));
        note = text(15, Palette.TEXT);
        page.addView(note, wide(10));
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setAdapter(rows);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                IconList.Entry entry = shown.get(position);
                if (entry.icon != 0) offer(entry);
            }
        });
        LinearLayout.LayoutParams rest = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1);
        rest.topMargin = dp(8);
        page.addView(list, rest);
        return page;
    }

    /** Asking Android for the names and icons of all apps takes a moment, so it happens beside the screen. */
    private void load() {
        new Thread("icons") {
            @Override
            public void run() {
                final int[] count = {0};
                List<IconList.Entry> all = new ArrayList<>(), without = new ArrayList<>();
                try {
                    all = IconList.all(IconsActivity.this);
                    without = IconList.missing(IconsActivity.this, count);
                } catch (IOException | XmlPullParserException e) {
                    // These files are inside the app, so this cannot happen on a good installation. The lists stay empty.
                }
                final List<IconList.Entry> newIcons = all, newMissing = without;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        icons = newIcons;
                        missing = newMissing;
                        apps = count[0];
                        show();
                    }
                });
            }
        }.start();
    }

    private void show() {
        change.setText(showMissing ? R.string.show_all : R.string.show_missing);
        search.setVisibility(showMissing ? View.GONE : View.VISIBLE);
        boolean ready = icons != null;
        share.setVisibility(showMissing && ready && !missing.isEmpty() ? View.VISIBLE : View.GONE);
        if (!ready) {
            note.setText(R.string.loading_title);
            return;
        }
        if (showMissing) {
            shown = missing;
            note.setText(missing.isEmpty() ? getString(R.string.missing_none) : getString(R.string.missing_count, apps - missing.size(), apps));
        } else {
            shown = IconList.search(icons, search.getText().toString());
            note.setText(shown.isEmpty() ? R.string.no_icons : R.string.icon_by_hand);
        }
        rows.notifyDataSetChanged();
    }

    /** Shows an icon large and offers to save it, because Theme Park can also pick an icon from the Gallery. */
    private void offer(final IconList.Entry entry) {
        ImageView view = new ImageView(this);
        view.setImageResource(entry.icon);
        view.setPadding(0, dp(24), 0, dp(8));
        view.setMinimumHeight(dp(140));
        new AlertDialog.Builder(this).setTitle(entry.name).setView(view)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.save_icon, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        save(entry);
                    }
                }).show();
    }

    private void save(final IconList.Entry entry) {
        new Thread("save") {
            @Override
            public void run() {
                int result = R.string.saved;
                try {
                    Bitmap image = BitmapFactory.decodeResource(getResources(), entry.icon);
                    Gallery.saveImage(IconsActivity.this, getResources().getResourceEntryName(entry.icon), image);
                } catch (IOException | RuntimeException e) {
                    result = R.string.failed;
                }
                final int message = result;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
                    }
                });
            }
        }.start();
    }

    /** The list only leaves the phone here, and Android first lets the user choose where to. */
    private void shareMissing() {
        StringBuilder list = new StringBuilder(getString(R.string.missing_title));
        for (IconList.Entry app : missing) list.append('\n').append(app.name).append(": ").append(app.component);
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, list.toString()), null));
    }

    private final class Rows extends BaseAdapter {
        @Override
        public int getCount() {
            return shown.size();
        }

        @Override
        public Object getItem(int position) {
            return shown.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View old, ViewGroup parent) {
            LinearLayout row = (LinearLayout) old;
            if (row == null) {
                row = new LinearLayout(IconsActivity.this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(dp(64));
                row.addView(new ImageView(IconsActivity.this), new LinearLayout.LayoutParams(dp(48), dp(48)));
                TextView name = text(18, Palette.TEXT);
                name.setPadding(dp(16), 0, 0, 0);
                row.addView(name);
            }
            IconList.Entry entry = shown.get(position);
            ImageView icon = (ImageView) row.getChildAt(0);
            if (entry.icon != 0) icon.setImageResource(entry.icon);
            else icon.setImageDrawable(entry.own);
            ((TextView) row.getChildAt(1)).setText(entry.name);
            return row;
        }
    }

    private TextView text(float size, int color) {
        TextView view = new TextView(this);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(color);
        return view;
    }

    private Button button(int color, View.OnClickListener action) {
        Button view = new Button(this);
        view.setTypeface(Console.font(this));
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        view.setTextColor(Palette.ON_BLOCK);
        view.setAllCaps(false);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        view.setPadding(dp(24), dp(8), dp(24), dp(8));
        view.setMinHeight(dp(52));
        view.setStateListAnimator(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        float big = dp(26), small = dp(6);
        shape.setCornerRadii(new float[] {big, big, small, small, small, small, big, big});
        view.setBackground(shape);
        view.setOnClickListener(action);
        return view;
    }

    private LinearLayout.LayoutParams wide(int top) {
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.topMargin = dp(top);
        return place;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
