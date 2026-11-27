package com.hengye.share.ui.adaptive;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.WeakHashMap;

/** Only the landing header, history controls, suggestion rows and search input register here. */
public final class SearchColors implements BarColors.Target {
    private static final SearchColors instance = new SearchColors();
    private final WeakHashMap<View,Boolean> roots = new WeakHashMap<>();

    public static void row(View root) { bind(root,false); }
    public static void header(View root) { bind(root,true); }
    private static void bind(View root,boolean header) {
        android.app.Activity owner = BarColors.owner(root);
        if (owner == null || !owner.getClass().getName().endsWith(".search.SearchActivity")) return;
        instance.roots.put(root,header);
        BarColors.watch(instance);
        apply(root,header);
    }
    public void refreshBarPalette() {
        for (java.util.Map.Entry<View,Boolean> entry : roots.entrySet()) apply(entry.getKey(),entry.getValue());
    }
    private static void apply(View root,boolean header) {
        if (header && root.getBackground() instanceof RippleDrawable) {
            RippleDrawable ripple = (RippleDrawable)root.getBackground().mutate();
            if (ripple.getNumberOfLayers() > 0 && ripple.getDrawable(0) instanceof GradientDrawable)
                ((GradientDrawable)ripple.getDrawable(0)).setColor(Color.TRANSPARENT);
        }
        ink(root);
    }
    private static void ink(View v) {
        if (v instanceof TextView) {
            TextView text = (TextView)v;
            text.setTextColor(BarColors.foreground());
            text.setHintTextColor(BarColors.secondary());
        } else if (v instanceof ImageView) {
            ((ImageView)v).setImageTintList(ColorStateList.valueOf(BarColors.foreground()));
        } else if (v instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)v;
            for (int i=0;i<group.getChildCount();i++) ink(group.getChildAt(i));
        }
    }
}
