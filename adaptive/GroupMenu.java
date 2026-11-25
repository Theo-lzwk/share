package com.hengye.share.ui.adaptive;

import android.content.res.ColorStateList;
import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** The popup keeps the original group lists, scroll position and dismiss animation. */
public final class GroupMenu {
    /** Returns card left and width. Inputs use one coordinate space (dp in tests, px on device). */
    public static int[] bounds(int windowWidth, int columnLeft, int columnWidth, int gutter, int limit) {
        int left = Math.max(0, Math.min(columnLeft, windowWidth));
        int available = Math.max(0, Math.min(windowWidth-left, columnWidth));
        int margin = Math.min(gutter, available/2);
        return new int[]{left+margin, Math.min(limit, available-2*margin)};
    }

    public static int columns(float gridWidthDp) {
        return Math.max(3,Math.min(6,(int)(gridWidthDp / 88)));
    }

    public static int gridColumns(View grid, int cardWidth) {
        View container = (View)grid.getParent();
        int width = cardWidth - container.getPaddingLeft() - container.getPaddingRight()
                - grid.getPaddingLeft() - grid.getPaddingRight();
        return columns(width / grid.getResources().getDisplayMetrics().density);
    }

    public static float slideOffset(int height, float revealed) {
        return (revealed-1f)*height;
    }

    public static boolean containsCard(float x, float y, int w, int h, float radius) {
        if (x < 0 || x >= w || y < 0 || y >= h) return false;
        float r = Math.min(radius,Math.min(w/2f,h/2f));
        float dy = Math.max(0,y-(h-r));
        float dx = x-Math.max(r,Math.min(w-r,x));
        return dx*dx+dy*dy <= r*r;
    }

    // Open at the top for stroking. Close the same contour for fills, clips and outlines.
    static void cardEdge(Path path,float l,float t,float r,float b,float radius) {
        float corner = Math.max(0,Math.min(radius,Math.min(r-l,b-t)/2f));
        float d = 2*corner;
        path.rewind();
        path.moveTo(l,t);
        path.lineTo(l,b-corner);
        path.arcTo(l,b-d,l+d,b,180,-90,false);
        path.lineTo(r-corner,b);
        path.arcTo(r-d,b-d,r,b,90,-90,false);
        path.lineTo(r,t);
    }

    public static void slide(View content, boolean show, long durationMs) {
        for (ViewParent p = content.getParent(); p != null; p = p.getParent()) {
            if (p instanceof Shell) {
                ((Shell)p).slide(show,durationMs);
                return;
            }
        }
        // An unwrapped popup still owns only its original scrolling content.
        if (show) content.setTranslationY(-content.getHeight());
        content.animate().translationY(show ? 0 : -content.getHeight()).setDuration(durationMs).start();
    }

    public static int show(PopupWindow popup, View anchor) {
        HomeLayout home = anchor.getRootView().findViewById(AdaptiveWindow.id(anchor,"acr"));
        View column = home.menuColumn();
        int[] pos = new int[2];
        column.getLocationInWindow(pos);
        int windowWidth = AdaptiveWindow.dp(anchor,AdaptiveWindow.window(anchor)[0]);
        int[] card = bounds(windowWidth,pos[0],column.getWidth(),AdaptiveWindow.dp(anchor,12),
                AdaptiveWindow.dp(anchor,400));
        anchor.getLocationInWindow(pos);
        int anchorX = pos[0];
        Shell shell;
        if (popup.getContentView() instanceof Shell) shell = (Shell)popup.getContentView();
        else {
            shell = new Shell(home,popup,(FrameLayout)popup.getContentView());
            popup.setContentView(shell);
        }
        int pad = shell.shadow.pad;
        int left = Math.min(pad,card[0]);
        int right = Math.min(pad,windowWidth-card[0]-card[1]);
        int top = Math.min(pad,anchor.getHeight());
        Rect visible = new Rect();
        anchor.getWindowVisibleDisplayFrame(visible);
        anchor.getLocationOnScreen(pos);
        shell.maxHeight = Math.max(top+1,visible.bottom-pos[1]-anchor.getHeight()+top);
        shell.setPadding(left,top,right,Math.min(pad,(shell.maxHeight-top)/4));
        popup.setWidth(card[1]+left+right);
        popup.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popup.setFocusable(true);
        popup.setOutsideTouchable(true);
        popup.showAsDropDown(anchor,card[0]-left-anchorX,-top,Gravity.LEFT);
        return card[1];
    }

