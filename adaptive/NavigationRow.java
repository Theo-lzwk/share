package com.hengye.share.ui.adaptive;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.LinearLayout;

final class NavigationRow extends LinearLayout {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Path clip = new android.graphics.Path();
    private ValueAnimator animator;
    private int selected = -1;
    private float position;
    private boolean capsule, dark;
    NavigationRow(Context context) {
        super(context);
        if (android.os.Build.VERSION.SDK_INT < 28) setLayerType(LAYER_TYPE_SOFTWARE,null);
    }

    void select(int index, boolean capsule, boolean dark) {
        if (selected == index && this.capsule == capsule && this.dark == dark) return;
        if (animator != null) animator.cancel();
        if (selected >= 0 && selected != index && capsule && this.capsule && isShown()) {
            animator = ValueAnimator.ofFloat(position,index);
            animator.setDuration(180);
            animator.addUpdateListener(a -> { position = (float)a.getAnimatedValue(); invalidate(); });
            animator.start();
        } else position = index;
        selected = index;
        this.capsule = capsule;
        this.dark = dark;
        invalidate();
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        int saved = canvas.save();
        GlassCapsule.clipShape(canvas,clip,0,0,getWidth(),getHeight(),capsule ? getHeight()/2f : 0);
        if (capsule && selected >= 0 && selected < getChildCount()) {
            float index = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? getChildCount()-1-position : position;
            float x = (index+.5f)*getWidth()/getChildCount();
            paint.setColor(dark ? 0x29ffffff : 0xebffffff);
            paint.setShadowLayer(AdaptiveWindow.dp(this,2),0,AdaptiveWindow.dp(this,1),0x33000000);
            canvas.drawCircle(x,getHeight()/2f,AdaptiveWindow.dp(this,20),paint);
        }
        super.dispatchDraw(canvas);
        canvas.restoreToCount(saved);
    }
}
