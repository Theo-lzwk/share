package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.function.Consumer;

/**
 * Frosted bottom-sheet "More" menu for the full-screen video player (R06 rc.11 Group C).
 *
 * Uses Android 12+ cross-window background blur ({@link Window#setBackgroundBlurRadius(int)})
 * and observes {@link WindowManager#addCrossWindowBlurEnabledListener(Consumer)} so system
 * blur toggles (battery saver, Samsung "Reduce transparency and blur") fall back seamlessly
 * to a dark translucent surface. Keeps video playback running and holds {@link PlayerChrome}
 * visible while open, restoring the 3-second auto-hide timer on dismiss.
 */
public final class PlayerMoreSheet {
    public static final int SPEED_COUNT = 5;
    public static final String[] SPEED_LABELS = {"0.5x", "1x", "1.25x", "1.5x", "2x"};

    private static final int CARD_RADIUS_DP = 22;
    private static final int BLUR_RADIUS_DP = 28;
    private static final int MAX_WIDTH_PORTRAIT_DP = 440;
    private static final int MAX_WIDTH_LANDSCAPE_DP = 400;

    private static final int CARD_BG_BLURRED = 0xA816191F;
    private static final int CARD_BG_FALLBACK = 0xEB16191F;
    private static final int CARD_STROKE_BLURRED = 0x38FFFFFF;
    private static final int CARD_STROKE_FALLBACK = 0x2BFFFFFF;
    private static final int RIPPLE_COLOR = 0x28FFFFFF;
    private static final int SEGMENT_TRACK_COLOR = 0x1FFFFFFF;
    private static final int SEGMENT_SELECTED_BG = 0xFFFFFFFF;
    private static final int SEGMENT_SELECTED_TEXT = 0xFF121418;
    private static final int SEGMENT_UNSELECTED_TEXT = 0xE6FFFFFF;
    private static final int SWITCH_ON_TRACK = 0xFF3DA8FF;
    private static final int SWITCH_OFF_TRACK = 0x3DFFFFFF;

    public interface Host {
        boolean isSpeedSupported();
        int currentSpeedIndex();
        void onSelectSpeed(int index);
        boolean isMuteSupported();
        boolean isMuted();
        void onToggleMute();
        boolean hasMultipleQualities();
        String currentQualityLabel();
        void onQualityClick();
        void onSaveVideo();
        boolean hasVideoUrl();
        void onCopyVideoLink();
        void onFloatWindow();
        void onLockScreen();
        boolean hasDetail();
        void onViewStatusDetail();
    }

    /**
     * Computes floating card width in pixels: full width minus side margins on compact portrait,
     * capped and centered on landscape and unfolded inner screens.
     */
    public static int cardWidthPx(int windowWidthPx, int windowHeightPx, float density) {
        if (windowWidthPx <= 0 || density <= 0f) return 0;
        boolean landscape = windowWidthPx > windowHeightPx && windowHeightPx > 0;
        int sideMargin = Math.round((landscape ? 16 : 12) * density);
        int maxWidth = Math.round((landscape ? MAX_WIDTH_LANDSCAPE_DP : MAX_WIDTH_PORTRAIT_DP) * density);
        int avail = Math.max(0, windowWidthPx - sideMargin * 2);
        return Math.min(avail, maxWidth);
    }

    public static int normalizeSpeedIndex(int index) {
        return (index >= 0 && index < SPEED_COUNT) ? index : 1;
    }

    public static String speedLabelForIndex(int index) {
        return SPEED_LABELS[normalizeSpeedIndex(index)];
    }

