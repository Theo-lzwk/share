package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.os.Build;
import android.util.AttributeSet;
import android.view.*;
import android.widget.*;
import androidx.window.layout.*;
import kotlin.Unit;
import kotlinx.coroutines.*;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowKt;
import kotlinx.coroutines.android.HandlerDispatcherKt;

public final class HomeLayout extends FrameLayout implements AdaptiveWindow.Listener {
    public static final int RAIL_AVATAR_HEIGHT_DP = 56;
    public static final int RAIL_AVATAR_BOTTOM_MARGIN_DP = 16;
    public static final int RAIL_AVATAR_GAP_DP = 8;
    public static final int RAIL_ITEMS_HEIGHT_DP = 4 * 48 + 3 * 16;
    public static final int RAIL_ACTION_WIDTH_DP = 48;
    public static final int RAIL_ACTION_HEIGHT_DP = 42;
    public static final int RAIL_ACTION_ICON_DP = 22;
    public static final int RAIL_ACTION_GAP_DP = 2;
    public static final int RAIL_ACTION_AVATAR_GAP_DP = 10;
    public static final int RAIL_BOTTOM_GROUP_HEIGHT_DP =
            RAIL_ACTION_HEIGHT_DP * 2 + RAIL_ACTION_GAP_DP + RAIL_ACTION_AVATAR_GAP_DP + RAIL_AVATAR_HEIGHT_DP;

    public static final class RailBottomLayout {
        public final int nightTop, settingsTop, avatarTop, gap, avatarGap;
        public final boolean actionsInScroll;

        private RailBottomLayout(int nightTop, int settingsTop, int avatarTop, int gap, int avatarGap, boolean actionsInScroll) {
            this.nightTop = nightTop;
            this.settingsTop = settingsTop;
            this.avatarTop = avatarTop;
            this.gap = gap;
            this.avatarGap = avatarGap;
            this.actionsInScroll = actionsInScroll;
        }
    }

    public static int railItemsBottom(int railHeight, int scrollPadTop, int scrollPadBottom, int itemsHeight) {
        int viewport = railHeight - scrollPadTop - scrollPadBottom;
        int itemsTop = viewport > itemsHeight ? scrollPadTop + (viewport - itemsHeight) / 2 : scrollPadTop;
        return itemsTop + itemsHeight;
    }

    public static int railAvatarTop(int railHeight, int topInset, int bottomInset,
            int itemsBottom, int avatarHeight, int bottomMargin, int minGap) {
        int limitBottom = railHeight - bottomInset;
        int preferredTop = limitBottom - bottomMargin - avatarHeight;
        if (preferredTop >= itemsBottom + minGap) {
            return preferredTop;
        }
        int belowItemsTop = itemsBottom + minGap;
        if (belowItemsTop + avatarHeight <= limitBottom) {
            return belowItemsTop;
        }
        return topInset;
    }

    public static int railAvatarTop(int railHeight, int topInset, int bottomInset) {
        int itemsBottom = railItemsBottom(railHeight,
                topInset + RAIL_AVATAR_GAP_DP,
                bottomInset + RAIL_AVATAR_GAP_DP,
                RAIL_ITEMS_HEIGHT_DP);
        return railAvatarTop(railHeight, topInset, bottomInset, itemsBottom,
                RAIL_AVATAR_HEIGHT_DP, RAIL_AVATAR_BOTTOM_MARGIN_DP, RAIL_AVATAR_GAP_DP);
    }

    public static RailBottomLayout railBottomLayout(int railHeight, int topInset, int bottomInset,
            int itemsBottom, int actionHeight, int actionGap, int avatarGap,
            int avatarHeight, int bottomMargin, int minGap) {
        int avatarTop = railAvatarTop(railHeight, topInset, bottomInset, itemsBottom,
                avatarHeight, bottomMargin, minGap);
        int available = avatarTop - itemsBottom;
        int actionsHeight = actionHeight * 2;
        if (avatarTop >= itemsBottom + minGap && available >= actionsHeight + actionGap + avatarGap + minGap) {
            int settingsTop = avatarTop - avatarGap - actionHeight;
            int nightTop = settingsTop - actionGap - actionHeight;
            return new RailBottomLayout(nightTop, settingsTop, avatarTop, actionGap, avatarGap, false);
        }
        if (avatarTop >= itemsBottom + minGap && available >= actionsHeight) {
            int slack = available - actionsHeight;
            int innerGap = Math.min(actionGap, slack / 3);
            int remaining = slack - innerGap;
            int bottomGap = Math.min(avatarGap, remaining / 2);
            int settingsTop = avatarTop - bottomGap - actionHeight;
            int nightTop = settingsTop - innerGap - actionHeight;
            return new RailBottomLayout(nightTop, settingsTop, avatarTop, innerGap, bottomGap, false);
        }
        return new RailBottomLayout(-1, -1, avatarTop, actionGap, avatarGap, true);
    }

