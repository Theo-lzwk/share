package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Keeps the existing title view, popup anchor, menu presenter and drawer avatar loader. */
public final class TopBar {
    public static final String STATUS_PUBLISH_ACTIVITY_CLASS = "com.hengye.share.module.publish.StatusPublishActivity";
    public static final int PUBLISH_AVATAR_DP = 30;
    public static final int PUBLISH_AVATAR_END_GAP_DP = 6;
    private static final String[] AVATAR_PLACEHOLDERS = {"if", "ig", "ih"};

    /** Latest Glide avatar target per publish toolbar; stale targets must not write or clear the logo. */
    private static final WeakHashMap<Object, WeakReference<Object>> PUBLISH_AVATAR_REQUESTS = new WeakHashMap<>();

    /** Same class-name walk used by {@link #isPublishToolbar(View)} (no string-only shortcut). */
    public static boolean isPublishActivityType(Class<?> type) {
        return AdaptiveWindow.isClassName(type, STATUS_PUBLISH_ACTIVITY_CLASS);
    }

    public static int publishAvatarSizePx(float density) {
        float d = density > 0f ? density : 1f;
        return Math.max(1, Math.round(PUBLISH_AVATAR_DP * d));
    }

    public static boolean isPublishToolbar(View toolbar) {
        if (toolbar == null) return false;
        Activity a = BarColors.owner(toolbar);
        return a != null && isPublishActivityType(a.getClass());
    }

    /**
     * Called from {@code ow.2} constructor after {@code FA.<init>}: each account switch in
     * {@code Lf.1} creates a new target. Returns true only on the publish page, after recording
     * the target as current; the caller then clears the previous account's logo with setLogo(null).
     */
    public static boolean onPublishAvatarRequest(View toolbar, Object target) {
        if (toolbar == null || target == null || !isPublishToolbar(toolbar)) return false;
        recordAvatarRequest(toolbar, target);
        return true;
    }

    /** Glide callbacks write/clear the logo only when they belong to the toolbar's current request. */
    public static boolean isCurrentPublishAvatarRequest(View toolbar, Object target) {
        return isCurrentAvatarRequest(toolbar, target);
    }

    public static void recordAvatarRequest(Object toolbar, Object target) {
        if (toolbar == null || target == null) return;
        PUBLISH_AVATAR_REQUESTS.put(toolbar, new WeakReference<>(target));
    }

    public static boolean isCurrentAvatarRequest(Object toolbar, Object target) {
        if (toolbar == null || target == null) return false;
        WeakReference<Object> ref = PUBLISH_AVATAR_REQUESTS.get(toolbar);
        return ref != null && ref.get() == target;
    }

    /** Center-crop rect for a non-square avatar inside a square box: {left, top, right, bottom}. */
    public static int[] centerCropBounds(int left, int top, int width, int height, int intrinsicW, int intrinsicH) {
        if (intrinsicW <= 0 || intrinsicH <= 0 || width <= 0 || height <= 0) {
            return new int[]{left, top, left + width, top + height};
        }
        float scale = Math.max(width / (float) intrinsicW, height / (float) intrinsicH);
        int dw = Math.round(intrinsicW * scale);
        int dh = Math.round(intrinsicH * scale);
        int l = left + (width - dw) / 2;
        int t = top + (height - dh) / 2;
        return new int[]{l, t, l + dw, t + dh};
    }

    public static boolean isAvatarDrawable(Drawable drawable) {
        return drawable instanceof Portrait;
    }

    static Drawable unwrapPortrait(Drawable drawable) {
        return drawable instanceof Portrait ? ((Portrait) drawable).image : null;
    }

    public static Drawable wrapPublishAvatar(View toolbar, Drawable drawable) {
        if (toolbar == null || drawable == null) return null;
        BarColors.clearDrawableTint(drawable, 0);
        int size = publishAvatarSizePx(toolbar.getResources().getDisplayMetrics().density);
        return new Portrait(size, drawable, true);
    }

