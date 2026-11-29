package com.hengye.share.ui.adaptive;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.LayoutTransition;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.WeakHashMap;

/**
 * R10 Group E (#67): Inner-screen bottom rounded sheets for StatusPublishActivity's four bottom toolbar actions:
 * - Image picker (MatisseActivity, requestCode 0xb)
 * - @ mention picker (AtUserActivity, requestCode 1, including typing '@' in StatusEditText)
 * - # topic picker (HotPageActivity, requestCode 3)
 * - Emoticon picker (in-window bottom sheet overlay hosting EmoticonPicker inside StatusPublishActivity)
 *
 * Outer screens (sw < 600dp) and non-publish callers keep original full-screen / inline behavior untouched.
 */
public final class PublishSheet {
    public static final String EXTRA_FROM_PUBLISH = "fold_publish_sheet";
    public static final String AT_USER_ACTIVITY_CLASS = "com.hengye.share.module.publish.AtUserActivity";
    public static final String HOT_PAGE_ACTIVITY_CLASS = "com.hengye.share.module.hotpage.HotPageActivity";
    public static final String MATISSE_ACTIVITY_CLASS = "com.zhihu.matisse.ui.MatisseActivity";

    public static final int SHEET_MIN_SW_DP = SettingsSheet.SHEET_MIN_SW_DP;
    public static final int SIDE_MARGIN_DP = SettingsSheet.SIDE_MARGIN_DP;
    public static final int MAX_WIDTH_DP = 640;
    public static final int CORNER_RADIUS_DP = SettingsSheet.CORNER_RADIUS_DP;
    public static final int DIM_COLOR = SettingsSheet.DIM_COLOR;
    public static final int MIN_TOP_GAP_DP = SettingsSheet.TOP_GAP_MIN_EXTRA_DP;
    private static final int AT_LANDSCAPE_TOP_GAP_DP = 16;
    private static final int AT_SELECTED_AVATARS_ID = 0x7f0a0536; // a9e
    public static final float ACTIVITY_HEIGHT_RATIO = 0.75f;
    public static final int IME_MIN_VISIBLE_DP = 280;
    public static final int EMOTICON_HEIGHT_DP = 380;

    private static final long KEYBOARD_RESTORE_DELAY_MS = 80L;

    private static final WeakHashMap<Activity, ActivitySheet> ACTIVITY_SHEETS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, View.OnLayoutChangeListener> ACTIVITY_SHEET_LAYOUT_LISTENERS =
            new WeakHashMap<>();
    private static final WeakHashMap<Activity, EmoticonSheet> EMOTICON_SHEETS = new WeakHashMap<>();

    private PublishSheet() {}

    // --- Pure geometry & gating rules (unit-tested in scripts/FoldWindowChecks.java) ---

    public static boolean shouldUseSheet(int swDp, boolean fromPublish) {
        return fromPublish && AdaptiveWindow.useRail(swDp);
    }

    public static boolean isPickerTargetClass(String className) {
        return AT_USER_ACTIVITY_CLASS.equals(className)
                || HOT_PAGE_ACTIVITY_CLASS.equals(className)
                || MATISSE_ACTIVITY_CLASS.equals(className);
    }

    private static boolean isPickerTargetClass(Class<?> type) {
        return AdaptiveWindow.isClassName(type, AT_USER_ACTIVITY_CLASS)
                || AdaptiveWindow.isClassName(type, HOT_PAGE_ACTIVITY_CLASS)
                || AdaptiveWindow.isClassName(type, MATISSE_ACTIVITY_CLASS);
    }

    public static boolean shouldInstallActivitySheetOnCallback(boolean hasSheet, boolean pickerTarget,
            boolean finishing, boolean destroyed, int swDp, boolean fromPublish) {
        return !hasSheet && pickerTarget && !finishing && !destroyed && shouldUseSheet(swDp, fromPublish);
    }

    public static boolean shouldSkipListBottomInset(boolean isAtUser, int viewId) {
        return isAtUser && viewId == AT_SELECTED_AVATARS_ID;
    }

    public static int sheetWidthPx(int windowWidthPx, float density) {
        return Math.min(widthWithSideMarginsPx(windowWidthPx, density), Math.round(MAX_WIDTH_DP * density));
    }

    private static int widthWithSideMarginsPx(int windowWidthPx, float density) {
        return Math.max(0, windowWidthPx - 2 * Math.round(SIDE_MARGIN_DP * density));
    }

    public static int sheetSideMarginPx(int windowWidthPx, float density) {
        if (windowWidthPx <= 0) return 0;
        int width = sheetWidthPx(windowWidthPx, density);
        int minSide = Math.round(SIDE_MARGIN_DP * density);
        return Math.max(minSide, (windowWidthPx - width) / 2);
    }

    public static int activitySheetHeightPx(int windowHeightPx, int statusBarInsetPx, int imeInsetPx, float density) {
        if (windowHeightPx <= 0) return 0;
        int minTop = Math.max(0, statusBarInsetPx) + Math.round(MIN_TOP_GAP_DP * density);
        int maxHeight = Math.max(0, windowHeightPx - minTop);
        int baseHeight = Math.round(windowHeightPx * ACTIVITY_HEIGHT_RATIO);
        int desired = baseHeight;
        if (imeInsetPx > 0) {
            desired = Math.max(baseHeight, imeInsetPx + Math.round(IME_MIN_VISIBLE_DP * density));
        }
        return Math.min(desired, maxHeight);
    }

    public static boolean useExpandedAtSheet(boolean sheetMode, boolean isAtUser, int widthPx, int heightPx) {
        return sheetMode && isAtUser && widthPx > heightPx;
    }

    public static int pickerWidthPx(int widthPx, int heightPx, float density, boolean sheetMode, boolean isAtUser) {
        if (!sheetMode) return widthPx;
        return useExpandedAtSheet(sheetMode, isAtUser, widthPx, heightPx)
                ? widthWithSideMarginsPx(widthPx, density) : sheetWidthPx(widthPx, density);
    }

    public static int pickerHeightPx(int widthPx, int heightPx, int statusBarInsetPx, int imeInsetPx,
            float density, boolean sheetMode, boolean isAtUser) {
        if (!sheetMode) return heightPx;
        if (useExpandedAtSheet(sheetMode, isAtUser, widthPx, heightPx)) {
            return Math.max(0, heightPx - Math.max(0, statusBarInsetPx) - Math.round(AT_LANDSCAPE_TOP_GAP_DP * density));
        }
        return activitySheetHeightPx(heightPx, statusBarInsetPx, imeInsetPx, density);
    }

    public static int emoticonSheetHeightPx(int windowHeightPx, int statusBarInsetPx, int navBarInsetPx, float density) {
        if (windowHeightPx <= 0) return 0;
        int minTop = Math.max(0, statusBarInsetPx) + Math.round(MIN_TOP_GAP_DP * density);
        int maxHeight = Math.max(0, windowHeightPx - minTop);
        int desired = Math.round(EMOTICON_HEIGHT_DP * density) + Math.max(0, navBarInsetPx);
        return Math.min(desired, maxHeight);
    }

    // --- Publish-side Intent tagging & transition hooks ---

    public static Intent tagPickerIntent(Activity host, Intent intent) {
        if (intent == null || !isPickerTargetIntent(intent)) return intent;
        intent.putExtra(EXTRA_FROM_PUBLISH, true);
        if (host != null) SettingsSheet.rememberUnderlyingWindow(host);
        return intent;
    }

