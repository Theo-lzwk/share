package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Applies Home-style frosted glass top bar (both inner and outer screens) and FeedColumns' 640dp
 * inner-screen content column to HotSearchActivity without altering HotSearchNavigationInsetsListener.
 */
public final class HotSearchLayout implements BarColors.Target {
    public static final int DEFAULT_TOOLBAR_HEIGHT_DP = 56;
    public static final int DEFAULT_TAB_HEIGHT_DP = 48;
    public static final int DEFAULT_BOTTOM_INSET_DP = 24;

    private static final WeakHashMap<Activity, HotSearchLayout> instances = new WeakHashMap<>();

    private final Activity activity;
    private final ViewGroup coordinator;
    private final ViewGroup appBar;
    private final View toolbar;
    private final View tabLayout;
    private final View viewPager;
    private final View backdrop;

    private final WeakHashMap<View, Integer> baseBottomPaddings = new WeakHashMap<>();
    private int baseToolbarLeftMargin, baseToolbarRightMargin;
    private int baseTabLeftMargin, baseTabRightMargin;
    private boolean marginsRecorded;
    private int rootWidth = -1, rootHeight = -1, densityDpi, windowWidthPx;
    private boolean wide;
    private boolean glass = true;
    private int consecutiveCancels;

    private final SharedPreferences.OnSharedPreferenceChangeListener prefsListener = this::onPreferenceChanged;

    private final ViewTreeObserver.OnPreDrawListener preDraw = this::onPreDraw;

    private void onPreferenceChanged(SharedPreferences prefs, String key) {
        if (key == null || "glass_effect".equals(key)) {
            glass = prefs.getBoolean("glass_effect", true);
            if (backdrop != null) backdrop.invalidate();
            if (coordinator != null) coordinator.invalidate();
        }
    }

    private boolean onPreDraw() {
        boolean changed = applyLayout();
        updateGlassBar();
        if (FeedColumns.shouldCancelDraw(changed, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS)) {
            consecutiveCancels++;
            return false;
        }
        consecutiveCancels = 0;
        return true;
    }

    private HotSearchLayout(Activity activity, ViewGroup coordinator, ViewGroup appBar,
            View toolbar, View tabLayout, View viewPager, View backdrop) {
        this.activity = activity;
        this.coordinator = coordinator;
        this.appBar = appBar;
        this.toolbar = toolbar;
        this.tabLayout = tabLayout;
        this.viewPager = viewPager;
        this.backdrop = backdrop;
    }

    public static int contentGutter(int availablePx, boolean wide, float density) {
        return FeedColumns.contentGutter(availablePx, wide, density);
    }

    public static int resolveTopBarHeight(int height, int measuredHeight, int fallbackPx) {
        if (height > 0) return height;
        if (measuredHeight > 0) return measuredHeight;
        return Math.max(0, fallbackPx);
    }

    public static int listTopPadding(int baseTop, int topBarHeight) {
        return baseTop + Math.max(0, topBarHeight);
    }

    public static int listBottomPadding(int baseBottom, int navBottomInset) {
        return baseBottom + Math.max(0, navBottomInset);
    }

    public static float spinnerOffset(int topBarHeight) {
        return Math.max(0, topBarHeight);
    }

    public static boolean useBlur(boolean glassPrefEnabled, int sdkInt, boolean hardwareAccelerated) {
        return glassPrefEnabled && sdkInt >= 31 && hardwareAccelerated;
    }

    public static void install(Activity activity) {
        if (activity == null) return;
        HotSearchLayout existing = instances.get(activity);
        if (existing != null) {
            existing.refreshWindowMetrics(true);
            existing.applyLayout();
            existing.updateGlassBar();
            return;
        }
        View coordinatorView = named(activity, "k7");
        View toolbar = named(activity, "agr");
        View tabLayout = named(activity, "aeq");
        View viewPager = named(activity, "apl");
        if (!(coordinatorView instanceof ViewGroup) || toolbar == null || tabLayout == null || viewPager == null) {
            return;
        }
        ViewGroup coordinator = (ViewGroup) coordinatorView;
        if (!(tabLayout.getParent() instanceof ViewGroup)) return;
        ViewGroup appBar = (ViewGroup) tabLayout.getParent();

        pinAppBarChild(toolbar);
        clearScrollingBehavior(viewPager);
        // be.xml declares appBar before viewPager; bring appBar in front so viewPager scrolls underneath.
        appBar.bringToFront();

        int estimatedHeight = AdaptiveWindow.dp(coordinator, DEFAULT_TOOLBAR_HEIGHT_DP + DEFAULT_TAB_HEIGHT_DP);
        View backdrop = new View(activity);
        backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int appBarIndex = coordinator.indexOfChild(appBar);
        if (appBarIndex < 0) appBarIndex = coordinator.getChildCount();
        coordinator.addView(backdrop, appBarIndex,
                new ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, estimatedHeight));

