package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.ScrollView;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Aligns MyFriendActivity's top bar, tab strip, and all following tabs (关注的人 / 最新发博 /
 * 经常访问 / 推荐 / 超话) to FeedColumns' shared 640dp inner-screen column while keeping the outer
 * screen unchanged and stopping at each tab's first-layer vertical RecyclerView so nested
 * horizontal carousels (avatar strip) never receive double padding.
 */
public final class FollowingLayout implements BarColors.Target {
    private static final WeakHashMap<Activity, FollowingLayout> instances = new WeakHashMap<>();
    private static final WeakHashMap<ViewGroup, Boolean> baseClipToPadding = new WeakHashMap<>();

    private final Activity activity;
    private final View coordinator;
    private final View appBar;
    private final View toolbar;
    private final View tabLayout;
    private final View viewPager;

    private Drawable baseAppBarBackground;
    private boolean appBarBackgroundRecorded;
    private boolean appBarSurfaceApplied;
    private int baseTabLeftMargin, baseTabRightMargin;
    private boolean tabMarginsRecorded;
    private int rootWidth = -1, rootHeight = -1, densityDpi, windowWidthPx;
    private boolean wide;
    private int consecutiveCancels;

    private final ViewTreeObserver.OnPreDrawListener preDraw = this::onPreDraw;

    private FollowingLayout(Activity activity, View coordinator, View appBar,
            View toolbar, View tabLayout, View viewPager) {
        this.activity = activity;
        this.coordinator = coordinator;
        this.appBar = appBar;
        this.toolbar = toolbar;
        this.tabLayout = tabLayout;
        this.viewPager = viewPager;
        if (appBar != null) {
            this.baseAppBarBackground = appBar.getBackground();
            this.appBarBackgroundRecorded = true;
        }
    }

    public static int contentGutter(int availablePx, boolean wide, float density) {
        return FeedColumns.contentGutter(availablePx, wide, density);
    }

    public static boolean shouldApplyTabListPadding(boolean feedColumnsManaged) {
        return !feedColumnsManaged;
    }

    public static boolean shouldDescendIntoView(boolean isFirstLayerVerticalRecycler) {
        return !isFirstLayerVerticalRecycler;
    }

    public static boolean targetClipToPadding(boolean originalClipToPadding, int gutter) {
        return gutter > 0 ? false : originalClipToPadding;
    }

    public static void install(Activity activity) {
        if (activity == null) return;
        FollowingLayout existing = instances.get(activity);
        if (existing != null) {
            existing.refreshWindowMetrics(true);
            existing.applyLayout();
            return;
        }
        View coordinator = named(activity, "k7");
        View toolbar = named(activity, "agr");
        View tabLayout = named(activity, "aeq");
        View viewPager = named(activity, "apl");
        if (coordinator == null || viewPager == null) return;
        View appBar = tabLayout != null && tabLayout.getParent() instanceof View
                ? (View) tabLayout.getParent() : null;

        FollowingLayout layout = new FollowingLayout(activity, coordinator, appBar, toolbar, tabLayout, viewPager);
        instances.put(activity, layout);
        layout.attach();
    }

    public static void onConfigurationChanged(Activity activity) {
        if (activity == null) return;
        FollowingLayout layout = instances.get(activity);
        if (layout == null) {
            install(activity);
            return;
        }
        layout.consecutiveCancels = 0;
        layout.refreshWindowMetrics(true);
        layout.applyLayout();
    }

    @Override public void refreshBarPalette() {
        syncAppBarSurface();
    }

    private static View named(Activity activity, String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        return id == 0 ? null : activity.findViewById(id);
    }

    private boolean onPreDraw() {
        boolean changed = applyLayout();
        if (FeedColumns.shouldCancelDraw(changed, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS)) {
            consecutiveCancels++;
            return false;
        }
        consecutiveCancels = 0;
        return true;
    }

