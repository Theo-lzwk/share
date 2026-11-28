package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Switch;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Colors resolved by the same theme pass that supplies CustomBottomBar.surfaceColor(). */
public final class BarColors {
    public interface ToolbarInk { void O00000o0(int color); }
    public interface Target { void refreshBarPalette(); }
    public static final int DEFAULT_ACCENT = 0xff1b92e2;
    public static final double TITLE_MIN_CONTRAST = 3.0;
    public static final int SWITCH_TRACK_ON_ALPHA = 0x4d;
    public static final int SWITCH_THUMB_OFF_LIGHT = 0xfff1f1f1;
    public static final int SWITCH_THUMB_OFF_DARK = 0xffbdbdbd;
    public static final int SWITCH_TRACK_OFF_LIGHT = 0x42000000;
    public static final int SWITCH_TRACK_OFF_DARK = 0x4dffffff;
    private static final int SWITCH_THUMB_DISABLED_LIGHT = 0xffe0e0e0;
    private static final int SWITCH_THUMB_DISABLED_DARK = 0xff616161;
    private static final int SWITCH_TRACK_DISABLED_LIGHT = 0x1f000000;
    private static final int SWITCH_TRACK_DISABLED_DARK = 0x1fffffff;
    private static final int[][] SWITCH_STATES = {
            {-android.R.attr.state_enabled},
            {android.R.attr.state_checked},
            {}
    };
    private static volatile Method switchThumbMethod, switchTrackMethod;
    private static volatile boolean switchMethodsResolved;
    private static int body = Color.WHITE, primary = Color.BLACK, secondary = 0xff555555;
    private static int tabBg = Color.WHITE, tabFg = Color.BLACK;
    private static int accent = DEFAULT_ACCENT;
    private static boolean titleThemed, titleOrdinaryLight = true, toolbarInkReady, paletteReady;
    private static int titleThemeColor = DEFAULT_ACCENT, toolbarInkColor = DEFAULT_ACCENT;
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

    /** Returns {thumbOn, thumbOff, trackOn, trackOff} for theme-colored switches. */
    public static int[] switchColors(int accentColor, boolean dark) {
        int thumbOn = normalizeAccent(accentColor);
        int trackOn = accentWithAlpha(thumbOn, SWITCH_TRACK_ON_ALPHA);
        int thumbOff = dark ? SWITCH_THUMB_OFF_DARK : SWITCH_THUMB_OFF_LIGHT;
        int trackOff = dark ? SWITCH_TRACK_OFF_DARK : SWITCH_TRACK_OFF_LIGHT;
        return new int[]{thumbOn, thumbOff, trackOn, trackOff};
    }

