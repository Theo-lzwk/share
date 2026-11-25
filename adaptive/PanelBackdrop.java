package com.hengye.share.ui.adaptive;

import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Handler;
import android.os.Looper;
import android.view.*;

/** One quick-publish panel, sampling the underlying detail window in window coordinates. */
final class PanelBackdrop implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
    private final View panel, tools;
    private final Window source;
    private final Drawable original, originalTools;
    private final boolean dark;
    private final Rect region = new Rect(), requested = new Rect();
    private final int[] position = new int[2];
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean pending, closed;
    private int ime = -1, generation, sourceWidth, sourceHeight;

    static void install(View panel, Window source, int surface) {
        View tools = panel.findViewById(AdaptiveWindow.id(panel,"a1l"));
        if (tools != null) new PanelBackdrop(panel,tools,source,surface);
    }

    private PanelBackdrop(View panel, View tools, Window source, int surface) {
        this.panel = panel;
        this.tools = tools;
        this.source = source;
        original = panel.getBackground();
        originalTools = tools.getBackground();
        dark = 299*Color.red(surface) + 587*Color.green(surface) + 114*Color.blue(surface) < 128000;
        panel.setTag(panel.getId(),this);
        panel.addOnAttachStateChangeListener(this);
        panel.getViewTreeObserver().addOnPreDrawListener(this);
    }

    private boolean locate() {
        View decor = source.peekDecorView();
        if (!SplitPreference.prefs(panel.getContext()).getBoolean("glass_effect",true)
                || !panel.isHardwareAccelerated() || decor == null || !decor.isAttachedToWindow()
                || decor.getDisplay() == null || panel.getDisplay() == null
                || decor.getDisplay().getDisplayId() != panel.getDisplay().getDisplayId()
                || (source.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) return false;
        panel.getLocationOnScreen(position);
        region.set(position[0],position[1],position[0]+panel.getWidth(),position[1]+panel.getHeight());
        decor.getLocationOnScreen(position);
        region.offset(-position[0],-position[1]);
        if (region.isEmpty() || region.left < 0 || region.top < 0 ||
                region.right > decor.getWidth() || region.bottom > decor.getHeight()) return false;
        decor.getLocationInWindow(position);
        region.offset(position[0],position[1]);
        return true;
    }

    private void restore() {
        if (panel.getBackground() != original) {
            panel.setBackground(original);
            tools.setBackground(originalTools);
        }
    }

    public boolean onPreDraw() {
        if (!locate()) {
            if (!requested.isEmpty()) { generation++; requested.setEmpty(); restore(); }
            return true;
        }
        WindowInsets insets = panel.getRootWindowInsets();
        int nextIme = insets == null ? 0 : insets.getInsets(WindowInsets.Type.ime()).bottom;
        View decor = source.getDecorView();
        if (!region.equals(requested) || ime != nextIme || sourceWidth != decor.getWidth()
                || sourceHeight != decor.getHeight()) {
            restore();
            if (pending) { generation++; requested.setEmpty(); return true; }
            requested.set(region);
            ime = nextIme;
            sourceWidth = decor.getWidth();
            sourceHeight = decor.getHeight();
            capture(++generation);
        }
        return true;
    }

    private void capture(int ticket) {
        Bitmap image = Bitmap.createBitmap((region.width()+3)/4,(region.height()+3)/4,Bitmap.Config.ARGB_8888);
        pending = true;
        try {
            PixelCopy.request(source,new Rect(region),image,result -> {
                pending = false;
                if (closed) return;
                if (ticket != generation || !locate() || !region.equals(requested)) {
                    requested.setEmpty();
                    panel.invalidate();
                    return;
                }
                if (result != PixelCopy.SUCCESS) return;
                panel.setBackground(new Frost(image, panel, dark));
                tools.setBackgroundColor(dark ? 0xb82a343a : 0xb8e2e4e8);
            },handler);
        } catch (IllegalArgumentException unavailable) {
            pending = false;
        }
    }

    void close() {
        closed = true;
        panel.removeOnAttachStateChangeListener(this);
        panel.getViewTreeObserver().removeOnPreDrawListener(this);
        panel.setTag(panel.getId(),null);
        restore();
    }

    public void onViewAttachedToWindow(View view) {}
    public void onViewDetachedFromWindow(View view) { close(); }

    private static final class Frost extends Drawable {
        final RenderNode node = new RenderNode("Share comment panel");
        final Paint tint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path shape = new Path();
        final float[] corners;
        final int width, height;
        Frost(Bitmap image, View panel, boolean dark) {
            width = image.getWidth();
            height = image.getHeight();
            float density = panel.getResources().getDisplayMetrics().density;
            float r = 12*density;
            corners = new float[]{r,r,r,r,0,0,0,0};
            node.setPosition(0,0,width,height);
            node.setRenderEffect(RenderEffect.createBlurEffect(6*density,6*density,Shader.TileMode.CLAMP));
            Canvas record = node.beginRecording();
            try { record.drawBitmap(image,null,new Rect(0,0,width,height),new Paint(Paint.FILTER_BITMAP_FLAG)); }
            finally { node.endRecording(); }
            tint.setColor(GlassCapsule.commentTint(dark));
        }
        @Override protected void onBoundsChange(Rect bounds) {
            shape.reset();
            shape.addRoundRect(new RectF(bounds),corners,Path.Direction.CW);
        }
        @Override public void draw(Canvas canvas) {
            int save = canvas.save();
            canvas.clipPath(shape);
            if (canvas.isHardwareAccelerated()) {
                Rect bounds = getBounds();
                canvas.translate(bounds.left,bounds.top);
                canvas.scale(bounds.width()/(float)width,bounds.height()/(float)height);
                canvas.drawRenderNode(node);
                canvas.drawColor(tint.getColor());
            } else canvas.drawColor(tint.getColor() | 0xff000000);
            canvas.restoreToCount(save);
        }
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
