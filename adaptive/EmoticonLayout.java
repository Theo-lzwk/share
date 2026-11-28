package com.hengye.share.ui.adaptive;

import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Responsive width-driven grid and tab-bar metrics for EmoticonPicker. */
public final class EmoticonLayout {
    public static final String LOG_TAG = "ShareFold";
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
    private static final WeakHashMap<View, PickerLogState> PICKER_LOG = new WeakHashMap<>();
    private static final WeakHashMap<GridView, GridLogState> GRID_LOG = new WeakHashMap<>();

    private static final class PickerLogState {
        int syncSeq;
    }

    private static final class GridLogState {
        int lastBindSeq0 = -1;
        int lastBindSeq1 = -1;
        int armedPreDrawSeq = -1;
    }

    public static final class Metrics {
        public final int widthPx;
        public final float density;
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

        Metrics(int widthPx, float density, int columns, int cellWidthPx, int cellHeightPx, int iconSizePx,
                int padHPx, int padVPx, int sidePadPx, int verticalPadPx, int verticalSpacingPx,
                int tabWidthPx) {
            this.widthPx = widthPx;
            this.density = density;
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
        int padHPx = effectiveHorizontalPadding(cellWidthPx, iconSizePx, d);
        int minPadPx = Math.round(2 * d);
        int padVPx = Math.max(minPadPx, (cellHeightPx - iconSizePx) / 2);
        int tabMinPx = Math.round(TAB_MIN_WIDTH_DP * d);
        int tabMaxPx = Math.round(TAB_MAX_WIDTH_DP * d);
        int tabWidthPx = Math.max(tabMinPx, Math.min(Math.round(cellWidthPx * 1.2f), tabMaxPx));
        return new Metrics(widthPx, d, columns, cellWidthPx, cellHeightPx, iconSizePx,
                padHPx, padVPx, sidePadPx, verticalPadPx, verticalSpacingPx, tabWidthPx);
    }

    /** Cache hit requires both exact widthPx and exact density match. */
    public static boolean cacheMatches(Metrics cached, int widthPx, float density) {
        if (cached == null) return false;
        float d = density > 0f ? density : 1f;
        return cached.widthPx == widthPx
                && Float.floatToIntBits(cached.density) == Float.floatToIntBits(d);
    }

    /** Computes actual column slot width from GridView's real width when available. */
    public static int effectiveColumnWidth(int gridWidthPx, int sidePadPx, int columns, int fallbackCellWidthPx) {
        if (gridWidthPx > 0 && columns > 0) {
            int avail = Math.max(0, gridWidthPx - sidePadPx * 2);
            if (avail > 0) return avail / columns;
        }
        return fallbackCellWidthPx;
    }

    public static int effectiveHorizontalPadding(int columnWidthPx, int iconSizePx, float density) {
        float d = density > 0f ? density : 1f;
        int minPadPx = Math.round(2 * d);
        return Math.max(minPadPx, (columnWidthPx - iconSizePx) / 2);
    }

    public static void invalidate(View picker) {
        if (picker != null) {
            CACHED.remove(picker);
        }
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
        if (cacheMatches(cached, widthPx, density)) return cached;
        Metrics next = compute(widthPx, density);
        CACHED.put(picker, next);
        return next;
    }

    private static PickerLogState logStateFor(View picker) {
        PickerLogState st = PICKER_LOG.get(picker);
        if (st == null) {
            st = new PickerLogState();
            PICKER_LOG.put(picker, st);
        }
        return st;
    }

    private static GridLogState gridLogFor(GridView grid) {
        GridLogState st = GRID_LOG.get(grid);
        if (st == null) {
            st = new GridLogState();
            GRID_LOG.put(grid, st);
        }
        return st;
    }