    public static RailBottomLayout railBottomLayout(int railHeight, int topInset, int bottomInset) {
        int itemsBottom = railItemsBottom(railHeight,
                topInset + RAIL_AVATAR_GAP_DP,
                bottomInset + RAIL_AVATAR_GAP_DP,
                RAIL_ITEMS_HEIGHT_DP);
        return railBottomLayout(railHeight, topInset, bottomInset, itemsBottom,
                RAIL_ACTION_HEIGHT_DP, RAIL_ACTION_GAP_DP, RAIL_ACTION_AVATAR_GAP_DP,
                RAIL_AVATAR_HEIGHT_DP, RAIL_AVATAR_BOTTOM_MARGIN_DP, RAIL_AVATAR_GAP_DP);
    }

    private LinearLayout bar, rail;
    private NavigationRow row;
    private CapsuleShadow shadow;
    private ScrollView railScroll;
    private View content, feed, status, panel, divider;
    private ImageButton fab;
    private RailActionButton railSettings, railNight;
    private boolean actionsInScroll;
    ImageButton railAvatar;
    private View toolbar, appBar;
    private DrawerStyle drawerStyle;
    private final Rect barClip = new Rect();
    private Drawable originalFab;
    private View themedRoot;
    private Drawable homeBackground;
    private int fabWidth, fabHeight, fabEnd;
    private AdaptiveWindow.Tabs tabs;
    private Activity activity;
    private int smallest = -1, safeStart, safeEnd, top, bottom;
    private int lastSurface, lastStatusHeight = -1;
    private boolean wide, capsule, fold, glass, degraded;
    private Job tracking;
    private boolean startTrackingAfterDraw;
    private final Runnable startTracking = this::observeFoldingFeatures;
    private final Runnable invalidateMenu = () -> {
        if (activity != null && !activity.isDestroyed()) activity.invalidateOptionsMenu();
    };
    private BlurMonitor monitor;
    private final NavItem[] bottomItems = new NavItem[3], railItems = new NavItem[4];
    private final SharedPreferences.OnSharedPreferenceChangeListener preferences = (p,key) -> readStyle();
    private final ViewTreeObserver.OnPreDrawListener refresh = this::refresh;

