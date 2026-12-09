
package com.phone.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import org.json.JSONArray;

import java.io.InputStream;
import java.util.ArrayList;

public final class LauncherFeatures {

    private static final String PREFS =
            "phone_launcher_features";

    private static final String KEY_WALLPAPER =
            "wallpaper_uri";

    private static final String KEY_ICON_SIZE =
            "icon_size";

    private static final String KEY_ICON_STYLE =
            "icon_style";

    private static final String KEY_FOLDERS =
            "app_folders";

    private static final String KEY_DOUBLE_TAP =
            "double_tap";

    private static final String KEY_LONG_PRESS =
            "long_press";

    private LauncherFeatures() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);
    }

    public static void pickWallpaper(
            Activity activity, int requestCode) {
        try {
            Intent intent = new Intent(
                    Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION |
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

            activity.startActivityForResult(
                    intent, requestCode);
        } catch (Exception e) {
            android.widget.Toast.makeText(
                    activity, "Wallpaper picker unavailable",
                    android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    public static void saveWallpaper(
            Context context, Uri uri) {
        if (uri == null) return;

        try {
            context.getContentResolver()
                    .takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) {
        }

        prefs(context).edit()
                .putString(KEY_WALLPAPER, uri.toString())
                .apply();
    }

    public static void applySavedWallpaper(Activity activity) {
        String saved = prefs(activity).getString(
                KEY_WALLPAPER, null);

        if (saved == null) return;

        try {
            Uri uri = Uri.parse(saved);

            InputStream input = activity
                    .getContentResolver()
                    .openInputStream(uri);

            if (input == null) return;

            Bitmap bitmap;
            try {
                bitmap = BitmapFactory.decodeStream(input);
            } finally {
                input.close();
            }

            if (bitmap != null) {
                activity.getWindow().setBackgroundDrawable(
                        new BitmapDrawable(
                                activity.getResources(), bitmap));
            }
        } catch (Exception ignored) {
            prefs(activity).edit()
                    .remove(KEY_WALLPAPER)
                    .apply();
        }
    }

    public static void clearWallpaper(Activity activity) {
        prefs(activity).edit()
                .remove(KEY_WALLPAPER)
                .apply();

        activity.getWindow().setBackgroundDrawable(
                new ColorDrawable(Color.rgb(5, 11, 24)));
    }

    public static void setIconSize(
            Context context, int sizeDp) {
        int safe = Math.max(32, Math.min(96, sizeDp));

        prefs(context).edit()
                .putInt(KEY_ICON_SIZE, safe)
                .apply();
    }

    public static int getIconSize(Context context) {
        int size = prefs(context).getInt(
                KEY_ICON_SIZE, 52);

        return Math.max(32, Math.min(96, size));
    }

    public static void setIconStyle(
            Context context, int style) {
        int safe = Math.max(0, Math.min(2, style));

        prefs(context).edit()
                .putInt(KEY_ICON_STYLE, safe)
                .apply();
    }

    public static int getIconStyle(Context context) {
        int style = prefs(context).getInt(
                KEY_ICON_STYLE, 0);

        return Math.max(0, Math.min(2, style));
    }

    public static void applyIconStyle(
            ImageView image, Context context) {
        int style = getIconStyle(context);

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(Color.TRANSPARENT);

        if (style == 0) {
            background.setCornerRadius(
                    14 * context.getResources()
                            .getDisplayMetrics().density);
        } else if (style == 1) {
            background.setCornerRadius(
                    3 * context.getResources()
                            .getDisplayMetrics().density);
        } else {
            background.setShape(
                    GradientDrawable.OVAL);
        }

        image.setBackground(background);
        image.setPadding(
                dp(context, 3),
                dp(context, 3),
                dp(context, 3),
                dp(context, 3));
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    private static int dp(Context context, int value) {
        return (int) (value *
                context.getResources()
                        .getDisplayMetrics().density + 0.5f);
    }

    public static void saveFolder(
            Context context,
            String folderName,
            ArrayList<String> packageNames) {

        if (folderName == null ||
                folderName.trim().isEmpty() ||
                packageNames == null ||
                packageNames.isEmpty()) return;

        JSONArray folders = getFolders(context);
        JSONArray newFolder = new JSONArray();

        newFolder.put(folderName.trim());

        for (String packageName : packageNames) {
            if (packageName != null &&
                    !packageName.trim().isEmpty()) {
                newFolder.put(packageName);
            }
        }

        JSONArray updated = new JSONArray();
        boolean replaced = false;

        for (int i = 0; i < folders.length(); i++) {
            JSONArray old = folders.optJSONArray(i);

            if (old == null || old.length() == 0) continue;

            if (folderName.trim().equals(
                    old.optString(0))) {
                if (!replaced) {
                    updated.put(newFolder);
                    replaced = true;
                }
            } else {
                updated.put(old);
            }
        }

        if (!replaced) updated.put(newFolder);

        prefs(context).edit()
                .putString(KEY_FOLDERS, updated.toString())
                .apply();
    }

    public static JSONArray getFolders(Context context) {
        String saved = prefs(context).getString(
                KEY_FOLDERS, "[]");

        try {
            return new JSONArray(saved);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    public static void deleteFolder(
            Context context, String folderName) {
        if (folderName == null) return;

        JSONArray folders = getFolders(context);
        JSONArray updated = new JSONArray();

        for (int i = 0; i < folders.length(); i++) {
            JSONArray folder = folders.optJSONArray(i);

            if (folder == null || folder.length() == 0) {
                continue;
            }

            if (!folderName.equals(folder.optString(0))) {
                updated.put(folder);
            }
        }

        prefs(context).edit()
                .putString(KEY_FOLDERS, updated.toString())
                .apply();
    }

    public static void setDoubleTapEnabled(
            Context context, boolean enabled) {
        prefs(context).edit()
                .putBoolean(KEY_DOUBLE_TAP, enabled)
                .apply();
    }

    public static boolean isDoubleTapEnabled(Context context) {
        return prefs(context).getBoolean(
                KEY_DOUBLE_TAP, true);
    }

    public static void setLongPressEnabled(
            Context context, boolean enabled) {
        prefs(context).edit()
                .putBoolean(KEY_LONG_PRESS, enabled)
                .apply();
    }

    public static boolean isLongPressEnabled(Context context) {
        return prefs(context).getBoolean(
                KEY_LONG_PRESS, true);
    }

    public static void attachGestures(
            View view,
            Context context,
            Runnable onDoubleTap,
            Runnable onLongPress) {

        GestureDetector detector = new GestureDetector(
                context,
                new GestureDetector.SimpleOnGestureListener() {

                    @Override
                    public boolean onDoubleTap(MotionEvent event) {
                        if (isDoubleTapEnabled(context) &&
                                onDoubleTap != null) {
                            onDoubleTap.run();
                        }
                        return true;
                    }

                    @Override
                    public void onLongPress(MotionEvent event) {
                        if (isLongPressEnabled(context) &&
                                onLongPress != null) {
                            onLongPress.run();
                        }
                    }

                    @Override
                    public boolean onDown(MotionEvent event) {
                        return true;
                    }
                });

        view.setOnTouchListener((v, event) -> {
            detector.onTouchEvent(event);
            return true;
        });
    }
}