    public static PlayerMoreSheet show(Activity activity, PlayerChrome chrome, Host host) {
        if (activity == null || host == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        PlayerMoreSheet sheet = new PlayerMoreSheet(activity, chrome, host);
        sheet.open();
        return sheet;
    }

    private final Activity activity;
    private final PlayerChrome chrome;
    private final Host host;
    private final float density;
    private final Dialog dialog;
    private final GradientDrawable cardDrawable;
    private final SwipeDismissContainer rootContainer;
    private final ScrollView scrollView;
    private final TextView[] speedButtons = new TextView[SPEED_COUNT];

    private int selectedSpeedIndex;
    private ImageView muteIconView;
    private ToggleSwitchView muteSwitchView;
    private int baseBottomMarginPx;
    private boolean dismissed;
    private BlurHelper blurHelper;

    private final View.OnLayoutChangeListener decorLayoutListener = this::onDecorLayoutChanged;

    private void onDecorLayoutChanged(
            View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
        if (!dismissed && dialog.isShowing() && ((r - l) != (or - ol) || (b - t) != (ob - ot))) {
            updateWindowGeometry();
        }
    }

    private PlayerMoreSheet(Activity activity, PlayerChrome chrome, Host host) {
        this.activity = activity;
        this.chrome = chrome;
        this.host = host;
        this.density = activity.getResources().getDisplayMetrics().density;
        this.selectedSpeedIndex = normalizeSpeedIndex(host.currentSpeedIndex());

        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        cardDrawable = new GradientDrawable();
        cardDrawable.setShape(GradientDrawable.RECTANGLE);
        cardDrawable.setCornerRadius(dp(CARD_RADIUS_DP));
        cardDrawable.setColor(CARD_BG_FALLBACK);
        cardDrawable.setStroke(1, CARD_STROKE_FALLBACK);

        rootContainer = new SwipeDismissContainer(activity);
        rootContainer.setClipToOutline(true);
        rootContainer.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(CARD_RADIUS_DP));
            }
        });

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(0, dp(10), 0, dp(10));
        rootContainer.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Subtle drag handle for swipe-down dismiss affordance.
        View handle = new View(activity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setShape(GradientDrawable.RECTANGLE);
        handleBg.setCornerRadius(dp(2));
        handleBg.setColor(0x4DFFFFFF);
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(36), dp(4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(10);
        column.addView(handle, handleLp);

        scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        column.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, dp(2));
        scrollView.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Row 0: Speed segmented control (5 tiers matching App: 0.5x / 1x / 1.25x / 1.5x / 2x)
        if (host.isSpeedSupported()) {
            content.addView(buildSpeedBar(), speedBarLayoutParams());
        }

        // Row 1: Quality switcher (shown only when multiple qualities exist)
        if (host.hasMultipleQualities()) {
            String qualityLabel = host.currentQualityLabel();
            content.addView(buildActionRow(
                    SheetIconDrawable.QUALITY,
                    "画质",
                    TextUtils.isEmpty(qualityLabel) ? null : qualityLabel,
                    true,
                    null,
                    v -> runAfterDismiss(host::onQualityClick)));
        }

        // Row 2: Mute toggle (shown when kernel supports mute)
        if (host.isMuteSupported()) {
            boolean muted = host.isMuted();
            muteSwitchView = new ToggleSwitchView(activity, density);
            muteSwitchView.setChecked(muted);
            LinearLayout muteRow = buildActionRow(
                    muted ? SheetIconDrawable.SOUND_OFF : SheetIconDrawable.SOUND_ON,
                    "静音",
                    null,
                    false,
                    muteSwitchView,
                    v -> {
                        host.onToggleMute();
                        refreshMuteRow();
                    });
            muteIconView = (ImageView) muteRow.getChildAt(0);
            content.addView(muteRow);
        }

        // Row 3: Save video
        content.addView(buildActionRow(
                SheetIconDrawable.DOWNLOAD,
                "保存视频",
                null,
                false,
                null,
                v -> runAfterDismiss(host::onSaveVideo)));

        // Row 4: Copy video link
        if (host.hasVideoUrl()) {
            content.addView(buildActionRow(
                    SheetIconDrawable.COPY_LINK,
                    "复制视频链接",
                    null,
                    false,
                    null,
                    v -> runAfterDismiss(host::onCopyVideoLink)));
        }

        // Row 5: Floating window
        content.addView(buildActionRow(
                SheetIconDrawable.FLOAT_WIN,
                "悬浮窗",
                null,
                false,
                null,
                v -> runAfterDismiss(host::onFloatWindow)));

        // Row 6: Lock screen (locks touches + locks current orientation)
        content.addView(buildActionRow(
                SheetIconDrawable.LOCK,
                "锁定屏幕",
                null,
                false,
                null,
                v -> runAfterDismiss(host::onLockScreen)));

        // Row 7: View Weibo status detail (formerly direct @id/g0 click)
        if (host.hasDetail()) {
            content.addView(buildActionRow(
                    SheetIconDrawable.DETAIL,
                    "查看微博详情",
                    null,
                    false,
                    null,
                    v -> runAfterDismiss(host::onViewStatusDetail)));
        }

        dialog.setContentView(rootContainer);
        dialog.setOnDismissListener(d -> onDialogDismissed());
    }

    private void open() {
        if (chrome != null) {
            chrome.setHoldVisible(true);
        }
        Window window = dialog.getWindow();
        if (window != null) {
            window.setFormat(PixelFormat.TRANSLUCENT);
            window.setBackgroundDrawable(cardDrawable);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.34f;
            lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            if (Build.VERSION.SDK_INT >= 28) {
                lp.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            window.setAttributes(lp);
            updateWindowGeometry();
            if (Build.VERSION.SDK_INT >= 31) {
                blurHelper = new BlurHelper(activity, window, dp(BLUR_RADIUS_DP), this::applyBlurState);
                blurHelper.start();
            } else {
                applyBlurState(false);
            }
        }

        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor != null) {
            decor.addOnLayoutChangeListener(decorLayoutListener);
        }

        // Keep immersive system bars steady when opening in landscape full-screen.
        boolean preserveImmersive = window != null && decor != null
                && (decor.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) != 0;
        if (preserveImmersive) {
            window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        }
        try {
            dialog.show();
        } catch (RuntimeException e) {
            onDialogDismissed();
            return;
        }
        if (preserveImmersive && window != null) {
            try {
                View dialogDecor = window.getDecorView();
                if (dialogDecor != null && decor != null) {
                    dialogDecor.setSystemUiVisibility(decor.getSystemUiVisibility());
                }
                window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
                WindowManager wm = activity.getWindowManager();
                if (wm != null && dialogDecor != null && dialogDecor.isAttachedToWindow()) {
                    wm.updateViewLayout(dialogDecor, window.getAttributes());
                }
            } catch (RuntimeException ignored) {
            }
        }
    }

    public boolean isShowing() {
        return !dismissed && dialog.isShowing();
    }

    public void dismiss() {
        if (dismissed) return;
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            } else {
                onDialogDismissed();
            }
        } catch (RuntimeException e) {
            onDialogDismissed();
        }
    }

    private void runAfterDismiss(Runnable action) {
        dismiss();
        if (action != null && !activity.isFinishing() && !activity.isDestroyed()) {
            action.run();
        }
    }

    private void onDialogDismissed() {
        if (dismissed) return;
        dismissed = true;
        if (blurHelper != null) {
            blurHelper.stop();
            blurHelper = null;
        }
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor != null) {
            decor.removeOnLayoutChangeListener(decorLayoutListener);
        }
        if (chrome != null) {
            chrome.setHoldVisible(false);
        }
    }

    private void applyBlurState(boolean systemBlurEnabled) {
        if (dismissed) return;
        boolean active = systemBlurEnabled && VideoGlass.isEnabled(activity);
        cardDrawable.setColor(active ? CARD_BG_BLURRED : CARD_BG_FALLBACK);
        cardDrawable.setStroke(1, active ? CARD_STROKE_BLURRED : CARD_STROKE_FALLBACK);
        if (blurHelper != null) {
            blurHelper.applyRadius(active);
        }
    }

    private void updateWindowGeometry() {
        Window window = dialog.getWindow();
        if (window == null) return;

        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        int winW = decor != null && decor.getWidth() > 0
                ? decor.getWidth()
                : activity.getResources().getDisplayMetrics().widthPixels;
        int winH = decor != null && decor.getHeight() > 0
                ? decor.getHeight()
                : activity.getResources().getDisplayMetrics().heightPixels;

        int insetBottom = 0;
        int insetTop = 0;
        int insetSide = 0;
        if (decor != null) {
            WindowInsets wi = decor.getRootWindowInsets();
            if (wi != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets sys = wi.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars());
                    Insets cut = wi.getInsets(WindowInsets.Type.displayCutout());
                    insetTop = Math.max(sys.top, cut.top);
                    insetBottom = Math.max(sys.bottom, cut.bottom);
                    insetSide = Math.max(Math.max(sys.left, sys.right), Math.max(cut.left, cut.right));
                } else {
                    insetTop = wi.getStableInsetTop();
                    insetBottom = AdaptiveWindow.bottomInset(wi, 0);
                    insetSide = Math.max(wi.getStableInsetLeft(), wi.getStableInsetRight());
                    if (Build.VERSION.SDK_INT >= 28) {
                        DisplayCutout dc = wi.getDisplayCutout();
                        if (dc != null) {
                            insetTop = Math.max(insetTop, dc.getSafeInsetTop());
                            insetBottom = Math.max(insetBottom, dc.getSafeInsetBottom());
                            insetSide = Math.max(insetSide, Math.max(dc.getSafeInsetLeft(), dc.getSafeInsetRight()));
                        }
                    }
                }
            }
        }

        boolean landscape = winW > winH;
        int usableW = Math.max(0, winW - insetSide * 2);
        int cardW = cardWidthPx(usableW > 0 ? usableW : winW, winH, density);
        int maxH = Math.max(dp(180), winH - insetTop - insetBottom - dp(landscape ? 24 : 48));
        rootContainer.setMaxHeightPx(maxH);

        baseBottomMarginPx = Math.max(insetBottom, dp(10)) + dp(landscape ? 6 : 8);
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.width = cardW > 0 ? cardW : ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lp.y = baseBottomMarginPx;
        lp.alpha = 1f;
        window.setAttributes(lp);
    }

    private LinearLayout buildSpeedBar() {
        LinearLayout track = new LinearLayout(activity);
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setGravity(Gravity.CENTER_VERTICAL);
        track.setPadding(dp(3), dp(3), dp(3), dp(3));

        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setShape(GradientDrawable.RECTANGLE);
        trackBg.setCornerRadius(dp(20));
        trackBg.setColor(SEGMENT_TRACK_COLOR);
        track.setBackground(trackBg);

        for (int i = 0; i < SPEED_COUNT; i++) {
            final int idx = i;
            TextView seg = new TextView(activity);
            seg.setGravity(Gravity.CENTER);
            seg.setText(SPEED_LABELS[i]);
            seg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            seg.setSingleLine(true);
            seg.setIncludeFontPadding(false);
            seg.setClickable(true);
            seg.setContentDescription("倍速 " + SPEED_LABELS[i]);
            seg.setOnClickListener(v -> {
                selectedSpeedIndex = idx;
                refreshSpeedSelection();
                host.onSelectSpeed(idx);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            track.addView(seg, lp);
            speedButtons[i] = seg;
        }
        refreshSpeedSelection();
        return track;
    }

    private LinearLayout.LayoutParams speedBarLayoutParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        lp.topMargin = dp(2);
        lp.bottomMargin = dp(10);
        return lp;
    }

    private void refreshSpeedSelection() {
        for (int i = 0; i < SPEED_COUNT; i++) {
            TextView seg = speedButtons[i];
            if (seg == null) continue;
            boolean active = (i == selectedSpeedIndex);
            seg.setTextColor(active ? SEGMENT_SELECTED_TEXT : SEGMENT_UNSELECTED_TEXT);
            seg.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.create("sans-serif-medium", Typeface.NORMAL));
            if (active) {
                GradientDrawable pill = new GradientDrawable();
                pill.setShape(GradientDrawable.RECTANGLE);
                pill.setCornerRadius(dp(17));
                pill.setColor(SEGMENT_SELECTED_BG);
                seg.setBackground(pill);
            } else {
                seg.setBackground(null);
            }
        }
    }

    private void refreshMuteRow() {
        boolean muted = host.isMuted();
        if (muteIconView != null) {
            muteIconView.setImageDrawable(new SheetIconDrawable(
                    muted ? SheetIconDrawable.SOUND_OFF : SheetIconDrawable.SOUND_ON, Color.WHITE, density));
        }
        if (muteSwitchView != null) {
            muteSwitchView.setChecked(muted);
        }
    }

    private LinearLayout buildActionRow(
            int iconType,
            String title,
            String valueText,
            boolean showChevron,
            View trailingView,
            View.OnClickListener listener) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), 0, dp(20), 0);
        row.setMinimumHeight(dp(48));
        row.setClickable(true);
        row.setOnClickListener(listener);
        row.setContentDescription(title);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));
        if (Build.VERSION.SDK_INT >= 23) {
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            row.setForeground(new RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), null, mask));
        }

        ImageView icon = new ImageView(activity);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImageDrawable(new SheetIconDrawable(iconType, Color.WHITE, density));
        row.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView label = new TextView(activity);
        label.setText(title);
        label.setTextColor(0xF5FFFFFF);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = dp(16);
        row.addView(label, titleLp);

        if (!TextUtils.isEmpty(valueText)) {
            TextView value = new TextView(activity);
            value.setText(valueText);
            value.setTextColor(0xA6FFFFFF);
            value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            value.setSingleLine(true);
            value.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            valLp.leftMargin = dp(8);
            row.addView(value, valLp);
        }

        if (showChevron) {
            ImageView chevron = new ImageView(activity);
            chevron.setScaleType(ImageView.ScaleType.FIT_CENTER);
            chevron.setImageDrawable(new SheetIconDrawable(SheetIconDrawable.CHEVRON, 0x8CFFFFFF, density));
            LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dp(16), dp(16));
            chevLp.leftMargin = dp(4);
            row.addView(chevron, chevLp);
        }

        if (trailingView != null) {
            LinearLayout.LayoutParams trailLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            trailLp.leftMargin = dp(10);
            row.addView(trailingView, trailLp);
        }

        return row;
    }

    private int dp(int value) {
        return Math.round(value * density);
    }

    /**
     * Isolated API 31+ cross-window blur controller so ART verification on API 21-30 stays clean.
     */
    private static final class BlurHelper {
        private final WindowManager wm;
        private final Window window;
        private final int blurRadiusPx;
        private final Consumer<Boolean> listener;
        private boolean registered;

        BlurHelper(Activity activity, Window window, int blurRadiusPx, Consumer<Boolean> onStateChanged) {
            this.wm = activity.getWindowManager();
            this.window = window;
            this.blurRadiusPx = blurRadiusPx;
            this.listener = onStateChanged;
        }

        void start() {
            boolean enabled = false;
            if (wm != null) {
                try {
                    enabled = wm.isCrossWindowBlurEnabled();
                } catch (RuntimeException ignored) {
                }
                try {
                    wm.addCrossWindowBlurEnabledListener(listener);
                    registered = true;
                } catch (RuntimeException ignored) {
                }
            }
            listener.accept(enabled);
        }

        void applyRadius(boolean active) {
            try {
                window.setBackgroundBlurRadius(active ? blurRadiusPx : 0);
            } catch (RuntimeException ignored) {
            }
        }

        void stop() {
            if (registered && wm != null) {
                try {
                    wm.removeCrossWindowBlurEnabledListener(listener);
                } catch (RuntimeException ignored) {
                }
                registered = false;
            }
        }
    }

    /**
     * Root card container enforcing max height and supporting smooth swipe-down-to-dismiss
     * when the inner scroll view is at the top.
     */
    private final class SwipeDismissContainer extends FrameLayout {
        private final int touchSlop;
        private final int dismissDistancePx;
        private final int flingVelocityPx;
        private int maxHeightPx;
        private float downX;
        private float downY;
        private float lastRawY;
        private float dragOffsetY;
        private boolean dragging;
        private VelocityTracker velocityTracker;

        SwipeDismissContainer(Context context) {
            super(context);
            ViewConfiguration vc = ViewConfiguration.get(context);
            touchSlop = vc.getScaledTouchSlop();
            dismissDistancePx = dp(56);
            flingVelocityPx = dp(600);
        }

        void setMaxHeightPx(int maxHeightPx) {
            if (this.maxHeightPx != maxHeightPx) {
                this.maxHeightPx = maxHeightPx;
                requestLayout();
            }
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            if (maxHeightPx > 0) {
                int mode = MeasureSpec.getMode(heightMeasureSpec);
                int size = MeasureSpec.getSize(heightMeasureSpec);
                if (mode == MeasureSpec.UNSPECIFIED || size > maxHeightPx) {
                    heightMeasureSpec = MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST);
                }
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        @Override public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = ev.getRawX();
                downY = ev.getRawY();
                lastRawY = downY;
                dragOffsetY = 0f;
                dragging = false;
                return false;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float dx = Math.abs(ev.getRawX() - downX);
                float dy = ev.getRawY() - downY;
                boolean atTop = scrollView == null || !scrollView.canScrollVertically(-1);
                if (atTop && dy > touchSlop && dy > dx * 1.2f) {
                    dragging = true;
                    lastRawY = ev.getRawY();
                    initVelocityTracker(ev);
                    return true;
                }
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                dragging = false;
                recycleVelocityTracker();
            }
            return false;
        }

        @Override public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = ev.getRawX();
                downY = ev.getRawY();
                lastRawY = downY;
                dragOffsetY = 0f;
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float rawY = ev.getRawY();
                if (!dragging) {
                    float dx = Math.abs(ev.getRawX() - downX);
                    float dy = rawY - downY;
                    if (dy > touchSlop && dy > dx * 1.2f) {
                        dragging = true;
                        initVelocityTracker(ev);
                    }
                }
                if (dragging) {
                    if (velocityTracker != null) velocityTracker.addMovement(ev);
                    dragOffsetY = Math.max(0f, dragOffsetY + (rawY - lastRawY));
                    lastRawY = rawY;
                    applyWindowDrag(dragOffsetY);
                    return true;
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                float vy = 0f;
                if (velocityTracker != null) {
                    velocityTracker.addMovement(ev);
                    velocityTracker.computeCurrentVelocity(1000);
                    vy = velocityTracker.getYVelocity();
                    recycleVelocityTracker();
                }
                boolean shouldDismiss = dragging
                        && action == MotionEvent.ACTION_UP
                        && (dragOffsetY >= dismissDistancePx || vy >= flingVelocityPx);
                dragging = false;
                dragOffsetY = 0f;
                if (shouldDismiss) {
                    dismiss();
                } else {
                    applyWindowDrag(0f);
                }
                return true;
            }
            return super.onTouchEvent(ev);
        }

        private void applyWindowDrag(float offsetPx) {
            Window window = dialog.getWindow();
            if (window == null) return;
            WindowManager.LayoutParams lp = window.getAttributes();
            float clamped = Math.max(0f, offsetPx);
            lp.y = Math.max(0, baseBottomMarginPx - Math.round(clamped * 0.45f));
            float progress = Math.min(1f, clamped / Math.max(1f, dismissDistancePx * 1.8f));
            lp.alpha = 1f - progress * 0.45f;
            window.setAttributes(lp);
        }

        private void initVelocityTracker(MotionEvent ev) {
            recycleVelocityTracker();
            velocityTracker = VelocityTracker.obtain();
            velocityTracker.addMovement(ev);
        }

        private void recycleVelocityTracker() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }
    }

    /** Clean minimalist pill toggle switch matching the dark frosted sheet palette. */
    private static final class ToggleSwitchView extends View {
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private boolean checked;

        ToggleSwitchView(Context context, float density) {
            super(context);
            this.density = density;
        }

        void setChecked(boolean checked) {
            if (this.checked != checked) {
                this.checked = checked;
                invalidate();
            }
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(Math.round(42 * density), Math.round(24 * density));
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float r = h * 0.5f;
            trackRect.set(0f, 0f, w, h);
            paint.setColor(checked ? SWITCH_ON_TRACK : SWITCH_OFF_TRACK);
            canvas.drawRoundRect(trackRect, r, r, paint);

            float pad = 2.5f * density;
            float thumbR = r - pad;
            float cx = checked ? (w - r) : r;
            paint.setColor(Color.WHITE);
            canvas.drawCircle(cx, r, thumbR, paint);
        }
    }

    /** Resolution-independent white vector icons on a 24x24 grid (no public.xml changes). */
    private static final class SheetIconDrawable extends Drawable {
        static final int QUALITY = 1;
        static final int SOUND_ON = 2;
        static final int SOUND_OFF = 3;
        static final int DOWNLOAD = 4;
        static final int COPY_LINK = 5;
        static final int FLOAT_WIN = 6;
        static final int LOCK = 7;
        static final int DETAIL = 8;
        static final int CHEVRON = 9;

        private final int type;
        private final int color;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        SheetIconDrawable(int type, int color, float density) {
            this.type = type;
            this.color = color;
            this.density = density;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override public int getIntrinsicWidth() { return Math.round(20 * density); }
        @Override public int getIntrinsicHeight() { return Math.round(20 * density); }

        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float size = Math.min(b.width(), b.height());
            float scale = size / 24f;
            int saved = c.save();
            c.translate(b.left + (b.width() - size) / 2f, b.top + (b.height() - size) / 2f);
            c.scale(scale, scale);

            paint.setColor(color);
            path.reset();
            switch (type) {
                case QUALITY:
                    // Equalizer / slider icon matching reference u31_ref_more_sheet.webp
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    c.drawLine(4f, 8f, 11f, 8f, paint);
                    c.drawLine(16f, 8f, 20f, 8f, paint);
                    c.drawLine(13.5f, 5.2f, 13.5f, 10.8f, paint);
                    c.drawLine(4f, 16f, 8f, 16f, paint);
                    c.drawLine(13f, 16f, 20f, 16f, paint);
                    c.drawLine(10.5f, 13.2f, 10.5f, 18.8f, paint);
                    break;
                case SOUND_ON:
                    paint.setStyle(Paint.Style.FILL);
                    path.moveTo(3.5f, 9.2f);
                    path.lineTo(7.4f, 9.2f);
                    path.lineTo(12.2f, 5.1f);
                    path.lineTo(12.2f, 18.9f);
                    path.lineTo(7.4f, 14.8f);
                    path.lineTo(3.5f, 14.8f);
                    path.close();
                    c.drawPath(path, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    rect.set(11.5f, 8.2f, 17.5f, 15.8f);
                    c.drawArc(rect, -48f, 96f, false, paint);
                    rect.set(12.2f, 5.2f, 21.0f, 18.8f);
                    c.drawArc(rect, -46f, 92f, false, paint);
                    break;
                case SOUND_OFF:
                    paint.setStyle(Paint.Style.FILL);
                    path.moveTo(3.5f, 9.2f);
                    path.lineTo(7.4f, 9.2f);
                    path.lineTo(12.2f, 5.1f);
                    path.lineTo(12.2f, 18.9f);
                    path.lineTo(7.4f, 14.8f);
                    path.lineTo(3.5f, 14.8f);
                    path.close();
                    c.drawPath(path, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.0f);
                    c.drawLine(15.2f, 9.2f, 20.6f, 14.8f, paint);
                    c.drawLine(20.6f, 9.2f, 15.2f, 14.8f, paint);
                    break;
                case DOWNLOAD:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    c.drawCircle(12f, 12f, 8.6f, paint);
                    c.drawLine(12f, 7.8f, 12f, 15.4f, paint);
                    path.moveTo(8.8f, 12.6f);
                    path.lineTo(12f, 15.8f);
                    path.lineTo(15.2f, 12.6f);
                    c.drawPath(path, paint);
                    break;
                case COPY_LINK:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    c.save();
                    c.rotate(-45f, 12f, 12f);
                    rect.set(4.0f, 9.0f, 12.8f, 15.0f);
                    c.drawRoundRect(rect, 3.0f, 3.0f, paint);
                    rect.set(11.2f, 9.0f, 20.0f, 15.0f);
                    c.drawRoundRect(rect, 3.0f, 3.0f, paint);
                    c.restore();
                    break;
                case FLOAT_WIN:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    rect.set(3.2f, 5.0f, 20.8f, 19.0f);
                    c.drawRoundRect(rect, 2.6f, 2.6f, paint);
                    paint.setStyle(Paint.Style.FILL);
                    rect.set(11.5f, 11.2f, 18.5f, 16.5f);
                    c.drawRoundRect(rect, 1.3f, 1.3f, paint);
                    break;
                case LOCK:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    rect.set(5.2f, 10.6f, 18.8f, 19.8f);
                    c.drawRoundRect(rect, 2.4f, 2.4f, paint);
                    rect.set(8.0f, 4.4f, 16.0f, 12.6f);
                    c.drawArc(rect, 180f, 180f, false, paint);
                    c.drawLine(8.0f, 8.5f, 8.0f, 10.6f, paint);
                    c.drawLine(16.0f, 8.5f, 16.0f, 10.6f, paint);
                    paint.setStyle(Paint.Style.FILL);
                    c.drawCircle(12f, 15.2f, 1.4f, paint);
                    break;
                case DETAIL:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    rect.set(4.0f, 5.0f, 20.0f, 19.0f);
                    c.drawRoundRect(rect, 2.4f, 2.4f, paint);
                    c.drawLine(11.5f, 5.0f, 11.5f, 19.0f, paint);
                    c.drawLine(14.5f, 9.5f, 17.5f, 9.5f, paint);
                    c.drawLine(14.5f, 13.0f, 17.5f, 13.0f, paint);
                    break;
                case CHEVRON:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.0f);
                    path.moveTo(9.0f, 6.0f);
                    path.lineTo(15.0f, 12.0f);
                    path.lineTo(9.0f, 18.0f);
                    c.drawPath(path, paint);
                    break;
            }
            c.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
