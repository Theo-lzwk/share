package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Floating frosted-glass search bar and 640dp centered content columns scoped strictly to SearchActivity. */
public final class SearchLayout {
    public static final int BAR_HEIGHT_DP = 44;
    public static final int BACK_GAP_DP = 10;
    public static final int BAR_TOP_PAD_DP = 8;
    public static final int BAR_BOTTOM_PAD_DP = 8;
    public static final int OUTER_MARGIN_DP = 16;
    public static final int COLUMN_MIN_GUTTER_DP = 24;
    public static final int COLUMN_CAP_DP = 640;

    private static final String SEARCH_ACTIVITY = ".search.SearchActivity";
    private static final String ACTION_BAR_CLASS = "com.hengye.share.ui.widget.third.FloatingStatusActionBar";
    private static final WeakHashMap<Activity, SearchLayout> instances = new WeakHashMap<>();

    public static int barZoneHeightDp() {
        return BAR_TOP_PAD_DP + BAR_HEIGHT_DP + BAR_BOTTOM_PAD_DP;
    }

    public static int contentGutter(int available, boolean wide, int minGutter, int cap) {
        return FeedColumns.gutter(available, wide, minGutter, cap);
    }

    public static int barHorizontalMargin(int available, boolean wide, int outerMargin, int minGutter, int cap) {
        return wide ? FeedColumns.gutter(available, true, minGutter, cap) : outerMargin;
    }

    public static int capsuleWidth(int available, int barMarginH, int backSize, int gap) {
        return Math.max(backSize, available - 2 * barMarginH - backSize - gap);
    }

    public static int discussionBarMargin(int available, boolean wide, int outerMargin, int minGutter, int cap) {
        return wide ? FeedColumns.gutter(available, true, minGutter, cap) : outerMargin;
    }

    public static void install(Activity activity) {
        if (activity == null || !activity.getClass().getName().endsWith(SEARCH_ACTIVITY)) return;
        if (instances.containsKey(activity)) return;
        SearchLayout layout = new SearchLayout(activity);
        if (layout.setup()) {
            instances.put(activity, layout);
        }
    }

    public static void refreshPalette(Activity activity) {
        SearchLayout layout = activity == null ? null : instances.get(activity);
        if (layout != null) layout.applyPalette();
    }

    public static void onConfigurationChanged(Activity activity) {
        SearchLayout layout = activity == null ? null : instances.get(activity);
        if (layout != null) layout.scheduleGeometryRefresh();
    }

    public static void onStateChanged(Activity activity) {
        SearchLayout layout = activity == null ? null : instances.get(activity);
        if (layout != null) layout.syncContainerMode();
    }

    public static void bindList(View list) {
        if (list == null) return;
        Activity owner = BarColors.owner(list);
        if (owner == null || !owner.getClass().getName().endsWith(SEARCH_ACTIVITY)) return;
        SearchLayout layout = instances.get(owner);
        if (layout != null) layout.registerList(list);
    }

    private final Activity activity;
    private ViewGroup rootOverlay;
    private ViewGroup searchHost;
    private ViewGroup searchView;
    private ViewGroup searchContainer;
    private ViewGroup aafOverlay;
    private ViewGroup barHost;
    private ViewGroup cardView;
    private LinearLayout pillRow;
    private FrameLayout backContainer;
    private View backButton;
    private EditText editText;
    private View clearButton;
    private ViewGroup landingContainer;
    private ViewGroup resultContainer;
    private CapsuleShadow backShadow;
    private CapsuleShadow pillShadow;
    private final Set<View> lists = Collections.newSetFromMap(new WeakHashMap<>());
    private int lastWidth = -1;
    private boolean lastWide;
    private Boolean lastAamVisible;
    private View lastSource;
    private boolean glass = true;
    private boolean geometryPending;
    private boolean attached;

