package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import androidx.window.layout.WindowMetricsCalculator;
import java.lang.ref.WeakReference;

public final class ChoicePopup {
    private static WeakReference<Activity> owner = new WeakReference<>(null);
    private static long time;
    private static int x, y;

    public static void touch(Activity activity, MotionEvent event) {
        if (event.getActionMasked() != MotionEvent.ACTION_UP ||
                AdaptiveWindow.window(activity)[0] < 600) return;
        owner = new WeakReference<>(activity);
        time = event.getEventTime();
        x = (int)event.getX();
        y = (int)event.getY();
    }

    public static void place(Dialog dialog) {
        Context context = dialog.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity))
            context = ((ContextWrapper)context).getBaseContext();
        if (!(context instanceof Activity)) return;
        Activity activity = (Activity)context;
        // Keep the original centering and insets of settings choices.
        if (activity.getClass().getName().startsWith("com.hengye.share.module.setting.")) {
            limitSettingsWidth(activity, dialog.getWindow());
            return;
        }
        if (AdaptiveWindow.window(activity)[0] < 600) return;
        Window window = dialog.getWindow();
        View parent = activity.getWindow().getDecorView();
        if (window == null || parent.getWidth() == 0) return;
        int gap = AdaptiveWindow.dp(parent,24);
        int width = Math.min(AdaptiveWindow.dp(parent,360),parent.getWidth()-2*gap);
        if (width <= 0) return;
        window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
        if (owner.get() != activity || SystemClock.uptimeMillis()-time > 700) return;
        final int cx = x, cy = y;
        window.getDecorView().post(() -> {
            if (!dialog.isShowing()) return;
            int height = window.getDecorView().getHeight();
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.LEFT | Gravity.TOP;
            lp.x = Math.max(gap, Math.min(cx-width/2, parent.getWidth()-width-gap));
            int top = cy+height+gap <= parent.getHeight() ? cy : cy-height;
            lp.y = Math.max(gap, Math.min(top, parent.getHeight()-height-gap));
            window.setAttributes(lp);
        });
    }

    /** Returns the new decor width in pixels, or zero to keep the dialog's original width. */
    public static int settingsLimit(int decorPx, int hostPx, int windowPx) {
        int available = Math.min(hostPx, windowPx);
        return available > 0 && decorPx > available ? available : 0;
    }

    private static void limitSettingsWidth(Activity activity, Window window) {
        if (window == null) return;
        View decor = window.getDecorView();
        View host = activity.getWindow().getDecorView();
        int original = window.getAttributes().width;
        decor.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            int limitedAt, hostWidth, windowPx;
            public boolean onPreDraw() {
                int available = host.getWidth();
                if (available <= 0) return true;
                if (available != hostWidth) {
                    hostWidth = available;
                    windowPx = WindowMetricsCalculator.getOrCreate()
                            .computeCurrentWindowMetrics(activity).getBounds().width();
                }
                if (limitedAt != 0 && Math.min(available, windowPx) != limitedAt) {
                    limitedAt = 0;
                    window.setLayout(original, window.getAttributes().height);
                    return false;
                }
                int limit = settingsLimit(decor.getWidth(), available, windowPx);
                if (limitedAt == 0 && limit > 0) {
                    limitedAt = limit;
                    window.setLayout(limit, window.getAttributes().height);
                    return false;
                }
                return true;
            }
        });
    }
}
