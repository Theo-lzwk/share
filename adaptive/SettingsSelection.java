package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import java.util.WeakHashMap;

public final class SettingsSelection implements BarColors.Target {
    private static final String KEY = "fold_settings_title";
    private static final WeakHashMap<Activity, SettingsSelection> screens = new WeakHashMap<>();
    private String title;
    private View marked;
    private final ColorDrawable tint;
    private final View root;
    private final ViewTreeObserver.OnPreDrawListener observer;

    private SettingsSelection(Activity activity, Bundle state) {
        tint = new ColorDrawable(BarColors.accentWithAlpha(BarColors.accent(), 0x1f));
        BarColors.watch(this);
        title = state == null ? null : state.getString(KEY);
        root = activity.getWindow().getDecorView();
        observer = () -> {
            View scope = title != null && SettingsSheet.isTwoPane(activity) ? SettingsSheet.leftPaneRoot(activity) : null;
            View row = scope != null ? findRow(scope) : null;
            if (row != marked) {
                if (marked != null) marked.getOverlay().remove(tint);
                marked = row;
                if (row != null) row.getOverlay().add(tint);
            }
            if (row != null && (row.getWidth() != tint.getBounds().width() || row.getHeight() != tint.getBounds().height()))
                tint.setBounds(0,0,row.getWidth(),row.getHeight());
            return true;
        };
        root.getViewTreeObserver().addOnPreDrawListener(observer);
    }
    private View findRow(View view) {
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup)view;
        if (group.getId() == android.R.id.list || isRecycler(group)) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View row = group.getChildAt(i);
                View label = row.findViewById(android.R.id.title);
                if (label instanceof TextView && TextUtils.equals(title, ((TextView)label).getText())) return row;
            }
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View row = findRow(group.getChildAt(i));
            if (row != null) return row;
        }
        return null;
    }
    private static boolean isRecycler(ViewGroup group) {
        for (Class<?> type = group.getClass(); type != null; type = type.getSuperclass())
            if ("androidx.recyclerview.widget.RecyclerView".equals(type.getName())) return true;
        return false;
    }
    static void install(Activity activity, Bundle state) {
        if (activity.getClass().getName().equals("com.hengye.share.module.setting.SettingActivity"))
            screens.put(activity,new SettingsSelection(activity,state));
    }
    public static void select(Activity activity, CharSequence label) {
        SettingsSelection selection = screens.get(activity);
        if (selection != null) {
            selection.title = label == null ? null : label.toString();
            activity.getWindow().getDecorView().invalidate();
        }
    }
    static void placeholder(Activity placeholder) {
        for (Activity activity : screens.keySet())
            if (activity.getTaskId() == placeholder.getTaskId()) select(activity,null);
    }
    static void save(Activity activity, Bundle state) {
        SettingsSelection selection = screens.get(activity);
        if (selection != null) state.putString(KEY,selection.title);
    }
    @Override public void refreshBarPalette() {
        tint.setColor(BarColors.accentWithAlpha(BarColors.accent(), 0x1f));
        if (marked != null) marked.invalidate();
    }
    static void remove(Activity activity) {
        SettingsSelection selection = screens.remove(activity);
        if (selection == null) return;
        selection.root.getViewTreeObserver().removeOnPreDrawListener(selection.observer);
        if (selection.marked != null) selection.marked.getOverlay().remove(selection.tint);
        BarColors.forget(selection);
    }
}