    public static void tagPickerIntent(Activity host, Intent intent, int requestCode) {
        PublishFold.onStartActivityForResult(host, requestCode);
        tagPickerIntent(host, intent);
    }

    public static Intent createHotPageIntent(Activity host) {
        Intent intent = new Intent();
        if (host != null) intent.setClassName(host, HOT_PAGE_ACTIVITY_CLASS);
        return tagPickerIntent(host, intent);
    }

    public static boolean willOpenAsSheet(Activity host, Intent intent) {
        return host != null && isPickerTargetIntent(intent) && hasPublishExtra(intent) && isInnerScreen(host);
    }

    public static void suppressLegacyOpenTransition(Activity host, Intent intent) {
        if (Build.VERSION.SDK_INT < 34 && willOpenAsSheet(host, intent)) {
            host.overridePendingTransition(0, 0);
        }
    }

    public static boolean hasPublishExtra(Intent intent) {
        if (intent == null) return false;
        try {
            return intent.getBooleanExtra(EXTRA_FROM_PUBLISH, false);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isPickerTargetIntent(Intent intent) {
        if (intent == null) return false;
        ComponentName component = intent.getComponent();
        return component != null && isPickerTargetClass(component.getClassName());
    }

    private static boolean isInnerScreen(Activity activity) {
        if (activity == null) return false;
        int[] size = SettingsSheet.measureWindowDp(activity);
        return AdaptiveWindow.useRail(size[2]);
    }

    // --- Activity Sheet hooks (AtUserActivity, HotPageActivity, MatisseActivity) ---

    public static boolean shouldUseActivitySheet(Activity activity) {
        if (activity == null) return false;
        ActivitySheet existing = ACTIVITY_SHEETS.get(activity);
        if (existing != null && existing.modeResolved) return existing.sheetMode;
        if (!isPickerTargetClass(activity.getClass().getName())) return false;
        int[] size = SettingsSheet.measureWindowDp(activity);
        return shouldUseSheet(size[2], hasPublishExtra(activity.getIntent()));
    }

    public static boolean isSheetActive(Activity activity) {
        if (activity == null) return false;
        ActivitySheet sheet = ACTIVITY_SHEETS.get(activity);
        if (sheet != null && sheet.modeResolved) return sheet.sheetMode;
        if (isPickerTargetClass(activity.getClass().getName())) return shouldUseActivitySheet(activity);
        return false;
    }

    public static boolean applyActivityStatusBar(Activity activity) {
        if (!shouldUseActivitySheet(activity)) return false;
        SettingsSheet.applyTranslucentSystemBars(activity);
        return true;
    }

    public static void installActivity(Activity activity) {
        if (activity == null) return;
        if (!shouldUseActivitySheet(activity)) {
            restoreOpaqueActivity(activity);
            if (isPickerTargetClass(activity.getClass()) && hasPublishExtra(activity.getIntent())) {
                watchActivitySheetLayout(activity);
            }
            return;
        }
        ActivitySheet existing = ACTIVITY_SHEETS.get(activity);
        if (existing != null) return;
        ActivitySheet sheet = new ActivitySheet(activity);
        ACTIVITY_SHEETS.put(activity, sheet);
        if (sheet.init(true)) removeActivitySheetLayoutListener(activity);
    }

    private static void watchActivitySheetLayout(Activity activity) {
        if (ACTIVITY_SHEETS.containsKey(activity) || ACTIVITY_SHEET_LAYOUT_LISTENERS.containsKey(activity)
                || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        View decor = window.getDecorView();
        WeakReference<Activity> activityRef = new WeakReference<>(activity);
        View.OnLayoutChangeListener listener = (view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left == oldRight - oldLeft && bottom - top == oldBottom - oldTop) return;
            view.postOnAnimation(() -> {
                Activity target = activityRef.get();
                if (target != null && ACTIVITY_SHEET_LAYOUT_LISTENERS.containsKey(target)) {
                    installActivitySheetOnCallback(target, "layout");
                }
            });
        };
        ACTIVITY_SHEET_LAYOUT_LISTENERS.put(activity, listener);
        decor.addOnLayoutChangeListener(listener);
    }

    private static void removeActivitySheetLayoutListener(Activity activity) {
        View.OnLayoutChangeListener listener = ACTIVITY_SHEET_LAYOUT_LISTENERS.remove(activity);
        if (listener == null) return;
        Window window = activity.getWindow();
        View decor = window != null ? window.peekDecorView() : null;
        if (decor != null) decor.removeOnLayoutChangeListener(listener);
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        ActivitySheet sheet = ACTIVITY_SHEETS.get(activity);
        if (sheet != null) sheet.onResume();
        else installActivitySheetOnCallback(activity, "resume");
    }

    public static void onActivityConfigChanged(Activity activity) {
        if (activity == null) return;
        ActivitySheet sheet = ACTIVITY_SHEETS.get(activity);
        if (sheet != null) sheet.onConfigurationChanged();
        else installActivitySheetOnCallback(activity, "cfg");
    }

    private static void installActivitySheetOnCallback(Activity activity, String source) {
        boolean hasSheet = ACTIVITY_SHEETS.containsKey(activity);
        boolean pickerTarget = isPickerTargetClass(activity.getClass());
        boolean fromPublish = hasPublishExtra(activity.getIntent());
        int swDp = SettingsSheet.measureWindowDp(activity)[2];
        if (!shouldInstallActivitySheetOnCallback(hasSheet, pickerTarget,
                activity.isFinishing(), activity.isDestroyed(), swDp, fromPublish)) return;

        ActivitySheet sheet = new ActivitySheet(activity);
        ACTIVITY_SHEETS.put(activity, sheet);
        if (sheet.init(false)) {
            removeActivitySheetLayoutListener(activity);
            Log.i("ShareFold", "publish_sheet_install activity=" + activity.getClass().getName()
                    + " sw=" + swDp + " fromPublish=" + fromPublish + " hasSheet=" + hasSheet
                    + " src=" + source);
        }
    }

    public static void onActivityDestroy(Activity activity) {
        if (activity == null) return;
        removeActivitySheetLayoutListener(activity);
        ActivitySheet sheet = ACTIVITY_SHEETS.get(activity);
        if (sheet != null) sheet.onDestroy();
    }

    public static boolean handleActivityBack(Activity activity) {
        ActivitySheet sheet = activity == null ? null : ACTIVITY_SHEETS.get(activity);
        if (sheet == null || !sheet.sheetMode) return false;
        if (sheet.closing || sheet.finishBypass) return true;
        if (MATISSE_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
            activity.setResult(Activity.RESULT_CANCELED);
        }
        sheet.dismiss();
        return true;
    }

    public static Object handleProxyObjectMethod(Object proxy, Method method, Object[] args) {
        String name = method.getName();
        if ("equals".equals(name)) {
            return args != null && args.length == 1 && proxy == args[0];
        }
        if ("hashCode".equals(name)) {
            return System.identityHashCode(proxy);
        }
        if ("toString".equals(name)) {
            return "PublishSheet$EmoticonBackProxy";
        }
        return null;
    }

    public static boolean interceptFinish(Activity activity) {
        ActivitySheet sheet = activity == null ? null : ACTIVITY_SHEETS.get(activity);
        if (sheet == null || !sheet.sheetMode || sheet.finishBypass || sheet.destroyed) return false;
        sheet.dismiss();
        return true;
    }

    public static void afterSuperFinish(Activity activity) {
        if (Build.VERSION.SDK_INT < 34 && isSheetActive(activity)) {
            activity.overridePendingTransition(0, 0);
        }
    }

    public static boolean interceptCloseTransition(Activity activity) {
        if (!isSheetActive(activity)) return false;
        if (Build.VERSION.SDK_INT < 34) {
            activity.overridePendingTransition(0, 0);
        }
        return true;
    }

    private static void restoreOpaqueActivity(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                activity.setTranslucent(false);
            } catch (RuntimeException ignored) {
            }
        }
        Window window = activity.getWindow();
        if (window == null) return;
        Drawable bg = window.getDecorView() != null ? window.getDecorView().getBackground() : null;
        if (bg == null || (bg instanceof ColorDrawable && ((ColorDrawable) bg).getColor() == Color.TRANSPARENT)) {
            window.setBackgroundDrawable(new ColorDrawable(resolveWindowSurface(activity)));
        }
    }

