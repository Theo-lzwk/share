package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.TypedArray;
import android.os.Build;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class Orientation {
    private static final String KEY = "orientation_new";
    private static final Set<Activity> managed = Collections.newSetFromMap(new WeakHashMap<Activity, Boolean>());

    private static boolean foldable(Context context) {
        return context.getPackageManager().hasSystemFeature("android.hardware.sensor.hinge_angle");
    }

    private static String defaultValue(boolean foldable) { return foldable ? "0" : "1"; }

    public static int request(String pref, int displaySw, boolean foldable, boolean translucent) {
        if (translucent || displaySw >= 600) return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        if (pref == null) pref = defaultValue(foldable);
        if ("0".equals(pref)) return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        return "2".equals(pref) ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(c.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    public static String preference(Context c) {
        return prefs(c).getString(KEY, defaultValue(foldable(c)));
    }

    // Initialize ListPreference before XML inflation so its selection and summary agree.
    public static void prepareSettings(Context c) {
        SharedPreferences settings = prefs(c);
        if (!settings.contains(KEY)) settings.edit().putString(KEY, preference(c)).apply();
    }

    public static void install(Activity a) {
        String name = a.getClass().getName();
        if (name.equals("com.hengye.share.module.publish.StatusPublishActivity")
                || name.equals("com.hengye.share.module.media.MediaPlayerActivity")) return;
        managed.add(a);
        refresh(a, AdaptiveWindow.displayShortSide(a));
    }

    static void refresh(Activity a, int displaySw) {
        if (!managed.contains(a) || a.isDestroyed()) return;
        TypedArray attrs = a.obtainStyledAttributes(new int[]{android.R.attr.windowIsTranslucent,
                android.R.attr.windowIsFloating, android.R.attr.windowSwipeToDismiss});
        boolean translucent;
        try {
            translucent = attrs.getBoolean(0, false) || attrs.getBoolean(1, false)
                    || (!attrs.hasValue(0) && attrs.getBoolean(2, false));
        } finally { attrs.recycle(); }
        int current = a.getRequestedOrientation();
        if (translucent || (Build.VERSION.SDK_INT == 26 && current == ActivityInfo.SCREEN_ORIENTATION_BEHIND)) return;
        int next = request(preference(a), displaySw, foldable(a), translucent);
        if (current != next) a.setRequestedOrientation(next);
    }

    public static void refreshAll() {
        for (Activity a : new ArrayList<>(managed)) {
            if (a != null && !a.isDestroyed()) refresh(a, AdaptiveWindow.displayShortSide(a));
        }
    }

    static void remove(Activity a) { managed.remove(a); }
}
