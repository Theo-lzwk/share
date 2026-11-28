package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * PersonalHomepageActivity top bar frosted-glass collapse surface (C1) and circular cover button
 * plates (C2). Strictly scoped to PersonalHomepageActivity; TopicHomePageActivity is untouched.
 */
public final class ProfileTopBar {
    public static final int MODE_BLURRED_COVER = 1;
    public static final int MODE_DARK_FROST = 2;
    public static final int MODE_LEGACY_LIGHT = 3;
    public static final int MODE_LEGACY_DARK = 4;

    public static final float FADE_START_FRACTION = 0.75f;
    public static final int CIRCLE_DIAMETER_DP = 38;
    public static final int CIRCLE_FILL_COLOR = 0x59000000;
    public static final int CIRCLE_STROKE_COLOR = 0x40FFFFFF;
    public static final int BLUR_SCRIM_COLOR = 0x78181A1F;
    public static final int DARK_FROST_COLOR = 0xE01A1D23;
    public static final int HAIRLINE_COLOR = 0x2EFFFFFF;

    private static final int BLUR_TARGET_WIDTH = 120;
    private static final int BLUR_TARGET_HEIGHT = 48;
    private static final int BLUR_RADIUS = 6;
    private static final int BLUR_PASSES = 3;

    private static final WeakHashMap<Activity, ProfileTopBar> instances = new WeakHashMap<>();

    private final Activity activity;
    private final ViewGroup toolbarLayout;
    private final ViewGroup toolbar;
    private final ImageView coverView;
    private final BackdropView backdropView;
    private ColorFilter whiteSrcIn;

    private boolean glassEnabled;
    private boolean attached;
    private float fraction;
    private int lastAppliedInk;
    private boolean hasCover;
    private Bitmap blurredCover;
    private WeakReference<Drawable> cachedDrawableRef = new WeakReference<>(null);
    private WeakReference<Bitmap> cachedBitmapRef = new WeakReference<>(null);
    private int cachedBitmapGen = -1;
    private int cachedWidth = -1;
    private int cachedHeight = -1;
    private int lastBackdropHeight = -1;

    private final SharedPreferences.OnSharedPreferenceChangeListener prefsListener = (p, key) -> {
        if ("glass_effect".equals(key)) {
            onGlassPreferenceChanged(p.getBoolean("glass_effect", true));
        }
    };

    private ProfileTopBar(Activity activity, ViewGroup toolbarLayout, ViewGroup toolbar, ImageView coverView) {
        this.activity = activity;
        this.toolbarLayout = toolbarLayout;
        this.toolbar = toolbar;
        this.coverView = coverView;
        this.glassEnabled = isGlassEnabled(toolbarLayout);
        this.backdropView = new BackdropView(activity);
        insertBackdrop();
    }

    public static int resolveMode(boolean glassEnabled, boolean hasCover, boolean darkSurface) {
        if (glassEnabled) {
            return hasCover ? MODE_BLURRED_COVER : MODE_DARK_FROST;
        }
        return darkSurface ? MODE_LEGACY_DARK : MODE_LEGACY_LIGHT;
    }

    public static float frostedAlpha(float fraction) {
        if (fraction <= FADE_START_FRACTION) return 0f;
        if (fraction >= 1f) return 1f;
        return (fraction - FADE_START_FRACTION) / (1f - FADE_START_FRACTION);
    }

    public static float circleAlpha(float fraction) {
        if (fraction <= 0f) return 1f;
        if (fraction >= 1f) return 0f;
        return 1f - fraction;
    }

    public static int resolveMoreIconColor(boolean glassEnabled, float fraction, int collapsedInk) {
        if (glassEnabled) return Color.WHITE;
        float t = Math.max(0f, Math.min(1f, fraction));
        return blendArgb(Color.WHITE, collapsedInk, t);
    }

    public static float circleCenterX(int boundsLeft, int boundsWidth, int paddingLeft, int paddingRight,
            boolean hasCompoundIcon, int iconWidth) {
        if (hasCompoundIcon && iconWidth > 0) {
            return boundsLeft + paddingLeft + iconWidth * 0.5f;
        }
        return boundsLeft + paddingLeft + (boundsWidth - paddingLeft - paddingRight) * 0.5f;
    }