    private void attach() {
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            private ViewTreeObserver observer;

            @Override public void onViewAttachedToWindow(View v) {
                detachObserver(v);
                consecutiveCancels = 0;
                BarColors.watch(FollowingLayout.this);
                observer = v.getViewTreeObserver();
                if (observer.isAlive()) observer.addOnPreDrawListener(preDraw);
                refreshWindowMetrics(true);
                applyLayout();
            }

            @Override public void onViewDetachedFromWindow(View v) {
                detachObserver(v);
                consecutiveCancels = 0;
                BarColors.forget(FollowingLayout.this);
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

    private void syncAppBarSurface() {
        if (appBar == null) return;
        if (!appBarBackgroundRecorded) {
            baseAppBarBackground = appBar.getBackground();
            appBarBackgroundRecorded = true;
        }
        if (wide) {
            if (!appBarSurfaceApplied) {
                baseAppBarBackground = appBar.getBackground();
            }
            appBar.setBackgroundColor(BarColors.surface());
            appBarSurfaceApplied = true;
        } else if (appBarSurfaceApplied) {
            appBar.setBackground(baseAppBarBackground);
            appBarSurfaceApplied = false;
        }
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

        syncAppBarSurface();
        if (applyHorizontalPadding(toolbar, gutter)) {
            changed = true;
        }
        if (applyTabMargins(gutter)) {
            changed = true;
        }
        if (applyTabLists(viewPager, gutter)) {
            changed = true;
        }
        return changed;
    }

    private static boolean applyHorizontalPadding(View view, int gutter) {
        if (view == null) return false;
        int[] base = FeedColumns.originalPadding(view);
        int left = base[0] + gutter;
        int right = base[2] + gutter;
        if (!FeedColumns.needsPadding(view.getPaddingLeft(), view.getPaddingRight(), left, right)) {
            return false;
        }
        view.setPadding(left, view.getPaddingTop(), right, view.getPaddingBottom());
        return true;
    }

    private boolean applyTabMargins(int gutter) {
        if (tabLayout == null || !(tabLayout.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            return false;
        }
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) tabLayout.getLayoutParams();
        if (!tabMarginsRecorded) {
            baseTabLeftMargin = lp.leftMargin;
            baseTabRightMargin = lp.rightMargin;
            tabMarginsRecorded = true;
        }
        int targetLeft = baseTabLeftMargin + gutter;
        int targetRight = baseTabRightMargin + gutter;
        if (!FeedColumns.needsMargins(lp.getMarginStart(), lp.getMarginEnd(),
                lp.leftMargin, lp.rightMargin, targetLeft, targetRight)) {
            return false;
        }
        lp.setMarginStart(targetLeft);
        lp.setMarginEnd(targetRight);
        lp.leftMargin = targetLeft;
        lp.rightMargin = targetRight;
        lp.resolveLayoutDirection(tabLayout.getLayoutDirection());
        tabLayout.setLayoutParams(lp);
        return true;
    }

    private boolean applyTabLists(View view, int gutter) {
        if (view == null) return false;
        if (isFirstLayerVerticalList(view)) {
            int[] base = FeedColumns.originalPadding(view);
            if (!shouldApplyTabListPadding(FeedColumns.contains(view))) {
                return false;
            }
            boolean changed = false;
            int left = base[0] + gutter;
            int right = base[2] + gutter;
            if (FeedColumns.needsPadding(view.getPaddingLeft(), view.getPaddingRight(), left, right)) {
                view.setPadding(left, view.getPaddingTop(), right, view.getPaddingBottom());
                changed = true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                Boolean baseClip = baseClipToPadding.get(group);
                if (baseClip == null) {
                    baseClip = group.getClipToPadding();
                    baseClipToPadding.put(group, baseClip);
                }
                boolean targetClip = targetClipToPadding(baseClip, gutter);
                if (group.getClipToPadding() != targetClip) {
                    group.setClipToPadding(targetClip);
                }
            }
            // Stop at the first-layer vertical list: never descend into nested horizontal avatar strips.
            return changed;
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        boolean changed = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            changed |= applyTabLists(group.getChildAt(i), gutter);
        }
        return changed;
    }

    private static boolean isFirstLayerVerticalList(View view) {
        if (AdaptiveWindow.isClass(view, AdaptiveWindow.CLASS_RECYCLER_VIEW)) {
            return isVerticalRecycler(view);
        }
        return AdaptiveWindow.isClass(view, AdaptiveWindow.CLASS_NESTED_SCROLL_VIEW)
                || view instanceof ScrollView
                || view instanceof AbsListView;
    }

    private static boolean isVerticalRecycler(View view) {
        try {
            Method getLm = view.getClass().getMethod("getLayoutManager");
            Object lm = getLm.invoke(view);
            if (lm == null) return true;
            // Check standard RecyclerView.LayoutManager orientation capabilities without hardcoding obfuscated names.
            boolean canV = true;
            boolean canH = false;
            for (Method m : lm.getClass().getMethods()) {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == boolean.class) {
                    String name = m.getName();
                    if ("canScrollVertically".equals(name)) {
                        canV = Boolean.TRUE.equals(m.invoke(lm));
                    } else if ("canScrollHorizontally".equals(name)) {
                        canH = Boolean.TRUE.equals(m.invoke(lm));
                    }
                }
            }
            return canV || !canH;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return true;
        }
    }
}
