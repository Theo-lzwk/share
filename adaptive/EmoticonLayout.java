package com.hengye.share.ui.adaptive;

import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import java.util.WeakHashMap;

/** Responsive width-driven grid and tab-bar metrics for EmoticonPicker. */
public final class EmoticonLayout {
    public static final int SIDE_PADDING_DP = 8;
    public static final int VERTICAL_PADDING_DP = 6;
    public static final int MIN_CELL_DP = 48;
    public static final int TARGET_CELL_DP = 56;
    public static final int MAX_CELL_HEIGHT_DP = 54;
    public static final int ICON_SIZE_DP = 30;
    public static final int VERTICAL_SPACING_DP = 2;
    public static final int TAB_MIN_WIDTH_DP = 48;
    public static final int TAB_MAX_WIDTH_DP = 72;

    private static final WeakHashMap<View, Metrics> CACHED = new WeakHashMap<>();

    public static final class Metrics {
        public final int widthPx;
        public final int columns;
        public final int cellWidthPx;
        public final int cellHeightPx;
        public final int iconSizePx;
        public final int padHPx;
        public final int padVPx;
        public final int sidePadPx;
        public final int verticalPadPx;
        public final int verticalSpacingPx;
        public final int tabWidthPx;

        Metrics(int widthPx, int columns, int cellWidthPx, int cellHeightPx, int iconSizePx,
                int padHPx, int padVPx, int sidePadPx, int verticalPadPx, int verticalSpacingPx,
                int tabWidthPx) {
            this.widthPx = widthPx;
            this.columns = columns;
            this.cellWidthPx = cellWidthPx;
            this.cellHeightPx = cellHeightPx;
            this.iconSizePx = iconSizePx;
            this.padHPx = padHPx;
            this.padVPx = padVPx;
            this.sidePadPx = sidePadPx;
            this.verticalPadPx = verticalPadPx;
            this.verticalSpacingPx = verticalSpacingPx;
            this.tabWidthPx = tabWidthPx;
        }
    }

    public static Metrics compute(int widthPx, float density) {
        float d = density > 0f ? density : 1f;
        int sidePadPx = Math.round(SIDE_PADDING_DP * d);
        int verticalPadPx = Math.round(VERTICAL_PADDING_DP * d);
        int minCellPx = Math.round(MIN_CELL_DP * d);
        int targetCellPx = Math.round(TARGET_CELL_DP * d);
        int maxCellHeightPx = Math.round(MAX_CELL_HEIGHT_DP * d);
        int iconSizePx = Math.round(ICON_SIZE_DP * d);
        int verticalSpacingPx = Math.round(VERTICAL_SPACING_DP * d);
        int usablePx = Math.max(0, widthPx - sidePadPx * 2);
        int columns = usablePx > 0 ? Math.max(1, usablePx / Math.max(1, targetCellPx)) : 1;
        while (columns > 1 && (usablePx / columns) < minCellPx) {
            columns--;
        }
        int cellWidthPx = usablePx > 0 ? (usablePx / columns) : minCellPx;
        int cellHeightPx = Math.max(minCellPx, Math.min(cellWidthPx, maxCellHeightPx));
        int minPadPx = Math.round(2 * d);
        int padHPx = Math.max(minPadPx, (cellWidthPx - iconSizePx) / 2);
        int padVPx = Math.max(minPadPx, (cellHeightPx - iconSizePx) / 2);
        int tabMinPx = Math.round(TAB_MIN_WIDTH_DP * d);
        int tabMaxPx = Math.round(TAB_MAX_WIDTH_DP * d);
        int tabWidthPx = Math.max(tabMinPx, Math.min(Math.round(cellWidthPx * 1.2f), tabMaxPx));
        return new Metrics(widthPx, columns, cellWidthPx, cellHeightPx, iconSizePx,
                padHPx, padVPx, sidePadPx, verticalPadPx, verticalSpacingPx, tabWidthPx);
    }

    private static int resolveWidthPx(View picker, int explicitWidthPx) {
        if (explicitWidthPx > 0) return explicitWidthPx;
        if (picker == null) return 0;
        int actual = picker.getWidth();
        if (actual > 0) return actual;
        float density = picker.getResources().getDisplayMetrics().density;
        int[] win = AdaptiveWindow.window(picker);
        if (win[0] > 0) return Math.round(win[0] * density);
        return picker.getResources().getDisplayMetrics().widthPixels;
    }

