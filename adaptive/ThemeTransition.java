package com.hengye.share.ui.adaptive;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Eliminates the two-step theme flash on StatusActivity by capturing the current window via
 * PixelCopy (preserving RenderEffect glass blur), applying the theme and rebuilding fragments
 * underneath, and cross-fading the snapshot out once the new feed draws its first frame.
 */
public final class ThemeTransition {
    public interface Host {
        void applyThemeChange(Object theme);
    }

    public static final long FADE_DURATION_MS = 180L;
    public static final long MAX_OVERLAY_MS = 1000L;
    public static final long COPY_TIMEOUT_MS = 120L;
    public static final long WAIT_EVENT_TIMEOUT_MS = 250L;
    public static final long FEED_FALLBACK_MS = 160L;

    private static final int STATE_IDLE = 0;
    private static final int STATE_CAPTURING = 1;
    private static final int STATE_CAPTURED_WAITING_EVENT = 2;
    private static final int STATE_WAITING_FEED = 3;
    private static final int STATE_FADING = 4;

    private static final WeakHashMap<Activity, Session> sessions = new WeakHashMap<>();
    private static WeakReference<Activity> activeHomeRef;

    private ThemeTransition() {}

    public static boolean canCapture(int sdkInt, boolean attached, boolean shown,
            boolean hardwareAccelerated, int width, int height, boolean secure) {
        return sdkInt >= 26 && attached && shown && hardwareAccelerated
                && width > 0 && height > 0 && !secure;
    }

    public static long clampFadeDuration(long durationMs) {
        if (durationMs < 150L) return 150L;
        if (durationMs > 200L) return 200L;
        return durationMs;
    }

    static void onActivityResumed(Activity activity) {
        if (activity instanceof Host) {
            activeHomeRef = new WeakReference<>(activity);
        }
    }

    static void onActivityPaused(Activity activity) {
        if (activity != null && activeHomeRef != null && activeHomeRef.get() == activity) {
            activeHomeRef = null;
        }
    }

    static void onActivityDestroyed(Activity activity) {
        onActivityPaused(activity);
        if (activity == null) return;
        Session session = sessions.remove(activity);
        if (session != null) session.cleanup(false);
    }

    private static Activity activeHome() {
        Activity a = activeHomeRef == null ? null : activeHomeRef.get();
        if (a == null || a.isFinishing() || a.isDestroyed()) return null;
        return a;
    }

    /**
     * Called synchronously from BarColors.palette() when body surface changes while StatusActivity
     * is in the foreground, capturing the old GPU buffer before any Choreographer VSync can draw
     * the updated theme colors ahead of EventBus delivery.
     */
    static void prepareBeforeTheme() {
        Activity home = activeHome();
        if (!(home instanceof Host)) return;
        Session session = getOrCreate(home);
        if (session == null || session.reentering) return;
        session.startCapture(null);
    }

    /**
     * Called at the very start of StatusActivity.onThemeChange(LRy).
     * Returns true when execution is deferred until PixelCopy finishes (~2-5ms).
     */
    public static boolean intercept(Activity activity, Object theme) {
        if (!(activity instanceof Host) || theme == null) return false;
        Session session = getOrCreate(activity);
        if (session == null) return false;
        if (session.reentering) return false;
        if (session.state == STATE_CAPTURED_WAITING_EVENT) {
            session.mainHandler.removeCallbacks(session.waitEventTimeoutTask);
            session.state = STATE_WAITING_FEED;
            return false;
        }
        if (session.state == STATE_CAPTURING) {
            session.pendingTheme = theme;
            return true;
        }
        if (activity != activeHome()) {
            session.cleanup(false);
            return false;
        }
        return session.startCapture(theme);
    }

    /** Called at the end of StatusActivity.onThemeChange(LRy) after fragments are replaced. */
    public static void onThemeApplied(Activity activity) {
        if (activity == null) return;
        Session session = sessions.get(activity);
        if (session == null) return;
        session.onThemeApplied();
    }

    /** Called by FeedScroll when the newly created Te Fragment binds its cached feed list. */
    static void onFeedBound(View recyclerView) {
        if (recyclerView == null) return;
        Activity activity = AdaptiveWindow.owner(recyclerView);
        if (activity == null) return;
        Session session = sessions.get(activity);
        if (session == null) return;
        session.onFeedBound(recyclerView);
    }

    private static Session getOrCreate(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        Session session = sessions.get(activity);
        if (session != null) return session;
        Window window = activity.getWindow();
        View decor = window == null ? null : window.peekDecorView();
        if (!(decor instanceof ViewGroup)) return null;
        session = new Session(activity, window, (ViewGroup) decor);
        sessions.put(activity, session);
        return session;
    }

