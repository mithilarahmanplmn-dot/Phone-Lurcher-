
package com.phone.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.TextWatcher;
import android.text.Editable;

import org.json.JSONArray;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int WALLPAPER_REQUEST = 410;

    private LinearLayout content;
    private GridLayout appGrid;
    private EditText searchBox;
    private TextView clockText;
    private TextView dateText;

    private final ArrayList<AppInfo> allApps =
            new ArrayList<>();

    private final Handler handler = new Handler();

    private ThemeManager.Theme theme;

    private static class AppInfo {
        String name;
        String packageName;
        android.graphics.drawable.Drawable icon;

        AppInfo(String name, String packageName,
                android.graphics.drawable.Drawable icon) {
            this.name = name;
            this.packageName = packageName;
            this.icon = icon;
        }
    }

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        refreshTheme();
        buildHomeScreen();
        loadInstalledApps();

        handler.post(clockRunnable);
    }

    private void refreshTheme() {
        theme = ThemeManager.getCurrentTheme(this);

        getWindow().setStatusBarColor(theme.background);
        getWindow().setNavigationBarColor(theme.background);
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density
                + 0.5f);
    }

    private GradientDrawable rounded(
            int color, int radius) {
        GradientDrawable drawable =
                new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private TextView makeText(
            String value, int size, int color,
            boolean bold) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(
                    Typeface.DEFAULT, Typeface.BOLD);
        }

        return text;
    }

    private void gap(int height) {
        View view = new View(this);

        content.addView(view,
                new LinearLayout.LayoutParams(
                        1, dp(height)));
    }

    private void buildHomeScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(theme.background);

        content = new LinearLayout(this);
        content.setOrientation(
                LinearLayout.VERTICAL);

        content.setPadding(
                dp(20), dp(24), dp(20), dp(30));

        scroll.addView(content);
        setContentView(scroll);

        TextView brand = makeText(
                "PHONE", 23, theme.accent, true);

        content.addView(brand);

        TextView version = makeText(
                "LAUNCHER 5.0  •  PREMIUM HOME",
                10, theme.muted, false);

        content.addView(version);

        gap(25);

        clockText = makeText(
                "00:00", 55, theme.text, false);

        clockText.setTypeface(
                Typeface.create(
                        "sans-serif-light",
                        Typeface.NORMAL));

        content.addView(clockText);

        dateText = makeText(
                "", 14, theme.muted, false);

        content.addView(dateText);

        gap(20);

        LinearLayout menuRow = new LinearLayout(this);
        menuRow.setOrientation(
                LinearLayout.HORIZONTAL);

        addMenuButton(menuRow, "CUSTOMIZE",
                this::showCustomizationMenu);

        addMenuButton(menuRow, "FOLDERS",
                this::showFolders);

        content.addView(menuRow);

        gap(20);

        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setTextSize(15);
        searchBox.setTextColor(theme.text);
        searchBox.setHintTextColor(theme.muted);
        searchBox.setHint("Search installed apps");

        searchBox.setPadding(
                dp(15), dp(8), dp(15), dp(8));

        searchBox.setBackground(
                rounded(theme.panel, 16));

        content.addView(searchBox,
                new LinearLayout.LayoutParams(
                        -1, dp(52)));

        gap(22);

        TextView heading = makeText(
                "ALL APPS", 18, theme.text, true);

        content.addView(heading);

        gap(10);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(
                LauncherSettings.getGridColumns(this));

        content.addView(appGrid);

        gap(25);

        TextView footer = makeText(
                "PHONE Launcher 5.0  •  No Ads",
                11, theme.muted, false);

        footer.setGravity(Gravity.CENTER);
        content.addView(footer);

        searchBox.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start,
                            int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start,
                            int before, int count) {
                        showApps(s.toString());
                    }

                    @Override
                    public void afterTextChanged(
                            Editable editable) {
                    }
                });

        applyClockSettings();

        LauncherFeatures.applySavedWallpaper(this);

        LauncherFeatures.attachGestures(
                brand,
                this,
                () -> {
                    loadInstalledApps();
                    toast("Apps refreshed");
                },
                this::showCustomizationMenu);
    }

    private void addMenuButton(
            LinearLayout parent,
            String label,
            Runnable action) {

        TextView button = makeText(
                label, 11, theme.text, true);

        button.setGravity(Gravity.CENTER);
        button.setBackground(
                rounded(theme.panel, 15));

        button.setPadding(
                dp(10), dp(12), dp(10), dp(12));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        0, dp(45), 1f);

        params.setMargins(
                dp(4), 0, dp(4), 0);

        parent.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    private void updateClock() {
        if (clockText == null ||
                dateText == null) return;

        Date now = new Date();

        clockText.setText(
                new SimpleDateFormat(
                        "hh:mm",
                        Locale.getDefault()).format(now));

        dateText.setText(
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        Locale.getDefault()).format(now));
    }

    private void applyClockSettings() {
        if (clockText == null) return;

        clockText.setTextSize(
                LauncherSettings.getClockSize(this));

        clockText.setTextColor(
                LauncherSettings.getClockColor(this));
    }

    private void loadInstalledApps() {
        allApps.clear();

        Intent intent = new Intent(
                Intent.ACTION_MAIN);

        intent.addCategory(
                Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> results =
                pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : results) {
            String name =
                    info.loadLabel(pm).toString();

            String packageName =
                    info.activityInfo.packageName;

            allApps.add(new AppInfo(
                    name,
                    packageName,
                    info.loadIcon(pm)));
        }

        Collections.sort(allApps,
                (a, b) -> a.name.compareToIgnoreCase(
                        b.name));

        showApps(searchBox == null ? "" :
                searchBox.getText().toString());
    }

    private void showApps(String query) {
        if (appGrid == null) return;

        appGrid.removeAllViews();

        appGrid.setColumnCount(
                LauncherSettings.getGridColumns(this));

        String filter =
                query.toLowerCase(Locale.getDefault());

        for (AppInfo app : allApps) {
            if (!app.name.toLowerCase(
                    Locale.getDefault()).contains(filter)) {
                continue;
            }

            if (LauncherSettings.isAppHidden(
                    this, app.packageName)) {
                continue;
            }

            appGrid.addView(createAppItem(app));
        }
    }

    private View createAppItem(AppInfo app) {
        LinearLayout item = new LinearLayout(this);

        item.setOrientation(
                LinearLayout.VERTICAL);

        item.setGravity(Gravity.CENTER);

        item.setPadding(
                dp(3), dp(9), dp(3), dp(9));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.icon);

        LauncherFeatures.applyIconStyle(
                icon, this);

        int iconSize =
                LauncherFeatures.getIconSize(this);

        item.addView(icon,
                new LinearLayout.LayoutParams(
                        dp(iconSize), dp(iconSize)));

        TextView label = makeText(
                app.name, 11, theme.text, false);

        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);

        label.setPadding(
                0, dp(7), 0, 0);

        item.addView(label,
                new LinearLayout.LayoutParams(
                        -1, dp(38)));

        item.setOnClickListener(
                v -> openApp(app.packageName));

        item.setOnLongClickListener(v -> {
            showAppOptions(app);
            return true;
        });

        GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

        params.width = 0;
        params.height =
                ViewGroup.LayoutParams.WRAP_CONTENT;

        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED, 1f);

        params.setMargins(
                dp(2), dp(2), dp(2), dp(2));

        item.setLayoutParams(params);

        return item;
    }

    private void openApp(String packageName) {
        try {
            Intent intent =
                    getPackageManager()
                            .getLaunchIntentForPackage(
                                    packageName);

            if (intent != null) {
                startActivity(intent);
            } else {
                toast("App cannot be opened");
            }
        } catch (Exception e) {
            toast("Unable to open app");
        }
    }

    private void showAppOptions(AppInfo app) {
        String[] options = {
                "Open App",
                "Hide App",
                "App Info"
        };

        new AlertDialog.Builder(this)
                .setTitle(app.name)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openApp(app.packageName);
                    } else if (which == 1) {
                        LauncherSettings.hideApp(
                                this, app.packageName);

                        showApps("");
                        toast("App hidden");
                    } else {
                        openAppInfo(app.packageName);
                    }
                })
                .show();
    }

    private void openAppInfo(String packageName) {
        try {
            Intent intent = new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS);

            intent.setData(
                    Uri.parse("package:" + packageName));

            startActivity(intent);
        } catch (Exception e) {
            toast("App info unavailable");
        }
    }

    private void showCustomizationMenu() {
        String[] options = {
                "Theme Store",
                "Wallpaper Picker",
                "Icon Customization",
                "App Drawer Settings",
                "Hide / Show Apps",
                "Home Screen Layout",
                "Create App Folder",
                "Manage Folders",
                "Gesture Settings",
                "Clock Customization"
        };

        new AlertDialog.Builder(this)
                .setTitle("PHONE Launcher Settings")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showThemeStore();
                            break;
                        case 1:
                            LauncherFeatures.pickWallpaper(
                                    this, WALLPAPER_REQUEST);
                            break;
                        case 2:
                            showIconSettings();
                            break;
                        case 3:
                            showDrawerSettings();
                            break;
                        case 4:
                            showHiddenApps();
                            break;
                        case 5:
                            showLayoutSettings();
                            break;
                        case 6:
                            createFolder();
                            break;
                        case 7:
                            showFolders();
                            break;
                        case 8:
                            showGestureSettings();
                            break;
                        case 9:
                            showClockSettings();
                            break;
                    }
                })
                .show();
    }

    private void showThemeStore() {
        String[] names =
                ThemeManager.getThemeNames();

        new AlertDialog.Builder(this)
                .setTitle("Theme Store")
                .setItems(names, (dialog, which) -> {
                    ThemeManager.applyTheme(
                            this, which);

                    toast(names[which] + " applied");
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showIconSettings() {
        String[] sizes = {
                "Small", "Medium",
                "Large", "Extra Large"
        };

        int[] values = {
                40, 52, 64, 76
        };

        new AlertDialog.Builder(this)
                .setTitle("Icon Size")
                .setItems(sizes, (dialog, which) -> {
                    LauncherFeatures.setIconSize(
                            this, values[which]);

                    showApps("");
                    toast("Icon size updated");
                })
                .show();

        new AlertDialog.Builder(this)
                .setTitle("Icon Style")
                .setItems(new String[]{
                        "Rounded", "Square", "Circle"
                }, (dialog, which) -> {
                    LauncherFeatures.setIconStyle(
                            this, which);

                    showApps("");
                    toast("Icon style updated");
                })
                .show();
    }

    private void showDrawerSettings() {
        String[] choices = {
                "3 Columns",
                "4 Columns",
                "5 Columns",
                "6 Columns"
        };

        new AlertDialog.Builder(this)
                .setTitle("App Drawer Columns")
                .setItems(choices, (dialog, which) -> {
                    LauncherSettings.setGridColumns(
                            this, which + 3);

                    showApps("");
                    toast("App drawer updated");
                })
                .show();
    }

    private void showLayoutSettings() {
        showDrawerSettings();
    }

    private void showHiddenApps() {
        ArrayList<AppInfo> hidden =
                new ArrayList<>();

        for (AppInfo app : allApps) {
            if (LauncherSettings.isAppHidden(
                    this, app.packageName)) {
                hidden.add(app);
            }
        }

        if (hidden.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setMessage("No hidden apps.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String[] names =
                new String[hidden.size()];

        for (int i = 0; i < hidden.size(); i++) {
            names[i] = hidden.get(i).name;
        }

        new AlertDialog.Builder(this)
                .setTitle("Hidden Apps — Select to Restore")
                .setItems(names, (dialog, which) -> {
                    LauncherSettings.showApp(
                            this,
                            hidden.get(which).packageName);

                    showApps("");
                    toast("App restored");
                    showHiddenApps();
                })
                .setNeutralButton("Show All", (d, w) -> {
                    LauncherSettings.showAllApps(this);
                    showApps("");
                    toast("All apps restored");
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void createFolder() {
        if (allApps.isEmpty()) {
            toast("No apps available");
            return;
        }

        String[] names =
                new String[allApps.size()];

        boolean[] checked =
                new boolean[allApps.size()];

        for (int i = 0; i < allApps.size(); i++) {
            names[i] = allApps.get(i).name;
        }

        EditText folderName = new EditText(this);
        folderName.setHint("Folder name");

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(
                LinearLayout.VERTICAL);

        box.setPadding(
                dp(20), dp(10), dp(20), 0);

        box.addView(folderName);

        new AlertDialog.Builder(this)
                .setTitle("Create App Folder")
                .setView(box)
                .setMultiChoiceItems(
                        names, checked,
                        (dialog, which, isChecked) -> {
                            checked[which] = isChecked;
                        })
                .setPositiveButton("Create",