    private final Runnable applyGeometryTask = () -> {
        geometryPending = false;
        applyGeometry();
    };
    private final SharedPreferences.OnSharedPreferenceChangeListener prefsListener = (p, key) -> {
        if ("glass_effect".equals(key)) {
            glass = p.getBoolean("glass_effect", true);
            applyPalette();
        }
    };
    private final ViewTreeObserver.OnPreDrawListener preDrawListener = this::onPreDraw;

    private SearchLayout(Activity activity) {
        this.activity = activity;
    }

    private int dp(int value) {
        return AdaptiveWindow.dp(barHost != null ? barHost : activity.getWindow().getDecorView(), value);
    }

    private <T extends View> T named(View root, String name) {
        return root.findViewById(AdaptiveWindow.id(root, name));
    }

    private boolean setup() {
        View decor = activity.getWindow().getDecorView();
        searchHost = named(decor, "aad");
        searchView = named(decor, "aao");
        searchContainer = named(decor, "aaf");
        barHost = named(decor, "i_");
        cardView = named(decor, "i9");
        pillRow = named(decor, "sp");
        backButton = named(decor, "w9");
        editText = named(decor, "nf");
        clearButton = named(decor, "um");
        landingContainer = named(decor, "aam");
        resultContainer = named(decor, "content");
        if (searchHost == null || searchView == null || searchContainer == null
                || barHost == null || cardView == null || pillRow == null
                || backButton == null || editText == null
                || landingContainer == null || resultContainer == null) {
            return false;
        }
        ViewParent hostParent = searchHost.getParent();
        if (!(hostParent instanceof ViewGroup)) return false;
        ViewGroup innerRoot = (ViewGroup) hostParent;

        int barHeight = dp(BAR_HEIGHT_DP);
        int topPad = dp(BAR_TOP_PAD_DP);
        int barZoneHeight = dp(barZoneHeightDp());

        // 1. Float @id/aad above @id/content inside a FrameLayout without altering b0.xml.
        innerRoot.removeView(searchHost);
        innerRoot.removeView(resultContainer);
        rootOverlay = new FrameLayout(activity);
        rootOverlay.setClipChildren(false);
        rootOverlay.setClipToPadding(false);
        rootOverlay.addView(resultContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        rootOverlay.addView(searchHost, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.TOP));
        innerRoot.addView(rootOverlay, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 2. Float @id/i_ above @id/aam inside @id/aaf (preserving circular reveal target).
        searchContainer.removeView(barHost);
        searchContainer.removeView(landingContainer);
        aafOverlay = new FrameLayout(activity);
        aafOverlay.setClipChildren(false);
        aafOverlay.setClipToPadding(false);
        aafOverlay.addView(landingContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        aafOverlay.addView(barHost, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, barZoneHeight, Gravity.TOP));
        searchContainer.addView(aafOverlay, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        disableClipping(innerRoot);
        disableClipping(searchHost);
        disableClipping(searchView);
        disableClipping(searchContainer);
        disableClipping(barHost);
        disableClipping(cardView);

        // 3. Clear @id/i_ bar surface and CardView @id/i9 background/elevation.
        barHost.setBackground(null);
        barHost.setElevation(0f);
        barHost.setPadding(0, 0, 0, 0);
        clearCardViewSurface(cardView);

        // 4. Separate @id/w9 into an independent 44dp circular frosted button; keep @id/sp as focusable parent of @id/nf.
        if (backButton.getParent() instanceof ViewGroup) {
            ((ViewGroup) backButton.getParent()).removeView(backButton);
        }
        if (cardView.getParent() instanceof ViewGroup) {
            ((ViewGroup) cardView.getParent()).removeView(cardView);
        }

        // Fix @id/sp sw600dp height overflow (SearchView.<init> sets actionBarSize - 8dp = 56dp).
        FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, barHeight);
        spLp.gravity = Gravity.CENTER_VERTICAL;
        pillRow.setLayoutParams(spLp);
        pillRow.setGravity(Gravity.CENTER_VERTICAL);
        pillRow.setPadding(dp(16), 0, dp(4), 0);

        ViewGroup.LayoutParams etLp = editText.getLayoutParams();
        if (etLp != null) etLp.height = barHeight;
        editText.setPadding(0, 0, dp(8), 0);

        if (clearButton != null) {
            ViewGroup.LayoutParams clearLp = clearButton.getLayoutParams();
            if (clearLp != null) {
                clearLp.width = dp(40);
                clearLp.height = dp(40);
            }
            int cp = dp(10);
            clearButton.setPadding(cp, cp, cp, cp);
        }

        backContainer = new FrameLayout(activity);
        int bp = dp(10);
        backButton.setPadding(bp, bp, bp, bp);
        backContainer.addView(backButton, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));

        backShadow = new CapsuleShadow(activity);
        pillShadow = new CapsuleShadow(activity);

        barHost.addView(backShadow, new FrameLayout.LayoutParams(
                barHeight + 2 * backShadow.pad, barHeight + 2 * backShadow.pad, Gravity.TOP | Gravity.LEFT));
        barHost.addView(pillShadow, new FrameLayout.LayoutParams(
                barHeight + 2 * pillShadow.pad, barHeight + 2 * pillShadow.pad, Gravity.TOP | Gravity.LEFT));

        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(barHeight, barHeight, Gravity.TOP | Gravity.LEFT);
        backLp.topMargin = topPad;
        barHost.addView(backContainer, backLp);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(barHeight, barHeight, Gravity.TOP | Gravity.LEFT);
        cardLp.topMargin = topPad;
        barHost.addView(cardView, cardLp);

        glass = SplitPreference.prefs(activity).getBoolean("glass_effect", true);
        attachLifecycle();
        syncContainerMode();
        applyPalette();
        scheduleGeometryRefresh();
        return true;
    }

