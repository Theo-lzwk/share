package com.hengye.share.ui.adaptive;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import java.util.WeakHashMap;

/** All dimensions are pixels on device. Tests can supply dp at unit density. */
public final class FeedColumns {
    public static final int AVATAR = 40, AVATAR_COLUMN = 52, AVATAR_TARGET = 48;
    public static final int MORE_ICON = 20, MORE_TARGET = 40;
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
    public static int gutter(int available,boolean wide,int minimum,int cap) {
        return wide ? Math.max(minimum,(available-cap)/2) : 0;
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
    private int rootWidth=-1, rootHeight=-1, densityDpi;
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

    public static void install(ViewGroup list) {
        if (list==null || lists.containsKey(list)) return;
        FeedColumns columns = new FeedColumns();
        int[] base=originalPadding(list);
        lists.put(list,columns);
        list.setClipToPadding(false);
        list.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
            // HomeFeed owns both axes of its lists and applies padding before measurement.
            for (ViewParent p=v.getParent(); p!=null; p=p.getParent())
                if (p instanceof HomeFeed) return;
            int width = r-l;
            View root = v.getRootView();
            int density = v.getResources().getDisplayMetrics().densityDpi;
            if (root.getWidth()!=columns.rootWidth || root.getHeight()!=columns.rootHeight || density!=columns.densityDpi) {
                columns.rootWidth=root.getWidth();
                columns.rootHeight=root.getHeight();
                columns.densityDpi=density;
                columns.wide=AdaptiveWindow.useRail(AdaptiveWindow.window(v)[2]);
            }
            int gutter = gutter(width,columns.wide,AdaptiveWindow.dp(v,24),AdaptiveWindow.dp(v,640));
            Geometry geometry = columns.update(width,gutter,AdaptiveWindow.dp(v,AVATAR_COLUMN),AdaptiveWindow.dp(v,640));
            int left=base[0]+geometry.left, right=base[2]+geometry.right;
            if (v.getPaddingLeft()!=left || v.getPaddingRight()!=right)
                v.setPadding(left,v.getPaddingTop(),right,v.getPaddingBottom());
        });
        list.requestLayout();
    }
}