    public static float backdropTranslationY(int toolbarBottom, int totalHeight, int backdropTop) {
        return (toolbarBottom - totalHeight) - backdropTop;
    }

    public static float backdropWindowTop(int parentWindowTop, int backdropTop, float translationY) {
        return parentWindowTop + backdropTop + translationY;
    }

    public static boolean isPersonalHomepage(Activity activity) {
        return activity != null && activity.getClass().getName().endsWith(".PersonalHomepageActivity");
    }

    public static boolean isGlassEnabled(View view) {
        if (view == null) return true;
        Context c = view.getContext();
        return c == null || SplitPreference.prefs(c).getBoolean("glass_effect", true);
    }

    public static int statusBarScrimColor(View view, int surface) {
        return isGlassEnabled(view) ? Color.TRANSPARENT : surface;
    }

    public static boolean shouldUseLegacyScrim(View view) {
        return !isGlassEnabled(view);
    }

    public static int moreIconColor(View view, float fraction, int collapsedInk) {
        return resolveMoreIconColor(isGlassEnabled(view), fraction, collapsedInk);
    }

    static ProfileTopBar install(Activity activity, View toolbarLayoutView, View toolbarView) {
        if (!isPersonalHomepage(activity)) return null;
        ProfileTopBar existing = instances.get(activity);
        if (existing != null) {
            existing.attachPreferenceListener();
            existing.sync();
            return existing;
        }
        if (!(toolbarLayoutView instanceof ViewGroup) || !(toolbarView instanceof ViewGroup)) return null;
        int coverId = AdaptiveWindow.id(toolbarLayoutView, "us");
        View foundCover = coverId != 0 ? toolbarLayoutView.findViewById(coverId) : null;
        ImageView cover = foundCover instanceof ImageView ? (ImageView) foundCover : null;
        ProfileTopBar bar = new ProfileTopBar(activity, (ViewGroup) toolbarLayoutView, (ViewGroup) toolbarView, cover);
        instances.put(activity, bar);
        bar.attachPreferenceListener();
        bar.sync();
        return bar;
    }

    static void detach(Activity activity) {
        if (activity == null) return;
        ProfileTopBar bar = instances.remove(activity);
        if (bar != null) bar.release();
    }

    /**
     * Called by BarColors.cover() only for PersonalHomepageActivity.
     * Returns true when glass_effect is ON and ProfileTopBar handled the collapsed top bar;
     * returns false when glass_effect is OFF so legacy BarColors.cover() runs unchanged.
     */
    static boolean handleCover(View bar, float fraction, int openInk) {
        Activity a = BarColors.owner(bar);
        if (!isPersonalHomepage(a)) return false;
        ProfileTopBar topBar = instances.get(a);
        if (topBar == null) {
            View tl = findByIdName(a, "jm");
            topBar = install(a, tl, bar);
        }
        if (topBar == null) return false;
        return topBar.onCollapseFraction(fraction);
    }

    void onPreDraw() {
        sync();
    }

    void onConfigurationChanged() {
        lastBackdropHeight = -1;
        sync();
    }

    private void attachPreferenceListener() {
        if (attached) return;
        attached = true;
        SplitPreference.prefs(activity).registerOnSharedPreferenceChangeListener(prefsListener);
    }

    private void release() {
        if (attached) {
            attached = false;
            SplitPreference.prefs(activity).unregisterOnSharedPreferenceChangeListener(prefsListener);
        }
        if (blurredCover != null) {
            blurredCover.recycle();
            blurredCover = null;
        }
    }

    private void insertBackdrop() {
        if (backdropView.getParent() != null) return;
        int insertIndex = Math.min(1, toolbarLayout.getChildCount());
        int a00Id = AdaptiveWindow.id(toolbarLayout, "a00");
        if (a00Id != 0) {
            for (int i = 0; i < toolbarLayout.getChildCount(); i++) {
                if (toolbarLayout.getChildAt(i).getId() == a00Id) {
                    insertIndex = i + 1;
                    break;
                }
            }
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1, Gravity.TOP);
        backdropView.setFitsSystemWindows(true);
        toolbarLayout.addView(backdropView, insertIndex, lp);
        backdropView.setVisibility(View.INVISIBLE);
        backdropView.setAlpha(0f);
    }