    private static void disableClipping(ViewGroup group) {
        if (group == null) return;
        group.setClipChildren(false);
        group.setClipToPadding(false);
    }

    private static void clearCardViewSurface(View card) {
        card.setElevation(0f);
        card.setBackground(null);
        invokeCardMethod(card, "setCardBackgroundColor", int.class, Color.TRANSPARENT);
        invokeCardMethod(card, "setCardElevation", float.class, 0f);
        invokeCardMethod(card, "setMaxCardElevation", float.class, 0f);
        invokeCardMethod(card, "setRadius", float.class, 0f);
        invokeCardMethod(card, "setUseCompatPadding", boolean.class, false);
        invokeCardMethod(card, "setPreventCornerOverlap", boolean.class, false);
        try {
            Method pad = card.getClass().getMethod("setContentPadding", int.class, int.class, int.class, int.class);
            pad.invoke(card, 0, 0, 0, 0);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static void invokeCardMethod(View card, String name, Class<?> argType, Object arg) {
        try {
            Method m = card.getClass().getMethod(name, argType);
            m.invoke(card, arg);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private void attachLifecycle() {
        rootOverlay.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                if (!attached) {
                    attached = true;
                    SplitPreference.prefs(activity).registerOnSharedPreferenceChangeListener(prefsListener);
                    rootOverlay.getViewTreeObserver().addOnPreDrawListener(preDrawListener);
                }
            }
            @Override public void onViewDetachedFromWindow(View v) {
                if (attached) {
                    attached = false;
                    rootOverlay.removeCallbacks(applyGeometryTask);
                    rootOverlay.getViewTreeObserver().removeOnPreDrawListener(preDrawListener);
                    SplitPreference.prefs(activity).unregisterOnSharedPreferenceChangeListener(prefsListener);
                    instances.remove(activity);
                }
            }
        });
        if (rootOverlay.isAttachedToWindow() && !attached) {
            attached = true;
            SplitPreference.prefs(activity).registerOnSharedPreferenceChangeListener(prefsListener);
            rootOverlay.getViewTreeObserver().addOnPreDrawListener(preDrawListener);
        }
    }

    private void registerList(View list) {
        lists.add(list);
        applyListInsets(list, currentAvailableWidth(), currentWide());
    }

    private int currentAvailableWidth() {
        int w = rootOverlay != null ? rootOverlay.getWidth() : 0;
        if (w <= 0) w = activity.getWindow().getDecorView().getWidth();
        return w;
    }

    private boolean currentWide() {
        return AdaptiveWindow.useRail(AdaptiveWindow.window(activity)[2]);
    }

    private void scheduleGeometryRefresh() {
        if (rootOverlay == null || geometryPending) return;
        geometryPending = true;
        rootOverlay.post(applyGeometryTask);
    }

    private void syncContainerMode() {
        if (landingContainer == null || resultContainer == null) return;
        boolean aamVisible = landingContainer.getVisibility() == View.VISIBLE;
        boolean contentVisible = resultContainer.getVisibility() == View.VISIBLE;
        if (contentVisible && !aamVisible && searchContainer.getBackground() != null) {
            searchContainer.setBackground(null);
        }
        boolean expandHost = aamVisible || !contentVisible;
        if (lastAamVisible == null || lastAamVisible != expandHost) {
            lastAamVisible = expandHost;
            int height = expandHost ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
            setHeight(searchHost, height);
            setHeight(searchView, height);
            setHeight(searchContainer, height);
            setHeight(aafOverlay, height);
        }
    }

    private static void setHeight(View v, int height) {
        if (v == null) return;
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp != null && lp.height != height) {
            lp.height = height;
            v.setLayoutParams(lp);
        }
    }