    private static final class Session {
        final Activity activity;
        final Window window;
        final ViewGroup decor;
        final Handler mainHandler = new Handler(Looper.getMainLooper());

        int generation;
        int state = STATE_IDLE;
        boolean reentering;
        Object pendingTheme;
        OverlayView overlay;
        Bitmap bitmap;
        ViewTreeObserver.OnPreDrawListener freezePreDraw;
        View boundFeed;
        ViewTreeObserver.OnPreDrawListener feedPreDraw;
        int feedDrawFrames;
        ValueAnimator fadeAnimator;

        final Runnable copyTimeoutTask = this::onCopyTimeout;
        final Runnable waitEventTimeoutTask = () -> cleanup(false);
        final Runnable feedFallbackTask = () -> startFadeOut(generation);
        final Runnable hardTimeoutTask = () -> cleanup(false);

        Session(Activity activity, Window window, ViewGroup decor) {
            this.activity = activity;
            this.window = window;
            this.decor = decor;
        }

        boolean startCapture(Object themeOrNull) {
            cleanup(false);
            if (activity.isFinishing() || activity.isDestroyed()) return false;
            boolean secure = (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
            int width = decor.getWidth();
            int height = decor.getHeight();
            if (!canCapture(Build.VERSION.SDK_INT, decor.isAttachedToWindow(), decor.isShown(),
                    decor.isHardwareAccelerated(), width, height, secure)) {
                return false;
            }
            Bitmap bmp;
            try {
                bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            } catch (OutOfMemoryError | RuntimeException ignored) {
                return false;
            }
            pendingTheme = themeOrNull;
            state = STATE_CAPTURING;
            int ticket = generation;
            installFreezePreDraw();
            mainHandler.postDelayed(copyTimeoutTask, COPY_TIMEOUT_MS);
            try {
                PixelCopy.request(window, bmp, result -> onCopyFinished(ticket, bmp, result), mainHandler);
            } catch (RuntimeException ignored) {
                mainHandler.removeCallbacks(copyTimeoutTask);
                removeFreezePreDraw();
                recycleQuietly(bmp);
                pendingTheme = null;
                state = STATE_IDLE;
                return false;
            }
            return true;
        }

        private void onCopyTimeout() {
            if (state != STATE_CAPTURING) return;
            removeFreezePreDraw();
            generation++;
            state = STATE_IDLE;
            flushPendingTheme();
        }

        private void onCopyFinished(int ticket, Bitmap bmp, int result) {
            mainHandler.removeCallbacks(copyTimeoutTask);
            removeFreezePreDraw();
            if (ticket != generation || activity.isFinishing() || activity.isDestroyed()) {
                recycleQuietly(bmp);
                return;
            }
            if (result != PixelCopy.SUCCESS) {
                recycleQuietly(bmp);
                state = STATE_IDLE;
                flushPendingTheme();
                return;
            }
            OverlayView view = new OverlayView(activity, bmp);
            try {
                decor.addView(view, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                view.bringToFront();
            } catch (RuntimeException ignored) {
                recycleQuietly(bmp);
                state = STATE_IDLE;
                flushPendingTheme();
                return;
            }
            this.bitmap = bmp;
            this.overlay = view;
            mainHandler.postDelayed(hardTimeoutTask, MAX_OVERLAY_MS);

            if (pendingTheme != null) {
                state = STATE_WAITING_FEED;
                flushPendingTheme();
            } else {
                state = STATE_CAPTURED_WAITING_EVENT;
                mainHandler.postDelayed(waitEventTimeoutTask, WAIT_EVENT_TIMEOUT_MS);
            }
        }

        private void flushPendingTheme() {
            Object theme = pendingTheme;
            pendingTheme = null;
            if (theme == null || activity.isFinishing() || activity.isDestroyed()) return;
            reentering = true;
            try {
                ((Host) activity).applyThemeChange(theme);
            } finally {
                reentering = false;
            }
        }

        void onThemeApplied() {
            if (overlay == null) return;
            if (state == STATE_FADING) return;
            state = STATE_WAITING_FEED;
            mainHandler.removeCallbacks(feedFallbackTask);
            mainHandler.postDelayed(feedFallbackTask, FEED_FALLBACK_MS);
            if (boundFeed != null) {
                watchFeedFirstFrame(boundFeed, generation);
            }
        }

        void onFeedBound(View recyclerView) {
            if (overlay == null || state != STATE_WAITING_FEED) return;
            watchFeedFirstFrame(recyclerView, generation);
        }

        private void watchFeedFirstFrame(View recyclerView, int ticket) {
            removeFeedPreDraw();
            boundFeed = recyclerView;
            feedDrawFrames = 0;
            ViewTreeObserver observer = recyclerView.getViewTreeObserver();
            if (observer == null || !observer.isAlive()) {
                recyclerView.postOnAnimation(() -> startFadeOut(ticket));
                return;
            }
            feedPreDraw = new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (ticket != generation || overlay == null) {
                        removeFeedPreDraw();
                        return true;
                    }
                    boolean laidOut = recyclerView.getWidth() > 0 && recyclerView.getHeight() > 0;
                    int children = recyclerView instanceof ViewGroup ? ((ViewGroup) recyclerView).getChildCount() : 1;
                    if (laidOut && (children > 0 || ++feedDrawFrames >= 2)) {
                        removeFeedPreDraw();
                        // Let this first rendered frame commit under the overlay, then cross-fade.
                        recyclerView.postOnAnimation(() -> startFadeOut(ticket));
                    }
                    return true;
                }
            };
            observer.addOnPreDrawListener(feedPreDraw);
        }

