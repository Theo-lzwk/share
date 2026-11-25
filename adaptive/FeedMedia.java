package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;

public final class FeedMedia {
    private FeedMedia() {}
    static int windowHeight(View v) {
        return AdaptiveWindow.dp(v, AdaptiveWindow.window(v)[1]);
    }

    public static int[] single(ImageView v, int spec, int iw, int ih) {
        Drawable d = v.getDrawable();
        if ((iw <= 0 || ih <= 0) && d != null) {
            iw = d.getIntrinsicWidth();
            ih = d.getIntrinsicHeight();
        }
        ImageView.ScaleType type = iw > 0 && ih >= 3L * iw ? ImageView.ScaleType.MATRIX :
                iw > 0 && 2L * ih < iw ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER;
        if (v.getScaleType() != type) v.setScaleType(type);
        int[] size = MediaSizes.single(View.MeasureSpec.getSize(spec),windowHeight(v),iw,ih);
        if (type == ImageView.ScaleType.MATRIX && d != null && d.getIntrinsicWidth() > 0 && d.getIntrinsicHeight() > 0) {
            float scale = Math.max((float)size[0]/d.getIntrinsicWidth(), (float)size[1]/d.getIntrinsicHeight());
            Matrix matrix = new Matrix();
            matrix.setScale(scale,scale);
            matrix.postTranslate((size[0]-scale*d.getIntrinsicWidth())/2,0);
            v.setImageMatrix(matrix);
        }
        return size;
    }

    public static void longBadge(ImageView v, Canvas canvas) {
        int id = v.getResources().getIdentifier("afd","string",v.getContext().getPackageName());
        if (id == 0) return;
        String label = v.getResources().getString(id);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(AdaptiveWindow.dp(v,12));
        int pad = AdaptiveWindow.dp(v,4);
        float x = v.getWidth()-paint.measureText(label)-2*pad, y = v.getHeight();
        paint.setColor(0xb0000000);
        canvas.drawRect(x,y-paint.getTextSize()-2*pad,v.getWidth(),y,paint);
        paint.setColor(Color.WHITE);
        canvas.drawText(label,x+pad,y-pad,paint);
    }

    public static int[] measureGrid(ViewGroup grid, int spec, int count) {
        count = Math.min(count, grid.getChildCount());
        int gap = AdaptiveWindow.dp(grid,4);
        int cols = MediaSizes.columns(count);
        int cell = gridCell(grid,View.MeasureSpec.getSize(spec),count,gap);
        int exact = View.MeasureSpec.makeMeasureSpec(cell, View.MeasureSpec.EXACTLY);
        int rows = (count + cols - 1) / cols;
        for (int i=0; i<count; i++) grid.getChildAt(i).measure(exact,exact);
        return new int[]{Math.min(count,cols)*(cell+gap)-(count>0 ? gap : 0),
                rows*(cell+gap)-(rows>0 ? gap : 0)};
    }

    public static void layoutGrid(ViewGroup grid, int count) {
        count = Math.min(count, grid.getChildCount());
        int cols = MediaSizes.columns(count), gap = AdaptiveWindow.dp(grid,4);
        for (int i=0; i<count; i++) {
            View child = grid.getChildAt(i);
            int cell = child.getMeasuredWidth();
            int x = (i%cols)*(cell+gap), y = (i/cols)*(cell+gap);
            child.layout(x,y,x+cell,y+cell);
        }
    }

    public static int gridCell(View grid, int w, int count, int gap) {
        return MediaSizes.cell(w,count,gap,AdaptiveWindow.dp(grid,480));
    }

    public static int videoSpec(View v, int widthSpec, float aspect) {
        return View.MeasureSpec.makeMeasureSpec(MediaSizes.videoHeight(View.MeasureSpec.getSize(widthSpec),
                windowHeight(v),aspect),View.MeasureSpec.EXACTLY);
    }

    public static void insetControls(View controls) {
        if (controls == null) return;
        int l=controls.getPaddingLeft(), t=controls.getPaddingTop(), r=controls.getPaddingRight(), b=controls.getPaddingBottom();
        controls.setOnApplyWindowInsetsListener((v,insets) -> {
            int left=insets.getSystemWindowInsetLeft(), top=insets.getSystemWindowInsetTop();
            int right=insets.getSystemWindowInsetRight(), bottom=insets.getSystemWindowInsetBottom();
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars() |
                        android.view.WindowInsets.Type.displayCutout());
                left=bars.left; top=bars.top; right=bars.right; bottom=bars.bottom;
            }
            v.setPadding(l+left,t+top,r+right,b+bottom);
            return insets;
        });
        controls.requestApplyInsets();
    }

    public static int[] fitWithin(int width, int height, int maxWidth) {
        if (width <= 0 || height <= 0 || maxWidth <= 0 || width <= maxWidth) return new int[]{width, height};
        int scaledHeight = Math.max(1, Math.round((float) height * maxWidth / width));
        return new int[]{maxWidth, scaledHeight};
    }

    public static int clampCommentImageWidth(View view, int requestedWidth) {
        if (requestedWidth <= 0) return requestedWidth;
        int available = availableCommentWidth(view, true);
        return available > 0 ? Math.min(requestedWidth, available) : requestedWidth;
    }

    public static int[] constrainSingle(ImageView view, int widthSpec, int measuredWidth, int measuredHeight) {
        if (view == null || measuredWidth <= 0 || measuredHeight <= 0) return null;
        int maxWidth = availableCommentWidth(view, false);
        int specMode = View.MeasureSpec.getMode(widthSpec);
        int specSize = View.MeasureSpec.getSize(widthSpec);
        if (specMode == View.MeasureSpec.AT_MOST && specSize > 0) {
            maxWidth = maxWidth > 0 ? Math.min(maxWidth, specSize) : specSize;
        }
        if (maxWidth <= 0) return null;
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        int targetW = lp != null && lp.width > 0 ? lp.width : measuredWidth;
        int targetH = lp != null && lp.height > 0 ? lp.height : measuredHeight;
        if (targetW <= maxWidth && measuredWidth <= maxWidth) return null;
        return fitWithin(targetW, targetH, maxWidth);
    }

    private static int horizontalMargins(View view) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) return 0;
        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
        return Math.max(0, mlp.leftMargin) + Math.max(0, mlp.rightMargin);
    }

    private static int availableCommentWidth(View view, boolean allowActivityFallback) {
        if (view == null) return 0;
        int insets = horizontalMargins(view);
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            View anc = (View) parent;
            if (anc instanceof DetailLayout) {
                int w = ((DetailLayout) anc).commentsWidth();
                if (w > 0) return Math.max(0, w - insets);
            }
            insets += anc.getPaddingLeft() + anc.getPaddingRight();
            if (HomeFeed.isRecycler(anc)) {
                int w = anc.getMeasuredWidth() > 0 ? anc.getMeasuredWidth() : anc.getWidth();
                if (w > 0) return Math.max(0, w - insets);
            }
            insets += horizontalMargins(anc);
            parent = anc.getParent();
        }
        if (allowActivityFallback) {
            Context ctx = view.getContext();
            while (ctx instanceof ContextWrapper && !(ctx instanceof Activity)) {
                ctx = ((ContextWrapper) ctx).getBaseContext();
            }
            if (ctx instanceof Activity) {
                DetailLayout detail = DetailLayout.findDetail(((Activity) ctx).findViewById(android.R.id.content));
                if (detail != null) {
                    int w = detail.commentsWidth();
                    if (w > 0) return Math.max(0, w - insets);
                }
            }
        }
        return 0;
    }
}
