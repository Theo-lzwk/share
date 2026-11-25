package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

final class DetailControls implements BarColors.Target {
    private final Activity activity;
    private final DetailLayout detail;
    private final MenuItem ratio, toggle;
    private String previousMode;
    private int previousInk;
    private boolean previousCollapsed, pending;

    DetailControls(Activity activity, Menu menu, DetailLayout detail) {
        this.activity = activity;
        this.detail = detail;
        ratio = menu.add("分栏比例");
        toggle = menu.add("收起评论");
        ratio.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        toggle.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        ratio.setOnMenuItemClickListener(item -> {
            String label = SplitPreference.cycle(activity);
            Toast.makeText(activity,"分栏比例：" + label,Toast.LENGTH_SHORT).show();
            update();
            return true;
        });
        toggle.setOnMenuItemClickListener(item -> {
            detail.collapse(!detail.isCollapsed());
            update();
            return true;
        });
    }

    @Override public void refreshBarPalette() {
        if (detail.isAttachedToWindow()) update();
    }

    void schedule() {
        if (pending) return;
        pending = true;
        detail.post(() -> { pending = false; update(); });
    }

    void update() {
        boolean capable = detail.canCollapse(), collapsed = detail.isCollapsed();
        if (ratio.isVisible() != (capable && !collapsed)) ratio.setVisible(capable && !collapsed);
        if (toggle.isVisible() != capable) toggle.setVisible(capable);
        if (!capable) return;
        String mode = SplitPreference.mode(activity);
        int ink = BarColors.foreground();
        if (mode.equals(previousMode) && ink == previousInk && previousCollapsed == collapsed) return;
        previousMode = mode;
        previousInk = ink;
        previousCollapsed = collapsed;
        String action = collapsed ? "展开评论" : "收起评论";
        toggle.setTitle(action);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            toggle.setContentDescription(action);
            ratio.setContentDescription("分栏比例");
        }
        String name = collapsed ? "fold_ic_right_panel_open" : "fold_ic_right_panel_close";
        Drawable icon = activity.getDrawable(activity.getResources().getIdentifier(name,"drawable",activity.getPackageName())).mutate();
        icon.setTint(ink);
        toggle.setIcon(icon);
        ratio.setIcon(new RatioIcon(ink,AdaptiveWindow.dp(detail,24),SplitPreference.fraction(mode)));
    }

    private static final class RatioIcon extends Drawable {
        final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int size;
        final float fraction;
        RatioIcon(int color, int size, float fraction) {
            this.size = size;
            this.fraction = fraction;
            pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeWidth(1.8f);
            pen.setColor(color);
        }
        public int getIntrinsicWidth() { return size; }
        public int getIntrinsicHeight() { return size; }
        public void draw(Canvas c) {
            Rect b = getBounds();
            int save = c.save();
            c.translate(b.left,b.top);
            c.scale(b.width()/24f,b.height()/24f);
            c.drawRoundRect(2,4,22,20,2,2,pen);
            float x = 2+20*fraction;
            c.drawLine(x,4,x,20,pen);
            c.restoreToCount(save);
        }
        public void setAlpha(int alpha) { pen.setAlpha(alpha); invalidateSelf(); }
        public void setColorFilter(ColorFilter filter) { pen.setColorFilter(filter); invalidateSelf(); }
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
