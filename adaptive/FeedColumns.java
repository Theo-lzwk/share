package com.hengye.share.ui.adaptive;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import java.util.WeakHashMap;

/** All dimensions are pixels on device. Tests can supply dp at unit density. */
public final class FeedColumns {
    public static final int AVATAR = 40, AVATAR_COLUMN = 52, AVATAR_TARGET = 48;
    public static final int MORE_ICON = 20, MORE_TARGET = 40;
    public static final int MIN_GUTTER_DP = 24, MAX_COLUMN_DP = 640;
    public static final int MAX_CONSECUTIVE_CANCELS = 2;
    static final int BODY_INSET = 16, CARD_INSET = 12;
    public static final class RowBounds {
        public final int avatar, start, end, width;
        private RowBounds(int avatar,int start,int end) {
            this.avatar=avatar;
            this.start=start;
            this.end=Math.max(start,end);
            width=Math.max(0,end-start);
        }
    }
    /** Coordinates within the row's padded content area, in a single unit (px on device). */
    public static RowBounds rowBounds(int contentWidth,int inset,int column,int hit,int photo) {
        return new RowBounds(inset+(hit-photo)/2,inset+column,contentWidth-inset);
    }
    public static boolean needsMargins(int start,int end,int left,int right,int targetStart,int targetEnd) {
        return start!=targetStart || left!=targetStart || end!=targetEnd || right!=targetEnd;
    }
    public static int resolveWidth(int listWidth,int parentWidth,int rootWidth,int windowWidthPx) {
        if (listWidth > 0) return listWidth;
        if (parentWidth > 0) return parentWidth;
        if (rootWidth > 0) return rootWidth;
        return Math.max(0, windowWidthPx);
    }
    public static boolean needsPadding(int currentLeft,int currentRight,int targetLeft,int targetRight) {
        return currentLeft != targetLeft || currentRight != targetRight;
    }
    public static boolean shouldCancelDraw(boolean paddingChanged,int consecutiveCancels,int maxCancels) {
        return paddingChanged && consecutiveCancels < maxCancels;
    }
    public static int gutter(int available,boolean wide,int minimum,int cap) {
        return wide ? Math.max(minimum,(available-cap)/2) : 0;
    }
    public static int contentGutter(int availablePx,boolean wide,float density) {
        int minimum = Math.round(MIN_GUTTER_DP * density);
        int cap = Math.round(MAX_COLUMN_DP * density);
        return gutter(availablePx, wide, minimum, cap);
    }
    public static int contentGutter(View view,int availablePx,boolean wide) {
        return gutter(availablePx, wide, AdaptiveWindow.dp(view, MIN_GUTTER_DP), AdaptiveWindow.dp(view, MAX_COLUMN_DP));
    }
    public static final class Geometry {
        public final int left, right, body;
        public final boolean outside;
        private Geometry(int left, int right, int body, boolean outside) {
            this.left=left;
            this.right=right;
            this.body=body;
            this.outside=outside;
        }
    }
    public static Geometry measure(int available, int gutter, int column, int cap) {
        int inset = Math.min(gutter,Math.max(0,(available-column)/2));
        boolean outside = inset >= column;
        int left = outside ? inset-column : inset;
        int right = outside ? Math.max(inset,available-inset-cap) : inset;
        return new Geometry(left,right,Math.max(0,available-left-right-column),outside);
    }
    private int width=-1, previousGutter, previousColumn, previousCap;
    private Geometry geometry;
    private int rootWidth=-1, rootHeight=-1, densityDpi, windowWidthPx;
    private int consecutiveCancels;
    private boolean wide;
    Geometry update(int available,int gutter,int column,int cap) {
        if (width!=available || previousGutter!=gutter || previousColumn!=column || previousCap!=cap) {
            geometry=measure(available,gutter,column,cap);
            width=available;
            previousGutter=gutter;
            previousColumn=column;
            previousCap=cap;
        }
        return geometry;
    }

