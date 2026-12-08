
package com.phone.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(5, 10, 25);
    private final int PANEL = Color.rgb(14, 25, 48);
    private final int BLUE = Color.rgb(45, 145, 255);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(160, 180, 210);

    private LinearLayout root;
    private GridLayout appGrid;
    private EditText searchBox;
    private TextView clockText;
    private TextView dateText;

    private final Handler handler = new Handler();
    private final List<AppItem> allApps = new ArrayList<>();

    private static class AppItem {
        String name;
        String packageName;
        android.graphics.drawable.Drawable icon;

        AppItem(String name, String packageName,
                android.graphics.drawable.Drawable icon) {
            this.name = name;
            this.packageName = packageName;
            this.icon = icon;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        createHome();
        loadApps();
        updateClock();

        handler.postDelayed(clockRunnable, 1000);
    }

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

    private void createHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(12), dp(20), dp(12));
        root.setBackgroundColor(BG);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        // Top bar
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView brand = text("PHONE", 21, WHITE, true);
        top.addView(brand, new LinearLayout.LayoutParams(
                0, dp(45), 1));

        TextView version = text("5.0", 13, BLUE, true);
        version.setGravity(Gravity.CENTER);
        version.setPadding(dp(13), dp(7), dp(13), dp(7));
        version.setBackground(round(PANEL, 30));
        top.addView(version);

        content.addView(top);

        space(content, 28);

        // Clock
        clockText = text("12:00", 55, WHITE, true);
        clockText.setGravity(Gravity.CENTER);
        content.addView(clockText);

        dateText = text("", 15, MUTED, false);
        dateText.setGravity(Gravity.CENTER);
        content.addView(dateText);

        space(content, 25);

        // Search
        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setTextSize(15);
        searchBox.setTextColor(WHITE);
        searchBox.setHintTextColor(MUTED);
        searchBox.setHint("Search apps...");
        searchBox.setPadding(dp(18), 0, dp(18), 0);
        searchBox.setBackground(round(PANEL, 18));

        content.addView(searchBox,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(54)));

        space(content, 25);

        // App section heading
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);

        TextView appsTitle = text("All Apps", 20, WHITE, true);
        heading.addView(appsTitle, new LinearLayout.LayoutParams(
                0, dp(40), 1));

        TextView appCount = text("PHONE 5.0", 11, BLUE, true);
        heading.addView(appCount);

        content.addView(heading);

        space(content, 8);

        // App grid
        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        appGrid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        content.addView(appGrid);

        space(content, 25);

        // Dock
        TextView dockTitle = text("FAVORITES", 12, MUTED, true);
        content.addView(dockTitle);

        space(content, 10);

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(12), dp(8), dp(12));
        dock.setBackground(round(PANEL, 22));

        String[] dockNames = {"Phone", "Messages", "Chrome", "Camera"};
        String[] dockPackages = {
                "com.google.android.dialer",
                "com.google.android.apps.messaging",
                "com.android.chrome",
                "com.android.camera2"
        };

        for (int i = 0; i < dockNames.length; i++) {
            final String packageName = dockPackages[i];

            TextView item = text(dockNames[i], 11, WHITE, true);
            item.setGravity(Gravity.CENTER);

            dock.addView(item, new LinearLayout.LayoutParams(
                    0, dp(42), 1));

            item.setOnClickListener(v -> launchApp(packageName));
        }

        content.addView(dock);

        space(content, 20);

        TextView footer = text(
                "PHONE Launcher 5.0  •  Made for Android",
                11, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        content.addView(footer);

        scroll.addView(content);

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);

        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                showApps(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    private void loadApps() {
        allApps.clear();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> results = pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : results) {
            String packageName =
                    info.activityInfo.packageName;

            if (packageName.equals(getPackageName())) {
                continue;
            }

            String name = info.loadLabel(pm).toString();

            allApps.add(new AppItem(
                    name,
                    packageName,
                    info.loadIcon(pm)
            ));
        }

        Collections.sort(allApps,
                (a, b) -> a.name.compareToIgnoreCase(b.name));

        showApps("");
    }

    private void showApps(String query) {
        if (appGrid == null) return;

        appGrid.removeAllViews();

        String filter = query.toLowerCase(Locale.getDefault());

        int count = 0;

        for (AppItem app : allApps) {
            if (!app.name.toLowerCase(Locale.getDefault())
                    .contains(filter)) {
                continue;
            }

            appGrid.addView(createAppView(app));

            count++;
        }

        if (count == 0) {
            TextView empty = text(
                    "No apps found", 14, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            appGrid.addView(empty);
        }
    }

    private View createAppView(AppItem app) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(10), dp(3), dp(10));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.icon);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);

        item.addView(icon, new LinearLayout.LayoutParams(
                dp(48), dp(48)));

        TextView name = text(app.name, 11, WHITE, false);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(2);
        name.setEllipsize(
                android.text.TextUtils.TruncateAt.END);

        LinearLayout.LayoutParams nameParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(34));
        nameParams.topMargin = dp(6);

        item.addView(name, nameParams);

        GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

        params.width = 0;
        params.height = dp(100);
        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED, 1f);

        item.setLayoutParams(params);

        item.setOnClickListener(v ->
                launchApp(app.packageName));

        item.setOnLongClickListener(v -> {
            try {
                Intent infoIntent = new Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + app.packageName));
                startActivity(infoIntent);
            } catch (Exception ignored) {
            }
            return true;
        });

        return item;
    }

    private void launchApp(String packageName) {
        try {
            Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(packageName);

            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(launch);
            }
        } catch (Exception ignored) {
        }
    }

    private void updateClock() {
        if (clockText == null || dateText == null) return;

        Date now = new Date();

        clockText.setText(new SimpleDateFormat(
                "hh:mm", Locale.getDefault()).format(now));

        dateText.setText(new SimpleDateFormat(
                "EEEE, dd MMMM",
                Locale.getDefault()).format(now));
    }

    private TextView text(
            String value, int size, int color, boolean bold) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return view;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private void space(LinearLayout layout, int height) {
        View view = new View(this);
        layout.addView(view, new LinearLayout.LayoutParams(
                1, dp(height)));
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockRunnable);
        super.onDestroy();
    }
}