    private static final class Shell extends FrameLayout {
        final HomeLayout home;
        final PopupWindow popup;
        final CapsuleShadow shadow;
        final Card card;
        final int labelId;
        int maxHeight, windowWidth, windowHeight;
        boolean closing;
        float revealed;
        ValueAnimator motion;
        final ViewTreeObserver.OnPreDrawListener refresh = this::refresh;
        final ViewTreeObserver.OnGlobalLayoutListener labels;

        Shell(HomeLayout home, PopupWindow popup, FrameLayout original) {
            super(home.getContext());
            this.home = home;
            this.popup = popup;
            labelId = AdaptiveWindow.id(original,"ank");
            // Keep the mask attached so its animator still delivers the original dismiss callback.
            View mask = original.getChildAt(0);
            mask.setBackground(null);
            mask.setOnClickListener(null);
            mask.setClickable(false);
            mask.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            mask.setLayoutParams(new LayoutParams(1,1));
            original.getChildAt(1).setBackground(null);
            setClipToPadding(false);
            shadow = new CapsuleShadow(getContext());
            shadow.setMenuRadius(AdaptiveWindow.dp(home,16));
            addView(shadow,new LayoutParams(0,0));
            card = new Card(home);
            card.addView(original,new LayoutParams(-1,-2));
            addView(card,new LayoutParams(-1,-2));
            setOnClickListener(v -> popup.dismiss());
            // A keyboard-focused shell otherwise paints a rectangle across the shadow gutters.
            if (android.os.Build.VERSION.SDK_INT >= 26) setDefaultFocusHighlightEnabled(false);
            card.setClickable(true);
            labels = () -> styleLabels(card);
        }

        void styleLabels(View v) {
            if (v.getId()==labelId && v instanceof TextView && !(v.getBackground() instanceof Chip)) {
                v.setBackground(new Chip((TextView)v));
            } else if (v instanceof ViewGroup) {
                ViewGroup group = (ViewGroup)v;
                for (int i=0;i<group.getChildCount();i++) styleLabels(group.getChildAt(i));
            }
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            closing = false;
            revealed = 0;
            windowWidth = home.getRootView().getWidth();
            windowHeight = home.getRootView().getHeight();
            getViewTreeObserver().addOnGlobalLayoutListener(labels);
            home.getViewTreeObserver().addOnPreDrawListener(refresh);
        }
        @Override protected void onDetachedFromWindow() {
            if (motion != null) motion.cancel();
            getViewTreeObserver().removeOnGlobalLayoutListener(labels);
            if (home.getViewTreeObserver().isAlive()) home.getViewTreeObserver().removeOnPreDrawListener(refresh);
            super.onDetachedFromWindow();
        }
        void slide(boolean show,long durationMs) {
            if (motion != null) motion.cancel();
            motion = ValueAnimator.ofFloat(revealed,show ? 1f : 0f);
            motion.setDuration(durationMs);
            motion.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            motion.addUpdateListener(a -> {
                revealed = (Float)a.getAnimatedValue();
                positionCard();
            });
            motion.start();
        }

        void positionCard() {
            card.setTranslationY(slideOffset(card.getHeight(),revealed));
            shadow.follow(card,true,card.dark());
            card.invalidate(); // Re-record the backdrop at the translated screen position.
            invalidate();
        }

