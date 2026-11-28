package com.hengye.share.ui.adaptive;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import java.util.WeakHashMap;

/** Responsive inner-screen grid, rounded tiles, and compact delete badge for GridGalleryEditorView. */
public final class PublishLayout {
    public static final int OUTER_COLUMNS = 3;
    public static final int INNER_MIN_TILE_DP = 96;
    public static final int INNER_MAX_TILE_DP = 120;
    public static final int TILE_GAP_DP = 5;
    public static final int INNER_END_PADDING_DP = 5;
    public static final int INNER_CORNER_DP = 8;
    public static final int INNER_DELETE_BADGE_DP = 22;
    public static final int INNER_DELETE_TOUCH_DP = 36;
    public static final int INNER_DELETE_INSET_DP = 5;
    public static final int MIN_INNER_WIDTH_DP = 360;

    private static final WeakHashMap<View, GridSpec> CACHED = new WeakHashMap<>();
    private static final WeakHashMap<View, int[]> BASE_PADDING = new WeakHashMap<>();
    private static final WeakHashMap<View, OriginalDeleteState> ORIGINAL_DELETE = new WeakHashMap<>();
    private static final WeakHashMap<View, Drawable> ORIGINAL_ADD_BG = new WeakHashMap<>();

    public static final class GridSpec {
        public final int widthPx;
        public final int swDp;
        public final boolean inner;
        public final int columns;
        public final int cellWidthPx;
        public final int tileSidePx;
        public final int endPaddingPx;
        public final int cornerPx;
        public final int deleteSizePx;
        public final int deleteBadgePx;

        GridSpec(int widthPx, int swDp, boolean inner, int columns, int cellWidthPx, int tileSidePx,
                 int endPaddingPx, int cornerPx, int deleteSizePx, int deleteBadgePx) {
            this.widthPx = widthPx;
            this.swDp = swDp;
            this.inner = inner;
            this.columns = columns;
            this.cellWidthPx = cellWidthPx;
            this.tileSidePx = tileSidePx;
            this.endPaddingPx = endPaddingPx;
            this.cornerPx = cornerPx;
            this.deleteSizePx = deleteSizePx;
            this.deleteBadgePx = deleteBadgePx;
        }
    }

    private static final class OriginalDeleteState {
        final Drawable background;
        final Drawable image;
        final ImageView.ScaleType scaleType;
        final int padLeft, padTop, padRight, padBottom;
        final CharSequence contentDescription;

        OriginalDeleteState(ImageView view) {
            this.background = view.getBackground();
            this.image = view.getDrawable();
            this.scaleType = view.getScaleType();
            this.padLeft = view.getPaddingLeft();
            this.padTop = view.getPaddingTop();
            this.padRight = view.getPaddingRight();
            this.padBottom = view.getPaddingBottom();
            this.contentDescription = view.getContentDescription();
        }
    }

    public static boolean isInnerMode(int widthPx, int swDp, float density) {
        float d = density > 0f ? density : 1f;
        int widthDp = Math.round(widthPx / d);
        return AdaptiveWindow.useRail(swDp) && widthDp >= MIN_INNER_WIDTH_DP;
    }

    public static GridSpec computeGrid(int widthPx, int swDp, float density) {
        float d = density > 0f ? density : 1f;
        int gapPx = Math.round(TILE_GAP_DP * d);
        boolean inner = isInnerMode(widthPx, swDp, d);
        if (!inner) {
            int cellWidthPx = widthPx > 0 ? Math.max(1, widthPx / OUTER_COLUMNS) : Math.round(120 * d);
            int tileSidePx = Math.max(1, cellWidthPx - gapPx);
            int deleteSizePx = Math.max(1, cellWidthPx / 4);
            return new GridSpec(widthPx, swDp, false, OUTER_COLUMNS, cellWidthPx, tileSidePx,
                    0, 0, deleteSizePx, deleteSizePx);
        }
        int endPaddingPx = Math.round(INNER_END_PADDING_DP * d);
        int effectivePx = Math.max(1, widthPx - endPaddingPx);
        int maxCellPx = Math.max(1, Math.round((INNER_MAX_TILE_DP + TILE_GAP_DP) * d));
        int columns = Math.max(OUTER_COLUMNS, (effectivePx + maxCellPx - 1) / maxCellPx);
        int cellWidthPx = Math.max(1, effectivePx / columns);
        int tileSidePx = Math.max(1, cellWidthPx - gapPx);
        int cornerPx = Math.round(INNER_CORNER_DP * d);
        int deleteSizePx = Math.round(INNER_DELETE_TOUCH_DP * d);
        int deleteBadgePx = Math.round(INNER_DELETE_BADGE_DP * d);
        return new GridSpec(widthPx, swDp, true, columns, cellWidthPx, tileSidePx,
                endPaddingPx, cornerPx, deleteSizePx, deleteBadgePx);
    }

