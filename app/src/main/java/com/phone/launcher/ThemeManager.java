
package com.phone.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ThemeManager {

    private static final String PREFS =
            "phone_launcher_themes";

    private static final String KEY_SELECTED =
            "selected_theme";

    private static final int DEFAULT_THEME = 0;

    private ThemeManager() {
    }

    public static final class Theme {
        public final String name;
        public final int background;
        public final int panel;
        public final int accent;
        public final int text;
        public final int muted;

        Theme(String name, int background, int panel,
              int accent, int text, int muted) {
            this.name = name;
            this.background = background;
            this.panel = panel;
            this.accent = accent;
            this.text = text;
            this.muted = muted;
        }
    }

    private static final Theme[] THEMES = {
            new Theme(
                    "Ocean Blue",
                    Color.rgb(5, 11, 24),
                    Color.rgb(12, 27, 52),
                    Color.rgb(41, 155, 255),
                    Color.WHITE,
                    Color.rgb(155, 175, 205)
            ),

            new Theme(
                    "Dark AMOLED",
                    Color.BLACK,
                    Color.rgb(20, 20, 20),
                    Color.rgb(0, 210, 255),
                    Color.WHITE,
                    Color.rgb(160, 160, 160)
            ),

            new Theme(
                    "Emerald",
                    Color.rgb(3, 20, 17),
                    Color.rgb(9, 43, 35),
                    Color.rgb(0, 230, 140),
                    Color.WHITE,
                    Color.rgb(150, 190, 175)
            ),

            new Theme(
                    "Purple Night",
                    Color.rgb(18, 8, 32),
                    Color.rgb(39, 20, 62),
                    Color.rgb(180, 90, 255),
                    Color.WHITE,
                    Color.rgb(185, 165, 210)
            ),

            new Theme(
                    "Sunset",
                    Color.rgb(35, 13, 16),
                    Color.rgb(65, 26, 29),
                    Color.rgb(255, 130, 75),
                    Color.WHITE,
                    Color.rgb(220, 175, 165)
            )
    };

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(
                        PREFS, Context.MODE_PRIVATE);
    }

    public static int getThemeCount() {
        return THEMES.length;
    }

    public static Theme getTheme(int index) {
        if (index < 0 || index >= THEMES.length) {
            return THEMES[DEFAULT_THEME];
        }

        return THEMES[index];
    }

    public static List<Theme> getAllThemes() {
        ArrayList<Theme> list = new ArrayList<>();

        Collections.addAll(list, THEMES);

        return Collections.unmodifiableList(list);
    }

    public static int getSelectedIndex(Context context) {
        int selected = prefs(context).getInt(
                KEY_SELECTED, DEFAULT_THEME);

        if (selected < 0 || selected >= THEMES.length) {
            return DEFAULT_THEME;
        }

        return selected;
    }

    public static Theme getCurrentTheme(Context context) {
        return getTheme(getSelectedIndex(context));
    }

    public static void applyTheme(
            Context context, int index) {
        if (index < 0 || index >= THEMES.length) {
            index = DEFAULT_THEME;
        }

        prefs(context).edit()
                .putInt(KEY_SELECTED, index)
                .apply();
    }

    public static String[] getThemeNames() {
        String[] names = new String[THEMES.length];

        for (int i = 0; i < THEMES.length; i++) {
            names[i] = THEMES[i].name;
        }

        return names;
    }
}

