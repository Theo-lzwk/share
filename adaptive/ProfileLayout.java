package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.ScrollView;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Aligns PersonalHomepageActivity's header, tab bar, avatar collapse trajectory, and all profile tabs
 * to FeedColumns' shared 640dp inner-screen column while keeping the cover full-width and outer screen unchanged.
 */
public final class ProfileLayout {
    public static final int AVATAR_EXPANDED_START_DP = 16;

    private static final WeakHashMap<Activity, ProfileLayout> instances = new WeakHashMap<>();
    private static final WeakHashMap<View, ProfileLayout> toolbarLayouts = new WeakHashMap<>();
    private static volatile Method recalcHeightMethod;
    private static volatile boolean recalcMethodResolved;

    private final Activity activity;
    private final View coordinator;
    private final View toolbarLayout;
    private final View toolbar;
    private final View infoBlock;
    private final View avatar;
    private final View tabLayout;
    private final View content;
    private final View bio;
    private final View nickname;
    private final int filterHeaderId;
    private final int cardExtraTopPx;
    private ProfileTopBar topBar;

    private int baseTabLeftMargin, baseTabRightMargin;
    private boolean tabMarginsRecorded;
    private int rootWidth = -1, rootHeight = -1, densityDpi, windowWidthPx;
    private boolean wide;
    private int currentGutter = -1;
    private int lastRecalcGutter = Integer.MIN_VALUE;
    private int lastBioHeight = -1, lastTagsHeight = -1, lastNameHeight = -1;
    private float lastBaseAvatarTx;
    private boolean avatarAnimated;
    private int consecutiveCancels;
    private boolean recalcPosted;

    private final Runnable recalcTask = this::runRecalculateHeight;

    private final ViewTreeObserver.OnPreDrawListener preDraw = this::onPreDraw;