    private static int resolveWidthPx(View grid, int explicitWidthPx) {
        if (explicitWidthPx > 0) return explicitWidthPx;
        if (grid == null) return 0;
        int actual = grid.getWidth();
        if (actual > 0) return actual;
        float d = grid.getResources().getDisplayMetrics().density;
        int[] win = AdaptiveWindow.window(grid);
        int basePx = win[0] > 0
                ? Math.round(win[0] * d)
                : grid.getResources().getDisplayMetrics().widthPixels;
        ViewGroup.LayoutParams lp = grid.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            basePx = Math.max(1, basePx - mlp.leftMargin - mlp.rightMargin);
        }
        return basePx;
    }

    private static int resolveSwDp(View grid) {
        if (grid == null) return 0;
        int[] win = AdaptiveWindow.window(grid);
        if (win[2] > 0) return win[2];
        android.util.DisplayMetrics dm = grid.getResources().getDisplayMetrics();
        float d = dm.density > 0f ? dm.density : 1f;
        return Math.round(Math.min(dm.widthPixels, dm.heightPixels) / d);
    }

    private static GridSpec specFor(View grid, int explicitWidthPx) {
        if (grid == null) return computeGrid(explicitWidthPx, 0, 1f);
        float d = grid.getResources().getDisplayMetrics().density;
        int widthPx = resolveWidthPx(grid, explicitWidthPx);
        int swDp = resolveSwDp(grid);
        GridSpec cached = CACHED.get(grid);
        if (cached != null && cached.widthPx == widthPx && cached.swDp == swDp) return cached;
        GridSpec next = computeGrid(widthPx, swDp, d);
        CACHED.put(grid, next);
        return next;
    }

    public static int[] syncGrid(ViewGroup grid, View addFooter, int widthPx, boolean previewMode) {
        if (grid == null) return null;
        GridSpec spec = specFor(grid, widthPx);
        int[] base = BASE_PADDING.get(grid);
        if (base == null) {
            base = new int[]{
                    grid.getPaddingLeft(), grid.getPaddingTop(),
                    grid.getPaddingRight(), grid.getPaddingBottom()
            };
            BASE_PADDING.put(grid, base);
        }
        int targetRight = base[2] + spec.endPaddingPx;
        if (grid.getPaddingRight() != targetRight) {
            grid.setPadding(base[0], base[1], targetRight, base[3]);
        }
        if (addFooter != null) {
            applyAddTile(addFooter, spec);
        }
        int imageId = AdaptiveWindow.id(grid, "d3");
        int deleteId = AdaptiveWindow.id(grid, "d5");
        for (int i = 0; i < grid.getChildCount(); i++) {
            View child = grid.getChildAt(i);
            if (child == addFooter) {
                applyAddTile(child, spec);
                continue;
            }
            View image = imageId != 0 ? child.findViewById(imageId) : null;
            View deleteBtn = deleteId != 0 ? child.findViewById(deleteId) : null;
            if (image != null || deleteBtn != null) {
                applyPhotoItem(image, deleteBtn, spec, previewMode);
            }
        }
        if (grid.isInLayout()) {
            grid.post(grid::requestLayout);
        }
        return new int[]{spec.columns, spec.cellWidthPx};
    }

    public static void stylePhotoItem(View grid, View imageView, View deleteBtn, boolean previewMode) {
        if (grid == null) return;
        GridSpec spec = specFor(grid, 0);
        applyPhotoItem(imageView, deleteBtn, spec, previewMode);
    }

    public static void styleAddTile(View grid, View addFooter) {
        if (grid == null || addFooter == null) return;
        GridSpec spec = specFor(grid, 0);
        applyAddTile(addFooter, spec);
    }

    private static void applyPhotoItem(View imageView, View deleteBtn, GridSpec spec, boolean previewMode) {
        if (imageView != null && imageView.getParent() instanceof View) {
            View container = (View) imageView.getParent();
            applyRoundedContainer(container, spec.inner ? spec.cornerPx : 0);
        }
        if (deleteBtn instanceof ImageView && !previewMode) {
            applyDeleteButton((ImageView) deleteBtn, spec);
        }
    }

    private static void applyRoundedContainer(View container, int cornerPx) {
        if (cornerPx > 0) {
            ViewOutlineProvider current = container.getOutlineProvider();
            if (!(current instanceof PaddedRoundRectOutline)
                    || ((PaddedRoundRectOutline) current).radiusPx != cornerPx) {
                container.setOutlineProvider(new PaddedRoundRectOutline(cornerPx));
            }
            if (!container.getClipToOutline()) {
                container.setClipToOutline(true);
            }
        } else {
            if (container.getClipToOutline()) {
                container.setClipToOutline(false);
            }
            if (container.getOutlineProvider() instanceof PaddedRoundRectOutline) {
                container.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            }
        }
    }

    private static void applyDeleteButton(ImageView deleteBtn, GridSpec spec) {
        OriginalDeleteState original = ORIGINAL_DELETE.get(deleteBtn);
        if (original == null) {
            original = new OriginalDeleteState(deleteBtn);
            ORIGINAL_DELETE.put(deleteBtn, original);
        }
        ViewGroup.LayoutParams lp = deleteBtn.getLayoutParams();
        if (lp != null && (lp.width != spec.deleteSizePx || lp.height != spec.deleteSizePx)) {
            lp.width = spec.deleteSizePx;
            lp.height = spec.deleteSizePx;
            deleteBtn.setLayoutParams(lp);
        }
        float d = deleteBtn.getResources().getDisplayMetrics().density;
        if (spec.inner) {
            if (deleteBtn.getBackground() != null) {
                deleteBtn.setBackground(null);
            }
            if (deleteBtn.getPaddingLeft() != 0 || deleteBtn.getPaddingTop() != 0
                    || deleteBtn.getPaddingRight() != 0 || deleteBtn.getPaddingBottom() != 0) {
                deleteBtn.setPadding(0, 0, 0, 0);
            }
            if (deleteBtn.getScaleType() != ImageView.ScaleType.FIT_XY) {
                deleteBtn.setScaleType(ImageView.ScaleType.FIT_XY);
            }
            if (!(deleteBtn.getDrawable() instanceof CloseBadgeDrawable)) {
                deleteBtn.setImageDrawable(new CloseBadgeDrawable(d));
            }
            if (deleteBtn.getContentDescription() == null) {
                deleteBtn.setContentDescription("删除图片");
            }
        } else {
            if (deleteBtn.getBackground() != original.background) {
                deleteBtn.setBackground(original.background);
            }
            if (deleteBtn.getDrawable() != original.image) {
                deleteBtn.setImageDrawable(original.image);
            }
            if (deleteBtn.getScaleType() != original.scaleType) {
                deleteBtn.setScaleType(original.scaleType);
            }
            if (deleteBtn.getPaddingLeft() != original.padLeft || deleteBtn.getPaddingTop() != original.padTop
                    || deleteBtn.getPaddingRight() != original.padRight || deleteBtn.getPaddingBottom() != original.padBottom) {
                deleteBtn.setPadding(original.padLeft, original.padTop, original.padRight, original.padBottom);
            }
            deleteBtn.setContentDescription(original.contentDescription);
        }
    }

    private static void applyAddTile(View addFooter, GridSpec spec) {
        if (!(addFooter instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) addFooter;
        if (group.getChildCount() == 0) return;
        View innerBox = group.getChildAt(0);
        if (!ORIGINAL_ADD_BG.containsKey(innerBox)) {
            ORIGINAL_ADD_BG.put(innerBox, innerBox.getBackground());
        }
        if (spec.inner) {
            if (!(innerBox.getBackground() instanceof AddTileDrawable)) {
                float d = innerBox.getResources().getDisplayMetrics().density;
                innerBox.setBackground(new AddTileDrawable(d));
            }
        } else {
            Drawable orig = ORIGINAL_ADD_BG.get(innerBox);
            if (innerBox.getBackground() != orig) {
                innerBox.setBackground(orig);
            }
        }
    }

    private static final class PaddedRoundRectOutline extends ViewOutlineProvider {
        final int radiusPx;

        PaddedRoundRectOutline(int radiusPx) {
            this.radiusPx = radiusPx;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            int left = view.getPaddingLeft();
            int top = view.getPaddingTop();
            int right = Math.max(left, view.getWidth() - view.getPaddingRight());
            int bottom = Math.max(top, view.getHeight() - view.getPaddingBottom());
            outline.setRoundRect(left, top, right, bottom, radiusPx);
        }
    }

    /** Translucent dark circular badge with white X positioned in the top-right of a 36dp+ hit box. */
    private static final class CloseBadgeDrawable extends Drawable {
        private final float density;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint crossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        CloseBadgeDrawable(float density) {
            this.density = density > 0f ? density : 1f;
            fillPaint.setStyle(Paint.Style.FILL);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(0.75f * this.density);
            ringPaint.setColor(0x33ffffff);
            crossPaint.setStyle(Paint.Style.STROKE);
            crossPaint.setColor(0xffffffff);
            crossPaint.setStrokeWidth(1.75f * this.density);
            crossPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean next = false;
            if (state != null) {
                for (int s : state) {
                    if (s == android.R.attr.state_pressed) {
                        next = true;
                        break;
                    }
                }
            }
            if (next != pressed) {
                pressed = next;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float radius = (INNER_DELETE_BADGE_DP * density) * 0.5f;
            float inset = INNER_DELETE_INSET_DP * density;
            float cx = Math.max(b.left + radius, b.right - inset - radius);
            float cy = Math.min(b.bottom - radius, b.top + inset + radius);
            fillPaint.setColor(pressed ? 0xcc000000 : 0x99000000);
            canvas.drawCircle(cx, cy, radius, fillPaint);
            canvas.drawCircle(cx, cy, radius - ringPaint.getStrokeWidth() * 0.5f, ringPaint);
            float arm = radius * 0.38f;
            canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, crossPaint);
            canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, crossPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            ringPaint.setAlpha(alpha);
            crossPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            crossPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** 8dp rounded dashed-outline '+' tile matching the inner-screen thumbnail corner radius. */
    private static final class AddTileDrawable extends Drawable {
        private final float density;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint plusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean pressed;

        AddTileDrawable(float density) {
            this.density = density > 0f ? density : 1f;
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeWidth(1.25f * this.density);
            strokePaint.setPathEffect(new DashPathEffect(
                    new float[]{5f * this.density, 4f * this.density}, 0f));
            plusPaint.setStyle(Paint.Style.STROKE);
            plusPaint.setStrokeWidth(1.8f * this.density);
            plusPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean next = false;
            if (state != null) {
                for (int s : state) {
                    if (s == android.R.attr.state_pressed || s == android.R.attr.state_focused) {
                        next = true;
                        break;
                    }
                }
            }
            if (next != pressed) {
                pressed = next;
                invalidateSelf();
                return true;
            }
            return false;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            boolean dark = !BarColors.light(BarColors.surface());
            fillPaint.setColor(dark
                    ? (pressed ? 0x24ffffff : 0x10ffffff)
                    : (pressed ? 0x18000000 : 0x08000000));
            int lineColor = dark ? 0x5cffffff : 0x4d000000;
            strokePaint.setColor(lineColor);
            plusPaint.setColor(dark ? 0x80ffffff : 0x66000000);
            float halfStroke = strokePaint.getStrokeWidth() * 0.5f;
            rect.set(b.left + halfStroke, b.top + halfStroke, b.right - halfStroke, b.bottom - halfStroke);
            float radius = INNER_CORNER_DP * density;
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            canvas.drawRoundRect(rect, radius, radius, strokePaint);
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float arm = Math.min(b.width(), b.height()) * 0.14f;
            canvas.drawLine(cx - arm, cy, cx + arm, cy, plusPaint);
            canvas.drawLine(cx, cy - arm, cx, cy + arm, plusPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            strokePaint.setAlpha(alpha);
            plusPaint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
            plusPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
