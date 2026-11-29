package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import java.lang.reflect.Method;

/** Layout of the standalone comment floor. Its fragment remains the owner of the list. */
public final class CommentFloorLayout implements BarColors.Target, View.OnAttachStateChangeListener {
    static final String ACTIVITY_CLASS = "com.hengye.share.module.statusdetail.StatusCommentFloorActivity";
    private static final int REPLY_ACTION = 0x7f0a0078;
    private static final int REPLY_LABEL = 0x7f120360;
    private static final int PENCIL = 0x7f0802d9;
    private static final int LIST = 0x7f0a0531;
    private static final int HEIGHT_DP = 48;
    private static final int BOTTOM_GAP_DP = 8;
    private static final int HIDE_THRESHOLD_DP = 24;

    private final ViewGroup root, body;
    private final View content;
    private final FrameLayout overlay;
    private final TextView capsule;
    private final CapsuleShadow shadow;
    private final SharedPreferences prefs;
    private final int[] location = new int[2];
    private final ViewTreeObserver.OnPreDrawListener preDraw = this::onPreDraw;
    private final ViewTreeObserver.OnScrollChangedListener legacyScroll = this::onLegacyScroll;
    private final SharedPreferences.OnSharedPreferenceChangeListener glassChanged = (preferences, key) -> {
        if (key == null || "glass_effect".equals(key)) refreshBarPalette();
    };
    private ViewTreeObserver observer;
    private View list;
    private Method legacyScrollOffset;
    private WindowInsets dispatchedInsets;
    private int baseListBottom, oldScrollOffset, scrolledDown;
    private int consecutiveCancels;
    private int rootWidth, rootHeight, densityDpi;
    private int fallbackColor, fallbackRadius;
    private boolean inner;
    private boolean scrollHidden, suppressed;

    static CommentFloorLayout find(Activity activity) {
        View decor = activity.getWindow().peekDecorView();
        if (decor == null) return null;
        View root = activity.findViewById(AdaptiveWindow.id(decor, "a_r"));
        Object tag = root != null ? root.getTag(root.getId()) : null;
        return tag instanceof CommentFloorLayout ? (CommentFloorLayout) tag : null;
    }

    public static void install(Activity activity, boolean selecting) {
        View decor = activity.getWindow().getDecorView();
        View root = activity.findViewById(AdaptiveWindow.id(decor, "a_r"));
        View body = activity.findViewById(AdaptiveWindow.id(decor, "za"));
        View content = body == null ? null : body.findViewById(AdaptiveWindow.id(decor, "content"));
        if (!(root instanceof ViewGroup) || !(body instanceof ViewGroup) || content == null
                || body.getParent() != root || content.getParent() != body) return;
        root.setTag(root.getId(), new CommentFloorLayout(activity, (ViewGroup) root, (ViewGroup) body, content, selecting));
    }

    private CommentFloorLayout(Activity activity, ViewGroup root, ViewGroup body, View content, boolean selecting) {
        this.root = root;
        this.body = body;
        this.content = content;
        prefs = SplitPreference.prefs(activity);
        if (selecting) {
            overlay = null;
            capsule = null;
            shadow = null;
        } else {
            // The base Activity already lays out under the navigation bar. Let the list fill it.
            root.setFitsSystemWindows(false);
            body.setFitsSystemWindows(false);
            root.setPadding(root.getPaddingLeft(), root.getPaddingTop(), root.getPaddingRight(), 0);
            body.setPadding(body.getPaddingLeft(), body.getPaddingTop(), body.getPaddingRight(), 0);

            overlay = new FrameLayout(activity);
            capsule = new TextView(activity);
            capsule.setText(REPLY_LABEL);
            capsule.setTextSize(14);
            capsule.setSingleLine();
            capsule.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            capsule.setPaddingRelative(dp(16), 0, dp(16), 0);
            Drawable icon = activity.getDrawable(PENCIL).mutate();
            icon.setBounds(0, 0, dp(20), dp(20));
            capsule.setCompoundDrawablesRelative(icon, null, null, null);
            capsule.setCompoundDrawablePadding(dp(8));
            capsule.setFocusable(true);
            // Manufacture the original action ID in an unattached menu and reuse the whole handler.
            MenuItem reply = new PopupMenu(activity, capsule).getMenu().add(0, REPLY_ACTION, 0, capsule.getText());
            capsule.setOnClickListener(view -> activity.onOptionsItemSelected(reply));
            overlay.addView(capsule, new FrameLayout.LayoutParams(-1, dp(HEIGHT_DP), Gravity.BOTTOM | Gravity.LEFT));
            shadow = new CapsuleShadow(activity);
            overlay.getOverlay().add(shadow);
            overlay.setOnApplyWindowInsetsListener((view, insets) -> {
                dispatchedInsets = insets;
                return insets;
            });
            root.addView(overlay, new ViewGroup.LayoutParams(-1, -1));
            refreshBarPalette();
        }

        int[] window = AdaptiveWindow.window(root);
        updateColumn(dp(window[0]), AdaptiveWindow.useRail(window[2]));
        root.addOnAttachStateChangeListener(this);
        if (root.isAttachedToWindow()) onViewAttachedToWindow(root);
    }

