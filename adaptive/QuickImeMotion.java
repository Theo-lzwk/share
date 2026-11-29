package com.hengye.share.ui.adaptive;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsAnimation;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.WeakHashMap;

public final class QuickImeMotion extends WindowInsetsAnimation.Callback {
    private static final WeakHashMap<Activity, WeakReference<QuickImeMotion>> callbacks = new WeakHashMap<>();

    public enum Path {
        ENTRANCE_TAKEOVER("entrance_takeover"), FOLLOW("follow"), EXIT_SKIP("exit_skip"), NO_KEYBOARD("no_keyboard");

        final String label;

        Path(String label) {
            this.label = label;
        }
    }

    private final Window window;
    private final View root;
    private final View card;
    private final int[] location = new int[2];
    private WindowInsetsAnimation latest;
    private boolean firstShowPending = true;
    private boolean exiting;
    private boolean started;
    private boolean following;
    private boolean hadLayout;
    private int beforeY;
    private float carriedTranslation;
    private int runningDelta;
    private float runningOffset;

    private QuickImeMotion(Window window, View root, View card) {
        super(DISPATCH_MODE_CONTINUE_ON_SUBTREE);
        this.window = window;
        this.root = root;
        this.card = card;
    }

    static void install(Activity activity, View card) {
        View root = activity.findViewById(android.R.id.content);
        if (root == null || find(activity) != null) return;
        QuickImeMotion motion = new QuickImeMotion(activity.getWindow(), root, card);
        callbacks.put(activity, new WeakReference<>(motion));
        root.setWindowInsetsAnimationCallback(motion);
    }

    static void exit(Activity activity) {
        QuickImeMotion motion = find(activity);
        if (motion != null) {
            motion.exiting = true;
            motion.following = false;
        }
    }

    static void reset(Activity activity) {
        QuickImeMotion motion = find(activity);
        if (motion != null) motion.reset();
    }

    static void disable(Activity activity) {
        WeakReference<QuickImeMotion> ref = callbacks.remove(activity);
        QuickImeMotion motion = ref == null ? null : ref.get();
        if (motion != null) {
            motion.reset();
            motion.root.setWindowInsetsAnimationCallback(null);
        }
    }

    private static QuickImeMotion find(Activity activity) {
        WeakReference<QuickImeMotion> ref = callbacks.get(activity);
        return ref == null ? null : ref.get();
    }

    private void reset() {
        logIfNotStarted();
        latest = null;
        firstShowPending = false;
        if (!exiting) {
            // An unfinished original entrance would write its translation again on the next frame.
            if (!following && card.getTranslationY() > 0f) card.animate().cancel();
            card.setTranslationY(0f);
        }
        following = false;
    }

    @Override public void onPrepare(WindowInsetsAnimation animation) {
        if ((animation.getTypeMask() & WindowInsets.Type.ime()) == 0) return;
        logIfNotStarted();
        latest = animation;
        started = false;
        hadLayout = card.isLaidOut();
        if (hadLayout) beforeY = layoutY();
        carriedTranslation = following ? card.getTranslationY() : 0f;
        // The previous animation no longer owns the translation. API 30 can omit both
        // onStart and onEnd if the replacement is canceled before its first frame.
        if (following) card.setTranslationY(0f);
        following = false;
    }

    @Override public WindowInsetsAnimation.Bounds onStart(WindowInsetsAnimation animation,
            WindowInsetsAnimation.Bounds bounds) {
        if (animation != latest) return bounds;
        int delta = hadLayout ? beforeY - layoutY() : 0;
        float cur = card.getTranslationY();
        boolean showing = imeShowing(delta);
        boolean movingIme = hasImeMotion(ValueAnimator.areAnimatorsEnabled(), animation.getDurationMillis(),
                bounds.getLowerBound().bottom, bounds.getUpperBound().bottom);
        Path path = selectPath(exiting, movingIme, firstShowPending, showing, cur);
        if (movingIme && showing) firstShowPending = false;
        if (path == Path.ENTRANCE_TAKEOVER) card.animate().cancel();
        if (path == Path.ENTRANCE_TAKEOVER || path == Path.FOLLOW) {
            cur = path == Path.ENTRANCE_TAKEOVER ? cur : carriedTranslation;
            runningDelta = delta;
            runningOffset = cur;
            card.setTranslationY(translation(runningDelta, runningOffset, 0f));
            following = true;
        }
        started = true;
        log(animation, showing, path, delta, cur);
        return bounds;
    }

    @Override public WindowInsets onProgress(WindowInsets insets, List<WindowInsetsAnimation> runningAnimations) {
        if (following && runningAnimations.contains(latest)) {
            card.setTranslationY(translation(runningDelta, runningOffset, latest.getInterpolatedFraction()));
        }
        return insets;
    }

    @Override public void onEnd(WindowInsetsAnimation animation) {
        if (animation != latest) return;
        logIfNotStarted();
        if (following) card.setTranslationY(0f);
        latest = null;
        following = false;
    }

    private int layoutY() {
        card.getLocationInWindow(location);
        return location[1] - Math.round(card.getTranslationY());
    }

    private boolean imeShowing(int delta) {
        WindowInsets insets = root.getRootWindowInsets();
        return insets != null ? insets.isVisible(WindowInsets.Type.ime()) : delta > 0;
    }

    private void logIfNotStarted() {
        if (latest != null && !started) {
            log(latest, imeShowing(0), exiting ? Path.EXIT_SKIP : Path.NO_KEYBOARD, 0, card.getTranslationY());
        }
    }

    private void log(WindowInsetsAnimation animation, boolean showing, Path path, int delta, float cur) {
        Log.i("ShareFold", "quick_ime direction=" + (showing ? "show" : "hide") + " path=" + path.label
                + " delta=" + delta + " cur=" + cur + " softInputMode=0x"
                + Integer.toHexString(window.getAttributes().softInputMode)
                + " durationMs=" + animation.getDurationMillis());
    }

    public static boolean hasImeMotion(boolean animatorsEnabled, long durationMs, int lowerBottom, int upperBottom) {
        return animatorsEnabled && durationMs != 0 && upperBottom > lowerBottom;
    }

    public static Path selectPath(boolean exiting, boolean movingIme, boolean firstShowPending, boolean showing, float cur) {
        if (exiting) return Path.EXIT_SKIP;
        if (!movingIme) return Path.NO_KEYBOARD;
        if (cur > 0f) return firstShowPending && showing ? Path.ENTRANCE_TAKEOVER : Path.NO_KEYBOARD;
        return Path.FOLLOW;
    }

    public static float translation(int delta, float cur, float interpolatedFraction) {
        // Ignore a one-pixel layout difference around a locked inline picker height.
        int shift = Math.abs(delta) <= 1 ? 0 : delta;
        return (shift + cur) * (1f - interpolatedFraction);
    }
}