    public HomeLayout(Context c, AttributeSet attrs) { super(c,attrs); }
    private int dp(int n) { return AdaptiveWindow.dp(this,n); }
    private <T extends View> T named(String n) { return findViewById(AdaptiveWindow.id(this,n)); }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        Context c = getContext();
        while (c instanceof ContextWrapper && !(c instanceof Activity)) c = ((ContextWrapper)c).getBaseContext();
        if (c instanceof Activity) activity = (Activity)c;
        content = named("k7");
        feed = named("k1");
        bar = named("eo");
        tabs = (AdaptiveWindow.Tabs)bar;
        fab = named("ns");
        panel = named("nt");
        MarginLayoutParams fp = (MarginLayoutParams)fab.getLayoutParams();
        fabWidth = fp.width;
        fabHeight = fp.height;
        fabEnd = fp.getMarginEnd();
        bottom = dp(24);
        shadow = new CapsuleShadow(getContext());
        ViewGroup coordinator = (ViewGroup)content;
        coordinator.addView(shadow,coordinator.indexOfChild(bar),new ViewGroup.LayoutParams(dp(186)+2*shadow.pad,dp(56)+2*shadow.pad));
        row = new NavigationRow(getContext());
        bar.addView(row,new LinearLayout.LayoutParams(-1,-1));
        for (int i = 0; i < bottomItems.length; i++) {
            bottomItems[i] = createItem(i);
            row.addView(bottomItems[i],new LinearLayout.LayoutParams(0,-1,1));
        }
        railScroll = new ScrollView(getContext());
        railScroll.setFillViewport(true);
        railScroll.setVerticalScrollBarEnabled(false);
        rail = new LinearLayout(getContext());
        rail.setGravity(Gravity.CENTER);
        rail.setOrientation(LinearLayout.VERTICAL);
        railScroll.addView(rail);
        addView(railScroll,new LayoutParams(dp(72),-1,Gravity.LEFT));
        for (int i = 0; i < railItems.length; i++) {
            railItems[i] = createItem(i);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48),dp(48));
            lp.topMargin = i == 0 ? 0 : dp(16);
            rail.addView(railItems[i],lp);
        }
        divider = new View(getContext());
        addView(divider,new LayoutParams(Math.max(1,Math.round(.5f*getResources().getDisplayMetrics().density)),-1));
        railNight = new RailActionButton(getContext(), RailActionButton.KIND_NIGHT, "夜间模式");
        tabs.installTooltip(railNight);
        railNight.setOnClickListener(v -> tabs.toggleNightMode());
        addView(railNight,new LayoutParams(dp(RAIL_ACTION_WIDTH_DP),dp(RAIL_ACTION_HEIGHT_DP)));
        railSettings = new RailActionButton(getContext(), RailActionButton.KIND_SETTINGS, "设置");
        tabs.installTooltip(railSettings);
        railSettings.setOnClickListener(v -> tabs.openSettings());
        addView(railSettings,new LayoutParams(dp(RAIL_ACTION_WIDTH_DP),dp(RAIL_ACTION_HEIGHT_DP)));
        railAvatar = new ImageButton(getContext());
        railAvatar.setBackgroundColor(Color.TRANSPARENT);
        railAvatar.setPadding(0,0,0,0);
        railAvatar.setScaleType(ImageView.ScaleType.CENTER);
        railAvatar.setOnClickListener(v -> tabs.openDrawer());
        addView(railAvatar,new LayoutParams(dp(48),dp(56)));
        toolbar = named("agr");
        appBar = named("do");
        ((HomeFeed)feed).setAppBar(appBar);
        status = new View(getContext());
        status.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        coordinator.addView(status,coordinator.indexOfChild(appBar),new ViewGroup.LayoutParams(-1,dp(56)));
    }

    public static void edgeToEdge(Activity activity, ViewGroup drawer) {
        Window window = activity.getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        if (Build.VERSION.SDK_INT >= 29) window.setStatusBarContrastEnforced(false);
        window.setStatusBarColor(Color.TRANSPARENT);
        View decor = window.getDecorView();
        decor.setSystemUiVisibility(decor.getSystemUiVisibility() | SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | SYSTEM_UI_FLAG_LAYOUT_STABLE);
        for (View v = drawer; v != null && v != decor; v = v.getParent() instanceof View ? (View)v.getParent() : null)
            if (v.getFitsSystemWindows()) v.setFitsSystemWindows(false);
        drawer.requestApplyInsets();
    }

    boolean usesRail() { return wide; }
    View menuColumn() { return appBar; }
    View menuBackdrop() { return feed; }
    int menuSurface() { return tabs.surfaceColor(); }
    boolean menuBlur() { return glass && !degraded; }

    private NavItem createItem(int index) {
        NavItem item = new NavItem(getContext(),index);
        tabs.installTooltip(item);
        item.setOnClickListener(v -> {
            if (index == 3) {
                if (activity != null) activity.startActivity(new Intent().setClassName(activity,
                        "com.hengye.share.module.search.SearchActivity"));
            } else {
                View original = tabs.tabView(index);
                if (original != null) original.performClick();
            }
        });
        return item;
    }

    private void readStyle() {
        SharedPreferences p = SplitPreference.prefs(getContext());
        fold = p.getBoolean("observed_fold",false) ||
                getContext().getPackageManager().hasSystemFeature("android.hardware.sensor.hinge_angle");
        String style = p.getString("nav_style","auto");
        capsule = "glass".equals(style) || ("auto".equals(style) && fold);
        glass = p.getBoolean("glass_effect",true);
        requestLayout();
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewGroup contentFrame = getRootView().findViewById(android.R.id.content);
        themedRoot = contentFrame == null ? null : contentFrame.getChildAt(0);
        readStyle();
        if (activity != null && drawerStyle == null) drawerStyle = new DrawerStyle(activity);
        SplitPreference.prefs(getContext()).registerOnSharedPreferenceChangeListener(preferences);
        getViewTreeObserver().addOnPreDrawListener(refresh);
        startTrackingAfterDraw = activity != null && !fold;
        if (Build.VERSION.SDK_INT >= 31 && activity != null) monitor = new BlurMonitor(activity.getWindow(),this);
    }
    private void observeFoldingFeatures() {
        try {
            Flow<WindowLayoutInfo> flow = WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity);
            flow = FlowKt.onEach(flow,(info, continuation) -> {
                for (DisplayFeature feature : info.getDisplayFeatures()) {
                    if (!fold && feature instanceof FoldingFeature)
                        SplitPreference.prefs(getContext()).edit().putBoolean("observed_fold",true).apply();
                }
                return Unit.INSTANCE;
            });
            android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
            CoroutineScope scope = CoroutineScopeKt.CoroutineScope(HandlerDispatcherKt.from(main,"ShareFold"));
            final Flow<WindowLayoutInfo> updates = flow;
            tracking = BuildersKt.async(scope,kotlin.coroutines.EmptyCoroutineContext.INSTANCE,
                    CoroutineStart.DEFAULT,(job,continuation) -> FlowKt.collect(updates,continuation));
            tracking.invokeOnCompletion(error -> {
                if (error != null && !(error instanceof java.util.concurrent.CancellationException))
                    android.util.Log.w("ShareFold","Window layout information unavailable",error);
                return Unit.INSTANCE;
            });
        } catch (RuntimeException | LinkageError e) {
            android.util.Log.w("ShareFold","Window layout tracker unavailable",e);
        }
    }

    @Override protected void onDetachedFromWindow() {
        if (monitor != null) { monitor.close(); monitor = null; }
        removeCallbacks(startTracking);
        removeCallbacks(invalidateMenu);
        startTrackingAfterDraw = false;
        if (tracking != null) { tracking.cancel(null); tracking = null; }
        getViewTreeObserver().removeOnPreDrawListener(refresh);
        SplitPreference.prefs(getContext()).unregisterOnSharedPreferenceChangeListener(preferences);
        super.onDetachedFromWindow();
    }

    public void onWindowChanged(AdaptiveWindow.Mode mode,int w,int h,int sw) {
        smallest = sw;
        requestLayout();
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        DisplayCutout cutout = Build.VERSION.SDK_INT >= 28 ? insets.getDisplayCutout() : null;
        safeStart = cutout == null ? 0 : cutout.getSafeInsetLeft();
        safeEnd = cutout == null ? 0 : cutout.getSafeInsetRight();
        top = Math.max(insets.getStableInsetTop(),insets.getSystemWindowInsetTop());
        bottom = AdaptiveWindow.bottomInset(insets,dp(24));
        requestLayout();
        return super.onApplyWindowInsets(insets);
    }

    @Override protected void onMeasure(int w,int h) {
        boolean previous = wide;
        wide = AdaptiveWindow.useRail(smallest >= 0 ? smallest : AdaptiveWindow.window(this)[2]);
        railScroll.setVisibility(wide ? VISIBLE : GONE);
        divider.setVisibility(wide ? VISIBLE : GONE);
        if (wide) bar.setVisibility(GONE);
        else if (bar.getVisibility()==GONE) bar.setVisibility(VISIBLE);
        for (int i=0; i<bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            if (child != row) child.setVisibility(GONE);
        }
        int start = Math.max(dp(12),safeStart);
        int reserved = wide ? start + dp(72) : 0;
        int gutter = FeedColumns.gutter(MeasureSpec.getSize(w)-reserved-safeEnd,wide,dp(24),dp(640));
        LayoutParams cp = (LayoutParams)content.getLayoutParams();
        cp.leftMargin = reserved;
        int inset = lastStatusHeight < 0 ? top : lastStatusHeight;
        MarginLayoutParams app = (MarginLayoutParams)appBar.getLayoutParams();
        app.leftMargin = gutter + (wide ? 0 : safeStart);
        app.rightMargin = gutter + safeEnd;
        app.topMargin = inset;
        MarginLayoutParams stream = (MarginLayoutParams)feed.getLayoutParams();
        stream.leftMargin = wide ? 0 : safeStart;
        stream.rightMargin = safeEnd;
        ((HomeFeed)feed).setGutter(gutter);
        int scrollPadTop = Math.max(0,lastStatusHeight)+dp(RAIL_AVATAR_GAP_DP);
        int scrollPadBottom = bottom+dp(RAIL_AVATAR_GAP_DP);
        int railHeight = MeasureSpec.getSize(h);
        int itemsHeight = railItems.length * dp(48) + (railItems.length - 1) * dp(16);
        int itemsBottom = railItemsBottom(railHeight, scrollPadTop, scrollPadBottom, itemsHeight);
        railAvatar.setVisibility(wide ? VISIBLE : GONE);
        LayoutParams avatar = (LayoutParams)railAvatar.getLayoutParams();
        avatar.leftMargin = start + dp(12);
        avatar.topMargin = wide ? railAvatarTop(railHeight, inset, bottom, itemsBottom,
                dp(RAIL_AVATAR_HEIGHT_DP), dp(RAIL_AVATAR_BOTTOM_MARGIN_DP), dp(RAIL_AVATAR_GAP_DP)) : inset;
        RailBottomLayout bottomLayout = railBottomLayout(railHeight, inset, bottom, itemsBottom,
                dp(RAIL_ACTION_HEIGHT_DP), dp(RAIL_ACTION_GAP_DP), dp(RAIL_ACTION_AVATAR_GAP_DP),
                dp(RAIL_AVATAR_HEIGHT_DP), dp(RAIL_AVATAR_BOTTOM_MARGIN_DP), dp(RAIL_AVATAR_GAP_DP));
        boolean moveToScroll = wide && bottomLayout.actionsInScroll;
        if (moveToScroll != actionsInScroll) {
            reparentRailActions(moveToScroll);
            actionsInScroll = moveToScroll;
        }
        railSettings.setVisibility(wide ? VISIBLE : GONE);
        railNight.setVisibility(wide ? VISIBLE : GONE);
        if (wide) {
            if (!actionsInScroll) {
                LayoutParams sp = (LayoutParams)railSettings.getLayoutParams();
                sp.leftMargin = start + dp(12);
                sp.topMargin = bottomLayout.settingsTop;
                LayoutParams np = (LayoutParams)railNight.getLayoutParams();
                np.leftMargin = start + dp(12);
                np.topMargin = bottomLayout.nightTop;
            } else if (bottomLayout.avatarTop > inset) {
                scrollPadBottom = Math.max(scrollPadBottom, railHeight - bottomLayout.avatarTop + dp(RAIL_AVATAR_GAP_DP));
            } else {
                scrollPadTop = Math.max(scrollPadTop, inset + dp(RAIL_AVATAR_HEIGHT_DP + RAIL_AVATAR_GAP_DP));
            }
        }
        status.getLayoutParams().height = inset + (toolbar.getVisibility() == GONE ? 0 : dp(56));
        ((LayoutParams)railScroll.getLayoutParams()).leftMargin = start;
        ((LayoutParams)divider.getLayoutParams()).leftMargin = reserved-divider.getLayoutParams().width;
        railScroll.setPadding(0,scrollPadTop,0,scrollPadBottom);
        MarginLayoutParams bp = (MarginLayoutParams)bar.getLayoutParams();
        bp.width = capsule ? dp(186) : -1;
        bp.height = capsule ? dp(56) : dp(52)+bottom;
        bp.setMarginStart(capsule ? dp(16) : 0);
        bp.setMarginEnd(capsule ? dp(16) : 0);
        bp.bottomMargin = capsule ? dp(8)+bottom : 0;
        bar.setPadding(0,0,0,capsule ? 0 : bottom);
        MarginLayoutParams fp = (MarginLayoutParams)fab.getLayoutParams();
        fp.width = wide ? dp(56) : fabWidth;
        fp.height = wide ? dp(56) : fabHeight;
        fp.setMarginEnd(wide ? gutter + safeEnd + dp(24) : fabEnd);
        fp.bottomMargin = bottom + dp(wide ? 24 : capsule ? 8 : 68);
        MarginLayoutParams panelMargins = (MarginLayoutParams)panel.getLayoutParams();
        panelMargins.bottomMargin = fp.bottomMargin;
        panelMargins.leftMargin = gutter;
        panelMargins.rightMargin = wide ? gutter + safeEnd : 0;
        if (wide != previous) {
            if (wide) {
                originalFab = fab.getDrawable();
                fab.setImageDrawable(NavItem.icon(getContext(),"edit"));
            } else fab.setImageDrawable(originalFab);
            if (activity != null) post(invalidateMenu);
        }
        super.onMeasure(w,h);
    }

    private void syncRootBackground() {
        if (themedRoot == null) return;
        Drawable current = themedRoot.getBackground();
        if (current != homeBackground) {
            // The legacy theme assigns one drawable to multiple Activity roots.
            Drawable.ConstantState state = current == null ? null : current.getConstantState();
            homeBackground = state == null ? current :
                    state.newDrawable(themedRoot.getResources(), themedRoot.getContext().getTheme()).mutate();
            if (homeBackground != current) themedRoot.setBackground(homeBackground);
        }
        if (homeBackground == null) return;
        Rect bounds = homeBackground.getBounds();
        int width = themedRoot.getWidth(), height = themedRoot.getHeight();
        if (bounds.left != 0 || bounds.top != 0 || bounds.right != width || bounds.bottom != height)
            homeBackground.setBounds(0, 0, width, height);
    }

    private boolean refresh() {
        syncRootBackground();
        if (startTrackingAfterDraw) {
            startTrackingAfterDraw = false;
            post(startTracking);
        }
        int surface = tabs.surfaceColor(), accent = tabs.accentColor();
        boolean dark = isDarkSurface(surface);
        int current = tabs.getCurrentTabPosition();
        shadow.follow(bar,!wide && capsule,dark);
        row.select(current,capsule,dark);
        for (int i=0; i<railItems.length; i++) {
            boolean unread = i < 3 && tabs.hasBadge(i);
            railItems[i].update(i==current,false,dark,accent,unread);
            if (i<3) bottomItems[i].update(i==current,capsule,dark,accent,unread);
        }
        boolean night = tabs.isNightMode();
        railSettings.update(dark, false);
        railNight.update(dark, night);
        if (lastSurface != surface || lastStatusHeight < 0) {
            lastSurface = surface;
            railScroll.setBackgroundColor(surface);
            divider.setBackgroundColor(dark ? 0x1fffffff : 0x1f000000);

        }
        // The drawer may already have consumed the status inset.
        getLocationInWindow(location);
        WindowInsets rootInsets = Build.VERSION.SDK_INT >= 23 ? getRootWindowInsets() : null;
        int statusTop = rootInsets == null ? top :
                Math.max(rootInsets.getStableInsetTop(),rootInsets.getSystemWindowInsetTop());
        if (rootInsets != null && Build.VERSION.SDK_INT >= 28 && rootInsets.getDisplayCutout() != null)
            statusTop = Math.max(statusTop,rootInsets.getDisplayCutout().getSafeInsetTop());
        int height = Math.max(0,statusTop-location[1]);
        if (rootInsets != null) {
            if (Build.VERSION.SDK_INT >= 28 && rootInsets.getDisplayCutout()!=null) {
                DisplayCutout cutout = rootInsets.getDisplayCutout();
                if (safeStart!=cutout.getSafeInsetLeft() || safeEnd!=cutout.getSafeInsetRight()) {
                    safeStart = cutout.getSafeInsetLeft();
                    safeEnd = cutout.getSafeInsetRight();
                    requestLayout();
                }
            }
            int inset = AdaptiveWindow.bottomInset(rootInsets,dp(24));
            if (inset != bottom) { bottom = inset; requestLayout(); }
        }
        if (height != lastStatusHeight) {
            lastStatusHeight = height;
            requestLayout();
        }
        if (drawerStyle != null) drawerStyle.update(height,surface,dark);
        clearToolbarSurface(toolbar);
        clearToolbarSurface(appBar);
        int toolbarHeight = toolbar.getVisibility() == GONE ? 0 : toolbar.getHeight();
        int hidden = Math.max(0, Math.min(toolbarHeight, height-appBar.getTop()));
        status.setTranslationY(-hidden);
        barClip.set(0,hidden,appBar.getWidth(),appBar.getHeight());
        appBar.setClipBounds(barClip);
        updateTopBarGlass(status, feed, glass && !degraded, surface, dark, getDrawingTime());
        if (!wide) {
            GlassCapsule.apply(bar,dark);
            GlassCapsule background = (GlassCapsule)bar.getBackground();
            background.configure(bar,capsule,glass && !degraded,surface);
            background.capture(feed,bar,getDrawingTime());
        }
        return true;
    }
    static boolean isDarkSurface(int surface) {
        return Color.red(surface)*299+Color.green(surface)*587+Color.blue(surface)*114 < 128000;
    }
    static void updateTopBarGlass(View backdrop, View source, boolean blurEnabled, int surface, boolean dark, long frameTime) {
        if (backdrop == null) return;
        GlassCapsule.apply(backdrop, dark);
        GlassCapsule headerGlass = (GlassCapsule)backdrop.getBackground();
        headerGlass.configureTop(backdrop, blurEnabled, surface);
        if (source != null) headerGlass.capture(source, backdrop, frameTime);
    }
    static void clearToolbarSurface(View v) {
        if (v == null) return;
        if (v.getStateListAnimator() != null) v.setStateListAnimator(null);
        if (v.getElevation() != 0) v.setElevation(0);
        if (v.getBackground() != null) v.setBackground(null);
    }

    private final int[] location = new int[2];
    private long lastMotion;
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
            long now = android.os.SystemClock.uptimeMillis();
            if (monitor != null && now-lastMotion > 600) monitor.discardPartial();
            lastMotion = now;
        }
        return super.dispatchTouchEvent(event);
    }
    private void reparentRailActions(boolean inScroll) {
        if (railSettings.getParent() instanceof ViewGroup) ((ViewGroup)railSettings.getParent()).removeView(railSettings);
        if (railNight.getParent() instanceof ViewGroup) ((ViewGroup)railNight.getParent()).removeView(railNight);
        int width = dp(RAIL_ACTION_WIDTH_DP);
        int height = dp(RAIL_ACTION_HEIGHT_DP);
        if (inScroll) {
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(width, height);
            np.topMargin = dp(16);
            rail.addView(railNight, np);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(width, height);
            sp.topMargin = dp(RAIL_ACTION_GAP_DP);
            rail.addView(railSettings, sp);
        } else {
            int insertAt = indexOfChild(railAvatar);
            if (insertAt < 0) insertAt = getChildCount();
            addView(railNight, insertAt, new LayoutParams(width, height));
            addView(railSettings, insertAt + 1, new LayoutParams(width, height));
        }
    }

    private static final class RailActionButton extends View {
        static final int KIND_SETTINGS = 0;
        static final int KIND_NIGHT = 1;

        private final int kind;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF oval = new RectF();
        private boolean dark, night, initialized;
        private int pathWidth = -1, pathHeight = -1;
        private boolean pathNight;

        RailActionButton(Context c, int kind, String description) {
            super(c);
            this.kind = kind;
            this.density = getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            setClickable(true);
            setFocusable(true);
            setContentDescription(description);
        }

        void update(boolean dark, boolean night) {
            if (initialized && this.dark == dark && this.night == night) return;
            boolean rippleChanged = !initialized || this.dark != dark;
            initialized = true;
            this.dark = dark;
            this.night = night;
            paint.setColor(dark ? Color.WHITE : Color.BLACK);
            if (rippleChanged) {
                ShapeDrawable mask = new ShapeDrawable(new OvalShape());
                setBackground(new RippleDrawable(
                        ColorStateList.valueOf(dark ? 0x33ffffff : 0x1f000000), null, mask));
            }
            invalidate();
        }

        private void rebuildPath(int w, int h) {
            pathWidth = w;
            pathHeight = h;
            pathNight = night;
            path.reset();
            float iconPx = RAIL_ACTION_ICON_DP * density;
            float scale = iconPx / 24f;
            float cx = w / 2f;
            float cy = h / 2f;
            paint.setStrokeWidth(1.85f * scale);
            if (kind == KIND_SETTINGS) {
                float rOuter = 9.4f * scale;
                float rInner = 6.8f * scale;
                for (int k = 0; k < 6; k++) {
                    double base = Math.toRadians(k * 60.0 - 90.0);
                    double a0 = base - Math.toRadians(18.0);
                    double a1 = base - Math.toRadians(9.0);
                    double a2 = base + Math.toRadians(9.0);
                    double a3 = base + Math.toRadians(18.0);
                    double aMid = base + Math.toRadians(30.0);
                    float x0 = cx + (float)(rInner * Math.cos(a0));
                    float y0 = cy + (float)(rInner * Math.sin(a0));
                    if (k == 0) path.moveTo(x0, y0);
                    else path.lineTo(x0, y0);
                    path.lineTo(cx + (float)(rOuter * Math.cos(a1)), cy + (float)(rOuter * Math.sin(a1)));
                    path.lineTo(cx + (float)(rOuter * Math.cos(a2)), cy + (float)(rOuter * Math.sin(a2)));
                    path.lineTo(cx + (float)(rInner * Math.cos(a3)), cy + (float)(rInner * Math.sin(a3)));
                    path.lineTo(cx + (float)(rInner * Math.cos(aMid)), cy + (float)(rInner * Math.sin(aMid)));
                }
                path.close();
                path.addCircle(cx, cy, 3.0f * scale, Path.Direction.CW);
            } else if (!night) {
                // Crescent moon in day mode (tap to enter night mode).
                float r1 = 8.0f * scale;
                float dx = 4.5f * scale;
                float dy = -3.5f * scale;
                float r2 = 6.2f * scale;
                double d = Math.hypot(dx, dy);
                double theta = Math.toDegrees(Math.atan2(dy, dx));
                double a1 = Math.toDegrees(Math.acos((r1 * r1 + d * d - r2 * r2) / (2.0 * r1 * d)));
                double a2 = Math.toDegrees(Math.acos((r2 * r2 + d * d - r1 * r1) / (2.0 * r2 * d)));
                oval.set(cx - r1, cy - r1, cx + r1, cy + r1);
                path.arcTo(oval, (float)(theta + a1), (float)(360.0 - 2.0 * a1), true);
                oval.set(cx + dx - r2, cy + dy - r2, cx + dx + r2, cy + dy + r2);
                path.arcTo(oval, (float)(theta + 180.0 + a2), (float)(-2.0 * a2), false);
                path.close();
            } else {
                // Sun in night mode (tap to return to day mode).
                path.addCircle(cx, cy, 4.2f * scale, Path.Direction.CW);
                float rStart = 7.0f * scale;
                float rEnd = 9.3f * scale;
                for (int k = 0; k < 8; k++) {
                    double rad = Math.toRadians(k * 45.0);
                    float cos = (float)Math.cos(rad);
                    float sin = (float)Math.sin(rad);
                    path.moveTo(cx + rStart * cos, cy + rStart * sin);
                    path.lineTo(cx + rEnd * cos, cy + rEnd * sin);
                }
            }
        }

        @Override protected void onDraw(Canvas c) {
            if (!initialized || getWidth() <= 0 || getHeight() <= 0) return;
            if (pathWidth != getWidth() || pathHeight != getHeight() || pathNight != night) {
                rebuildPath(getWidth(), getHeight());
            }
            c.drawPath(path, paint);
        }
    }

    private static final class BlurMonitor implements Window.OnFrameMetricsAvailableListener {
        final Window window;
        final HomeLayout home;
        int samples, late, bad;
        void discardPartial() { samples = late = 0; }
        BlurMonitor(Window window, HomeLayout home) {
            this.window = window;
            this.home = home;
            window.addOnFrameMetricsAvailableListener(this,new android.os.Handler(android.os.Looper.getMainLooper()));
        }
        public void onFrameMetricsAvailable(Window w, FrameMetrics metrics,int dropped) {
            if (!home.glass || home.degraded || android.os.SystemClock.uptimeMillis()-home.lastMotion > 600) return;
            if (BlurPolicy.late(metrics.getMetric(FrameMetrics.TOTAL_DURATION), metrics.getMetric(FrameMetrics.DEADLINE))) late++;
            if (++samples == BlurPolicy.WINDOW) {
                bad = BlurPolicy.streak(bad,samples,late);
                android.util.Log.i("ShareFold","blur window late="+late+"/120 (>2x deadline) bad="+bad+"/3");
                if (bad >= BlurPolicy.LIMIT) {
                    home.degraded = true;
                    home.invalidate();
                    android.util.Log.i("ShareFold","Disabled navigation blur after "+bad+" consecutive bad windows");
                }
                samples = late = 0;
            }
        }
        void close() { window.removeOnFrameMetricsAvailableListener(this); }
    }
}
