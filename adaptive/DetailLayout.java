package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.*;
import android.widget.*;
import java.lang.reflect.Method;

public final class DetailLayout extends LinearLayout implements AdaptiveWindow.Listener, BarColors.Target {
    public interface PinActions { void pinActions(boolean value); }
    public interface CommentTabs { void selectComments(); int surfaceColor(); }

    private View body, comments, actions, stub, tabs;
    private LinearLayout header, article;
    private DetailControls controls;
    private View commentGlass;
    private CapsuleShadow commentShadow;
    private boolean night, themeKnown, suppressed;
    private int originalActionVisibility;
    private final ViewTreeObserver.OnPreDrawListener drawGlass = this::updateGlass;

    public static void commentTheme(View bar, boolean dark) {
        if (bar.getParent() == null) {
            bar.post(() -> { if (bar.getParent() != null) commentTheme(bar,dark); });
            return;
        }
        if (!(bar.getParent() instanceof ViewGroup)) return;
        DetailLayout layout = findDetail((ViewGroup)bar.getParent());
        if (layout == null) return;
        layout.night = dark;
        layout.themeKnown = true;
    }

    int setCapsuleSuppressed(boolean value) {
        if (actions == null || value == suppressed) return -1;
        suppressed = value;
        if (suppressed) {
            originalActionVisibility = actions.getVisibility();
            actions.setVisibility(INVISIBLE);
            removeCommentGlass();
        } else {
            actions.setVisibility(originalActionVisibility);
        }
        invalidate();
        return originalActionVisibility;
    }

    private void removeCommentGlass() {
        if (commentGlass == null) return;
        getOverlay().remove(commentGlass);
        getOverlay().remove(commentShadow);
        commentGlass = null;
        commentShadow = null;
    }

