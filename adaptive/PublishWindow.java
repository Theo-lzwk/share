package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;

public final class PublishWindow {
    private static java.lang.ref.WeakReference<Activity> previous = new java.lang.ref.WeakReference<>(null);

    static void rememberPrevious(Activity activity) {
        Class<?> type = activity.getClass();
        boolean detail = AdaptiveWindow.isClassName(type, "com.hengye.share.module.statusdetail.StatusDetailActivity")
                || AdaptiveWindow.isClassName(type, "com.hengye.share.module.statusdetail.StatusDetail2Activity")
                || AdaptiveWindow.isClassName(type, CommentFloorLayout.ACTIVITY_CLASS);
        previous = new java.lang.ref.WeakReference<>(detail ? activity : null);
    }

    public static void panel(Activity activity, android.view.View panel, int surface) {
        Activity detail = previous.get();
        if (Build.VERSION.SDK_INT >= 31 && detail != null && detail.getTaskId() == activity.getTaskId())
            PanelBackdrop.install(panel,detail.getWindow(),surface);
    }

    public static void configure(Activity activity, boolean quick) {
        if (!quick && Build.VERSION.SDK_INT >= 31) {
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
