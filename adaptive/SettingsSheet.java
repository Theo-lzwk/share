package com.hengye.share.ui.adaptive;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Single-Activity settings host for R08 D:
 * - Outer screen (sw < 600dp or sheet fallback off): opaque full page with original CommonToolBar.
 * - Inner two-pane (sw >= 600dp && w >= 840dp): bottom rounded sheet with Xb on left and child on right.
 * - Inner single-pane (sw >= 600dp && w < 840dp): bottom rounded sheet with single-pane navigation.
 */
public final class SettingsSheet implements BarColors.Target {
    public static final int MODE_FULL_PAGE = 0;
    public static final int MODE_SHEET_SINGLE_PANE = 1;
    public static final int MODE_SHEET_TWO_PANE = 2;

    public static final int SHEET_MIN_SW_DP = 600;
    public static final int TWO_PANE_MIN_WIDTH_DP = 840;

    public static final int TOP_GAP_LANDSCAPE_DIVISOR = 6;
    public static final int TOP_GAP_PORTRAIT_DIVISOR = 10;
    public static final int TOP_GAP_MIN_EXTRA_DP = 24;
    public static final int SIDE_MARGIN_DP = 24;
    public static final int MAX_WIDTH_DP = 1200;
    public static final int CORNER_RADIUS_DP = 28;
    public static final float LEFT_PANE_RATIO = 0.38f;
    public static final int LEFT_PANE_MIN_DP = 300;
    public static final int LEFT_PANE_MAX_DP = 420;
    public static final int DIM_COLOR = 0x66000000;

    public static final String EXTRA_INITIAL_FRAGMENT = "fold_settings_initial_fragment";
    private static final String STATE_CHILD = "fold_settings_current_child";
    private static final String STATE_QUERY = "fold_settings_query";
    public static final String SETTING_ACTIVITY_CLASS = "com.hengye.share.module.setting.SettingActivity";

    public static final int ROOT_CONTAINER_ID = 0x00534801;
    public static final int CHILD_CONTAINER_ID = 0x00534802;

    private static final int HEADER_HEIGHT_DP = 56;
    private static final int HEADER_BUTTON_DP = 48;
    static final int HANDLE_WIDTH_DP = 36;
    static final int HANDLE_HEIGHT_DP = 4;
    static final int HANDLE_ZONE_DP = 18;
    private static final int VERSION_PADDING_DP = 12;
    static final int NAV_FALLBACK_DP = 24;
    static final long SHEET_ENTER_MS = 260L;
    static final long SHEET_EXIT_MS = 220L;
    static final long SHEET_SETTLE_MS = 200L;
    static final float DISMISS_HEIGHT_FRACTION = 0.25f;
    static final float DISMISS_VELOCITY_DP_PER_SECOND = 1000f;
    private static final long OUTER_SLIDE_IN_MS = 220L;
    private static final long OUTER_SLIDE_OUT_MS = 200L;

    private static final WeakHashMap<Activity, SettingsSheet> INSTANCES = new WeakHashMap<>();
    private static WeakReference<Activity> previousActivity = new WeakReference<>(null);

    public interface Host {
        void ensureRootFragment(int containerId);
        String showChildFragment(int containerId, Class<?> fragmentClass);
        void clearChildFragment();
        boolean hasChildFragment();
        String getRootTitle();
        String getChildTitle();
        Class<?> defaultChildClass();
        Class<?> initialChildClass();
        void applyToolbarTitle(String title);
        void bindOuterToolbar();
        void finishHost();
    }

    /** Fallback kill-switch: return false to force full-page mode on inner screens as well. */
    public static boolean sheetAllowed() {
        return true;
    }

    public static int resolveMode(int widthDp, int heightDp, int swDp, boolean allowSheet) {
        if (!allowSheet || swDp < SHEET_MIN_SW_DP) return MODE_FULL_PAGE;
        return widthDp >= TWO_PANE_MIN_WIDTH_DP ? MODE_SHEET_TWO_PANE : MODE_SHEET_SINGLE_PANE;
    }

    public static int sheetTopGapPx(int windowWidthPx, int windowHeightPx, int statusBarInsetPx, float density) {
        if (windowHeightPx <= 0) return 0;
        boolean landscape = windowWidthPx > windowHeightPx;
        int proportional = landscape
                ? windowHeightPx / TOP_GAP_LANDSCAPE_DIVISOR
                : windowHeightPx / TOP_GAP_PORTRAIT_DIVISOR;
        int minTop = Math.max(0, statusBarInsetPx) + Math.round(TOP_GAP_MIN_EXTRA_DP * density);
        return Math.max(proportional, minTop);
    }

    public static int sheetWidthPx(int windowWidthPx, float density) {
        return sheetWidthPx(windowWidthPx, density, MAX_WIDTH_DP);
    }

    static int sheetWidthPx(int windowWidthPx, float density, int maxWidthDp) {
        if (windowWidthPx <= 0) return 0;
        int side = Math.round(SIDE_MARGIN_DP * density);
        int max = Math.round(maxWidthDp * density);
        return Math.min(Math.max(0, windowWidthPx - side * 2), max);
    }

    public static int sheetSideMarginPx(int windowWidthPx, float density) {
        if (windowWidthPx <= 0) return 0;
        int width = sheetWidthPx(windowWidthPx, density);
        int minSide = Math.round(SIDE_MARGIN_DP * density);
        return Math.max(minSide, (windowWidthPx - width) / 2);
    }

    public static int leftPaneWidthPx(int sheetWidthPx, float density) {
        if (sheetWidthPx <= 0) return 0;
        int min = Math.round(LEFT_PANE_MIN_DP * density);
        int max = Math.round(LEFT_PANE_MAX_DP * density);
        int raw = Math.round(sheetWidthPx * LEFT_PANE_RATIO);
        int clamped = Math.max(min, Math.min(max, raw));
        return Math.min(clamped, sheetWidthPx);
    }

    public static boolean shouldDismissDrag(float distancePx, int cardHeightPx, float velocityPx, float density) {
        return cardHeightPx > 0 && (distancePx > cardHeightPx * DISMISS_HEIGHT_FRACTION
                || velocityPx > DISMISS_VELOCITY_DP_PER_SECOND * density);
    }

    public static float dragScrimAlpha(float distancePx, int cardHeightPx) {
        if (cardHeightPx <= 0) return 1f;
        return 1f - Math.min(1f, Math.max(0f, distancePx / cardHeightPx));
    }

    public static Intent createIntent(Context context, Class<?> fragmentClass) {
        Intent intent = new Intent();
        if (context != null) intent.setClassName(context, SETTING_ACTIVITY_CLASS);
        if (fragmentClass != null) intent.putExtra(EXTRA_INITIAL_FRAGMENT, fragmentClass);
        return intent;
    }