    public static void tintSwitch(View view) {
        if (view == null) return;
        boolean dark = !light(body);
        int[] colors = switchColors(accent, dark);
        int disabledThumb = dark ? SWITCH_THUMB_DISABLED_DARK : SWITCH_THUMB_DISABLED_LIGHT;
        int disabledTrack = dark ? SWITCH_TRACK_DISABLED_DARK : SWITCH_TRACK_DISABLED_LIGHT;
        ColorStateList thumbTint = new ColorStateList(SWITCH_STATES, new int[]{disabledThumb, colors[0], colors[1]});
        ColorStateList trackTint = new ColorStateList(SWITCH_STATES, new int[]{disabledTrack, colors[2], colors[3]});
        if (view instanceof Switch) {
            if (Build.VERSION.SDK_INT >= 23) {
                Switch sw = (Switch) view;
                sw.setThumbTintList(thumbTint);
                sw.setTrackTintList(trackTint);
            }
            return;
        }
        try {
            if (!switchMethodsResolved) {
                Method thumb = null, track = null;
                for (Class<?> c = view.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    try {
                        thumb = c.getMethod("setThumbTintList", ColorStateList.class);
                        track = c.getMethod("setTrackTintList", ColorStateList.class);
                        break;
                    } catch (NoSuchMethodException ignored) {
                    }
                }
                if (thumb != null && track != null) {
                    switchThumbMethod = thumb;
                    switchTrackMethod = track;
                    switchMethodsResolved = true;
                }
            }
            Method thumb = switchThumbMethod;
            Method track = switchTrackMethod;
            if (thumb != null && track != null) {
                thumb.invoke(view, thumbTint);
                track.invoke(view, trackTint);
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w("BarColors", "Cannot tint switch " + view.getClass().getName(), failure);
        }
    }

    public static void titleTheme(boolean enabled, boolean ordinaryLight, int themeColor, int toolbarInk) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
            new android.os.Handler(android.os.Looper.getMainLooper()).post(
                    () -> titleTheme(enabled, ordinaryLight, themeColor, toolbarInk));
            return;
        }
        titleThemed = enabled;
        titleOrdinaryLight = ordinaryLight;
        titleThemeColor = normalizeAccent(themeColor);
        if (toolbarInk != 0) {
            toolbarInkColor = toolbarInk;
            toolbarInkReady = true;
        }
    }
    public static int toolbarInk() { return toolbarInkColor; }
    public static int resolveHomeMenuInk(boolean ready, int pushedInk) {
        return ready ? pushedInk : 0;
    }
    public static int homeMenuInk() { return resolveHomeMenuInk(toolbarInkReady, toolbarInkColor); }
    public static boolean isTitleThemeActive() {
        return titleThemed && titleOrdinaryLight && light(body);
    }
    private static double contrast(double a, double b) {
        return (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
    }
    public static int readableTitle(int bg, int candidate) {
        int bgOpaque = bg | 0xff000000;
        int fg = candidate | 0xff000000;
        double a = luminance(bgOpaque);
        if (contrast(a, luminance(fg)) >= TITLE_MIN_CONTRAST) return fg;
        int r = (fg >> 16) & 255, g = (fg >> 8) & 255, b = fg & 255;
        for (int step = 1; step <= 100; step++) {
            double scale = (100 - step) / 100.0;
            int nr = (int) Math.round(r * scale);
            int ng = (int) Math.round(g * scale);
            int nb = (int) Math.round(b * scale);
            int shaded = 0xff000000 | (nr << 16) | (ng << 8) | nb;
            if (contrast(a, luminance(shaded)) >= TITLE_MIN_CONTRAST) return shaded;
        }
        return readable(bgOpaque, fg);
    }
    public static int resolveTitleColor(boolean enabled, boolean ordinaryLight, int surface, int themeColor, int fallback) {
        if (!enabled || !ordinaryLight || !light(surface)) return fallback;
        return readableTitle(surface | 0xff000000, normalizeAccent(themeColor));
    }
    public static int titleColor(int fallback) {
        return resolveTitleColor(titleThemed, titleOrdinaryLight, body, titleThemeColor, fallback);
    }
    public static boolean shouldTintTitleForPage(String page, boolean collapsedCover) {
        if (page == null || !page.startsWith("com.hengye.share.")) return false;
        if (page.endsWith(".PersonalHomepageActivity")) return false;
        if (page.endsWith(".GalleryActivity") || page.contains(".sso.") || page.contains(".accountmanage.")) return false;
        if (page.endsWith(".TopicHomePageActivity")) return collapsedCover;
        return true;
    }
    public static boolean shouldTintTitle(View bar) {
        if (bar == null) return false;
        Activity a = owner(bar);
        if (a == null) return false;
        return shouldTintTitleForPage(a.getClass().getName(), covers.containsKey(bar));
    }
    public static int titleColor(View bar, int fallback) {
        return shouldTintTitle(bar) ? titleColor(fallback) : fallback;
    }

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
        int nextBody = surface | 0xff000000;
        if (paletteReady && nextBody != body) {
            ThemeTransition.prepareBeforeTheme();
        }
        paletteReady = true;
        body = nextBody;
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

    public static boolean isBitmapDrawable(Drawable drawable) {
        return containsBitmapDrawable(drawable, 0);
    }

    private static boolean containsBitmapDrawable(Drawable drawable, int depth) {
        if (drawable == null || depth > 8) return false;
        if (drawable instanceof BitmapDrawable) return true;
        Drawable portraitInner = TopBar.unwrapPortrait(drawable);
        if (portraitInner != null && portraitInner != drawable && containsBitmapDrawable(portraitInner, depth + 1)) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 23 && drawable instanceof DrawableWrapper) {
            Drawable inner = ((DrawableWrapper) drawable).getDrawable();
            if (inner != null && inner != drawable && containsBitmapDrawable(inner, depth + 1)) return true;
        }
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                Drawable layer = layers.getDrawable(i);
                if (layer != null && layer != drawable && containsBitmapDrawable(layer, depth + 1)) return true;
            }
        }
        if (drawable instanceof DrawableContainer) {
            Drawable current = drawable.getCurrent();
            if (current != null && current != drawable && containsBitmapDrawable(current, depth + 1)) return true;
        }
        Drawable wrapped = unwrapDrawableReflect(drawable);
        return wrapped != null && wrapped != drawable && containsBitmapDrawable(wrapped, depth + 1);
    }

    private static Drawable unwrapDrawableReflect(Drawable drawable) {
        Class<?> c = drawable.getClass();
        if (c.getName().startsWith("android.graphics.drawable.")) return null;
        for (String name : new String[]{"getWrappedDrawable", "getDrawable"}) {
            try {
                Method m = c.getMethod(name);
                if (Drawable.class.isAssignableFrom(m.getReturnType())) {
                    Object res = m.invoke(drawable);
                    if (res instanceof Drawable && res != drawable) return (Drawable) res;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        return null;
    }

    static void clearDrawableTint(Drawable drawable, int depth) {
        if (drawable == null || depth > 8) return;
        drawable.setTintList(null);
        drawable.clearColorFilter();
        Drawable portraitInner = TopBar.unwrapPortrait(drawable);
        if (portraitInner != null && portraitInner != drawable) clearDrawableTint(portraitInner, depth + 1);
        if (Build.VERSION.SDK_INT >= 23 && drawable instanceof DrawableWrapper) {
            Drawable inner = ((DrawableWrapper) drawable).getDrawable();
            if (inner != null && inner != drawable) clearDrawableTint(inner, depth + 1);
        }
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                Drawable layer = layers.getDrawable(i);
                if (layer != null && layer != drawable) clearDrawableTint(layer, depth + 1);
            }
        }
        if (drawable instanceof DrawableContainer) {
            Drawable current = drawable.getCurrent();
            if (current != null && current != drawable) clearDrawableTint(current, depth + 1);
        }
        Drawable wrapped = unwrapDrawableReflect(drawable);
        if (wrapped != null && wrapped != drawable) clearDrawableTint(wrapped, depth + 1);
    }

    public static boolean shouldTintNavIconForPage(String page, boolean isBitmap) {
        return !isBitmap;
    }

    public static boolean shouldTintToolbarIcon(View bar, Drawable drawable) {
        if (drawable == null) return false;
        if (TopBar.isAvatarDrawable(drawable) || isBitmapDrawable(drawable)) {
            clearDrawableTint(drawable, 0);
            return false;
        }
        Activity a = bar != null ? owner(bar) : null;
        String page = a != null ? a.getClass().getName() : null;
        return shouldTintNavIconForPage(page, false);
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
        if (ProfileTopBar.isPersonalHomepage(a) && ProfileTopBar.handleCover(bar, fraction, openInk)) {
            CoverState previous = covers.remove(bar);
            if (previous != null && bar.getBackground() != null) {
                bar.setBackground(null);
            }
            return;
        }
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