    public static void stylePublishAvatarLogo(View toolbar) {
        if (!(toolbar instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) toolbar;
        float d = toolbar.getResources().getDisplayMetrics().density;
        int sizePx = publishAvatarSizePx(d);
        int endGapPx = Math.round(PUBLISH_AVATAR_END_GAP_DP * (d > 0f ? d : 1f));
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView && !(child instanceof ImageButton)
                    && ((ImageView) child).getDrawable() instanceof Portrait) {
                ImageView logo = (ImageView) child;
                logo.setClickable(false);
                logo.setFocusable(false);
                logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
                ViewGroup.LayoutParams lp = logo.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
                    if (mlp.width != sizePx || mlp.height != sizePx || mlp.getMarginEnd() != endGapPx) {
                        mlp.width = sizePx;
                        mlp.height = sizePx;
                        mlp.setMarginEnd(endGapPx);
                        logo.setLayoutParams(mlp);
                    }
                }
                break;
            }
        }
    }

    private static Drawable unwrapAvatar(Drawable drawable) {
        int depth = 0;
        while (drawable instanceof LayerDrawable && depth++ < 8) {
            LayerDrawable layers = (LayerDrawable) drawable;
            int count = layers.getNumberOfLayers();
            if (count <= 0) break;
            Drawable top = layers.getDrawable(count - 1);
            if (top == null || top == drawable) break;
            drawable = top;
        }
        return drawable;
    }

    private static Drawable[] loadPlaceholders(View anchor) {
        Drawable[] result = new Drawable[AVATAR_PLACEHOLDERS.length];
        String pkg = anchor.getContext().getPackageName();
        for (int i = 0; i < AVATAR_PLACEHOLDERS.length; i++) {
            int id = anchor.getResources().getIdentifier(AVATAR_PLACEHOLDERS[i], "drawable", pkg);
            if (id != 0) result[i] = anchor.getContext().getDrawable(id);
        }
        return result;
    }

    private static boolean isPlaceholder(Drawable src, Drawable[] placeholders) {
        if (src == null || src instanceof ColorDrawable) return true;
        Drawable.ConstantState state = src.getConstantState();
        Bitmap srcBitmap = src instanceof BitmapDrawable ? ((BitmapDrawable) src).getBitmap() : null;
        for (Drawable placeholder : placeholders) {
            if (placeholder == null) continue;
            if (src == placeholder) return true;
            Drawable.ConstantState pState = placeholder.getConstantState();
            if (state != null && pState != null && state.equals(pState)) return true;
            if (srcBitmap != null && placeholder instanceof BitmapDrawable
                    && srcBitmap == ((BitmapDrawable) placeholder).getBitmap()) return true;
        }
        return false;
    }

    public static void install(ViewGroup toolbar, TextView title, ImageView avatar, View navigation) {
        if (!(navigation instanceof AdaptiveWindow.Tabs)) return;
        AdaptiveWindow.Tabs tabs = (AdaptiveWindow.Tabs)navigation;
        ViewParent parent = toolbar.getParent();
        while (parent instanceof View && !(parent instanceof HomeLayout)) parent = parent.getParent();
        if (!(parent instanceof HomeLayout)) return;
        HomeLayout home = (HomeLayout)parent;
        home.railAvatar.setContentDescription("打开侧边菜单");
        int size = AdaptiveWindow.dp(toolbar,32);
        Drawable fallback = NavItem.icon(toolbar.getContext(),"menu");
        Drawable[] placeholders = loadPlaceholders(toolbar);
        fallback.setBounds(0,0,size,size);
        toolbar.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private ImageButton drawer;
            private Drawable previous;
            private int previousInk;
            private ImageButton active;
            private int previousTitleColor;
            private boolean titleColorApplied;
            private Drawable previousTitleArrow;
            private final BarColors.Target paletteTarget = new BarColors.Target() {
                @Override public void refreshBarPalette() {
                    syncTitleColor();
                }
            };
            {
                BarColors.watch(paletteTarget);
            }
            private void syncTitleColor() {
                if (title == null) return;
                boolean activeTheme = BarColors.isTitleThemeActive();
                if (!activeTheme && !titleColorApplied) return;
                int base = BarColors.toolbarInk();
                if (base == 0) base = title.getCurrentTextColor();
                int target = BarColors.titleColor(base);
                Drawable[] compounds = title.getCompoundDrawablesRelative();
                Drawable arrow = compounds != null && compounds.length > 2 ? compounds[2] : null;
                if (!titleColorApplied || previousTitleColor != target || previousTitleArrow != arrow) {
                    title.setTextColor(target);
                    if (arrow != null) {
                        arrow.mutate().setTint(target);
                    }
                    previousTitleColor = target;
                    previousTitleArrow = arrow;
                    titleColorApplied = activeTheme;
                }
            }
            public boolean onPreDraw() {
                syncTitleColor();
                Drawable src = avatar == null ? null : unwrapAvatar(avatar.getDrawable());
                if (isPlaceholder(src, placeholders)) src = null;
                if (drawer == null) {
                    for (int i=0; i<toolbar.getChildCount(); i++) {
                        View child = toolbar.getChildAt(i);
                        if (child instanceof ImageButton) {
                            drawer = (ImageButton)child;
                            drawer.setOnClickListener(v -> tabs.openDrawer());
                            drawer.setContentDescription("打开侧边菜单");
                            break;
                        }
                    }
                }
                if (drawer != null) {
                    boolean rail = home.usesRail();
                    ImageButton target = rail ? home.railAvatar : drawer;
                    drawer.setVisibility(rail ? View.GONE : View.VISIBLE);
                    int bg = tabs.surfaceColor();
                    int ink = Color.red(bg)*299+Color.green(bg)*587+Color.blue(bg)*114 < 128000 ? -1 : Color.BLACK;
                    if (previous != src || previousInk != ink || active != target || !(target.getDrawable() instanceof Portrait)) {
                        fallback.setTint(ink);
                        if (active != null && active != target) active.setImageDrawable(null);
                        active = target;
                        target.setImageDrawable(new Portrait(size,src == null ? fallback : src));
                        previous = src;
                        previousInk = ink;
                    }
                    if (title != null && title.getParent() == toolbar) {
                        int left = rail ? ((HomeFeed)home.menuBackdrop()).titleLeft(toolbar,tabs) : drawer.getRight();
                        title.setTranslationX(left-title.getLeft());
                    }
                }
                return true;
            }
        });
    }

    public static boolean showSearchMenu(int swDp) {
        return !AdaptiveWindow.useRail(swDp);
    }

    public static void limitMenu(Activity activity, Menu menu, int publish, int search) {
        if (menu == null) return;
        if (activity != null) {
            MenuItem searchItem = menu.findItem(search);
            if (searchItem != null) {
                searchItem.setVisible(showSearchMenu(AdaptiveWindow.window(activity)[2]));
            }
        }
        limitMenu(menu, publish, search);
        tintHomeMenu(activity, menu);
    }

    public static void tintMenuIcons(Menu menu, int ink) {
        if (menu == null || ink == 0) return;
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            if (item == null || !item.isVisible()) continue;
            Drawable icon = item.getIcon();
            if (icon != null) {
                Drawable copy = icon.mutate();
                copy.setTint(ink);
                item.setIcon(copy);
            }
            if (item.hasSubMenu()) {
                tintMenuIcons(item.getSubMenu(), ink);
            }
        }
    }

    private static void tintHomeMenu(Activity activity, Menu menu) {
        int ink = BarColors.homeMenuInk();
        if (ink == 0) return;
        tintMenuIcons(menu, ink);
        tintOverflowIcon(activity, ink);
    }

    private static void tintOverflowIcon(Activity activity, int ink) {
        if (activity == null || ink == 0) return;
        int id = activity.getResources().getIdentifier("agr", "id", activity.getPackageName());
        View bar = id == 0 ? null : activity.findViewById(id);
        if (!(bar instanceof ViewGroup)) return;
        applyOverflowTint((ViewGroup) bar, ink);
        bar.post(() -> {
            int latest = BarColors.homeMenuInk();
            if (latest != 0) applyOverflowTint((ViewGroup) bar, latest);
        });
    }

    private static void applyOverflowTint(ViewGroup toolbar, int ink) {
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (!(child instanceof ViewGroup)
                    || !AdaptiveWindow.isClass(child, "androidx.appcompat.widget.ActionMenuView")) {
                continue;
            }
            ViewGroup menuView = (ViewGroup) child;
            for (int j = 0; j < menuView.getChildCount(); j++) {
                View btn = menuView.getChildAt(j);
                if (btn instanceof ImageView) {
                    ImageView iv = (ImageView) btn;
                    Drawable d = iv.getDrawable();
                    if (d != null) {
                        Drawable copy = d.mutate();
                        copy.setTint(ink);
                        iv.setImageDrawable(copy);
                    }
                    iv.clearColorFilter();
                }
            }
        }
    }

    public static void limitMenu(Menu menu, int publish, int search) {
        if (menu.size() <= 2) return;
        for (int i=0; i<menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            if (item.getItemId() != publish && item.getItemId() != search)
                item.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        }
    }

    private static final class Portrait extends Drawable {
        private final int size;
        private final Drawable image;
        private final Path circle = new Path();
        private final Rect original = new Rect();
        /** Only publish-page logo avatars (wrapPublishAvatar) center-crop; other avatars keep the original stretch path. */
        private final boolean centerCrop;
        Portrait(int size,Drawable image) { this(size, image, false); }
        Portrait(int size,Drawable image,boolean centerCrop) { this.size=size; this.image=image; this.centerCrop=centerCrop; }
        public Drawable getDrawable() { return image; }
        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override protected void onBoundsChange(Rect b) {
            circle.reset();
            circle.addCircle(b.exactCenterX(),b.exactCenterY(),Math.min(b.width(),b.height())/2f,Path.Direction.CW);
        }
        @Override public void draw(Canvas c) {
            c.save();
            c.clipPath(circle);
            original.set(image.getBounds());
            // Transform the canvas so the drawable keeps its original callback and bounds.
            Rect b = getBounds();
            if (original.isEmpty()) {
                int iw = image.getIntrinsicWidth();
                int ih = image.getIntrinsicHeight();
                if (centerCrop && iw > 0 && ih > 0 && !b.isEmpty()) {
                    int[] r = centerCropBounds(b.left, b.top, b.width(), b.height(), iw, ih);
                    image.setBounds(r[0], r[1], r[2], r[3]);
                } else {
                    image.setBounds(b);
                }
            } else {
                float scale=Math.max(b.width()/(float)original.width(),b.height()/(float)original.height());
                c.translate(b.exactCenterX(),b.exactCenterY());
                c.scale(scale,scale);
                c.translate(-original.exactCenterX(),-original.exactCenterY());
            }
            image.draw(c);
            if (original.isEmpty()) image.setBounds(original);
            c.restore();
        }
        public void setAlpha(int value) {}
        public void setColorFilter(ColorFilter filter) {}
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