        HotSearchLayout layout = new HotSearchLayout(
                activity, coordinator, appBar, toolbar, tabLayout, viewPager, backdrop);
        instances.put(activity, layout);
        layout.glass = SplitPreference.prefs(activity).getBoolean("glass_effect", true);
        HomeLayout.clearToolbarSurface(appBar);
        HomeLayout.clearToolbarSurface(toolbar);
        HomeLayout.clearToolbarSurface(tabLayout);
        layout.attach();
    }

    public static void onConfigurationChanged(Activity activity) {
        if (activity == null) return;
        HotSearchLayout layout = instances.get(activity);
        if (layout == null) {
            install(activity);
            return;
        }
        layout.consecutiveCancels = 0;
        layout.refreshWindowMetrics(true);
        layout.applyLayout();
        layout.updateGlassBar();
    }

    @Override public void refreshBarPalette() {
        HomeLayout.clearToolbarSurface(appBar);
        HomeLayout.clearToolbarSurface(toolbar);
        HomeLayout.clearToolbarSurface(tabLayout);
        updateGlassBar();
        if (backdrop != null) backdrop.invalidate();
    }

    private static View named(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    private void attach() {
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            private ViewTreeObserver observer;

            @Override public void onViewAttachedToWindow(View v) {
                detachObserver(v);
                consecutiveCancels = 0;
                glass = SplitPreference.prefs(activity).getBoolean("glass_effect", true);
                SplitPreference.prefs(activity).registerOnSharedPreferenceChangeListener(prefsListener);
                BarColors.watch(HotSearchLayout.this);
                observer = v.getViewTreeObserver();
                if (observer.isAlive()) observer.addOnPreDrawListener(preDraw);
                refreshWindowMetrics(true);
                applyLayout();
                updateGlassBar();
            }

            @Override public void onViewDetachedFromWindow(View v) {
                detachObserver(v);
                consecutiveCancels = 0;
                BarColors.forget(HotSearchLayout.this);
                SplitPreference.prefs(activity).unregisterOnSharedPreferenceChangeListener(prefsListener);
                instances.remove(activity);
            }

            private void detachObserver(View v) {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(preDraw);
                observer = null;
                ViewTreeObserver current = v.getViewTreeObserver();
                if (current != null && current.isAlive()) current.removeOnPreDrawListener(preDraw);
            }
        };
        coordinator.addOnAttachStateChangeListener(listener);
        if (coordinator.isAttachedToWindow()) {
            listener.onViewAttachedToWindow(coordinator);
        } else {
            refreshWindowMetrics(true);
            applyLayout();
            updateGlassBar();
        }
    }

    private void refreshWindowMetrics(boolean force) {
        View root = coordinator.getRootView();
        int rw = root != null ? root.getWidth() : 0;
        int rh = root != null ? root.getHeight() : 0;
        int dpi = coordinator.getResources().getDisplayMetrics().densityDpi;
        if (!force && rw == rootWidth && rh == rootHeight && dpi == densityDpi && windowWidthPx > 0) return;
        rootWidth = rw;
        rootHeight = rh;
        densityDpi = dpi;
        int[] win = AdaptiveWindow.window(activity);
        wide = AdaptiveWindow.useRail(win[2]);
        windowWidthPx = Math.round(win[0] * coordinator.getResources().getDisplayMetrics().density);
    }

    private boolean applyLayout() {
        refreshWindowMetrics(false);
        View root = coordinator.getRootView();
        int rootW = root != null ? root.getWidth() : 0;
        int parentW = coordinator.getParent() instanceof View ? ((View) coordinator.getParent()).getWidth() : 0;
        int width = FeedColumns.resolveWidth(coordinator.getWidth(), parentW, rootW, windowWidthPx);
        if (width <= 0) return false;

        int gutter = FeedColumns.contentGutter(coordinator, width, wide);
        boolean changed = false;

        recordMarginsIfNeeded();
        if (applyHorizontalMargins(toolbar, baseToolbarLeftMargin + gutter, baseToolbarRightMargin + gutter)) {
            changed = true;
        }
        if (applyHorizontalMargins(tabLayout, baseTabLeftMargin + gutter, baseTabRightMargin + gutter)) {
            changed = true;
        }

        int fallbackHeight = AdaptiveWindow.dp(coordinator, DEFAULT_TOOLBAR_HEIGHT_DP + DEFAULT_TAB_HEIGHT_DP);
        int topBarHeight = resolveTopBarHeight(appBar.getHeight(), appBar.getMeasuredHeight(), fallbackHeight);
        ViewGroup.LayoutParams blp = backdrop.getLayoutParams();
        if (blp != null && blp.height != topBarHeight) {
            blp.height = topBarHeight;
            backdrop.setLayoutParams(blp);
            changed = true;
        }

        int navBottom = resolveBottomNavInset();
        if (applyPagerChildren(viewPager, gutter, topBarHeight, navBottom)) {
            changed = true;
        }
        return changed;
    }

    private void recordMarginsIfNeeded() {
        if (marginsRecorded) return;
        if (toolbar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) toolbar.getLayoutParams();
            baseToolbarLeftMargin = lp.leftMargin;
            baseToolbarRightMargin = lp.rightMargin;
        }
        if (tabLayout.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) tabLayout.getLayoutParams();
            baseTabLeftMargin = lp.leftMargin;
            baseTabRightMargin = lp.rightMargin;
        }
        marginsRecorded = true;
    }

    private static boolean applyHorizontalMargins(View view, int targetLeft, int targetRight) {
        if (view == null || !(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            return false;
        }
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        if (!FeedColumns.needsMargins(lp.getMarginStart(), lp.getMarginEnd(),
                lp.leftMargin, lp.rightMargin, targetLeft, targetRight)) {
            return false;
        }
        lp.setMarginStart(targetLeft);
        lp.setMarginEnd(targetRight);
        lp.leftMargin = targetLeft;
        lp.rightMargin = targetRight;
        lp.resolveLayoutDirection(view.getLayoutDirection());
        view.setLayoutParams(lp);
        return true;
    }

    private int resolveBottomNavInset() {
        int fallback = AdaptiveWindow.dp(coordinator, DEFAULT_BOTTOM_INSET_DP);
        WindowInsets rootInsets = Build.VERSION.SDK_INT >= 23 ? coordinator.getRootWindowInsets() : null;
        return rootInsets == null ? fallback : AdaptiveWindow.bottomInset(rootInsets, fallback);
    }

    private boolean applyPagerChildren(View view, int gutter, int topBarHeight, int navBottom) {
        if (HomeFeed.isRecycler(view)) {
            int[] base = FeedColumns.originalPadding(view);
            Integer recordedBottom = baseBottomPaddings.get(view);
            if (recordedBottom == null) {
                recordedBottom = view.getPaddingBottom();
                baseBottomPaddings.put(view, recordedBottom);
            }
            boolean feedManaged = FeedColumns.contains(view);
            int targetLeft = feedManaged ? view.getPaddingLeft() : base[0] + gutter;
            int targetRight = feedManaged ? view.getPaddingRight() : base[2] + gutter;
            int targetTop = listTopPadding(base[1], topBarHeight);
            int targetBottom = listBottomPadding(recordedBottom, navBottom);
            boolean changed = false;
            if (view.getPaddingLeft() != targetLeft || view.getPaddingTop() != targetTop
                    || view.getPaddingRight() != targetRight || view.getPaddingBottom() != targetBottom) {
                view.setPadding(targetLeft, targetTop, targetRight, targetBottom);
                changed = true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                if (group.getClipToPadding()) group.setClipToPadding(false);
            }
            return changed;
        }
        if ("OOoo".equals(view.getClass().getName())) {
            float targetOffset = spinnerOffset(topBarHeight);
            if (view.getTranslationY() != targetOffset) {
                view.setTranslationY(targetOffset);
            }
            return false;
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        boolean changed = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            changed |= applyPagerChildren(group.getChildAt(i), gutter, topBarHeight, navBottom);
        }
        return changed;
    }

    private void updateGlassBar() {
        HomeLayout.clearToolbarSurface(appBar);
        HomeLayout.clearToolbarSurface(toolbar);
        HomeLayout.clearToolbarSurface(tabLayout);
        int surface = BarColors.surface();
        boolean dark = HomeLayout.isDarkSurface(surface);
        HomeLayout.updateTopBarGlass(backdrop, viewPager, glass, surface, dark, backdrop.getDrawingTime());
    }

    private static void pinAppBarChild(View child) {
        ViewGroup.LayoutParams lp = child.getLayoutParams();
        if (lp == null) return;
        try {
            Field flags = lp.getClass().getField("O000000o");
            if (flags.getType() == int.class && flags.getInt(lp) != 0) {
                flags.setInt(lp, 0);
                child.setLayoutParams(lp);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    private static void clearScrollingBehavior(View child) {
        ViewGroup.LayoutParams lp = child.getLayoutParams();
        if (lp == null) return;
        try {
            Class<?> lpClass = lp.getClass();
            for (Method m : lpClass.getMethods()) {
                if (("O000000o".equals(m.getName()) || "setBehavior".equals(m.getName()))
                        && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0].getName().contains("CoordinatorLayout$")) {
                    m.invoke(lp, new Object[]{null});
                    child.setLayoutParams(lp);
                    return;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }
}