    public static int columnLeftPx(int width, boolean inner, float density) {
        return (width - columnWidthPx(width, inner, density)) / 2;
    }

    public static int columnRightPx(int width, boolean inner, float density) {
        return columnLeftPx(width, inner, density) + columnWidthPx(width, inner, density);
    }

    private static int columnWidthPx(int width, boolean inner, float density) {
        return inner ? Math.min(width, Math.round(FeedColumns.MAX_COLUMN_DP * density)) : width;
    }

    private boolean updateColumn(int width, boolean inner) {
        if (width <= 0) return false;
        float density = root.getResources().getDisplayMetrics().density;
        int left = columnLeftPx(width, inner, density);
        int right = columnRightPx(width, inner, density);
        ViewGroup.LayoutParams params = content.getLayoutParams();
        int contentWidth = inner ? right - left : ViewGroup.LayoutParams.MATCH_PARENT;
        if (params.width == contentWidth) return false;
        params.width = contentWidth;
        content.setLayoutParams(params);
        return true;
    }

    int setCapsuleSuppressed(boolean value) {
        if (capsule == null || value == suppressed) return -1;
        int visibility = capsule.getVisibility();
        suppressed = value;
        if (suppressed) {
            capsule.setVisibility(View.INVISIBLE);
            shadow.setVisibility(View.GONE);
        }
        overlay.invalidate();
        return visibility;
    }

    private boolean onPreDraw() {
        int densityDpi = root.getResources().getDisplayMetrics().densityDpi;
        if (rootWidth != root.getWidth() || rootHeight != root.getHeight() || this.densityDpi != densityDpi) {
            rootWidth = root.getWidth();
            rootHeight = root.getHeight();
            this.densityDpi = densityDpi;
            inner = AdaptiveWindow.useRail(AdaptiveWindow.window(root)[2]);
        }
        int columnSpace = body.getWidth() - body.getPaddingLeft() - body.getPaddingRight();
        boolean changed = updateColumn(columnSpace, inner);
        if (capsule == null) return allowDraw(changed);

        bindList(content.findViewById(LIST));
        WindowInsets insets = Build.VERSION.SDK_INT >= 23 ? root.getRootWindowInsets() : null;
        if (insets == null) insets = dispatchedInsets;
        int bottom = insets == null ? dp(24) : AdaptiveWindow.bottomInset(insets, dp(24));
        if (insets != null) {
            int top = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top
                    : insets.getStableInsetTop();
            body.getLocationInWindow(location);
            int padding = Math.max(0, top - location[1]);
            if (padding != body.getPaddingTop()) {
                body.setPadding(body.getPaddingLeft(), padding, body.getPaddingRight(), 0);
                changed = true;
            }
        }
        capsule.setVisibility(suppressed || scrollHidden || (insets != null && Build.VERSION.SDK_INT >= 30
                && insets.isVisible(WindowInsets.Type.ime())) ? View.INVISIBLE : View.VISIBLE);

        int contentLeft = body.getLeft() + content.getLeft() - overlay.getLeft();
        int contentRight = contentLeft + content.getWidth();
        int left = Math.max(dp(16), contentLeft);
        int right = Math.max(dp(16), overlay.getWidth() - contentRight);
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) capsule.getLayoutParams();
        if (params.leftMargin != left || params.rightMargin != right || params.height != dp(HEIGHT_DP)
                || params.bottomMargin != bottom + dp(BOTTOM_GAP_DP)) {
            params.setMargins(left, 0, right, bottom + dp(BOTTOM_GAP_DP));
            params.height = dp(HEIGHT_DP);
            capsule.setLayoutParams(params);
            changed = true;
        }
        if (list != null) {
            int padding = baseListBottom + bottom + dp(64);
            if (list.getPaddingBottom() != padding) {
                list.setPadding(list.getPaddingLeft(), list.getPaddingTop(), list.getPaddingRight(), padding);
                changed = true;
            }
        }
        if (!allowDraw(changed)) return false;

