package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ScrollView;

/** Geometry of the login Activity only. All original page views retain their IDs. */
public final class LoginCard {
    private static final String SSO = "com.hengye.share.module.sso.";

    public static int limitDp(String name) {
        switch (name) {
            case SSO + "WeiboWebAuthorizeActivity": return 600;
            case SSO + "ThirdPartyLoginActivity":
            case SSO + "WeiboVerifiedCodeActivity":
            case SSO + "WeiboSafetyVerifyActivity":
            case SSO + "WeiboSmsVerifyActivity":
            case "com.hengye.share.module.accountmanage.AccountManageActivity": return 480;
            default: return 0;
        }
    }

    public static boolean wide(int width, int height, int smallest) {
        return smallest >= 600 || (width >= 600 && width > height);
    }

    private final Activity activity;
    private final int limit, formAnchor;
    private FrameLayout content;
    private boolean wide, styled;
    private int left, right, originalAdjust;
    private final ColorDrawable leftGutter = new ColorDrawable();
    private final ColorDrawable rightGutter = new ColorDrawable();
    private ScrollView scroll;
    private ViewGroup.LayoutParams originalParams;

    static LoginCard install(Activity activity, View decor) {
        String name = activity.getClass().getName();
        int limit = limitDp(name);
        if (limit == 0) return null;
        LoginCard card = new LoginCard(activity, limit, name);
        // AppCompat can replace android.R.id.content while installing its sub-decor in onCreate.
        decor.post(() -> {
            View host = activity.findViewById(android.R.id.content);
            if (host instanceof FrameLayout && !activity.isDestroyed()) {
                card.content = (FrameLayout)host;
                host.getViewTreeObserver().addOnGlobalLayoutListener(card::schedule);
                card.apply();
            }
        });
        return card;
    }

    private LoginCard(Activity activity, int limit, String name) {
        this.activity = activity;
        this.limit = limit;
        // Direct children of the native forms in ag, ay and b2 respectively.
        String anchor = name.equals(SSO + "WeiboWebAuthorizeActivity") ? "gf" :
                name.equals(SSO + "WeiboSafetyVerifyActivity") ? "alv" :
                name.equals(SSO + "WeiboSmsVerifyActivity") ? "aku" : null;
        formAnchor = anchor == null ? 0 :
                activity.getResources().getIdentifier(anchor, "id", activity.getPackageName());
    }

    void windowChanged(int w, int h, int sw) {
        wide = wide(w,h,sw);
        schedule();
    }

    private final Runnable resize = this::apply;

    private void schedule() {
        if (content == null) return;
        content.removeCallbacks(resize);
        content.post(resize);
    }

    private void apply() {
        if (content == null || content.getWidth() == 0) return;
        Window window = activity.getWindow();
        int mode = window.getAttributes().softInputMode;
        int mask = WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST;
        if (!wide) {
            if (!styled) return;
            unwrapForm();
            content.getOverlay().remove(leftGutter);
            content.getOverlay().remove(rightGutter);
            content.setPadding(left,content.getPaddingTop(),right,content.getPaddingBottom());
            window.setSoftInputMode((mode & ~mask) | originalAdjust);
            styled = false;
            return;
        }
        if (content.getChildCount() == 0) return;
        if (!styled) {
            styled = true;
            content.getOverlay().add(leftGutter);
            content.getOverlay().add(rightGutter);
            left = content.getPaddingLeft();
            right = content.getPaddingRight();
            originalAdjust = mode & mask;
            window.setSoftInputMode((mode & ~mask) | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        Drawable page = content.getChildAt(0).getBackground();
        int color;
        if (page instanceof ColorDrawable && Color.alpha(((ColorDrawable)page).getColor()) == 255) {
            color = ((ColorDrawable)page).getColor();
        } else {
            TypedArray colors = activity.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
            try { color = colors.getColor(0,Color.WHITE); } finally { colors.recycle(); }
        }
        int extra = Math.max(0,content.getWidth()-left-right-AdaptiveWindow.dp(content,limit));
        int l = left + extra/2, r = right + extra-extra/2;
        if (leftGutter.getColor() != color) {
            leftGutter.setColor(color);
            rightGutter.setColor(color);
        }
        leftGutter.setBounds(left,0,l,content.getHeight());
        rightGutter.setBounds(content.getWidth()-r,0,content.getWidth()-right,content.getHeight());
        if (content.getPaddingLeft()!=l || content.getPaddingRight()!=r)
            content.setPadding(l,content.getPaddingTop(),r,content.getPaddingBottom());
        wrapForm();
    }

    private void wrapForm() {
        if (formAnchor == 0) return;
        View anchor = content.findViewById(formAnchor);
        if (anchor == null || !(anchor.getParent() instanceof ViewGroup)) return;
        View form = (View)anchor.getParent();
        if (!(form.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup)form.getParent();
        if (scroll != null && scroll.getChildCount() == 1 &&
                ((FrameLayout)scroll.getChildAt(0)).getChildAt(0) == form) return;
        int index = parent.indexOfChild(form);
        originalParams = form.getLayoutParams();
        View focus = form.findFocus();
        parent.removeViewAt(index);
        scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        FrameLayout center = new FrameLayout(activity);
        center.addView(form,new FrameLayout.LayoutParams(-1,-2,Gravity.CENTER));
        scroll.addView(center,new FrameLayout.LayoutParams(-1,-2));
        parent.addView(scroll,index,originalParams);
        // The ag form previously wrapped its height inside a full-height FrameLayout.
        if (originalParams.height == ViewGroup.LayoutParams.WRAP_CONTENT && parent instanceof FrameLayout) {
            FrameLayout.LayoutParams bounds = new FrameLayout.LayoutParams((FrameLayout.LayoutParams)originalParams);
            bounds.height = ViewGroup.LayoutParams.MATCH_PARENT;
            scroll.setLayoutParams(bounds);
        }
        if (focus != null) focus.requestFocus();
    }

    private void unwrapForm() {
        if (scroll == null) return;
        if (scroll.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup)scroll.getParent();
            int index = parent.indexOfChild(scroll);
            FrameLayout center = (FrameLayout)scroll.getChildAt(0);
            View form = center.getChildAt(0);
            View focus = form.findFocus();
            center.removeView(form);
            parent.removeViewAt(index);
            parent.addView(form,index,originalParams);
            if (focus != null) focus.requestFocus();
        }
        scroll = null;
    }
}
