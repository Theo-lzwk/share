package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.WeakHashMap;

public final class PublishWindow {
    private static WeakReference<Activity> previous = new WeakReference<>(null);
    private static final WeakHashMap<Activity, CapsuleSuppression> suppressedSources = new WeakHashMap<>();

    private static final class CapsuleSuppression {
        final WeakReference<Activity> source;
        final int originalVisibility;

        CapsuleSuppression(Activity source, int originalVisibility) {
            this.source = new WeakReference<>(source);
            this.originalVisibility = originalVisibility;
        }

        void release(boolean restore) {
            Activity activity = source.get();
            source.clear();
            if (!restore || activity == null || activity.isDestroyed()) return;
            setCapsuleSuppressed(activity, false);
            logSuppression("restore", activity, originalVisibility);
        }
    }

    static void rememberPrevious(Activity activity) {
        Class<?> type = activity.getClass();
        boolean detail = AdaptiveWindow.isClassName(type, "com.hengye.share.module.statusdetail.StatusDetailActivity")
                || AdaptiveWindow.isClassName(type, "com.hengye.share.module.statusdetail.StatusDetail2Activity")
                || AdaptiveWindow.isClassName(type, CommentFloorLayout.ACTIVITY_CLASS);
        previous = new WeakReference<>(detail ? activity : null);
    }

    static void onActivityResumed(Activity activity) {
        releaseSource(activity, true);
    }

    static void onActivityDestroyed(Activity activity) {
        releaseSource(activity, false);
        CapsuleSuppression suppression = suppressedSources.remove(activity);
        if (suppression != null) suppression.release(true);
    }

    private static void releaseSource(Activity activity, boolean restore) {
        if (previous.get() == activity) previous.clear();
        Iterator<CapsuleSuppression> sources = suppressedSources.values().iterator();
        while (sources.hasNext()) {
            CapsuleSuppression suppression = sources.next();
            if (suppression.source.get() == activity) {
                sources.remove();
                suppression.release(restore);
            }
        }
    }

    public static boolean canSuppressSource(boolean paused, boolean sameTask, boolean finishing, boolean destroyed) {
        return paused && sameTask && !finishing && !destroyed;
    }

    private static void suppressPrevious(Activity activity) {
        Activity source = previous.get();
        boolean paused = source != null;
        boolean sameTask = paused && source.getTaskId() == activity.getTaskId();
        if (!canSuppressSource(paused, sameTask, paused && source.isFinishing(), paused && source.isDestroyed()))
            return;
        if (suppressedSources.containsKey(activity)) return;
        int visibility = setCapsuleSuppressed(source, true);
        if (visibility < 0) return;
        suppressedSources.put(activity, new CapsuleSuppression(source, visibility));
        logSuppression("suppress", source, visibility);
    }

    private static int setCapsuleSuppressed(Activity source, boolean suppressed) {
        if (AdaptiveWindow.isClassName(source.getClass(), CommentFloorLayout.ACTIVITY_CLASS)) {
            CommentFloorLayout floor = CommentFloorLayout.find(source);
            return floor == null ? -1 : floor.setCapsuleSuppressed(suppressed);
        }
        DetailLayout detail = DetailLayout.findDetail(source.findViewById(android.R.id.content));
        return detail == null ? -1 : detail.setCapsuleSuppressed(suppressed);
    }

    private static void logSuppression(String event, Activity source, int visibility) {
        Log.i("ShareFold", "quick_capsule " + event + " source=" + source.getClass().getSimpleName()
                + " sameTask=true originalVisibility=" + visibility);
    }

    public static void panel(Activity activity, View panel, int surface) {
        if (Build.VERSION.SDK_INT >= 30) QuickImeMotion.install(activity, panel);
        Activity detail = previous.get();
        if (Build.VERSION.SDK_INT < 31 || detail == null || detail.getTaskId() != activity.getTaskId()) return;
        CapsuleSuppression suppression = suppressedSources.get(activity);
        boolean waitForSourceFrame = suppression != null && suppression.source.get() == detail;
        PanelBackdrop backdrop = PanelBackdrop.install(panel, detail.getWindow(), surface, waitForSourceFrame);
        if (waitForSourceFrame && backdrop != null)
            refreshAfterSourceFrame(detail.getWindow().getDecorView(), suppression, backdrop);
    }

    private static void refreshAfterSourceFrame(View decor, CapsuleSuppression suppression, PanelBackdrop backdrop) {
        WeakReference<PanelBackdrop> reference = new WeakReference<>(backdrop);
        Runnable refresh = () -> {
            PanelBackdrop current = reference.get();
            if (current != null && suppression.source.get() != null) current.invalidateSource();
        };
        if (Build.VERSION.SDK_INT >= 29 && decor.isHardwareAccelerated()) {
            decor.getViewTreeObserver().registerFrameCommitCallback(() -> decor.post(refresh));
        } else {
            decor.postOnAnimation(refresh);
        }
        decor.invalidate();
    }

    public static void quickExit(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) QuickImeMotion.exit(activity);
    }

    static void resetQuickIme(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) QuickImeMotion.reset(activity);
    }

    public static void configure(Activity activity, boolean quick) {
        if (!quick && Build.VERSION.SDK_INT >= 30) QuickImeMotion.disable(activity);
        if (quick) {
            suppressPrevious(activity);
        } else if (Build.VERSION.SDK_INT >= 31) {
            int id = activity.getResources().getIdentifier("a1i","id",activity.getPackageName());
            android.view.View panel = activity.findViewById(id);
            if (panel != null && panel.getTag(id) instanceof PanelBackdrop)
                ((PanelBackdrop)panel.getTag(id)).close();
        }
        TypedArray colors = activity.obtainStyledAttributes(new int[]{android.R.attr.colorBackground});
        int surface;
        try { surface = colors.getColor(0, Color.WHITE) | 0xff000000; }
        finally { colors.recycle(); }
        activity.getWindow().setBackgroundDrawable(new ColorDrawable(quick ? Color.TRANSPARENT : surface));
        if (Build.VERSION.SDK_INT >= 30) activity.setTranslucent(quick);
    }
}