    private static Metrics metricsFor(View picker, int explicitWidthPx) {
        if (picker == null) return compute(explicitWidthPx, 1f);
        float density = picker.getResources().getDisplayMetrics().density;
        int widthPx = resolveWidthPx(picker, explicitWidthPx);
        Metrics cached = CACHED.get(picker);
        if (cached != null && cached.widthPx == widthPx) return cached;
        Metrics next = compute(widthPx, density);
        CACHED.put(picker, next);
        return next;
    }

    public static int[] sync(View picker, ViewGroup pager, ViewGroup tabBar, int widthPx) {
        if (picker == null) return null;
        Metrics m = metricsFor(picker, widthPx);
        if (pager != null) {
            for (int i = 0; i < pager.getChildCount(); i++) {
                View child = pager.getChildAt(i);
                if (child instanceof GridView) {
                    GridView grid = (GridView) child;
                    applyGrid(grid, m);
                    for (int j = 0; j < grid.getChildCount(); j++) {
                        View cell = grid.getChildAt(j);
                        if (cell instanceof ImageView) {
                            applyCell((ImageView) cell, m);
                        }
                    }
                    ListAdapter adapter = grid.getAdapter();
                    if (adapter instanceof BaseAdapter) {
                        ((BaseAdapter) adapter).notifyDataSetChanged();
                    }
                    grid.requestLayout();
                }
            }
        }
        if (tabBar != null) {
            for (int i = 0; i < tabBar.getChildCount(); i++) {
                View tab = tabBar.getChildAt(i);
                ViewGroup.LayoutParams lp = tab.getLayoutParams();
                if (lp != null && lp.width != m.tabWidthPx) {
                    lp.width = m.tabWidthPx;
                    tab.setLayoutParams(lp);
                }
            }
            tabBar.requestLayout();
        }
        if (picker.isInLayout()) {
            picker.post(() -> {
                if (pager != null) {
                    for (int i = 0; i < pager.getChildCount(); i++) {
                        View child = pager.getChildAt(i);
                        if (child instanceof GridView) {
                            child.requestLayout();
                        }
                    }
                    pager.requestLayout();
                }
                if (tabBar != null) {
                    tabBar.requestLayout();
                }
            });
        }
        return new int[]{m.columns, m.cellWidthPx, m.padHPx};
    }

    public static void configureGrid(View picker, GridView grid) {
        if (picker == null || grid == null) return;
        Metrics m = metricsFor(picker, 0);
        applyGrid(grid, m);
    }

    public static void bindCell(View picker, ImageView cell) {
        if (picker == null || cell == null) return;
        Metrics m = metricsFor(picker, 0);
        applyCell(cell, m);
    }

    private static void applyGrid(GridView grid, Metrics m) {
        if (grid.getPaddingLeft() != m.sidePadPx || grid.getPaddingTop() != m.verticalPadPx
                || grid.getPaddingRight() != m.sidePadPx || grid.getPaddingBottom() != m.verticalPadPx) {
            grid.setPadding(m.sidePadPx, m.verticalPadPx, m.sidePadPx, m.verticalPadPx);
        }
        grid.setClipToPadding(false);
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setHorizontalSpacing(0);
        grid.setVerticalSpacing(m.verticalSpacingPx);
        if (grid.getNumColumns() != m.columns) {
            grid.setNumColumns(m.columns);
        }
    }

    private static void applyCell(ImageView cell, Metrics m) {
        ViewGroup.LayoutParams lp = cell.getLayoutParams();
        if (!(lp instanceof AbsListView.LayoutParams)
                || lp.width != ViewGroup.LayoutParams.MATCH_PARENT
                || lp.height != m.cellHeightPx) {
            cell.setLayoutParams(new AbsListView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, m.cellHeightPx));
        }
        if (cell.getScaleType() != ImageView.ScaleType.FIT_CENTER) {
            cell.setScaleType(ImageView.ScaleType.FIT_CENTER);
        }
        if (cell.getPaddingLeft() != m.padHPx || cell.getPaddingTop() != m.padVPx
                || cell.getPaddingRight() != m.padHPx || cell.getPaddingBottom() != m.padVPx) {
            cell.setPadding(m.padHPx, m.padVPx, m.padHPx, m.padVPx);
        }
    }
}