    private void runRecalculateHeight() {
        recalcPosted = false;
        if (activity.isFinishing() || activity.isDestroyed()) return;
        invokeRecalculateHeight(activity);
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

    private ProfileLayout(Activity activity, View coordinator, View toolbarLayout, View toolbar,
            View infoBlock, View avatar, View tabLayout, View content, View bio, View nickname) {
        this.activity = activity;
        this.coordinator = coordinator;
        this.toolbarLayout = toolbarLayout;
        this.toolbar = toolbar;
        this.infoBlock = infoBlock;
        this.avatar = avatar;
        this.tabLayout = tabLayout;
        this.content = content;
        this.bio = bio;
        this.nickname = nickname;
        this.filterHeaderId = AdaptiveWindow.id(coordinator, "px");
        int extraDimenId = activity.getResources().getIdentifier("e9", "dimen", activity.getPackageName());
        this.cardExtraTopPx = extraDimenId != 0 ? activity.getResources().getDimensionPixelSize(extraDimenId) : 0;
        this.topBar = ProfileTopBar.install(activity, toolbarLayout, toolbar);
    }

    public static int adjustedWeiboListTopPadding(int currentTopPx, int cardExtraTopPx, boolean hasFilterHeader) {
        if (hasFilterHeader && cardExtraTopPx > 0 && currentTopPx == cardExtraTopPx) {
            return 0;
        }
        return currentTopPx;
    }

    /** The personal-profile Weibo fragment calls this on its own copy of the filter row. */
    public static void installWeiboFilterDivider(View row) {
        if (row.getId() != AdaptiveWindow.id(row, "px")) return;
        WeiboFilterDivider divider = new WeiboFilterDivider();
        divider.refreshBarPalette();
        BarColors.watch(divider);
        row.getOverlay().add(divider);
        row.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            int width = right - left;
            int height = bottom - top;
            boolean wide = AdaptiveWindow.useRail(FeedColumns.resolveViewSwDp(view));
            // FeedColumns can extend the list 52dp past the left edge for the avatar column.
            int start = wide ? Math.max(0, width - AdaptiveWindow.dp(view, FeedColumns.MAX_COLUMN_DP)) : 0;
            int thickness = AdaptiveWindow.dp(view, 1);
            divider.setBounds(start, Math.max(0, height - thickness), width, height);
        });
    }

    private static final class WeiboFilterDivider extends ColorDrawable implements BarColors.Target {
        @Override public void refreshBarPalette() {
            setColor(MediaFrame.dividerColor(!BarColors.light(BarColors.surface())));
        }
    }

    public static int contentGutter(int availablePx, boolean wide, float density) {
        return FeedColumns.contentGutter(availablePx, wide, density);
    }

    public static float avatarTranslationX(float originalTx, int gutterPx) {
        return originalTx + gutterPx;
    }

    public static boolean shouldApplyTabHorizontalPadding(boolean feedColumnsManaged) {
        return !feedColumnsManaged;
    }

    public static boolean shouldRecalculateHeaderHeight(int prevGutter, int newGutter,
            int prevBioHeight, int newBioHeight,
            int prevTagsHeight, int newTagsHeight,
            int prevNameHeight, int newNameHeight,
            int infoBlockHeight) {
        if (infoBlockHeight <= 0) return false;
        return prevGutter != newGutter
                || prevBioHeight != newBioHeight
                || prevTagsHeight != newTagsHeight
                || prevNameHeight != newNameHeight;
    }

    /** Called by PersonalHomePageToolbarLayout during avatar collapse animation. */
    public static float avatarTranslationX(View toolbarLayoutView, float originalTx) {
        ProfileLayout layout = toolbarLayoutView == null ? null : toolbarLayouts.get(toolbarLayoutView);
        if (layout == null) return originalTx;
        layout.lastBaseAvatarTx = originalTx;
        layout.avatarAnimated = true;
        int gutter = layout.currentGutter > 0 ? layout.currentGutter : 0;
        return avatarTranslationX(originalTx, gutter);
    }

    public static void install(Activity activity) {
        if (activity == null) return;
        ProfileLayout existing = instances.get(activity);
        if (existing != null) {
            existing.refreshWindowMetrics(true);
            existing.applyLayout();
            return;
        }
        View coordinator = named(activity, "k7");
        View infoBlock = named(activity, "a1m");
        if (coordinator == null || infoBlock == null) return;
        View toolbarLayout = named(activity, "jm");
        View toolbar = named(activity, "agr");
        View avatar = named(activity, "u9");
        View tabLayout = named(activity, "aeq");
        View content = named(activity, "content");
        View bio = named(activity, "an0");
        View nickname = named(activity, "ald");

        ProfileLayout layout = new ProfileLayout(
                activity, coordinator, toolbarLayout, toolbar, infoBlock, avatar, tabLayout, content, bio, nickname);
        instances.put(activity, layout);
        if (toolbarLayout != null) toolbarLayouts.put(toolbarLayout, layout);
        layout.attach();
    }

    public static void onConfigurationChanged(Activity activity) {
        if (activity == null) return;
        ProfileLayout layout = instances.get(activity);
        if (layout == null) {
            install(activity);
            return;
        }
        layout.consecutiveCancels = 0;
        layout.refreshWindowMetrics(true);
        layout.applyLayout();
        if (layout.topBar != null) layout.topBar.onConfigurationChanged();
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
                observer = v.getViewTreeObserver();
                if (observer.isAlive()) observer.addOnPreDrawListener(preDraw);
                refreshWindowMetrics(true);
                applyLayout();
            }

            @Override public void onViewDetachedFromWindow(View v) {
                detachObserver(v);
                consecutiveCancels = 0;
                if (infoBlock != null) infoBlock.removeCallbacks(recalcTask);
                recalcPosted = false;
                instances.remove(activity);
                if (toolbarLayout != null) toolbarLayouts.remove(toolbarLayout);
                ProfileTopBar.detach(activity);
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

    private boolean applyLayout() {
        refreshWindowMetrics(false);
        View root = coordinator.getRootView();
        int rootW = root != null ? root.getWidth() : 0;
        int parentW = coordinator.getParent() instanceof View ? ((View) coordinator.getParent()).getWidth() : 0;
        int width = FeedColumns.resolveWidth(coordinator.getWidth(), parentW, rootW, windowWidthPx);
        if (width <= 0) return false;

        int gutter = FeedColumns.contentGutter(coordinator, width, wide);
        boolean gutterChanged = gutter != currentGutter;
        currentGutter = gutter;
        boolean changed = false;

        if (applyHorizontalPadding(infoBlock, gutter)) {
            changed = true;
            if (gutterChanged) resetInfoBlockHeightForRemeasure();
        }
        if (applyHorizontalPadding(toolbar, gutter)) {
            changed = true;
        }
        if (applyTabMargins(gutter)) {
            changed = true;
        }
        applyAvatarOffset(gutter, gutterChanged);
        if (content != null && applyTabContainers(content, gutter)) {
            changed = true;
        }
        if (topBar != null) {
            topBar.onPreDraw();
        }
        if (!changed) {
            maybeScheduleHeaderRecalc(gutter);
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

    private void applyAvatarOffset(int gutter, boolean gutterChanged) {
        if (avatar == null) return;
        float baseTx = avatarAnimated ? lastBaseAvatarTx : AdaptiveWindow.dp(avatar, AVATAR_EXPANDED_START_DP);
        float targetTx = avatarTranslationX(baseTx, gutter);
        if (gutterChanged || Math.abs(avatar.getTranslationX() - targetTx) > 0.5f) {
            avatar.setTranslationX(targetTx);
        }
    }

    private void resetInfoBlockHeightForRemeasure() {
        if (infoBlock == null) return;
        ViewGroup.LayoutParams lp = infoBlock.getLayoutParams();
        if (lp != null && lp.height > 0) {
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            infoBlock.setLayoutParams(lp);
        }
    }

    private int measuredTagsHeight() {
        if (bio == null || !(bio.getParent() instanceof ViewGroup)) return 0;
        ViewGroup parent = (ViewGroup) bio.getParent();
        if (parent.getChildCount() < 2) return 0;
        View tags = parent.getChildAt(1);
        if (tags == null || tags.getVisibility() != View.VISIBLE) return 0;
        return tags.getMeasuredHeight();
    }

    private void maybeScheduleHeaderRecalc(int gutter) {
        if (infoBlock == null) return;
        int infoH = infoBlock.getHeight();
        int bioH = (bio != null && bio.getVisibility() == View.VISIBLE) ? bio.getMeasuredHeight() : 0;
        int tagsH = measuredTagsHeight();
        int nameH = nickname != null ? nickname.getMeasuredHeight() : 0;
        if (shouldRecalculateHeaderHeight(
                lastRecalcGutter, gutter,
                lastBioHeight, bioH,
                lastTagsHeight, tagsH,
                lastNameHeight, nameH,
                infoH)) {
            lastRecalcGutter = gutter;
            lastBioHeight = bioH;
            lastTagsHeight = tagsH;
            lastNameHeight = nameH;
            if (!recalcPosted) {
                recalcPosted = true;
                infoBlock.post(recalcTask);
            }
        }
    }

    private boolean applyTabContainers(View view, int gutter) {
        if (isTabScrollContainer(view)) {
            boolean changed = false;
            if (HomeFeed.isRecycler(view) && cardExtraTopPx > 0 && filterHeaderId != 0) {
                boolean hasFilterHeader = view.findViewById(filterHeaderId) != null;
                int currentTop = view.getPaddingTop();
                int targetTop = adjustedWeiboListTopPadding(currentTop, cardExtraTopPx, hasFilterHeader);
                if (targetTop != currentTop) {
                    view.setPadding(view.getPaddingLeft(), targetTop, view.getPaddingRight(), view.getPaddingBottom());
                    changed = true;
                }
            }
            int[] base = FeedColumns.originalPadding(view);
            if (!shouldApplyTabHorizontalPadding(FeedColumns.contains(view))) {
                return changed;
            }
            int left = base[0] + gutter;
            int right = base[2] + gutter;
            if (FeedColumns.needsPadding(view.getPaddingLeft(), view.getPaddingRight(), left, right)) {
                view.setPadding(left, view.getPaddingTop(), right, view.getPaddingBottom());
                changed = true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                if (group.getClipToPadding()) group.setClipToPadding(false);
            }
            return changed;
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup) view;
        boolean changed = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            changed |= applyTabContainers(group.getChildAt(i), gutter);
        }
        return changed;
    }

    static boolean isTabScrollContainer(View view) {
        return HomeFeed.isRecycler(view)
                || isNestedScrollView(view)
                || view instanceof ScrollView
                || view instanceof AbsListView;
    }

    private static boolean isNestedScrollView(View view) {
        return AdaptiveWindow.isClass(view, "androidx.core.widget.NestedScrollView");
    }

    private static void invokeRecalculateHeight(Activity activity) {
        try {
            if (!recalcMethodResolved) {
                recalcHeightMethod = activity.getClass().getDeclaredMethod("O00000o", activity.getClass(), boolean.class);
                recalcHeightMethod.setAccessible(true);
                recalcMethodResolved = true;
            }
            Method m = recalcHeightMethod;
            if (m != null) m.invoke(null, activity, Boolean.TRUE);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }
}