    public static int[] sync(View picker, ViewGroup pager, ViewGroup tabBar, int widthPx) {
        if (picker == null) return null;
        Metrics m = metricsFor(picker, widthPx);
        PickerLogState pst = logStateFor(picker);
        pst.syncSeq++;
        final int seq = pst.syncSeq;

        GridView firstGrid = null;
        if (pager != null) {
            for (int i = 0; i < pager.getChildCount(); i++) {
                View child = pager.getChildAt(i);
                if (child instanceof GridView) {
                    GridView grid = (GridView) child;
                    if (firstGrid == null) firstGrid = grid;
                    applyGrid(grid, m);
                    for (int j = 0; j < grid.getChildCount(); j++) {
                        View cell = grid.getChildAt(j);
                        if (cell instanceof ImageView) {
                            applyCell((ImageView) cell, m, grid, true);
                        } else if (cell != null) {
                            cell.forceLayout();
                        }
                    }
                    ListAdapter adapter = grid.getAdapter();
                    if (adapter instanceof BaseAdapter) {
                        ((BaseAdapter) adapter).notifyDataSetChanged();
                    }
                    grid.forceLayout();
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
                            forceRelayoutGrid((GridView) child);
                        }
                    }
                    pager.requestLayout();
                }
                if (tabBar != null) {
                    tabBar.requestLayout();
                }
            });
        }
        if (widthPx > 0 || firstGrid != null) {
            logGridSnapshot(widthPx > 0 ? "emo_onSizeChanged" : "emo_sync_init",
                    seq, picker, firstGrid, m);
            if (firstGrid != null) {
                armPreDrawLog(picker, firstGrid, m, seq);
            }
        }
        return new int[]{m.columns, m.cellWidthPx, m.padHPx};
    }

    public static void configureGrid(View picker, GridView grid) {
        if (picker == null || grid == null) return;
        Metrics m = metricsFor(picker, 0);
        applyGrid(grid, m);
        int seq = logStateFor(picker).syncSeq;
        logGridSnapshot("emo_configureGrid", seq, picker, grid, m);
        armPreDrawLog(picker, grid, m, seq);
    }

    public static void bindCell(View picker, ImageView cell) {
        if (picker == null || cell == null) return;
        Metrics m = metricsFor(picker, 0);
        GridView grid = cell.getParent() instanceof GridView ? (GridView) cell.getParent() : null;
        applyCell(cell, m, grid, false);
    }

    public static void afterBindCell(View picker, ViewGroup parent, ImageView cell, int position, boolean reused) {
        if (picker == null || cell == null) return;
        GridView grid = parent instanceof GridView ? (GridView) parent : null;
        Metrics m = metricsFor(picker, 0);
        if (grid != null) {
            applyCell(cell, m, grid, false);
        }
        if (grid == null || (position != 0 && position != 1)) return;
        int seq = logStateFor(picker).syncSeq;
        GridLogState gst = gridLogFor(grid);
        if (position == 0) {
            if (gst.lastBindSeq0 == seq) return;
            gst.lastBindSeq0 = seq;
        } else {
            if (gst.lastBindSeq1 == seq) return;
            gst.lastBindSeq1 = seq;
        }
        logBindCell(seq, picker, grid, cell, position, reused, m);
        armPreDrawLog(picker, grid, m, seq);
    }

    private static void forceRelayoutGrid(GridView grid) {
        if (grid == null) return;
        for (int j = 0; j < grid.getChildCount(); j++) {
            View cell = grid.getChildAt(j);
            if (cell != null) cell.forceLayout();
        }
        grid.forceLayout();
        grid.requestLayout();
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
        grid.setGravity(Gravity.CENTER_HORIZONTAL);
        if (grid.getNumColumns() != m.columns) {
            grid.setNumColumns(m.columns);
        }
    }

    private static void applyCell(ImageView cell, Metrics m, GridView grid, boolean forceRemeasure) {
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
        int gridW = grid != null ? grid.getWidth() : 0;
        int colW = effectiveColumnWidth(gridW, m.sidePadPx, m.columns, m.cellWidthPx);
        int padH = effectiveHorizontalPadding(colW, m.iconSizePx, m.density);
        if (cell.getPaddingLeft() != padH || cell.getPaddingTop() != m.padVPx
                || cell.getPaddingRight() != padH || cell.getPaddingBottom() != m.padVPx) {
            cell.setPadding(padH, m.padVPx, padH, m.padVPx);
        }
        int mw = cell.getMeasuredWidth();
        if (forceRemeasure || (mw > 0 && colW > 0 && Math.abs(mw - colW) > 1)) {
            cell.forceLayout();
        }
    }

    // --- ShareFold diagnostics (one group per sync, non-spamming) ---

    private static void armPreDrawLog(View picker, GridView grid, Metrics m, int seq) {
        if (picker == null || grid == null) return;
        GridLogState gst = gridLogFor(grid);
        if (gst.armedPreDrawSeq == seq) return;
        gst.armedPreDrawSeq = seq;
        final WeakReference<View> pickerRef = new WeakReference<>(picker);
        final WeakReference<GridView> gridRef = new WeakReference<>(grid);
        final ViewTreeObserver registeredVto = grid.getViewTreeObserver();
        if (registeredVto == null || !registeredVto.isAlive()) return;
        final ViewTreeObserver.OnPreDrawListener[] preDrawHolder = new ViewTreeObserver.OnPreDrawListener[1];
        final View.OnAttachStateChangeListener[] attachHolder = new View.OnAttachStateChangeListener[1];
        final Runnable detachListeners = () -> {
            ViewTreeObserver.OnPreDrawListener pd = preDrawHolder[0];
            if (pd != null) {
                preDrawHolder[0] = null;
                if (registeredVto.isAlive()) registeredVto.removeOnPreDrawListener(pd);
                GridView g = gridRef.get();
                if (g != null) {
                    ViewTreeObserver cur = g.getViewTreeObserver();
                    if (cur != null && cur != registeredVto && cur.isAlive()) {
                        cur.removeOnPreDrawListener(pd);
                    }
                }
            }
            View.OnAttachStateChangeListener al = attachHolder[0];
            if (al != null) {
                attachHolder[0] = null;
                GridView g = gridRef.get();
                if (g != null) g.removeOnAttachStateChangeListener(al);
            }
        };
        preDrawHolder[0] = () -> {
            detachListeners.run();
            View p = pickerRef.get();
            GridView g = gridRef.get();
            if (p != null && g != null) {
                Metrics latest = metricsFor(p, 0);
                logGridSnapshot("emo_preDraw", seq, p, g, latest);
            }
            return true;
        };
        attachHolder[0] = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) {
                detachListeners.run();
            }
        };
        grid.addOnAttachStateChangeListener(attachHolder[0]);
        registeredVto.addOnPreDrawListener(preDrawHolder[0]);
    }

    private static void logGridSnapshot(String event, int seq, View picker, GridView grid, Metrics m) {
        StringBuilder sb = new StringBuilder(240);
        sb.append(event)
                .append(" seq=").append(seq)
                .append(" d=").append(m.density)
                .append(" pickerW=").append(picker.getWidth())
                .append(" mW=").append(m.widthPx)
                .append(" targetCols=").append(m.columns)
                .append(" targetColW=").append(m.cellWidthPx)
                .append(" iconPx=").append(m.iconSizePx);
        if (grid != null) {
            sb.append(" grid=").append(hexId(grid))
                    .append(" gridW=").append(grid.getWidth())
                    .append(" cols=").append(grid.getNumColumns())
                    .append(" colW=").append(grid.getColumnWidth())
                    .append(" gPad=").append(grid.getPaddingLeft()).append(',')
                    .append(grid.getPaddingTop()).append(',')
                    .append(grid.getPaddingRight()).append(',')
                    .append(grid.getPaddingBottom())
                    .append(" lPad=").append(grid.getListPaddingLeft()).append(',')
                    .append(grid.getListPaddingRight())
                    .append(" gReq=").append(grid.isLayoutRequested())
                    .append(" n=").append(grid.getChildCount());
            if (grid.getChildCount() > 0) {
                sb.append(" c0=").append(describeCell(grid.getChildAt(0)));
            }
            if (grid.getChildCount() > 1) {
                sb.append(" c1=").append(describeCell(grid.getChildAt(1)));
            }
        } else {
            sb.append(" grid=null");
        }
        Log.i(LOG_TAG, sb.toString());
    }

    private static void logBindCell(int seq, View picker, GridView grid, ImageView cell,
                                    int position, boolean reused, Metrics m) {
        StringBuilder sb = new StringBuilder(220);
        sb.append("emo_bindCell")
                .append(" seq=").append(seq)
                .append(" pos=").append(position)
                .append(" reused=").append(reused)
                .append(" d=").append(m.density)
                .append(" pickerW=").append(picker.getWidth())
                .append(" grid=").append(hexId(grid))
                .append(" gridW=").append(grid.getWidth())
                .append(" cols=").append(m.columns).append('/').append(grid.getNumColumns())
                .append(" colW=").append(m.cellWidthPx).append('/').append(grid.getColumnWidth())
                .append(" gPad=").append(grid.getPaddingLeft()).append(',').append(grid.getPaddingRight())
                .append(" cell=").append(describeCell(cell));
        Log.i(LOG_TAG, sb.toString());
    }

    private static String describeCell(View cell) {
        if (cell == null) return "null";
        ViewGroup.LayoutParams lp = cell.getLayoutParams();
        String lpStr = lp == null ? "null" : (lp.width + "x" + lp.height);
        String drwStr = "none";
        if (cell instanceof ImageView) {
            Drawable d = ((ImageView) cell).getDrawable();
            if (d != null) {
                Rect b = d.getBounds();
                drwStr = b.left + "," + b.top + "," + b.right + "," + b.bottom
                        + "(" + d.getIntrinsicWidth() + "x" + d.getIntrinsicHeight() + ")";
            }
        }
        return hexId(cell)
                + "[lr=" + cell.getLeft() + ".." + cell.getRight()
                + ",mw/w=" + cell.getMeasuredWidth() + "/" + cell.getWidth()
                + ",lp=" + lpStr
                + ",pad=" + cell.getPaddingLeft() + "," + cell.getPaddingTop()
                + "," + cell.getPaddingRight() + "," + cell.getPaddingBottom()
                + ",req=" + cell.isLayoutRequested()
                + ",drw=" + drwStr + "]";
    }

    private static String hexId(Object o) {
        return Integer.toHexString(System.identityHashCode(o));
    }
}
