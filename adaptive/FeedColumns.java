package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.graphics.Rect;
import android.util.DisplayMetrics;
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

    // R10 D1 (#62): outer-screen compact feed density (inner screen and detail pages stay unchanged).
    public static final int INNER_BODY_INSET_DP = 16;
    public static final int OUTER_BODY_INSET_DP = 8;
    public static final int OUTER_FLAT_BODY_INSET_DP = 12;
    public static final int INNER_CARD_INSET_H_DP = 12;
    public static final int OUTER_CARD_INSET_H_DP = 4;
    public static final int INNER_CARD_INSET_V_DP = 6;
    public static final int OUTER_CARD_INSET_V_DP = 4;
    public static final int OUTER_HEADER_TOP_TRIM_DP = 3;
    public static final int OUTER_BODY_TOP_TRIM_DP = 3;
    public static final int OUTER_MEDIA_TOP_TRIM_DP = 3;
    public static final int OUTER_QUOTE_TOP_TRIM_DP = 2;
    public static final int OUTER_QUOTE_PAD_H_DP = OUTER_BODY_INSET_DP;
    public static final int OUTER_QUOTE_PAD_V_TRIM_DP = 2;
    public static final int OUTER_ACTION_SPACE_TRIM_DP = 3;
    public static final int OUTER_ACTION_PAD_V_TRIM_DP = 3;
    public static final int OUTER_MIN_ACTION_HEIGHT_DP = 38;

    public static final class RowDensity {
        public final boolean compactOuter;
        public final int cardInsetHDp, cardInsetVDp, bodyInsetDp;
        public final int headerTopTrimDp, bodyTopTrimDp, mediaTopTrimDp;
        public final int quoteTopTrimDp, quotePadHCapDp, quotePadVTrimDp;
        public final int actionSpaceTrimDp, actionPadVTrimDp;

        private RowDensity(boolean compactOuter) {
            this.compactOuter = compactOuter;
            this.cardInsetHDp = compactOuter ? OUTER_CARD_INSET_H_DP : INNER_CARD_INSET_H_DP;
            this.cardInsetVDp = compactOuter ? OUTER_CARD_INSET_V_DP : INNER_CARD_INSET_V_DP;
            this.bodyInsetDp = compactOuter ? OUTER_BODY_INSET_DP : INNER_BODY_INSET_DP;
            this.headerTopTrimDp = compactOuter ? OUTER_HEADER_TOP_TRIM_DP : 0;
            this.bodyTopTrimDp = compactOuter ? OUTER_BODY_TOP_TRIM_DP : 0;
            this.mediaTopTrimDp = compactOuter ? OUTER_MEDIA_TOP_TRIM_DP : 0;
            this.quoteTopTrimDp = compactOuter ? OUTER_QUOTE_TOP_TRIM_DP : 0;
            this.quotePadHCapDp = compactOuter ? OUTER_QUOTE_PAD_H_DP : Integer.MAX_VALUE;
            this.quotePadVTrimDp = compactOuter ? OUTER_QUOTE_PAD_V_TRIM_DP : 0;
            this.actionSpaceTrimDp = compactOuter ? OUTER_ACTION_SPACE_TRIM_DP : 0;
            this.actionPadVTrimDp = compactOuter ? OUTER_ACTION_PAD_V_TRIM_DP : 0;
        }

        public int bodyInsetDp(boolean card) {
            return compactOuter && !card ? OUTER_FLAT_BODY_INSET_DP : bodyInsetDp;
        }
    }

    private static final RowDensity INNER_DENSITY = new RowDensity(false);
    private static final RowDensity OUTER_DENSITY = new RowDensity(true);

    public static boolean isCompactOuter(int swDp) {
        return swDp > 0 && !AdaptiveWindow.useRail(swDp);
    }

    public static RowDensity rowDensity(int swDp) {
        return isCompactOuter(swDp) ? OUTER_DENSITY : INNER_DENSITY;
    }

    public static RowDensity rowDensity(boolean compactOuter) {
        return compactOuter ? OUTER_DENSITY : INNER_DENSITY;
    }

    /** Body text width after the row background padding has been deducted. */
    public static int feedTextWidth(int contentWidthPx, boolean compactOuter, boolean card, float density) {
        int insetPx = Math.round(rowDensity(compactOuter).bodyInsetDp(card) * density);
        int colPx = Math.round(AVATAR_COLUMN * density);
        return Math.max(1, bodyWidth(contentWidthPx, insetPx, colPx));
    }

    private static int bodyWidth(int contentWidth, int inset, int column) {
        return Math.max(0, contentWidth - 2 * inset - column);
    }

    /**
     * Called by Sy.O000000o(Context) so Sy refreshes its width/minDim from current WindowMetrics
     * across fold/unfold rather than keeping stale DisplayMetrics.
     */
    public static int[] resolveSyDimensions(Context context, int fallbackWidthPx, int fallbackMinPx) {
        if (context != null) {
            int[] win = AdaptiveWindow.window(context);
            if (win[0] > 0 && win[1] > 0) {
                float d = context.getResources().getDisplayMetrics().density;
                if (d > 0f) {
                    int wPx = Math.round(win[0] * d);
                    int minPx = Math.round(win[2] * d);
                    if (wPx > 0 && minPx > 0) return new int[]{wPx, minPx};
                }
            }
        }
        return new int[]{fallbackWidthPx, fallbackMinPx};
    }

    /**
     * Called by Sy.O000000o(View) instead of always reusing Sy's static Rect cache.
     * Outer-screen FeedRows get compact (4dp H, 4dp V) card insets; inner screen and non-FeedRow
     * views keep the original fallback Rect untouched.
     */
    public static Rect cardInsetRect(View view, Rect fallback) {
        if (!(view instanceof FeedRow)) return fallback;
        int swDp = resolveViewSwDp(view);
        if (!isCompactOuter(swDp)) return fallback;
        RowDensity rd = OUTER_DENSITY;
        int h = AdaptiveWindow.dp(view, rd.cardInsetHDp);
        int v = AdaptiveWindow.dp(view, rd.cardInsetVDp);
        return new Rect(h, v, h, v);
    }

    /**
     * Sy builds a shared StaticLayout before the destination view is known. Keep its original
     * window-width guard. FeedRow resolves the exact destination width at measurement time.
     */
    public static int measureSyStaticLayoutWidth(int defaultWidth, int screenWidthPx, int minDimPx,
            float density, boolean retweet) {
        if (screenWidthPx <= 0 || density <= 0f) return Math.max(1, defaultWidth);
        int swDp = Math.round(minDimPx / density);
        if (!isCompactOuter(swDp)) return Math.max(1, defaultWidth);
        int outerMax = Math.max(1, screenWidthPx - 2 * Math.round(OUTER_FLAT_BODY_INSET_DP * density));
        if (defaultWidth <= 0) return outerMax;
        return Math.min(defaultWidth, outerMax);
    }

    static int resolveViewSwDp(View view) {
        if (view == null) return 0;
        int[] win = AdaptiveWindow.window(view);
        if (win[2] > 0) return win[2];
        DisplayMetrics dm = view.getResources().getDisplayMetrics();
        if (dm.density <= 0f) return 0;
        return Math.round(Math.min(dm.widthPixels, dm.heightPixels) / dm.density);
    }

    public static final class RowBounds {
        public final int avatar, start, end, width;
        private RowBounds(int avatar,int start,int width) {
            this.avatar=avatar;
            this.start=start;
            this.width=width;
            this.end=start+width;
        }
    }
    public static int avatarOffset(int hit, int photo, boolean compactOuter) {
        return compactOuter ? 0 : (hit - photo) / 2;
    }
    /** Coordinates within the row's padded content area, in a single unit (px on device). */
    public static RowBounds rowBounds(int contentWidth,int inset,int column,int avatarOffset) {
        return new RowBounds(inset+avatarOffset,inset+column,bodyWidth(contentWidth,inset,column));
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
