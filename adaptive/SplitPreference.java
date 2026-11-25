package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Context;
import android.content.SharedPreferences;


public final class SplitPreference {
    private static final String[] VALUES = {"equal", "detail_first", "list_first", "off"};
    private static final String[] LABELS = {"均分 50:50", "正文窄·评论宽 42:58", "正文宽·评论窄 58:42", "关闭"};
    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("adaptive_window", Context.MODE_PRIVATE);
    }
    public static String normalizeMode(String mode) {
        for (String value : VALUES) {
            if (value.equals(mode)) return value;
        }
        return "equal";
    }
    static String mode(Context c) { return normalizeMode(prefs(c).getString("fold_split_mode", "equal")); }
    public static float ratio(String mode, int width, int height) {
        String normalized = normalizeMode(mode);
        if ("off".equals(normalized)) return 0;
        float fraction = fraction(normalized);
        return AdaptiveWindow.canSplit(width, height, fraction) ? fraction : 0;
    }
    static float fraction(String mode) {
        return "detail_first".equals(mode) ? .42f : "list_first".equals(mode) ? .58f : .5f;
    }
    static String cycle(Activity activity) {
        int index = (java.util.Arrays.asList(VALUES).indexOf(mode(activity)) + 1) % 3;
        prefs(activity).edit().putString("fold_split_mode", VALUES[index]).apply();
        activity.getWindow().getDecorView().requestLayout();
        return LABELS[index];
    }
    public interface ChoiceDialog {
        void choose(String title, CharSequence[] labels, int checked, DialogInterface.OnClickListener listener);
    }

    public static boolean select(Activity activity, String key, ChoiceDialog host) {
        if (!"fold_split_mode".equals(key)) return showNavigation(activity, key, host);
        show(activity, host);
        return true;
    }

    public static boolean showNavigation(Activity activity, String key, ChoiceDialog host) {
        boolean style = "nav_style".equals(key);
        boolean glass = "glass_effect".equals(key);
        boolean playerGlass = VideoGlass.PREF_PLAYER_GLASS.equals(key);
        if (!style && !glass && !playerGlass) return false;
        SharedPreferences prefs = prefs(activity);
        String[] values = {"auto", "glass", "x"};
        int checked = style ? java.util.Arrays.asList(values).indexOf(prefs.getString(key, "auto"))
                : (prefs.getBoolean(key, true) ? 0 : 1);
        String title = style ? "底栏样式" : (playerGlass ? "播放器磨砂效果" : "玻璃效果");
        host.choose(title, style ? new String[]{"自动", "玻璃胶囊", "X 通栏"}
                        : new String[]{"开", "关"}, checked, (dialog, index) -> {
                    SharedPreferences.Editor editor = prefs.edit();
                    if (style) editor.putString(key, values[index]);
                    else editor.putBoolean(key, index == 0);
                    editor.apply();
                    dialog.dismiss();
                });
        return true;
    }

    public static void show(Activity activity, ChoiceDialog host) {
        int checked = java.util.Arrays.asList(VALUES).indexOf(mode(activity));
        host.choose("分栏比例", LABELS, checked, (dialog, index) -> {
                    prefs(activity).edit().putString("fold_split_mode", VALUES[index]).apply();
                    dialog.dismiss();
                });
    }
}