    private static final WeakHashMap<View,FeedColumns> lists = new WeakHashMap<>();
    private static final WeakHashMap<View,int[]> originalPadding = new WeakHashMap<>();
    static int[] originalPadding(View view) {
        int[] base=originalPadding.get(view);
        if (base==null) {
            base=new int[]{view.getPaddingLeft(),view.getPaddingTop(),view.getPaddingRight()};
            originalPadding.put(view,base);
        }
        return base;
    }
    static boolean contains(View view) { return lists.containsKey(view); }

    private static boolean isUnderHomeFeed(View view) {
        // HomeFeed owns both axes of its lists and applies padding before measurement.
        for (ViewParent p=view.getParent(); p!=null; p=p.getParent())
            if (p instanceof HomeFeed) return true;
        return false;
    }

    private static boolean applyPadding(View v,FeedColumns columns,int[] base) {
        if (isUnderHomeFeed(v)) return false;
        View root = v.getRootView();
        int rootW = root != null ? root.getWidth() : 0;
        int rootH = root != null ? root.getHeight() : 0;
        int density = v.getResources().getDisplayMetrics().densityDpi;
        if (rootW!=columns.rootWidth || rootH!=columns.rootHeight || density!=columns.densityDpi || columns.windowWidthPx<=0) {
            columns.rootWidth=rootW;
            columns.rootHeight=rootH;
            columns.densityDpi=density;
            int[] win = AdaptiveWindow.window(v);
            columns.wide=AdaptiveWindow.useRail(win[2]);
            columns.windowWidthPx=Math.round(win[0]*v.getResources().getDisplayMetrics().density);
        }
        int parentW = v.getParent() instanceof View ? ((View)v.getParent()).getWidth() : 0;
        int width = resolveWidth(v.getWidth(), parentW, rootW, columns.windowWidthPx);
        if (width <= 0) return false;
        int gutter = contentGutter(v, width, columns.wide);
        Geometry geometry = columns.update(width,gutter,AdaptiveWindow.dp(v,AVATAR_COLUMN),AdaptiveWindow.dp(v,MAX_COLUMN_DP));
        int left=base[0]+geometry.left, right=base[2]+geometry.right;
        if (!needsPadding(v.getPaddingLeft(),v.getPaddingRight(),left,right)) return false;
        v.setPadding(left,v.getPaddingTop(),right,v.getPaddingBottom());
        return true;
    }

    public static void install(ViewGroup list) {
        if (list==null || lists.containsKey(list)) return;
        FeedColumns columns = new FeedColumns();
        int[] base=originalPadding(list);
        lists.put(list,columns);
        list.setClipToPadding(false);
        ViewTreeObserver.OnPreDrawListener preDraw = () -> {
            if (isUnderHomeFeed(list)) {
                columns.consecutiveCancels = 0;
                return true;
            }
            boolean changed = applyPadding(list, columns, base);
            if (shouldCancelDraw(changed, columns.consecutiveCancels, MAX_CONSECUTIVE_CANCELS)) {
                columns.consecutiveCancels++;
                return false;
            }
            columns.consecutiveCancels = 0;
            return true;
        };
        View.OnAttachStateChangeListener attach = new View.OnAttachStateChangeListener() {
            private ViewTreeObserver observer;
            @Override public void onViewAttachedToWindow(View v) {
                detachObserver(v);
                columns.consecutiveCancels = 0;
                observer = v.getViewTreeObserver();
                if (observer.isAlive()) observer.addOnPreDrawListener(preDraw);
                applyPadding(v, columns, base);
            }
            @Override public void onViewDetachedFromWindow(View v) {
                detachObserver(v);
                columns.consecutiveCancels = 0;
            }
            private void detachObserver(View v) {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(preDraw);
                observer = null;
                ViewTreeObserver current = v.getViewTreeObserver();
                if (current != null && current.isAlive()) current.removeOnPreDrawListener(preDraw);
            }
        };
        list.addOnAttachStateChangeListener(attach);
        if (list.isAttachedToWindow()) {
            attach.onViewAttachedToWindow(list);
        } else {
            applyPadding(list, columns, base);
        }
    }
}
