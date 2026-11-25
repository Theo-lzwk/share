package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** The software layer caches the shadow mask, including on pre-28 devices. */
final class CapsuleShadow extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final int pad = AdaptiveWindow.dp(this,48);
    private boolean dark;
    private Path menuShape;
    private float menuRadius;
    void setMenuRadius(float radius) {
        menuShape = new Path();
        menuRadius = radius;
    }
    CapsuleShadow(Context context) {
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE,null);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    void follow(View bar, boolean visible, boolean night) {
        setVisibility(visible && bar.getVisibility()==VISIBLE ? VISIBLE : GONE);
        if (getVisibility()!=VISIBLE) return;
        setX(bar.getX()-pad);
        setY(bar.getY()-pad);
        setAlpha(bar.getAlpha());
        if (dark != night) { dark = night; invalidate(); }
    }
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH) {
        super.onSizeChanged(w,h,oldW,oldH);
        if (menuShape != null) {
            GroupMenu.cardEdge(menuShape,pad,pad,w-pad,h-pad,menuRadius);
            menuShape.close();
        }
    }
    @Override protected void onDraw(Canvas c) {
        int save = c.save();
        if (menuShape != null) c.clipRect(0,pad,getWidth(),getHeight());
        paint.setColor(0xff000000);
        paint.setShadowLayer(AdaptiveWindow.dp(this,24),0,AdaptiveWindow.dp(this,6),dark ? 0x4d000000 : 0x1f000000);
        drawMask(c);
        paint.clearShadowLayer();
        paint.setXfermode(CLEAR);
        drawMask(c);
        paint.setXfermode(null);
        c.restoreToCount(save);
    }
    private void drawMask(Canvas c) {
        if (menuShape != null) c.drawPath(menuShape,paint);
        else {
            float r = (getHeight()-2*pad)/2f;
            c.drawRoundRect(pad,pad,getWidth()-pad,getHeight()-pad,r,r,paint);
        }
    }
    private static final Xfermode CLEAR = new PorterDuffXfermode(PorterDuff.Mode.CLEAR);
}