    private void applyGeometry() {
        int width = currentAvailableWidth();
        if (width <= 0) return;
        boolean wide = currentWide();
        lastWidth = width;
        lastWide = wide;

        int barHeight = dp(BAR_HEIGHT_DP);
        int gap = dp(BACK_GAP_DP);
        int outerMargin = dp(OUTER_MARGIN_DP);
        int minGutter = dp(COLUMN_MIN_GUTTER_DP);
        int cap = dp(COLUMN_CAP_DP);

        int barMarginH = barHorizontalMargin(width, wide, outerMargin, minGutter, cap);
        int pillWidth = capsuleWidth(width, barMarginH, barHeight, gap);

        FrameLayout.LayoutParams backLp = (FrameLayout.LayoutParams) backContainer.getLayoutParams();
        if (backLp.leftMargin != barMarginH) {
            backLp.leftMargin = barMarginH;
            backContainer.setLayoutParams(backLp);
        }

        FrameLayout.LayoutParams cardLp = (FrameLayout.LayoutParams) cardView.getLayoutParams();
        int cardLeft = barMarginH + barHeight + gap;
        if (cardLp.leftMargin != cardLeft || cardLp.width != pillWidth || cardLp.height != barHeight) {
            cardLp.leftMargin = cardLeft;
            cardLp.width = pillWidth;
            cardLp.height = barHeight;
            cardView.setLayoutParams(cardLp);
        }

        ViewGroup.LayoutParams shadowLp = pillShadow.getLayoutParams();
        int targetShadowW = pillWidth + 2 * pillShadow.pad;
        int targetShadowH = barHeight + 2 * pillShadow.pad;
        if (shadowLp.width != targetShadowW || shadowLp.height != targetShadowH) {
            shadowLp.width = targetShadowW;
            shadowLp.height = targetShadowH;
            pillShadow.setLayoutParams(shadowLp);
        }

        for (View list : lists) {
            applyListInsets(list, width, wide);
        }
        syncResultViews(width, wide);
    }

