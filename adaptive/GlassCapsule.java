package com.hengye.share.ui.adaptive;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;

/** Captures only the feed sibling. Neither navigation controls nor the FAB enter the blur. */
public final class GlassCapsule extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private Path menuShape;
    private int menuRadius;
    private boolean topBar, galleryButton, comment;
    private int fallbackAlpha = 255;
    private final RectF edge = new RectF();
    private final float density;
    private boolean dark, capsule, blur;
    private int surface;
    private Backdrop backdrop;
    private boolean drawnWithBackdrop;
    private Shader stroke;

    private GlassCapsule(View view) { density = view.getResources().getDisplayMetrics().density; }

    public static void apply(View view, boolean dark) {
        GlassCapsule glass = view.getBackground() instanceof GlassCapsule
                ? (GlassCapsule)view.getBackground() : new GlassCapsule(view);
        if (glass != view.getBackground()) view.setBackground(glass);
        if (glass.dark != dark) {
            glass.dark = dark;
            glass.onBoundsChange(glass.getBounds());
            glass.invalidateSelf();
        }
    }

    void configure(View view, boolean capsule, boolean enabled, int surface) {
        configure(view, null, capsule, enabled, surface);
    }

    private void configure(View view, View host, boolean capsule, boolean enabled, int surface) {
        boolean accelerated = view.isHardwareAccelerated() || (host != null && host.isHardwareAccelerated());
        enabled &= Build.VERSION.SDK_INT >= 31 && accelerated;
        if (this.capsule == capsule && blur == enabled && this.surface == surface) return;
        this.capsule = capsule;
        this.surface = surface;
        blur = enabled;
        if (!blur) {
            backdrop = null;
            drawnWithBackdrop = false;
        }
        view.setElevation(0);
        view.setClipToOutline(true);
        view.invalidateOutline();
        invalidateSelf();
    }

    static int commentTint(boolean dark) { return dark ? 0xb81c2226 : 0xb8f2f3f5; }

    void configureComment(View view, boolean dark) {
        configureComment(view, null, dark);
    }

    void configureComment(View view, View host, boolean dark) {
        comment = true;
        configure(view,host,true,true,commentTint(dark));
    }

    void configureSearch(View view, boolean enabled, boolean dark) {
        comment = true;
        configure(view,null,true,enabled,commentTint(dark));
    }

    void configureGalleryButton(View view, boolean blur) {
        galleryButton = true;
        fallbackAlpha = 179;
        configure(view,true,blur,0xff2b2b2b);
    }

    void configureTop(View view, boolean enabled, int surface) {
        topBar = true;
        configure(view, false, enabled, surface);
    }

    void configureMenu(View view, boolean enabled, int surface, int radius) {
        if (menuShape == null || radius != menuRadius) {
            menuShape = new Path();
            menuRadius = radius;
            onBoundsChange(getBounds());
            view.invalidateOutline();
        }
        fallbackAlpha = enabled ? 217 : 255;
        configureTop(view,enabled,surface);
    }

    public static void clipShape(Canvas c, Path path, float left, float top, float right, float bottom, float radius) {
        path.rewind();
        path.addRoundRect(left,top,right,bottom,radius,radius,Path.Direction.CW);
        c.clipPath(path);
    }

    void capture(View source, View bar, long frame) {
        capture(source, bar, null, frame);
    }

    void capture(View source, View target, View overlayHost, long frame) {
        View visibilityHost = overlayHost != null ? overlayHost : target;
        if (!blur || !visibilityHost.isShown() || target.getWidth() == 0 || target.getHeight() == 0) return;
        if (backdrop == null) backdrop = new Backdrop(density);
        if (backdrop.capture(source, target, overlayHost, frame, comment) && !drawnWithBackdrop) {
            invalidateSelf();
            target.invalidate();
            if (overlayHost != null) overlayHost.invalidate();
        }
    }

    private static final class Backdrop {
        private final RenderNode node = new RenderNode("Share navigation backdrop");
        private final int[] sourcePos = new int[2], barPos = new int[2];
        private final int border;
        private Bitmap buffer;
        private Canvas offscreen;
        private boolean hardwareContent;
        private final Paint sampler = new Paint(Paint.FILTER_BITMAP_FLAG);
        private long lastFrame = -1;
        Backdrop(float density) {
            float radius = 24*density/4;
            border = (int)Math.ceil(radius*2);
            node.setRenderEffect(RenderEffect.createBlurEffect(radius,radius,Shader.TileMode.CLAMP));
        }
        boolean capture(View source, View target, View overlayHost, long frame, boolean scrollSource) {
            if (lastFrame == frame) return false;
            lastFrame = frame;
            int w = (target.getWidth()+3)/4 + 2*border, h = (target.getHeight()+3)/4 + 2*border;
            node.setPosition(0,0,w,h);
            source.getLocationOnScreen(sourcePos);
            if (overlayHost != null) {
                overlayHost.getLocationOnScreen(barPos);
                barPos[0] += Math.round(target.getX());
                barPos[1] += Math.round(target.getY());
            } else {
                target.getLocationOnScreen(barPos);
            }
            if (scrollSource) { sourcePos[0] -= source.getScrollX(); sourcePos[1] -= source.getScrollY(); }
            if (!hardwareContent) {
                if (buffer == null || buffer.getWidth()!=w || buffer.getHeight()!=h) {
                    buffer = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
                    offscreen = new Canvas(buffer);
                }
                buffer.eraseColor(Color.TRANSPARENT);
                try {
                    recordFeed(offscreen,source);
                } catch (IllegalArgumentException | IllegalStateException unsupported) {
                    // Hardware-backed images cannot always be drawn onto a software bitmap.
                    hardwareContent = true;
                    buffer = null;
                    offscreen = null;
                }
            }
            Canvas c = node.beginRecording(w,h);
            try {
                if (hardwareContent) recordFeed(c,source);
                else c.drawBitmap(buffer,null,nodeBounds(w,h),sampler);
            } finally { node.endRecording(); }
            return true;
        }
        private final Rect sampleBounds = new Rect();
        private Rect nodeBounds(int width,int height) {
            sampleBounds.set(0,0,width,height);
            return sampleBounds;
        }
        void recordFeed(Canvas c, View source) {
            c.save();
            try {
                c.translate(border,border);
                c.scale(.25f,.25f);
                c.translate(sourcePos[0]-barPos[0],sourcePos[1]-barPos[1]);
                source.draw(c);
            } finally { c.restore(); }
        }
        void draw(Canvas c) {
            c.save();
            c.scale(4,4);
            c.translate(-border,-border);
            c.drawRenderNode(node);
            c.restore();
        }
    }

    @Override protected void onBoundsChange(Rect b) {
        if (menuShape != null) {
            GroupMenu.cardEdge(menuShape,b.left,b.top,b.right,b.bottom,menuRadius);
            menuShape.close();
        }
        edge.set(b);
        edge.inset(density/2,density/2);
        stroke = new LinearGradient(0,0,0,Math.max(1,b.height()),
                dark ? 0x2effffff : 0x8cffffff, dark ? 0x0affffff : 0x14ffffff, Shader.TileMode.CLAMP);
    }
    @Override public void getOutline(Outline outline) {
        if (menuShape != null && !getBounds().isEmpty()) outline.setConvexPath(menuShape);
        else outline.setRoundRect(getBounds(), capsule ? getBounds().height()/2f : 0);
    }
    @Override public void draw(Canvas c) {
        int saved = c.save();
        Rect b = getBounds();
        float r = capsule ? b.height()/2f : 0;
        if (menuShape != null) c.clipPath(menuShape);
        else clipShape(c,clip,b.left,b.top,b.right,b.bottom,r);
        boolean sampled = blur && backdrop != null && c.isHardwareAccelerated();
        if (sampled) backdrop.draw(c);
        if (sampled) drawnWithBackdrop = true;
        int rgb = sampled && (capsule || topBar) ? (dark ? 0x1f2b2f : 0xffffff) : surface & 0xffffff;
        int opacity = sampled ? (capsule || topBar ? (galleryButton ? (dark ? 148 : 158) : 135) : 217) : fallbackAlpha;
        paint.setColor(comment && sampled ? surface : rgb | opacity << 24);
        c.drawRoundRect(b.left,b.top,b.right,b.bottom,r,r,paint);
        if (capsule) {
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(density);
            paint.setShader(stroke);
            c.drawRoundRect(edge,r,r,paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
        } else if (menuShape == null) {
            paint.setColor(BarColors.ruleColor(dark));
            float y = topBar ? b.bottom-BarColors.ruleWidth(density) : b.top;
            c.drawRect(b.left,y,b.right,y+BarColors.ruleWidth(density),paint);
        }
        c.restoreToCount(saved);
    }
    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
