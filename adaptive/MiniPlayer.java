package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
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
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.WindowMetrics;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * Redesigned floating mini video player controller for {@code MediaPlayerService}
 * (R06 rc.11 Group D + #28).
 *
 * Features:
 * - Only two controls: top-left "return to video" and top-right "close" (no +/-10s or center play).
 * - Four gestures: bottom-right proportional resize (works even when buttons are hidden),
 *   direct drag to move (no long-press required, no edge-snapping), double-tap to pause/resume,
 *   and single-tap to show/hide controls. Movement beyond touch slop promotes to drag/resize so
 *   dragging and double-tap never interfere.
 * - Rounded window (clipped via outline + translucent WindowManager format) with default width
 *   at 70% of the screen short side, min 30% of the short side, max (screenWidth - 32dp),
 *   strictly clamped within the screen, and persisted in SharedPreferences ("adaptive_window").
 * - Automatically re-clamps position and size on fold, unfold, and rotation, and never locks
 *   screen orientation ({@link ActivityInfo#SCREEN_ORIENTATION_UNSPECIFIED}).
 */
public final class MiniPlayer {
    public static final String PREF_X = "mini_player_x";
    public static final String PREF_Y = "mini_player_y";
    public static final String PREF_WIDTH = "mini_player_width";

    public static final float DEFAULT_WIDTH_RATIO = 0.70f;
    public static final float MIN_WIDTH_RATIO = 0.30f;
    public static final int MAX_HORIZONTAL_MARGIN_DP = 16;
    public static final int CORNER_RADIUS_DP = 14;
    public static final long AUTO_HIDE_MS = 3000L;
    public static final long FADE_MS = 150L;

    private static final float DEFAULT_ASPECT = 16f / 9f;
    private static final float MIN_ASPECT = 0.5f;
    private static final float MAX_ASPECT = 2.5f;

    private static final int SURFACE_FILL = 0x8816181C;
    private static final int SURFACE_STROKE = 0x33FFFFFF;
    private static final int WINDOW_BORDER = 0x38FFFFFF;
    private static final int RIPPLE_COLOR = 0x33FFFFFF;

    private static final int MODE_NONE = 0;
    private static final int MODE_DRAG = 1;
    private static final int MODE_RESIZE = 2;

    public interface Host {
        void onReturnToVideo();
        void onCloseFloating();
        void onTogglePlayPause();
        boolean isVideoPlaying();
    }

    public static float sanitizeAspect(float aspect) {
        if (Float.isNaN(aspect) || Float.isInfinite(aspect) || aspect <= 0f) {
            return DEFAULT_ASPECT;
        }
        if (aspect < MIN_ASPECT) return MIN_ASPECT;
        if (aspect > MAX_ASPECT) return MAX_ASPECT;
        return aspect;
    }

    public static int minWidthPx(int screenW, int screenH) {
        int shortSide = Math.min(screenW, screenH);
        if (shortSide <= 0) return 1;
        return Math.max(1, Math.round(shortSide * MIN_WIDTH_RATIO));
    }

    public static int maxWidthPx(int screenW, float density) {
        if (screenW <= 0) return 1;
        int margin = Math.round(MAX_HORIZONTAL_MARGIN_DP * density) * 2;
        return Math.max(1, screenW - margin);
    }

    public static int defaultWidthPx(int screenW, int screenH, float density) {
        int shortSide = Math.min(screenW, screenH);
        if (shortSide <= 0) return 1;
        int target = Math.round(shortSide * DEFAULT_WIDTH_RATIO);
        int minW = minWidthPx(screenW, screenH);
        int maxW = maxWidthPx(screenW, density);
        if (maxW < minW) minW = maxW;
        return clamp(target, minW, maxW);
    }

    /**
     * Clamps the requested floating window width while strictly preserving video aspect ratio
     * and keeping the window inside both horizontal and vertical screen bounds.
     */
    public static int[] clampSize(int requestedWidth, float aspectRatio, int screenW, int screenH, float density) {
        float aspect = sanitizeAspect(aspectRatio);
        if (screenW <= 0 || screenH <= 0) {
            int w = Math.max(1, requestedWidth);
            return new int[]{w, Math.max(1, Math.round(w / aspect))};
        }
        int minW = minWidthPx(screenW, screenH);
        int maxW = maxWidthPx(screenW, density);
        if (maxW < minW) minW = maxW;

        int vMargin = Math.round(MAX_HORIZONTAL_MARGIN_DP * density) * 2;
        int maxH = Math.max(1, screenH - vMargin);
        int maxWByHeight = Math.max(1, Math.round(maxH * aspect));

        int effectiveMaxW = Math.min(maxW, maxWByHeight);
        int effectiveMinW = Math.min(minW, effectiveMaxW);

        int w = clamp(requestedWidth, effectiveMinW, effectiveMaxW);
        int h = Math.max(1, Math.round(w / aspect));
        if (h > maxH) {
            h = maxH;
            w = Math.max(1, Math.min(effectiveMaxW, Math.round(h * aspect)));
        }
        return new int[]{w, h};
    }

    public static int[] clampPosition(int x, int y, int winW, int winH, int screenW, int screenH) {
        int maxX = Math.max(0, screenW - winW);
        int maxY = Math.max(0, screenH - winH);
        return new int[]{clamp(x, 0, maxX), clamp(y, 0, maxY)};
    }

    /**
     * Projects corner drag delta (dx, dy) onto the locked aspect-ratio ray so dragging diagonally,
     * horizontally, or vertically scales smoothly 1:1 without an initial jump.
     */
    public static int projectedResizeWidth(int startW, int startH, float dx, float dy, float aspectRatio) {
        float aspect = sanitizeAspect(aspectRatio);
        float targetW = startW + dx;
        float targetH = startH + dy;
        float denom = aspect * aspect + 1f;
        float h = (targetW * aspect + targetH) / denom;
        return Math.max(1, Math.round(h * aspect));
    }

    /**
     * Normalizes a video URL for identity comparison by stripping volatile query parameters
     * (e.g., Expires/ssig/KID CDN tokens) and URL fragments when a non-root path is present.
     */
    public static String normalizeUrl(String url) {
        if (url == null) return null;
        String trimmed = url.trim();
        if (trimmed.isEmpty()) return null;
        int hash = trimmed.indexOf('#');
        if (hash >= 0) {
            trimmed = trimmed.substring(0, hash);
        }
        int query = trimmed.indexOf('?');
        if (query > 0) {
            String base = trimmed.substring(0, query);
            int schemeEnd = base.indexOf("://");
            int pathStart = schemeEnd >= 0 ? base.indexOf('/', schemeEnd + 3) : base.indexOf('/');
            if (pathStart >= 0 && pathStart < base.length() - 1) {
                return base;
            }
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * Determines whether a clicked video refers to the exact same video currently playing
     * in the floating window.
     *
     * Priority:
     * 1. Non-empty Weibo statusId: if both present and unequal -> different; if equal and both
     *    carry distinct non-empty mediaKey (mediaId/objectId) -> different; else -> same.
     * 2. Non-empty mediaKey (mediaId or objectId) when statusId is missing.
     * 3. Normalized video URL (query/fragment stripped) fallback for non-Weibo / direct-URL items.
     */
    public static boolean isSameVideo(
            String activeStatusId, String activeMediaKey, String activeUrl,
            String targetStatusId, String targetMediaKey, String targetUrl) {
        String aStatus = nonEmpty(activeStatusId);
        String tStatus = nonEmpty(targetStatusId);
        String aMedia = nonEmpty(activeMediaKey);
        String tMedia = nonEmpty(targetMediaKey);

        if (aStatus != null && tStatus != null) {
            if (!aStatus.equals(tStatus)) return false;
            if (aMedia != null && tMedia != null && !aMedia.equals(tMedia)) return false;
            return true;
        }
        if (aMedia != null && tMedia != null) {
            return aMedia.equals(tMedia);
        }
        String aUrl = normalizeUrl(activeUrl);
        String tUrl = normalizeUrl(targetUrl);
        if (aUrl != null && tUrl != null) {
            return aUrl.equals(tUrl);
        }
        return false;
    }

    private static String nonEmpty(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    public static MiniPlayer attach(
            Context context,
            WindowManager windowManager,
            ViewGroup root,
            View playerView,
            WindowManager.LayoutParams lp,
            Host host) {
        if (context == null || windowManager == null || root == null || lp == null || host == null) {
            return null;
        }
        return new MiniPlayer(context, windowManager, root, playerView, lp, host);
    }

    private final Context context;
    private final WindowManager windowManager;
    private final ViewGroup root;
    private final View playerView;
    private final WindowManager.LayoutParams lp;
    private final Host host;
    private final SharedPreferences prefs;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final float density;
    private final int touchSlop;
    private final int touchSlopSq;
    private final int doubleTapSlopSq;
    private final int doubleTapTimeout;

    private final OverlayFrame overlay;
    private final FrameLayout controlsLayer;
    private final ImageView returnButton;
    private final ImageView closeButton;
    private final View resizeIndicator;

    private DisplayManager displayManager;
    private DisplayManager.DisplayListener displayListener;

    private float videoAspect = DEFAULT_ASPECT;
    private int preferredWidth;
    private int lastScreenW;
    private int lastScreenH;

    private boolean controlsVisible;
    private boolean detached;

    private int touchMode = MODE_NONE;
    private boolean inResizeCorner;
    private float downRawX;
    private float downRawY;
    private int startWinX;
    private int startWinY;
    private int startWinW;
    private int startWinH;

    private boolean pendingSingleTap;
    private float lastTapRawX;
    private float lastTapRawY;

    private final Runnable singleTapTask = new Runnable() {
        @Override public void run() {
            pendingSingleTap = false;
            if (detached) return;
            if (controlsVisible) {
                setControlsVisible(false, true);
            } else {
                setControlsVisible(true, true);
            }
        }
    };

    private final Runnable autoHideTask = new Runnable() {
        @Override public void run() {
            if (detached) return;
            if (controlsVisible && host.isVideoPlaying() && touchMode == MODE_NONE) {
                setControlsVisible(false, true);
            }
        }
    };

    private final Runnable delayedReclampTask = new Runnable() {
        @Override public void run() {
            if (!detached) {
                reclampToScreen(true);
            }
        }
    };

    private MiniPlayer(
            Context context,
            WindowManager windowManager,
            ViewGroup root,
            View playerView,
            WindowManager.LayoutParams lp,
            Host host) {
        this.context = context;
        this.windowManager = windowManager;
        this.root = root;
        this.playerView = playerView;
        this.lp = lp;
        this.host = host;
        this.prefs = SplitPreference.prefs(context);
        this.density = context.getResources().getDisplayMetrics().density;

        ViewConfiguration vc = ViewConfiguration.get(context);
        this.touchSlop = Math.max(1, vc.getScaledTouchSlop());
        this.touchSlopSq = touchSlop * touchSlop;
        int dtSlop = vc.getScaledDoubleTapSlop();
        this.doubleTapSlopSq = dtSlop * dtSlop;
        this.doubleTapTimeout = ViewConfiguration.getDoubleTapTimeout();

        configureWindowParams();
        configureRootAppearance();
        syncHostViews();

        this.overlay = new OverlayFrame(context, dp(CORNER_RADIUS_DP));
        this.controlsLayer = new FrameLayout(context);
        this.returnButton = createActionButton(MiniIconDrawable.ICON_RETURN, "回到视频");
        this.closeButton = createActionButton(MiniIconDrawable.ICON_CLOSE, "关闭");
        this.resizeIndicator = createResizeIndicator();

        int btnSize = dp(34);
        int btnMargin = dp(8);

        FrameLayout.LayoutParams returnLp = new FrameLayout.LayoutParams(btnSize, btnSize, Gravity.TOP | Gravity.LEFT);
        returnLp.leftMargin = btnMargin;
        returnLp.topMargin = btnMargin;
        controlsLayer.addView(returnButton, returnLp);

        FrameLayout.LayoutParams closeLp = new FrameLayout.LayoutParams(btnSize, btnSize, Gravity.TOP | Gravity.RIGHT);
        closeLp.rightMargin = btnMargin;
        closeLp.topMargin = btnMargin;
        controlsLayer.addView(closeButton, closeLp);

        int gripSize = dp(20);
        int gripMargin = dp(6);
        FrameLayout.LayoutParams gripLp = new FrameLayout.LayoutParams(gripSize, gripSize, Gravity.BOTTOM | Gravity.RIGHT);
        gripLp.rightMargin = gripMargin;
        gripLp.bottomMargin = gripMargin;
        controlsLayer.addView(resizeIndicator, gripLp);

        returnButton.setOnClickListener(v -> {
            if (detached) return;
            cancelPendingTap();
            saveGeometry();
            host.onReturnToVideo();
        });
        closeButton.setOnClickListener(v -> {
            if (detached) return;
            cancelPendingTap();
            saveGeometry();
            host.onCloseFloating();
        });

        overlay.addView(controlsLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.setOnTouchListener(this::handleOverlayTouch);

        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        applyInitialGeometry();
        setControlsVisible(true, false);
        registerDisplayListener();
    }

    private void configureWindowParams() {
        lp.format = PixelFormat.TRANSLUCENT;
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
        lp.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    }

    private void configureRootAppearance() {
        final float radiusPx = dp(CORNER_RADIUS_DP);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(radiusPx);
        bg.setColor(Color.BLACK);
        root.setBackground(bg);
        root.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w > 0 && h > 0) {
                    outline.setRoundRect(0, 0, w, h, radiusPx);
                }
            }
        });
        root.setClipToOutline(true);
    }

    /**
     * Keeps all legacy rm.xml overlays/bars hidden so only the video surface and MiniPlayer's
     * two-button overlay are shown.
     */
    public void syncHostViews() {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child == playerView || child == overlay) continue;
            child.setVisibility(View.GONE);
        }
        if (playerView != null) {
            playerView.setVisibility(View.VISIBLE);
            ViewGroup.LayoutParams plp = playerView.getLayoutParams();
            if (plp != null && (plp.width != ViewGroup.LayoutParams.MATCH_PARENT
                    || plp.height != ViewGroup.LayoutParams.MATCH_PARENT)) {
                plp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                plp.height = ViewGroup.LayoutParams.MATCH_PARENT;
                playerView.setLayoutParams(plp);
            }
        }
    }

    private ImageView createActionButton(int iconType, String contentDesc) {
        ImageView btn = new ImageView(context);
        btn.setContentDescription(contentDesc);
        btn.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int pad = dp(7);
        btn.setPadding(pad, pad, pad, pad);
        btn.setImageDrawable(new MiniIconDrawable(iconType, density));
        btn.setClickable(true);
        btn.setFocusable(false);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(SURFACE_FILL);
        bg.setStroke(1, SURFACE_STROKE);
        btn.setBackground(bg);
        btn.setClipToOutline(true);
        if (Build.VERSION.SDK_INT >= 23) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            btn.setForeground(new RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), null, mask));
        }
        return btn;
    }

    private View createResizeIndicator() {
        View view = new View(context);
        view.setClickable(false);
        view.setFocusable(false);
        view.setBackground(new MiniIconDrawable(MiniIconDrawable.ICON_RESIZE, density));
        return view;
    }

    private void applyInitialGeometry() {
        int[] bounds = queryScreenBounds();
        int screenW = bounds[0];
        int screenH = bounds[1];
        lastScreenW = screenW;
        lastScreenH = screenH;

        int savedW = prefs.getInt(PREF_WIDTH, -1);
        int targetW = savedW > 0 ? savedW : defaultWidthPx(screenW, screenH, density);
        preferredWidth = targetW;

        int[] sz = clampSize(targetW, videoAspect, screenW, screenH, density);
        lp.width = sz[0];
        lp.height = sz[1];

        int defaultMargin = dp(12);
        int targetX;
        int targetY;
        if (prefs.contains(PREF_X) && prefs.contains(PREF_Y)) {
            targetX = prefs.getInt(PREF_X, defaultMargin);
            targetY = prefs.getInt(PREF_Y, defaultMargin);
        } else {
            targetX = defaultMargin;
            targetY = defaultMargin;
        }
        int[] pos = clampPosition(targetX, targetY, lp.width, lp.height, screenW, screenH);
        lp.x = pos[0];
        lp.y = pos[1];
        lp.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    }

    private boolean handleOverlayTouch(View v, MotionEvent event) {
        if (detached) return false;
        int action = event.getActionMasked();
        float rawX = event.getRawX();
        float rawY = event.getRawY();

        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                touchMode = MODE_NONE;
                downRawX = rawX;
                downRawY = rawY;
                startWinX = lp.x;
                startWinY = lp.y;
                startWinW = lp.width > 0 ? lp.width : root.getWidth();
                startWinH = lp.height > 0 ? lp.height : root.getHeight();
                inResizeCorner = isInResizeCorner(event.getX(), event.getY(), v.getWidth(), v.getHeight());
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                float dx = rawX - downRawX;
                float dy = rawY - downRawY;
                if (touchMode == MODE_NONE) {
                    if (dx * dx + dy * dy <= touchSlopSq) {
                        return true;
                    }
                    cancelPendingTap();
                    touchMode = inResizeCorner ? MODE_RESIZE : MODE_DRAG;
                    handler.removeCallbacks(autoHideTask);
                }
                int[] bounds = queryScreenBounds();
                int screenW = bounds[0];
                int screenH = bounds[1];
                if (touchMode == MODE_DRAG) {
                    int[] pos = clampPosition(
                            startWinX + Math.round(dx),
                            startWinY + Math.round(dy),
                            lp.width, lp.height, screenW, screenH);
                    if (lp.x != pos[0] || lp.y != pos[1]) {
                        lp.x = pos[0];
                        lp.y = pos[1];
                        safeUpdateLayout();
                    }
                } else if (touchMode == MODE_RESIZE) {
                    int desiredW = projectedResizeWidth(startWinW, startWinH, dx, dy, videoAspect);
                    int[] sz = clampSize(desiredW, videoAspect, screenW, screenH, density);
                    int[] pos = clampPosition(startWinX, startWinY, sz[0], sz[1], screenW, screenH);
                    preferredWidth = sz[0];
                    if (lp.width != sz[0] || lp.height != sz[1] || lp.x != pos[0] || lp.y != pos[1]) {
                        lp.width = sz[0];
                        lp.height = sz[1];
                        lp.x = pos[0];
                        lp.y = pos[1];
                        safeUpdateLayout();
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (touchMode == MODE_DRAG || touchMode == MODE_RESIZE) {
                    touchMode = MODE_NONE;
                    saveGeometry();
                    scheduleAutoHideIfNeeded();
                    return true;
                }
                // Movement stayed within touch slop -> handle single-tap vs double-tap.
                if (pendingSingleTap) {
                    float tdx = rawX - lastTapRawX;
                    float tdy = rawY - lastTapRawY;
                    if (tdx * tdx + tdy * tdy <= doubleTapSlopSq) {
                        cancelPendingTap();
                        host.onTogglePlayPause();
                        return true;
                    }
                }
                cancelPendingTap();
                pendingSingleTap = true;
                lastTapRawX = rawX;
                lastTapRawY = rawY;
                handler.postDelayed(singleTapTask, doubleTapTimeout);
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                if (touchMode == MODE_DRAG || touchMode == MODE_RESIZE) {
                    saveGeometry();
                }
                touchMode = MODE_NONE;
                return true;
            }
            default:
                return false;
        }
    }

    private boolean isInResizeCorner(float x, float y, int viewW, int viewH) {
        if (viewW <= 0 || viewH <= 0) return false;
        int minDim = Math.min(viewW, viewH);
        int hit = Math.min(dp(40), Math.max(dp(28), Math.round(minDim * 0.35f)));
        if (hit > minDim * 0.45f) {
            hit = Math.round(minDim * 0.45f);
        }
        return x >= viewW - hit && y >= viewH - hit;
    }

    private void cancelPendingTap() {
        pendingSingleTap = false;
        handler.removeCallbacks(singleTapTask);
    }

    private void setControlsVisible(boolean visible, boolean animate) {
        controlsVisible = visible;
        handler.removeCallbacks(autoHideTask);
        controlsLayer.animate().cancel();
        if (visible) {
            controlsLayer.setVisibility(View.VISIBLE);
            returnButton.setEnabled(true);
            closeButton.setEnabled(true);
            if (animate) {
                controlsLayer.setAlpha(0f);
                controlsLayer.animate().alpha(1f).setDuration(FADE_MS).withEndAction(null).start();
            } else {
                controlsLayer.setAlpha(1f);
            }
            scheduleAutoHideIfNeeded();
        } else {
            returnButton.setEnabled(false);
            closeButton.setEnabled(false);
            if (animate) {
                controlsLayer.animate().alpha(0f).setDuration(FADE_MS).withEndAction(() -> {
                    if (!controlsVisible) {
                        controlsLayer.setVisibility(View.GONE);
                    }
                }).start();
            } else {
                controlsLayer.setAlpha(0f);
                controlsLayer.setVisibility(View.GONE);
            }
        }
    }

    private void scheduleAutoHideIfNeeded() {
        handler.removeCallbacks(autoHideTask);
        if (!detached && controlsVisible && host.isVideoPlaying() && touchMode == MODE_NONE) {
            handler.postDelayed(autoHideTask, AUTO_HIDE_MS);
        }
    }

    public void onVideoSizeChanged(int width, int height, int sarNum, int sarDen, int rotation) {
        if (detached || width <= 0 || height <= 0) return;
        float aspect = (float) width / (float) height;
        if (sarNum > 0 && sarDen > 0) {
            aspect *= (float) sarNum / (float) sarDen;
        }
        if ((rotation % 180) != 0) {
            aspect = 1f / aspect;
        }
        aspect = sanitizeAspect(aspect);
        if (Math.abs(aspect - videoAspect) < 0.01f) return;
        videoAspect = aspect;
        reclampToScreen(false);
    }

    public void onPlaybackStateChanged(int state) {
        if (detached) return;
        syncHostViews();
        if (state == 4) {
            scheduleAutoHideIfNeeded();
        } else {
            handler.removeCallbacks(autoHideTask);
        }
    }

    public void onPlaybackCompleted() {
        if (detached) return;
        syncHostViews();
        handler.removeCallbacks(autoHideTask);
    }

    public void onConfigurationChanged(Configuration newConfig) {
        if (detached) return;
        reclampToScreen(true);
        handler.removeCallbacks(delayedReclampTask);
        handler.postDelayed(delayedReclampTask, 120L);
    }

    private void reclampToScreen(boolean checkBoundsChange) {
        if (detached) return;
        int[] bounds = queryScreenBounds();
        int screenW = bounds[0];
        int screenH = bounds[1];
        if (screenW <= 0 || screenH <= 0) return;

        int targetW = preferredWidth > 0 ? preferredWidth : defaultWidthPx(screenW, screenH, density);
        int[] sz = clampSize(targetW, videoAspect, screenW, screenH, density);
        int[] pos = clampPosition(lp.x, lp.y, sz[0], sz[1], screenW, screenH);

        boolean changed = lp.width != sz[0] || lp.height != sz[1]
                || lp.x != pos[0] || lp.y != pos[1]
                || lp.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        lastScreenW = screenW;
        lastScreenH = screenH;
        if (changed || !checkBoundsChange) {
            lp.width = sz[0];
            lp.height = sz[1];
            lp.x = pos[0];
            lp.y = pos[1];
            lp.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
            safeUpdateLayout();
        }
    }

    private void safeUpdateLayout() {
        if (detached || root.getParent() == null) return;
        lp.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        try {
            windowManager.updateViewLayout(root, lp);
            root.invalidateOutline();
        } catch (RuntimeException ignored) {
        }
    }

    public void saveGeometry() {
        if (lp.width <= 0) return;
        int widthToSave = preferredWidth > 0 ? preferredWidth : lp.width;
        prefs.edit()
                .putInt(PREF_X, lp.x)
                .putInt(PREF_Y, lp.y)
                .putInt(PREF_WIDTH, widthToSave)
                .apply();
    }

    public void detach() {
        if (detached) return;
        saveGeometry();
        detached = true;
        cancelPendingTap();
        handler.removeCallbacks(autoHideTask);
        handler.removeCallbacks(delayedReclampTask);
        if (displayManager != null && displayListener != null) {
            try {
                displayManager.unregisterDisplayListener(displayListener);
            } catch (RuntimeException ignored) {
            }
            displayListener = null;
        }
        controlsLayer.animate().cancel();
    }

    private void registerDisplayListener() {
        Object svc = context.getSystemService(Context.DISPLAY_SERVICE);
        if (!(svc instanceof DisplayManager)) return;
        displayManager = (DisplayManager) svc;
        displayListener = new DisplayManager.DisplayListener() {
            @Override public void onDisplayAdded(int displayId) {}
            @Override public void onDisplayRemoved(int displayId) {}
            @Override public void onDisplayChanged(int displayId) {
                if (detached || displayId != Display.DEFAULT_DISPLAY) return;
                int[] bounds = queryScreenBounds();
                if (bounds[0] != lastScreenW || bounds[1] != lastScreenH) {
                    reclampToScreen(true);
                    handler.removeCallbacks(delayedReclampTask);
                    handler.postDelayed(delayedReclampTask, 120L);
                }
            }
        };
        try {
            displayManager.registerDisplayListener(displayListener, handler);
        } catch (RuntimeException ignored) {
            displayListener = null;
        }
    }

    private int[] queryScreenBounds() {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                WindowMetrics metrics = windowManager.getCurrentWindowMetrics();
                Rect b = metrics.getBounds();
                Insets ins = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                int w = b.width() - ins.left - ins.right;
                int h = b.height() - ins.top - ins.bottom;
                if (w > 0 && h > 0) {
                    return new int[]{w, h};
                }
            } catch (RuntimeException ignored) {
            }
        }
        try {
            android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
            Display display = windowManager.getDefaultDisplay();
            if (display != null) {
                display.getMetrics(dm);
                if (dm.widthPixels > 0 && dm.heightPixels > 0) {
                    return new int[]{dm.widthPixels, dm.heightPixels};
                }
            }
        } catch (RuntimeException ignored) {
        }
        android.util.DisplayMetrics fallback = context.getResources().getDisplayMetrics();
        return new int[]{Math.max(1, fallback.widthPixels), Math.max(1, fallback.heightPixels)};
    }

    private int dp(int value) {
        return Math.max(1, Math.round(value * density));
    }

    /** Overlay container that draws a subtle 1px rounded border on top of the clipped video. */
    private static final class OverlayFrame extends FrameLayout {
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF borderRect = new RectF();
        private final float radius;

        OverlayFrame(Context context, float radius) {
            super(context);
            this.radius = radius;
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1f);
            borderPaint.setColor(WINDOW_BORDER);
            setWillNotDraw(false);
        }

        @Override protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w > 2 && h > 2) {
                borderRect.set(0.5f, 0.5f, w - 0.5f, h - 0.5f);
                canvas.drawRoundRect(borderRect, Math.max(0f, radius - 0.5f), Math.max(0f, radius - 0.5f), borderPaint);
            }
        }
    }

    /** Crisp pure-Java vector icons for return-to-video, close, and bottom-right resize handle. */
    private static final class MiniIconDrawable extends Drawable {
        static final int ICON_RETURN = 0;
        static final int ICON_CLOSE = 1;
        static final int ICON_RESIZE = 2;

        private final int type;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        MiniIconDrawable(int type, float density) {
            this.type = type;
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(Math.max(1.8f, 1.85f * density));
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float w = b.width();
            float h = b.height();
            float s = Math.min(w, h);
            float ox = b.left + (w - s) * 0.5f;
            float oy = b.top + (h - s) * 0.5f;

            if (type == ICON_CLOSE) {
                float p = s * 0.22f;
                canvas.drawLine(ox + p, oy + p, ox + s - p, oy + s - p, paint);
                canvas.drawLine(ox + s - p, oy + p, ox + p, oy + s - p, paint);
            } else if (type == ICON_RETURN) {
                // Rounded PiP-expand box with top-left outward arrow (matches u31_ref_mini_window.jpg).
                float pad = s * 0.14f;
                float left = ox + pad;
                float top = oy + pad;
                float right = ox + s - pad;
                float bottom = oy + s - pad;
                float midX = left + (right - left) * 0.44f;
                float midY = top + (bottom - top) * 0.44f;
                float r = s * 0.12f;

                path.rewind();
                path.moveTo(midX + s * 0.08f, top);
                path.lineTo(right - r, top);
                path.quadTo(right, top, right, top + r);
                path.lineTo(right, bottom - r);
                path.quadTo(right, bottom, right - r, bottom);
                path.lineTo(left + r, bottom);
                path.quadTo(left, bottom, left, bottom - r);
                path.lineTo(left, midY + s * 0.08f);
                canvas.drawPath(path, paint);

                // Top-left outward diagonal arrow.
                float ax1 = left + s * 0.02f;
                float ay1 = top + s * 0.02f;
                float ax2 = midX + s * 0.02f;
                float ay2 = midY + s * 0.02f;
                canvas.drawLine(ax2, ay2, ax1, ay1, paint);
                float head = s * 0.22f;
                path.rewind();
                path.moveTo(ax1 + head, ay1);
                path.lineTo(ax1, ay1);
                path.lineTo(ax1, ay1 + head);
                canvas.drawPath(path, paint);
            } else if (type == ICON_RESIZE) {
                // Bottom-right corner resize bracket (matches u31_ref_mini_window.jpg).
                float pad = s * 0.16f;
                float right = ox + s - pad;
                float bottom = oy + s - pad;
                float arm = s * 0.48f;
                path.rewind();
                path.moveTo(right, bottom - arm);
                path.lineTo(right, bottom - s * 0.08f);
                path.quadTo(right, bottom, right - s * 0.08f, bottom);
                path.lineTo(right - arm, bottom);
                canvas.drawPath(path, paint);

                // Subtle inner corner tick.
                float inner = s * 0.22f;
                canvas.drawLine(right - inner, bottom - inner * 0.35f, right - inner * 0.35f, bottom - inner, paint);
            }
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
