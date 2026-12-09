package com.phone.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(5, 9, 24);
    private final int PANEL = Color.rgb(15, 25, 48);
    private final int BLUE = Color.rgb(35, 145, 255);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(165, 180, 205);

    private GridLayout appGrid;
    private EditText searchBox;
    private TextView clockText;
    private TextView dateText;

    private final ArrayList<AppInfo> allApps = new ArrayList<>();
    private final Handler handler = new Handler();

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        buildHomeScreen();
        loadInstalledApps();
        handler.post(clockRunnable);
    }

    private void buildHomeScreen() {

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(BG);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(25), dp(20), dp(25));

        TextView brand = new TextView(this);
        brand.setText("PHONE");
        brand.setTextColor(BLUE);
        brand.setTextSize(16);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("LAUNCHER 5.0");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(11);
        content.addView(subtitle);

        addSpace(content, 30);

        clockText = new TextView(this);
        clockText.setTextColor(WHITE);
        clockText.setTextSize(54);
        clockText.setTypeface(Typeface.create(
                "sans-serif-light", Typeface.NORMAL));
        content.addView(clockText);

        dateText = new TextView(this);
        dateText.setTextColor(MUTED);
        dateText.setTextSize(15);
        content.addView(dateText);

        addSpace(content, 28);

        searchBox = new EditText(this);
        searchBox.setSingleLine(true);
        searchBox.setTextSize(15);
        searchBox.setTextColor(WHITE);
        searchBox.setHintTextColor(MUTED);
        searchBox.setHint("Search apps...");
        searchBox.setPadding(dp(18), dp(12), dp(18), dp(12));
        searchBox.setBackground(rounded(PANEL, 22));

        content.addView(searchBox,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(52)));

        addSpace(content, 25);

        TextView appsTitle = new TextView(this);
        appsTitle.setText("All Apps");
        appsTitle.setTextColor(WHITE);
        appsTitle.setTextSize(20);
        appsTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(appsTitle);

        addSpace(content, 15);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        appGrid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        content.addView(appGrid);

        addSpace(content, 25);

        LinearLayout bottomPanel = new LinearLayout(this);
        bottomPanel.setGravity(Gravity.CENTER);
        bottomPanel.setPadding(dp(12), dp(15), dp(12), dp(15));
        bottomPanel.setBackground(rounded(PANEL, 20));

        TextView bottomText = new TextView(this);
        bottomText.setText("PHONE Launcher 5.0");
        bottomText.setTextColor(MUTED);
        bottomText.setTextSize(11);
        bottomPanel.addView(bottomText);
        content.addView(bottomPanel);

        scrollView.addView(content);
        setContentView(scrollView);

        searchBox.addTextChangedListener(new TextWatcher() {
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
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void updateClock() {
        if (clockText == null || dateText == null) return;

        Date now = new Date();

        SimpleDateFormat timeFormat =
                new SimpleDateFormat("hh:mm", Locale.getDefault());

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy", Locale.getDefault());

        clockText.setText(timeFormat.format(now));
        dateText.setText(dateFormat.format(now));
    }

    private void loadInstalledApps() {

        allApps.clear();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();

        List<ResolveInfo> results =
                pm.queryIntentActivities(intent, 0);

        for (ResolveInfo info : results) {
            String name = info.loadLabel(pm).toString();
            String packageName = info.activityInfo.packageName;

            android.graphics.drawable.Drawable icon =
                    info.loadIcon(pm);

            allApps.add(new AppInfo(name, packageName, icon));
        }

        Collections.sort(allApps, (a, b) ->
                a.name.compareToIgnoreCase(b.name));

        showApps("");
    }

    private void showApps(String query) {

        if (appGrid == null) return;

        appGrid.removeAllViews();

        String filter = query.toLowerCase(Locale.getDefault());

        for (AppInfo app : allApps) {

            if (!app.name.toLowerCase(Locale.getDefault())
                    .contains(filter)) {
                continue;
            }

            appGrid.addView(createAppItem(app));
        }
    }

    private View createAppItem(AppInfo app) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3), dp(10), dp(3), dp(10));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.icon);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);

        item.addView(icon,
                new LinearLayout.LayoutParams(dp(50), dp(50)));

        TextView label = new TextView(this);
        label.setText(app.name);
        label.setTextColor(WHITE);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setPadding(0, dp(7), 0, 0);

        item.addView(label,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(38)));

        item.setOnClickListener(v -> openApp(app.packageName));

        item.setOnLongClickListener(v -> {
            openAppInfo(app.packageName);
            return true;
        });

        GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

        params.width = 0;
        params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        params.columnSpec = GridLayout.spec(
                GridLayout.UNDEFINED, 1f);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));

        item.setLayoutParams(params);

        return item;
    }

    private void openApp(String packageName) {
        try {
            Intent launchIntent =
                    getPackageManager().getLaunchIntentForPackage(
                            packageName);

            if (launchIntent != null) {
                startActivity(launchIntent);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openAppInfo(String packageName) {
        try {
            Intent intent = new Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);

            intent.setData(Uri.parse("package:" + packageName));
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private void addSpace(LinearLayout layout, int height) {
        View space = new View(this);
        layout.addView(space,
                new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (appGrid != null) {
            loadInstalledApps();
        }

        handler.removeCallbacks(clockRunnable);
        handler.post(clockRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(clockRunnable);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockRunnable);
        super.onDestroy();
    }
}
