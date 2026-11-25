package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import java.util.ArrayList;
import android.graphics.Rect;

/** Retain the Coordinator's scrolling behavior and extend the list viewport above its old top. */
public final class HomeFeed extends LinearLayout {
    private View appBar;
    private int gutter;
    private final FeedColumns columns = new FeedColumns();
    private FeedColumns.Geometry geometry;
    private final ArrayList<FeedRow> attachedRows=new ArrayList<>();
    private final Rect visible=new Rect();
    private final int[] location=new int[2];
    void addRow(FeedRow row) {
        if (!attachedRows.contains(row)) attachedRows.add(row);
    }
    void removeRow(FeedRow row) { attachedRows.remove(row); }
    int titleLeft(View toolbar,AdaptiveWindow.Tabs tabs) {
        for (int i=0;i<attachedRows.size();i++) {
            FeedRow row=attachedRows.get(i);
            if (!row.isShown() || !row.getGlobalVisibleRect(visible)) continue;
            row.getLocationInWindow(location);
            int start=location[0]+row.bodyOffset();
            toolbar.getLocationInWindow(location);
            return start-location[0];
        }
        int inset=AdaptiveWindow.dp(this,FeedColumns.BODY_INSET);
        if (tabs.useStatusCards()) inset+=AdaptiveWindow.dp(this,FeedColumns.CARD_INSET);
        return inset+(geometry!=null && !geometry.outside ? AdaptiveWindow.dp(this,FeedColumns.AVATAR_COLUMN) : 0);
    }
    void setGutter(int value) {
        if (gutter!=value) {
            gutter=value;
            requestLayout();
        }
    }

    public HomeFeed(Context context, AttributeSet attrs) { super(context,attrs); }

    void setAppBar(View appBar) { this.appBar = appBar; }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        geometry=columns.update(MeasureSpec.getSize(widthSpec),gutter,AdaptiveWindow.dp(this,FeedColumns.AVATAR_COLUMN),
                AdaptiveWindow.dp(this,640));
        int extra = appBar == null ? 0 : appBar.getMeasuredHeight()
                + ((MarginLayoutParams)appBar.getLayoutParams()).topMargin;
        if (MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED || !insetLists(this,extra)) extra = 0;
        setTranslationY(-extra);
        super.onMeasure(widthSpec,MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(heightSpec)+extra,
                MeasureSpec.getMode(heightSpec)));
    }

    private boolean insetLists(View view, int extra) {
        if (view instanceof AbsListView || view instanceof ScrollView || isRecycler(view)) {
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            boolean weighted = lp instanceof LinearLayout.LayoutParams && ((LinearLayout.LayoutParams)lp).weight > 0;
            if (lp.height >= 0 && !weighted) return false;
            int[] base = FeedColumns.originalPadding(view);
            boolean posts = FeedColumns.contains(view);
            int left = base[0]+(posts ? geometry.left : gutter);
            int right = base[2]+(posts ? geometry.right : gutter);
            if (view.getPaddingTop()!=base[1]+extra || view.getPaddingLeft()!=left || view.getPaddingRight()!=right)
                view.setPadding(left,base[1]+extra,right,view.getPaddingBottom());
            ViewGroup list = (ViewGroup)view;
            if (list.getClipToPadding()) list.setClipToPadding(false);
            return true; // Stop before recycled rows and their nested media lists.
        }
        if (!(view instanceof ViewGroup)) return false;
        ViewGroup group = (ViewGroup)view;
        boolean found = false;
        for (int i=0; i<group.getChildCount(); i++) found |= insetLists(group.getChildAt(i),extra);
        // OOoo is the original SwipeRefreshLayout's progress ImageView. Its touch/offset
        // animation keeps its original layout coordinates; translate only its drawing.
        if (found) for (int i=0; i<group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if ("OOoo".equals(child.getClass().getName())) child.setTranslationY(extra);
        }
        return found;
    }

    static boolean isRecycler(View v) {
        for (Class<?> type=v.getClass(); type!=null; type=type.getSuperclass())
            if ("androidx.recyclerview.widget.RecyclerView".equals(type.getName())) return true;
        return false;
    }
}
