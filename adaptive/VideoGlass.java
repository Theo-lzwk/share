package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import java.util.ArrayList;
import java.util.List;

/**
 * Live frosted-glass backdrop for the full-screen video player controls (R06 rc.11 Group B).
 *
 * Captures downsampled (1/8) frames from the player's {@link TextureView} at {@link #CAPTURE_FPS}
 * while the control overlay is visible, blurs them once into a shared backdrop (GPU RenderEffect
 * on API 31+, reusable-buffer box blur on older APIs), and draws the aligned blurred region behind
 * each registered control with a dark frosted tint and 1px light edge highlight.
 *
 * Rollback switch: set {@link #PLAYER_RENDER_MODE} to {@link #RENDER_MODE_SURFACE} to switch both
 * MediaPlayerActivity and MediaPlayerService back to SurfaceView; capture then falls back to
 * {@link PixelCopy} (API 24+), or to Group A's fixed dark translucent fill when unavailable.
 */
public final class VideoGlass {
    private static final String LOG_TAG = "ShareFold";

    public static final int RENDER_MODE_SURFACE = 1;
    public static final int RENDER_MODE_TEXTURE = 2;

    /**
     * Single rollback switch for full-screen player and floating window render mode.
     * Change to {@link #RENDER_MODE_SURFACE} and rebuild classes4.dex to revert to SurfaceView.
     */
    public static final int PLAYER_RENDER_MODE = RENDER_MODE_TEXTURE;

    /** Frame capture rate while controls are visible and video is playing. */
    public static final int CAPTURE_FPS = 15;
    public static final long CAPTURE_INTERVAL_MS = 1000L / CAPTURE_FPS;

    /** Downsample divisor relative to the video render view dimensions. */
    public static final int DOWNSAMPLE_DIVISOR = 8;

    /** Minimum vertical overlap ratio with the video frame required before drawing blur. */
    public static final float MIN_BLUR_OVERLAP_RATIO = 0.20f;

    /** SharedPreferences key inside "adaptive_window" (default true). */
    public static final String PREF_PLAYER_GLASS = "player_glass_effect";

    // Group A fallback dark translucent surface and crisp 1px light stroke.
    private static final int FALLBACK_FILL = 0x8816181C;
    private static final int FROST_TINT = 0x7E242930;
    private static final int SURFACE_STROKE = 0x33FFFFFF;
    private static final int RIPPLE_COLOR = 0x33FFFFFF;

    private static final int MAX_PAUSED_RETRIES = 6;
    private static final int MAX_CONSECUTIVE_FAILURES = 3;

    public static int playerRenderMode() {
        return PLAYER_RENDER_MODE;
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return true;
        return SplitPreference.prefs(context).getBoolean(PREF_PLAYER_GLASS, true);
    }

    /**
     * Computes downsampled capture dimensions (~1/8 of render view size) bounded to a compact
     * range so GPU readback and blur stay fast without per-frame allocations.
     */
    public static int[] sampleSize(int viewWidth, int viewHeight, int divisor) {
        if (viewWidth <= 0 || viewHeight <= 0 || divisor <= 0) return new int[]{0, 0};
        int w = Math.max(16, (viewWidth + divisor - 1) / divisor);
        int h = Math.max(16, (viewHeight + divisor - 1) / divisor);
        w = Math.min(w, 360);
        h = Math.min(h, 360);
        return new int[]{w, h};
    }

    /** Vertical intersection length (px) between two vertical spans [aTop, aBottom] and [bTop, bBottom]. */
    public static float verticalOverlap(float aTop, float aBottom, float bTop, float bBottom) {
        if (aBottom <= aTop || bBottom <= bTop) return 0f;
        float top = Math.max(aTop, bTop);
        float bottom = Math.min(aBottom, bBottom);
        return bottom > top ? bottom - top : 0f;
    }

    /**
     * Returns {@code true} when a control barely grazes the video edge (vertical overlap strictly
     * greater than 0 and less than {@link #MIN_BLUR_OVERLAP_RATIO} of the control's height), so
     * {@link #drawBackdropFor(Canvas, View)} skips the blurred frame and keeps a uniform frost fill.
     */
    public static boolean shouldSkipEdgeBlur(
            float videoTop, float videoBottom, float targetTop, float targetBottom) {
        float targetH = targetBottom - targetTop;
        if (targetH <= 0f) return false;
        float overlap = verticalOverlap(videoTop, videoBottom, targetTop, targetBottom);
        return overlap > 0f && overlap < targetH * MIN_BLUR_OVERLAP_RATIO;
    }

