package com.hengye.share.ui.adaptive;

/** All dimensions use the same units. Pixel callers convert dp caps before calling. */
public final class MediaSizes {
    private MediaSizes() {}

    public static int heightLimit(int width, int height) {
        return Math.max(1, Math.round(Math.min(.7f * height, 4f * width / 3)));
    }

    public static int[] single(int width, int height, int sourceWidth, int sourceHeight) {
        double ratio = sourceWidth > 0 && sourceHeight > 0 ? (double) sourceHeight / sourceWidth : 1;
        int limit = heightLimit(width, height);
        if (ratio >= 3) return new int[]{Math.round(width * 2f / 3), limit};
        if (ratio > 1 && width * ratio > limit)
            return new int[]{Math.max(1, (int)Math.round(limit / ratio)), limit};
        return new int[]{width, Math.max(1, (int)Math.round(width * Math.max(.5, ratio)))};
    }

    public static boolean isLong(int width, int height) {
        return width > 0 && (long)height >= 3L*width;
    }

    public static int columns(int count) { return count == 2 || count == 4 ? 2 : 3; }
    public static int cell(int width, int count, int gap, int cap) {
        int cols = columns(count);
        return Math.max(0, ((count >= 5 ? Math.min(cap, width) : width) - gap * (cols - 1)) / cols);
    }

    public static float fit(int w, int h, int iw, int ih) {
        if (w <= 0 || h <= 0 || iw <= 0 || ih <= 0) return 0;
        return Math.min((float)w / iw, (float)h / ih);
    }

    public static float initial(int w, int h, int iw, int ih, int cap) {
        float fit = fit(w,h,iw,ih);
        if (fit == 0) return 0;
        if ((long)ih >= 3L * iw || (double)ih * w >= 2.0 * h * iw)
            return Math.max(fit, (float)Math.min(w,cap) / iw);
        return fit;
    }

    public static float maximum(float initial) { return Math.max(2, 3 * initial); }

    public static int videoHeight(int w, int h, float aspect) {
        if (!(aspect > 0)) aspect = 16f/9;
        return aspect < 1 ? heightLimit(w,h) : Math.max(1,Math.round(w/aspect));
    }
}
