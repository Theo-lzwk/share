package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.Window;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Colors resolved by the same theme pass that supplies CustomBottomBar.surfaceColor(). */
public final class BarColors {
    public interface ToolbarInk { void O00000o0(int color); }
    public interface Target { void refreshBarPalette(); }
    public static final int DEFAULT_ACCENT = 0xff1b92e2;
    private static int body = Color.WHITE, primary = Color.BLACK, secondary = 0xff555555;
    private static int tabBg = Color.WHITE, tabFg = Color.BLACK;
    private static int accent = DEFAULT_ACCENT;
    private static final Set<Target> targets = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<Surface> surfaces = Collections.newSetFromMap(new WeakHashMap<>());

    public static int normalizeAccent(int color) {
        return color == 0 ? DEFAULT_ACCENT : (color | 0xff000000);
    }
    public static int accentWithAlpha(int color, int alpha) {
        return (normalizeAccent(color) & 0x00ffffff) | ((alpha & 0xff) << 24);
    }
    public static int onAccent(int color) {
        int c = normalizeAccent(color);
        return 299*((c>>16)&255)+587*((c>>8)&255)+114*(c&255) >= 186000 ? 0xff000000 : 0xffffffff;
    }
    public static void accent(int color) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> accent(color));
            return;
        }
        accent = normalizeAccent(color);
    }
    public static int accent() { return accent; }

    public static void tabPalette(int surface,int text) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> tabPalette(surface,text));
            return;
        }
        tabBg = surface;
        tabFg = text;
    }
    public static int tabSurface() { return tabBg; }
    public static int tabText() { return tabFg; }

    public static void palette(int surface,int text,int muted) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> palette(surface,text,muted));
            return;
        }
        body = surface | 0xff000000;
        primary = readable(body,text);
        secondary = readable(body,muted);
        if (secondary == primary) secondary = readable(body,(primary & 0xffffff) | 0xc4000000);
        for (Surface drawable : new ArrayList<>(surfaces)) drawable.update();
        for (Target target : new ArrayList<>(targets)) {
            if (!(target instanceof View) || ((View)target).isAttachedToWindow()) target.refreshBarPalette();
        }
    }
    public static void watch(Target target) { targets.add(target); }
    public static void forget(Target target) { targets.remove(target); }
    public static int surface() { return body; }
    public static int foreground() { return primary; }
    public static int secondary() { return secondary; }
    public static boolean light(int c) {
        return 299*((c>>16)&255)+587*((c>>8)&255)+114*(c&255) >= 128000;
    }
    private static double channel(int value) {
        double c = value/255.;
        return c <= .04045 ? c/12.92 : Math.pow((c+.055)/1.055,2.4);
    }
    private static double luminance(int c) {
        return .2126*channel((c>>16)&255)+.7152*channel((c>>8)&255)+.0722*channel(c&255);
    }
    public static int readable(int bg,int candidate) {
        double a = luminance(bg), b = luminance(composite(bg,candidate));
        if ((Math.max(a,b)+.05)/(Math.min(a,b)+.05) >= 4.5) return candidate;
        return a > .179 ? Color.BLACK : Color.WHITE;
    }
    private static int composite(int bg,int fg) {
        int a = fg>>>24;
        int r = (((bg>>16)&255)*(255-a)+((fg>>16)&255)*a)/255;
        int g = (((bg>>8)&255)*(255-a)+((fg>>8)&255)*a)/255;
        int b = ((bg&255)*(255-a)+(fg&255)*a)/255;
        return 0xff000000 | r<<16 | g<<8 | b;
    }
    public static int raised() { return composite(body,light(body) ? 0x10000000 : 0x16ffffff); }
    static int ruleColor(boolean dark) { return dark ? 0x1fffffff : 0x1f000000; }
    static float ruleWidth(float density) { return density*.5f; }

    static Activity owner(View v) {
        Context c = v.getContext();
        while (c instanceof ContextWrapper && !(c instanceof Activity)) c = ((ContextWrapper)c).getBaseContext();
        return c instanceof Activity ? (Activity)c : null;
    }
    public static boolean ordinary(View v) {
        Activity a = owner(v);
        if (a == null) return false;
        String page = a.getClass().getName();
        return page.startsWith("com.hengye.share.") && !page.endsWith(".StatusActivity") && !page.endsWith(".GalleryActivity")
                && !page.endsWith(".PersonalHomepageActivity") && !page.endsWith(".TopicHomePageActivity")
                && !page.contains(".sso.") && !page.contains(".accountmanage.");
    }
    public static void status(Activity a,int color) {
        Window w = a.getWindow();
        if (w.getStatusBarColor() != color) w.setStatusBarColor(color);
        if (Build.VERSION.SDK_INT >= 23) {
            View decor = w.getDecorView();
            int flags = decor.getSystemUiVisibility();
            int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            int next = light(color) ? flags | mask : flags & ~mask;
            if (next != flags) decor.setSystemUiVisibility(next);
        }
    }
    private static int fakeStatusId, statusTintId;
    public static void pageStatus(Activity a,int color) {
        status(a,color);
        View decor = a.getWindow().getDecorView();
        if (fakeStatusId == 0) {
            fakeStatusId = AdaptiveWindow.id(decor,"acw");
            statusTintId = AdaptiveWindow.id(decor,"acx");
        }
        colorStatusLayer(decor.findViewById(fakeStatusId),color);
        colorStatusLayer(decor.findViewById(statusTintId),Color.TRANSPARENT);
    }
    private static void colorStatusLayer(View layer,int color) {
        if (layer != null && layer.isShown() && (!(layer.getBackground() instanceof ColorDrawable)
                || ((ColorDrawable)layer.getBackground()).getColor() != color)) layer.setBackgroundColor(color);
    }
    public static void status(View bar) {
        Activity a = owner(bar);
        if (a != null && !SettingsSheet.isSheetActive(a) && bar.isShown()
                && a.getWindow().getDecorView() == bar.getRootView()) pageStatus(a,body);
    }
    public static ColorDrawable background() { return new Surface(false,0); }
    public static void searchHost(View host) {
        paint(host,false);
        View bar = host.findViewById(AdaptiveWindow.id(host,"i_"));
        if (bar != null) paintBar(bar);
    }
    static void paintPlaceholder(View bar,int surface) {
        paintBar(bar);
        ((Surface)bar.getBackground()).update(surface);
    }
    public static void paintBar(View bar) { paint(bar,true); }
    private static final WeakHashMap<View,CoverState> covers = new WeakHashMap<>();
    private static final class CoverState {
        final android.graphics.drawable.Drawable background;
        final int color, lightFlag;
        CoverState(View bar,Window w) {
            background = bar.getBackground();
            color = w.getStatusBarColor();
            lightFlag = w.getDecorView().getSystemUiVisibility() & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }
    }
    public static void cover(View bar,float fraction,int openInk) {
        if (bar == null) return;
        Activity a = owner(bar);
        if (a == null) return;
        Window w = a.getWindow();
        if (fraction == 1f) {
            if (!covers.containsKey(bar)) covers.put(bar,new CoverState(bar,w));
            paintBar(bar);
            ((ToolbarInk)bar).O00000o0(primary);
            status(a,body);
        } else {
            CoverState previous = covers.remove(bar);
            if (previous != null) {
                bar.setBackground(previous.background);
                ((ToolbarInk)bar).O00000o0(openInk);
                w.setStatusBarColor(previous.color);
                View decor = w.getDecorView();
                decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
                        | previous.lightFlag);
            }
        }
    }
    public static void paint(View v,boolean rule) {
        if (!(v.getBackground() instanceof Surface) || ((Surface)v.getBackground()).rule != rule)
            v.setBackground(new Surface(rule,v.getResources().getDisplayMetrics().density));
    }
    private static final class Surface extends ColorDrawable {
        final boolean rule;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float width;
        Surface(boolean rule,float density) {
            this.rule = rule;
            width = ruleWidth(density);
            surfaces.add(this);
            update();
        }
        void update() { update(body); }
        void update(int color) { setColor(color); paint.setColor(ruleColor(!light(color))); invalidateSelf(); }
        @Override public void draw(Canvas c) {
            super.draw(c);
            Rect r = getBounds();
            if (rule) c.drawRect(r.left,r.bottom-width,r.right,r.bottom,paint);
        }
    }
}