    private void onGlassPreferenceChanged(boolean enabled) {
        if (glassEnabled == enabled) return;
        glassEnabled = enabled;
        lastAppliedInk = 0;
        if (!enabled) {
            backdropView.setAlpha(0f);
            backdropView.setVisibility(View.GONE);
        }
        if (toolbarLayout instanceof BarColors.Target) {
            ((BarColors.Target) toolbarLayout).refreshBarPalette();
        } else {
            sync();
        }
    }

    private boolean onCollapseFraction(float nextFraction) {
        this.fraction = Math.max(0f, Math.min(1f, nextFraction));
        this.glassEnabled = isGlassEnabled(toolbarLayout);
        syncButtons();
        if (!glassEnabled) {
            backdropView.setAlpha(0f);
            backdropView.setVisibility(View.GONE);
            lastAppliedInk = 0;
            return false;
        }
        if (toolbar.getBackground() != null) {
            toolbar.setBackground(null);
        }
        ensureWhiteToolbarInk();
        applyGlassStatusBar();
        syncCoverDrawable();
        syncBackdropGeometry();
        updateBackdropVisibility();
        return true;
    }

    private void sync() {
        syncButtons();
        if (!glassEnabled) {
            if (backdropView.getVisibility() != View.GONE) {
                backdropView.setAlpha(0f);
                backdropView.setVisibility(View.GONE);
            }
            return;
        }
        ensureTitleWhite();
        applyGlassStatusBar();
        syncCoverDrawable();
        syncBackdropGeometry();
        updateBackdropVisibility();
    }

    private void ensureWhiteToolbarInk() {
        if (lastAppliedInk != Color.WHITE && toolbar instanceof BarColors.ToolbarInk) {
            lastAppliedInk = Color.WHITE;
            ((BarColors.ToolbarInk) toolbar).O00000o0(Color.WHITE);
        }
        ensureTitleWhite();
    }

