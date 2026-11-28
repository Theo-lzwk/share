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
public final class HomeFeed extends LinearLayout implements BarColors.Target {
    public static final String HOT_CATEGORY_TAG = "hot_category_root";
    private View appBar;
    private ViewGroup hotRoot;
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

    public static boolean isHotCategoryRoot(View view) {
        return view != null && HOT_CATEGORY_TAG.equals(view.getTag());
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        BarColors.watch(this);
    }

    @Override protected void onDetachedFromWindow() {
        BarColors.forget(this);
        super.onDetachedFromWindow();
    }

    @Override public void refreshBarPalette() {
        if (hotRoot != null) styleHotCategoryBar(hotRoot);
    }

    private void styleHotCategoryBar(ViewGroup root) {
        if (root.getChildCount() == 0) return;
        int surface = BarColors.surface();
        View bar = root.getChildAt(0);
        int[] base = FeedColumns.originalPadding(bar);
        int left = base[0] + gutter;
        int right = base[2] + gutter;
        if (bar.getPaddingLeft() != left || bar.getPaddingRight() != right) {
            bar.setPadding(left, base[1], right, bar.getPaddingBottom());
        }
        bar.setBackgroundColor(surface);
        if (bar instanceof ViewGroup) {
            ViewGroup barGroup = (ViewGroup) bar;
            for (int i = 0; i < barGroup.getChildCount(); i++) {
                View child = barGroup.getChildAt(i);
                if (i == 0 || child instanceof android.widget.ImageView) {
                    child.setBackgroundColor(surface);
                }
            }
        }
        if (root.getChildCount() > 1) {
            View rule = root.getChildAt(1);
            if (!(rule instanceof ViewGroup) && rule.getLayoutParams() instanceof MarginLayoutParams) {
                MarginLayoutParams mlp = (MarginLayoutParams) rule.getLayoutParams();
                if (mlp.leftMargin != gutter || mlp.rightMargin != gutter) {
                    mlp.leftMargin = gutter;
                    mlp.rightMargin = gutter;
                }
            }
        }
    }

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
        if (isHotCategoryRoot(view) && view instanceof ViewGroup) {
            ViewGroup root = (ViewGroup) view;
            hotRoot = root;
            int[] base = FeedColumns.originalPadding(root);
            if (root.getPaddingTop() != base[1] + extra) {
                root.setPadding(base[0], base[1] + extra, base[2], root.getPaddingBottom());
            }
            styleHotCategoryBar(root);
            for (int i = 0; i < root.getChildCount(); i++) insetLists(root.getChildAt(i), 0);
            return true;
        }
        if (view instanceof AbsListView || view instanceof ScrollView || isRecycler(view)) {
            ViewGroup.LayoutParams lp = view.getLayoutParams();
            boolean weighted = lp instanceof LinearLayout.LayoutParams && ((LinearLayout.LayoutParams)lp).weight > 0;
            if (lp.height >= 0 && !weighted) return false;
            int[] base = FeedColumns.originalPadding(view);
            boolean posts = FeedColumns.contains(view);
            int left = base[0]+(posts ? geometry.left : gutter);
            int right = base[2]+(posts ? geometry.right : gutter);
            boolean paddingTopChanged = view.getPaddingTop() != base[1] + extra;
            if (paddingTopChanged || view.getPaddingLeft()!=left || view.getPaddingRight()!=right)
                view.setPadding(left,base[1]+extra,right,view.getPaddingBottom());
            if (paddingTopChanged) FeedScroll.onPaddingTopUpdated(view, base[1] + extra);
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
        return AdaptiveWindow.isClass(v, "androidx.recyclerview.widget.RecyclerView");
    }
}
