package com.hengye.share.ui.adaptive;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.Button;

/** Applies the comment tab-strip palette to retry buttons (@id/h0) across all pages. */
public final class RetryButton {
    private static int retryId;
    private static int insetHId, insetVId, radiusId;

    public static void install(Button button) {
        if (button == null || button.isInEditMode()) return;
        if (retryId == 0) {
            Resources res = button.getResources();
            String pkg = button.getContext().getPackageName();
            retryId = res.getIdentifier("h0", "id", pkg);
            insetHId = res.getIdentifier("c8", "dimen", pkg);
            insetVId = res.getIdentifier("c9", "dimen", pkg);
            radiusId = res.getIdentifier("er", "dimen", pkg);
        }
        if (retryId == 0 || button.getId() != retryId) return;
        new Tint(button);
    }

    public static int rippleColor(int textColor) {
        return BarColors.light(textColor) ? 0x33ffffff : 0x1f000000;
    }

    private static final class Tint implements BarColors.Target, View.OnAttachStateChangeListener {
        private final Button button;
        private final GradientDrawable shape;
        private final RippleDrawable ripple;

        Tint(Button button) {
            this.button = button;
            int padL = button.getPaddingLeft(), padT = button.getPaddingTop();
            int padR = button.getPaddingRight(), padB = button.getPaddingBottom();
            Resources res = button.getResources();
            int insetH = insetHId != 0 ? res.getDimensionPixelSize(insetHId) : AdaptiveWindow.dp(button, 4);
            int insetV = insetVId != 0 ? res.getDimensionPixelSize(insetVId) : AdaptiveWindow.dp(button, 6);
            float radius = radiusId != 0 ? res.getDimension(radiusId) : AdaptiveWindow.dp(button, 2);

            shape = new GradientDrawable();
            shape.setShape(GradientDrawable.RECTANGLE);
            shape.setCornerRadius(radius);

            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(radius);
            mask.setColor(0xffffffff);

            ripple = new RippleDrawable(
                    ColorStateList.valueOf(rippleColor(BarColors.tabText())),
                    new InsetDrawable(shape, insetH, insetV, insetH, insetV),
                    new InsetDrawable(mask, insetH, insetV, insetH, insetV));
            button.setBackground(ripple);
            button.setPadding(padL, padT, padR, padB);
            apply();
            button.addOnAttachStateChangeListener(this);
            if (button.isAttachedToWindow()) BarColors.watch(this);
        }

        private void apply() {
            int bg = BarColors.tabSurface();
            int fg = BarColors.tabText();
            shape.setColor(bg);
            ripple.setColor(ColorStateList.valueOf(rippleColor(fg)));
            button.setTextColor(fg);
        }

        @Override public void refreshBarPalette() { apply(); }
        @Override public void onViewAttachedToWindow(View v) { BarColors.watch(this); apply(); }
        @Override public void onViewDetachedFromWindow(View v) { BarColors.forget(this); }
    }
}
