package com.hengye.share.ui.adaptive;

import android.app.Activity;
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
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Full-screen video player control overlay (R06 rc.11 Group A).
 *
 * Manages landscape/portrait adaptive layouts, hidden-by-default visibility,
 * single-tap toggling, 3s auto-hide, portrait expanded-text overlay, and
 * swipe-back fade. Surface styling is centralized in {@link #applySurface(View)}
 * so Group B (VideoGlass) can swap in real backdrop blur at a single choke point.
 */
public final class PlayerChrome {
    private static final long AUTO_HIDE_MS = 3000L;
    private static final long FADE_MS = 150L;
    private static final long TICK_MS = 250L;
    public static final int COMPACT_LANDSCAPE_MAX_DP = 600;
    public static final int EMBEDDED_LANDSCAPE_MIN_DP = 420;
    public static final int LAND_BOTTOM_PADDING_DP = 5;
    public static final int LAND_COMPACT_BOTTOM_PADDING_DP = 10;
    public static final int DETAIL_BTN_SIZE_DP = 36;
    public static final int DETAIL_BTN_COMPACT_SIZE_DP = 34;
    public static final float PINCH_OPEN_DETAIL_SCALE = 0.80f;
    public static final float PINCH_EXIT_SPLIT_SCALE = 1.25f;
    public static final int PINCH_MIN_SPAN_DELTA_DP = 28;
    public static final long PINCH_COOLDOWN_MS = 500L;
    public static final int PINCH_ACTION_NONE = 0;
    public static final int PINCH_ACTION_OPEN_DETAIL = 1;
    public static final int PINCH_ACTION_EXIT_SPLIT = 2;

    public static int landscapeBottomPaddingDp(boolean compact) {
        return compact ? LAND_COMPACT_BOTTOM_PADDING_DP : LAND_BOTTOM_PADDING_DP;
    }

    public static int detailButtonSizeDp(boolean compact) {
        return compact ? DETAIL_BTN_COMPACT_SIZE_DP : DETAIL_BTN_SIZE_DP;
    }

    public static boolean canAcceptPinchGesture(
            boolean touchLocked, boolean textExpanded, boolean holdVisible, boolean scrubbing) {
        return !touchLocked && !textExpanded && !holdVisible && !scrubbing;
    }

    public static boolean isPinchCooldownElapsed(long lastTriggerMs, long nowMs) {
        return lastTriggerMs <= 0L || nowMs - lastTriggerMs >= PINCH_COOLDOWN_MS;
    }

    public static int evaluatePinchAction(
            float cumulativeScale,
            float startSpanPx,
            float currentSpanPx,
            float minSpanDeltaPx,
            boolean splitActive,
            boolean hasDetail) {
        if (startSpanPx <= 0f || currentSpanPx <= 0f || minSpanDeltaPx < 0f) {
            return PINCH_ACTION_NONE;
        }
        if (!splitActive && hasDetail
                && cumulativeScale <= PINCH_OPEN_DETAIL_SCALE
                && (startSpanPx - currentSpanPx) >= minSpanDeltaPx) {
            return PINCH_ACTION_OPEN_DETAIL;
        }
        if (splitActive
                && cumulativeScale >= PINCH_EXIT_SPLIT_SCALE
                && (currentSpanPx - startSpanPx) >= minSpanDeltaPx) {
            return PINCH_ACTION_EXIT_SPLIT;
        }
        return PINCH_ACTION_NONE;
    }

    private static final int SURFACE_FILL = 0x8816181C;
    private static final int SURFACE_STROKE = 0x33FFFFFF;
    private static final int RIPPLE_COLOR = 0x33FFFFFF;
    private static final int LIKE_PINK = 0xFFFF3B6B;
    private static final int DARK_LINK_COLOR = 0xFF7CC4FF;
    private static final int EXPANDED_SCRIM_COLOR = 0xB8000000;

    public interface Host {
        boolean isPlaying();
        boolean isCompleted();
        boolean isMuted();
        void toggleMute();
        boolean isSpeedSupported();
        String speedText();
        void onSpeedClick();
        void onPlayPauseOrReplay();
        void onFloatWindow();
        void onMore();
        void onDetail();
        boolean isDetailSplitActive();
        void onExitDetailSplit();
        boolean isTouchLocked();
        void onBack();
        boolean hasDetail();
        boolean hasLike();
        boolean isLiked();
        int likeCount();
        String likeCountText();
        void onLikeToggle();
        String authorName();
        View createAvatarView();
        CharSequence statusText(TextView target);
        String publishTime();
        void syncProgress();
        void onChromeVisibilityChanged(boolean visible);
    }

    /**
     * Centralized surface styling for all frosted circular buttons and pills.
     * Delegates to Group B ({@link VideoGlass#applySurface(View)}) for live frosted backdrop.
     */
    public static void applySurface(View view) {
        VideoGlass.applySurface(view);
    }

    public static PlayerChrome install(
            Activity activity,
            ViewGroup root,
            View timeBar,
            TextView posSource,
            TextView durSource,
            TextView speedSource,
            Host host) {
        if (activity == null || root == null || host == null) return null;
        return new PlayerChrome(activity, root, timeBar, posSource, durSource, speedSource, host);
    }

    private final Activity activity;
    private final Host host;
    private final float density;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<View> surfaceViews = new ArrayList<>();

    private final FrameLayout overlayRoot;
    private final FrameLayout chromeLayer;
    private final View timeBar;
    private final TextView posSource;
    private final TextView durSource;
    private final TextView speedSource;
    private final View avatarView;

    // Landscape views
    private final FrameLayout landContainer;
    private final View landTopBar;
    private final ImageView landBackBtn;
    private final LinearLayout landRightCapsule;
    private final LinearLayout landBottomBlock;
    private final LinearLayout landTextCol;
    private final FrameLayout landAvatarSlot;
    private final View landAuthorRow;
    private final TextView landAuthorText;
    private final TextView landCaptionText;
    private final LinearLayout landPillsRow;
    private final LinearLayout landLikePill;
    private final ImageView landLikeIcon;
    private final TextView landLikeText;
    private final ImageView landDetailBtn;
    private final ImageView landPlayBtn;
    private final FrameLayout landTimeBarSlot;
    private final TextView landTimeText;
    private final TextView landSpeedBtn;
    private final ImageView landMuteBtn;
    private final ImageView landFloatBtn;
    private final ImageView landMoreBtn;

    // Portrait views
    private final FrameLayout portContainer;
    private final View portTopBar;
    private final LinearLayout portBottomBlock;
    private final FrameLayout portAvatarSlot;
    private final View portAuthorRow;
    private final TextView portAuthorText;
    private final TextView portCaptionText;
    private final LinearLayout portPillsRow;
    private final LinearLayout portLikePill;
    private final ImageView portLikeIcon;
    private final TextView portLikeText;
    private final ImageView portDetailBtn;
    private final FrameLayout portTimeBarSlot;
    private final ImageView portPlayBtn;
    private final TextView portTimeText;
    private final TextView portSpeedBtn;
    private final ImageView portMuteBtn;
    private final ImageView portFloatBtn;
    private final ImageView portMoreBtn;

    // Portrait expanded text scrim (3.3)
    private final FrameLayout expandedScrim;
    private final ScrollView expandedScroll;
    private final LinearLayout expandedContent;
    private final View expandedAuthorRow;
    private final FrameLayout expandedAvatarSlot;
    private final TextView expandedAuthorText;
    private final TextView expandedBodyText;
    private final TextView expandedTimeText;

    private View.OnClickListener customMoreListener;
    private boolean landscape;
    private boolean compactLandscape;
    private boolean shown;
    private boolean playing;
    private boolean completed;
    private boolean scrubbing;
    private boolean textExpanded;
    private boolean holdVisible;
    private boolean windowFocused = true;
    private boolean detailSplitActive;
    private boolean destroyed;

    private final ScaleGestureDetector scaleDetector;
    private boolean dispatchingSyntheticCancel;
    private boolean multiTouchActive;
    private boolean pinchTriggered;
    private float pinchStartSpan;
    private float pinchCumulativeScale = 1f;
    private long lastPinchTriggerMs;
    private long pendingCancelTapDeadlineMs;

    private int insetTopVis, insetTopStable, insetBottomStable, insetLeft, insetRight;
    private int cutoutTop, cutoutBottom, cutoutLeft, cutoutRight;

    private View swipeSlidingChild;
    private boolean preDrawAttached;

    private final Runnable refreshSplitButtonTask = this::refreshDetailSplitButton;

    private final Runnable splitStateListener = () -> {
        if (destroyed) return;
        refreshDetailSplitButton();
        handler.removeCallbacks(refreshSplitButtonTask);
        handler.post(refreshSplitButtonTask);
    };

    private final TextWatcher timeWatcher = new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        @Override public void afterTextChanged(Editable s) { updateTimeDisplay(); }
    };

    private final TextWatcher speedWatcher = new TextWatcher() {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        @Override public void afterTextChanged(Editable s) { refreshSpeed(); }
    };

    private final Runnable autoHideRunnable = () -> {
        if (shown && canAutoHide()) hide();
    };

    private final Runnable progressTickRunnable = new Runnable() {
        @Override public void run() {
            if (destroyed || !shown) return;
            if (!scrubbing) {
                host.syncProgress();
                updateTimeDisplay();
            }
            boolean nowPlaying = host.isPlaying();
            if (nowPlaying != playing) {
                playing = nowPlaying;
                if (playing) scheduleAutoHideIfNeeded();
                else cancelAutoHide();
            }
            refreshMute();
            refreshPlayButton();
            handler.postDelayed(this, TICK_MS);
        }
    };

    private final ViewTreeObserver.OnPreDrawListener swipeFadeListener = this::onSwipePreDraw;

    private boolean onSwipePreDraw() {
        if (!shown || destroyed) return true;
        View sliding = findSwipeSlidingChild();
        if (sliding != null) {
            int dx = Math.abs(sliding.getLeft());
            int dy = Math.abs(sliding.getTop());
            if (dx > 0 || dy > 0) {
                float denom = Math.max(1f, sliding.getWidth() * 0.25f);
                float progress = Math.min(1f, Math.max(dx, dy) / denom);
                chromeLayer.setAlpha(1f - progress);
            } else if (chromeLayer.getAlpha() < 0.99f && !chromeLayer.hasTransientState()) {
                chromeLayer.setAlpha(1f);
            }
        }
        return true;
    }

    private PlayerChrome(
            Activity activity,
            ViewGroup root,
            View timeBar,
            TextView posSource,
            TextView durSource,
            TextView speedSource,
            Host host) {
        this.activity = activity;
        this.host = host;
        this.density = activity.getResources().getDisplayMetrics().density;
        this.timeBar = timeBar;
        this.posSource = posSource;
        this.durSource = durSource;
        this.speedSource = speedSource;

        overlayRoot = new OverlayRoot(activity);
        overlayRoot.setClickable(false);
        overlayRoot.setFocusable(false);
        overlayRoot.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        chromeLayer = new FrameLayout(activity);
        chromeLayer.setClickable(false);
        chromeLayer.setFocusable(false);
        chromeLayer.setVisibility(View.GONE);
        chromeLayer.setAlpha(0f);
        overlayRoot.addView(chromeLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        avatarView = prepareAvatarView(host.createAvatarView());

        // --- Landscape layout (Section 3.1) ---
        landContainer = new FrameLayout(activity);
        landContainer.setClickable(false);
        chromeLayer.addView(landContainer, matchParent());

        View landTopScrim = new View(activity);
        landTopScrim.setBackground(verticalGradient(0x5A000000, 0x00000000));
        landContainer.addView(landTopScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(88), Gravity.TOP));

        View landBottomScrim = new View(activity);
        landBottomScrim.setBackground(verticalGradient(0x00000000, 0xB8000000));
        landContainer.addView(landBottomScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(180), Gravity.BOTTOM));

        FrameLayout landTop = new FrameLayout(activity);
        landTop.setClickable(false);
        landTopBar = landTop;
        landContainer.addView(landTop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        landBackBtn = createCircleIconButton(IconDrawable.BACK, "返回", v -> {
            onUserInteraction();
            host.onBack();
        });
        landTop.addView(landBackBtn, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.START | Gravity.CENTER_VERTICAL));

        landRightCapsule = new LinearLayout(activity);
        landRightCapsule.setOrientation(LinearLayout.HORIZONTAL);
        landRightCapsule.setGravity(Gravity.CENTER_VERTICAL);
        landRightCapsule.setPadding(dp(6), 0, dp(6), 0);
        registerSurface(landRightCapsule);
        landTop.addView(landRightCapsule, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(40), Gravity.END | Gravity.CENTER_VERTICAL));

        landSpeedBtn = createSpeedButton();
        landMuteBtn = createCapsuleIconButton(IconDrawable.SOUND_ON, "静音", v -> {
            onUserInteraction();
            host.toggleMute();
            refreshMute();
        });
        landFloatBtn = createCapsuleIconButton(IconDrawable.FLOAT_WIN, "悬浮窗", v -> {
            onUserInteraction();
            host.onFloatWindow();
        });
        landMoreBtn = createCapsuleIconButton(IconDrawable.MORE, "更多", this::handleMoreClick);
        landRightCapsule.addView(landSpeedBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
        landRightCapsule.addView(landMuteBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));
        landRightCapsule.addView(landFloatBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));
        landRightCapsule.addView(landMoreBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        landBottomBlock = new LinearLayout(activity);
        landBottomBlock.setOrientation(LinearLayout.VERTICAL);
        landBottomBlock.setClickable(false);
        landContainer.addView(landBottomBlock, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        LinearLayout landInfoRow = new LinearLayout(activity);
        landInfoRow.setOrientation(LinearLayout.HORIZONTAL);
        landInfoRow.setGravity(Gravity.BOTTOM);
        LinearLayout.LayoutParams landInfoLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        landInfoLp.bottomMargin = dp(8);
        landBottomBlock.addView(landInfoRow, landInfoLp);

        landTextCol = new LinearLayout(activity);
        landTextCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams landTextColLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        landTextColLp.rightMargin = dp(12);
        landInfoRow.addView(landTextCol, landTextColLp);

        LinearLayout landAuthor = new LinearLayout(activity);
        landAuthor.setOrientation(LinearLayout.HORIZONTAL);
        landAuthor.setGravity(Gravity.CENTER_VERTICAL);
        landAuthorRow = landAuthor;
        landTextCol.addView(landAuthor, wrapBoth());

        landAvatarSlot = createAvatarSlot(dp(28));
        landAuthor.addView(landAvatarSlot, new LinearLayout.LayoutParams(dp(28), dp(28)));

        landAuthorText = createAuthorTextView(14f);
        LinearLayout.LayoutParams landNameLp = wrapBoth();
        landNameLp.leftMargin = dp(8);
        landAuthor.addView(landAuthorText, landNameLp);

        landCaptionText = createPreviewTextView(13f, 1);
        LinearLayout.LayoutParams landCapLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        landCapLp.topMargin = dp(4);
        landTextCol.addView(landCaptionText, landCapLp);

        landPillsRow = new LinearLayout(activity);
        landPillsRow.setOrientation(LinearLayout.HORIZONTAL);
        landPillsRow.setGravity(Gravity.CENTER_VERTICAL);
        landInfoRow.addView(landPillsRow, wrapBoth());

        landLikeIcon = new ImageView(activity);
        landLikeText = createPillTextView();
        landLikePill = createActionPill(landLikeIcon, landLikeText, "点赞", v -> handleLikeClick());
        landPillsRow.addView(landLikePill, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));

        landDetailBtn = createDetailCircleButton();
        int landDetailSize = dp(DETAIL_BTN_SIZE_DP);
        LinearLayout.LayoutParams landDetailLp = new LinearLayout.LayoutParams(landDetailSize, landDetailSize);
        landDetailLp.leftMargin = dp(8);
        landPillsRow.addView(landDetailBtn, landDetailLp);

        LinearLayout landCtrlRow = new LinearLayout(activity);
        landCtrlRow.setOrientation(LinearLayout.HORIZONTAL);
        landCtrlRow.setGravity(Gravity.CENTER_VERTICAL);
        landBottomBlock.addView(landCtrlRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        landPlayBtn = createPlainIconButton(IconDrawable.PAUSE, "暂停", v -> handlePlayPauseClick());
        landCtrlRow.addView(landPlayBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        landTimeBarSlot = new FrameLayout(activity);
        LinearLayout.LayoutParams landBarLp = new LinearLayout.LayoutParams(0, dp(28), 1f);
        landBarLp.leftMargin = dp(6);
        landBarLp.rightMargin = dp(8);
        landCtrlRow.addView(landTimeBarSlot, landBarLp);

        landTimeText = createTimeTextView();
        landCtrlRow.addView(landTimeText, wrapBoth());

        // --- Portrait layout (Section 3.2 & 3.3) ---
        portContainer = new FrameLayout(activity);
        portContainer.setClickable(false);
        chromeLayer.addView(portContainer, matchParent());

        View portTopScrim = new View(activity);
        portTopScrim.setBackground(verticalGradient(0x52000000, 0x00000000));
        portContainer.addView(portTopScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(96), Gravity.TOP));

        View portBottomScrim = new View(activity);
        portBottomScrim.setBackground(verticalGradient(0x00000000, 0xC8000000));
        portContainer.addView(portBottomScrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(260), Gravity.BOTTOM));

        // Expanded text scrim sits underneath top bar & bottom controls so both stay visible.
        expandedScrim = new FrameLayout(activity);
        expandedScrim.setBackgroundColor(EXPANDED_SCRIM_COLOR);
        expandedScrim.setVisibility(View.GONE);
        expandedScrim.setAlpha(0f);
        expandedScrim.setClickable(true);
        expandedScrim.setOnClickListener(v -> collapseExpandedText());
        portContainer.addView(expandedScrim, matchParent());

        expandedScroll = new ScrollView(activity);
        expandedScroll.setVerticalScrollBarEnabled(false);
        expandedScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        expandedScroll.setFillViewport(true);
        expandedScrim.addView(expandedScroll, matchParent());

        expandedContent = new LinearLayout(activity);
        expandedContent.setOrientation(LinearLayout.VERTICAL);
        expandedContent.setGravity(Gravity.BOTTOM);
        expandedContent.setClickable(true);
        expandedContent.setOnClickListener(v -> collapseExpandedText());
        expandedScroll.addView(expandedContent, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout expAuthor = new LinearLayout(activity);
        expAuthor.setOrientation(LinearLayout.HORIZONTAL);
        expAuthor.setGravity(Gravity.CENTER_VERTICAL);
        expandedAuthorRow = expAuthor;
        LinearLayout.LayoutParams expAuthorLp = wrapBoth();
        expAuthorLp.bottomMargin = dp(10);
        expandedContent.addView(expAuthor, expAuthorLp);

        expandedAvatarSlot = createAvatarSlot(dp(34));
        expAuthor.addView(expandedAvatarSlot, new LinearLayout.LayoutParams(dp(34), dp(34)));

        expandedAuthorText = createAuthorTextView(15f);
        LinearLayout.LayoutParams expNameLp = wrapBoth();
        expNameLp.leftMargin = dp(8);
        expAuthor.addView(expandedAuthorText, expNameLp);

        expandedBodyText = new TextView(activity);
        expandedBodyText.setTextColor(0xF5FFFFFF);
        expandedBodyText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        expandedBodyText.setLineSpacing(0f, 1.32f);
        expandedBodyText.setHighlightColor(0x337CC4FF);
        expandedBodyText.setOnTouchListener(new ExpandedTextTouchListener());
        expandedContent.addView(expandedBodyText, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        expandedTimeText = new TextView(activity);
        expandedTimeText.setTextColor(0xA6FFFFFF);
        expandedTimeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams expTimeLp = wrapBoth();
        expTimeLp.topMargin = dp(10);
        expandedContent.addView(expandedTimeText, expTimeLp);

        FrameLayout portTop = new FrameLayout(activity);
        portTop.setClickable(false);
        portTopBar = portTop;
        portContainer.addView(portTop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        ImageView portBack = createCircleIconButton(IconDrawable.BACK, "返回", v -> {
            onUserInteraction();
            if (!handleBackPressed()) host.onBack();
        });
        portTop.addView(portBack, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.START | Gravity.CENTER_VERTICAL));

        portMoreBtn = createCircleIconButton(IconDrawable.MORE, "更多", this::handleMoreClick);
        portTop.addView(portMoreBtn, new FrameLayout.LayoutParams(dp(40), dp(40), Gravity.END | Gravity.CENTER_VERTICAL));

        portBottomBlock = new LinearLayout(activity);
        portBottomBlock.setOrientation(LinearLayout.VERTICAL);
        portBottomBlock.setClickable(false);
        portContainer.addView(portBottomBlock, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        LinearLayout portAuthor = new LinearLayout(activity);
        portAuthor.setOrientation(LinearLayout.HORIZONTAL);
        portAuthor.setGravity(Gravity.CENTER_VERTICAL);
        portAuthorRow = portAuthor;
        LinearLayout.LayoutParams portAuthorLp = wrapBoth();
        portAuthorLp.bottomMargin = dp(6);
        portBottomBlock.addView(portAuthor, portAuthorLp);

        portAvatarSlot = createAvatarSlot(dp(32));
        portAuthor.addView(portAvatarSlot, new LinearLayout.LayoutParams(dp(32), dp(32)));

        portAuthorText = createAuthorTextView(15f);
        LinearLayout.LayoutParams portNameLp = wrapBoth();
        portNameLp.leftMargin = dp(8);
        portAuthor.addView(portAuthorText, portNameLp);

        portCaptionText = createPreviewTextView(14f, 2);
        portCaptionText.setLineSpacing(0f, 1.2f);
        portCaptionText.setClickable(true);
        portCaptionText.setOnClickListener(v -> expandText());
        LinearLayout.LayoutParams portCapLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        portCapLp.bottomMargin = dp(10);
        portBottomBlock.addView(portCaptionText, portCapLp);

        portPillsRow = new LinearLayout(activity);
        portPillsRow.setOrientation(LinearLayout.HORIZONTAL);
        portPillsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams portPillsLp = wrapBoth();
        portPillsLp.bottomMargin = dp(10);
        portBottomBlock.addView(portPillsRow, portPillsLp);

        portLikeIcon = new ImageView(activity);
        portLikeText = createPillTextView();
        portLikePill = createActionPill(portLikeIcon, portLikeText, "点赞", v -> handleLikeClick());
        portPillsRow.addView(portLikePill, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));

        portDetailBtn = createDetailCircleButton();
        int portDetailSize = dp(DETAIL_BTN_SIZE_DP);
        LinearLayout.LayoutParams portDetailLp = new LinearLayout.LayoutParams(portDetailSize, portDetailSize);
        portDetailLp.leftMargin = dp(10);
        portPillsRow.addView(portDetailBtn, portDetailLp);

        portTimeBarSlot = new FrameLayout(activity);
        LinearLayout.LayoutParams portBarLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(28));
        portBarLp.bottomMargin = dp(2);
        portBottomBlock.addView(portTimeBarSlot, portBarLp);

        LinearLayout portCtrlRow = new LinearLayout(activity);
        portCtrlRow.setOrientation(LinearLayout.HORIZONTAL);
        portCtrlRow.setGravity(Gravity.CENTER_VERTICAL);
        portBottomBlock.addView(portCtrlRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        portPlayBtn = createPlainIconButton(IconDrawable.PAUSE, "暂停", v -> handlePlayPauseClick());
        portCtrlRow.addView(portPlayBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));

        portTimeText = createTimeTextView();
        LinearLayout.LayoutParams portTimeLp = wrapBoth();
        portTimeLp.leftMargin = dp(6);
        portCtrlRow.addView(portTimeText, portTimeLp);

        View spacer = new View(activity);
        portCtrlRow.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        portSpeedBtn = createSpeedButton();
        portMuteBtn = createPlainIconButton(IconDrawable.SOUND_ON, "静音", v -> {
            onUserInteraction();
            host.toggleMute();
            refreshMute();
        });
        portFloatBtn = createPlainIconButton(IconDrawable.FLOAT_WIN, "悬浮窗", v -> {
            onUserInteraction();
            host.onFloatWindow();
        });
        portCtrlRow.addView(portSpeedBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));
        LinearLayout.LayoutParams iconGapLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        iconGapLp.leftMargin = dp(4);
        portCtrlRow.addView(portMuteBtn, iconGapLp);
        LinearLayout.LayoutParams iconGapLp2 = new LinearLayout.LayoutParams(dp(36), dp(36));
        iconGapLp2.leftMargin = dp(4);
        portCtrlRow.addView(portFloatBtn, iconGapLp2);

        // Wire scrubber touch listener (non-consuming) so dragging pauses auto-hide.
        if (timeBar != null) {
            timeBar.setPadding(0, timeBar.getPaddingTop(), 0, timeBar.getPaddingBottom());
            timeBar.setOnTouchListener((v, event) -> {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    scrubbing = true;
                    cancelAutoHide();
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    scrubbing = false;
                    scheduleAutoHideIfNeeded();
                    handler.post(() -> {
                        if (!destroyed && shown) {
                            host.syncProgress();
                            updateTimeDisplay();
                        }
                    });
                }
                return false;
            });
        }

        scaleDetector = new ScaleGestureDetector(activity, new PinchListener());
        if (Build.VERSION.SDK_INT >= 19) {
            scaleDetector.setQuickScaleEnabled(false);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            scaleDetector.setStylusScaleEnabled(false);
        }

        if (posSource != null) posSource.addTextChangedListener(timeWatcher);
        if (durSource != null) durSource.addTextChangedListener(timeWatcher);
        if (speedSource != null) speedSource.addTextChangedListener(speedWatcher);

        bindMetadata();
        refreshLike();
        refreshMute();
        refreshSpeed();
        updateTimeDisplay();

        int insertIndex = root.getChildCount();
        if (insertIndex > 0 && root.getChildAt(insertIndex - 1) instanceof android.view.ViewStub) {
            insertIndex--;
        }
        root.addView(overlayRoot, insertIndex);
        installInsetsAndLayoutWatchers();

        int initW = Math.round(activity.getResources().getDisplayMetrics().widthPixels / density);
        int initH = Math.round(activity.getResources().getDisplayMetrics().heightPixels / density);
        boolean initLand = useLandscapeLayout(initW, initH, Embedding.isEmbedded(activity));
        applyMode(initLand, true);
        applyCompactLandscape(initLand && useCompactLandscape(initW), true);
        Embedding.registerPlayerDetailSplitListener(splitStateListener);
        refreshDetailSplitButton();
    }

    public List<View> getSurfaceViews() {
        return Collections.unmodifiableList(surfaceViews);
    }

    public boolean isShown() {
        return shown;
    }

    public void setHoldVisible(boolean hold) {
        holdVisible = hold;
        if (hold) cancelAutoHide();
        else scheduleAutoHideIfNeeded();
    }

    public void setMoreClickListener(View.OnClickListener listener) {
        customMoreListener = listener;
    }

    public void onSingleTap() {
        if (destroyed) return;
        if (multiTouchActive) {
            pendingCancelTapDeadlineMs = 0L;
            return;
        }
        if (pendingCancelTapDeadlineMs > 0L) {
            long deadline = pendingCancelTapDeadlineMs;
            pendingCancelTapDeadlineMs = 0L;
            if (SystemClock.uptimeMillis() <= deadline) {
                return;
            }
        }
        if (textExpanded) {
            collapseExpandedText();
            return;
        }
        if (shown) hide();
        else show();
    }

    public boolean onActivityTouchEvent(MotionEvent ev) {
        if (destroyed || ev == null || dispatchingSyntheticCancel) return false;
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            resetPinchState();
            scaleDetector.onTouchEvent(ev);
            return false;
        }
        if (!multiTouchActive) {
            if (action == MotionEvent.ACTION_POINTER_DOWN || ev.getPointerCount() >= 2) {
                if (!canAcceptPinchGesture(host.isTouchLocked(), textExpanded, holdVisible, scrubbing)) {
                    return false;
                }
                if (!host.hasDetail() && !host.isDetailSplitActive()) {
                    return false;
                }
                multiTouchActive = true;
                pinchTriggered = false;
                pinchStartSpan = pointerSpan(ev);
                pinchCumulativeScale = 1f;
                sendSyntheticCancel(ev);
                scaleDetector.onTouchEvent(ev);
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                scaleDetector.onTouchEvent(ev);
            }
            return false;
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN && !pinchTriggered) {
            pinchStartSpan = pointerSpan(ev);
            pinchCumulativeScale = 1f;
        }
        scaleDetector.onTouchEvent(ev);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            resetPinchState();
        }
        return true;
    }

    public void onResume() {
        if (destroyed) return;
        resetPinchState();
        refreshDetailSplitButton();
    }

    public void refreshDetailSplitButton() {
        if (destroyed) return;
        boolean active = host.isDetailSplitActive();
        detailSplitActive = active;
        int iconType = active ? IconDrawable.EXPAND_FULLSCREEN : IconDrawable.DETAIL;
        String desc = active ? "全屏观看" : "查看微博详情";
        landDetailBtn.setImageDrawable(new IconDrawable(iconType, Color.WHITE, density));
        landDetailBtn.setContentDescription(desc);
        portDetailBtn.setImageDrawable(new IconDrawable(iconType, Color.WHITE, density));
        portDetailBtn.setContentDescription(desc);
    }

    public void show() {
        if (destroyed) return;
        playing = host.isPlaying();
        completed = host.isCompleted();
        host.syncProgress();
        updateTimeDisplay();
        refreshPlayButton();
        refreshMute();
        refreshSpeed();
        refreshDetailSplitButton();
        refreshLike();

        shown = true;
        chromeLayer.animate().cancel();
        chromeLayer.setVisibility(View.VISIBLE);
        chromeLayer.animate().alpha(1f).setDuration(FADE_MS).start();
        host.onChromeVisibilityChanged(true);
        attachSwipeFadeObserver();
        startProgressTicker();
        scheduleAutoHideIfNeeded();
    }

    public void hide() {
        if (destroyed) return;
        if (textExpanded) collapseExpandedTextImmediate();
        shown = false;
        cancelAutoHide();
        stopProgressTicker();
        detachSwipeFadeObserver();
        host.onChromeVisibilityChanged(false);
        chromeLayer.animate().cancel();
        chromeLayer.animate().alpha(0f).setDuration(FADE_MS).withEndAction(() -> {
            if (!shown && !destroyed) chromeLayer.setVisibility(View.GONE);
        }).start();
    }

    public void onPlaybackStateChanged(int state) {
        if (destroyed) return;
        completed = (state == 6);
        playing = (state == 4);
        refreshPlayButton();
        if (shown) {
            host.syncProgress();
            updateTimeDisplay();
            if (playing) {
                startProgressTicker();
                scheduleAutoHideIfNeeded();
            } else {
                cancelAutoHide();
            }
        }
    }

    public void refreshLike() {
        boolean showLike = host.hasLike();
        boolean showDetail = host.hasDetail() || detailSplitActive;
        boolean liked = showLike && host.isLiked();
        String label = formatLikeLabel(host.likeCount(), host.likeCountText());

        int likeVis = showLike ? View.VISIBLE : View.GONE;
        int detailVis = showDetail ? View.VISIBLE : View.GONE;
        int rowVis = (showLike || showDetail) ? View.VISIBLE : View.GONE;

        landLikePill.setVisibility(likeVis);
        portLikePill.setVisibility(likeVis);
        landDetailBtn.setVisibility(detailVis);
        portDetailBtn.setVisibility(detailVis);
        landPillsRow.setVisibility(rowVis);
        portPillsRow.setVisibility(rowVis);

        // Adjust left margin on Detail button when Like pill is absent.
        ((LinearLayout.LayoutParams) landDetailBtn.getLayoutParams()).leftMargin = showLike ? dp(compactLandscape ? 6 : 8) : 0;
        ((LinearLayout.LayoutParams) portDetailBtn.getLayoutParams()).leftMargin = showLike ? dp(10) : 0;

        if (showLike) {
            int heartType = liked ? IconDrawable.HEART_FILLED : IconDrawable.HEART_OUTLINE;
            int heartColor = liked ? LIKE_PINK : Color.WHITE;
            landLikeIcon.setImageDrawable(new IconDrawable(heartType, heartColor, density));
            portLikeIcon.setImageDrawable(new IconDrawable(heartType, heartColor, density));
            landLikeText.setText(label);
            portLikeText.setText(label);
        }
    }

    public void refreshMute() {
        boolean muted = host.isMuted();
        int type = muted ? IconDrawable.SOUND_OFF : IconDrawable.SOUND_ON;
        String desc = muted ? "取消静音" : "静音";
        landMuteBtn.setImageDrawable(new IconDrawable(type, Color.WHITE, density));
        landMuteBtn.setContentDescription(desc);
        portMuteBtn.setImageDrawable(new IconDrawable(type, Color.WHITE, density));
        portMuteBtn.setContentDescription(desc);
    }

    public void refreshSpeed() {
        boolean supported = host.isSpeedSupported();
        int vis = supported ? View.VISIBLE : View.GONE;
        landSpeedBtn.setVisibility(vis);
        portSpeedBtn.setVisibility(vis);
        if (supported) {
            String text = formatSpeedLabel(host.speedText());
            landSpeedBtn.setText(text);
            portSpeedBtn.setText(text);
        }
    }

    public void onWindowFocusChanged(boolean hasFocus) {
        windowFocused = hasFocus;
        refreshDetailSplitButton();
        if (!hasFocus && !Embedding.isEmbedded(activity)) cancelAutoHide();
        else scheduleAutoHideIfNeeded();
    }

    public boolean handleBackPressed() {
        if (textExpanded) {
            collapseExpandedText();
            return true;
        }
        return false;
    }

    public boolean consumeBackKey(KeyEvent event) {
        if (event == null || event.getKeyCode() != KeyEvent.KEYCODE_BACK || !textExpanded) {
            return false;
        }
        int action = event.getAction();
        if (action == KeyEvent.ACTION_DOWN) return true;
        if (action == KeyEvent.ACTION_UP) {
            if (!event.isCanceled()) collapseExpandedText();
            return true;
        }
        return false;
    }

    public void onDestroy() {
        destroyed = true;
        Embedding.unregisterPlayerDetailSplitListener(splitStateListener);
        handler.removeCallbacks(refreshSplitButtonTask);
        cancelAutoHide();
        stopProgressTicker();
        detachSwipeFadeObserver();
        if (posSource != null) posSource.removeTextChangedListener(timeWatcher);
        if (durSource != null) durSource.removeTextChangedListener(timeWatcher);
        if (speedSource != null) speedSource.removeTextChangedListener(speedWatcher);
    }

    private void bindMetadata() {
        String author = host.authorName();
        boolean hasAuthor = !TextUtils.isEmpty(author);
        int authorVis = hasAuthor ? View.VISIBLE : View.GONE;
        landAuthorRow.setVisibility(authorVis);
        portAuthorRow.setVisibility(authorVis);
        expandedAuthorRow.setVisibility(authorVis);
        if (hasAuthor) {
            landAuthorText.setText(author);
            portAuthorText.setText(author);
            expandedAuthorText.setText(author);
        }

        CharSequence rawText = host.statusText(expandedBodyText);
        CharSequence preview = buildPreviewText(rawText);
        boolean hasCaption = !TextUtils.isEmpty(preview);
        landCaptionText.setVisibility(hasCaption ? View.VISIBLE : View.GONE);
        portCaptionText.setVisibility(hasCaption ? View.VISIBLE : View.GONE);
        if (hasCaption) {
            landCaptionText.setText(preview);
            portCaptionText.setText(preview);
            expandedBodyText.setText(buildExpandedText(rawText));
        }

        String pubTime = host.publishTime();
        boolean hasTime = !TextUtils.isEmpty(pubTime);
        expandedTimeText.setVisibility(hasTime ? View.VISIBLE : View.GONE);
        if (hasTime) expandedTimeText.setText(pubTime);
    }

    private void installInsetsAndLayoutWatchers() {
        overlayRoot.setOnApplyWindowInsetsListener((v, insets) -> {
            updateInsets(insets);
            applyInsets();
            return insets;
        });
        overlayRoot.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int w = r - l;
            int h = b - t;
            if (w > 0 && h > 0) {
                syncWindowSize(Math.round(w / density), Math.round(h / density));
            }
        });
        overlayRoot.requestApplyInsets();
    }

    private void syncWindowSize(int widthDp, int heightDp) {
        if (destroyed || widthDp <= 0 || heightDp <= 0) return;
        boolean nextLand = useLandscapeLayout(widthDp, heightDp, Embedding.isEmbedded(activity));
        boolean nextCompact = nextLand && useCompactLandscape(widthDp);
        if (nextLand != landscape) applyMode(nextLand, false);
        else if (textExpanded) updateExpandedPadding();
        applyCompactLandscape(nextCompact, false);
        refreshDetailSplitButton();
    }

    private void applyCompactLandscape(boolean compact, boolean force) {
        if (!force && compactLandscape == compact) return;
        compactLandscape = compact;

        int topBtnSize = dp(compact ? 36 : 40);
        int backPad = dp(compact ? 8 : 9);
        ViewGroup.LayoutParams backLp = landBackBtn.getLayoutParams();
        backLp.width = topBtnSize;
        backLp.height = topBtnSize;
        landBackBtn.setLayoutParams(backLp);
        landBackBtn.setPadding(backPad, backPad, backPad, backPad);

        ViewGroup.LayoutParams capLp = landRightCapsule.getLayoutParams();
        capLp.height = topBtnSize;
        landRightCapsule.setLayoutParams(capLp);
        int capPad = dp(compact ? 4 : 6);
        landRightCapsule.setPadding(capPad, 0, capPad, 0);

        int capIconSize = dp(compact ? 32 : 36);
        int capIconPad = dp(compact ? 6 : 8);
        landSpeedBtn.setMinWidth(capIconSize);
        landSpeedBtn.setPadding(dp(compact ? 5 : 8), 0, dp(compact ? 5 : 8), 0);
        ViewGroup.LayoutParams speedLp = landSpeedBtn.getLayoutParams();
        speedLp.height = capIconSize;
        landSpeedBtn.setLayoutParams(speedLp);
        for (ImageView btn : new ImageView[]{landMuteBtn, landFloatBtn, landMoreBtn}) {
            ViewGroup.LayoutParams lp = btn.getLayoutParams();
            lp.width = capIconSize;
            lp.height = capIconSize;
            btn.setLayoutParams(lp);
            btn.setPadding(capIconPad, capIconPad, capIconPad, capIconPad);
        }

        LinearLayout.LayoutParams textLp = (LinearLayout.LayoutParams) landTextCol.getLayoutParams();
        textLp.rightMargin = dp(compact ? 8 : 12);
        landTextCol.setLayoutParams(textLp);

        int pillH = dp(compact ? 34 : 36);
        int pillPadL = dp(compact ? 10 : 12);
        int pillPadR = dp(compact ? 10 : 13);
        ViewGroup.LayoutParams likeLp = landLikePill.getLayoutParams();
        likeLp.height = pillH;
        landLikePill.setLayoutParams(likeLp);
        landLikePill.setPadding(pillPadL, 0, pillPadR, 0);

        int detailSize = dp(detailButtonSizeDp(compact));
        int detailPad = dp(compact ? 7 : 8);
        LinearLayout.LayoutParams detailLp = (LinearLayout.LayoutParams) landDetailBtn.getLayoutParams();
        detailLp.width = detailSize;
        detailLp.height = detailSize;
        detailLp.leftMargin = landLikePill.getVisibility() == View.VISIBLE ? dp(compact ? 6 : 8) : 0;
        landDetailBtn.setLayoutParams(detailLp);
        landDetailBtn.setPadding(detailPad, detailPad, detailPad, detailPad);

        int playSize = dp(compact ? 32 : 36);
        int playPad = dp(compact ? 6 : 7);
        ViewGroup.LayoutParams playLp = landPlayBtn.getLayoutParams();
        playLp.width = playSize;
        playLp.height = playSize;
        landPlayBtn.setLayoutParams(playLp);
        landPlayBtn.setPadding(playPad, playPad, playPad, playPad);

        LinearLayout.LayoutParams barLp = (LinearLayout.LayoutParams) landTimeBarSlot.getLayoutParams();
        barLp.leftMargin = dp(compact ? 4 : 6);
        barLp.rightMargin = dp(compact ? 6 : 8);
        landTimeBarSlot.setLayoutParams(barLp);

        landTimeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 11.5f : 12f);
        applyInsets();
    }

    private void updateInsets(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            Insets sysVis = insets.getInsets(WindowInsets.Type.systemBars());
            Insets sysAll = insets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars());
            Insets cut = insets.getInsets(WindowInsets.Type.displayCutout());
            insetTopVis = sysVis.top;
            insetTopStable = sysAll.top;
            insetBottomStable = sysAll.bottom;
            insetLeft = sysAll.left;
            insetRight = sysAll.right;
            cutoutTop = cut.top;
            cutoutBottom = cut.bottom;
            cutoutLeft = cut.left;
            cutoutRight = cut.right;
        } else {
            insetTopVis = insets.getSystemWindowInsetTop();
            insetTopStable = insets.getStableInsetTop();
            insetBottomStable = AdaptiveWindow.bottomInset(insets, 0);
            insetLeft = insets.getStableInsetLeft();
            insetRight = insets.getStableInsetRight();
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout dc = insets.getDisplayCutout();
                if (dc != null) {
                    cutoutTop = dc.getSafeInsetTop();
                    cutoutBottom = dc.getSafeInsetBottom();
                    cutoutLeft = dc.getSafeInsetLeft();
                    cutoutRight = dc.getSafeInsetRight();
                } else {
                    cutoutTop = cutoutBottom = cutoutLeft = cutoutRight = 0;
                }
            }
        }
    }

    private void applyMode(boolean nextLandscape, boolean force) {
        if (!force && landscape == nextLandscape) return;
        landscape = nextLandscape;
        if (landscape && textExpanded) collapseExpandedTextImmediate();

        landContainer.setVisibility(landscape ? View.VISIBLE : View.GONE);
        portContainer.setVisibility(landscape ? View.GONE : View.VISIBLE);

        reparent(timeBar, landscape ? landTimeBarSlot : portTimeBarSlot,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(28), Gravity.CENTER_VERTICAL));

        placeAvatarInActiveSlot();
        applyInsets();
    }

    private void placeAvatarInActiveSlot() {
        if (avatarView == null) {
            landAvatarSlot.setVisibility(View.GONE);
            portAvatarSlot.setVisibility(View.GONE);
            expandedAvatarSlot.setVisibility(View.GONE);
            return;
        }
        landAvatarSlot.setVisibility(View.VISIBLE);
        portAvatarSlot.setVisibility(View.VISIBLE);
        expandedAvatarSlot.setVisibility(View.VISIBLE);
        FrameLayout target;
        if (landscape) target = landAvatarSlot;
        else if (textExpanded) target = expandedAvatarSlot;
        else target = portAvatarSlot;
        reparent(avatarView, target, matchParent());
    }

    private void applyInsets() {
        int padH = dp(compactLandscape ? 12 : 16);
        int leftSafe = Math.max(insetLeft, cutoutLeft);
        int rightSafe = Math.max(insetRight, cutoutRight);

        // Landscape: status bar stays hidden, respect camera cutout & side/bottom nav bars.
        int landTop = Math.max(cutoutTop, insetTopVis) + dp(12);
        int landBottom = Math.max(cutoutBottom, insetBottomStable) + dp(landscapeBottomPaddingDp(compactLandscape));
        int landSideL = leftSafe + padH;
        int landSideR = rightSafe + padH;
        landTopBar.setPadding(landSideL, landTop, landSideR, dp(8));
        landBottomBlock.setPadding(landSideL, 0, landSideR, landBottom);

        // Portrait: top bar sits stably below status bar / punch hole; bottom clears gesture bar.
        int portTop = Math.max(insetTopStable, cutoutTop) + dp(10);
        int portBottom = Math.max(insetBottomStable, cutoutBottom) + dp(12);
        int portSideL = leftSafe + dp(14);
        int portSideR = rightSafe + dp(14);
        portTopBar.setPadding(portSideL, portTop, portSideR, dp(8));
        portBottomBlock.setPadding(portSideL, 0, portSideR, portBottom);

        updateExpandedPadding();
    }

    private void updateExpandedPadding() {
        int portTop = Math.max(insetTopStable, cutoutTop) + dp(60);
        int portBottom = Math.max(insetBottomStable, cutoutBottom) + dp(12);
        int pillsAndCtrlH = dp(136);
        int bottomReserve = portBottom + pillsAndCtrlH;
        int sideL = Math.max(insetLeft, cutoutLeft) + dp(16);
        int sideR = Math.max(insetRight, cutoutRight) + dp(16);
        expandedContent.setPadding(sideL, portTop, sideR, bottomReserve);
    }

    private void expandText() {
        if (landscape || textExpanded || destroyed) return;
        if (TextUtils.isEmpty(expandedBodyText.getText())) return;
        textExpanded = true;
        cancelAutoHide();
        updateExpandedPadding();

        // Hide collapsed author/caption while full text overlay is shown.
        portAuthorRow.setVisibility(View.GONE);
        portCaptionText.setVisibility(View.GONE);
        placeAvatarInActiveSlot();

        expandedScrim.animate().cancel();
        expandedScrim.setVisibility(View.VISIBLE);
        expandedScrim.animate().alpha(1f).setDuration(FADE_MS).start();
        expandedScroll.post(() -> expandedScroll.scrollTo(0, 0));
    }

    private void collapseExpandedText() {
        if (!textExpanded) return;
        textExpanded = false;
        restoreCollapsedPortraitHeader();
        expandedScrim.animate().cancel();
        expandedScrim.animate().alpha(0f).setDuration(FADE_MS).withEndAction(() -> {
            if (!textExpanded) expandedScrim.setVisibility(View.GONE);
        }).start();
        scheduleAutoHideIfNeeded();
    }

    private void collapseExpandedTextImmediate() {
        textExpanded = false;
        expandedScrim.animate().cancel();
        expandedScrim.setAlpha(0f);
        expandedScrim.setVisibility(View.GONE);
        restoreCollapsedPortraitHeader();
    }

    private void restoreCollapsedPortraitHeader() {
        boolean hasAuthor = !TextUtils.isEmpty(host.authorName());
        boolean hasCaption = !TextUtils.isEmpty(portCaptionText.getText());
        portAuthorRow.setVisibility(hasAuthor ? View.VISIBLE : View.GONE);
        portCaptionText.setVisibility(hasCaption ? View.VISIBLE : View.GONE);
        placeAvatarInActiveSlot();
    }

    private void handleLikeClick() {
        onUserInteraction();
        host.onLikeToggle();
        refreshLike();
        ImageView icon = landscape ? landLikeIcon : portLikeIcon;
        icon.animate().cancel();
        icon.setScaleX(0.82f);
        icon.setScaleY(0.82f);
        icon.animate().scaleX(1.18f).scaleY(1.18f).setDuration(90)
                .withEndAction(() -> icon.animate().scaleX(1f).scaleY(1f).setDuration(90).start())
                .start();
    }

    private void handlePlayPauseClick() {
        host.onPlayPauseOrReplay();
        playing = host.isPlaying();
        completed = host.isCompleted();
        refreshPlayButton();
        if (playing) {
            startProgressTicker();
            scheduleAutoHideIfNeeded();
        } else {
            cancelAutoHide();
        }
    }

    private void handleMoreClick(View v) {
        onUserInteraction();
        if (customMoreListener != null) customMoreListener.onClick(v);
        else host.onMore();
    }

    private void handleDetailOrFullscreenClick() {
        onUserInteraction();
        refreshDetailSplitButton();
        if (detailSplitActive) {
            host.onExitDetailSplit();
        } else {
            host.onDetail();
        }
    }

    private void resetPinchState() {
        multiTouchActive = false;
        pinchTriggered = false;
        pinchStartSpan = 0f;
        pinchCumulativeScale = 1f;
    }

    private void sendSyntheticCancel(MotionEvent source) {
        pendingCancelTapDeadlineMs = SystemClock.uptimeMillis()
                + ViewConfiguration.getDoubleTapTimeout() + 150L;
        MotionEvent cancel = MotionEvent.obtain(
                source.getDownTime(),
                source.getEventTime(),
                MotionEvent.ACTION_CANCEL,
                source.getX(0),
                source.getY(0),
                0);
        dispatchingSyntheticCancel = true;
        try {
            activity.dispatchTouchEvent(cancel);
        } finally {
            dispatchingSyntheticCancel = false;
            cancel.recycle();
        }
    }

    private void performPinchHaptic() {
        int feedback = Build.VERSION.SDK_INT >= 23
                ? HapticFeedbackConstants.CONTEXT_CLICK
                : HapticFeedbackConstants.VIRTUAL_KEY;
        overlayRoot.performHapticFeedback(feedback);
    }

    private static float pointerSpan(MotionEvent ev) {
        if (ev == null || ev.getPointerCount() < 2) return 0f;
        float dx = ev.getX(1) - ev.getX(0);
        float dy = ev.getY(1) - ev.getY(0);
        return (float) Math.hypot(dx, dy);
    }

    private void onUserInteraction() {
        if (shown) scheduleAutoHideIfNeeded();
    }

    private boolean canAutoHide() {
        boolean focusOk = windowFocused || Embedding.isEmbedded(activity);
        return shown && playing && !completed && !scrubbing && !textExpanded && !holdVisible && focusOk;
    }

    private void scheduleAutoHideIfNeeded() {
        handler.removeCallbacks(autoHideRunnable);
        if (canAutoHide()) handler.postDelayed(autoHideRunnable, AUTO_HIDE_MS);
    }

    private void cancelAutoHide() {
        handler.removeCallbacks(autoHideRunnable);
    }

    private void startProgressTicker() {
        handler.removeCallbacks(progressTickRunnable);
        if (shown && !destroyed) handler.postDelayed(progressTickRunnable, TICK_MS);
    }

    private void stopProgressTicker() {
        handler.removeCallbacks(progressTickRunnable);
    }

    private void refreshPlayButton() {
        int type = playing ? IconDrawable.PAUSE : IconDrawable.PLAY;
        String desc = playing ? "暂停" : (completed ? "重播" : "播放");
        landPlayBtn.setImageDrawable(new IconDrawable(type, Color.WHITE, density));
        landPlayBtn.setContentDescription(desc);
        portPlayBtn.setImageDrawable(new IconDrawable(type, Color.WHITE, density));
        portPlayBtn.setContentDescription(desc);
    }

    private void updateTimeDisplay() {
        String pos = posSource != null ? compactTime(posSource.getText()) : "0:00";
        String dur = durSource != null ? compactTime(durSource.getText()) : "0:00";
        String combined = pos + " / " + dur;
        landTimeText.setText(combined);
        portTimeText.setText(combined);
    }

    private void attachSwipeFadeObserver() {
        if (preDrawAttached) return;
        overlayRoot.getViewTreeObserver().addOnPreDrawListener(swipeFadeListener);
        preDrawAttached = true;
    }

    private void detachSwipeFadeObserver() {
        if (!preDrawAttached) return;
        overlayRoot.getViewTreeObserver().removeOnPreDrawListener(swipeFadeListener);
        preDrawAttached = false;
    }

    private View findSwipeSlidingChild() {
        if (swipeSlidingChild != null && swipeSlidingChild.isAttachedToWindow()) return swipeSlidingChild;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return null;
        View cur = overlayRoot;
        while (cur != null && cur.getParent() instanceof View) {
            View parent = (View) cur.getParent();
            if (parent.getParent() == decor) {
                swipeSlidingChild = cur;
                break;
            }
            cur = parent;
        }
        return swipeSlidingChild;
    }

    private View prepareAvatarView(View view) {
        if (view == null) return null;
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline outline) {
                outline.setOval(0, 0, v.getWidth(), v.getHeight());
            }
        });
        return view;
    }

    private FrameLayout createAvatarSlot(int sizePx) {
        FrameLayout slot = new FrameLayout(activity);
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(0x33FFFFFF);
        slot.setBackground(ring);
        slot.setClipToOutline(true);
        slot.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline outline) {
                outline.setOval(0, 0, v.getWidth(), v.getHeight());
            }
        });
        return slot;
    }

    private void registerSurface(View v) {
        surfaceViews.add(v);
        applySurface(v);
    }

    private ImageView createDetailCircleButton() {
        ImageView btn = new ImageView(activity);
        btn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int pad = dp(8);
        btn.setPadding(pad, pad, pad, pad);
        btn.setImageDrawable(new IconDrawable(IconDrawable.DETAIL, Color.WHITE, density));
        btn.setContentDescription("查看微博详情");
        btn.setClickable(true);
        btn.setOnClickListener(v -> handleDetailOrFullscreenClick());
        registerSurface(btn);
        return btn;
    }

    private ImageView createCircleIconButton(int iconType, String desc, View.OnClickListener listener) {
        ImageView btn = new ImageView(activity);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        int pad = dp(9);
        btn.setPadding(pad, pad, pad, pad);
        btn.setImageDrawable(new IconDrawable(iconType, Color.WHITE, density));
        btn.setContentDescription(desc);
        btn.setClickable(true);
        btn.setOnClickListener(listener);
        registerSurface(btn);
        return btn;
    }

    private ImageView createCapsuleIconButton(int iconType, String desc, View.OnClickListener listener) {
        ImageView btn = createPlainIconButton(iconType, desc, listener);
        btn.setPadding(dp(8), dp(8), dp(8), dp(8));
        return btn;
    }

    private ImageView createPlainIconButton(int iconType, String desc, View.OnClickListener listener) {
        ImageView btn = new ImageView(activity);
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        btn.setPadding(dp(7), dp(7), dp(7), dp(7));
        btn.setImageDrawable(new IconDrawable(iconType, Color.WHITE, density));
        btn.setContentDescription(desc);
        btn.setClickable(true);
        btn.setOnClickListener(listener);
        if (Build.VERSION.SDK_INT >= 23) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            btn.setForeground(new RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), null, mask));
        }
        return btn;
    }

    private TextView createSpeedButton() {
        TextView tv = new TextView(activity);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        tv.setMinWidth(dp(36));
        tv.setPadding(dp(8), 0, dp(8), 0);
        tv.setText("1x");
        tv.setContentDescription("倍速");
        tv.setClickable(true);
        tv.setOnClickListener(v -> {
            onUserInteraction();
            host.onSpeedClick();
        });
        if (Build.VERSION.SDK_INT >= 23) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(9999f);
            mask.setColor(Color.WHITE);
            tv.setForeground(new RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), null, mask));
        }
        return tv;
    }

    private LinearLayout createActionPill(ImageView icon, TextView label, String desc, View.OnClickListener listener) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(12), 0, dp(13), 0);
        pill.setContentDescription(desc);
        pill.setClickable(true);
        pill.setOnClickListener(listener);
        registerSurface(pill);

        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pill.addView(icon, new LinearLayout.LayoutParams(dp(16), dp(16)));

        LinearLayout.LayoutParams lblLp = wrapBoth();
        lblLp.leftMargin = dp(6);
        pill.addView(label, lblLp);
        return pill;
    }

    private TextView createPillTextView() {
        TextView tv = new TextView(activity);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setSingleLine(true);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private TextView createAuthorTextView(float sp) {
        TextView tv = new TextView(activity);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setShadowLayer(dp(2), 0, dp(1), 0x80000000);
        return tv;
    }

    private TextView createPreviewTextView(float sp, int maxLines) {
        TextView tv = new TextView(activity);
        tv.setTextColor(0xF0FFFFFF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setMaxLines(maxLines);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setShadowLayer(dp(2), 0, dp(1), 0x80000000);
        return tv;
    }

    private TextView createTimeTextView() {
        TextView tv = new TextView(activity);
        tv.setTextColor(0xE6FFFFFF);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setSingleLine(true);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setShadowLayer(dp(1), 0, dp(1), 0x66000000);
        tv.setText("0:00 / 0:00");
        return tv;
    }

    private static CharSequence buildPreviewText(CharSequence raw) {
        if (TextUtils.isEmpty(raw)) return "";
        SpannableStringBuilder sb = new SpannableStringBuilder(raw);
        // Strip clickable and dark foreground spans so preview stays crisp white and taps expand.
        ClickableSpan[] clicks = sb.getSpans(0, sb.length(), ClickableSpan.class);
        for (ClickableSpan span : clicks) sb.removeSpan(span);
        ForegroundColorSpan[] colors = sb.getSpans(0, sb.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan span : colors) sb.removeSpan(span);
        // Collapse line breaks into single spaces for tidy 1-line / 2-line preview.
        for (int i = sb.length() - 1; i >= 0; i--) {
            char c = sb.charAt(i);
            if (c == '\n' || c == '\r') sb.replace(i, i + 1, " ");
        }
        int start = 0, end = sb.length();
        while (start < end && Character.isWhitespace(sb.charAt(start))) start++;
        while (end > start && Character.isWhitespace(sb.charAt(end - 1))) end--;
        return start == 0 && end == sb.length() ? sb : sb.subSequence(start, end);
    }

    private static CharSequence buildExpandedText(CharSequence raw) {
        if (TextUtils.isEmpty(raw)) return "";
        SpannableStringBuilder sb = new SpannableStringBuilder(raw);
        // Wrap ClickableSpans so link colors stay high-contrast on dark scrim without mutating cached Spanned.
        ClickableSpan[] clicks = sb.getSpans(0, sb.length(), ClickableSpan.class);
        for (ClickableSpan span : clicks) {
            int s = sb.getSpanStart(span);
            int e = sb.getSpanEnd(span);
            int f = sb.getSpanFlags(span);
            sb.removeSpan(span);
            if (s >= 0 && e > s) sb.setSpan(new DarkLinkSpan(span), s, e, f);
        }
        ForegroundColorSpan[] colors = sb.getSpans(0, sb.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan span : colors) {
            if (luminance(span.getForegroundColor()) < 0.45f) {
                int s = sb.getSpanStart(span);
                int e = sb.getSpanEnd(span);
                int f = sb.getSpanFlags(span);
                sb.removeSpan(span);
                if (s >= 0 && e > s) sb.setSpan(new ForegroundColorSpan(DARK_LINK_COLOR), s, e, f);
            }
        }
        return sb;
    }

    private static float luminance(int color) {
        float r = Color.red(color) / 255f;
        float g = Color.green(color) / 255f;
        float b = Color.blue(color) / 255f;
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    public static boolean useLandscapeLayout(int widthDp, int heightDp, boolean embedded) {
        if (widthDp <= 0 || heightDp <= 0) return false;
        if (widthDp > heightDp) return true;
        return embedded && widthDp >= EMBEDDED_LANDSCAPE_MIN_DP;
    }

    public static boolean useCompactLandscape(int widthDp) {
        return widthDp > 0 && widthDp < COMPACT_LANDSCAPE_MAX_DP;
    }

    public static String compactTime(CharSequence raw) {
        if (raw == null || raw.length() == 0) return "0:00";
        String s = raw.toString().trim();
        if (s.length() >= 5 && s.charAt(0) == '0' && s.charAt(2) == ':') {
            return s.substring(1);
        }
        return s.isEmpty() ? "0:00" : s;
    }

    public static String formatSpeedLabel(String raw) {
        if (raw == null || raw.length() == 0) return "1x";
        String s = raw.trim();
        if (s.isEmpty() || s.equals("倍速") || s.equals("1.0x") || s.equals("1.0X") || s.equals("1.0")) return "1x";
        if (s.equals("2.0x") || s.equals("2.0X") || s.equals("2.0")) return "2x";
        if (s.endsWith(".0x")) return s.substring(0, s.length() - 3) + "x";
        if (s.endsWith(".0X")) return s.substring(0, s.length() - 3) + "x";
        return s.endsWith("x") || s.endsWith("X") ? s.toLowerCase() : s + "x";
    }

    public static String formatLikeLabel(int count, String formatted) {
        if (count <= 0) return "赞";
        if (formatted != null) {
            String trimmed = formatted.trim();
            if (!trimmed.isEmpty() && !"0".equals(trimmed)) return trimmed;
        }
        return String.valueOf(count);
    }

    private static void reparent(View child, ViewGroup target, ViewGroup.LayoutParams lp) {
        if (child == null || target == null) return;
        ViewParent current = child.getParent();
        if (current == target) return;
        if (current instanceof ViewGroup) ((ViewGroup) current).removeView(child);
        target.addView(child, lp);
    }

    private static GradientDrawable verticalGradient(int topColor, int bottomColor) {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, bottomColor});
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static LinearLayout.LayoutParams wrapBoth() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * density);
    }

    private final class OverlayRoot extends FrameLayout implements AdaptiveWindow.Listener {
        OverlayRoot(Context context) {
            super(context);
        }

        @Override public void onWindowChanged(AdaptiveWindow.Mode mode, int widthDp, int heightDp, int swDp) {
            syncWindowSize(widthDp, heightDp);
        }
    }

    private static final class DarkLinkSpan extends ClickableSpan {
        private final ClickableSpan delegate;
        DarkLinkSpan(ClickableSpan delegate) { this.delegate = delegate; }
        @Override public void onClick(View widget) { delegate.onClick(widget); }
        @Override public void updateDrawState(TextPaint ds) {
            ds.setColor(DARK_LINK_COLOR);
            ds.setUnderlineText(false);
        }
    }

    private final class ExpandedTextTouchListener implements View.OnTouchListener {
        private float downX, downY;
        private boolean moved;
        private final int slop = ViewConfiguration.get(activity).getScaledTouchSlop();

        @Override public boolean onTouch(View v, MotionEvent event) {
            if (!(v instanceof TextView)) return false;
            TextView tv = (TextView) v;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = event.getX();
                downY = event.getY();
                moved = false;
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (Math.hypot(event.getX() - downX, event.getY() - downY) > slop) moved = true;
                return false;
            }
            if (action == MotionEvent.ACTION_UP && !moved) {
                CharSequence cs = tv.getText();
                Layout layout = tv.getLayout();
                if (cs instanceof Spanned && layout != null) {
                    int x = Math.round(event.getX()) - tv.getTotalPaddingLeft() + tv.getScrollX();
                    int y = Math.round(event.getY()) - tv.getTotalPaddingTop() + tv.getScrollY();
                    if (y >= 0 && y < layout.getHeight()) {
                        int line = layout.getLineForVertical(y);
                        if (x >= layout.getLineLeft(line) && x <= layout.getLineRight(line)) {
                            int off = layout.getOffsetForHorizontal(line, x);
                            ClickableSpan[] spans = ((Spanned) cs).getSpans(off, off, ClickableSpan.class);
                            if (spans != null && spans.length > 0) {
                                spans[0].onClick(tv);
                                return true;
                            }
                        }
                    }
                }
                collapseExpandedText();
                return true;
            }
            return false;
        }
    }

    private final class PinchListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override public boolean onScaleBegin(ScaleGestureDetector detector) {
            if (destroyed || !multiTouchActive || pinchTriggered) return false;
            if (!canAcceptPinchGesture(host.isTouchLocked(), textExpanded, holdVisible, scrubbing)) {
                return false;
            }
            float curSpan = detector.getCurrentSpan();
            if (pinchStartSpan <= 0f) {
                pinchStartSpan = curSpan;
            }
            pinchCumulativeScale = (pinchStartSpan > 0f && curSpan > 0f) ? (curSpan / pinchStartSpan) : 1f;
            return true;
        }

        @Override public boolean onScale(ScaleGestureDetector detector) {
            if (destroyed || !multiTouchActive || pinchTriggered) return true;
            if (!canAcceptPinchGesture(host.isTouchLocked(), textExpanded, holdVisible, scrubbing)) {
                return true;
            }
            long now = SystemClock.uptimeMillis();
            if (!isPinchCooldownElapsed(lastPinchTriggerMs, now)) {
                return true;
            }
            float factor = detector.getScaleFactor();
            if (factor > 0f && !Float.isNaN(factor) && !Float.isInfinite(factor)) {
                pinchCumulativeScale *= factor;
            }
            float currentSpan = detector.getCurrentSpan();
            if (pinchStartSpan <= 0f) {
                pinchStartSpan = currentSpan;
                return true;
            }
            boolean splitActive = host.isDetailSplitActive();
            int action = evaluatePinchAction(
                    pinchCumulativeScale,
                    pinchStartSpan,
                    currentSpan,
                    PINCH_MIN_SPAN_DELTA_DP * density,
                    splitActive,
                    host.hasDetail());
            if (action == PINCH_ACTION_OPEN_DETAIL) {
                pinchTriggered = true;
                lastPinchTriggerMs = now;
                performPinchHaptic();
                host.onDetail();
            } else if (action == PINCH_ACTION_EXIT_SPLIT) {
                pinchTriggered = true;
                lastPinchTriggerMs = now;
                performPinchHaptic();
                host.onExitDetailSplit();
            }
            return true;
        }

        @Override public void onScaleEnd(ScaleGestureDetector detector) {
            pinchStartSpan = 0f;
            pinchCumulativeScale = 1f;
        }
    }

    /** Resolution-independent minimalist player icons drawn on a 24x24 virtual grid. */
    private static final class IconDrawable extends Drawable {
        static final int BACK = 1;
        static final int MORE = 2;
        static final int SOUND_ON = 3;
        static final int SOUND_OFF = 4;
        static final int FLOAT_WIN = 5;
        static final int PLAY = 6;
        static final int PAUSE = 7;
        static final int HEART_OUTLINE = 8;
        static final int HEART_FILLED = 9;
        static final int DETAIL = 10;
        static final int EXPAND_FULLSCREEN = 11;

        private final int type;
        private final int color;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rect = new RectF();

        IconDrawable(int type, int color, float density) {
            this.type = type;
            this.color = color;
            this.density = density;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override public int getIntrinsicWidth() { return Math.round(22 * density); }
        @Override public int getIntrinsicHeight() { return Math.round(22 * density); }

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
                case BACK:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(2.1f);
                    path.moveTo(19f, 12f);
                    path.lineTo(5.5f, 12f);
                    path.moveTo(11.5f, 6f);
                    path.lineTo(5.5f, 12f);
                    path.lineTo(11.5f, 18f);
                    c.drawPath(path, paint);
                    break;
                case MORE:
                    paint.setStyle(Paint.Style.FILL);
                    c.drawCircle(12f, 5.5f, 1.75f, paint);
                    c.drawCircle(12f, 12f, 1.75f, paint);
                    c.drawCircle(12f, 18.5f, 1.75f, paint);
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
                case FLOAT_WIN:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    rect.set(3.2f, 5.0f, 20.8f, 19.0f);
                    c.drawRoundRect(rect, 2.6f, 2.6f, paint);
                    paint.setStyle(Paint.Style.FILL);
                    rect.set(11.5f, 11.2f, 18.5f, 16.5f);
                    c.drawRoundRect(rect, 1.3f, 1.3f, paint);
                    break;
                case PLAY:
                    paint.setStyle(Paint.Style.FILL);
                    path.moveTo(7.2f, 5.2f);
                    path.lineTo(19.2f, 12f);
                    path.lineTo(7.2f, 18.8f);
                    path.close();
                    c.drawPath(path, paint);
                    break;
                case PAUSE:
                    paint.setStyle(Paint.Style.FILL);
                    rect.set(6.5f, 5.2f, 10.3f, 18.8f);
                    c.drawRoundRect(rect, 1.3f, 1.3f, paint);
                    rect.set(13.7f, 5.2f, 17.5f, 18.8f);
                    c.drawRoundRect(rect, 1.3f, 1.3f, paint);
                    break;
                case HEART_OUTLINE:
                case HEART_FILLED:
                    buildHeartPath(path);
                    if (type == HEART_FILLED) {
                        paint.setStyle(Paint.Style.FILL);
                    } else {
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(2.0f);
                    }
                    c.drawPath(path, paint);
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
                case EXPAND_FULLSCREEN:
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.9f);
                    path.moveTo(14.0f, 5.0f);
                    path.lineTo(19.0f, 5.0f);
                    path.lineTo(19.0f, 10.0f);
                    path.moveTo(19.0f, 5.0f);
                    path.lineTo(13.6f, 10.4f);
                    path.moveTo(10.0f, 19.0f);
                    path.lineTo(5.0f, 19.0f);
                    path.lineTo(5.0f, 14.0f);
                    path.moveTo(5.0f, 19.0f);
                    path.lineTo(10.4f, 13.6f);
                    c.drawPath(path, paint);
                    break;
            }
            c.restoreToCount(saved);
        }

        private static void buildHeartPath(Path p) {
            p.moveTo(12f, 20.1f);
            p.cubicTo(11.7f, 19.8f, 3.2f, 14.2f, 3.2f, 8.6f);
            p.cubicTo(3.2f, 5.6f, 5.5f, 3.6f, 8.1f, 3.6f);
            p.cubicTo(9.8f, 3.6f, 11.3f, 4.5f, 12f, 5.8f);
            p.cubicTo(12.7f, 4.5f, 14.2f, 3.6f, 15.9f, 3.6f);
            p.cubicTo(18.5f, 3.6f, 20.8f, 5.6f, 20.8f, 8.6f);
            p.cubicTo(20.8f, 14.2f, 12.3f, 19.8f, 12f, 20.1f);
            p.close();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
