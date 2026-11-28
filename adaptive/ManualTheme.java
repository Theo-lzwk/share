package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

public final class ManualTheme {
    private static final String FOLLOW_SYSTEM = "auto_night_mode_follow_system";
    public static final String DEFAULT_THEME = "elegant_purple";

    public static boolean isRemovedTheme(String key) {
        return "white".equals(key) || "white_blue".equals(key) || "custom".equals(key);
    }

    public static String migrateTheme(String key) {
        return isRemovedTheme(key) ? DEFAULT_THEME : key;
    }

    public static int resolveCustomAccent(String themeKey, int storedColor) {
        return 0;
    }

    public static boolean shouldDisable(boolean followsSystem, boolean manualModeChange) {
        return followsSystem && manualModeChange;
    }

    public static boolean disableFollowing(Context context, boolean manualModeChange) {
        Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences(app.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        if (!shouldDisable(prefs.getBoolean(FOLLOW_SYSTEM, false), manualModeChange)) return false;
        prefs.edit().putBoolean(FOLLOW_SYSTEM, false).apply();
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(app, "已关闭“夜间模式跟随系统”", Toast.LENGTH_SHORT).show());
        return true;
    }
}