    private void applyListInsets(View list, int width, boolean wide) {
        if (list == null) return;
        int[] base = FeedColumns.originalPadding(list);
        int gutter = width > 0
                ? contentGutter(width, wide, dp(COLUMN_MIN_GUTTER_DP), dp(COLUMN_CAP_DP))
                : 0;
        int top = base[1] + dp(barZoneHeightDp());
        int left = base[0] + gutter;
        int right = base[2] + gutter;
        if (list.getPaddingLeft() != left || list.getPaddingTop() != top || list.getPaddingRight() != right) {
            list.setPadding(left, top, right, list.getPaddingBottom());
        }
        if (list instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) list;
            if (group.getClipToPadding()) group.setClipToPadding(false);
        }
    }

    private void syncResultViews(int width, boolean wide) {
        if (resultContainer == null || resultContainer.getVisibility() != View.VISIBLE) return;
        scanResultTree(resultContainer, width, wide);
    }

    private void scanResultTree(View view, int width, boolean wide) {
        if (view == null) return;
        String className = view.getClass().getName();
        if (HomeFeed.isRecycler(view)) {
            lists.add(view);
            applyListInsets(view, width, wide);
            return;
        }
        if ("OOoo".equals(className)) {
            float offset = dp(barZoneHeightDp());
            if (view.getTranslationY() != offset) view.setTranslationY(offset);
            return;
        }
        if (ACTION_BAR_CLASS.equals(className)) {
            if (width > 0 && view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
                int margin = discussionBarMargin(width, wide, dp(OUTER_MARGIN_DP),
                        dp(COLUMN_MIN_GUTTER_DP), dp(COLUMN_CAP_DP));
                if (mlp.leftMargin != margin || mlp.rightMargin != margin) {
                    mlp.leftMargin = margin;
                    mlp.rightMargin = margin;
                    view.setLayoutParams(mlp);
                }
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                scanResultTree(group.getChildAt(i), width, wide);
            }
        }
    }

    private void applyPalette() {
        if (barHost == null) return;
        barHost.setBackground(null);
        clearCardViewSurface(cardView);
        SearchColors.row(backContainer);
        SearchColors.row(pillRow);
        boolean dark = !BarColors.light(BarColors.surface());
        GlassCapsule.apply(backContainer, dark);
        ((GlassCapsule) backContainer.getBackground()).configureSearch(backContainer, glass, dark);
        GlassCapsule.apply(pillRow, dark);
        ((GlassCapsule) pillRow.getBackground()).configureSearch(pillRow, glass, dark);
        backShadow.follow(backContainer, true, dark);
        pillShadow.follow(cardView, true, dark);
    }

    private boolean onPreDraw() {
        syncContainerMode();
        int width = currentAvailableWidth();
        boolean wide = currentWide();
        if (width > 0 && (width != lastWidth || wide != lastWide)) {
            applyGeometry();
        } else if (width > 0) {
            syncResultViews(width, wide);
        }

        boolean dark = !BarColors.light(BarColors.surface());
        backShadow.follow(backContainer, true, dark);
        pillShadow.follow(cardView, true, dark);

        GlassCapsule.apply(backContainer, dark);
        GlassCapsule backGlass = (GlassCapsule) backContainer.getBackground();
        backGlass.configureSearch(backContainer, glass, dark);

        GlassCapsule.apply(pillRow, dark);
        GlassCapsule pillGlass = (GlassCapsule) pillRow.getBackground();
        pillGlass.configureSearch(pillRow, glass, dark);

        boolean aamVisible = landingContainer.getVisibility() == View.VISIBLE;
        boolean contentVisible = resultContainer.getVisibility() == View.VISIBLE;
        View source = (contentVisible && !aamVisible) ? resultContainer : landingContainer;
        if (source != null && source.getVisibility() == View.VISIBLE
                && source.getWidth() > 0 && source.getHeight() > 0) {
            long frame = rootOverlay.getDrawingTime();
            if (source != lastSource) {
                lastSource = source;
                backContainer.invalidate();
                pillRow.invalidate();
            }
            backGlass.capture(source, backContainer, frame);
            pillGlass.capture(source, pillRow, frame);
        }
        return true;
    }
}