    /**
     * Single surface choke point invoked by {@link PlayerChrome#applySurface(View)}.
     * Installs a {@link FrostDrawable} backed by Group A's fallback fill until attached to a live
     * {@link VideoGlass} session, while preserving rounded outline clipping and touch ripple.
     */
    public static void applySurface(View view) {
        if (view == null) return;
        Drawable current = view.getBackground();
        FrostDrawable frost = current instanceof FrostDrawable
                ? (FrostDrawable) current
                : new FrostDrawable(view);
        if (current != frost) {
            view.setBackground(frost);
        }
        view.setClipToOutline(true);
        if (Build.VERSION.SDK_INT >= 23 && view.isClickable()) {
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.RECTANGLE);
            mask.setCornerRadius(9999f);
            mask.setColor(Color.WHITE);
            view.setForeground(new RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), null, mask));
        }
    }

    public static VideoGlass attach(Activity activity, ViewGroup playerView, PlayerChrome chrome) {
        if (activity == null || playerView == null || chrome == null) return null;
        return new VideoGlass(activity, playerView, chrome.getSurfaceViews());
    }

    private final Activity activity;
    private final ViewGroup playerView;
    private final float density;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<FrostDrawable> drawables = new ArrayList<>();
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final int[] parentPos = new int[2];
    private final int[] targetPos = new int[2];
    private final Rect dstRect = new Rect();

    private final SharedPreferences prefs;
    private final SharedPreferences.OnSharedPreferenceChangeListener prefListener =
            (sp, key) -> {
                if (PREF_PLAYER_GLASS.equals(key) || key == null) {
                    handler.post(this::refreshPreference);
                }
            };

    private View cachedRenderView;
    private Bitmap captureBitmap;
    private Bitmap blurredBitmap;
    private int[] blurScratch;
    private int[] blurPixels;
    private GpuBlur gpuBlur;
    private int frameW;
    private int frameH;
    private boolean hasValidFrame;
    private boolean pixelCopyInFlight;
    private int captureGeneration;
    private int consecutiveFailures;

    private boolean enabled;
    private boolean chromeVisible;
    private boolean playing;
    private boolean activityResumed = true;
    private boolean activityStopped;
    private boolean destroyed;

    private boolean sessionActive;
    private long sessionStartMs;
    private int sessionFrames;
    private boolean tickerScheduled;
    private boolean pausedSnapshotCaptured;
    private int pausedRetries;

    private final Runnable captureTick = new Runnable() {
        @Override public void run() {
            tickerScheduled = false;
            if (!canCaptureNow()) return;
            boolean ok = captureOneFrame();
            if (playing) {
                scheduleNextTick();
            } else if (ok) {
                pausedSnapshotCaptured = true;
            } else if (!pausedSnapshotCaptured && pausedRetries < MAX_PAUSED_RETRIES) {
                pausedRetries++;
                scheduleNextTick();
            }
        }
    };

    private VideoGlass(Activity activity, ViewGroup playerView, List<View> surfaceViews) {
        this.activity = activity;
        this.playerView = playerView;
        this.density = activity.getResources().getDisplayMetrics().density;
        this.prefs = SplitPreference.prefs(activity);
        this.enabled = prefs.getBoolean(PREF_PLAYER_GLASS, true);
        prefs.registerOnSharedPreferenceChangeListener(prefListener);

        if (surfaceViews != null) {
            for (int i = 0; i < surfaceViews.size(); i++) {
                View v = surfaceViews.get(i);
                if (v == null) continue;
                Drawable bg = v.getBackground();
                if (!(bg instanceof FrostDrawable)) {
                    applySurface(v);
                    bg = v.getBackground();
                }
                if (bg instanceof FrostDrawable) {
                    FrostDrawable fd = (FrostDrawable) bg;
                    fd.bind(this);
                    drawables.add(fd);
                }
            }
        }
    }

    public void onChromeVisibilityChanged(boolean visible, boolean isPlaying) {
        if (destroyed) return;
        chromeVisible = visible;
        playing = isPlaying;
        if (visible) {
            enabled = prefs.getBoolean(PREF_PLAYER_GLASS, true);
            pausedSnapshotCaptured = false;
            pausedRetries = 0;
            if (!enabled || activityStopped || !activityResumed) {
                invalidateSurfaces();
                return;
            }
            beginSessionIfNeeded();
            triggerCaptureForCurrentState();
        } else {
            // Stop capturing immediately; keep the last blurred frame briefly for the 150ms fade-out.
            stopCapture(false);
        }
    }

    public void onPlaybackStateChanged(int state) {
        if (destroyed) return;
        boolean nowPlaying = (state == 4);
        boolean wasPlaying = playing;
        playing = nowPlaying;
        if (!chromeVisible || !enabled || activityStopped || !activityResumed) return;

        if (nowPlaying) {
            pausedSnapshotCaptured = false;
            pausedRetries = 0;
            beginSessionIfNeeded();
            if (!tickerScheduled) {
                captureOneFrame();
                scheduleNextTick();
            }
        } else {
            cancelScheduledTick();
            if (!pausedSnapshotCaptured) {
                // Capture one resting frame on pause/completion, then stay idle.
                if (wasPlaying || sessionFrames == 0) {
                    boolean ok = captureOneFrame();
                    if (ok) {
                        pausedSnapshotCaptured = true;
                    } else if (pausedRetries < MAX_PAUSED_RETRIES) {
                        pausedRetries++;
                        scheduleNextTick();
                    }
                } else {
                    pausedSnapshotCaptured = true;
                }
            }
        }
    }

    public void onResume() {
        if (destroyed) return;
        activityResumed = true;
        activityStopped = false;
        refreshPreference();
    }

    public void onPause() {
        if (destroyed) return;
        activityResumed = false;
        stopCapture(false);
    }

    public void onStop() {
        if (destroyed) return;
        activityResumed = false;
        activityStopped = true;
        stopCapture(true);
    }

    public void onDestroy() {
        if (destroyed) return;
        destroyed = true;
        prefs.unregisterOnSharedPreferenceChangeListener(prefListener);
        stopCapture(true);
        cachedRenderView = null;
        for (int i = 0; i < drawables.size(); i++) {
            drawables.get(i).bind(null);
        }
        drawables.clear();
    }

    private void refreshPreference() {
        if (destroyed) return;
        boolean next = prefs.getBoolean(PREF_PLAYER_GLASS, true);
        enabled = next;
        if (!enabled) {
            stopCapture(true);
            invalidateSurfaces();
            return;
        }
        if (chromeVisible && activityResumed && !activityStopped) {
            pausedSnapshotCaptured = false;
            pausedRetries = 0;
            beginSessionIfNeeded();
            triggerCaptureForCurrentState();
        } else {
            invalidateSurfaces();
        }
    }

    private boolean canCaptureNow() {
        return !destroyed && enabled && chromeVisible && activityResumed && !activityStopped;
    }

    private void beginSessionIfNeeded() {
        if (!sessionActive) {
            sessionActive = true;
            sessionStartMs = SystemClock.elapsedRealtime();
            sessionFrames = 0;
            consecutiveFailures = 0;
        }
    }

    private void triggerCaptureForCurrentState() {
        cancelScheduledTick();
        if (!canCaptureNow()) return;
        boolean ok = captureOneFrame();
        if (playing) {
            scheduleNextTick();
        } else if (ok) {
            pausedSnapshotCaptured = true;
        } else if (pausedRetries < MAX_PAUSED_RETRIES) {
            pausedRetries++;
            scheduleNextTick();
        }
    }

    private void scheduleNextTick() {
        if (tickerScheduled || !canCaptureNow()) return;
        tickerScheduled = true;
        handler.postDelayed(captureTick, CAPTURE_INTERVAL_MS);
    }

    private void cancelScheduledTick() {
        tickerScheduled = false;
        handler.removeCallbacks(captureTick);
    }

    private void stopCapture(boolean releaseBuffers) {
        cancelScheduledTick();
        captureGeneration++;
        pixelCopyInFlight = false;
        pausedSnapshotCaptured = false;
        pausedRetries = 0;
        if (sessionActive) {
            long ms = Math.max(0L, SystemClock.elapsedRealtime() - sessionStartMs);
            Log.d(LOG_TAG, "glass stop frames=" + sessionFrames + " ms=" + ms);
            sessionActive = false;
            sessionFrames = 0;
        }
        if (releaseBuffers) {
            releaseResources();
        }
    }

    private void releaseResources() {
        hasValidFrame = false;
        frameW = 0;
        frameH = 0;
        if (gpuBlur != null) {
            gpuBlur.discard();
            gpuBlur = null;
        }
        // Detach without hard-recycling while an async PixelCopy could still hold a reference.
        captureBitmap = null;
        blurredBitmap = null;
        blurScratch = null;
        blurPixels = null;
    }

    private View findRenderView() {
        if (cachedRenderView != null && cachedRenderView.isAttachedToWindow()
                && cachedRenderView.getWidth() > 0 && cachedRenderView.getHeight() > 0) {
            ViewParent p = cachedRenderView.getParent();
            if (p instanceof ViewGroup && ((ViewGroup) p).getChildAt(0) == cachedRenderView) {
                return cachedRenderView;
            }
        }
        cachedRenderView = findRenderViewInTree(playerView);
        return cachedRenderView;
    }

    private static View findRenderViewInTree(View view) {
        if (view instanceof TextureView || view instanceof SurfaceView) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findRenderViewInTree(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private boolean ensureCaptureBitmap(int w, int h) {
        if (w <= 0 || h <= 0) return false;
        if (captureBitmap != null && !captureBitmap.isRecycled()
                && captureBitmap.getWidth() == w && captureBitmap.getHeight() == h) {
            return true;
        }
        try {
            captureBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            return true;
        } catch (OutOfMemoryError | IllegalArgumentException e) {
            captureBitmap = null;
            return false;
        }
    }

    private boolean captureOneFrame() {
        if (!canCaptureNow()) return false;
        View render = findRenderView();
        if (render == null || !render.isAttachedToWindow()) return false;
        int vw = render.getWidth();
        int vh = render.getHeight();
        if (vw <= 0 || vh <= 0) return false;

        int[] size = sampleSize(vw, vh, DOWNSAMPLE_DIVISOR);
        int w = size[0];
        int h = size[1];
        if (w <= 0 || h <= 0) return false;

        if (render instanceof TextureView) {
            TextureView tv = (TextureView) render;
            if (!tv.isAvailable()) return false;
            if (!ensureCaptureBitmap(w, h)) {
                markCaptureFailure();
                return false;
            }
            try {
                Bitmap out = tv.getBitmap(captureBitmap);
                if (out == null) {
                    markCaptureFailure();
                    return false;
                }
                applyCapturedBitmap(out, w, h);
                return true;
            } catch (RuntimeException e) {
                markCaptureFailure();
                return false;
            }
        }

        if (render instanceof SurfaceView) {
            return captureSurfaceView((SurfaceView) render, w, h);
        }

        return false;
    }

    private boolean captureSurfaceView(SurfaceView sv, int w, int h) {
        if (Build.VERSION.SDK_INT < 24) {
            markCaptureFailure();
            return false;
        }
        if (pixelCopyInFlight) return hasValidFrame;
        SurfaceHolder holder = sv.getHolder();
        Surface surface = holder != null ? holder.getSurface() : null;
        if (surface == null || !surface.isValid()) return false;
        if (!ensureCaptureBitmap(w, h)) {
            markCaptureFailure();
            return false;
        }

        final Bitmap target = captureBitmap;
        final int ticket = captureGeneration;
        pixelCopyInFlight = true;
        try {
            PixelCopy.request(sv, target, result -> {
                pixelCopyInFlight = false;
                if (destroyed || ticket != captureGeneration || !canCaptureNow()) return;
                if (result == PixelCopy.SUCCESS) {
                    applyCapturedBitmap(target, w, h);
                    if (!playing) pausedSnapshotCaptured = true;
                } else {
                    markCaptureFailure();
                }
            }, handler);
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            pixelCopyInFlight = false;
            markCaptureFailure();
            return false;
        }
    }

    private void applyCapturedBitmap(Bitmap src, int w, int h) {
        consecutiveFailures = 0;
        frameW = w;
        frameH = h;
        if (Build.VERSION.SDK_INT >= 31) {
            if (gpuBlur == null) {
                gpuBlur = new GpuBlur(density);
            }
            gpuBlur.record(src, w, h, bitmapPaint);
        } else {
            runCpuBoxBlur(src, w, h);
        }
        hasValidFrame = true;
        if (sessionActive) sessionFrames++;
        invalidateSurfaces();
    }

    private void markCaptureFailure() {
        consecutiveFailures++;
        if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES && hasValidFrame) {
            hasValidFrame = false;
            invalidateSurfaces();
        }
    }

    private void invalidateSurfaces() {
        for (int i = 0; i < drawables.size(); i++) {
            FrostDrawable fd = drawables.get(i);
            View v = fd.hostView;
            if (v != null && v.getVisibility() == View.VISIBLE) {
                v.invalidate();
            }
        }
    }

    /**
     * Draws the shared blurred video backdrop aligned to {@code target}'s local coordinates.
     * Returns {@code true} if a valid blurred backdrop was rendered; {@code false} instructs the
     * caller to use Group A's fixed dark translucent fallback.
     */
    boolean drawBackdropFor(Canvas canvas, View target) {
        if (!enabled || !hasValidFrame || target == null || frameW <= 0 || frameH <= 0) {
            return false;
        }
        View render = findRenderView();
        if (render == null || !render.isAttachedToWindow()) return false;
        int tvW = render.getWidth();
        int tvH = render.getHeight();
        if (tvW <= 0 || tvH <= 0) return false;

        boolean useGpu = Build.VERSION.SDK_INT >= 31
                && canvas.isHardwareAccelerated()
                && gpuBlur != null
                && gpuBlur.isReady();
        if (!useGpu && (blurredBitmap == null || blurredBitmap.isRecycled())) {
            return false;
        }

        ViewParent parent = render.getParent();
        float cx;
        float cy;
        if (parent instanceof View) {
            View pv = (View) parent;
            pv.getLocationInWindow(parentPos);
            cx = parentPos[0] - pv.getScrollX() + render.getLeft() + render.getTranslationX() + tvW * 0.5f;
            cy = parentPos[1] - pv.getScrollY() + render.getTop() + render.getTranslationY() + tvH * 0.5f;
        } else {
            render.getLocationInWindow(parentPos);
            cx = parentPos[0] + tvW * 0.5f;
            cy = parentPos[1] + tvH * 0.5f;
        }
        target.getLocationInWindow(targetPos);

        float rot = render.getRotation();
        float visualHalfH;
        if (rot == 0f || rot == 180f || rot == -180f) {
            visualHalfH = tvH * 0.5f;
        } else {
            double rad = Math.toRadians(rot);
            visualHalfH = (float) (tvH * Math.abs(Math.cos(rad)) + tvW * Math.abs(Math.sin(rad))) * 0.5f;
        }
        float videoTop = cy - visualHalfH;
        float videoBottom = cy + visualHalfH;
        float targetTop = targetPos[1];
        float targetBottom = targetTop + target.getHeight();
        if (shouldSkipEdgeBlur(videoTop, videoBottom, targetTop, targetBottom)) {
            // Skip blurred frame when the capsule barely grazes the video edge (<20% height);
            // return true so FrostDrawable keeps the uniform FROST_TINT + stroke.
            return true;
        }

        int saved = canvas.save();
        canvas.translate(cx - targetPos[0], cy - targetPos[1]);
        if (rot != 0f) {
            canvas.rotate(rot);
        }
        canvas.translate(-tvW * 0.5f, -tvH * 0.5f);
        canvas.scale(tvW / (float) frameW, tvH / (float) frameH);
        if (useGpu) {
            gpuBlur.draw(canvas);
        } else {
            dstRect.set(0, 0, frameW, frameH);
            canvas.drawBitmap(blurredBitmap, null, dstRect, bitmapPaint);
        }
        canvas.restoreToCount(saved);
        return true;
    }

    /**
     * Lightweight pure-Java 2-pass separable box blur for API < 31 using reused buffers.
     */
    private void runCpuBoxBlur(Bitmap src, int w, int h) {
        int count = w * h;
        if (blurPixels == null || blurPixels.length != count) {
            blurPixels = new int[count];
            blurScratch = new int[count];
        }
        if (blurredBitmap == null || blurredBitmap.isRecycled()
                || blurredBitmap.getWidth() != w || blurredBitmap.getHeight() != h) {
            blurredBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        }
        src.getPixels(blurPixels, 0, w, 0, 0, w, h);
        int radius = Math.max(2, Math.min(8, Math.round(3f * density)));
        boxBlurHorizontal(blurPixels, blurScratch, w, h, radius);
        boxBlurVertical(blurScratch, blurPixels, w, h, radius);
        boxBlurHorizontal(blurPixels, blurScratch, w, h, radius);
        boxBlurVertical(blurScratch, blurPixels, w, h, radius);
        blurredBitmap.setPixels(blurPixels, 0, w, 0, 0, w, h);
    }

    private static void boxBlurHorizontal(int[] in, int[] out, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int c = in[row + clamp(i, 0, w - 1)];
                sr += (c >> 16) & 0xFF;
                sg += (c >> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int x = 0; x < w; x++) {
                out[row + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int add = in[row + clamp(x + r + 1, 0, w - 1)];
                int sub = in[row + clamp(x - r, 0, w - 1)];
                sr += ((add >> 16) & 0xFF) - ((sub >> 16) & 0xFF);
                sg += ((add >> 8) & 0xFF) - ((sub >> 8) & 0xFF);
                sb += (add & 0xFF) - (sub & 0xFF);
            }
        }
    }

    private static void boxBlurVertical(int[] in, int[] out, int w, int h, int r) {
        int div = r * 2 + 1;
        for (int x = 0; x < w; x++) {
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int c = in[clamp(i, 0, h - 1) * w + x];
                sr += (c >> 16) & 0xFF;
                sg += (c >> 8) & 0xFF;
                sb += c & 0xFF;
            }
            for (int y = 0; y < h; y++) {
                out[y * w + x] = 0xFF000000 | ((sr / div) << 16) | ((sg / div) << 8) | (sb / div);
                int add = in[clamp(y + r + 1, 0, h - 1) * w + x];
                int sub = in[clamp(y - r, 0, h - 1) * w + x];
                sr += ((add >> 16) & 0xFF) - ((sub >> 16) & 0xFF);
                sg += ((add >> 8) & 0xFF) - ((sub >> 8) & 0xFF);
                sb += (add & 0xFF) - (sub & 0xFF);
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    /** Isolated API 31+ RenderNode + RenderEffect blur holder for ART verifier safety on API 21-30. */
    private static final class GpuBlur {
        private final RenderNode node = new RenderNode("Share video frost");
        private final Rect rect = new Rect();
        private boolean ready;

        GpuBlur(float density) {
            float radius = Math.max(3f, 24f * density / DOWNSAMPLE_DIVISOR);
            node.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
        }

        void record(Bitmap src, int w, int h, Paint paint) {
            node.setPosition(0, 0, w, h);
            rect.set(0, 0, w, h);
            Canvas c = node.beginRecording(w, h);
            try {
                c.drawBitmap(src, null, rect, paint);
            } finally {
                node.endRecording();
            }
            ready = true;
        }

        boolean isReady() {
            return ready && node.hasDisplayList();
        }

        void draw(Canvas canvas) {
            canvas.drawRenderNode(node);
        }

        void discard() {
            ready = false;
            node.discardDisplayList();
        }
    }

    private static final class FrostDrawable extends Drawable {
        final View hostView;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final RectF edgeRect = new RectF();
        private VideoGlass owner;

        FrostDrawable(View hostView) {
            this.hostView = hostView;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1f);
            strokePaint.setColor(SURFACE_STROKE);
        }

        void bind(VideoGlass owner) {
            this.owner = owner;
            invalidateSelf();
        }

        @Override protected void onBoundsChange(Rect b) {
            edgeRect.set(b.left + 0.5f, b.top + 0.5f, b.right - 0.5f, b.bottom - 0.5f);
        }

        @Override public void getOutline(Outline outline) {
            Rect b = getBounds();
            if (!b.isEmpty()) {
                outline.setRoundRect(b, Math.min(b.width(), b.height()) * 0.5f);
            }
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float r = Math.min(b.width(), b.height()) * 0.5f;

            int saved = canvas.save();
            clipPath.rewind();
            clipPath.addRoundRect(b.left, b.top, b.right, b.bottom, r, r, Path.Direction.CW);
            canvas.clipPath(clipPath);

            boolean blurred = owner != null && owner.drawBackdropFor(canvas, hostView);
            fillPaint.setColor(blurred ? FROST_TINT : FALLBACK_FILL);
            canvas.drawRect(b, fillPaint);

            float strokeR = Math.max(0f, r - 0.5f);
            canvas.drawRoundRect(edgeRect, strokeR, strokeR, strokePaint);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
