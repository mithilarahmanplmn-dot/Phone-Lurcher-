
package com.phone.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.HashSet;
import java.util.Set;

public final class LauncherSettings {

    private static final String PREFS =
            "phone_launcher_settings";

    private static final String KEY_HIDDEN =
            "hidden_apps";

    private static final String KEY_COLUMNS =
            "grid_columns";

    private static final String KEY_CLOCK_SIZE =
            "clock_size";

    private static final String KEY_CLOCK_COLOR =
            "clock_color";

    private LauncherSettings() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);
    }

    public static void hideApp(
            Context context, String packageName) {
        if (packageName == null ||
                packageName.trim().isEmpty()) return;

        Set<String> hidden = getHiddenApps(context);
        hidden.add(packageName);

        prefs(context).edit()
                .putStringSet(KEY_HIDDEN, hidden)
                .apply();
    }

    public static void showApp(
            Context context, String packageName) {
        if (packageName == null) return;

        Set<String> hidden = getHiddenApps(context);
        hidden.remove(packageName);

        prefs(context).edit()
                .putStringSet(KEY_HIDDEN, hidden)
                .apply();
    }

    public static boolean isAppHidden(
            Context context, String packageName) {
        return getHiddenApps(context).contains(packageName);
    }

    public static Set<String> getHiddenApps(Context context) {
        Set<String> saved = prefs(context).getStringSet(
                KEY_HIDDEN, new HashSet<>());

        return saved == null
                ? new HashSet<>()
                : new HashSet<>(saved);
    }

    public static void showAllApps(Context context) {
        prefs(context).edit()
                .remove(KEY_HIDDEN)
                .apply();
    }

    public static void setGridColumns(
            Context context, int columns) {
        int safeColumns = Math.max(3,
                Math.min(6, columns));

        prefs(context).edit()
                .putInt(KEY_COLUMNS, safeColumns)
                .apply();
    }

    public static int getGridColumns(Context context) {
        int columns = prefs(context).getInt(
                KEY_COLUMNS, 4);

        return Math.max(3, Math.min(6, columns));
    }

    public static void setClockSize(
            Context context, int sizeSp) {
        int safeSize = Math.max(30,
                Math.min(80, sizeSp));

        prefs(context).edit()
                .putInt(KEY_CLOCK_SIZE, safeSize)
                .apply();
    }

    public static int getClockSize(Context context) {
        int size = prefs(context).getInt(
                KEY_CLOCK_SIZE, 55);

        return Math.max(30, Math.min(80, size));
    }

    public static void setClockColor(
            Context context, int color) {
        prefs(context).edit()
                .putInt(KEY_CLOCK_COLOR, color)
                .apply();
    }

    public static int getClockColor(Context context) {
        return prefs(context).getInt(
                KEY_CLOCK_COLOR, Color.WHITE);
    }

    public static void resetSettings(Context context) {
        prefs(context).edit().clear().apply();
    }
}

