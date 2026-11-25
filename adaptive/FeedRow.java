package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.Matrix;
import android.util.AttributeSet;
import android.view.*;
import android.widget.*;

/** kp is also embedded in detail pages. Only the feed factories enable this layout. */
public final class FeedRow extends LinearLayout {
    private LinearLayout header, actions, quote;
    private View headingBlock, text;
    private HomeFeed homeFeed;
    private ImageView more;
    private TextView secondary;
    private int column, ink, contentWidth=-1, rowInset=-1, hit, photoSize;
    private FeedColumns.RowBounds bounds;
    private boolean tinted;

    public FeedRow(Context c, AttributeSet attrs) { super(c,attrs); }
    private int dp(int n) { return AdaptiveWindow.dp(this,n); }
    private <T extends View> T named(String name) { return findViewById(AdaptiveWindow.id(this,name)); }

    public static void enable(View view) {
        if (view instanceof FeedRow) ((FeedRow)view).install();
    }

    private void install() {
        if (header != null) return;
        header = named("zt");
        // Mf can replace kj's sc padding for card rows before handing the view to us.
        int originalStart=dp(FeedColumns.BODY_INSET);
        if (header.getPaddingStart()!=originalStart)
            header.setPaddingRelative(originalStart,header.getPaddingTop(),header.getPaddingEnd(),header.getPaddingBottom());
        headingBlock = header;
        while (headingBlock.getParent()!=this) headingBlock=(View)headingBlock.getParent();
        column = dp(FeedColumns.AVATAR_COLUMN);
        actions = named("zp");
        quote = named("acu");
        text = named("an6");
        secondary = named("ajf");
        FrameLayout avatarBox = named("xc");
        View avatar = named("u9");
        int size = dp(FeedColumns.AVATAR), hit = dp(FeedColumns.AVATAR_TARGET);
        this.hit=hit;
        photoSize=size;
        FrameLayout.LayoutParams photo = (FrameLayout.LayoutParams)avatar.getLayoutParams();
        int top = photo.topMargin;
        photo.width = photo.height = size;
        photo.leftMargin = photo.topMargin = (hit-size)/2;
        LinearLayout.LayoutParams box = (LinearLayout.LayoutParams)avatarBox.getLayoutParams();
        box.width = box.height = hit;
        box.topMargin = Math.max(0,top-photo.topMargin);
        box.setMarginEnd(column-hit);
        avatarBox.setTouchDelegate(new TouchDelegate(new Rect(0,0,hit,hit),avatar));
        View badge = named("u_");
        FrameLayout.LayoutParams badgeParams = (FrameLayout.LayoutParams)badge.getLayoutParams();
        badgeParams.width = size;
        badgeParams.leftMargin = photo.leftMargin;
        badgeParams.topMargin = Math.max(0,badgeParams.topMargin-top+photo.topMargin);
        more = named("vj");
        View spacer = header.getChildAt(header.getChildCount()-1);
        if (spacer instanceof Space) spacer.setVisibility(GONE);
        // Bg already holds both buttons and Ag has registered the original click listeners.
        // Keep the optional favorite shortcut beside the overflow when enabled by the user.
        moveAction(named("v1"),top);
        moveAction(more,top);
        int icon = getResources().getIdentifier("abc_ic_menu_overflow_material","drawable",getContext().getPackageName());
        more.setImageResource(icon);
        int inset = (dp(FeedColumns.MORE_TARGET)-dp(FeedColumns.MORE_ICON))/2;
        more.setPadding(inset,inset,inset,inset);
        more.setScaleType(ImageView.ScaleType.MATRIX);
        // The bundled vector's rightmost painted point is x=14 in a 24-unit viewport.
        int iconSize=dp(FeedColumns.MORE_TARGET)-2*inset;
        Matrix matrix=new Matrix();
        matrix.setScale((float)iconSize/more.getDrawable().getIntrinsicWidth(),
                (float)iconSize/more.getDrawable().getIntrinsicHeight());
        matrix.postTranslate(iconSize*(1f-14f/24f),0);
        more.setImageMatrix(matrix);
        more.setCropToPadding(true);
        LayoutParams overflow=(LayoutParams)more.getLayoutParams();
        overflow.setMarginEnd(header.getPaddingStart()-inset-header.getPaddingEnd());
        actions.setWeightSum(6);
        if (isAttachedToWindow()) registerList();
        requestLayout();
    }

    private void moveAction(ImageView button,int top) {
        actions.removeView(button);
        int target = dp(FeedColumns.MORE_TARGET);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(target,target);
        lp.topMargin = Math.max(0,top-dp(4));
        header.addView(button,lp);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (header==null) return;
        registerList();
    }
    private void registerList() {
        boolean registered=false;
        for (ViewParent p=getParent();p instanceof ViewGroup;p=p.getParent()) {
            if (!registered && HomeFeed.isRecycler((View)p)) {
                FeedColumns.install((ViewGroup)p);
                registered=true;
            }
            if (p instanceof HomeFeed) {
                homeFeed=(HomeFeed)p;
                homeFeed.addRow(this);
                break;
            }
        }
    }
    @Override protected void onDetachedFromWindow() {
        if (homeFeed!=null) {
            homeFeed.removeRow(this);
            homeFeed=null;
        }
        super.onDetachedFromWindow();
    }
    int bodyOffset() { return getPaddingLeft()+header.getPaddingStart()+column; }
    /** Only feed factories install the row; detail pages keep kp's original geometry. */
    boolean installed() { return header!=null; }

    private static void horizontalMargins(View v,int start,int end) {
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams)v.getLayoutParams();
        if (FeedColumns.needsMargins(lp.getMarginStart(),lp.getMarginEnd(),lp.leftMargin,lp.rightMargin,start,end)) {
            lp.setMarginStart(start);
            lp.setMarginEnd(end);
            // supportsRtl="false": compat resolution leaves defined physical margins in place,
            // including values written by Sy after a recycled row inflated a stub.
            lp.leftMargin=start;
            lp.rightMargin=end;
            lp.resolveLayoutDirection(v.getLayoutDirection());
        }
    }

    private void bodyChild(View child) {
        int start=bounds.start, end=contentWidth-bounds.end;
        if (child==quote || child==text || child instanceof TextView) {
            start-=child.getPaddingStart();
            end-=child.getPaddingEnd();
        }
        horizontalMargins(child,Math.max(0,start),Math.max(0,end));
    }
    @Override protected void onMeasure(int w,int h) {
        if (header!=null) {
            int width=MeasureSpec.getSize(w)-getPaddingLeft()-getPaddingRight();
            int inset=header.getPaddingStart();
            if (width!=contentWidth || inset!=rowInset || bounds==null) {
                contentWidth=width;
                rowInset=inset;
                bounds=FeedColumns.rowBounds(width,inset,column,hit,photoSize);
            }
            for (int i=0;i<getChildCount();i++) {
                View child=getChildAt(i);
                if (child!=headingBlock) bodyChild(child);
            }
            // Ag optionally wraps the pinned banner and header together with a decorative image.
            if (header.getParent()!=this) {
                ViewGroup group=(ViewGroup)header.getParent();
                for (int i=0;i<group.getChildCount();i++)
                    if (group.getChildAt(i)!=header) bodyChild(group.getChildAt(i));
            }
            int color=secondary.getCurrentTextColor();
            if (!tinted || color!=ink) {
                more.setImageTintList(ColorStateList.valueOf(color));
                tinted=true;
                ink=color;
            }
        }
        super.onMeasure(w,h);
    }
}
