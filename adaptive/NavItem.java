package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

final class NavItem extends View {
    private static final String[] NAMES = {"home", "mail", "local_fire_department", "search"};
    private static final String[] LABELS = {"微博", "消息", "热门", "搜索"};
    private final Drawable outline, filled;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private int ink, accent;
    private boolean capsule, unread;

    NavItem(Context c, int index) {
        super(c);
        density = getResources().getDisplayMetrics().density;
        outline = icon(c, NAMES[index]);
        filled = icon(c, NAMES[index] + "_filled");
        setFocusable(true);
        setContentDescription(LABELS[index]);
    }

    static Drawable icon(Context c, String name) {
        return c.getDrawable(c.getResources().getIdentifier("fold_ic_" + name, "drawable", c.getPackageName())).mutate();
    }

    void update(boolean active, boolean capsule, boolean dark, int accent, boolean unread) {
        int ink = dark ? Color.WHITE : Color.BLACK;
        if (isSelected() == active && this.capsule == capsule && this.ink == ink &&
                this.accent == accent && this.unread == unread) return;
        setSelected(active);
        this.capsule = capsule;
        this.ink = ink;
        this.accent = accent;
        this.unread = unread;
        outline.setTint(ink);
        outline.setAlpha(capsule ? 179 : 255);
        filled.setTint(capsule ? accent : ink);
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float x = getWidth() / 2f, y = getHeight() / 2f;
        int radius = Math.round((capsule ? 12 : 13)*density);
        Drawable icon = isSelected() ? filled : outline;
        icon.setBounds((int)x-radius,(int)y-radius,(int)x+radius,(int)y+radius);
        icon.draw(c);
        if (unread) {
            paint.setColor(accent);
            c.drawCircle(x+radius,y-radius,4*density,paint);
        }
    }
}
