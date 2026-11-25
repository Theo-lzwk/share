package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class SettingsPlaceholderActivity extends Activity {
    private static final Set<SettingsPlaceholderActivity> pages =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static int themeId, bodyColor, hintColor;
    private View toolbar;
    private TextView hint;

    public static void palette(int theme, int surface, int text) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(() -> palette(theme, surface, text));
            return;
        }
        themeId = theme;
        bodyColor = surface;
        hintColor = text;
        for (SettingsPlaceholderActivity page : pages) page.applyPalette();
    }

    @Override protected void onCreate(Bundle state) {
        if (themeId != 0) setTheme(themeId);
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        super.onCreate(state);
        hint = new TextView(this);
        hint.setText("选择左侧的设置项");
        hint.setGravity(Gravity.CENTER);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setFitsSystemWindows(true);
        toolbar = new View(this);
        content.addView(toolbar, -1, 0);
        content.addView(hint, new LinearLayout.LayoutParams(-1, 0, 1f));
        content.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
            if (r-l != or-ol || b-t != ob-ot) updateToolbarHeight();
        });
        setContentView(content);
        pages.add(this);
        applyPalette();
    }
    private void updateToolbarHeight() {
        int attr = getResources().getIdentifier("actionBarSize", "attr", getPackageName());
        TypedArray size = obtainStyledAttributes(new int[]{attr});
        int height;
        try { height = size.getDimensionPixelSize(0, 0); }
        finally { size.recycle(); }
        android.view.ViewGroup.LayoutParams params = toolbar.getLayoutParams();
        if (height > 0 && height != params.height) {
            params.height = height;
            toolbar.setLayoutParams(params);
        }
    }

    private void applyPalette() {
        int surface = bodyColor;
        if (themeId != 0) {
            setTheme(themeId);
            hint.setTextColor(hintColor);
        } else {
            TypedArray colors = obtainStyledAttributes(new int[]{
                    android.R.attr.colorBackground, android.R.attr.textColorSecondary});
            try {
                surface = colors.getColor(0, hint.getSolidColor());
                hint.setTextColor(colors.getColorStateList(1));
            } finally { colors.recycle(); }
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(surface));
        hint.setBackgroundColor(surface);
        BarColors.paintPlaceholder(toolbar,surface);
        updateToolbarHeight();
        BarColors.status(this,surface);
    }
    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        applyPalette();
    }
    @Override protected void onDestroy() {
        pages.remove(this);
        super.onDestroy();
    }
    @Override protected void onResume() {
        super.onResume();
        SettingsSelection.placeholder(this);
    }
}
