package com.hengye.share.ui.adaptive;

import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import java.util.WeakHashMap;

public final class PhotoZoom {
    public interface Controls {
        void fitCenter();
        void setMinimumScale(float value);
        void setMediumScale(float value);
        void setMaximumScale(float value);
        void setMinDoubleTabScale(float value);
        void setMaxDoubleTapScale(float value);
        void scaleAt(float value, float x, float y);
    }

    public static float[] levels(int w, int h, int iw, int ih, int cap) {
        float fit = MediaSizes.fit(w,h,iw,ih);
        if (fit == 0) return null;
        float initial = MediaSizes.initial(w,h,iw,ih,cap);
        float max = MediaSizes.maximum(initial)/fit;
        float start = initial/fit;
        return new float[]{start, max, initial > fit ? start : Math.min(max,2.5f)};
    }

    private static final WeakHashMap<ImageView,PhotoZoom> bindings = new WeakHashMap<>();
    private int iw, ih, width, height;
    private boolean dirty;

    public static void configure(ImageView image, int iw, int ih) {
        if (!(image instanceof Controls)) return;
        PhotoZoom state = bindings.get(image);
        if (state == null) {
            state = new PhotoZoom();
            bindings.put(image,state);
            final PhotoZoom binding = state;
            image.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> {
                if (r-l != or-ol || b-t != ob-ot) image.post(() -> binding.apply(image));
            });
        }
        state.iw = iw;
        state.ih = ih;
        state.dirty = true;
        final PhotoZoom updated = state;
        image.post(() -> updated.apply(image));
    }

    private void apply(ImageView image) {
        int w = image.getWidth() - image.getPaddingLeft() - image.getPaddingRight();
        int h = image.getHeight() - image.getPaddingTop() - image.getPaddingBottom();
        Drawable drawable = image.getDrawable();
        if (w <= 0 || h <= 0 || drawable == null) return;
        if (!dirty && width == w && height == h) return;
        int limit = AdaptiveWindow.window(image)[2] >= 600 ? AdaptiveWindow.dp(image,640) : w;
        float[] levels = levels(w,h,iw,ih,limit);
        if (levels == null) return;
        width = w;
        height = h;
        dirty = false;
        Controls controls = (Controls)image;
        controls.fitCenter();
        controls.setMediumScale(1);
        controls.setMinimumScale(1);
        controls.setMaximumScale(levels[1]);
        controls.setMinDoubleTabScale(1);
        controls.setMaxDoubleTapScale(levels[2]);
        controls.scaleAt(levels[0],w/2f,0);
    }
}