        @Override protected void dispatchDraw(Canvas canvas) {
            if (revealed <= 0) return;
            int save = canvas.save();
            canvas.clipRect(0,card.getTop(),getWidth(),card.getY()+card.getHeight()+revealed*shadow.pad);
            super.dispatchDraw(canvas);
            canvas.restoreToCount(save);
        }
        boolean refresh() {
            if (home.getRootView().getWidth()!=windowWidth || home.getRootView().getHeight()!=windowHeight) {
                if (!closing) { closing = true; popup.dismiss(); }
            } else {
                card.refreshGlass();
                shadow.follow(card,true,card.dark());
                card.invalidate();
            }
            return true;
        }
        @Override protected void onMeasure(int w,int h) {
            int available = MeasureSpec.getMode(h)==MeasureSpec.UNSPECIFIED ? maxHeight :
                    Math.min(maxHeight,MeasureSpec.getSize(h));
            super.onMeasure(w,MeasureSpec.makeMeasureSpec(available,MeasureSpec.AT_MOST));
            shadow.measure(MeasureSpec.makeMeasureSpec(card.getMeasuredWidth()+2*shadow.pad,MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(card.getMeasuredHeight()+2*shadow.pad,MeasureSpec.EXACTLY));
        }
        @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
            super.onLayout(changed,l,t,r,b);
            positionCard();
        }
        @Override public boolean onInterceptTouchEvent(android.view.MotionEvent event) {
            if (event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN) {
                if (event.getY() < card.getTop() || !containsCard(event.getX()-card.getX(),
                        event.getY()-card.getY(),card.getWidth(),card.getHeight(),card.radius)) return true;
            }
            return super.onInterceptTouchEvent(event);
        }
    }

    private static final class Chip extends RippleDrawable {
        Chip(TextView label) {
            super(ColorStateList.valueOf((label.getCurrentTextColor() & 0xffffff) | 0x38000000),
                    states(label),null);
        }
        private static StateListDrawable states(TextView label) {
            int rgb = label.getCurrentTextColor() & 0xffffff;
            GradientDrawable active = shape(rgb | 0x38000000);
            StateListDrawable states = new StateListDrawable();
            states.addState(new int[]{android.R.attr.state_selected},active);
            states.addState(new int[]{android.R.attr.state_activated},shape(rgb | 0x38000000));
            states.addState(new int[0],shape(rgb | 0x15000000));
            return states;
        }
        private static GradientDrawable shape(int color) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(color);
            shape.setCornerRadius(10000);
            return shape;
        }
    }

    private static final class Card extends FrameLayout {
        final HomeLayout home;
        final Path path = new Path();
        final Path stroke = new Path();
        final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int radius;
        final GlassCapsule glass;
        private int surface;
        private boolean configured, blur;
        Card(HomeLayout home) {
            super(home.getContext());
            this.home = home;
            radius = AdaptiveWindow.dp(this,16);
            border.setStyle(Paint.Style.STROKE);
            border.setStrokeWidth(1);
            setWillNotDraw(false);
            GlassCapsule.apply(this,dark());
            glass = (GlassCapsule)getBackground();
        }
        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            refreshGlass();
        }
        void refreshGlass() {
            int color = home.menuSurface();
            boolean enabled = home.menuBlur() && isHardwareAccelerated() && android.os.Build.VERSION.SDK_INT >= 31;
            if (configured && surface==color && blur==enabled) return;
            configured = true;
            surface = color;
            blur = enabled;
            boolean night = dark();
            GlassCapsule.apply(this,night);
            glass.configureMenu(this,enabled,color,radius);
            border.setColor(night ? 0x38ffffff : 0x24000000);
        }
        boolean dark() {
            int c = home.menuSurface();
            return Color.red(c)*299+Color.green(c)*587+Color.blue(c)*114 < 128000;
        }
        @Override protected void onSizeChanged(int w,int h,int oldW,int oldH) {
            super.onSizeChanged(w,h,oldW,oldH);
            cardEdge(path,0,0,w,h,radius);
            path.close();
            cardEdge(stroke,.5f,0,w-.5f,h-.5f,radius-.5f);
        }
        @Override public void draw(Canvas canvas) {
            int saved = canvas.save();
            canvas.clipPath(path);
            glass.capture(home.menuBackdrop(),this,getDrawingTime());
            super.draw(canvas);
            canvas.drawPath(stroke,border);
            canvas.restoreToCount(saved);
        }
    }
}