    private static int resolveWindowSurface(Activity activity) {
        TypedArray colors = activity.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
        try {
            return colors.getColor(0, BarColors.surface()) | 0xff000000;
        } finally {
            colors.recycle();
        }
    }

    private static int readStatusBarInset(Context context, WindowInsets insets) {
        if (insets == null) return SettingsSheet.defaultStatusBarHeightPx(context);
        int top = 0;
        if (Build.VERSION.SDK_INT >= 30) {
            top = insets.getInsets(WindowInsets.Type.statusBars()).top;
        }
        if (top <= 0) top = insets.getSystemWindowInsetTop();
        return top > 0 ? top : SettingsSheet.defaultStatusBarHeightPx(context);
    }

    private static int readImeInset(View decor, WindowInsets insets, Rect scratch) {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets source = insets != null ? insets : (decor != null ? decor.getRootWindowInsets() : null);
            if (source != null) return Math.max(0, source.getInsets(WindowInsets.Type.ime()).bottom);
        }
        if (decor != null) {
            decor.getWindowVisibleDisplayFrame(scratch);
            int diff = decor.getHeight() - scratch.bottom;
            if (diff > Math.round(100 * decor.getResources().getDisplayMetrics().density)) {
                return diff;
            }
        }
        return 0;
    }

    private static int resId(Activity activity, String name) {
        return activity == null ? 0 : activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    private static void hideSoftInput(Activity activity) {
        if (activity == null) return;
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) return;
        View focus = activity.getCurrentFocus();
        if (focus == null && activity.getWindow() != null) focus = activity.getWindow().getDecorView();
        if (focus != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    // --- Emoticon Sheet hooks (StatusPublishActivity) ---

    public enum EmoticonAction {
        OPEN_SHEET, CLOSE_SHEET, OPEN_INLINE, CLOSE_INLINE
    }

    public static EmoticonAction emoticonAction(boolean innerScreen, boolean quick,
            boolean inlineVisible, boolean sheetOpen) {
        if (sheetOpen) return EmoticonAction.CLOSE_SHEET;
        if (inlineVisible) return EmoticonAction.CLOSE_INLINE;
        if (quick || !innerScreen) return EmoticonAction.OPEN_INLINE;
        return EmoticonAction.OPEN_SHEET;
    }

    static boolean isInlineEmoticonVisible(View picker) {
        return picker != null && picker.getVisibility() == View.VISIBLE
                && !(picker.getParent() instanceof EmoticonSheet.PickerHostFrame);
    }

    public static boolean toggleEmoticon(Activity activity, View picker, EditText editText, boolean quick) {
        boolean innerScreen = isInnerScreen(activity);
        boolean inlineVisible = isInlineEmoticonVisible(picker);
        EmoticonSheet existing = EMOTICON_SHEETS.get(activity);
        EmoticonAction action = emoticonAction(innerScreen, quick, inlineVisible,
                existing != null && existing.isOpen());
        boolean valid = activity != null && picker != null && editText != null;
        Log.i(PublishFold.LOG_TAG, "toggleEmoticon quick=" + quick + " inner=" + innerScreen
                + " inlineVisible=" + inlineVisible + " action=" + (valid ? action : "ORIGINAL"));
        if (!valid) return false;
        if (action == EmoticonAction.CLOSE_SHEET) {
            existing.dismiss(true);
            return true;
        }
        if (action != EmoticonAction.OPEN_SHEET) return false;
        if (existing == null) {
            existing = new EmoticonSheet(activity);
            EMOTICON_SHEETS.put(activity, existing);
        }
        existing.open(picker, editText);
        return true;
    }

    public static boolean dismissEmoticonIfOpen(Activity activity) {
        EmoticonSheet sheet = activity == null ? null : EMOTICON_SHEETS.get(activity);
        if (sheet == null || !sheet.isOpen()) return false;
        sheet.dismiss(true);
        return true;
    }

    public static boolean handleEmoticonBack(Activity activity) {
        return dismissEmoticonIfOpen(activity);
    }

    public static void onPublishConfigChanged(Activity activity) {
        if (activity == null) return;
        PublishFold.onPublishConfigChanged(activity);
    }

    public static void onPublishDestroy(Activity activity) {
        EmoticonSheet sheet = activity == null ? null : EMOTICON_SHEETS.remove(activity);
        if (sheet != null) sheet.onDestroy();
        PublishFold.onPublishDestroy(activity);
    }

    static void dismissEmoticonForScreenSwitch(Activity activity) {
        EmoticonSheet sheet = activity == null ? null : EMOTICON_SHEETS.get(activity);
        if (sheet != null && sheet.isOpen()) {
            sheet.dismissImmediate(false);
        }
    }

    static void relayoutEmoticonSheetIfOpen(Activity activity) {
        EmoticonSheet sheet = activity == null ? null : EMOTICON_SHEETS.get(activity);
        if (sheet != null && sheet.isOpen()) {
            sheet.requestRelayout();
        }
    }

    static void cancelPendingEmoticonKeyboard(Activity activity) {
        EmoticonSheet sheet = activity == null ? null : EMOTICON_SHEETS.get(activity);
        if (sheet != null) {
            sheet.cancelPendingKeyboardRestore();
        }
    }

    // --- Activity Sheet implementation (AtUserActivity / HotPageActivity / MatisseActivity) ---

    private static final class ActivitySheet implements BarColors.Target {
        private final Activity activity;
        private final boolean isMatisse;
        private final boolean isHotPage;
        private final boolean isAtUser;
        private final float density;
        private final int originalSoftInputMode;
        private final int originalStatusBarColor;
        private final WeakHashMap<View, Integer> baseBottomPaddings = new WeakHashMap<>();
        private final Rect visibleWindow = new Rect();

        private ActivitySheetRoot sheetRoot;
        private View scrimView;
        private LinearLayout sheetCard;
        private FrameLayout handleZone;
        private GradientDrawable handleBackground;
        private View wrappedRoot;
        private View baseCoordinator;
        private View baseLinear;
        private View matisseToolbar;
        private View matisseBottomBar;
        private int matisseBottomBasePad;
        private boolean hasMatisseBottomPad;

        private boolean sheetMode = true;
        private boolean modeResolved;
        private boolean destroyed;
        private boolean openingOnLayout;
        private boolean closing;
        private boolean finishBypass;
        private ValueAnimator sheetAnimator;
        private int statusBarInsetPx;
        private int navBarInsetPx;
        private int imeInsetPx;

        private final ViewTreeObserver.OnGlobalLayoutListener keyboardLayout = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                if (destroyed || !sheetMode || sheetRoot == null) return;
                View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                int ime = readImeInset(decor, null, visibleWindow);
                if (ime != imeInsetPx) {
                    imeInsetPx = ime;
                    applyInsets();
                    sheetRoot.requestLayout();
                } else if (!isMatisse && Math.max(navBarInsetPx, imeInsetPx) > 0) {
                    applyInsets();
                }
            }
        };

        ActivitySheet(Activity activity) {
            this.activity = activity;
            this.isMatisse = AdaptiveWindow.isClassName(activity.getClass(), MATISSE_ACTIVITY_CLASS);
            this.isHotPage = AdaptiveWindow.isClassName(activity.getClass(), HOT_PAGE_ACTIVITY_CLASS);
            this.isAtUser = AdaptiveWindow.isClassName(activity.getClass(), AT_USER_ACTIVITY_CLASS);
            this.density = Math.max(1f, activity.getResources().getDisplayMetrics().density);
            Window window = activity.getWindow();
            this.originalSoftInputMode = window != null
                    ? window.getAttributes().softInputMode
                    : WindowManager.LayoutParams.SOFT_INPUT_STATE_UNSPECIFIED;
            this.originalStatusBarColor = window != null ? window.getStatusBarColor() : BarColors.surface();
            this.statusBarInsetPx = SettingsSheet.defaultStatusBarHeightPx(activity);
            this.navBarInsetPx = dp(SettingsSheet.NAV_FALLBACK_DP);
        }

        boolean init(boolean animateOpening) {
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null || content.getChildCount() == 0) {
                ACTIVITY_SHEETS.remove(activity);
                return false;
            }
            wrappedRoot = content.getChildAt(0);
            if (!animateOpening && isMatisse) GlassMenuPopup.dismissAlbumPopup(activity);
            View focusedView = animateOpening ? null : wrappedRoot.findFocus();
            content.removeView(wrappedRoot);

            locateWrappedViews();
            buildSheetTree();

            content.addView(sheetRoot, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            int[] size = SettingsSheet.measureWindowDp(activity);
            sheetMode = shouldUseSheet(size[2], true);
            modeResolved = true;

            applyModeVisuals(animateOpening);
            refreshBarPalette();
            if (!isMatisse) BarColors.watch(this);

            sheetRoot.getViewTreeObserver().addOnGlobalLayoutListener(keyboardLayout);

            if (focusedView != null) focusedView.requestFocus();
            if (sheetMode && animateOpening) {
                openingOnLayout = true;
                scrimView.setAlpha(0f);
            }
            sheetRoot.requestApplyInsets();
            return true;
        }

        private void locateWrappedViews() {
            if (wrappedRoot == null) return;
            if (isMatisse) {
                int toolbarId = resId(activity, "agr");
                int bottomId = resId(activity, "ey");
                matisseToolbar = toolbarId != 0 ? wrappedRoot.findViewById(toolbarId) : null;
                matisseBottomBar = bottomId != 0 ? wrappedRoot.findViewById(bottomId) : null;
                if (matisseBottomBar != null) {
                    matisseBottomBasePad = matisseBottomBar.getPaddingBottom();
                    hasMatisseBottomPad = true;
                }
            } else {
                int coordId = resId(activity, "a_r");
                int linearId = resId(activity, "za");
                baseCoordinator = coordId != 0 ? wrappedRoot.findViewById(coordId) : null;
                if (baseCoordinator == null && wrappedRoot.getId() == coordId) baseCoordinator = wrappedRoot;
                baseLinear = linearId != 0 ? wrappedRoot.findViewById(linearId) : null;
            }
        }

        private void buildSheetTree() {
            sheetRoot = new ActivitySheetRoot(activity);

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
                    if (!sheetMode) {
                        outline.setRect(0, 0, w, h);
                    } else {
                        int r = dp(CORNER_RADIUS_DP);
                        outline.setRoundRect(0, 0, w, h + r, r);
                    }
                }
            });
            sheetRoot.addView(sheetCard, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            handleZone = new FrameLayout(activity);
            handleBackground = new GradientDrawable();
            handleBackground.setCornerRadius(dp(SettingsSheet.HANDLE_HEIGHT_DP) / 2f);
            View handle = new View(activity);
            handle.setBackground(handleBackground);
            handleZone.addView(handle, new FrameLayout.LayoutParams(
                    dp(SettingsSheet.HANDLE_WIDTH_DP), dp(SettingsSheet.HANDLE_HEIGHT_DP), Gravity.CENTER));
            sheetCard.addView(handleZone, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(SettingsSheet.HANDLE_ZONE_DP)));

            FrameLayout contentHost = new FrameLayout(activity);
            contentHost.addView(wrappedRoot, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            contentHost.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override public void onChildViewAdded(View parent, View child) {
                    if (!destroyed) sheetRoot.post(ActivitySheet.this::applyInsets);
                }
                @Override public void onChildViewRemoved(View parent, View child) {}
            });
            sheetCard.addView(contentHost, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            sheetRoot.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = readStatusBarInset(activity, insets);
                int bottom = AdaptiveWindow.bottomInset(insets, dp(SettingsSheet.NAV_FALLBACK_DP));
                int ime = readImeInset(activity.getWindow() != null ? activity.getWindow().getDecorView() : null,
                        insets, visibleWindow);
                boolean changed = top != statusBarInsetPx || bottom != navBarInsetPx || ime != imeInsetPx;
                statusBarInsetPx = top;
                navBarInsetPx = bottom;
                imeInsetPx = ime;
                applyInsets();
                if (changed) sheetRoot.requestLayout();
                if (!sheetMode) return insets;
                return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : insets.consumeSystemWindowInsets();
            });
        }

        void onResume() {
            if (destroyed) return;
            if (sheetMode) {
                configureWindow(true);
                refreshBarPalette();
                sheetRoot.post(this::applyInsets);
            }
        }

        void onConfigurationChanged() {
            if (destroyed || activity.isFinishing()) return;
            int[] size = SettingsSheet.measureWindowDp(activity);
            updateMode(size[2]);
        }

        private void updateMode(int swDp) {
            if (destroyed || activity.isFinishing() || swDp <= 0) return;
            boolean next = shouldUseSheet(swDp, true);
            if (next == sheetMode && modeResolved) {
                sheetRoot.requestLayout();
                return;
            }
            resetSheetMotion();
            if (closing) return;
            if (isMatisse) GlassMenuPopup.dismissAlbumPopup(activity);
            hideSoftInput(activity);
            sheetMode = next;
            modeResolved = true;
            applyModeVisuals(false);
            refreshBarPalette();
            sheetRoot.requestLayout();
            sheetRoot.post(this::applyInsets);
        }

        private void applyModeVisuals(boolean initial) {
            configureWindow(sheetMode);
            configureTransitions(sheetMode, initial);

            if (!isMatisse) {
                if (baseCoordinator != null) {
                    baseCoordinator.setFitsSystemWindows(!sheetMode);
                    if (sheetMode) {
                        baseCoordinator.setPadding(0, 0, 0, 0);
                    }
                }
                if (baseLinear != null) {
                    baseLinear.setFitsSystemWindows(!sheetMode);
                    if (sheetMode) {
                        baseLinear.setPadding(0, 0, 0, 0);
                    }
                }
                View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                if (decor != null) decor.requestApplyInsets();
            }

            scrimView.setVisibility(sheetMode ? View.VISIBLE : View.GONE);
            handleZone.setVisibility(sheetMode ? View.VISIBLE : View.GONE);
            sheetCard.setClipToOutline(sheetMode);
            sheetCard.invalidateOutline();
            applyInsets();
        }

        private void configureWindow(boolean sheet) {
            Window window = activity.getWindow();
            if (window == null) return;
            int adjustMask = WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST;
            window.setSoftInputMode(sheet
                    ? (originalSoftInputMode & ~adjustMask) | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
                    : originalSoftInputMode);
            int surface = isMatisse ? resolveWindowSurface(activity) : BarColors.surface();
            window.setBackgroundDrawable(new ColorDrawable(sheet ? Color.TRANSPARENT : surface));
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    activity.setTranslucent(sheet);
                } catch (RuntimeException ignored) {
                }
            }
            if (sheet) {
                SettingsSheet.applyTranslucentSystemBars(activity);
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int vis = decor.getSystemUiVisibility();
                    vis &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                    vis &= ~View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                    decor.setSystemUiVisibility(vis);
                }
                if (isMatisse) {
                    window.setStatusBarColor(originalStatusBarColor);
                } else {
                    BarColors.pageStatus(activity, BarColors.surface());
                }
            }
        }

        private void configureTransitions(boolean sheet, boolean initial) {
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

        @Override
        public void refreshBarPalette() {
            if (destroyed || sheetCard == null) return;
            if (isMatisse) {
                int cardSurface = resolveWindowSurface(activity);
                int handleBg = cardSurface;
                if (matisseToolbar != null && matisseToolbar.getBackground() instanceof ColorDrawable) {
                    handleBg = ((ColorDrawable) matisseToolbar.getBackground()).getColor() | 0xff000000;
                }
                sheetCard.setBackgroundColor(cardSurface);
                handleZone.setBackgroundColor(handleBg);
                handleBackground.setColor(BarColors.light(handleBg) ? 0x4d000000 : 0x59ffffff);
                return;
            }
            int surface = BarColors.surface();
            int topBg = resolveTopChromeColor(surface);
            sheetCard.setBackgroundColor(surface);
            handleZone.setBackgroundColor(topBg);
            handleBackground.setColor(BarColors.light(topBg) ? 0x4d000000 : 0x59ffffff);
            if (!sheetMode) {
                Window window = activity.getWindow();
                if (window != null) window.setBackgroundDrawable(new ColorDrawable(surface));
                BarColors.pageStatus(activity, surface);
            }
        }

        private int resolveTopChromeColor(int fallback) {
            if (isHotPage) {
                int containerId = resId(activity, "aad");
                View searchContainer = containerId != 0 && wrappedRoot != null ? wrappedRoot.findViewById(containerId) : null;
                if (searchContainer != null && searchContainer.getBackground() instanceof ColorDrawable) {
                    return ((ColorDrawable) searchContainer.getBackground()).getColor() | 0xff000000;
                }
                return fallback;
            }
            int toolbarId = resId(activity, "agr");
            View toolbar = toolbarId != 0 && wrappedRoot != null ? wrappedRoot.findViewById(toolbarId) : null;
            if (toolbar != null && toolbar.getBackground() instanceof ColorDrawable) {
                int c = ((ColorDrawable) toolbar.getBackground()).getColor();
                if ((c >>> 24) >= 0x80) return c | 0xff000000;
            }
            return fallback;
        }

        private void applyInsets() {
            if (destroyed || wrappedRoot == null) return;
            if (isMatisse) {
                if (matisseBottomBar != null && hasMatisseBottomPad) {
                    int target = matisseBottomBasePad + (sheetMode ? navBarInsetPx : 0);
                    if (matisseBottomBar.getPaddingBottom() != target) {
                        matisseBottomBar.setPadding(
                                matisseBottomBar.getPaddingLeft(),
                                matisseBottomBar.getPaddingTop(),
                                matisseBottomBar.getPaddingRight(),
                                target);
                    }
                }
                return;
            }
            int bottomInset = sheetMode ? Math.max(navBarInsetPx, imeInsetPx) : 0;
            applyListBottomInset(wrappedRoot, bottomInset);
        }

        private void applyListBottomInset(View view, int bottomInsetPx) {
            if (view == null) return;
            if (SettingsSheet.isScrollableList(view)) {
                boolean skip = shouldSkipListBottomInset(isAtUser, view.getId());
                Integer baseBottom = baseBottomPaddings.get(view);
                if (baseBottom == null) {
                    if (skip) return;
                    baseBottom = view.getPaddingBottom();
                    baseBottomPaddings.put(view, baseBottom);
                }
                int target = baseBottom + (skip ? 0 : bottomInsetPx);
                if (view.getPaddingBottom() != target) {
                    view.setPadding(view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(), target);
                }
                if (!skip && view instanceof ViewGroup && bottomInsetPx > 0
                        && ((ViewGroup) view).getClipToPadding()) {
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

        void dismiss() {
            if (destroyed || closing) return;
            hideSoftInput(activity);
            closing = true;
            if (!sheetMode) {
                finishDismiss();
                return;
            }
            openingOnLayout = false;
            sheetRoot.clearDrag();
            if (sheetCard != null && sheetCard.isLaidOut() && sheetCard.getHeight() > 0 && sheetRoot.isAttachedToWindow()) {
                float endOffset = Math.max(sheetCard.getTranslationY(), sheetCard.getHeight());
                animateSheet(endOffset, SettingsSheet.SHEET_EXIT_MS, new AccelerateInterpolator(), this::finishDismiss);
            } else {
                finishDismiss();
            }
        }

        private void finishDismiss() {
            if (destroyed || finishBypass) return;
            finishBypass = true;
            activity.finish();
        }

        private void applySheetOffset(float offsetPx) {
            sheetCard.setTranslationY(offsetPx);
            scrimView.setAlpha(SettingsSheet.dragScrimAlpha(offsetPx, sheetCard.getHeight()));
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
            if (sheetRoot != null) sheetRoot.clearDrag();
            cancelSheetAnimation();
            if (closing) {
                finishDismiss();
                return;
            }
            if (sheetCard != null && scrimView != null) applySheetOffset(0f);
        }

        void onDestroy() {
            destroyed = true;
            if (sheetRoot != null) {
                sheetRoot.getViewTreeObserver().removeOnGlobalLayoutListener(keyboardLayout);
                sheetRoot.clearDrag();
            }
            cancelSheetAnimation();
            if (!isMatisse) BarColors.forget(this);
            ACTIVITY_SHEETS.remove(activity);
        }

        private int dp(int value) {
            return Math.round(value * density);
        }

        private boolean isHeaderDragTarget(View view) {
            if (view == handleZone) return true;
            if (isMatisse && view == matisseToolbar) return true;
            if (!isMatisse && AdaptiveWindow.isClass(view, "com.hengye.appbase.ui.widget.common.CommonToolBar")) return true;
            if (isHotPage && view.getId() != View.NO_ID && view.getId() == resId(activity, "aad")) return true;
            return false;
        }

        private final class ActivitySheetRoot extends FrameLayout implements AdaptiveWindow.Listener {
            private final int touchSlop;
            private View dragTarget;
            private VelocityTracker velocityTracker;
            private float downX;
            private float downY;
            private boolean dragging;

            ActivitySheetRoot(Context context) {
                super(context);
                touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            }

            @Override
            public void onWindowChanged(AdaptiveWindow.Mode ignored, int widthDp, int heightDp, int swDp) {
                updateMode(swDp);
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
                if (!sheetMode) return super.onInterceptTouchEvent(event);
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
                        if (SettingsSheet.shouldDismissDrag(offset, sheetCard.getHeight(), velocityTracker.getYVelocity(), density)) {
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
                if (isHeaderDragTarget(view) || SettingsSheet.isScrollableList(view)) {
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
                return null;
            }

            void settleDrag() {
                clearDrag();
                if (!closing && sheetMode) {
                    animateSheet(0f, SettingsSheet.SHEET_SETTLE_MS, new DecelerateInterpolator(), null);
                }
            }

            void clearDrag() {
                dragging = false;
                dragTarget = null;
                if (velocityTracker != null) {
                    velocityTracker.recycle();
                    velocityTracker = null;
                }
            }

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int w = MeasureSpec.getSize(widthMeasureSpec);
                int h = MeasureSpec.getSize(heightMeasureSpec);
                setMeasuredDimension(w, h);
                scrimView.measure(
                        MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                int cardW = pickerWidthPx(w, h, density, sheetMode, isAtUser);
                int cardH = pickerHeightPx(w, h, statusBarInsetPx, isMatisse ? 0 : imeInsetPx,
                        density, sheetMode, isAtUser);
                sheetCard.measure(
                        MeasureSpec.makeMeasureSpec(cardW, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(cardH, MeasureSpec.EXACTLY));
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                int w = right - left;
                int h = bottom - top;
                scrimView.layout(0, 0, w, h);
                if (!sheetMode) {
                    sheetCard.layout(0, 0, w, h);
                } else {
                    int cardW = sheetCard.getMeasuredWidth();
                    int cardH = sheetCard.getMeasuredHeight();
                    int cardLeft = Math.max(0, (w - cardW) / 2);
                    int cardTop = Math.max(0, h - cardH);
                    sheetCard.layout(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH);
                    if (openingOnLayout) {
                        openingOnLayout = false;
                        applySheetOffset(cardH);
                        animateSheet(0f, SettingsSheet.SHEET_ENTER_MS, new DecelerateInterpolator(), null);
                    }
                }
            }
        }
    }

    // --- Emoticon Sheet implementation (in-window overlay inside StatusPublishActivity) ---

    private static final class EmoticonSheet implements BarColors.Target {
        private final Activity activity;
        private final float density;

        private EmoticonOverlayRoot overlayRoot;
        private View scrimView;
        private LinearLayout sheetCard;
        private FrameLayout handleZone;
        private GradientDrawable handleBackground;
        private PickerHostFrame pickerHost;

        private View picker;
        private EditText editText;
        private ViewGroup inlineParent;
        private int inlineIndex = -1;
        private ViewGroup.LayoutParams inlineLp;
        private Drawable savedEmojiDrawable;

        private boolean open;
        private boolean openingOnLayout;
        private boolean closing;
        private boolean destroyed;
        private ValueAnimator sheetAnimator;
        private int statusBarInsetPx;
        private int navBarInsetPx;

        private Object onBackInvokedCallback;
        private List<Object> legacyBackList;
        private Object legacyBackProxy;
        private EditText pendingKeyboardTarget;
        private Runnable pendingKeyboardRunnable;

        EmoticonSheet(Activity activity) {
            this.activity = activity;
            this.density = Math.max(1f, activity.getResources().getDisplayMetrics().density);
            this.statusBarInsetPx = SettingsSheet.defaultStatusBarHeightPx(activity);
            this.navBarInsetPx = 0;
        }

        boolean isOpen() {
            return open && !destroyed;
        }

        void open(View pickerView, EditText targetEdit) {
            if (destroyed || pickerView == null || targetEdit == null) return;
            if (open) {
                dismiss(true);
                return;
            }
            ViewGroup content = activity.findViewById(android.R.id.content);
            if (content == null) return;

            this.picker = pickerView;
            this.editText = targetEdit;

            int btnId = resId(activity, "g4");
            View btn = btnId != 0 ? activity.findViewById(btnId) : null;
            if (btn instanceof ImageButton) {
                savedEmojiDrawable = ((ImageButton) btn).getDrawable();
            }

            // Hide keyboard without clearing EditText focus so the cursor remains at the insertion point.
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(targetEdit.getWindowToken(), 0);
            if (!targetEdit.hasFocus()) targetEdit.requestFocus();

            // Detach EmoticonPicker from its inline parent without triggering a LayoutTransition jump.
            if (pickerView.getParent() instanceof ViewGroup) {
                inlineParent = (ViewGroup) pickerView.getParent();
                inlineIndex = inlineParent.indexOfChild(pickerView);
                inlineLp = pickerView.getLayoutParams();
                LayoutTransition savedTransition = inlineParent.getLayoutTransition();
                inlineParent.setLayoutTransition(null);
                inlineParent.removeView(pickerView);
                inlineParent.setLayoutTransition(savedTransition);
            }

            buildOverlay();
            pickerHost.addView(pickerView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            PublishFold.resetPickerTransform(pickerView);
            pickerView.setVisibility(View.VISIBLE);

            open = true;
            closing = false;
            openingOnLayout = true;
            scrimView.setAlpha(0f);

            content.addView(overlayRoot, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            refreshBarPalette();
            BarColors.watch(this);
            registerBackHooks();
            overlayRoot.requestApplyInsets();
            scheduleFirstFrameLog(pickerView);
        }

        private void scheduleFirstFrameLog(View pickerView) {
            if (overlayRoot == null) return;
            final View root = overlayRoot;
            final View host = pickerHost;
            final View targetPicker = pickerView;
            final ViewTreeObserver registeredVto = root.getViewTreeObserver();
            if (registeredVto == null || !registeredVto.isAlive()) return;
            final ViewTreeObserver.OnPreDrawListener[] preDrawHolder = new ViewTreeObserver.OnPreDrawListener[1];
            final View.OnAttachStateChangeListener[] attachHolder = new View.OnAttachStateChangeListener[1];
            final Runnable detachListeners = () -> {
                ViewTreeObserver.OnPreDrawListener pd = preDrawHolder[0];
                if (pd != null) {
                    preDrawHolder[0] = null;
                    if (registeredVto.isAlive()) registeredVto.removeOnPreDrawListener(pd);
                    ViewTreeObserver cur = root.getViewTreeObserver();
                    if (cur != null && cur != registeredVto && cur.isAlive()) {
                        cur.removeOnPreDrawListener(pd);
                    }
                }
                View.OnAttachStateChangeListener al = attachHolder[0];
                if (al != null) {
                    attachHolder[0] = null;
                    root.removeOnAttachStateChangeListener(al);
                }
            };
            preDrawHolder[0] = () -> {
                detachListeners.run();
                if (destroyed || !open || host == null || targetPicker.getParent() != host) return true;
                PublishFold.resetPickerTransform(targetPicker);
                int hostH = host.getHeight();
                String extra = "hostH=" + hostH + " " + describePickerPages(targetPicker);
                PublishFold.logState(activity, "emo_sheet_first_frame", extra);
                return true;
            };
            attachHolder[0] = new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    detachListeners.run();
                }
            };
            root.addOnAttachStateChangeListener(attachHolder[0]);
            registeredVto.addOnPreDrawListener(preDrawHolder[0]);
        }

        private String describePickerPages(View pickerView) {
            if (!(pickerView instanceof ViewGroup)) return "pages=-1";
            int pagerId = resId(activity, "apl");
            View pager = pagerId != 0 ? pickerView.findViewById(pagerId) : null;
            if (!(pager instanceof ViewGroup)) return "pages=-1";
            ViewGroup vg = (ViewGroup) pager;
            int grids = 0;
            int firstCount = -1;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c instanceof AbsListView) {
                    grids++;
                    if (firstCount < 0 && ((AbsListView) c).getAdapter() != null) {
                        firstCount = ((AbsListView) c).getAdapter().getCount();
                    }
                }
            }
            return "grids=" + grids + " items=" + firstCount;
        }

        private void buildOverlay() {
            overlayRoot = new EmoticonOverlayRoot(activity);

            scrimView = new View(activity);
            scrimView.setBackgroundColor(DIM_COLOR);
            scrimView.setOnClickListener(v -> dismiss(true));
            overlayRoot.addView(scrimView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            sheetCard = new LinearLayout(activity);
            sheetCard.setOrientation(LinearLayout.VERTICAL);
            sheetCard.setClickable(true);
            sheetCard.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    int w = view.getWidth();
                    int h = view.getHeight();
                    if (w <= 0 || h <= 0) return;
                    int r = dp(CORNER_RADIUS_DP);
                    outline.setRoundRect(0, 0, w, h + r, r);
                }
            });
            sheetCard.setClipToOutline(true);
            overlayRoot.addView(sheetCard, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            handleZone = new FrameLayout(activity);
            handleBackground = new GradientDrawable();
            handleBackground.setCornerRadius(dp(SettingsSheet.HANDLE_HEIGHT_DP) / 2f);
            View handle = new View(activity);
            handle.setBackground(handleBackground);
            handleZone.addView(handle, new FrameLayout.LayoutParams(
                    dp(SettingsSheet.HANDLE_WIDTH_DP), dp(SettingsSheet.HANDLE_HEIGHT_DP), Gravity.CENTER));
            sheetCard.addView(handleZone, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(SettingsSheet.HANDLE_ZONE_DP)));

            pickerHost = new PickerHostFrame(activity);
            sheetCard.addView(pickerHost, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            overlayRoot.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = readStatusBarInset(activity, insets);
                int bottom = readRawNavInset(insets);
                if (top != statusBarInsetPx || bottom != navBarInsetPx) {
                    statusBarInsetPx = top;
                    navBarInsetPx = bottom;
                    applyBottomPadding();
                    overlayRoot.requestLayout();
                }
                return insets;
            });
            applyBottomPadding();
        }

        private int readRawNavInset(WindowInsets insets) {
            if (insets == null) return 0;
            if (Build.VERSION.SDK_INT >= 30) {
                return Math.max(0, insets.getInsets(WindowInsets.Type.navigationBars()).bottom);
            }
            return Math.max(0, insets.getSystemWindowInsetBottom());
        }

        private void applyBottomPadding() {
            if (sheetCard != null && sheetCard.getPaddingBottom() != navBarInsetPx) {
                sheetCard.setPadding(0, 0, 0, navBarInsetPx);
            }
        }

        @Override
        public void refreshBarPalette() {
            if (destroyed || sheetCard == null) return;
            int surface = BarColors.surface();
            sheetCard.setBackgroundColor(surface);
            handleZone.setBackgroundColor(surface);
            handleBackground.setColor(BarColors.secondary());
        }

        void dismiss(boolean restoreKeyboard) {
            if (destroyed || !open || closing) return;
            closing = true;
            openingOnLayout = false;
            if (overlayRoot != null) overlayRoot.clearDrag();
            if (sheetCard != null && sheetCard.isLaidOut() && sheetCard.getHeight() > 0 && overlayRoot.isAttachedToWindow()) {
                float endOffset = Math.max(sheetCard.getTranslationY(), sheetCard.getHeight());
                animateSheet(endOffset, SettingsSheet.SHEET_EXIT_MS, new AccelerateInterpolator(),
                        () -> finishClose(restoreKeyboard));
            } else {
                finishClose(restoreKeyboard);
            }
        }

        private void dismissImmediate(boolean restoreKeyboard) {
            if (!open) return;
            cancelSheetAnimation();
            openingOnLayout = false;
            closing = true;
            if (overlayRoot != null) overlayRoot.clearDrag();
            finishClose(restoreKeyboard);
        }

        private void finishClose(boolean restoreKeyboard) {
            unregisterBackHooks();
            BarColors.forget(this);
            cancelSheetAnimation();

            if (picker != null) {
                if (picker.getParent() instanceof ViewGroup) {
                    ((ViewGroup) picker.getParent()).removeView(picker);
                }
                picker.setVisibility(View.GONE);
                PublishFold.resetPickerTransform(picker);
                if (inlineParent != null && picker.getParent() == null) {
                    LayoutTransition savedTransition = inlineParent.getLayoutTransition();
                    inlineParent.setLayoutTransition(null);
                    int index = Math.max(0, Math.min(inlineIndex, inlineParent.getChildCount()));
                    if (inlineLp != null) inlineParent.addView(picker, index, inlineLp);
                    else inlineParent.addView(picker, index);
                    PublishFold.resetPickerTransform(picker);
                    inlineParent.setLayoutTransition(savedTransition);
                }
            }

            if (overlayRoot != null && overlayRoot.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlayRoot.getParent()).removeView(overlayRoot);
            }
            overlayRoot = null;
            scrimView = null;
            sheetCard = null;
            handleZone = null;
            pickerHost = null;

            if (savedEmojiDrawable != null && !destroyed) {
                int btnId = resId(activity, "g4");
                View btn = btnId != 0 ? activity.findViewById(btnId) : null;
                if (btn instanceof ImageButton) {
                    ((ImageButton) btn).setImageDrawable(savedEmojiDrawable);
                }
            }

            open = false;
            closing = false;

            cancelPendingKeyboardRestore();
            if (restoreKeyboard && !destroyed && !activity.isFinishing() && editText != null) {
                final EditText target = editText;
                final int scheduledGen = PublishFold.currentGeneration(activity);
                target.requestFocus();
                Runnable restore = new Runnable() {
                    @Override
                    public void run() {
                        if (pendingKeyboardRunnable == this) {
                            pendingKeyboardRunnable = null;
                            pendingKeyboardTarget = null;
                        }
                        if (destroyed || activity.isFinishing() || open
                                || !PublishFold.isGenerationCurrent(activity, scheduledGen)) {
                            PublishFold.logState(activity, "cb_80ms",
                                    "dropped=true scheduledGen=" + scheduledGen + " open=" + open);
                            return;
                        }
                        target.requestFocus();
                        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                        boolean shown = imm != null && imm.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT);
                        PublishFold.logState(activity, "cb_80ms",
                                "dropped=false scheduledGen=" + scheduledGen + " shown=" + shown);
                    }
                };
                pendingKeyboardTarget = target;
                pendingKeyboardRunnable = restore;
                target.postDelayed(restore, KEYBOARD_RESTORE_DELAY_MS);
            }
        }

        void cancelPendingKeyboardRestore() {
            if (pendingKeyboardTarget != null && pendingKeyboardRunnable != null) {
                pendingKeyboardTarget.removeCallbacks(pendingKeyboardRunnable);
            }
            pendingKeyboardTarget = null;
            pendingKeyboardRunnable = null;
        }

        void requestRelayout() {
            if (destroyed || !open) return;
            if (overlayRoot != null) overlayRoot.requestLayout();
        }

        void onDestroy() {
            destroyed = true;
            cancelPendingKeyboardRestore();
            if (open) dismissImmediate(false);
            unregisterBackHooks();
            BarColors.forget(this);
        }

        private void registerBackHooks() {
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    OnBackInvokedCallback cb = () -> dismiss(true);
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            OnBackInvokedDispatcher.PRIORITY_OVERLAY, cb);
                    onBackInvokedCallback = cb;
                } catch (RuntimeException ignored) {
                }
            }
            // Also register ahead of EmoticonPicker's qx listener in LoOo0Oo0O's reverse-iterated back list.
            try {
                Field holderField = findField(activity.getClass(), "O0000oO0");
                if (holderField != null) {
                    holderField.setAccessible(true);
                    Object holder = holderField.get(activity);
                    if (holder != null) {
                        Field listField = findField(holder.getClass(), "O00000Oo");
                        if (listField != null) {
                            listField.setAccessible(true);
                            Object raw = listField.get(holder);
                            if (raw instanceof List) {
                                @SuppressWarnings("unchecked")
                                List<Object> list = (List<Object>) raw;
                                Class<?> iface = findBackListenerInterface(list);
                                if (iface != null) {
                                    Object proxy = Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[]{iface},
                                            (p, m, args) -> {
                                                if (m.getDeclaringClass() == Object.class) {
                                                    return handleProxyObjectMethod(p, m, args);
                                                }
                                                if (m.getReturnType() == boolean.class) {
                                                    if (isOpen()) {
                                                        dismiss(true);
                                                        return Boolean.TRUE;
                                                    }
                                                    return Boolean.FALSE;
                                                }
                                                return null;
                                            });
                                    list.add(proxy);
                                    legacyBackList = list;
                                    legacyBackProxy = proxy;
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private void unregisterBackHooks() {
            if (Build.VERSION.SDK_INT >= 33 && onBackInvokedCallback != null) {
                try {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                            (OnBackInvokedCallback) onBackInvokedCallback);
                } catch (RuntimeException ignored) {
                }
                onBackInvokedCallback = null;
            }
            if (legacyBackList != null && legacyBackProxy != null) {
                try {
                    for (int i = legacyBackList.size() - 1; i >= 0; i--) {
                        if (legacyBackList.get(i) == legacyBackProxy) {
                            legacyBackList.remove(i);
                            break;
                        }
                    }
                } catch (RuntimeException ignored) {
                }
                legacyBackList = null;
                legacyBackProxy = null;
            }
        }

        private static Field findField(Class<?> type, String name) {
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    return c.getDeclaredField(name);
                } catch (NoSuchFieldException ignored) {
                }
            }
            return null;
        }

        private static Class<?> findBackListenerInterface(List<Object> list) {
            for (int i = list.size() - 1; i >= 0; i--) {
                Object item = list.get(i);
                if (item == null) continue;
                for (Class<?> iface : item.getClass().getInterfaces()) {
                    if (iface.getDeclaredMethods().length == 1
                            && iface.getDeclaredMethods()[0].getReturnType() == boolean.class) {
                        return iface;
                    }
                }
            }
            return null;
        }

        private void applySheetOffset(float offsetPx) {
            if (sheetCard == null || scrimView == null) return;
            sheetCard.setTranslationY(offsetPx);
            scrimView.setAlpha(SettingsSheet.dragScrimAlpha(offsetPx, sheetCard.getHeight()));
        }

        private void animateSheet(float endOffsetPx, long duration, Interpolator interpolator, Runnable endAction) {
            cancelSheetAnimation();
            if (sheetCard == null) {
                if (endAction != null) endAction.run();
                return;
            }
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

        private int dp(int value) {
            return Math.round(value * density);
        }

        private final class PickerHostFrame extends FrameLayout {
            PickerHostFrame(Context context) {
                super(context);
            }

            @Override
            protected void dispatchDraw(android.graphics.Canvas canvas) {
                if (picker != null && (picker.getTranslationX() != 0f
                        || picker.getTranslationY() != 0f || picker.getAlpha() != 1f)) {
                    PublishFold.resetPickerTransform(picker);
                }
                super.dispatchDraw(canvas);
            }

            @Override
            protected void onVisibilityChanged(View changedView, int visibility) {
                super.onVisibilityChanged(changedView, visibility);
                if (changedView == picker && visibility != VISIBLE && open && !closing && !destroyed) {
                    post(() -> {
                        if (open && !closing && !destroyed && picker != null && picker.getVisibility() != VISIBLE) {
                            dismissImmediate(false);
                        }
                    });
                }
            }
        }

        private final class EmoticonOverlayRoot extends FrameLayout implements AdaptiveWindow.Listener {
            private final int touchSlop;
            private View dragTarget;
            private VelocityTracker velocityTracker;
            private float downX;
            private float downY;
            private boolean dragging;

            EmoticonOverlayRoot(Context context) {
                super(context);
                touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            }

            @Override
            public void onWindowChanged(AdaptiveWindow.Mode ignored, int widthDp, int heightDp, int swDp) {
                PublishFold.checkAndHandleScreenSwitch(activity, "overlay_win");
                if (open && AdaptiveWindow.useRail(swDp)) {
                    requestLayout();
                }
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
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    clearDrag();
                    if (openingOnLayout || sheetAnimator != null || sheetCard == null) return false;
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
                if (!dragging || sheetCard == null) return super.onTouchEvent(event);
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_MOVE:
                        applySheetOffset(Math.max(0f, event.getY() - downY));
                        break;
                    case MotionEvent.ACTION_UP:
                        float offset = Math.max(0f, event.getY() - downY);
                        applySheetOffset(offset);
                        velocityTracker.computeCurrentVelocity(1000);
                        if (SettingsSheet.shouldDismissDrag(offset, sheetCard.getHeight(), velocityTracker.getYVelocity(), density)) {
                            dismiss(true);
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
                if (view == handleZone || view instanceof AbsListView || SettingsSheet.isScrollableList(view)) {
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
                return null;
            }

            void settleDrag() {
                clearDrag();
                if (!closing && open) {
                    animateSheet(0f, SettingsSheet.SHEET_SETTLE_MS, new DecelerateInterpolator(), null);
                }
            }

            void clearDrag() {
                dragging = false;
                dragTarget = null;
                if (velocityTracker != null) {
                    velocityTracker.recycle();
                    velocityTracker = null;
                }
            }

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int w = MeasureSpec.getSize(widthMeasureSpec);
                int h = MeasureSpec.getSize(heightMeasureSpec);
                setMeasuredDimension(w, h);
                scrimView.measure(
                        MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                int cardW = sheetWidthPx(w, density);
                int cardH = emoticonSheetHeightPx(h, statusBarInsetPx, navBarInsetPx, density);
                sheetCard.measure(
                        MeasureSpec.makeMeasureSpec(cardW, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(cardH, MeasureSpec.EXACTLY));
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                int w = right - left;
                int h = bottom - top;
                scrimView.layout(0, 0, w, h);
                int cardW = sheetCard.getMeasuredWidth();
                int cardH = sheetCard.getMeasuredHeight();
                int cardLeft = Math.max(0, (w - cardW) / 2);
                int cardTop = Math.max(0, h - cardH);
                sheetCard.layout(cardLeft, cardTop, cardLeft + cardW, cardTop + cardH);
                if (openingOnLayout) {
                    openingOnLayout = false;
                    applySheetOffset(cardH);
                    animateSheet(0f, SettingsSheet.SHEET_ENTER_MS, new DecelerateInterpolator(), null);
                }
            }
        }
    }
}