        boolean dark = !BarColors.light(BarColors.surface());
        updateBackground(dark);
        if (capsule.getVisibility() == View.VISIBLE && capsule.getBackground() instanceof GlassCapsule)
            ((GlassCapsule) capsule.getBackground()).capture(content, capsule, overlay.getDrawingTime());
        int pad = shadow.pad;
        shadow.layout(0, 0, capsule.getWidth() + 2 * pad, capsule.getHeight() + 2 * pad);
        shadow.follow(capsule, true, dark);
        return true;
    }

    private boolean allowDraw(boolean changed) {
        if (FeedColumns.shouldCancelDraw(changed, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS)) {
            consecutiveCancels++;
            return false;
        }
        consecutiveCancels = 0;
        return true;
    }

    private void bindList(View next) {
        if (list == next) return;
        if (list != null && Build.VERSION.SDK_INT >= 23) list.setOnScrollChangeListener(null);
        list = next;
        scrolledDown = 0;
        scrollHidden = false;
        if (!(next instanceof ViewGroup)) {
            list = null;
            return;
        }
        baseListBottom = list.getPaddingBottom();
        ((ViewGroup) list).setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 23) {
            // RecyclerView dispatches the consumed delta as y - oldY to the platform listener.
            list.setOnScrollChangeListener((view, x, y, oldX, oldY) -> onListScroll(y - oldY));
        } else {
            try {
                legacyScrollOffset = list.getClass().getMethod("computeVerticalScrollOffset");
                oldScrollOffset = (int) legacyScrollOffset.invoke(list);
            } catch (ReflectiveOperationException failure) {
                legacyScrollOffset = null;
            }
        }
    }

    private void onLegacyScroll() {
        if (list == null || legacyScrollOffset == null) return;
        try {
            int offset = (int) legacyScrollOffset.invoke(list);
            onListScroll(offset - oldScrollOffset);
            oldScrollOffset = offset;
        } catch (ReflectiveOperationException failure) {
            legacyScrollOffset = null;
        }
    }

    private void onListScroll(int dy) {
        if (dy < 0) {
            scrolledDown = 0;
            scrollHidden = false;
        } else if (dy > 0 && !scrollHidden) {
            scrolledDown += dy;
            scrollHidden = scrolledDown >= dp(HIDE_THRESHOLD_DP);
        }
        overlay.invalidate();
    }

    @Override public void refreshBarPalette() {
        boolean dark = !BarColors.light(BarColors.surface());
        int ink = BarColors.secondary();
        capsule.setTextColor(ink);
        capsule.getCompoundDrawablesRelative()[0].setTint(ink);
        updateBackground(dark);
        capsule.invalidate();
    }

    private void updateBackground(boolean dark) {
        boolean glass = Build.VERSION.SDK_INT >= 31 && capsule.isHardwareAccelerated()
                && prefs.getBoolean("glass_effect", true);
        if (glass) {
            GlassCapsule.apply(capsule, dark);
            ((GlassCapsule) capsule.getBackground()).configureComment(capsule, dark);
            return;
        }
        int color = dark ? 0xe034474e : 0xe0ffffff;
        int radius = dp(HEIGHT_DP);
        if (capsule.getBackground() instanceof GradientDrawable && color == fallbackColor
                && radius == fallbackRadius) return;
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(radius / 2f);
        capsule.setBackground(background);
        fallbackColor = color;
        fallbackRadius = radius;
    }

    @Override public void onViewAttachedToWindow(View view) {
        observer = root.getViewTreeObserver();
        observer.addOnPreDrawListener(preDraw);
        if (capsule == null) return;
        if (Build.VERSION.SDK_INT < 23) observer.addOnScrollChangedListener(legacyScroll);
        prefs.registerOnSharedPreferenceChangeListener(glassChanged);
        BarColors.watch(this);
        overlay.requestApplyInsets();
        refreshBarPalette();
    }

    @Override public void onViewDetachedFromWindow(View view) {
        if (observer != null && observer.isAlive()) {
            observer.removeOnPreDrawListener(preDraw);
            observer.removeOnScrollChangedListener(legacyScroll);
        }
        observer = null;
        prefs.unregisterOnSharedPreferenceChangeListener(glassChanged);
        BarColors.forget(this);
    }

    private int dp(int value) { return AdaptiveWindow.dp(root, value); }
}