    private void ensureTitleWhite() {
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof TextView && !(child instanceof android.widget.Button)) {
                TextView tv = (TextView) child;
                if (tv.getCurrentTextColor() != Color.WHITE) {
                    tv.setTextColor(Color.WHITE);
                }
            }
        }
    }

    private void applyGlassStatusBar() {
        Window w = activity.getWindow();
        if (w == null) return;
        if (w.getStatusBarColor() != Color.TRANSPARENT) {
            w.setStatusBarColor(Color.TRANSPARENT);
        }
        View decor = w.getDecorView();
        int flags = decor.getSystemUiVisibility();
        int next = (flags | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        if (Build.VERSION.SDK_INT >= 23) {
            next &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        }
        if (next != flags) {
            decor.setSystemUiVisibility(next);
        }
    }

    private void updateBackdropVisibility() {
        float alpha = frostedAlpha(fraction);
        if (alpha <= 0.001f) {
            if (backdropView.getAlpha() != 0f) backdropView.setAlpha(0f);
            if (backdropView.getVisibility() != View.INVISIBLE) backdropView.setVisibility(View.INVISIBLE);
        } else {
            if (backdropView.getVisibility() != View.VISIBLE) backdropView.setVisibility(View.VISIBLE);
            if (Math.abs(backdropView.getAlpha() - alpha) > 0.002f) backdropView.setAlpha(alpha);
        }
    }

    private void syncBackdropGeometry() {
        int barH = toolbar.getHeight();
        if (barH <= 0) return;
        int topInset = statusBarInset(toolbarLayout);
        int totalH = topInset + barH;
        if (totalH != lastBackdropHeight) {
            lastBackdropHeight = totalH;
            ViewGroup.LayoutParams lp = backdropView.getLayoutParams();
            if (lp != null && lp.height != totalH) {
                lp.height = totalH;
                backdropView.setLayoutParams(lp);
            }
        }
        float ty = backdropTranslationY(toolbar.getBottom(), totalH, backdropView.getTop());
        if (Math.abs(backdropView.getTranslationY() - ty) > 0.5f) {
            backdropView.setTranslationY(ty);
        }
    }

    private void syncButtons() {
        float cAlpha = circleAlpha(fraction);
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof ImageButton && child.getVisibility() == View.VISIBLE) {
                attachCirclePlate(child, cAlpha);
                Drawable nav = ((ImageButton) child).getDrawable();
                if (nav != null) {
                    if (whiteSrcIn == null) {
                        whiteSrcIn = new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
                    }
                    if (nav.getColorFilter() != whiteSrcIn) {
                        nav.setColorFilter(whiteSrcIn);
                    }
                }
            } else if (AdaptiveWindow.isClass(child, "androidx.appcompat.widget.ActionMenuView")
                    && child instanceof ViewGroup) {
                ViewGroup menuView = (ViewGroup) child;
                for (int j = 0; j < menuView.getChildCount(); j++) {
                    View item = menuView.getChildAt(j);
                    if (item.getVisibility() == View.VISIBLE && item.isClickable()) {
                        attachCirclePlate(item, cAlpha);
                    }
                }
            }
        }
    }

    private static void attachCirclePlate(View button, float alpha) {
        Drawable bg = button.getBackground();
        CirclePlateDrawable plate;
        if (bg instanceof CirclePlateDrawable) {
            plate = (CirclePlateDrawable) bg;
        } else {
            plate = new CirclePlateDrawable(button, bg);
            button.setBackground(plate);
        }
        plate.setPlateAlpha(alpha);
    }

    private void syncCoverDrawable() {
        Drawable raw = coverView != null ? coverView.getDrawable() : null;
        Drawable effective = unwrapCoverDrawable(raw, 0);
        boolean coverPresent = isEffectiveCoverDrawable(effective);
        Bitmap sourceBitmap = effective instanceof BitmapDrawable ? ((BitmapDrawable) effective).getBitmap() : null;
        if (sourceBitmap != null && sourceBitmap.isRecycled()) {
            sourceBitmap = null;
            coverPresent = false;
        }
        int gen = sourceBitmap != null ? sourceBitmap.getGenerationId() : -1;
        int w = sourceBitmap != null ? sourceBitmap.getWidth() : (effective != null ? effective.getIntrinsicWidth() : -1);
        int h = sourceBitmap != null ? sourceBitmap.getHeight() : (effective != null ? effective.getIntrinsicHeight() : -1);

        boolean sameSource = sourceBitmap != null
                ? (cachedBitmapRef.get() == sourceBitmap && cachedBitmapGen == gen)
                : (cachedDrawableRef.get() == effective);
        if (coverPresent == hasCover && sameSource && cachedWidth == w && cachedHeight == h) {
            return;
        }

        hasCover = coverPresent;
        cachedDrawableRef = new WeakReference<>(effective);
        cachedBitmapRef = new WeakReference<>(sourceBitmap);
        cachedBitmapGen = gen;
        cachedWidth = w;
        cachedHeight = h;

        Bitmap previous = blurredCover;
        blurredCover = coverPresent ? buildBlurredCover(effective, sourceBitmap) : null;
        if (previous != null && previous != blurredCover) {
            previous.recycle();
        }
        backdropView.invalidate();
    }

    public static boolean isCoverImageDrawable(Drawable drawable) {
        return isEffectiveCoverDrawable(unwrapCoverDrawable(drawable, 0));
    }

    private static boolean isEffectiveCoverDrawable(Drawable drawable) {
        if (drawable == null || drawable instanceof ColorDrawable) return false;
        if (drawable instanceof BitmapDrawable) {
            Bitmap bm = ((BitmapDrawable) drawable).getBitmap();
            return bm != null && !bm.isRecycled() && bm.getWidth() > 0 && bm.getHeight() > 0;
        }
        return drawable.getIntrinsicWidth() > 0 && drawable.getIntrinsicHeight() > 0;
    }

    private static Drawable unwrapCoverDrawable(Drawable drawable, int depth) {
        if (drawable == null || depth > 8) return null;
        if (drawable instanceof BitmapDrawable || drawable instanceof ColorDrawable) return drawable;
        if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            // Check top-most layer first so Glide TransitionDrawable picks the loaded image over the placeholder ColorDrawable.
            for (int i = layers.getNumberOfLayers() - 1; i >= 0; i--) {
                Drawable inner = unwrapCoverDrawable(layers.getDrawable(i), depth + 1);
                if (isEffectiveCoverDrawable(inner)) return inner;
            }
            for (int i = layers.getNumberOfLayers() - 1; i >= 0; i--) {
                Drawable inner = unwrapCoverDrawable(layers.getDrawable(i), depth + 1);
                if (inner != null) return inner;
            }
            return drawable;
        }
        if (Build.VERSION.SDK_INT >= 23 && drawable instanceof DrawableWrapper) {
            Drawable inner = ((DrawableWrapper) drawable).getDrawable();
            if (inner != null && inner != drawable) return unwrapCoverDrawable(inner, depth + 1);
        }
        if (drawable instanceof DrawableContainer) {
            Drawable current = drawable.getCurrent();
            if (current != null && current != drawable) return unwrapCoverDrawable(current, depth + 1);
        }
        Drawable reflected = unwrapDrawableReflect(drawable);
        if (reflected != null && reflected != drawable) return unwrapCoverDrawable(reflected, depth + 1);
        return drawable;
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

    private static Bitmap buildBlurredCover(Drawable drawable, Bitmap sourceBitmap) {
        Bitmap tempCopy = null;
        Bitmap small = null;
        try {
            small = Bitmap.createBitmap(BLUR_TARGET_WIDTH, BLUR_TARGET_HEIGHT, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(small);
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            if (sourceBitmap != null) {
                Bitmap readable = sourceBitmap;
                if (Build.VERSION.SDK_INT >= 26 && sourceBitmap.getConfig() == Bitmap.Config.HARDWARE) {
                    tempCopy = sourceBitmap.copy(Bitmap.Config.ARGB_8888, false);
                    if (tempCopy == null) {
                        small.recycle();
                        return null;
                    }
                    readable = tempCopy;
                }
                int sw = readable.getWidth();
                int sh = readable.getHeight();
                // Center-crop the upper/middle band of the cover matching the top bar aspect ratio.
                float targetAspect = BLUR_TARGET_WIDTH / (float) BLUR_TARGET_HEIGHT;
                int cropW = sw;
                int cropH = Math.max(1, Math.min(sh, Math.round(sw / targetAspect)));
                int cropTop = Math.max(0, (sh - cropH) / 3);
                Rect src = new Rect(0, cropTop, cropW, Math.min(sh, cropTop + cropH));
                Rect dst = new Rect(0, 0, BLUR_TARGET_WIDTH, BLUR_TARGET_HEIGHT);
                canvas.drawBitmap(readable, src, dst, paint);
            } else if (drawable != null) {
                Rect prev = new Rect(drawable.getBounds());
                drawable.setBounds(0, 0, BLUR_TARGET_WIDTH, BLUR_TARGET_HEIGHT);
                drawable.draw(canvas);
                drawable.setBounds(prev);
            }
            boxBlurInPlace(small, BLUR_RADIUS, BLUR_PASSES);
            return small;
        } catch (RuntimeException | OutOfMemoryError failure) {
            if (small != null && !small.isRecycled()) small.recycle();
            return null;
        } finally {
            if (tempCopy != null && !tempCopy.isRecycled()) tempCopy.recycle();
        }
    }

    private static void boxBlurInPlace(Bitmap bitmap, int radius, int passes) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        if (w <= 1 || h <= 1 || radius <= 0) return;
        int[] src = new int[w * h];
        int[] tmp = new int[w * h];
        bitmap.getPixels(src, 0, w, 0, 0, w, h);
        int window = radius * 2 + 1;

        for (int pass = 0; pass < passes; pass++) {
            // Horizontal pass: src -> tmp
            for (int y = 0; y < h; y++) {
                int row = y * w;
                int rSum = 0, gSum = 0, bSum = 0;
                for (int i = -radius; i <= radius; i++) {
                    int p = src[row + clamp(i, 0, w - 1)];
                    rSum += (p >> 16) & 0xff;
                    gSum += (p >> 8) & 0xff;
                    bSum += p & 0xff;
                }
                for (int x = 0; x < w; x++) {
                    tmp[row + x] = 0xff000000
                            | ((rSum / window) << 16)
                            | ((gSum / window) << 8)
                            | (bSum / window);
                    int remove = src[row + clamp(x - radius, 0, w - 1)];
                    int add = src[row + clamp(x + radius + 1, 0, w - 1)];
                    rSum += ((add >> 16) & 0xff) - ((remove >> 16) & 0xff);
                    gSum += ((add >> 8) & 0xff) - ((remove >> 8) & 0xff);
                    bSum += (add & 0xff) - (remove & 0xff);
                }
            }
            // Vertical pass: tmp -> src
            for (int x = 0; x < w; x++) {
                int rSum = 0, gSum = 0, bSum = 0;
                for (int i = -radius; i <= radius; i++) {
                    int p = tmp[clamp(i, 0, h - 1) * w + x];
                    rSum += (p >> 16) & 0xff;
                    gSum += (p >> 8) & 0xff;
                    bSum += p & 0xff;
                }
                for (int y = 0; y < h; y++) {
                    src[y * w + x] = 0xff000000
                            | ((rSum / window) << 16)
                            | ((gSum / window) << 8)
                            | (bSum / window);
                    int remove = tmp[clamp(y - radius, 0, h - 1) * w + x];
                    int add = tmp[clamp(y + radius + 1, 0, h - 1) * w + x];
                    rSum += ((add >> 16) & 0xff) - ((remove >> 16) & 0xff);
                    gSum += ((add >> 8) & 0xff) - ((remove >> 8) & 0xff);
                    bSum += (add & 0xff) - (remove & 0xff);
                }
            }
        }
        bitmap.setPixels(src, 0, w, 0, 0, w, h);
    }

    private static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    private static int blendArgb(int from, int to, float t) {
        int a = Math.round(((from >>> 24) & 0xff) + (((to >>> 24) & 0xff) - ((from >>> 24) & 0xff)) * t);
        int r = Math.round(((from >> 16) & 0xff) + (((to >> 16) & 0xff) - ((from >> 16) & 0xff)) * t);
        int g = Math.round(((from >> 8) & 0xff) + (((to >> 8) & 0xff) - ((from >> 8) & 0xff)) * t);
        int b = Math.round((from & 0xff) + ((to & 0xff) - (from & 0xff)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int statusBarInset(View view) {
        if (Build.VERSION.SDK_INT >= 23) {
            WindowInsets insets = view.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    return insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
                }
                return insets.getSystemWindowInsetTop();
            }
        }
        int resId = view.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId != 0 ? view.getResources().getDimensionPixelSize(resId) : 0;
    }

    private static View findByIdName(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    private final class BackdropView extends View {
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect dst = new Rect();
        private final float hairlinePx;
        private int lastSheenHeight = -1;

        BackdropView(Context context) {
            super(context);
            float density = context.getResources().getDisplayMetrics().density;
            hairlinePx = Math.max(1f, density * 0.5f);
            linePaint.setColor(HAIRLINE_COLOR);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            Bitmap cover = blurredCover;
            if (hasCover && cover != null && !cover.isRecycled()) {
                dst.set(0, 0, w, h);
                canvas.drawBitmap(cover, null, dst, bitmapPaint);
                fillPaint.setColor(BLUR_SCRIM_COLOR);
                canvas.drawRect(0f, 0f, w, h, fillPaint);
            } else {
                fillPaint.setColor(DARK_FROST_COLOR);
                canvas.drawRect(0f, 0f, w, h, fillPaint);
                if (lastSheenHeight != h) {
                    lastSheenHeight = h;
                    sheenPaint.setShader(new LinearGradient(
                            0f, 0f, 0f, h, 0x1AFFFFFF, 0x05FFFFFF, Shader.TileMode.CLAMP));
                }
                canvas.drawRect(0f, 0f, w, h, sheenPaint);
            }
            canvas.drawRect(0f, h - hairlinePx, w, h, linePaint);
        }
    }

    private static final class CirclePlateDrawable extends Drawable implements Drawable.Callback {
        private final WeakReference<View> hostRef;
        private final Drawable wrapped;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path rippleClip = new Path();
        private final float radiusPx;
        private final float strokeWidthPx;
        private float plateAlpha = 1f;

        CirclePlateDrawable(View host, Drawable wrapped) {
            this.hostRef = new WeakReference<>(host);
            this.wrapped = wrapped;
            if (wrapped != null) wrapped.setCallback(this);
            float density = host.getResources().getDisplayMetrics().density;
            this.radiusPx = (CIRCLE_DIAMETER_DP * density) * 0.5f;
            this.strokeWidthPx = Math.max(1f, density * 0.75f);
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(strokeWidthPx);
        }

        void setPlateAlpha(float alpha) {
            float clamped = Math.max(0f, Math.min(1f, alpha));
            if (Math.abs(clamped - plateAlpha) > 0.004f) {
                plateAlpha = clamped;
                invalidateSelf();
            }
        }

        @Override protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            if (wrapped != null) wrapped.setBounds(bounds);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            View host = hostRef.get();
            int pl = host != null ? host.getPaddingLeft() : 0;
            int pr = host != null ? host.getPaddingRight() : 0;
            int pt = host != null ? host.getPaddingTop() : 0;
            int pb = host != null ? host.getPaddingBottom() : 0;
            boolean hasCompoundIcon = false;
            int iconWidth = 0;
            if (host instanceof TextView) {
                TextView tv = (TextView) host;
                CharSequence text = tv.getText();
                if (text == null || text.length() == 0) {
                    Drawable[] compound = tv.getCompoundDrawables();
                    if (compound != null && compound.length > 0 && compound[0] != null) {
                        int w = compound[0].getBounds().width();
                        if (w > 0) {
                            hasCompoundIcon = true;
                            iconWidth = w;
                        }
                    }
                }
            }
            float cx = circleCenterX(b.left, b.width(), pl, pr, hasCompoundIcon, iconWidth);
            float cy = b.top + pt + (b.height() - pt - pb) * 0.5f;

            if (plateAlpha > 0.004f) {
                int fillA = Math.round(((CIRCLE_FILL_COLOR >>> 24) & 0xff) * plateAlpha);
                int strokeA = Math.round(((CIRCLE_STROKE_COLOR >>> 24) & 0xff) * plateAlpha);
                fillPaint.setColor((fillA << 24) | (CIRCLE_FILL_COLOR & 0x00ffffff));
                strokePaint.setColor((strokeA << 24) | (CIRCLE_STROKE_COLOR & 0x00ffffff));
                canvas.drawCircle(cx, cy, radiusPx, fillPaint);
                canvas.drawCircle(cx, cy, radiusPx - strokeWidthPx * 0.5f, strokePaint);
            }
            if (wrapped != null) {
                if (plateAlpha > 0.05f) {
                    int saved = canvas.save();
                    rippleClip.rewind();
                    rippleClip.addCircle(cx, cy, radiusPx, Path.Direction.CW);
                    canvas.clipPath(rippleClip);
                    wrapped.draw(canvas);
                    canvas.restoreToCount(saved);
                } else {
                    wrapped.draw(canvas);
                }
            }
        }

        @Override public boolean isStateful() {
            return wrapped != null && wrapped.isStateful();
        }

        @Override protected boolean onStateChange(int[] state) {
            return wrapped != null && wrapped.setState(state);
        }

        @Override public void setHotspot(float x, float y) {
            if (wrapped != null) wrapped.setHotspot(x, y);
        }

        @Override public void setHotspotBounds(int left, int top, int right, int bottom) {
            if (wrapped != null) wrapped.setHotspotBounds(left, top, right, bottom);
        }

        @Override public void jumpToCurrentState() {
            if (wrapped != null) wrapped.jumpToCurrentState();
        }

        @Override public void setAlpha(int alpha) {
            if (wrapped != null) wrapped.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter colorFilter) {
            if (wrapped != null) wrapped.setColorFilter(colorFilter);
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override public void invalidateDrawable(Drawable who) {
            invalidateSelf();
        }

        @Override public void scheduleDrawable(Drawable who, Runnable what, long when) {
            scheduleSelf(what, when);
        }

        @Override public void unscheduleDrawable(Drawable who, Runnable what) {
            unscheduleSelf(what);
        }
    }
}