    public static Class<?> initialFragmentClass(Intent intent, Class<?> themePage, Class<?> notificationPage) {
        if (intent == null) return null;
        try {
            Serializable extra = intent.getSerializableExtra(EXTRA_INITIAL_FRAGMENT);
            if (extra == themePage || extra == notificationPage) return (Class<?>) extra;
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    public static boolean shouldUseSheet(Activity activity) {
        if (activity == null || !sheetAllowed()) return false;
        SettingsSheet existing = INSTANCES.get(activity);
        if (existing != null && existing.modeResolved) return existing.mode != MODE_FULL_PAGE;
        int[] size = measureWindowDp(activity);
        return resolveMode(size[0], size[1], size[2], sheetAllowed()) != MODE_FULL_PAGE;
    }

    public static boolean isSheetActive(Activity activity) {
        if (activity == null) return false;
        SettingsSheet sheet = INSTANCES.get(activity);
        if (sheet != null && sheet.modeResolved) return sheet.mode != MODE_FULL_PAGE;
        if (SETTING_ACTIVITY_CLASS.equals(activity.getClass().getName())) return shouldUseSheet(activity);
        if (PublishSheet.isSheetActive(activity)) return true;
        return false;
    }

    public static int dialogCornerPx(boolean sheetActive, int defaultPx, float density) {
        return sheetActive ? Math.round(CORNER_RADIUS_DP * density) : defaultPx;
    }

    public static int dialogCornerPx(Context context, int defaultPx) {
        if (context == null) return defaultPx;
        Activity activity = AdaptiveWindow.owner(context);
        if (activity == null || !isSheetActive(activity)) return defaultPx;
        return dialogCornerPx(true, defaultPx, activity.getResources().getDisplayMetrics().density);
    }

    public static boolean isTwoPane(Activity activity) {
        if (activity == null) return false;
        SettingsSheet sheet = INSTANCES.get(activity);
        return sheet != null && sheet.modeResolved && sheet.mode == MODE_SHEET_TWO_PANE;
    }

    static View leftPaneRoot(Activity activity) {
        if (activity == null) return null;
        SettingsSheet sheet = INSTANCES.get(activity);
        return sheet != null ? sheet.rootContainer : null;
    }

    static void rememberUnderlyingWindow(Activity activity) {
        previousActivity = new WeakReference<>(activity);
    }

    static int underlyingBarFlags(Activity activity) {
        Activity below = previousActivity.get();
        if (below == null || below == activity || below.getTaskId() != activity.getTaskId()) {
            return BarColors.light(BarColors.surface()) ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0;
        }
        View decor = below.getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = decor.getWindowInsetsController();
            if (controller != null) {
                int appearance = controller.getSystemBarsAppearance();
                if ((appearance & WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS) != 0) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                }
                if ((appearance & WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS) != 0) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
        }
        return flags;
    }

    public static void applyTranslucentSystemBars(Activity activity) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
        View decor = window.getDecorView();
        if (decor != null) {
            int vis = decor.getSystemUiVisibility();
            vis |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            SettingsSheet sheet = INSTANCES.get(activity);
            int flags = sheet == null ? underlyingBarFlags(activity) : sheet.underlyingBarFlags;
            int mask = Build.VERSION.SDK_INT >= 23 ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0;
            if (Build.VERSION.SDK_INT >= 26) mask |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            vis = (vis & ~mask) | (flags & mask);
            decor.setSystemUiVisibility(vis);
        }
    }

    public static SettingsSheet install(Activity activity, Host host, Bundle savedInstanceState) {
        SettingsSheet sheet = new SettingsSheet(activity, host);
        INSTANCES.put(activity, sheet);
        sheet.init(savedInstanceState);
        return sheet;
    }

    // API 21–33 apply the close override immediately after the existing finish() call.
    public static void suppressLegacyCloseTransition(Activity activity) {
        if (Build.VERSION.SDK_INT < 34 && isSheetActive(activity)) {
            activity.overridePendingTransition(0, 0);
        }
    }

    public static boolean openChild(Activity activity, Class<?> fragmentClass, CharSequence title) {
        if (activity == null || fragmentClass == null) return false;
        SettingsSheet sheet = INSTANCES.get(activity);
        if (sheet == null) return false;
        sheet.navigateToChild(fragmentClass, title == null ? null : title.toString());
        return true;
    }

    static int[] measureWindowDp(Activity activity) {
        try {
            int[] size = AdaptiveWindow.window(activity);
            if (size[0] > 0 && size[1] > 0) return size;
        } catch (RuntimeException ignored) {
        }
        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        float d = dm.density > 0f ? dm.density : 1f;
        return AdaptiveWindow.dimensions(dm.widthPixels, dm.heightPixels, d);
    }

    private final Activity activity;
    private final Host host;
    private final int underlyingBarFlags;
    private final WeakHashMap<View, Integer> baseBottomPaddings = new WeakHashMap<>();
    private final float density;
    private final int originalSoftInputMode;

    private SheetRootLayout sheetRoot;
    private View scrimView;
    private LinearLayout sheetCard;
    private FrameLayout handleZone;
    private GradientDrawable handleBackground;
    private FrameLayout outerToolbarSlot;
    private PaneLayout paneHost;
    private LinearLayout leftPane;
    private LinearLayout leftHeader;
    private ImageView leftCloseBtn;
    private HeaderIconDrawable leftCloseIcon;
    private SettingsSearch search;
    private View leftHeaderRule;
    private FrameLayout rootContainer;
    private TextView versionLabel;
    private View paneDivider;
    private LinearLayout rightPane;
    private LinearLayout rightHeader;
    private ImageView rightBackBtn;
    private HeaderIconDrawable rightBackIcon;
    private TextView rightTitleView;
    private View rightHeaderRule;
    private FrameLayout childContainer;

    private View baseCoordinator;
    private View baseLinear;
    private View baseToolbar;
    private boolean hasBaseWrapper;

    private int mode = MODE_FULL_PAGE;
    private boolean modeResolved;
    private boolean childShowing;
    private boolean poppingChild;
    private boolean destroyed;
    private boolean openingOnLayout;
    private boolean closing;
    private boolean finishRequested;
    private ValueAnimator sheetAnimator;
    private int statusBarInsetPx;
    private int navBarInsetPx;
    private int imeInsetPx;
    private final Rect visibleWindow = new Rect();
    private final int[] resultPosition = new int[2];
    private final android.view.ViewTreeObserver.OnGlobalLayoutListener keyboardLayout = this::updateResultInset;
    private String rootTitle;
    private String childTitle;
    private Class<?> childClass;

    private SettingsSheet(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
        this.underlyingBarFlags = underlyingBarFlags(activity);
        this.density = activity.getResources().getDisplayMetrics().density;
        this.originalSoftInputMode = activity.getWindow().getAttributes().softInputMode;
        this.statusBarInsetPx = defaultStatusBarHeightPx(activity);
    }

