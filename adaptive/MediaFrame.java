package com.hengye.share.ui.adaptive;

import android.graphics.*;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.content.Context;
import android.util.AttributeSet;
import java.util.WeakHashMap;

public final class MediaFrame {
    private static final WeakHashMap<View, MediaFrame> frames = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> dividers = new WeakHashMap<>();
    private static final WeakHashMap<QuoteBlock, Boolean> quotes = new WeakHashMap<>();
    private static boolean dark;
    private final Path clip = new Path();
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF edge = new RectF();
    private int left, top, width = -1, height;
    private float radius;

    private MediaFrame() {
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1);
    }
    public static void palette(int surface) {
        boolean next = Color.red(surface)*299 + Color.green(surface)*587 + Color.blue(surface)*114 < 128000;
        if (next == dark) return;
        dark = next;
        for (QuoteBlock quote : quotes.keySet()) quote.updateColor(quoteColor());
        for (View line : dividers.keySet()) line.setBackgroundColor(dividerColor());
        for (View view : frames.keySet()) {
            view.invalidate();
            if (view.getParent() instanceof View) ((View)view.getParent()).invalidate();
        }
    }
    public static int dividerColor(boolean dark) { return dark ? 0xff2b2930 : 0xffe6e1e5; }
    public static int dividerColor() { return dividerColor(dark); }
    /** X-style quote hairline over the card color: 12% black on light, 16% white on dark. */
    public static int quoteColor(boolean dark) { return dark ? 0x29ffffff : 0x1f000000; }
    private static int quoteColor() { return quoteColor(dark); }
    static void attachQuote(QuoteBlock quote) {
        quotes.put(quote,Boolean.TRUE);
        quote.updateColor(quoteColor());
    }
    static float radius(View view) { return 8 * view.getResources().getDisplayMetrics().density; }
    public static void plainDivider(View line) {
        dividers.remove(line);
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams)line.getLayoutParams();
        lp.setMarginStart(0);
        lp.setMarginEnd(0);
        line.setLayoutParams(lp);
    }

    public static void divider(View line, int surface) {
        palette(surface);
        dividers.put(line,Boolean.TRUE);
        line.setBackgroundColor(dividerColor());
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams)line.getLayoutParams();
        lp.height = 1;
        int margin = AdaptiveWindow.dp(line,16);
        View parent = (View)line.getParent();
        lp.setMarginStart(Math.max(0,margin - parent.getPaddingStart()));
        lp.setMarginEnd(Math.max(0,margin - parent.getPaddingEnd()));
        line.setLayoutParams(lp);
    }
    public static void begin(View view, Canvas canvas, boolean child) {
        beginBounds(view,canvas,child ? view.getLeft() : 0,child ? view.getTop() : 0,view.getWidth(),view.getHeight());
    }
    public static void beginCard(ViewGroup card, Canvas canvas) {
        View image = card.getChildAt(0);
        beginBounds(card,canvas,image.getLeft(),image.getTop(),image.getWidth(),image.getHeight());
    }
    private static void beginBounds(View view, Canvas canvas,int x,int y,int w,int h) {
        MediaFrame frame = frames.get(view);
        if (frame == null) { frame = new MediaFrame(); frames.put(view,frame); }
        float r = radius(view);
        if (frame.width != w || frame.height != h || frame.left != x || frame.top != y || frame.radius != r) {
            frame.left=x; frame.top=y; frame.width=w; frame.height=h; frame.radius=r;
            frame.clip.rewind();
            frame.clip.addRoundRect(x,y,x+w,y+h,r,r,Path.Direction.CW);
            frame.edge.set(x+.5f,y+.5f,x+w-.5f,y+h-.5f);
        }
        canvas.save();
        canvas.clipPath(frame.clip);
    }
    public static void finish(View view, Canvas canvas) {
        MediaFrame frame = frames.get(view);
        frame.stroke.setColor(dark ? 0x1fffffff : 0x1f000000);
        canvas.drawRoundRect(frame.edge,frame.radius-.5f,frame.radius-.5f,frame.stroke);
        canvas.restore();
    }

    public static final class Box extends FrameLayout {
        public Box(Context c, AttributeSet attrs) { super(c,attrs); setWillNotDraw(false); }
        @Override public void draw(Canvas canvas) {
            begin(this,canvas,false);
            super.draw(canvas);
            finish(this,canvas);
        }
    }
}
