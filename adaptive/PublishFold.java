package com.hengye.share.ui.adaptive;

import android.animation.LayoutTransition;
import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import androidx.window.layout.WindowMetricsCalculator;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * R11 Group A (A1, #94/#95): Fold/unfold state machine, pre-lock value recording,
 * stale callback invalidation, and ShareFold diagnostics scoped strictly to StatusPublishActivity.
 */
public final class PublishFold {
    public static final String LOG_TAG = "ShareFold";
    public static final String STATUS_PUBLISH_ACTIVITY_CLASS =
            "com.hengye.share.module.publish.StatusPublishActivity";
    private static final long RESULT_KEYBOARD_DELAY_MS = 100L;
    private static final long PICKER_SHOW_DELAY_MS = 100L;
    private static final long PICKER_SHOW_EXPIRY_MS = 1000L;

    private static final WeakHashMap<Activity, PublishState> STATES = new WeakHashMap<>();

    private PublishFold() {}

    // --- Pure rules (unit-tested in scripts/FoldWindowChecks.java) ---

    public static boolean isPublishActivityClass(String className) {
        return STATUS_PUBLISH_ACTIVITY_CLASS.equals(className);
    }

    public static boolean isPublishActivity(Activity activity) {
        return activity != null
                && AdaptiveWindow.isClassName(activity.getClass(), STATUS_PUBLISH_ACTIVITY_CLASS);
    }

    /** Reset only when inner/outer screen class (AdaptiveWindow.useRail) actually flips. */
    public static boolean shouldResetForScreenSwitch(boolean initialized, boolean previousUseRail, boolean nextUseRail) {
        return initialized && previousUseRail != nextUseRail;
    }

    public static boolean shouldResetForQuickRotation(boolean rotated, boolean innerScreen, boolean quick,
            boolean inlineVisible, boolean pendingShow) {
        return rotated && innerScreen && quick && (inlineVisible || pendingShow);
    }

    /** Matches original EmoticonPicker.O000000o(View, int): h - offset - h / 2. */
    public static int computeLockMinimumHeight(int windowHeightPx, int offsetPx) {
        if (windowHeightPx <= 0) return 0;
        return Math.max(0, windowHeightPx - offsetPx - (windowHeightPx / 2));
    }

    /** Matches original EmoticonPicker.O000000o(Context): h / 4. */
    public static int computePickerMinimumHeight(int windowHeightPx) {
        if (windowHeightPx <= 0) return 0;
        return windowHeightPx / 4;
    }

    public static boolean shouldRunCallback(int scheduledGeneration, int currentGeneration) {
        return scheduledGeneration >= 0 && scheduledGeneration == currentGeneration;
    }

    public static boolean shouldScheduleResultKeyboard(int launchGeneration, int currentGeneration) {
        return launchGeneration < 0 || launchGeneration == currentGeneration;
    }

    /** Pure value holder for recording/restoring original pre-lock container LP & window softInputMode. */
    public static final class LockSnapshot {
        public boolean heightLocked;
        public int origHeight;
        public float origWeight;
        public boolean softInputLocked;
        public int origSoftInputMode;

        public boolean recordHeight(int currentHeight, float currentWeight) {
            if (heightLocked) return false;
            origHeight = currentHeight;
            origWeight = currentWeight;
            heightLocked = true;
            return true;
        }

        public boolean recordSoftInput(int currentSoftInputMode) {
            if (softInputLocked) return false;
            origSoftInputMode = currentSoftInputMode;
            softInputLocked = true;
            return true;
        }

        public void clearHeight() {
            heightLocked = false;
        }

        public void clearSoftInput() {
            softInputLocked = false;
        }

        public void clearAll() {
            heightLocked = false;
            softInputLocked = false;
        }
    }

    private static final class PendingCallback {
        final WeakReference<View> targetRef;
        final Runnable runnable;
        final long expectedUptime;

        PendingCallback(View target, Runnable runnable, long expectedUptime) {
            this.targetRef = target != null ? new WeakReference<>(target) : null;
            this.runnable = runnable;
            this.expectedUptime = expectedUptime;
        }
    }

    private static final class PublishState {
        boolean railInitialized;
        boolean lastUseRail;
        int lastWindowOrientation;
        int switchGeneration;
        int pendingLaunchGen = -1;
        int lastResultLaunchGen = -1;
        int lockMinHeightOffset;

        final LockSnapshot lock = new LockSnapshot();
        WeakReference<View> pickerRef;
        WeakReference<View> boundLockTargetRef;
        WeakReference<View> lockedTargetRef;
        WeakReference<View> unlock200TargetRef;
        Runnable unlock200Runnable;
        boolean pending200Unlock;
        final ArrayList<PendingCallback> pending100Shows = new ArrayList<>();
        WeakReference<View> resultKbTargetRef;
        Runnable resultKbRunnable;
        WeakReference<View> contentLayoutHostRef;
        View.OnLayoutChangeListener contentLayoutListener;
    }

    private static PublishState ensureState(Activity activity) {
        if (!isPublishActivity(activity)) return null;
        PublishState state = STATES.get(activity);
        if (state == null) {
            state = new PublishState();
            STATES.put(activity, state);
        }
        if (!state.railInitialized) {
            int[] size = SettingsSheet.measureWindowDp(activity);
            if (size[2] > 0) {
                state.lastUseRail = AdaptiveWindow.useRail(size[2]);
                state.lastWindowOrientation = Integer.compare(size[0], size[1]);
                state.railInitialized = true;
            }
        }
        if (state.contentLayoutListener == null) {
            View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                View.OnLayoutChangeListener listener = (v, left, top, right, bottom,
                        oldLeft, oldTop, oldRight, oldBottom) -> {
                    if ((right - left) == (oldRight - oldLeft)
                            && (bottom - top) == (oldBottom - oldTop)) {
                        return;
                    }
                    Activity a = actRef.get();
                    if (a != null && !a.isFinishing()) {
                        checkAndHandleScreenSwitch(a, "layout");
                    }
                };
                content.addOnLayoutChangeListener(listener);
                state.contentLayoutHostRef = new WeakReference<>(content);
                state.contentLayoutListener = listener;
            }
        }
        return state;
    }

    // --- Generation accessors for PublishSheet (80ms callback) ---

    static int currentGeneration(Activity activity) {
        PublishState state = ensureState(activity);
        return state == null ? 0 : state.switchGeneration;
    }

    static boolean isGenerationCurrent(Activity activity, int generation) {
        PublishState state = activity == null ? null : STATES.get(activity);
        return state == null || shouldRunCallback(generation, state.switchGeneration);
    }

    static void onStartActivityForResult(Activity activity, int requestCode) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        state.pendingLaunchGen = state.switchGeneration;
    }

    // --- Smali hooks from EmoticonPicker (strictly filtered to StatusPublishActivity) ---

    /** Called from EmoticonPicker.O000000o(View, int) before mutating minimumHeight. */
    public static void onContainerLockBound(View picker, Activity activity, View lockTarget, int offsetPx) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        if (picker != null) state.pickerRef = new WeakReference<>(picker);
        state.boundLockTargetRef = lockTarget != null ? new WeakReference<>(lockTarget) : null;
        state.lockMinHeightOffset = offsetPx;
    }

    /** Called from EmoticonPicker.O00000o0(Z) right before window.setSoftInputMode(3). */
    public static void beforePickerSoftInputLock(View picker, Activity activity) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        if (picker != null) state.pickerRef = new WeakReference<>(picker);
        // O00000o0(Z) unconditionally removes O000O0Oo (200ms unlock runnable) at its end.
        state.pending200Unlock = false;
        Window window = activity.getWindow();
        if (window != null) {
            state.lock.recordSoftInput(window.getAttributes().softInputMode);
        }
    }

    /** Called at the start of EmoticonPicker.O000000o(ZZ) right before locking target height/weight. */
    public static void beforePickerLock(View picker, Activity activity, View lockTarget) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        if (picker != null) state.pickerRef = new WeakReference<>(picker);
        if (lockTarget != null && lockTarget.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) lockTarget.getLayoutParams();
            if (state.lock.recordHeight(lp.height, lp.weight)) {
                state.lockedTargetRef = new WeakReference<>(lockTarget);
            }
        }
        Window window = activity.getWindow();
        if (window != null) {
            state.lock.recordSoftInput(window.getAttributes().softInputMode);
        }
    }

    /** Called at the end of EmoticonPicker.O000000o() after original softInputMode restore. */
    public static void afterPickerRestoreSoftInput(View picker, Activity activity) {
        PublishState state = isPublishActivity(activity) ? STATES.get(activity) : null;
        if (state == null) return;
        state.lock.clearSoftInput();
    }

    /** Called from EmoticonPicker.O000000o(Z) right before editText.postDelayed(O000O0Oo, 200L). */
    public static void on200msUnlockScheduled(View picker, Activity activity, View editText, Runnable unlockRunnable) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        if (picker != null) state.pickerRef = new WeakReference<>(picker);
        state.unlock200TargetRef = editText != null ? new WeakReference<>(editText) : null;
        state.unlock200Runnable = unlockRunnable;
        state.pending200Unlock = true;
    }

    /** Called from EmoticonPicker.O00000o0(Z) right before editText.postDelayed(Ltx, 100L). */
    public static void on100msPickerShowScheduled(View picker, Activity activity, View editText, Runnable showRunnable) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        if (picker != null) state.pickerRef = new WeakReference<>(picker);
        if (showRunnable != null) {
            long now = SystemClock.uptimeMillis();
            removeDuePickerShows(state, now - PICKER_SHOW_EXPIRY_MS);
            state.pending100Shows.add(new PendingCallback(editText, showRunnable, now + PICKER_SHOW_DELAY_MS));
        }
    }

    /** Called at the end of EmoticonPicker.O0000OOo() after original weight unlock. */
    public static void afterPickerUnlock(View picker, Activity activity) {
        PublishState state = isPublishActivity(activity) ? STATES.get(activity) : null;
        if (state == null) return;
        boolean from200 = state.pending200Unlock;
        state.pending200Unlock = false;
        state.lock.clearHeight();
        state.lockedTargetRef = null;
        if (from200) {
            logState(activity, "cb_200ms", "action=unlock");
        }
    }

    /** Called at the end of EmoticonPicker.setVisibility(int) to catch 100ms Ltx execution. */
    public static void onPickerVisibilityChanged(View picker, Activity activity, int visibility) {
        PublishState state = isPublishActivity(activity) ? STATES.get(activity) : null;
        if (state == null) return;
        if (visibility == View.VISIBLE && removeDuePickerShows(state, SystemClock.uptimeMillis())) {
            logState(activity, "cb_100ms_picker", "action=show_inline");
        }
    }

    public static boolean isPickerShowDue(long expectedUptime, long cutoffUptime) {
        return expectedUptime <= cutoffUptime;
    }

    private static boolean hasPendingPickerShow(PublishState state, long now) {
        for (PendingCallback callback : state.pending100Shows) {
            if (!isPickerShowDue(callback.expectedUptime, now)) return true;
        }
        return false;
    }

    private static boolean removeDuePickerShows(PublishState state, long cutoffUptime) {
        boolean removed = false;
        for (int i = state.pending100Shows.size() - 1; i >= 0; i--) {
            if (isPickerShowDue(state.pending100Shows.get(i).expectedUptime, cutoffUptime)) {
                state.pending100Shows.remove(i);
                removed = true;
            }
        }
        return removed;
    }

    // --- Smali hooks from StatusPublishActivity.onActivityResult ---

    public static void onActivityResult(Activity activity, int requestCode, int resultCode) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        state.lastResultLaunchGen = state.pendingLaunchGen;
        state.pendingLaunchGen = -1;
        logState(activity, "activity_result",
                "req=" + requestCode + " res=" + resultCode + " launchGen=" + state.lastResultLaunchGen);
    }

    /** Replaces LoOoo0OOo.O00000o(editText) in StatusPublishActivity.onActivityResult with generation guard. */
    public static void scheduleResultKeyboard(Activity activity, View editText) {
        if (editText == null) return;
        PublishState state = ensureState(activity);
        if (state == null) {
            // Defensive fallback if ever called outside StatusPublishActivity.
            showSoftInputDelayedFallback(editText);
            return;
        }
        int launchGen = state.lastResultLaunchGen;
        state.lastResultLaunchGen = -1;
        if (!shouldScheduleResultKeyboard(launchGen, state.switchGeneration)) {
            logState(activity, "cb_100ms_result",
                    "dropped=true reason=fold_during_picker launchGen=" + launchGen);
            return;
        }
        cancelPendingResultKeyboard(state);
        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();
        final int scheduledGen = state.switchGeneration;
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<View> viewRef = new WeakReference<>(editText);
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                Activity a = actRef.get();
                View target = viewRef.get();
                PublishState st = a == null ? null : STATES.get(a);
                if (st != null && st.resultKbRunnable == this) {
                    st.resultKbRunnable = null;
                    st.resultKbTargetRef = null;
                }
                if (a == null || a.isFinishing() || target == null) return;
                if (st != null && !shouldRunCallback(scheduledGen, st.switchGeneration)) {
                    logState(a, "cb_100ms_result",
                            "dropped=true scheduledGen=" + scheduledGen);
                    return;
                }
                InputMethodManager imm = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
                boolean shown = imm != null && imm.showSoftInput(target, InputMethodManager.SHOW_IMPLICIT);
                logState(a, "cb_100ms_result",
                        "dropped=false scheduledGen=" + scheduledGen + " shown=" + shown);
            }
        };
        state.resultKbTargetRef = viewRef;
        state.resultKbRunnable = runnable;
        editText.postDelayed(runnable, RESULT_KEYBOARD_DELAY_MS);
    }

    private static void showSoftInputDelayedFallback(View editText) {
        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();
        editText.postDelayed(() -> {
            InputMethodManager imm = (InputMethodManager) editText.getContext()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
        }, RESULT_KEYBOARD_DELAY_MS);
    }

    // --- Fold/unfold detection and reset ---

    public static void onPublishConfigChanged(Activity activity) {
        if (!isPublishActivity(activity) || activity.isFinishing()) return;
        checkAndHandleScreenSwitch(activity, "cfg");
        // Also re-check after layout in case WindowMetrics updates one frame later.
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor != null) {
            decor.post(() -> {
                if (!activity.isFinishing()) {
                    checkAndHandleScreenSwitch(activity, "cfg_post");
                }
            });
        }
    }

    static void checkAndHandleScreenSwitch(Activity activity, String source) {
        PublishState state = ensureState(activity);
        if (state == null) return;
        int[] size = SettingsSheet.measureWindowDp(activity);
        int swDp = size[2];
        if (swDp <= 0) return;
        boolean nextUseRail = AdaptiveWindow.useRail(swDp);
        int nextOrientation = Integer.compare(size[0], size[1]);
        if (!state.railInitialized) {
            state.lastUseRail = nextUseRail;
            state.lastWindowOrientation = nextOrientation;
            state.railInitialized = true;
            PublishSheet.relayoutEmoticonSheetIfOpen(activity);
            return;
        }
        boolean prevUseRail = state.lastUseRail;
        boolean screenSwitch = shouldResetForScreenSwitch(state.railInitialized, prevUseRail, nextUseRail);
        boolean rotated = state.lastWindowOrientation * nextOrientation < 0;
        // Square bounds can occur between portrait and landscape updates.
        if (screenSwitch || nextOrientation != 0) state.lastWindowOrientation = nextOrientation;
        boolean quickRotation = !screenSwitch && rotated && shouldResetForQuickRotation(
                rotated, nextUseRail, isQuickPublish(activity),
                PublishSheet.isInlineEmoticonVisible(resolvePicker(activity, state)),
                hasPendingPickerShow(state, SystemClock.uptimeMillis()));
        if (!screenSwitch && !quickRotation) {
            if ("cfg".equals(source)) {
                PublishSheet.relayoutEmoticonSheetIfOpen(activity);
            }
            return;
        }
        state.lastUseRail = nextUseRail;
        state.switchGeneration++;
        logState(activity, "cfg_switch",
                "src=" + source + " reason=" + (screenSwitch ? "screen_switch" : "quick_rotation")
                        + " rail=" + prevUseRail + "->" + nextUseRail
                        + " sw=" + swDp + " w=" + size[0] + " h=" + size[1]);
        resetForScreenSwitch(activity, state, nextUseRail);
    }

    private static void resetForScreenSwitch(Activity activity, PublishState state, boolean nextUseRail) {
        PublishWindow.resetQuickIme(activity);
        logState(activity, "reset_before",
                "lockedH=" + state.lock.heightLocked
                        + " origH=" + state.lock.origHeight
                        + " origW=" + state.lock.origWeight
                        + " lockedSoft=" + state.lock.softInputLocked
                        + " origSoft=0x" + Integer.toHexString(state.lock.origSoftInputMode));

        // 1. Close EmoticonSheet immediately if open (do NOT restore keyboard).
        PublishSheet.dismissEmoticonForScreenSwitch(activity);

        // 6a. Cancel pending delayed callbacks posted before the switch.
        cancelPendingCallbacks(activity, state);

        // 2. Hide inline EmoticonPicker without triggering parent LayoutTransition, reset translation/alpha.
        View picker = resolvePicker(activity, state);
        if (picker != null) {
            hidePickerCleanly(picker);
            EmoticonLayout.invalidate(picker);
        }

        // 3. If lock record exists, restore original height/weight and window softInputMode.
        if (state.lock.heightLocked) {
            View lockedTarget = state.lockedTargetRef != null ? state.lockedTargetRef.get() : null;
            if (lockedTarget != null && lockedTarget.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) lockedTarget.getLayoutParams();
                lp.height = state.lock.origHeight;
                lp.weight = state.lock.origWeight;
                lockedTarget.setLayoutParams(lp);
            }
            state.lock.clearHeight();
            state.lockedTargetRef = null;
        }
        if (state.lock.softInputLocked) {
            Window window = activity.getWindow();
            if (window != null) {
                WindowManager.LayoutParams attrs = window.getAttributes();
                if (attrs != null) {
                    attrs.softInputMode = state.lock.origSoftInputMode;
                    window.setAttributes(attrs);
                }
            }
            state.lock.clearSoftInput();
        }

        // 4. Recompute minimumHeight for the new window height using original EmoticonPicker formula.
        int windowHeightPx = measureWindowHeightPx(activity);
        if (windowHeightPx > 0) {
            View boundTarget = state.boundLockTargetRef != null ? state.boundLockTargetRef.get() : null;
            if (boundTarget == null) boundTarget = findByName(activity, "a_i");
            if (boundTarget != null) {
                boundTarget.setMinimumHeight(computeLockMinimumHeight(windowHeightPx, state.lockMinHeightOffset));
            }
            if (picker != null) {
                picker.setMinimumHeight(computePickerMinimumHeight(windowHeightPx));
            }
        }

        // 5. Hide keyboard, requestApplyInsets(), and trigger fresh layout pass.
        hideSoftInput(activity);
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor != null) {
            decor.requestApplyInsets();
            decor.requestLayout();
        }
        View root = findByName(activity, "a1i");
        if (root != null) root.requestLayout();
        View ai = findByName(activity, "a_i");
        if (ai != null) ai.requestLayout();

        int actualSoft = window != null && window.getAttributes() != null
                ? window.getAttributes().softInputMode : -1;
        logState(activity, "reset_after",
                "rail=" + nextUseRail + " winH=" + windowHeightPx
                        + " actualSoft=0x" + Integer.toHexString(actualSoft));
    }

    static void hidePickerCleanly(View picker) {
        if (picker == null) return;
        ViewParent parent = picker.getParent();
        if (parent instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) parent;
            LayoutTransition saved = group.getLayoutTransition();
            if (saved != null) group.setLayoutTransition(null);
            if (picker.getVisibility() != View.GONE) {
                picker.setVisibility(View.GONE);
            }
            resetPickerTransform(picker);
            if (saved != null) group.setLayoutTransition(saved);
        } else {
            if (picker.getVisibility() != View.GONE) {
                picker.setVisibility(View.GONE);
            }
            resetPickerTransform(picker);
        }
    }

    static void resetPickerTransform(View picker) {
        if (picker == null) return;
        picker.clearAnimation();
        picker.animate().cancel();
        picker.setTranslationX(0f);
        picker.setTranslationY(0f);
        picker.setAlpha(1f);
    }

    private static void cancelPendingCallbacks(Activity activity, PublishState state) {
        PublishSheet.cancelPendingEmoticonKeyboard(activity);
        if (state.unlock200Runnable != null) {
            View target = state.unlock200TargetRef != null ? state.unlock200TargetRef.get() : null;
            if (target != null) target.removeCallbacks(state.unlock200Runnable);
            state.pending200Unlock = false;
        }
        if (!state.pending100Shows.isEmpty()) {
            for (int i = 0; i < state.pending100Shows.size(); i++) {
                PendingCallback cb = state.pending100Shows.get(i);
                View target = cb.targetRef != null ? cb.targetRef.get() : null;
                if (target != null && cb.runnable != null) {
                    target.removeCallbacks(cb.runnable);
                }
            }
            state.pending100Shows.clear();
        }
        cancelPendingResultKeyboard(state);
    }

    private static void cancelPendingResultKeyboard(PublishState state) {
        if (state.resultKbRunnable != null) {
            View target = state.resultKbTargetRef != null ? state.resultKbTargetRef.get() : null;
            if (target != null) target.removeCallbacks(state.resultKbRunnable);
            state.resultKbRunnable = null;
            state.resultKbTargetRef = null;
        }
    }

    public static void onPublishDestroy(Activity activity) {
        if (activity == null) return;
        PublishState state = STATES.remove(activity);
        if (state != null) {
            if (state.contentLayoutListener != null) {
                View host = state.contentLayoutHostRef != null ? state.contentLayoutHostRef.get() : null;
                if (host != null) {
                    host.removeOnLayoutChangeListener(state.contentLayoutListener);
                }
                state.contentLayoutListener = null;
                state.contentLayoutHostRef = null;
            }
            cancelPendingCallbacks(activity, state);
            state.lock.clearAll();
        }
    }

    // --- Helpers & ShareFold logging (never logs user text, account name, or paths) ---

    private static boolean isQuickPublish(Activity activity) {
        // The original Activity is outside the adaptive compile classpath. Expand clears this field.
        try {
            return activity.getClass().getField("O000O0Oo").getBoolean(activity);
        } catch (ReflectiveOperationException | SecurityException ignored) {
            return false;
        }
    }

    private static View resolvePicker(Activity activity, PublishState state) {
        View picker = state.pickerRef != null ? state.pickerRef.get() : null;
        if (picker != null) return picker;
        return findByName(activity, "mo");
    }

    private static View findByName(Activity activity, String idName) {
        if (activity == null) return null;
        int id = activity.getResources().getIdentifier(idName, "id", activity.getPackageName());
        return id != 0 ? activity.findViewById(id) : null;
    }

    private static int measureWindowHeightPx(Activity activity) {
        if (activity == null) return 0;
        try {
            Rect bounds = WindowMetricsCalculator.getOrCreate()
                    .computeCurrentWindowMetrics(activity).getBounds();
            if (bounds != null && bounds.height() > 0) return bounds.height();
        } catch (RuntimeException ignored) {
        }
        return activity.getResources().getDisplayMetrics().heightPixels;
    }

    private static void hideSoftInput(Activity activity) {
        if (activity == null) return;
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm == null) return;
        View tokenView = findByName(activity, "nh");
        if (tokenView == null || tokenView.getWindowToken() == null) {
            tokenView = activity.getCurrentFocus();
        }
        if ((tokenView == null || tokenView.getWindowToken() == null) && activity.getWindow() != null) {
            tokenView = activity.getWindow().getDecorView();
        }
        if (tokenView != null && tokenView.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(tokenView.getWindowToken(), 0);
        }
    }

    static void logState(Activity activity, String event, String extra) {
        if (activity == null) return;
        PublishState state = STATES.get(activity);
        int gen = state != null ? state.switchGeneration : 0;
        boolean quick = isQuickPublish(activity);

        View ai = findByName(activity, "a_i");
        String aiDesc = describeLpAndHeight(ai);
        View root = findByName(activity, "a1i");
        View content = activity.findViewById(android.R.id.content);
        int rootH = root != null ? root.getHeight() : -1;
        int contentH = content != null ? content.getHeight() : -1;

        View bar = findByName(activity, "a1l");
        int barBottom = -1;
        if (bar != null) {
            int[] loc = new int[2];
            bar.getLocationInWindow(loc);
            barBottom = loc[1] + bar.getHeight();
        }

        View picker = state != null ? resolvePicker(activity, state) : findByName(activity, "mo");
        String pickerDesc = "null";
        if (picker != null) {
            ViewParent p = picker.getParent();
            String pName = p instanceof View ? viewTag((View) p) : (p == null ? "null" : p.getClass().getSimpleName());
            pickerDesc = pName + "/v=" + picker.getVisibility()
                    + "/ty=" + Math.round(picker.getTranslationY())
                    + "/a=" + picker.getAlpha()
                    + "/h=" + picker.getHeight();
        }

        View focus = activity.getCurrentFocus();
        String focusDesc = focus == null ? "none" : viewTag(focus);

        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        int softMode = window != null ? window.getAttributes().softInputMode : -1;
        boolean imeVisible = false;
        int imeBottom = 0;
        int navBottom = 0;
        if (decor != null) {
            if (Build.VERSION.SDK_INT >= 23) {
                WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        imeVisible = insets.isVisible(WindowInsets.Type.ime());
                        imeBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
                        navBottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                    } else {
                        navBottom = insets.getSystemWindowInsetBottom();
                    }
                }
            }
            if (Build.VERSION.SDK_INT < 30 || (!imeVisible && imeBottom == 0)) {
                Rect r = new Rect();
                decor.getWindowVisibleDisplayFrame(r);
                int diff = decor.getHeight() - r.bottom;
                if (diff > Math.round(100 * activity.getResources().getDisplayMetrics().density)) {
                    imeVisible = true;
                    imeBottom = diff;
                }
            }
        }

        StringBuilder sb = new StringBuilder(220);
        sb.append("pub event=").append(event)
                .append(" gen=").append(gen)
                .append(" quick=").append(quick)
                .append(" ai=").append(aiDesc)
                .append(" rootH=").append(rootH).append('/').append(contentH)
                .append(" barB=").append(barBottom)
                .append(" picker=").append(pickerDesc)
                .append(" focus=").append(focusDesc)
                .append(" ime=").append(imeVisible).append('/').append(imeBottom)
                .append(" insetB=").append(navBottom)
                .append(" soft=0x").append(Integer.toHexString(softMode));
        if (state != null && state.boundLockTargetRef != null) {
            View bt = state.boundLockTargetRef.get();
            if (bt != null && bt != ai) {
                sb.append(" lockTarget=").append(viewTag(bt)).append(':').append(describeLpAndHeight(bt));
            }
        }
        if (extra != null && !extra.isEmpty()) {
            sb.append(' ').append(extra);
        }
        Log.i(LOG_TAG, sb.toString());
    }

    private static String describeLpAndHeight(View v) {
        if (v == null) return "null";
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        int lpH = lp != null ? lp.height : -99;
        float lpW = lp instanceof LinearLayout.LayoutParams ? ((LinearLayout.LayoutParams) lp).weight : -1f;
        return lpH + "/" + lpW + "/h=" + v.getHeight() + "/minH=" + v.getMinimumHeight();
    }

    private static String viewTag(View v) {
        if (v == null) return "null";
        String cls = v.getClass().getSimpleName();
        int id = v.getId();
        if (id == View.NO_ID) return cls;
        try {
            return cls + "#" + v.getResources().getResourceEntryName(id);
        } catch (RuntimeException ignored) {
            return cls + "#0x" + Integer.toHexString(id);
        }
    }
}
