package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import androidx.window.layout.WindowMetricsCalculator;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

public final class AdaptiveWindow {
    public enum Mode { COMPACT, COMPACT_SHORT, MEDIUM, EXPANDED_SHORT, EXPANDED, LARGE }

    public static Mode mode(int width, int height) {
        if (width < 600) return height < 480 ? Mode.COMPACT_SHORT : Mode.COMPACT;
        if (width < 840) return Mode.MEDIUM;
        if (height < 480) return Mode.EXPANDED_SHORT;
        return width < 1200 ? Mode.EXPANDED : Mode.LARGE;
    }

    public static final String CLASS_RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView";
    public static final String CLASS_NESTED_SCROLL_VIEW = "androidx.core.widget.NestedScrollView";
    public static final String CLASS_VIEW_PAGER = "androidx.viewpager.widget.ViewPager";

    public static boolean isClass(View view, String className) {
        if (view == null || className == null) return false;
        return isClassName(view.getClass(), className);
    }

    public static boolean isClassName(Class<?> type, String className) {
        if (type == null || className == null) return false;
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            if (className.equals(c.getName())) return true;
        }
        return false;
    }

    public static boolean useRail(int swDp) { return swDp >= 600; }

    public static int[] dimensions(int widthPx, int heightPx, float density) {
        int w = Math.round(widthPx / density);
        int h = Math.round(heightPx / density);
        return new int[]{w, h, Math.min(w, h)};
    }

    public static Activity owner(android.content.Context context) {
        while (context instanceof android.content.ContextWrapper && !(context instanceof Activity))
            context = ((android.content.ContextWrapper)context).getBaseContext();
        return context instanceof Activity ? (Activity)context : null;
    }

    static Activity owner(View view) {
        if (view == null) return null;
        Activity activity = owner(view.getContext());
        if (activity != null) return activity;
        View root = view.getRootView();
        return root != null ? owner(root.getContext()) : null;
    }

    public static int[] window(android.content.Context context) {
        Activity activity = owner(context);
        // Intent factories can run without a window. Defer their size-based decisions.
        if (activity == null) return new int[3];
        Rect bounds = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity).getBounds();
        return dimensions(bounds.width(), bounds.height(), activity.getResources().getDisplayMetrics().density);
    }

    static int[] window(View view) {
        Activity activity = owner(view);
        if (activity != null) return window(activity);
        View root = view.getRootView();
        return dimensions(root.getWidth(), root.getHeight(), view.getResources().getDisplayMetrics().density);
    }

    static int displayShortSide(Activity activity) {
        Rect bounds = WindowMetricsCalculator.getOrCreate().computeMaximumWindowMetrics(activity).getBounds();
        return dimensions(bounds.width(), bounds.height(), activity.getResources().getDisplayMetrics().density)[2];
    }

    static final int SPLIT_THRESHOLD_GAP_DP = 12;
    static final int SPLIT_LAYOUT_DIVIDER_PX = 0;
    private static int resumedActivities;

    public static boolean hasResumedActivity() {
        return resumedActivities > 0;
    }

    public static boolean canSplit(int width, int height, float fraction) {
        return width >= 840 && height >= 480 && (width - SPLIT_THRESHOLD_GAP_DP) * Math.min(fraction, 1 - fraction) >= 360;
    }

    public interface Listener {
        void onWindowChanged(Mode mode, int widthDp, int heightDp, int swDp);
    }

    static void install(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            public void onActivityCreated(Activity a, Bundle state) {
                Embedding.installRules(a);
                Embedding.onActivityCreated(a);
                SettingsSelection.install(a,state);
                ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
                decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> hideScrollbars(decor));
                LoginCard login = LoginCard.install(a, decor);
                String page = a.getClass().getName();
                boolean settingBar = page.equals("com.hengye.share.module.setting.SettingActivity") ||
                        page.equals("com.hengye.share.module.setting.SettingChildActivity");
                if (settingBar) decor.post(() -> refreshSettingsBar(a));
                if (a.getClass().getName().startsWith("com.hengye.share.module.setting."))
                    decor.post(() -> centerSettings(a));
                View observer = new View(a) {
                    int width, height, displaySw, rotation = -1;
                    void update(boolean configChanged) {
                        int[] size = window(a);
                        int w = size[0], h = size[1], sw = size[2];
                        int dsw = displayShortSide(a);
                        int turn = a.getWindowManager().getDefaultDisplay().getRotation();
                        if (!configChanged && w == width && h == height && dsw == displaySw && turn == rotation) return;
                        Orientation.refresh(a, dsw);
                        width = w;
                        height = h;
                        displaySw = dsw;
                        rotation = turn;
                        Mode current = mode(w,h);
                        if (login != null) login.windowChanged(w, h, sw);
                        Configuration c = a.getResources().getConfiguration();
                        if (settingBar) refreshSettingsBar(a);
                        Log.i("ShareFold", "cfg activity=" + a.getClass().getSimpleName() + " w=" + w
                                + " h=" + h + " sw=" + sw + " cfgSw=" + c.smallestScreenWidthDp + " dsw=" + dsw + " mode=" + current + " rail=" + useRail(sw));
                        notifyTree(decor, current, w, h, sw);
                        decor.requestApplyInsets();
                        decor.requestLayout();
                    }
                    @Override protected void onConfigurationChanged(Configuration c) {
                        super.onConfigurationChanged(c);
                        update(true);
                        post(() -> update(false));
                    }
                    @Override protected void onAttachedToWindow() {
                        super.onAttachedToWindow();
                        update(false);
                    }
                    { decor.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
                        if (r-l != or-ol || b-t != ob-ot) update(false);
                    }); }
                };
                observer.setVisibility(View.INVISIBLE);
                observer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                decor.addView(observer, new ViewGroup.LayoutParams(0,0));
            }
            public void onActivityStarted(Activity a) { Embedding.onActivityStarted(a); }
            public void onActivityResumed(Activity a) {
                resumedActivities++;
                ThemeTransition.onActivityResumed(a);
                PublishWindow.onActivityResumed(a);
            }
            public void onActivityPaused(Activity a) {
                if (resumedActivities > 0) resumedActivities--;
                ThemeTransition.onActivityPaused(a);
                PublishWindow.rememberPrevious(a);
                SettingsSheet.rememberUnderlyingWindow(a);
            }
            public void onActivityStopped(Activity a) { Embedding.onActivityStopped(a); }
            public void onActivitySaveInstanceState(Activity a, Bundle state) { SettingsSelection.save(a,state); }
            public void onActivityDestroyed(Activity a) {
                PublishWindow.onActivityDestroyed(a);
                ThemeTransition.onActivityDestroyed(a);
                Embedding.onActivityDestroyed(a);
                SettingsSelection.remove(a);
                Orientation.remove(a);
            }
        });
    }

    public static void hideScrollbar(View view) {
        if (view.isVerticalScrollBarEnabled()) view.setVerticalScrollBarEnabled(false);
        if (view.isHorizontalScrollBarEnabled()) view.setHorizontalScrollBarEnabled(false);
    }

    public static void applyThemedBackground(View view, Drawable drawable) {
        if (view == null) return;
        Drawable target = drawable;
        if (drawable != null) {
            Drawable.ConstantState state = drawable.getConstantState();
            if (state != null) {
                Drawable copy = state.newDrawable(view.getResources(), view.getContext().getTheme());
                if (copy != null) target = copy.mutate();
            }
        }
        view.setBackground(target);
    }

    private static void hideScrollbars(View view) {
        hideScrollbar(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)view;
            for (int i = 0; i < group.getChildCount(); i++) hideScrollbars(group.getChildAt(i));
        }
    }

    private static void notifyTree(View view, Mode mode, int w, int h, int sw) {
        view.forceLayout();
        if (view instanceof Listener) ((Listener)view).onWindowChanged(mode,w,h,sw);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup)view;
            for (int i = 0; i < group.getChildCount(); i++) notifyTree(group.getChildAt(i), mode,w,h,sw);
        }
    }

    public static int cardWidth(View parent) {
        int width = parent.getWidth();
        if (width <= 0) width = parent.getResources().getDisplayMetrics().widthPixels;
        return width * 3 / 5;
    }

    public static final class BubbleSize {
        private final android.widget.ImageView image;
        private int maximum, imageWidth, imageHeight;

        public BubbleSize(View row, android.widget.ImageView image, int initialMaximum) {
            this.image = image;
            maximum = initialMaximum;
            bind(0,0);
            // A recycled row can keep identical bounds while the conversation pane resizes.
            View.OnLayoutChangeListener resize = (parent,l,t,r,b,ol,ot,or,ob) ->
                    resizeTo(parent);
            View.OnAttachStateChangeListener attach = new View.OnAttachStateChangeListener() {
                private View parent;
                public void onViewAttachedToWindow(View v) {
                    if (v.getParent() instanceof View) {
                        parent = (View)v.getParent();
                        parent.addOnLayoutChangeListener(resize);
                        resizeTo(parent);
                    }
                }
                public void onViewDetachedFromWindow(View v) {
                    if (parent != null) parent.removeOnLayoutChangeListener(resize);
                    parent = null;
                }
            };
            row.addOnAttachStateChangeListener(attach);
            if (row.isAttachedToWindow()) attach.onViewAttachedToWindow(row);
        }

        private void resizeTo(View parent) {
            if (parent.getWidth() <= 0) return;
            int next = cardWidth(parent);
            if (next != maximum) {
                maximum = next;
                bind(imageWidth,imageHeight);
            }
        }

        public void bind(int width, int height) {
            imageWidth = width;
            imageHeight = height;
            int minimum = maximum/2;
            boolean fits = width > minimum && width < maximum && height > minimum && height < maximum;
            image.setMinimumWidth(fits ? width : minimum);
            image.setMinimumHeight(fits ? height : minimum);
            image.setMaxWidth(maximum);
            image.setMaxHeight(maximum);
        }
    }

    static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    public static int bottomInset(WindowInsets insets, int minimum) {
        if (Build.VERSION.SDK_INT >= 30) {
            int real = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            if (real > 0) return real;
        }
        int stable = insets.getStableInsetBottom();
        if (stable > 0) return stable;
        if (Build.VERSION.SDK_INT >= 29) {
            minimum = Math.max(minimum, insets.getSystemGestureInsets().bottom);
            minimum = Math.max(minimum, insets.getTappableElementInsets().bottom);
        }
        return minimum;
    }

    static void refreshSettingsBar(Activity activity) {
        if (SettingsSheet.isSheetActive(activity)) return;
        int barId = activity.getResources().getIdentifier("agr", "id", activity.getPackageName());
        View bar = activity.findViewById(barId);
        if (bar == null) return;
        int attr = activity.getResources().getIdentifier("actionBarSize", "attr", activity.getPackageName());
        android.content.res.TypedArray size = bar.getContext().obtainStyledAttributes(new int[]{attr});
        int height;
        try { height = size.getDimensionPixelSize(0, 0); }
        finally { size.recycle(); }
        ViewGroup.LayoutParams lp = bar.getLayoutParams();
        if (height > 0 && lp.height != height) {
            lp.height = height;
            bar.setLayoutParams(lp);
        }
    }

    public static void centerSettings(Activity activity) {
        View content = activity.findViewById(activity.getResources().getIdentifier("content", "id", activity.getPackageName()));
        if (content == null) return;
        Runnable resize = () -> {
            if (SettingsSheet.isSheetActive(activity)) {
                if (content.getPaddingLeft() != 0 || content.getPaddingRight() != 0)
                    content.setPadding(0, content.getPaddingTop(), 0, content.getPaddingBottom());
                return;
            }
            int gutter = Math.max(0, (content.getWidth() - dp(content,640)) / 2);
            if (content.getPaddingLeft() != gutter || content.getPaddingRight() != gutter)
                content.setPadding(gutter, content.getPaddingTop(), gutter, content.getPaddingBottom());
        };
        postResize(content, resize);
    }

    public static void sizeEditor(View panel) {
        int original = panel.getLayoutParams().width;
        View root = panel.getRootView();
        Runnable resize = () -> {
            if (root.getWidth() <= 0) return;
            int width = window(panel)[0] >= 600
                    ? Math.min(dp(panel,480), root.getWidth() - dp(panel,48)) : original;
            ViewGroup.LayoutParams lp = panel.getLayoutParams();
            if ((width > 0 || width == original) && lp.width != width) {
                lp.width = width;
                panel.setLayoutParams(lp);
            }
        };
        postResize(root, resize);
    }

    private static void postResize(View host, Runnable resize) {
        host.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
            if (r-l != or-ol || b-t != ob-ot) {
                host.removeCallbacks(resize);
                host.post(resize);
            }
        });
        host.post(resize);
    }

    public interface Tabs {
        boolean useStatusCards();
        int getCurrentTabPosition();
        View tabView(int index);
        int surfaceColor();
        void openDrawer();
        void openSettings();
        void toggleNightMode();
        boolean isNightMode();
        void shortHidden(boolean hide);
        int accentColor();
        void installTooltip(View item);
        boolean hasBadge(int index);
        int iconResource(int index);
    }
}