        private void startFadeOut(int ticket) {
            if (ticket != generation || overlay == null || state == STATE_FADING) return;
            mainHandler.removeCallbacks(feedFallbackTask);
            removeFeedPreDraw();
            state = STATE_FADING;
            OverlayView target = overlay;
            ValueAnimator anim = ValueAnimator.ofFloat(target.getAlpha(), 0f);
            anim.setDuration(clampFadeDuration(FADE_DURATION_MS));
            anim.setInterpolator(new DecelerateInterpolator());
            anim.addUpdateListener(a -> {
                if (overlay == target) target.setAlpha((Float) a.getAnimatedValue());
            });
            anim.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (fadeAnimator == animation) {
                        fadeAnimator = null;
                        cleanup(false);
                    }
                }
            });
            fadeAnimator = anim;
            anim.start();
        }

        void cleanup(boolean preservePending) {
            generation++;
            mainHandler.removeCallbacks(copyTimeoutTask);
            mainHandler.removeCallbacks(waitEventTimeoutTask);
            mainHandler.removeCallbacks(feedFallbackTask);
            mainHandler.removeCallbacks(hardTimeoutTask);
            removeFreezePreDraw();
            removeFeedPreDraw();
            if (!preservePending) pendingTheme = null;
            ValueAnimator anim = fadeAnimator;
            fadeAnimator = null;
            if (anim != null) anim.cancel();
            OverlayView view = overlay;
            overlay = null;
            if (view != null) {
                view.clearBitmap();
                if (view.getParent() instanceof ViewGroup) {
                    ((ViewGroup) view.getParent()).removeView(view);
                }
            }
            Bitmap bmp = bitmap;
            bitmap = null;
            recycleQuietly(bmp);
            boundFeed = null;
            feedDrawFrames = 0;
            state = STATE_IDLE;
        }

        private void installFreezePreDraw() {
            removeFreezePreDraw();
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer == null || !observer.isAlive()) return;
            freezePreDraw = () -> false;
            observer.addOnPreDrawListener(freezePreDraw);
        }

        private void removeFreezePreDraw() {
            ViewTreeObserver.OnPreDrawListener listener = freezePreDraw;
            freezePreDraw = null;
            if (listener == null) return;
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(listener);
        }

        private void removeFeedPreDraw() {
            ViewTreeObserver.OnPreDrawListener listener = feedPreDraw;
            View feed = boundFeed;
            feedPreDraw = null;
            if (listener == null || feed == null) return;
            ViewTreeObserver observer = feed.getViewTreeObserver();
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(listener);
        }

        private static void recycleQuietly(Bitmap bmp) {
            if (bmp != null && !bmp.isRecycled()) bmp.recycle();
        }
    }

    private static final class OverlayView extends View {
        private Bitmap bitmap;
        private final Rect dst = new Rect();
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);

        OverlayView(Context context, Bitmap bitmap) {
            super(context);
            this.bitmap = bitmap;
            setClickable(false);
            setFocusable(false);
            setFitsSystemWindows(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            setElevation(10000f);
        }

        void clearBitmap() {
            bitmap = null;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            return false;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Bitmap bmp = bitmap;
            if (bmp == null || bmp.isRecycled()) return;
            dst.set(0, 0, getWidth(), getHeight());
            canvas.drawBitmap(bmp, null, dst, paint);
        }
    }
}
