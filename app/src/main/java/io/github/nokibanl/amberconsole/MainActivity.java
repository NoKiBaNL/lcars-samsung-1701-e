package io.github.nokibanl.amberconsole;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.StatusBarManager;
import android.app.WallpaperManager;
import android.app.role.RoleManager;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** The only screen: everything you can set, from top to bottom. */
public class MainActivity extends Activity {
    /** Sent by the agenda widget. Other apps could send it too, but then only Android's own question appears. */
    static final String ASK_CALENDAR = "calendar";
    private static final String THEME_PARK = "com.samsung.android.themedesigner";
    private static final int CALENDAR = 1, RANKS = 2;
    /** Raise this after an important change to terms.txt, and everyone gets the question again. */
    private static final int TERMS_VERSION = 1;

    /** The column that all parts are added to. */
    private LinearLayout page;
    private TouchSound touch;
    /** The sound that plays now, or null. */
    private MediaPlayer player;
    /** The design that the buttons under the wallpapers set. */
    private int design;
    /** The colours that this screen was built with. */
    private int shown;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        touch = new TouchSound(this);
        if (state != null) design = state.getInt("design");
        build();
        if (!agreed()) askAgreement();
        else if (state == null && getIntent().getBooleanExtra(ASK_CALENDAR, false) && !Agenda.allowed(this)) askCalendar();
    }

    /** A button in the quick panel can have changed the colours while this screen was open. */
    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus && shown != Look.current(this)) rebuild();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("design", design);
    }

    @Override
    protected void onStop() {
        super.onStop();
        silence();
    }

    private SharedPreferences agreement() {
        return getSharedPreferences("agreement", MODE_PRIVATE);
    }

    private boolean agreed() {
        return agreement().getInt("terms", 0) >= TERMS_VERSION;
    }

    /** Shows the terms before the first use. Without agreement the app closes. */
    private void askAgreement() {
        new AlertDialog.Builder(this).setTitle(R.string.terms).setMessage(read(getResources().openRawResource(R.raw.terms)))
                .setCancelable(false)
                .setPositiveButton(R.string.agree, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        agreement().edit().putInt("terms", TERMS_VERSION).apply();
                    }
                })
                .setNegativeButton(R.string.disagree, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                }).show();
    }

    @Override
    protected void onDestroy() {
        touch.release();
        super.onDestroy();
    }

    /** Builds the whole screen. It is short enough to simply build again after a change. */
    private void build() {
        shown = Look.current(this);
        final ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(16), dp(20), dp(32));
        scroll.addView(page);
        // Keeps the content out of the camera cut-out and the navigation bar
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });

        TextView title = text(R.string.app_name, 40, Palette.ACTIVE, true);
        title.setAllCaps(true);
        heading(title);
        page.addView(new Bar(this), size(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));
        text(R.string.intro, 16, Palette.TEXT, false);

        look();
        wallpapers();
        calls();
        icons();
        widgets();
        sounds();
        samsungApps();
        section(R.string.screensaver);
        text(R.string.screensaver_text, 16, Palette.TEXT, false);
        button(R.string.open_settings, Palette.AUX, open(new Intent(Settings.ACTION_DREAM_SETTINGS)));
        more();
        colours();
        about();
        setContentView(scroll);
    }

    /** The colours, Red Alert and the buttons for the quick panel. */
    private void look() {
        section(R.string.look);
        text(R.string.look_text, 16, Palette.TEXT, false);
        final boolean alert = Look.alert(this);
        for (int i = 0; i < Palette.CHOICES; i++) {
            final int scheme = i;
            boolean chosen = !alert && Look.scheme(this) == i;
            String name = getString(Look.NAMES[i]);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(52));
            row.setPadding(dp(12), 0, dp(12), 0);
            row.setBackground(edge(chosen ? Palette.ACTIVE : Palette.SURFACE));
            row.addView(new Sample(this, i), size(dp(120), dp(28)));
            TextView label = new TextView(this);
            label.setText(chosen ? getString(R.string.scheme_chosen, name) : name);
            label.setTextColor(chosen ? Palette.ACTIVE : Palette.TEXT);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            label.setPadding(dp(16), 0, 0, 0);
            row.addView(label);
            tap(row, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Look.choose(MainActivity.this, scheme);
                    rebuild();
                }
            });
            page.addView(row, spaced(6));
        }
        text(R.string.alert_text, 16, Palette.TEXT, false);
        button(alert ? R.string.alert_off : R.string.alert_on, Palette.FRAME, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Look.setAlert(MainActivity.this, !alert);
                rebuild();
            }
        });
        heading(text(R.string.tiles, 22, Palette.ACTIVE, true));
        text(R.string.tiles_text, 16, Palette.TEXT, false);
        tile(Tiles.Alert.class, R.string.red_alert, R.drawable.tile_alert, Palette.BLOCK);
        tile(Tiles.Colours.class, R.string.tile_colours, R.drawable.tile_colours, Palette.AUX);
        tile(Tiles.Calculator.class, R.string.calculator, R.drawable.tile_calculator, Palette.DEEP);
        heading(text(R.string.alert_auto, 22, Palette.ACTIVE, true));
        steps(R.array.alert_steps);
    }

    /** Asks Android to add a button to the quick panel. */
    private void tile(final Class<?> type, final int name, final int icon, int color) {
        button(name, color, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                StatusBarManager bar = getSystemService(StatusBarManager.class);
                bar.requestAddTileService(new ComponentName(MainActivity.this, type), getString(name), Icon.createWithResource(MainActivity.this, icon),
                        new Executor() {
                            @Override
                            public void execute(Runnable command) {
                                runOnUiThread(command);
                            }
                        }, new Consumer<Integer>() {
                            @Override
                            public void accept(Integer result) {
                                if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED
                                        || result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) say(R.string.tile_added);
                            }
                        });
            }
        });
    }

    /** Small examples of every design, made by the same code as the real wallpapers. */
    private void wallpapers() {
        section(R.string.wallpapers);
        text(R.string.design_text, 16, Palette.TEXT, false);
        String[] names = getResources().getStringArray(R.array.designs);
        LinearLayout row = new LinearLayout(this);
        for (int i = 0; i < WallpaperArt.DESIGNS; i++) {
            final int number = i;
            ImageView view = example(false, i, 76);
            view.setContentDescription(getString(design == i ? R.string.design_chosen : R.string.design_name, names[i]));
            view.setForeground(edge(design == i ? Palette.ACTIVE : Palette.SURFACE));
            tap(view, new View.OnClickListener() {
                @Override
                public void onClick(View clicked) {
                    design = number;
                    rebuild();
                }
            });
            row.addView(view, beside(view));
        }
        HorizontalScrollView designs = new HorizontalScrollView(this);
        designs.addView(row);
        page.addView(designs, spaced(12));
        row = new LinearLayout(this);
        for (int i = 0; i < 2; i++) {
            ImageView view = example(i == 1, design, 140);
            view.setContentDescription(getString(i == 0 ? R.string.home_wallpaper : R.string.lock_wallpaper));
            view.setForeground(edge(Palette.SURFACE));
            row.addView(view, beside(view));
        }
        page.addView(row, spaced(12));
        button(R.string.set_home, Palette.FRAME, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setWallpaper(false);
            }
        });
        button(R.string.set_lock, Palette.BLOCK, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setWallpaper(true);
            }
        });
        button(R.string.save_wallpapers, Palette.DEEP, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Point screen = screen();
                work(R.string.saved, new Work() {
                    @Override
                    public void run() throws IOException {
                        Gallery.saveWallpapers(MainActivity.this, design, screen.x, screen.y);
                    }
                });
            }
        });
        heading(text(R.string.moving, 22, Palette.ACTIVE, true));
        text(R.string.moving_text, 16, Palette.TEXT, false);
        Point screen = screen();
        int width = dp(140), height = Math.round((float) width * screen.y / screen.x);
        View example = new Example(this, design, (float) width / screen.x);
        example.setContentDescription(getString(R.string.moving_example));
        example.setForeground(edge(Palette.SURFACE));
        page.addView(example, size(width, height));
        ((LinearLayout.LayoutParams) example.getLayoutParams()).topMargin = dp(12);
        moving(R.string.set_lively, true, Palette.FRAME);
        moving(R.string.set_calm, false, Palette.AUX);
    }

    /** Opens the screen of Android that sets a moving wallpaper. */
    private void moving(int label, final boolean lively, int color) {
        button(label, color, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Look.store(MainActivity.this).edit().putInt(ConsoleWallpaper.DESIGN, design).putBoolean(ConsoleWallpaper.LIVELY, lively).apply();
                start(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
                        .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(MainActivity.this, ConsoleWallpaper.class)));
            }
        });
    }

    /** A wallpaper at a small size. */
    private ImageView example(boolean lock, int number, int widthInDp) {
        Point screen = screen();
        int width = dp(widthInDp), height = Math.round((float) width * screen.y / screen.x);
        Bitmap small = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        WallpaperArt.draw(this, new Canvas(small), width, height, getResources().getDisplayMetrics().density * width / screen.x, lock, number,
                WallpaperArt.STILL);
        ImageView view = new ImageView(this);
        view.setImageBitmap(small);
        return view;
    }

    private LinearLayout.LayoutParams beside(ImageView view) {
        LinearLayout.LayoutParams place = size(view.getDrawable().getIntrinsicWidth(), view.getDrawable().getIntrinsicHeight());
        place.setMarginEnd(dp(10));
        return place;
    }

    private void setWallpaper(final boolean lock) {
        final Point screen = screen();
        work(R.string.wallpaper_done, new Work() {
            @Override
            public void run() throws IOException {
                Wallpapers.set(MainActivity.this, lock, design, screen.x, screen.y);
            }
        });
    }

    private Point screen() {
        Point screen = new Point();
        // The real size, including the parts behind the system bars
        getWindowManager().getDefaultDisplay().getRealSize(screen);
        // The home screen of a phone stays upright, also when this app is used on its side
        if (getResources().getConfiguration().smallestScreenWidthDp < 600 && screen.x > screen.y) screen.set(screen.y, screen.x);
        return screen;
    }

    /**
     * The Phone app keeps doing the calling and only gets another background. An app that takes over
     * the whole call screen would also be responsible for emergency calls, which is not worth the risk.
     */
    private void calls() {
        section(R.string.calls);
        text(R.string.calls_text, 16, Palette.TEXT, false);
        final Point screen = screen();
        int width = dp(130), height = Math.round((float) width * screen.y / screen.x);
        Bitmap small = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        CallArt.draw(this, new Canvas(small), width, height, getResources().getDisplayMetrics().density * width / screen.x,
                getString(R.string.call_title), 1, 0);
        ImageView view = new ImageView(this);
        view.setImageBitmap(small);
        view.setContentDescription(getString(R.string.call_preview));
        page.addView(view, size(width, height));
        video(R.string.save_call_video, R.raw.call, "call", Palette.FRAME);
        video(R.string.save_call_ranks, R.raw.call_ranks, "ranks", Palette.AUX);
        video(R.string.save_call_admiral, R.raw.call_admiral, "admiral", Palette.ACTIVE);
        still(R.string.save_call_image, "call", R.string.call_title, Palette.BLOCK);
        still(R.string.save_call_admiral_image, "admiral", 0, Palette.DEEP);
        text(R.string.call_colours, 14, Palette.TEXT, false);
        steps(R.array.call_steps);
        button(R.string.open_phone, Palette.AUX, open(new Intent(Intent.ACTION_DIAL)));
        ranks();
    }

    /** A button that puts a still background in the Gallery. Without a title it gets the highest rank. */
    private void still(int label, final String name, final int title, int color) {
        final Point screen = screen();
        button(label, color, new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                work(R.string.call_saved, new Work() {
                    @Override
                    public void run() throws IOException {
                        Gallery.saveCallImage(MainActivity.this, name, title == 0 ? Ranks.ADMIRAL : getString(title), screen.x, screen.y);
                    }
                });
            }
        });
    }

    /** A button that puts one of the videos in the Gallery. */
    private void video(int title, final int file, final String name, int color) {
        button(title, color, new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                work(R.string.call_saved, new Work() {
                    @Override
                    public void run() throws IOException {
                        Gallery.saveVideo(MainActivity.this, file, name);
                    }
                });
            }
        });
    }

    /** The notification with rank and name. It is off until the user asks for it. */
    private void ranks() {
        final boolean on = Ranks.active(this);
        text(on ? R.string.ranks_on : R.string.ranks_text, 16, Palette.TEXT, false);
        button(on ? R.string.ranks_stop : R.string.ranks_start, on ? Palette.DEEP : Palette.FRAME, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (on) {
                    Ranks.set(MainActivity.this, false);
                    rebuild();
                } else {
                    // Android skips the questions that were already answered with yes
                    requestPermissions(new String[] {Manifest.permission.READ_CONTACTS, "android.permission.POST_NOTIFICATIONS"}, RANKS);
                }
            }
        });
    }

    /** The second step for the ranks: Android asks whether this app may know about calls. */
    private void askRole() {
        if (!Ranks.mayReadContacts(this)) {
            say(R.string.ranks_denied);
        } else if (Ranks.hasRole(this)) {
            finishRanks();
        } else {
            RoleManager roles = (RoleManager) getSystemService(ROLE_SERVICE);
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), RANKS);
            } else {
                say(R.string.not_here);
            }
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == RANKS) finishRanks();
    }

    private void finishRanks() {
        boolean allowed = Ranks.hasRole(this);
        Ranks.set(this, allowed);
        if (!allowed) say(R.string.ranks_denied);
        rebuild();
    }

    /** One UI has no setting for icon packs, so this part explains the way through Theme Park. */
    private void icons() {
        section(R.string.icons);
        text(R.string.icons_text, 16, Palette.TEXT, false);
        GridLayout grid = new GridLayout(this);
        // Only decoration, so TalkBack can skip it
        grid.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        int[] samples = {R.drawable.ic_phone, R.drawable.ic_whatsapp, R.drawable.ic_camera, R.drawable.ic_spotify, R.drawable.ic_calendar,
                R.drawable.ic_digid, R.drawable.ic_ns, R.drawable.ic_buienradar, R.drawable.ic_settings, R.drawable.ic_home_assistant};
        grid.setColumnCount(5);
        for (int sample : samples) {
            ImageView view = new ImageView(this);
            view.setImageResource(sample);
            GridLayout.LayoutParams place = new GridLayout.LayoutParams();
            place.width = place.height = dp(48);
            place.setMargins(0, 0, dp(12), dp(12));
            grid.addView(view, place);
        }
        page.addView(grid, spaced(12));
        text(R.string.icons_colours, 16, Palette.TEXT, false);
        button(R.string.open_icons, Palette.BLOCK, open(new Intent(this, IconsActivity.class)));
        steps(R.array.icon_steps);
        button(R.string.open_theme_park, Palette.FRAME, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent app = getPackageManager().getLaunchIntentForPackage(THEME_PARK);
                start(app != null ? app : new Intent(Intent.ACTION_VIEW, Uri.parse("samsungapps://ProductDetail/" + THEME_PARK)));
            }
        });
    }

    /** One button per widget, and the two things that widgets can need: a place and the calendar. */
    private void widgets() {
        section(R.string.widgets);
        text(R.string.widgets_text, 16, Palette.TEXT, false);
        int[] names = {R.string.widget_clock, R.string.widget_small_clock, R.string.widget_battery, R.string.widget_agenda,
                R.string.widget_weather, R.string.widget_shortcuts, R.string.widget_bar};
        int[] colors = {Palette.FRAME, Palette.BLOCK, Palette.AUX, Palette.DEEP};
        for (int i = 0; i < names.length; i++) {
            final Class<?> type = ConsoleWidget.ALL[i];
            button(names[i], colors[i % colors.length], new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    AppWidgetManager manager = AppWidgetManager.getInstance(MainActivity.this);
                    if (!manager.isRequestPinAppWidgetSupported()
                            || !manager.requestPinAppWidget(new ComponentName(MainActivity.this, type), null, null)) say(R.string.pin_by_hand);
                }
            });
        }
        String place = Weather.place(this);
        TextView current = text(R.string.place_text, 16, Palette.TEXT, false);
        if (place != null) current.setText(getString(R.string.place_now, place));
        button(R.string.choose_place, Palette.ACTIVE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                askPlace();
            }
        });
        text(Agenda.allowed(this) ? R.string.calendar_on : R.string.calendar_off, 16, Palette.TEXT, false);
        if (!Agenda.allowed(this)) {
            button(R.string.allow_calendar, Palette.ACTIVE, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    askCalendar();
                }
            });
        }
    }

    private void askCalendar() {
        requestPermissions(new String[] {Manifest.permission.READ_CALENDAR}, CALENDAR);
    }

    @Override
    public void onRequestPermissionsResult(int request, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(request, permissions, results);
        if (request == RANKS) askRole();
        if (request != CALENDAR) return;
        // After two refusals Android stops asking, so say where it can still be changed
        if (!Agenda.allowed(this)) say(R.string.calendar_denied);
        ConsoleWidget.showAll(this);
        build();
    }

    /** Says where the name goes before anything is sent. */
    private void askPlace() {
        final EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setHint(R.string.place_hint);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        new AlertDialog.Builder(this).setTitle(R.string.choose_place).setMessage(R.string.place_privacy).setView(field)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        final String name = field.getText().toString().trim();
                        if (name.isEmpty()) return;
                        work(R.string.place_done, new Work() {
                            @Override
                            public void run() throws IOException, JSONException {
                                if (!Weather.choose(MainActivity.this, name)) throw new Unknown();
                                RefreshJob.plan(MainActivity.this);
                                ConsoleWidget.showAll(MainActivity.this);
                            }
                        });
                    }
                }).show();
    }

    /** Every sound can be heard before it is added to the phone. */
    private void sounds() {
        section(R.string.sounds);
        text(R.string.sounds_text, 16, Palette.TEXT, false);
        for (int i = 0; i < Sounds.FILES.length; i++) {
            final int file = Sounds.FILES[i];
            Button play = button(Sounds.NAMES[i], Palette.DEEP, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    silence();
                    player = MediaPlayer.create(MainActivity.this, file);
                    if (player != null) player.start();
                }
            });
            play.setContentDescription(getString(R.string.play, getString(Sounds.NAMES[i])));
        }
        final boolean installed = Sounds.installed(this);
        button(installed ? R.string.remove_sounds : R.string.add_sounds, Palette.FRAME, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                work(installed ? R.string.sounds_removed : R.string.sounds_added, new Work() {
                    @Override
                    public void run() throws IOException {
                        if (installed) Sounds.remove(MainActivity.this);
                        else Sounds.install(MainActivity.this);
                    }
                });
            }
        });
        if (installed) {
            button(R.string.choose_sounds, Palette.BLOCK, open(new Intent(Settings.ACTION_SOUND_SETTINGS)));
            button(R.string.message_sound, Palette.AUX, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openMessageSound();
                }
            });
        }
        steps(R.array.sound_steps);
    }

    /** What the other apps of Samsung can take over, and what this app offers where they cannot. */
    private void samsungApps() {
        section(R.string.samsung_apps);
        text(R.string.samsung_apps_text, 16, Palette.TEXT, false);
        steps(R.array.palette_steps);
        for (String line : getResources().getStringArray(R.array.samsung_apps)) text(0, 15, Palette.TEXT, false).setText(line);
        button(R.string.open_calculator, Palette.FRAME, open(new Intent(this, CalculatorActivity.class)));
        TextView panel = text(R.string.quick_panel, 22, Palette.ACTIVE, true);
        heading(panel);
        text(R.string.quick_panel_text, 16, Palette.TEXT, false);
        button(R.string.save_panel, Palette.BLOCK, new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                work(R.string.call_saved, new Work() {
                    @Override
                    public void run() throws IOException {
                        Gallery.savePanel(MainActivity.this);
                    }
                });
            }
        });
        steps(R.array.panel_steps);
        heading(text(R.string.side_panel, 22, Palette.ACTIVE, true));
        text(R.string.side_panel_text, 16, Palette.TEXT, false);
        steps(R.array.side_panel_steps);
    }

    /** Opens the notification settings of the messages app, where its sound can be chosen. */
    private void openMessageSound() {
        String messages = android.provider.Telephony.Sms.getDefaultSmsPackage(this);
        start(messages == null ? new Intent(Settings.ACTION_SOUND_SETTINGS)
                : new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", messages));
    }

    /** Stops the sound and gives the player back to Android. */
    private void silence() {
        if (player != null) player.release();
        player = null;
    }

    /** The parts of One UI that Good Lock changes and that only take a colour. */
    private void more() {
        section(R.string.more);
        text(R.string.more_text, 16, Palette.TEXT, false);
        steps(R.array.more_steps);
    }

    /** The colour codes to fill in by hand, because no app may change One UI itself. */
    private void colours() {
        section(R.string.colours);
        text(R.string.colours_text, 16, Palette.TEXT, false);
        steps(R.array.colour_steps);
        String[] rows = getResources().getStringArray(R.array.colours);
        for (String line : rows) {
            // A line without a colour is the name of a group
            final String[] part = line.split("\\|");
            if (part.length == 1) {
                TextView group = text(0, 22, Palette.ACTIVE, true);
                group.setText(part[0]);
                heading(group);
                continue;
            }
            final int color = Palette.named(part[1]);
            final String code = String.format("#%06X", color & 0xFFFFFF);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            View sample = new View(this);
            GradientDrawable block = shape(color);
            block.setStroke(dp(1), Palette.DEEP);
            sample.setBackground(block);
            LinearLayout.LayoutParams place = size(dp(56), dp(32));
            place.setMarginEnd(dp(14));
            row.addView(sample, place);
            TextView label = new TextView(this);
            label.setText(part[0] + "\n" + code);
            label.setTextColor(Palette.TEXT);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            row.addView(label);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(ClipData.newPlainText(part[0], code));
                }
            });
            page.addView(row, spaced(4));
        }
    }

    private void about() {
        section(R.string.about);
        text(R.string.about_text, 15, Palette.TEXT, false);
        text(R.string.credits, 15, Palette.TEXT, false);
        text(R.string.rights, 15, Palette.TEXT, false);
        document(R.string.terms, R.raw.terms, Palette.BLOCK);
        document(R.string.licences, R.raw.licenses, Palette.AUX);
    }

    /** A button that shows a text file. */
    private void document(final int title, final int file, int color) {
        button(title, color, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(MainActivity.this).setTitle(title).setMessage(read(getResources().openRawResource(file)))
                        .setPositiveButton(android.R.string.ok, null).show();
            }
        });
    }

    /** Reads a whole text file and closes it. */
    private static String read(InputStream file) {
        try (InputStream in = file) {
            ByteArrayOutputStream all = new ByteArrayOutputStream();
            byte[] part = new byte[4096];
            for (int read; (read = in.read(part)) > 0; ) all.write(part, 0, read);
            return all.toString("UTF-8");
        } catch (IOException e) {
            return "";
        }
    }

    // Helpers

    /** Something that takes time or can fail. */
    private interface Work {
        void run() throws IOException, JSONException;
    }

    /** The place does not exist. Kept apart from a lost connection, because the user can solve this one. */
    @SuppressWarnings("serial")
    private static final class Unknown extends IOException {}

    /** Runs work off the main thread, so the screen never freezes, and tells how it ended. */
    private void work(final int done, final Work work) {
        new Thread("work") {
            @Override
            public void run() {
                int message = done;
                try {
                    work.run();
                } catch (Unknown e) {
                    message = R.string.place_unknown;
                } catch (IOException | JSONException | RuntimeException e) {
                    message = R.string.failed;
                }
                final int result = message;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        say(result);
                        if (!isFinishing() && !isDestroyed()) rebuild();
                    }
                });
            }
        }.start();
    }

    /** Shows the new state and stays at the same place on the page. */
    private void rebuild() {
        View old = (View) page.getParent();
        final int position = old.getScrollY();
        build();
        final View scroll = (View) page.getParent();
        scroll.post(new Runnable() {
            @Override
            public void run() {
                scroll.scrollTo(0, position);
            }
        });
    }

    private void say(int message) {
        Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show();
    }

    private View.OnClickListener open(final Intent intent) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                start(intent);
            }
        };
    }

    /** Not every phone has every screen, so a missing one gives a message and not a crash. */
    private void start(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            say(R.string.not_here);
        }
    }

    private void section(int name) {
        TextView title = text(name, 28, Palette.ACTIVE, true);
        title.setAllCaps(true);
        ((LinearLayout.LayoutParams) title.getLayoutParams()).topMargin = dp(40);
        heading(title);
        View line = new View(this);
        line.setBackgroundColor(Palette.FRAME);
        page.addView(line, size(ViewGroup.LayoutParams.MATCH_PARENT, dp(6)));
    }

    /** Lets people with TalkBack jump from part to part. */
    private void heading(TextView view) {
        view.setAccessibilityHeading(true);
    }

    private void steps(int list) {
        String[] steps = getResources().getStringArray(list);
        for (int i = 0; i < steps.length; i++) {
            text(0, 16, Palette.TEXT, false).setText(String.format(java.util.Locale.getDefault(), "%d.  %s", i + 1, steps[i]));
        }
    }

    /** Adds a line of text. Use 0 as string to fill in the text afterwards. */
    private TextView text(int string, float size, int color, boolean display) {
        TextView view = new TextView(this);
        if (string != 0) view.setText(string);
        view.setTextColor(color);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        if (display) view.setTypeface(Console.font(this));
        else view.setLineSpacing(0, 1.2f);
        page.addView(view, spaced(12));
        return view;
    }

    private Button button(int string, int color, final View.OnClickListener action) {
        Button view = new Button(this);
        view.setText(string);
        view.setTextColor(Palette.ON_BLOCK);
        view.setTypeface(Console.font(this));
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        view.setAllCaps(false);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        view.setPadding(dp(24), dp(8), dp(24), dp(8));
        view.setMinHeight(dp(52));
        view.setStateListAnimator(null);
        view.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x66000000), shape(color), null));
        tap(view, action);
        page.addView(view, spaced(6));
        return view;
    }

    /** Makes something a button, with the touch sound of this app. */
    private void tap(View view, final View.OnClickListener action) {
        TouchSound.quiet(view);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View clicked) {
                touch.play();
                action.onClick(clicked);
            }
        });
    }

    /** Only a line around something. */
    private GradientDrawable edge(int color) {
        GradientDrawable edge = new GradientDrawable();
        edge.setCornerRadius(dp(4));
        edge.setStroke(dp(2), color);
        return edge;
    }

    /** The block of this style: round on the left, nearly straight on the right. */
    private GradientDrawable shape(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        float big = dp(26), small = dp(6);
        shape.setCornerRadii(new float[] {big, big, small, small, small, small, big, big});
        return shape;
    }

    private LinearLayout.LayoutParams size(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private LinearLayout.LayoutParams spaced(int top) {
        LinearLayout.LayoutParams params = size(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(top);
        return params;
    }

    /** From dp to pixels. */
    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** The colours of a scheme as one bar. */
    private static final class Sample extends View {
        private final int[] colors;

        Sample(Context context, int scheme) {
            super(context);
            colors = Palette.sample(scheme);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float density = getResources().getDisplayMetrics().density;
            canvas.scale(density, density);
            new Console(getContext(), canvas).bar(0, 0, getWidth() / density, getHeight() / density, new float[] {4, 3, 2, 2, 2}, colors, true);
        }
    }

    /** The decoration under the title. */
    private static final class Bar extends MovingView {
        Bar(Context context) {
            super(context);
        }

        @Override
        void draw(Console c, float w) {
            c.elbowUp(44, 56, 0, 18, w * 0.4f, 28, 14, Palette.FRAME);
            c.bar(w * 0.4f + 4, 0, w * 0.6f - 4, 18, new float[] {1, 4, 3}, new int[] {Palette.DEEP, Palette.FRAME, Palette.BLOCK}, true);
            c.bar(78, 25, w - 78, 9, new float[] {3, 1, 5}, new int[] {Palette.DEEP, Palette.ACTIVE, Palette.AUX}, true);
        }
    }

    /** The moving wallpaper at a small size, in the lively version. */
    private static final class Example extends View {
        private final WallpaperArt.Motion motion = new WallpaperArt.Motion();
        private final int design;
        private final float shrink;

        /** @param shrink how much smaller this is than the screen */
        Example(Context context, int design, float shrink) {
            super(context);
            this.design = design;
            this.shrink = shrink;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean moving = ConsoleWallpaper.mayMove(getContext());
            if (moving) ConsoleWallpaper.lively(motion, Look.alert(getContext()));
            motion.total = WallpaperArt.draw(getContext(), canvas, getWidth(), getHeight(), getResources().getDisplayMetrics().density * shrink,
                    false, design, motion);
            if (moving) postInvalidateDelayed(33);
        }
    }
}
