package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.util.AttributeSet;
import android.util.StateSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;

/**
 * Shared by the feed and both detail layouts. The holder still owns all input handling.
 * X-style quote: card-colored surface, a 1dp hairline and 12dp corners (media frames keep 8dp).
 */
public final class QuoteBlock extends LinearLayout {
    static final int RADIUS_DP = 12;
    // Idle surface stays transparent so the card color shows through.
    private final ColorDrawable surface = new ColorDrawable();
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF edge = new RectF();
    private static final int[] IDLE = {-android.R.attr.state_pressed, -android.R.attr.state_selected,
            -android.R.attr.state_focused};

    public QuoteBlock(Context context, AttributeSet attrs) {
        super(context,attrs);
        float density = getResources().getDisplayMetrics().density;
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(Math.max(1,Math.round(density)));
        setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                QuoteBlock quote = (QuoteBlock)view;
                outline.setRoundRect(quote.frameLeft(),0,view.getWidth()-quote.frameRight(),
                        view.getHeight(),radius(view));
            }
        });
        setClipToOutline(true);
        setBackground(getBackground());
    }

    static float radius(View view) { return RADIUS_DP * view.getResources().getDisplayMetrics().density; }

    /**
     * Detail pages lay the quote across the whole column and indent its content by the padding.
     * Draw the frame halfway into that padding so the hairline clears the screen edge and the
     * split divider, while the content stays exactly on the body text edge.
     */
    public static int frameInset(int padding) { return Math.max(0,padding)/2; }

    /** FeedRow already places the frame on the body view bounds; only detail pages need the inset. */
    private boolean feedRow() {
        return getParent() instanceof FeedRow && ((FeedRow)getParent()).installed();
    }
    private int frameLeft() { return feedRow() ? 0 : frameInset(getPaddingLeft()); }
    private int frameRight() { return feedRow() ? 0 : frameInset(getPaddingRight()); }

    @Override public void setBackground(Drawable original) {
        // Ag installs a theme selector after inflation. Keep its pressed/selected/focused states.
        if (surface==null || original==null) {
            super.setBackground(surface==null ? original : surface);
            return;
        }
        StateListDrawable states = new StateListDrawable();
        states.addState(IDLE,surface);
        states.addState(StateSet.WILD_CARD,original);
        super.setBackground(states);
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed,l,t,r,b);
        // The holder may rewrite the padding on bind and FeedRow installs after inflation.
        invalidateOutline();
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        // Inside the outline clip: inset by half the stroke so the whole line survives.
        float half = border.getStrokeWidth()/2f, r = radius(this);
        edge.set(frameLeft()+half,half,getWidth()-frameRight()-half,getHeight()-half);
        canvas.drawRoundRect(edge,r-half,r-half,border);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        MediaFrame.attachQuote(this);
    }

    void updateColor(int color) {
        if (border.getColor()==color) return;
        border.setColor(color);
        invalidate();
    }
}