    private void init(Bundle savedInstanceState) {
        buildViews();
        activity.setContentView(sheetRoot);
        locateBaseWrapper();

        int[] size = measureWindowDp(activity);
        int initialMode = resolveMode(size[0], size[1], size[2], sheetAllowed());
        mode = initialMode;
        modeResolved = true;

        host.ensureRootFragment(ROOT_CONTAINER_ID);
        rootTitle = safeTitle(host.getRootTitle(), "设置");

        if (host.hasChildFragment()) {
            childShowing = true;
            childTitle = host.getChildTitle();
            if (savedInstanceState != null) {
                childClass = (Class<?>) savedInstanceState.getSerializable(STATE_CHILD);
            }
        } else {
            Class<?> initialChild = savedInstanceState == null ? host.initialChildClass()
                    : (Class<?>) savedInstanceState.getSerializable(STATE_CHILD);
            if (initialChild != null) {
                mountChild(initialChild, null);
            } else if (mode == MODE_SHEET_TWO_PANE) {
                mountChild(host.defaultChildClass(), null);
            }
        }

        applyModeVisuals(true);
        if (savedInstanceState != null) search.restore(savedInstanceState.getString(STATE_QUERY));
        sheetRoot.getViewTreeObserver().addOnGlobalLayoutListener(keyboardLayout);
        if (mode != MODE_FULL_PAGE) {
            openingOnLayout = true;
            scrimView.setAlpha(0f);
        }
        syncTitles();
        syncSelection();
        BarColors.watch(this);
        refreshBarPalette();
        sheetRoot.post(this::scheduleInsetRefresh);
    }

    public void saveNavigationState(Bundle state, Class<?> childClass) {
        state.putString(STATE_QUERY, search.text());
        if (childShowing && !poppingChild) state.putSerializable(STATE_CHILD, childClass);
    }