    private boolean updateGlass() {
        if (capable) syncCommentsRefreshState(null);
        if (suppressed) {
            if (actions.getVisibility() == VISIBLE) actions.setVisibility(INVISIBLE);
            return true;
        }
        if (actions == null || !themeKnown) return true;
        boolean enabled = android.os.Build.VERSION.SDK_INT >= 31 && actions.isHardwareAccelerated()
                && actions.isShown() && SplitPreference.prefs(getContext()).getBoolean("glass_effect",true);
        if (actions.getBackground() == null) return true;
        int alpha = enabled ? 0 : 255;
        if (actions.getBackground().getAlpha() != alpha) actions.getBackground().setAlpha(alpha);
        float elevation = enabled ? 0 : dp(6);
        if (actions.getElevation() != elevation) actions.setElevation(elevation);
        if (!enabled) {
            removeCommentGlass();
            return true;
        }
        if (commentGlass == null) {
            commentShadow = new CapsuleShadow(getContext());
            commentGlass = new View(getContext());
            getOverlay().add(commentShadow);
            getOverlay().add(commentGlass);
        }
        int x = Math.round(actions.getX()-getX()), y = Math.round(actions.getY()-getY());
        int w = actions.getWidth(), h = actions.getHeight(), pad = commentShadow.pad;
        commentGlass.layout(x,y,x+w,y+h);
        commentGlass.setAlpha(actions.getAlpha());
        commentShadow.layout(0,0,w+2*pad,h+2*pad);
        commentShadow.follow(commentGlass,true,night);
        GlassCapsule.apply(commentGlass,night);
        GlassCapsule glass = (GlassCapsule)commentGlass.getBackground();
        glass.configureComment(commentGlass,this,night);
        glass.capture(capable ? reader : comments,commentGlass,this,getDrawingTime());
        return true;
    }
    private CommentTabs commentTabs;
    private ScrollView reader;
    private ViewGroup commentPager;
    private View activeScrollChild;
    private Method scrollUpChildSetter;
    private boolean scrollUpChildResolved;
    private final Paint dividerPaint = new Paint();
    private float splitRatio;
    private ViewGroup.LayoutParams originalBodyParams;
    private int[] windowSize;
    private int topInset, restoreScroll = -1;
    private boolean capable, collapsed, trackingTabs;
    private int actionWidth, actionStart, actionEnd;
    private boolean actionUpdatePosted;
    private final Runnable applyActionBounds = () -> {
        actionUpdatePosted = false;
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams)actions.getLayoutParams();
        if (actionBoundsMatch(lp)) return;
        lp.width = actionWidth;
        lp.leftMargin = actionStart;
        lp.rightMargin = actionEnd;
        lp.setMarginStart(actionStart);
        lp.setMarginEnd(actionEnd);
        actions.setLayoutParams(lp);
    };
    private final android.content.SharedPreferences.OnSharedPreferenceChangeListener ratioChanged =
            (prefs, name) -> { if ("fold_split_mode".equals(name)) requestLayout(); };
    private final Rect tabBounds = new Rect();
    private final int[] location = new int[2];
    private final GestureDetector fling;

    public DetailLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        fling = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onFling(MotionEvent down, MotionEvent up, float vx, float vy) {
                if (vx <= dp(1000) || vx <= Math.abs(vy)) return false;
                collapse(true);
                return true;
            }
        });
    }

    public static boolean preferTabbedDetail(Context c) {
        int[] size = AdaptiveWindow.window(c);
        return AdaptiveWindow.useRail(size[2])
                || c.getPackageManager().hasSystemFeature("android.hardware.sensor.hinge_angle")
                || AdaptiveWindow.canSplit(size[0], size[1], .5f);
    }

    public void onWindowChanged(AdaptiveWindow.Mode mode, int w, int h, int sw) {
        windowSize = new int[]{w,h,sw};
        requestLayout();
    }

    private int dp(int value) { return AdaptiveWindow.dp(this, value); }

    static DetailLayout findDetail(View root) {
        if (root instanceof DetailLayout) return (DetailLayout)root;
        if (root instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup)root;
            for (int i = 0; i < parent.getChildCount(); i++) {
                DetailLayout child = findDetail(parent.getChildAt(i));
                if (child != null) return child;
            }
        }
        return null;
    }

    int commentsWidth() {
        if (comments == null) return 0;
        int w = comments.getMeasuredWidth();
        if (w <= 0) w = comments.getWidth();
        if (w > 0) return w;
        int total = getMeasuredWidth();
        if (total <= 0) total = getWidth();
        if (total <= 0) total = AdaptiveWindow.dp(this, AdaptiveWindow.window(this)[0]);
        if (total <= 0) return 0;
        int[] size = windowSize != null ? windowSize : AdaptiveWindow.window(this);
        float ratio = splitRatio > 0 ? splitRatio
                : SplitPreference.ratio(SplitPreference.mode(getContext()), size[0], size[1]);
        boolean split = reader != null && ratio > 0 && !collapsed;
        if (split) return Math.max(0, total - leftPaneWidth(total, ratio, true));
        int margin = dp(24);
        int gutter = size[0] < 600 ? 0 : Math.max(margin, (total - dp(640)) / 2);
        return Math.max(0, total - 2 * gutter);
    }

    public static boolean key(Activity a, KeyEvent e) {
        if (!e.hasNoModifiers()) return false;
        DetailLayout layout = findDetail(a.findViewById(android.R.id.content));
        if (layout == null) return false;
        boolean escape = e.getKeyCode() == KeyEvent.KEYCODE_ESCAPE;
        if (!escape && (e.getKeyCode() != KeyEvent.KEYCODE_C || !layout.capable
                || a.getCurrentFocus() instanceof EditText)) return false;
        if (e.getAction() == KeyEvent.ACTION_UP && !e.isCanceled()) {
            if (escape && (!layout.capable || layout.collapsed)) a.onBackPressed();
            else layout.collapse(!layout.collapsed);
        }
        return true;
    }

    public static boolean openComments(View source) {
        return openComments(source,0);
    }

    public static boolean openComments(View source, int commentCount) {
        DetailLayout layout = findDetail(source.getRootView());
        if (layout == null || !layout.capable) return false;
        if (!layout.collapsed && commentCount == 0) return false;
        View parent = source;
        while (parent != null && parent != layout.actions && parent != layout.body) {
            parent = parent.getParent() instanceof View ? (View)parent.getParent() : null;
        }
        if (parent == null) return false;
        if (layout.collapsed) layout.collapse(false);
        if (layout.commentTabs != null) layout.commentTabs.selectComments();
        return true;
    }

    public static void syncCommentNestedScroll(Activity activity, View list, boolean enabled) {
        if (list == null) return;
        DetailLayout layout = activity == null ? null : findDetail(activity.findViewById(android.R.id.content));
        if (layout != null && layout.capable) {
            if (!list.isNestedScrollingEnabled()) list.setNestedScrollingEnabled(true);
            layout.syncCommentsRefreshState(list);
            return;
        }
        list.setNestedScrollingEnabled(enabled);
    }

    public static int activePagerChildIndex(int scrollX, int viewportStart, int viewportWidth, int[] lefts, int[] rights) {
        if (lefts == null || rights == null || lefts.length == 0 || lefts.length != rights.length) return -1;
        int center = scrollX + viewportStart + viewportWidth / 2;
        int best = -1;
        int bestDist = Integer.MAX_VALUE;
        for (int i = 0; i < lefts.length; i++) {
            int left = lefts[i], right = rights[i];
            if (right <= left) continue;
            if (center >= left && center < right) return i;
            int childCenter = left + (right - left) / 2;
            int dist = Math.abs(childCenter - center);
            if (dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return best;
    }

    private static ViewGroup findViewPager(View root) {
        if (root == null) return null;
        if (root instanceof ViewGroup && AdaptiveWindow.isClass(root, "androidx.viewpager.widget.ViewPager")) {
            return (ViewGroup) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                ViewGroup found = findViewPager(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View findRecyclerView(View root) {
        if (root == null) return null;
        if (AdaptiveWindow.isClass(root, "androidx.recyclerview.widget.RecyclerView")) return root;
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findRecyclerView(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private void setCommentsScrollUpChild(View child) {
        if (comments == null) return;
        if (!scrollUpChildResolved) {
            scrollUpChildResolved = true;
            try {
                scrollUpChildSetter = comments.getClass().getMethod("setScrollUpChild", View.class);
            } catch (Exception ignored) {
                scrollUpChildSetter = null;
            }
        }
        if (scrollUpChildSetter == null || child == activeScrollChild) return;
        try {
            scrollUpChildSetter.invoke(comments, child);
            activeScrollChild = child;
        } catch (Exception ignored) {
        }
    }

    private void syncCommentsRefreshState(View fallbackList) {
        if (!capable) {
            setCommentsScrollUpChild(null);
            return;
        }
        if (comments == null) return;
        if (commentPager == null || !commentPager.isAttachedToWindow()) {
            commentPager = findViewPager(comments);
        }
        View activeList = null;
        if (commentPager != null) {
            int count = commentPager.getChildCount();
            if (count > 0) {
                int[] lefts = new int[count];
                int[] rights = new int[count];
                for (int i = 0; i < count; i++) {
                    View page = commentPager.getChildAt(i);
                    lefts[i] = page.getLeft();
                    rights[i] = page.getRight();
                    View pageList = findRecyclerView(page);
                    if (pageList != null && !pageList.isNestedScrollingEnabled()) {
                        pageList.setNestedScrollingEnabled(true);
                    }
                }
                int viewportStart = commentPager.getPaddingLeft();
                int viewportWidth = Math.max(0, commentPager.getWidth() - viewportStart - commentPager.getPaddingRight());
                int activeIndex = activePagerChildIndex(commentPager.getScrollX(), viewportStart, viewportWidth, lefts, rights);
                if (activeIndex >= 0 && activeIndex < count) {
                    activeList = findRecyclerView(commentPager.getChildAt(activeIndex));
                }
            }
        }
        if (activeList == null) activeList = fallbackList;
        if (activeList != null && !activeList.isNestedScrollingEnabled()) {
            activeList.setNestedScrollingEnabled(true);
        }
        setCommentsScrollUpChild(activeList);
    }

    public static void installMenu(Activity activity, Menu menu) {
        DetailLayout detail = findDetail(activity.findViewById(android.R.id.content));
        if (detail == null) return;
        if (detail.controls != null) BarColors.forget(detail.controls);
        detail.controls = new DetailControls(activity,menu,detail);
        if (detail.isAttachedToWindow()) BarColors.watch(detail.controls);
        detail.controls.update();
    }

    public static int leftPaneWidth(int totalWidth, float ratio, boolean split) {
        return split && ratio > 0 ? Math.round((totalWidth - AdaptiveWindow.SPLIT_LAYOUT_DIVIDER_PX) * ratio) : totalWidth;
    }

    public static int dividerX(int totalWidth, float ratio, boolean split) {
        if (!split || ratio <= 0 || totalWidth <= 0) return -1;
        return Math.min(totalWidth - 1, Math.max(0, leftPaneWidth(totalWidth, ratio, true)));
    }

    boolean canCollapse() { return capable; }
    boolean isCollapsed() { return collapsed; }

    void collapse(boolean value) {
        collapsed = value;
        requestLayout();
        invalidate();
    }

    @Override public void refreshBarPalette() {
        if (commentTabs != null) MediaFrame.palette(commentTabs.surfaceColor());
        invalidate();
    }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        comments = getChildAt(0);
        body = findViewById(AdaptiveWindow.id(this, "pv"));
        if (body == null) return;
        header = (LinearLayout)body.getParent();
        originalBodyParams = body.getLayoutParams();
        tabs = findViewById(AdaptiveWindow.id(this, "aeq"));
        reader = new ScrollView(getContext());
        reader.setClipToPadding(false);
        reader.setFillViewport(true);
        Context owner = getContext();
        while (owner instanceof android.content.ContextWrapper && !(owner instanceof Activity))
            owner = ((android.content.ContextWrapper)owner).getBaseContext();
        if (owner instanceof CommentTabs) commentTabs = (CommentTabs)owner;
        article = new LinearLayout(getContext());
        article.setOrientation(VERTICAL);
        reader.addView(article, new FrameLayout.LayoutParams(-1,-2));
        stub = new View(getContext());
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (commentTabs != null) MediaFrame.palette(commentTabs.surfaceColor());
        BarColors.watch(this);
        if (controls != null) BarColors.watch(controls);
        getViewTreeObserver().addOnPreDrawListener(drawGlass);
        SplitPreference.prefs(getContext()).registerOnSharedPreferenceChangeListener(ratioChanged);
    }

    @Override protected void onDetachedFromWindow() {
        BarColors.forget(this);
        if (controls != null) BarColors.forget(controls);
        getViewTreeObserver().removeOnPreDrawListener(drawGlass);
        removeCallbacks(applyActionBounds);
        actionUpdatePosted = false;
        SplitPreference.prefs(getContext()).unregisterOnSharedPreferenceChangeListener(ratioChanged);
        commentPager = null;
        super.onDetachedFromWindow();
    }

    private void setSplit(boolean separate) {
        if (separate == (reader.getParent() == this)) return;
        LayoutParams params = (LayoutParams)comments.getLayoutParams();
        if (separate) {
            restoreScroll = header.getScrollY();
            header.scrollTo(0,0);
            header.removeView(body);
            header.addView(stub, 0, new LayoutParams(-1,0));
            article.addView(body,0,new LayoutParams(-1,-2));
            setOrientation(HORIZONTAL);
            params.height = -1;
            params.width = 0;
            addView(reader, 0, new LayoutParams(0,-1));
            syncCommentsRefreshState(null);
        } else {
            restoreScroll = reader.getScrollY();
            article.removeView(body);
            removeView(reader);
            header.removeView(stub);
            header.addView(body,0,originalBodyParams);
            setOrientation(VERTICAL);
            params.height = 0;
            params.width = -1;
            setCommentsScrollUpChild(null);
        }
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        int x = dividerX(getWidth(), splitRatio, capable && !collapsed);
        if (x >= 0) {
            dividerPaint.setColor(MediaFrame.dividerColor());
            canvas.drawRect(x, getPaddingTop(), x + 1, getHeight(), dividerPaint);
        }
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        if (capable && e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            syncCommentsRefreshState(null);
        }
        if (capable && !collapsed) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                trackingTabs = tabs != null && tabs.getGlobalVisibleRect(tabBounds)
                        && tabBounds.contains((int)e.getRawX(),(int)e.getRawY());
            }
            if (trackingTabs && fling.onTouchEvent(e) && collapsed) {
                MotionEvent cancel = MotionEvent.obtain(e);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancel);
                cancel.recycle();
                return true;
            }
        }
        return super.dispatchTouchEvent(e);
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        topInset = insets.getSystemWindowInsetTop();
        requestLayout();
        return super.onApplyWindowInsets(insets);
    }

    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        super.onLayout(changed,l,t,r,b);
        if (restoreScroll >= 0) {
            (capable ? reader : header).scrollTo(0,restoreScroll);
            restoreScroll = -1;
        }
        if (capable) {
            getLocationInWindow(location);
            int top = Math.max(0,topInset-location[1]);
            if (getPaddingTop() != top) setPadding(0,top,0,0);
            syncCommentsRefreshState(null);
        }
    }

    @Override protected void onMeasure(int w, int h) {
        int[] size = windowSize != null ? windowSize : AdaptiveWindow.window(this);
        int wd = size[0];
        int ht = size[1];
        int width = MeasureSpec.getSize(w);
        int margin = dp(24);
        float ratio = SplitPreference.ratio(SplitPreference.mode(getContext()),wd,ht);
        splitRatio = ratio;
        capable = reader != null && ratio > 0;
        if (reader != null) setSplit(capable);
        int gutter = wd < 600 ? 0 : Math.max(margin,(width-dp(640))/2);
        boolean split = capable && !collapsed;
        int left = leftPaneWidth(width,ratio,split);
        if (capable) {
            int side = split ? margin : gutter;
            reader.getLayoutParams().width = left;
            reader.setPadding(0,0,0,0);
            article.setPadding(side,0,side,dp(80));
        }
        if (controls != null) controls.schedule();
        comments.setVisibility(capable && collapsed ? GONE : VISIBLE);
        comments.setPadding(0,comments.getPaddingTop(),0,comments.getPaddingBottom());
        setPadding(capable ? 0 : gutter, capable ? getPaddingTop() : 0, capable ? 0 : gutter,0);
        if (actions == null) actions = ((View)getParent()).findViewById(AdaptiveWindow.id(this,"zq"));
        if (actions != null) {
            ((PinActions)actions).pinActions(capable);
            scheduleActionBounds(width,left,gutter);
        }
        super.onMeasure(w,h);
    }

    private boolean actionBoundsMatch(ViewGroup.MarginLayoutParams lp) {
        return lp.width==actionWidth && lp.leftMargin==actionStart && lp.rightMargin==actionEnd
                && lp.getMarginStart()==actionStart && lp.getMarginEnd()==actionEnd;
    }

    private void scheduleActionBounds(int width,int paneWidth,int gutter) {
        int column = capable ? Math.min(paneWidth,dp(640)) : width-2*gutter;
        actionWidth = Math.max(0,column-2*dp(16));
        actionStart = (paneWidth-actionWidth)/2;
        actionEnd = width-actionStart-actionWidth;
        if (!actionUpdatePosted && !actionBoundsMatch((ViewGroup.MarginLayoutParams)actions.getLayoutParams())) {
            actionUpdatePosted = true;
            post(applyActionBounds);
        }
    }
}
