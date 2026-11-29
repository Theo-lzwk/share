package com.hengye.share.ui.adaptive;

import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.*;

/** One quick-publish panel, sampling the underlying detail window in window coordinates. */
public final class PanelBackdrop implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
    private static final int FIRST_FADE_MS = 150;
    private static final int SOURCE_FRAME_TIMEOUT_MS = 250;
    private static final int MAX_CAPTURE_RETRIES = 2;
    private final View panel, tools;
    private final Window source;
    private final Drawable original, originalTools;
    private final boolean dark;
    private final int[] panelPosition = new int[2], decorPosition = new int[2];
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean waitingForSourceFrame, pending, closed, shown, originalDrawn;
    private int generation, sourceWidth, sourceHeight, sourceDisplay, lastX, lastY;
    private int failedCaptures;
    private View retryDecor;
    private Update sourceRefresh = Update.NONE;
    private SourceFrameWait frameWait;
    private Snapshot cachedSnapshot;
    private Frost frost;
    private final Runnable sourceFrameTimeout = () -> {
        if (waitingForSourceFrame) invalidateSource(Update.SOURCE_FRAME_TIMEOUT);
    };

    static PanelBackdrop install(View panel, Window source, int surface, boolean waitForSourceFrame) {
        View tools = panel.findViewById(AdaptiveWindow.id(panel, "a1l"));
        if (tools == null) return null;
        PanelBackdrop backdrop = new PanelBackdrop(panel, tools, source, surface, waitForSourceFrame);
        if (!waitForSourceFrame) backdrop.update();
        else backdrop.handler.postDelayed(backdrop.sourceFrameTimeout, SOURCE_FRAME_TIMEOUT_MS);
        return backdrop;
    }

    private PanelBackdrop(View panel, View tools, Window source, int surface, boolean waitForSourceFrame) {
        this.panel = panel;
        this.tools = tools;
        this.source = source;
        waitingForSourceFrame = waitForSourceFrame;
        original = panel.getBackground();
        originalTools = tools.getBackground();
        dark = 299 * Color.red(surface) + 587 * Color.green(surface) + 114 * Color.blue(surface) < 128000;
        panel.setTag(panel.getId(), this);
        panel.addOnAttachStateChangeListener(this);
        panel.getViewTreeObserver().addOnPreDrawListener(this);
    }

    private View locateSource() {
        View decor = source.peekDecorView();
        if (!SplitPreference.prefs(panel.getContext()).getBoolean("glass_effect",true)
                || decor == null || !decor.isAttachedToWindow()
                || decor.getDisplay() == null || !decor.isHardwareAccelerated()
                || (source.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) return null;
        return decor;
    }

    private boolean canDraw(View decor) {
        Display display = panel.getDisplay();
        Display sourceDisplay = decor == null ? null : decor.getDisplay();
        return panel.isAttachedToWindow() && panel.isHardwareAccelerated()
                && display != null && sourceDisplay != null && display.getDisplayId() == sourceDisplay.getDisplayId();
    }

    private void restore() {
        if (frost == null) return;
        panel.setBackground(original);
        tools.setBackground(originalTools);
        frost = null;
    }

    public enum Update {
        NONE, REDRAW, FIRST_CAPTURE, SOURCE_SIZE, DISPLAY,
        SOURCE_INVALIDATED, SOURCE_FRAME_TIMEOUT, SOURCE_GEOMETRY_TIMEOUT, RETRY
    }

    public static boolean waitsForSourceFrame(Update update) {
        return update == Update.SOURCE_SIZE || update == Update.DISPLAY;
    }

    public static boolean shouldFadeFirstSnapshot(boolean originalDrawn, boolean shown) {
        return originalDrawn && !shown;
    }

    public static Update selectUpdate(int oldWidth, int oldHeight, int oldDisplay,
            int width, int height, int display, Update refresh, boolean retry, boolean moved) {
        if (refresh == Update.SOURCE_FRAME_TIMEOUT) return refresh;
        if (oldWidth == 0) return Update.FIRST_CAPTURE;
        if (display != oldDisplay) return Update.DISPLAY;
        if (width != oldWidth || height != oldHeight) return Update.SOURCE_SIZE;
        if (refresh != Update.NONE) return refresh;
        if (retry) return Update.RETRY;
        return moved ? Update.REDRAW : Update.NONE;
    }

    public static boolean canRetryCapture(int failedCaptures) {
        return failedCaptures > 0 && failedCaptures <= MAX_CAPTURE_RETRIES;
    }

    public static int snapshotTranslation(int panelOnScreen, int decorOnScreen) {
        return decorOnScreen - panelOnScreen;
    }

    private void readPositions(View decor) {
        panel.getLocationOnScreen(panelPosition);
        decor.getLocationOnScreen(decorPosition);
    }

    private void update() {
        if (closed || waitingForSourceFrame) return;
        View decor = locateSource();
        if (decor == null) {
            if (sourceWidth != 0) {
                generation++;
                sourceWidth = 0;
                retryDecor = null;
                cachedSnapshot = null;
                cancelFrameWait();
            }
            restore();
            return;
        }

        int width = decor.getWidth(), height = decor.getHeight();
        int display = decor.getDisplay().getDisplayId();
        if (!canDraw(decor)) {
            restore();
        } else if (frost == null && cachedSnapshot != null
                && width == sourceWidth && height == sourceHeight && display == sourceDisplay) {
            show(cachedSnapshot);
        }

        boolean moved = false;
        if (frost != null) {
            readPositions(decor);
            int x = snapshotTranslation(panelPosition[0], decorPosition[0]);
            int y = snapshotTranslation(panelPosition[1], decorPosition[1]);
            moved = x != lastX || y != lastY;
            lastX = x;
            lastY = y;
            if (moved) panel.invalidate();
        }

        if (pending || width <= 0 || height <= 0) return;
        Update update = selectUpdate(sourceWidth, sourceHeight, sourceDisplay,
                width, height, display, sourceRefresh, retryDecor == decor, moved);
        if (waitsForSourceFrame(update)) {
            sourceWidth = width;
            sourceHeight = height;
            sourceDisplay = display;
            retryDecor = null;
            cachedSnapshot = null;
            cancelFrameWait();
            frameWait = new SourceFrameWait(decor, update);
            frameWait.start();
            return;
        }
        if (frameWait != null) {
            if (frameWait.ready == Update.NONE) return;
            update = frameWait.ready;
            cancelFrameWait();
        }
        if (update == Update.NONE || update == Update.REDRAW) return;
        if (update != Update.RETRY) failedCaptures = 0;
        retryDecor = null;
        sourceWidth = width;
        sourceHeight = height;
        sourceDisplay = display;
        sourceRefresh = Update.NONE;
        capture(decor, width, height, display, update, generation);
    }

    public boolean onPreDraw() {
        update();
        if (!originalDrawn && frost == null && canDraw(source.peekDecorView())) originalDrawn = true;
        return true;
    }

    private void scheduleUpdate(View decor) {
        if (panel.isAttachedToWindow()) panel.postInvalidateOnAnimation();
        else decor.postOnAnimation(this::update);
    }

    private void capture(View decor, int width, int height, int display, Update reason, int ticket) {
        decor.getLocationInWindow(decorPosition);
        int left = decorPosition[0], top = decorPosition[1];
        Rect area = new Rect(left, top, left + width, top + height);
        Bitmap image = Bitmap.createBitmap((width + 3) / 4, (height + 3) / 4, Bitmap.Config.ARGB_8888);
        long start = SystemClock.uptimeMillis();
        pending = true;
        PixelCopy.OnPixelCopyFinishedListener finished = result -> {
            pending = false;
            logCapture(reason, width, height, image, start, result);
            if (closed) return;
            if (ticket != generation || locateSource() != decor || decor.getWidth() != width
                    || decor.getHeight() != height || decor.getDisplay().getDisplayId() != display) {
                scheduleUpdate(decor);
                return;
            }
            if (result == PixelCopy.SUCCESS) {
                failedCaptures = 0;
                float density = panel.getResources().getDisplayMetrics().density;
                cachedSnapshot = new Snapshot(image, width, height, 6 * density);
                if (canDraw(decor)) show(cachedSnapshot);
            } else if (canRetryCapture(++failedCaptures)) {
                retryDecor = decor;
                scheduleUpdate(decor);
            }
        };
        try {
            PixelCopy.request(source, area, image, finished, handler);
        } catch (IllegalArgumentException unavailable) {
            finished.onPixelCopyFinished(PixelCopy.ERROR_SOURCE_INVALID);
        }
    }

    private static void logCapture(Update reason, int width, int height, Bitmap image, long start, int result) {
        Log.i("ShareFold", "quick_backdrop capture reason=" + reason + " decor=" + width + "x" + height
                + " bitmap=" + image.getWidth() + "x" + image.getHeight()
                + " elapsedMs=" + (SystemClock.uptimeMillis() - start) + " result=" + result);
    }

    private void show(Snapshot snapshot) {
        if (frost != null) {
            frost.snapshot = snapshot;
            panel.invalidate();
            return;
        }

        frost = new Frost(snapshot, 12 * panel.getResources().getDisplayMetrics().density);
        int toolTint = dark ? 0xb82a343a : 0xb8e2e4e8;
        if (shouldFadeFirstSnapshot(originalDrawn, shown)) {
            fadeBackground(panel, original, frost);
            fadeBackground(tools, originalTools, new ColorDrawable(toolTint));
        } else {
            panel.setBackground(frost);
            tools.setBackgroundColor(toolTint);
        }
        shown = true;
    }

    private static void fadeBackground(View view, Drawable original, Drawable replacement) {
        Drawable from = original == null ? new ColorDrawable(Color.TRANSPARENT) : original;
        TransitionDrawable fade = new TransitionDrawable(new Drawable[]{from, replacement});
        fade.setCrossFadeEnabled(true);
        view.setBackground(fade);
        // View clears its former background's callback when installing the transition.
        from.setCallback(fade);
        fade.startTransition(FIRST_FADE_MS);
    }

    void invalidateSource() {
        invalidateSource(Update.SOURCE_INVALIDATED);
    }

    private void invalidateSource(Update reason) {
        if (closed) return;
        handler.removeCallbacks(sourceFrameTimeout);
        waitingForSourceFrame = false;
        sourceRefresh = reason;
        generation++;
        update();
    }

    private void cancelFrameWait() {
        if (frameWait == null) return;
        frameWait.cancel();
        frameWait = null;
    }

    void close() {
        if (closed) return;
        closed = true;
        handler.removeCallbacks(sourceFrameTimeout);
        cancelFrameWait();
        retryDecor = null;
        cachedSnapshot = null;
        panel.removeOnAttachStateChangeListener(this);
        panel.getViewTreeObserver().removeOnPreDrawListener(this);
        panel.setTag(panel.getId(), null);
        restore();
        // Display lists and an in-flight PixelCopy keep their own bitmap references until safe to collect.
    }

    public void onViewAttachedToWindow(View view) { update(); }
    public void onViewDetachedFromWindow(View view) { close(); }

    private final class SourceFrameWait {
        final View decor;
        final ViewTreeObserver observer;
        final Update reason;
        final Runnable commit = this::onCommitted;
        final Runnable timeout = () -> finish(Update.SOURCE_GEOMETRY_TIMEOUT);
        Update ready = Update.NONE;

        SourceFrameWait(View decor, Update reason) {
            this.decor = decor;
            this.reason = reason;
            observer = decor.getViewTreeObserver();
        }

        void start() {
            observer.registerFrameCommitCallback(commit);
            handler.postDelayed(timeout, SOURCE_FRAME_TIMEOUT_MS);
            decor.invalidate();
        }

        void onCommitted() {
            decor.post(() -> finish(reason));
        }

        void finish(Update ready) {
            if (closed || frameWait != this || this.ready != Update.NONE) return;
            this.ready = ready;
            update();
        }

        void cancel() {
            handler.removeCallbacks(timeout);
            if (observer.isAlive()) observer.unregisterFrameCommitCallback(commit);
        }
    }

    private static final class Snapshot {
        final RenderNode node = new RenderNode("Share comment panel");
        final float scaleX, scaleY;

        Snapshot(Bitmap image, int width, int height, float blurRadius) {
            int bitmapWidth = image.getWidth(), bitmapHeight = image.getHeight();
            scaleX = width / (float) bitmapWidth;
            scaleY = height / (float) bitmapHeight;
            node.setPosition(0, 0, bitmapWidth, bitmapHeight);
            node.setRenderEffect(RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP));
            Canvas record = node.beginRecording();
            try {
                record.drawBitmap(image, null, new Rect(0, 0, bitmapWidth, bitmapHeight),
                        new Paint(Paint.FILTER_BITMAP_FLAG));
            } finally {
                node.endRecording();
            }
        }
    }

    private final class Frost extends Drawable {
        final int tint = GlassCapsule.commentTint(dark);
        final Path shape = new Path();
        final float[] corners;
        Snapshot snapshot;
        int alpha = 255;

        Frost(Snapshot snapshot, float radius) {
            this.snapshot = snapshot;
            corners = new float[]{radius, radius, radius, radius, 0, 0, 0, 0};
        }

        @Override protected void onBoundsChange(Rect bounds) {
            shape.reset();
            shape.addRoundRect(new RectF(bounds), corners, Path.Direction.CW);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (!canvas.isHardwareAccelerated()) {
                if (original != null) {
                    original.setBounds(bounds);
                    original.draw(canvas);
                }
                return;
            }
            int save = canvas.save();
            canvas.clipPath(shape);
            if (alpha != 255) canvas.saveLayerAlpha(bounds.left, bounds.top, bounds.right, bounds.bottom, alpha);
            View decor = source.peekDecorView();
            if (decor != null) {
                readPositions(decor);
                int imageSave = canvas.save();
                canvas.translate(bounds.left + snapshotTranslation(panelPosition[0], decorPosition[0]),
                        bounds.top + snapshotTranslation(panelPosition[1], decorPosition[1]));
                canvas.scale(snapshot.scaleX, snapshot.scaleY);
                canvas.drawRenderNode(snapshot.node);
                canvas.restoreToCount(imageSave);
            }
            canvas.drawColor(tint);
            canvas.restoreToCount(save);
        }

        @Override public void setAlpha(int alpha) { this.alpha = alpha; }
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