    private void buildViews() {
        sheetRoot = new SheetRootLayout(activity);
        sheetRoot.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        scrimView = new View(activity);
        scrimView.setBackgroundColor(DIM_COLOR);
        scrimView.setOnClickListener(v -> dismiss());
        sheetRoot.addView(scrimView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        sheetCard = new LinearLayout(activity);
        sheetCard.setOrientation(LinearLayout.VERTICAL);
        sheetCard.setClickable(true);
        sheetCard.setFocusableInTouchMode(true);
        sheetCard.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);
        sheetCard.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w <= 0 || h <= 0) return;
                if (mode == MODE_FULL_PAGE) {
                    outline.setRect(0, 0, w, h);
                } else {
                    roundedSheetOutline(view, outline);
                }
            }
        });
        sheetRoot.addView(sheetCard, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        handleBackground = new GradientDrawable();
        handleZone = createHandleZone(activity, handleBackground);
        sheetCard.addView(handleZone, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(HANDLE_ZONE_DP)));

        outerToolbarSlot = new FrameLayout(activity);
        outerToolbarSlot.setVisibility(View.GONE);
        sheetCard.addView(outerToolbarSlot, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        paneHost = new PaneLayout(activity);
        int contentId = activity.getResources().getIdentifier("content", "id", activity.getPackageName());
        if (contentId != 0) paneHost.setId(contentId);
        sheetCard.addView(paneHost, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Left pane (settings home Xb)
        leftPane = new LinearLayout(activity);
        leftPane.setOrientation(LinearLayout.VERTICAL);

        leftHeader = createHeaderRow();
        leftCloseIcon = new HeaderIconDrawable(HeaderIconDrawable.CLOSE, density);
        leftCloseBtn = createHeaderButton(leftCloseIcon, "关闭", v -> dismiss());
        leftHeader.addView(leftCloseBtn, new LinearLayout.LayoutParams(dp(HEADER_BUTTON_DP), dp(HEADER_BUTTON_DP)));
        search = new SettingsSearch(activity, this);
        leftHeader.addView(search.capsule, new LinearLayout.LayoutParams(
                0, dp(SearchLayout.BAR_HEIGHT_DP), 1f));
        leftPane.addView(leftHeader, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(HEADER_HEIGHT_DP)));

        leftHeaderRule = new View(activity);
        leftPane.addView(leftHeaderRule, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(BarColors.ruleWidth(density)))));

        rootContainer = new FrameLayout(activity);
        rootContainer.setId(ROOT_CONTAINER_ID);
        ViewGroup.OnHierarchyChangeListener insetHierarchyListener = new ViewGroup.OnHierarchyChangeListener() {
            @Override public void onChildViewAdded(View parent, View child) {
                sheetRoot.post(SettingsSheet.this::scheduleInsetRefresh);
            }
            @Override public void onChildViewRemoved(View parent, View child) {
            }
        };
        rootContainer.setOnHierarchyChangeListener(insetHierarchyListener);
        leftPane.addView(rootContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        leftPane.addView(search.results, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        versionLabel = new TextView(activity);
        versionLabel.setGravity(Gravity.CENTER);
        versionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        leftPane.addView(versionLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        paneHost.addView(leftPane);

        // Middle 1px vertical hairline divider (two-pane only)
        paneDivider = new View(activity);
        paneHost.addView(paneDivider);

        // Right pane (active child setting page)
        rightPane = new LinearLayout(activity);
        rightPane.setOrientation(LinearLayout.VERTICAL);
        rightPane.setClickable(true);

        rightHeader = createHeaderRow();
        rightBackIcon = new HeaderIconDrawable(HeaderIconDrawable.BACK, density);
        rightBackBtn = createHeaderButton(rightBackIcon, "返回", v -> handleBack());
        rightHeader.addView(rightBackBtn, new LinearLayout.LayoutParams(dp(HEADER_BUTTON_DP), dp(HEADER_BUTTON_DP)));
        rightTitleView = createHeaderTitle();
        LinearLayout.LayoutParams rightTitleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightTitleLp.rightMargin = dp(16);
        rightHeader.addView(rightTitleView, rightTitleLp);
        rightPane.addView(rightHeader, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(HEADER_HEIGHT_DP)));

        rightHeaderRule = new View(activity);
        rightPane.addView(rightHeaderRule, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Math.round(BarColors.ruleWidth(density)))));

        childContainer = new FrameLayout(activity);
        childContainer.setId(CHILD_CONTAINER_ID);
        childContainer.setOnHierarchyChangeListener(insetHierarchyListener);
        rightPane.addView(childContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        paneHost.addView(rightPane);

        sheetRoot.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = readStatusBarInset(insets);
            int bottom = AdaptiveWindow.bottomInset(insets, dp(NAV_FALLBACK_DP));
            imeInsetPx = Build.VERSION.SDK_INT >= 30 ? insets.getInsets(WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            updateResultInset();
            if (top != statusBarInsetPx || bottom != navBarInsetPx) {
                statusBarInsetPx = top;
                navBarInsetPx = bottom;
                applyInsetsToChrome();
                sheetRoot.requestLayout();
            }
            return insets;
        });
    }

    static void roundedSheetOutline(View view, Outline outline) {
        int radius = AdaptiveWindow.dp(view, CORNER_RADIUS_DP);
        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight() + radius, radius);
    }

    static FrameLayout createHandleZone(Context context, GradientDrawable background) {
        FrameLayout zone = new FrameLayout(context);
        int height = AdaptiveWindow.dp(zone, HANDLE_HEIGHT_DP);
        background.setCornerRadius(height / 2f);
        View handle = new View(context);
        handle.setBackground(background);
        zone.addView(handle, new FrameLayout.LayoutParams(
                AdaptiveWindow.dp(zone, HANDLE_WIDTH_DP), height, Gravity.CENTER));
        return zone;
    }

    private LinearLayout createHeaderRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), 0, dp(4), 0);
        return row;
    }

    private ImageView createHeaderButton(Drawable icon, String desc, View.OnClickListener listener) {
        ImageView btn = new ImageView(activity);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setImageDrawable(icon);
        btn.setContentDescription(desc);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(listener);
        applyButtonRipple(btn);
        return btn;
    }

    private void applyButtonRipple(View btn) {
        boolean light = BarColors.light(BarColors.surface());
        int ripple = light ? 0x1f000000 : 0x33ffffff;
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), null, null));
    }

    private TextView createHeaderTitle() {
        TextView tv = new TextView(activity);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        return tv;
    }

    private void locateBaseWrapper() {
        int coordId = activity.getResources().getIdentifier("a_r", "id", activity.getPackageName());
        int linearId = activity.getResources().getIdentifier("za", "id", activity.getPackageName());
        int toolbarId = activity.getResources().getIdentifier("agr", "id", activity.getPackageName());
        baseCoordinator = coordId != 0 ? activity.findViewById(coordId) : null;
        baseLinear = linearId != 0 ? activity.findViewById(linearId) : null;
        baseToolbar = toolbarId != 0 ? activity.findViewById(toolbarId) : null;
        hasBaseWrapper = baseCoordinator != null && baseLinear != null && baseToolbar != null;
    }

    private void ensureOuterToolbarAvailable() {
        if (hasBaseWrapper) {
            baseToolbar.setVisibility(View.VISIBLE);
            return;
        }
        if (outerToolbarSlot.getChildCount() == 0) {
            int rgLayout = activity.getResources().getIdentifier("rg", "layout", activity.getPackageName());
            if (rgLayout != 0) {
                LayoutInflater.from(activity).inflate(rgLayout, outerToolbarSlot, true);
                host.bindOuterToolbar();
            }
        }
        outerToolbarSlot.setVisibility(View.VISIBLE);
        AdaptiveWindow.refreshSettingsBar(activity);
    }

    public void onConfigurationChanged() {
        if (destroyed || activity.isFinishing()) return;
        resetSheetMotion();
        if (closing) return;
        search.hideKeyboard();
        search.cancelLocation();
        int[] size = measureWindowDp(activity);
        updateMode(size[0], size[1], size[2]);
    }

    private void updateMode(int widthDp, int heightDp, int swDp) {
        if (destroyed || activity.isFinishing() || widthDp <= 0 || heightDp <= 0) return;
        int next = resolveMode(widthDp, heightDp, swDp, sheetAllowed());
        if (next == mode && modeResolved) {
            sheetRoot.requestLayout();
            return;
        }
        resetSheetMotion();
        if (closing) return;
        search.hideKeyboard();
        search.cancelLocation();
        cancelPendingAnimations();
        mode = next;
        modeResolved = true;

        if (mode == MODE_SHEET_TWO_PANE && !childShowing) {
            mountChild(host.defaultChildClass(), null);
        }

        applyModeVisuals(false);
        syncTitles();
        syncSelection();
        refreshBarPalette();
        sheetRoot.requestLayout();
        sheetRoot.post(this::scheduleInsetRefresh);
    }

    private void cancelPendingAnimations() {
        rightPane.animate().cancel();
        rightPane.setTranslationX(0f);
        if (poppingChild) {
            poppingChild = false;
            childShowing = false;
            childClass = null;
            childTitle = null;
            host.clearChildFragment();
        }
    }

    private void applyModeVisuals(boolean initial) {
        boolean sheet = mode != MODE_FULL_PAGE;
        boolean twoPane = mode == MODE_SHEET_TWO_PANE;

        configureWindow(sheet);
        configureActivityTransitions(sheet, initial);

        if (hasBaseWrapper) {
            baseCoordinator.setFitsSystemWindows(!sheet);
            baseLinear.setFitsSystemWindows(!sheet);
            if (sheet) {
                baseCoordinator.setBackground(null);
                baseCoordinator.setPadding(0, 0, 0, 0);
                baseLinear.setPadding(0, 0, 0, 0);
                baseToolbar.setVisibility(View.GONE);
            } else {
                baseCoordinator.setBackgroundColor(BarColors.surface());
                baseToolbar.setVisibility(View.VISIBLE);
                AdaptiveWindow.refreshSettingsBar(activity);
            }
            outerToolbarSlot.setVisibility(View.GONE);
            View decor = activity.getWindow().getDecorView();
            if (decor != null) decor.requestApplyInsets();
        } else {
            if (sheet) {
                outerToolbarSlot.setVisibility(View.GONE);
            } else {
                ensureOuterToolbarAvailable();
            }
        }

        scrimView.setVisibility(sheet ? View.VISIBLE : View.GONE);
        handleZone.setVisibility(sheet ? View.VISIBLE : View.GONE);
        showSearchResults(search.searching());
        if (sheet && versionLabel.length() == 0) versionLabel.setText(FoldVersion.label(activity));
        sheetCard.setClipToOutline(sheet);
        sheetCard.invalidateOutline();

        leftCloseBtn.setVisibility(sheet ? View.VISIBLE : View.GONE);
        leftHeader.setPadding(dp(sheet ? 4 : 16), 0, dp(16), 0);
        ViewGroup.LayoutParams leftHeaderLp = leftHeader.getLayoutParams();
        leftHeaderLp.height = dp(sheet ? HEADER_HEIGHT_DP : SearchLayout.BAR_HEIGHT_DP + 16);
        leftHeader.setLayoutParams(leftHeaderLp);
        LinearLayout.LayoutParams pill = (LinearLayout.LayoutParams) search.capsule.getLayoutParams();
        pill.leftMargin = sheet ? dp(4) : 0;
        search.capsule.setLayoutParams(pill);
        leftHeaderRule.setVisibility(sheet ? View.VISIBLE : View.GONE);
        rightHeader.setVisibility(sheet ? View.VISIBLE : View.GONE);
        rightHeaderRule.setVisibility(sheet ? View.VISIBLE : View.GONE);

        if (twoPane) {
            rightBackBtn.setVisibility(View.GONE);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rightTitleView.getLayoutParams();
            lp.leftMargin = dp(20);
            rightTitleView.setLayoutParams(lp);
        } else {
            rightBackBtn.setVisibility(View.VISIBLE);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) rightTitleView.getLayoutParams();
            lp.leftMargin = dp(4);
            rightTitleView.setLayoutParams(lp);
        }

        paneDivider.setVisibility(twoPane ? View.VISIBLE : View.GONE);
        updatePaneVisibility();
        applyInsetsToChrome();

        if (!sheet) {
            BarColors.pageStatus(activity, BarColors.surface());
        } else if (!initial) {
            applyTranslucentSystemBars(activity);
        }
    }

    private void configureWindow(boolean sheet) {
        Window window = activity.getWindow();
        if (window == null) return;
        int adjustMask = WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST;
        window.setSoftInputMode(sheet ? (originalSoftInputMode & ~adjustMask)
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING : originalSoftInputMode);
        int surface = resolveWindowSurface();
        window.setBackgroundDrawable(new ColorDrawable(sheet ? Color.TRANSPARENT : surface));
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                activity.setTranslucent(sheet);
            } catch (RuntimeException ignored) {
            }
        }
        if (sheet) {
            applyTranslucentSystemBars(activity);
        } else {
            View decor = window.getDecorView();
            if (decor != null) {
                int vis = decor.getSystemUiVisibility();
                if (hasBaseWrapper) vis &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                else vis |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN; // The standalone toolbar applies its own top inset.
                vis &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR; // Match the full-page base Activity.
                vis |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                decor.setSystemUiVisibility(vis);
            }
            BarColors.pageStatus(activity, BarColors.surface());
        }
    }

    private void configureActivityTransitions(boolean sheet, boolean initial) {
        // install() runs inside SettingActivity.onCreate(), before the first window draw.
        if (Build.VERSION.SDK_INT >= 34) {
            if (sheet) {
                activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0);
                activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0);
            } else if (!initial) {
                activity.clearOverrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN);
                activity.clearOverrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE);
            }
        } else if (sheet && initial) {
            activity.overridePendingTransition(0, 0);
        }
    }

    private int resolveWindowSurface() {
        TypedArray colors = activity.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
        try {
            return colors.getColor(0, BarColors.surface()) | 0xff000000;
        } finally {
            colors.recycle();
        }
    }

    private void updatePaneVisibility() {
        if (mode == MODE_SHEET_TWO_PANE) {
            leftPane.setVisibility(View.VISIBLE);
            paneDivider.setVisibility(View.VISIBLE);
            rightPane.setVisibility(View.VISIBLE);
            rightPane.setTranslationX(0f);
        } else {
            paneDivider.setVisibility(View.GONE);
            if (childShowing) {
                leftPane.setVisibility(View.GONE);
                rightPane.setVisibility(View.VISIBLE);
            } else {
                leftPane.setVisibility(View.VISIBLE);
                rightPane.setVisibility(View.GONE);
            }
            rightPane.setTranslationX(0f);
        }
    }

    private boolean mountChild(Class<?> fragmentClass, String fallbackTitle) {
        if (fragmentClass == null) return false;
        String resolved = host.showChildFragment(CHILD_CONTAINER_ID, fragmentClass);
        childShowing = host.hasChildFragment();
        if (resolved == null) return false;
        if (childShowing) {
            childClass = fragmentClass;
            childTitle = !TextUtils.isEmpty(resolved) ? resolved : fallbackTitle;
            sheetRoot.post(this::scheduleInsetRefresh);
        }
        return childShowing;
    }

    private boolean navigateToChild(Class<?> fragmentClass, String prefTitle) {
        if (destroyed || closing || activity.isFinishing() || fragmentClass == null) return false;
        search.cancelLocation();
        cancelPendingAnimations();
        boolean wasShowingChild = childShowing;
        if (!mountChild(fragmentClass, prefTitle)) return false;

        syncTitles();
        syncSelection();

        if (mode == MODE_SHEET_TWO_PANE) {
            leftPane.setVisibility(View.VISIBLE);
            rightPane.setVisibility(View.VISIBLE);
            rightPane.setTranslationX(0f);
        } else if (mode == MODE_FULL_PAGE && !wasShowingChild) {
            leftPane.setVisibility(View.VISIBLE);
            rightPane.setVisibility(View.VISIBLE);
            float startX = paneHost.getWidth() > 0
                    ? paneHost.getWidth()
                    : activity.getResources().getDisplayMetrics().widthPixels;
            rightPane.setTranslationX(startX);
            rightPane.animate()
                    .translationX(0f)
                    .setDuration(OUTER_SLIDE_IN_MS)
                    .setInterpolator(new DecelerateInterpolator(1.8f))
                    .withEndAction(() -> {
                        if (!destroyed && mode != MODE_SHEET_TWO_PANE && childShowing && !poppingChild) {
                            leftPane.setVisibility(View.GONE);
                        }
                    })
                    .start();
        } else {
            updatePaneVisibility();
        }
        sheetRoot.post(this::scheduleInsetRefresh);
        return true;
    }

    public boolean handleBack() {
        if (destroyed) return false;
        if (closing || activity.isFinishing()) return true;
        search.cancelLocation();
        if ((mode == MODE_SHEET_TWO_PANE || !childShowing) && search.text().length() > 0) {
            search.clear();
            return true;
        }
        if (mode == MODE_SHEET_TWO_PANE) {
            dismiss();
            return true;
        }
        if (poppingChild) return true;
        if (!childShowing) {
            dismiss();
            return true;
        }
        if (mode == MODE_FULL_PAGE) {
            poppingChild = true;
            leftPane.setVisibility(View.VISIBLE);
            rightPane.setVisibility(View.VISIBLE);
            host.applyToolbarTitle(safeTitle(rootTitle, "设置"));
            float endX = paneHost.getWidth() > 0
                    ? paneHost.getWidth()
                    : activity.getResources().getDisplayMetrics().widthPixels;
            rightPane.animate()
                    .translationX(endX)
                    .setDuration(OUTER_SLIDE_OUT_MS)
                    .setInterpolator(new AccelerateInterpolator(1.5f))
                    .withEndAction(() -> {
                        poppingChild = false;
                        if (destroyed) return;
                        childShowing = false;
                        childClass = null;
                        childTitle = null;
                        rightPane.setVisibility(View.GONE);
                        rightPane.setTranslationX(0f);
                        host.clearChildFragment();
                        syncTitles();
                        syncSelection();
                    })
                    .start();
            return true;
        }
        // MODE_SHEET_SINGLE_PANE: return to Xb without destroying Xb.
        if (sheetRoot.dragging) sheetRoot.settleDrag();
        childShowing = false;
        childClass = null;
        childTitle = null;
        rightPane.setVisibility(View.GONE);
        leftPane.setVisibility(View.VISIBLE);
        host.clearChildFragment();
        syncTitles();
        syncSelection();
        return true;
    }

    public void dismiss() {
        if (destroyed || closing || activity.isFinishing()) return;
        search.hideKeyboard();
        search.cancelLocation();
        closing = true;
        if (mode == MODE_FULL_PAGE) {
            finishDismiss();
            return;
        }
        openingOnLayout = false;
        sheetRoot.clearDrag();
        if (sheetCard.isLaidOut()) animateDismiss();
    }

    private void animateDismiss() {
        float endOffset = Math.max(sheetCard.getTranslationY(), sheetCard.getHeight());
        animateSheet(endOffset, SHEET_EXIT_MS, new AccelerateInterpolator(), this::finishDismiss);
    }

    private void finishDismiss() {
        if (destroyed || finishRequested || activity.isFinishing()) return;
        finishRequested = true;
        host.finishHost();
    }

    private void applySheetOffset(float offsetPx) {
        sheetCard.setTranslationY(offsetPx);
        scrimView.setAlpha(dragScrimAlpha(offsetPx, sheetCard.getHeight()));
    }

    private void animateSheet(float endOffsetPx, long duration, Interpolator interpolator, Runnable endAction) {
        cancelSheetAnimation();
        ValueAnimator animation = ValueAnimator.ofFloat(sheetCard.getTranslationY(), endOffsetPx);
        sheetAnimator = animation;
        animation.setDuration(duration);
        animation.setInterpolator(interpolator);
        animation.addUpdateListener(value -> applySheetOffset((Float) value.getAnimatedValue()));
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator ended) {
                if (sheetAnimator != ended) return;
                sheetAnimator = null;
                if (endAction != null) endAction.run();
            }
        });
        animation.start();
    }

    private void cancelSheetAnimation() {
        ValueAnimator animation = sheetAnimator;
        sheetAnimator = null;
        if (animation != null) animation.cancel();
    }

    private void resetSheetMotion() {
        openingOnLayout = false;
        sheetRoot.clearDrag();
        cancelSheetAnimation();
        if (closing) {
            finishDismiss();
            return;
        }
        applySheetOffset(0f);
    }

    public void onFragmentTitle(String title) {
        if (destroyed || TextUtils.isEmpty(title)) return;
        String knownRoot = host.getRootTitle();
        String knownChild = host.getChildTitle();
        boolean fromRoot = title.equals(knownRoot) && !title.equals(knownChild);
        if (fromRoot) {
            rootTitle = title;
            if (mode == MODE_FULL_PAGE && !childShowing) {
                host.applyToolbarTitle(rootTitle);
            }
            return;
        }
        if (childShowing) {
            childTitle = title;
            rightTitleView.setText(childTitle);
            if (mode == MODE_FULL_PAGE && !poppingChild) {
                host.applyToolbarTitle(childTitle);
            }
            if (mode == MODE_SHEET_TWO_PANE) {
                SettingsSelection.select(activity, childTitle);
            }
        }
    }

    public String currentToolbarTitle() {
        if (childShowing && !poppingChild && !TextUtils.isEmpty(childTitle)) return childTitle;
        return safeTitle(rootTitle, "设置");
    }

    private void syncTitles() {
        String rt = safeTitle(rootTitle, safeTitle(host.getRootTitle(), "设置"));
        rootTitle = rt;
        String ct = !TextUtils.isEmpty(childTitle) ? childTitle : host.getChildTitle();
        if (!TextUtils.isEmpty(ct)) childTitle = ct;
        rightTitleView.setText(childTitle != null ? childTitle : "");
        if (mode == MODE_FULL_PAGE) {
            host.applyToolbarTitle(currentToolbarTitle());
        }
    }

    private void syncSelection() {
        if (mode == MODE_SHEET_TWO_PANE && childShowing && !TextUtils.isEmpty(childTitle)) {
            SettingsSelection.select(activity, childTitle);
        } else if (mode != MODE_SHEET_TWO_PANE) {
            activity.getWindow().getDecorView().invalidate();
        }
    }

    @Override
    public void refreshBarPalette() {
        if (destroyed) return;
        int surface = BarColors.surface();
        int fg = BarColors.foreground();
        int secondary = BarColors.secondary();
        boolean dark = !BarColors.light(surface);
        int rule = BarColors.ruleColor(dark);
        int divider = MediaFrame.dividerColor(dark);

        sheetCard.setBackgroundColor(surface);
        rightPane.setBackgroundColor(surface);
        outerToolbarSlot.setBackgroundColor(surface);
        search.refreshBarPalette();
        rightTitleView.setTextColor(fg);
        leftCloseIcon.setInk(fg);
        rightBackIcon.setInk(fg);
        handleBackground.setColor(secondary);
        versionLabel.setTextColor(secondary);
        applyButtonRipple(leftCloseBtn);
        applyButtonRipple(rightBackBtn);
        leftHeaderRule.setBackgroundColor(rule);
        rightHeaderRule.setBackgroundColor(rule);
        paneDivider.setBackgroundColor(divider);

        if (mode == MODE_FULL_PAGE) {
            if (hasBaseWrapper && baseCoordinator != null) baseCoordinator.setBackgroundColor(surface);
            Window window = activity.getWindow();
            if (window != null) window.setBackgroundDrawable(new ColorDrawable(surface));
            BarColors.pageStatus(activity, surface);
        }
    }

    private void applyInsetsToChrome() {
        boolean sheet = mode != MODE_FULL_PAGE;
        if (!hasBaseWrapper && !sheet) {
            outerToolbarSlot.setPadding(0, statusBarInsetPx, 0, 0);
        } else {
            outerToolbarSlot.setPadding(0, 0, 0, 0);
        }
        if (sheet && (paneHost.getPaddingLeft() != 0 || paneHost.getPaddingRight() != 0)) {
            paneHost.setPadding(0, paneHost.getPaddingTop(), 0, paneHost.getPaddingBottom());
        }
        int bottomPad = (sheet || !hasBaseWrapper) ? navBarInsetPx : 0;
        int versionPad = dp(VERSION_PADDING_DP);
        versionLabel.setPadding(0, versionPad, 0, versionPad + (sheet ? bottomPad : 0));
        applyListBottomInset(rootContainer, sheet ? 0 : bottomPad);
        applyListBottomInset(childContainer, bottomPad);
        updateResultInset();
    }

    void showSearchResults(boolean active) {
        rootContainer.setVisibility(active ? View.GONE : View.VISIBLE);
        search.results.setVisibility(active ? View.VISIBLE : View.GONE);
        versionLabel.setVisibility(!active && mode != MODE_FULL_PAGE ? View.VISIBLE : View.GONE);
        if (active) sheetRoot.post(this::updateResultInset);
    }

    private void updateResultInset() {
        if (destroyed || !search.results.isShown()) return;
        View decor = activity.getWindow().getDecorView();
        search.results.getLocationOnScreen(resultPosition);
        int resultBottom = resultPosition[1] + search.results.getHeight();
        decor.getLocationOnScreen(resultPosition);
        int windowBottom = resultPosition[1] + decor.getHeight();
        int inset = Math.max(navBarInsetPx, imeInsetPx);
        if (Build.VERSION.SDK_INT >= 30 && decor.getRootWindowInsets() != null) {
            inset = Math.max(navBarInsetPx, decor.getRootWindowInsets().getInsets(WindowInsets.Type.ime()).bottom);
        }
        int safeBottom = windowBottom - inset;
        if (Build.VERSION.SDK_INT < 30) {
            decor.getWindowVisibleDisplayFrame(visibleWindow);
            if (!visibleWindow.isEmpty()) safeBottom = Math.min(safeBottom, visibleWindow.bottom);
        }
        search.bottomInset(Math.max(0, resultBottom - safeBottom));
    }

    void openSearchResult(SettingsSearch.Entry entry) {
        if (destroyed || closing || activity.isFinishing()) return;
        if (entry.fragment == null) {
            search.clear();
            search.locate(rootContainer, entry.title, null);
            return;
        }
        try {
            Class<?> type = Class.forName(entry.fragment, false, activity.getClassLoader());
            boolean samePage = childShowing && (type == childClass
                    || (childClass == null && entry.pageTitle.equals(host.getChildTitle())));
            View previousChild = !samePage && childContainer.getChildCount() > 0
                    ? childContainer.getChildAt(childContainer.getChildCount() - 1) : null;
            if (!navigateToChild(type, entry.pageTitle)) {
                Log.w("SettingsSearch", "Cannot open settings page " + entry.fragment);
            } else if (!entry.home) {
                search.locate(childContainer, entry.title, previousChild);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w("SettingsSearch", "Cannot open settings page " + entry.fragment, failure);
        }
    }

    private void scheduleInsetRefresh() {
        if (destroyed) return;
        applyInsetsToChrome();
    }

    private void applyListBottomInset(View view, int bottomInsetPx) {
        if (view == null) return;
        if (isScrollableList(view)) {
            Integer baseBottom = baseBottomPaddings.get(view);
            if (baseBottom == null) {
                baseBottom = view.getPaddingBottom();
                baseBottomPaddings.put(view, baseBottom);
            }
            int target = baseBottom + bottomInsetPx;
            if (view.getPaddingBottom() != target) {
                view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), target);
            }
            if (view instanceof ViewGroup && bottomInsetPx > 0) {
                ((ViewGroup) view).setClipToPadding(false);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyListBottomInset(group.getChildAt(i), bottomInsetPx);
            }
        }
    }

    static boolean isScrollableList(View view) {
        return AdaptiveWindow.isClass(view, "androidx.recyclerview.widget.RecyclerView")
                || AdaptiveWindow.isClass(view, "androidx.core.widget.NestedScrollView")
                || view instanceof android.widget.ScrollView
                || view instanceof android.widget.ListView;
    }

    private int readStatusBarInset(WindowInsets insets) {
        if (insets == null) return defaultStatusBarHeightPx(activity);
        int top = 0;
        if (Build.VERSION.SDK_INT >= 30) {
            top = insets.getInsets(WindowInsets.Type.statusBars()).top;
        }
        if (top <= 0) top = insets.getSystemWindowInsetTop();
        return top > 0 ? top : defaultStatusBarHeightPx(activity);
    }

    static int defaultStatusBarHeightPx(Context context) {
        int id = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id != 0 ? context.getResources().getDimensionPixelSize(id) : 0;
    }

    private static String safeTitle(String candidate, String fallback) {
        return TextUtils.isEmpty(candidate) ? fallback : candidate;
    }

    public void onDestroy() {
        destroyed = true;
        sheetRoot.getViewTreeObserver().removeOnGlobalLayoutListener(keyboardLayout);
        search.destroy();
        cancelSheetAnimation();
        sheetRoot.clearDrag();
        if (rightPane != null) rightPane.animate().cancel();
        BarColors.forget(this);
        INSTANCES.remove(activity);
    }

    private int dp(int value) {
        return Math.round(value * density);
    }

    private final class SheetRootLayout extends FrameLayout implements AdaptiveWindow.Listener {
        private final int touchSlop;
        private View dragTarget;
        private VelocityTracker velocityTracker;
        private float downX;
        private float downY;
        private boolean dragging;

        SheetRootLayout(Context context) {
            super(context);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        }

        @Override
        public void onWindowChanged(AdaptiveWindow.Mode ignored, int widthDp, int heightDp, int swDp) {
            updateMode(widthDp, heightDp, swDp);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (closing) return true;
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN && velocityTracker != null) {
                velocityTracker.addMovement(event);
            }
            boolean handled = super.dispatchTouchEvent(event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                    || action == MotionEvent.ACTION_POINTER_DOWN) {
                clearDrag();
            }
            return handled;
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent event) {
            if (mode == MODE_FULL_PAGE) return super.onInterceptTouchEvent(event);
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                clearDrag();
                if (openingOnLayout || sheetAnimator != null) return false;
                downX = event.getX();
                downY = event.getY();
                View hit = findDragTarget(sheetCard, downX - sheetCard.getX(), downY - sheetCard.getY());
                if (hit != null && !hit.canScrollVertically(-1)) {
                    dragTarget = hit;
                    velocityTracker = VelocityTracker.obtain();
                    velocityTracker.addMovement(event);
                }
            } else if (event.getActionMasked() == MotionEvent.ACTION_MOVE && dragTarget != null) {
                float dx = Math.abs(event.getX() - downX);
                float dy = event.getY() - downY;
                if (dy < -touchSlop || (dx > touchSlop && dx >= dy)
                        || dragTarget.canScrollVertically(-1)) {
                    clearDrag();
                } else if (dy > touchSlop) {
                    dragging = true;
                    applySheetOffset(dy);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!dragging) return super.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    applySheetOffset(Math.max(0f, event.getY() - downY));
                    break;
                case MotionEvent.ACTION_UP:
                    float offset = Math.max(0f, event.getY() - downY);
                    applySheetOffset(offset);
                    velocityTracker.computeCurrentVelocity(1000);
                    if (shouldDismissDrag(offset, sheetCard.getHeight(), velocityTracker.getYVelocity(), density)) {
                        dismiss();
                        break;
                    }
                    settleDrag();
                    break;
                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_POINTER_DOWN:
                    settleDrag();
                    break;
            }
            return true;
        }

        private View findDragTarget(View view, float x, float y) {
            if (view.getVisibility() != VISIBLE || x < 0f || y < 0f
                    || x >= view.getWidth() || y >= view.getHeight()) {
                return null;
            }
            // Stop at the outer scroll container, including the NestedScrollView around Weibo style.
            if (view == handleZone || view == leftHeader || view == rightHeader || isScrollableList(view)) {
                return view;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View child = group.getChildAt(i);
                    View hit = findDragTarget(child, x + group.getScrollX() - child.getX(),
                            y + group.getScrollY() - child.getY());
                    if (hit != null) return hit;
                }
            }
            // The empty result has no scrollable child, and counts as a list at its top.
            return view == search.results ? view : null;
        }

        private void settleDrag() {
            clearDrag();
            animateSheet(0f, SHEET_SETTLE_MS, new DecelerateInterpolator(), null);
        }

        private void clearDrag() {
            dragging = false;
            dragTarget = null;
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (oldw > 0 && oldh > 0 && !activity.isFinishing()) resetSheetMotion();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int winW = MeasureSpec.getSize(widthMeasureSpec);
            int winH = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(winW, winH);
            if (mode == MODE_FULL_PAGE) {
                sheetCard.measure(
                        MeasureSpec.makeMeasureSpec(winW, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(winH, MeasureSpec.EXACTLY));
                return;
            }
            scrimView.measure(
                    MeasureSpec.makeMeasureSpec(winW, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(winH, MeasureSpec.EXACTLY));
            int topGap = sheetTopGapPx(winW, winH, statusBarInsetPx, density);
            int cardW = sheetWidthPx(winW, density);
            int cardH = Math.max(0, winH - topGap);
            sheetCard.measure(
                    MeasureSpec.makeMeasureSpec(cardW, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(cardH, MeasureSpec.EXACTLY));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int winW = right - left;
            int winH = bottom - top;
            if (mode == MODE_FULL_PAGE) {
                sheetCard.layout(0, 0, winW, winH);
                return;
            }
            scrimView.layout(0, 0, winW, winH);
            int cardW = sheetCard.getMeasuredWidth();
            int cardH = sheetCard.getMeasuredHeight();
            int cardLeft = Math.max(0, (winW - cardW) / 2);
            int cardTop = Math.max(0, winH - cardH);
            sheetCard.layout(cardLeft, cardTop, cardLeft + cardW, winH);
            if (openingOnLayout && cardH > 0) {
                openingOnLayout = false;
                applySheetOffset(cardH);
                animateSheet(0f, SHEET_ENTER_MS, new DecelerateInterpolator(), null);
            } else if (closing && !finishRequested && sheetAnimator == null && !activity.isFinishing()) {
                applySheetOffset(cardH);
                animateDismiss();
            }
        }
    }

    private final class PaneLayout extends ViewGroup {
        PaneLayout(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            int height = MeasureSpec.getSize(heightMeasureSpec);
            setMeasuredDimension(width, height);
            int availW = Math.max(0, width - getPaddingLeft() - getPaddingRight());
            int availH = Math.max(0, height - getPaddingTop() - getPaddingBottom());
            int hSpec = MeasureSpec.makeMeasureSpec(availH, MeasureSpec.EXACTLY);
            if (mode == MODE_SHEET_TWO_PANE) {
                int leftW = leftPaneWidthPx(availW, density);
                int divW = 1;
                int rightW = Math.max(0, availW - leftW - divW);
                leftPane.measure(MeasureSpec.makeMeasureSpec(leftW, MeasureSpec.EXACTLY), hSpec);
                paneDivider.measure(MeasureSpec.makeMeasureSpec(divW, MeasureSpec.EXACTLY), hSpec);
                rightPane.measure(MeasureSpec.makeMeasureSpec(rightW, MeasureSpec.EXACTLY), hSpec);
            } else {
                int wSpec = MeasureSpec.makeMeasureSpec(availW, MeasureSpec.EXACTLY);
                if (leftPane.getVisibility() != GONE) leftPane.measure(wSpec, hSpec);
                if (rightPane.getVisibility() != GONE) rightPane.measure(wSpec, hSpec);
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int padL = getPaddingLeft();
            int padT = getPaddingTop();
            int availW = Math.max(0, (r - l) - padL - getPaddingRight());
            int availH = Math.max(0, (b - t) - padT - getPaddingBottom());
            if (mode == MODE_SHEET_TWO_PANE) {
                int leftW = leftPane.getMeasuredWidth();
                int divW = paneDivider.getMeasuredWidth();
                leftPane.layout(padL, padT, padL + leftW, padT + availH);
                paneDivider.layout(padL + leftW, padT, padL + leftW + divW, padT + availH);
                rightPane.layout(padL + leftW + divW, padT, padL + availW, padT + availH);
            } else {
                if (leftPane.getVisibility() != GONE) {
                    leftPane.layout(padL, padT, padL + availW, padT + availH);
                }
                if (rightPane.getVisibility() != GONE) {
                    rightPane.layout(padL, padT, padL + availW, padT + availH);
                }
            }
        }
    }

    static final class HeaderIconDrawable extends Drawable {
        static final int CLOSE = 1;
        static final int BACK = 2;
        static final int SEARCH = 3;
        static final int CLEAR = 4;

        private final int kind;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        HeaderIconDrawable(int kind, float density) {
            this.kind = kind;
            this.density = density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(2f * density);
            paint.setColor(BarColors.foreground());
        }

        void setInk(int color) {
            paint.setColor(color);
            invalidateSelf();
        }

        @Override public int getIntrinsicWidth() { return Math.round(24f * density); }
        @Override public int getIntrinsicHeight() { return Math.round(24f * density); }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            if (kind == SEARCH) {
                canvas.drawCircle(cx - 2*density, cy - 2*density, 5.5f*density, paint);
                canvas.drawLine(cx + 2*density, cy + 2*density, cx + 8*density, cy + 8*density, paint);
            } else if (kind == CLOSE || kind == CLEAR) {
                float r = (kind == CLEAR ? 5f : 6.5f) * density;
                canvas.drawLine(cx - r, cy - r, cx + r, cy + r, paint);
                canvas.drawLine(cx + r, cy - r, cx - r, cy + r, paint);
            } else {
                float half = 7.5f * density;
                float arm = 6f * density;
                float leftX = cx - half;
                float rightX = cx + half;
                canvas.drawLine(leftX, cy, rightX, cy, paint);
                canvas.drawLine(leftX, cy, leftX + arm, cy - arm, paint);
                canvas.drawLine(leftX, cy, leftX + arm, cy + arm, paint);
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
