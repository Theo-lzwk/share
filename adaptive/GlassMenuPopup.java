package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Rounded surfaces for ActionMenuPresenter menus and the Matisse album list.
 */
public final class GlassMenuPopup {
    public static final int CORNER_RADIUS_DP = 16;
    public static final int EDGE_MARGIN_DP = 8;
    public static final int VERTICAL_PADDING_DP = 6;
    public static final int VERTICAL_OFFSET_DP = 4;
    public static final int ELEVATION_DP = 10;
    private static final int ALBUM_WIDTH_DP = 216;
    private static final int ALBUM_MIN_WIDTH_DP = 120;
    private static final int ALBUM_EDGE_MARGIN_DP = 12;
    private static final int ALBUM_ROOT_ID = 0x7f0a0567; // a_q
    private static final int ALBUM_ROW_HEIGHT_ID = 0x7f070058; // album_item_height
    private static final int ALBUM_TITLE_COLOR_ATTR = 0x7f04002b; // ag
    private static final WeakHashMap<Activity, WeakReference<Object>> ALBUM_POPUPS = new WeakHashMap<>();

    public static final int LIGHT_GLASS_FILL = 0xCCFFFFFF;
    public static final int LIGHT_GLASS_FALLBACK_FILL = 0xEAFFFFFF;
    public static final int DARK_GLASS_FILL = 0xC41E2229;
    public static final int DARK_GLASS_FALLBACK_FILL = 0xE61F232A;
    public static final int LIGHT_SOLID_FILL = 0xFFFFFFFF;
    public static final int DARK_SOLID_FILL = 0xFF1F2228;

    public static final int LIGHT_GLASS_BORDER = 0x24000000;
    public static final int DARK_GLASS_BORDER = 0x33FFFFFF;
    public static final int LIGHT_SOLID_BORDER = 0x1A000000;
    public static final int DARK_SOLID_BORDER = 0x29FFFFFF;

    public static final int LIGHT_RIPPLE = 0x18000000;
    public static final int DARK_RIPPLE = 0x22FFFFFF;
    public static final int LIGHT_DIVIDER = 0x14000000;
    public static final int DARK_DIVIDER = 0x1FFFFFFF;

    private static volatile Field helperContextField;
    private static volatile Field helperAnchorField;
    private static volatile Field helperGravityField;
    private static volatile Field helperPopupField;
    private static volatile Method helperGetPopupMethod;
    private static volatile boolean helperReflectReady;

    private static volatile Field stdLpwField;
    private static volatile Field stdGravityField;
    private static volatile boolean stdReflectReady;

    private static volatile Field cascadeListField;
    private static volatile Field cascadeGravityField;
    private static volatile Field cascadeHasXField;
    private static volatile Field cascadeXField;
    private static volatile Field cascadeHasYField;
    private static volatile Field cascadeYField;
    private static volatile Field cascadeInfoLpwField;
    private static volatile boolean cascadeReflectReady;

    private static volatile Field lpwPopupField;
    private static volatile Field lpwListField;
    private static volatile Field lpwXOffsetField;
    private static volatile Field lpwYOffsetField;
    private static volatile Field lpwYOffsetSetField;
    private static volatile Field lpwGravityField;
    private static volatile boolean lpwReflectReady;
    private static volatile Field albumAnchorField;
    private static Field albumAdapterField;
    private static Field albumWidthField;
    private static Field albumHeightField;

    private GlassMenuPopup() {}

    /** Returns {glassFill, fallbackFill, border, ripple, divider}. */
    public static int[] resolveColors(boolean glassEnabled, boolean dark) {
        if (glassEnabled) {
            return dark
                    ? new int[]{DARK_GLASS_FILL, DARK_GLASS_FALLBACK_FILL, DARK_GLASS_BORDER, DARK_RIPPLE, DARK_DIVIDER}
                    : new int[]{LIGHT_GLASS_FILL, LIGHT_GLASS_FALLBACK_FILL, LIGHT_GLASS_BORDER, LIGHT_RIPPLE, LIGHT_DIVIDER};
        }
        return dark
                ? new int[]{DARK_SOLID_FILL, DARK_SOLID_FILL, DARK_SOLID_BORDER, DARK_RIPPLE, DARK_DIVIDER}
                : new int[]{LIGHT_SOLID_FILL, LIGHT_SOLID_FILL, LIGHT_SOLID_BORDER, LIGHT_RIPPLE, LIGHT_DIVIDER};
    }

    public static boolean shouldRightAlign(int anchorLeft, int anchorWidth, int displayLeft, int displayRight) {
        if (displayRight <= displayLeft) return true;
        int anchorCenter = anchorLeft + (anchorWidth / 2);
        int displayCenter = displayLeft + ((displayRight - displayLeft) / 2);
        return anchorCenter >= displayCenter;
    }

    public static int rightAlignedHorizontalOffset(int anchorRight, int displayRight, int edgeMarginPx) {
        if (displayRight <= 0 || edgeMarginPx <= 0) return 0;
        int maxRight = displayRight - edgeMarginPx;
        return anchorRight > maxRight ? (maxRight - anchorRight) : 0;
    }

    public static int leftAlignedHorizontalOffset(int anchorLeft, int displayLeft, int edgeMarginPx) {
        if (edgeMarginPx <= 0) return 0;
        int minLeft = displayLeft + edgeMarginPx;
        return anchorLeft < minLeft ? (minLeft - anchorLeft) : 0;
    }

    public static int albumPopupLeft(int labelRight, int frameLeft, int frameRight, float density) {
        int right = Math.max(frameLeft, frameRight - Math.round(ALBUM_EDGE_MARGIN_DP * density));
        int minWidth = Math.min(right - frameLeft, Math.round(ALBUM_MIN_WIDTH_DP * density));
        return Math.max(frameLeft, Math.min(labelRight + Math.round(EDGE_MARGIN_DP * density), right - minWidth));
    }

    public static int albumPopupWidth(int popupLeft, int frameRight, float density) {
        int available = frameRight - Math.round(ALBUM_EDGE_MARGIN_DP * density) - popupLeft;
        return Math.max(0, Math.min(Math.round(ALBUM_WIDTH_DP * density), available));
    }

    public static void applyListSurface(PopupWindow popup, float density, boolean glassEnabled, boolean dark) {
        popup.setBackgroundDrawable(new MenuSurfaceDrawable(density, glassEnabled, dark));
        popup.setElevation(ELEVATION_DP * density);
    }

    public static void styleAlbumPopup(PopupWindow popup, Context context) {
        // The album rows use Matisse's themed title and count colors.
        TypedValue titleColor = new TypedValue();
        boolean dark = context.getTheme().resolveAttribute(ALBUM_TITLE_COLOR_ATTR, titleColor, true)
                && BarColors.light(titleColor.data);
        boolean glassEnabled = SplitPreference.prefs(context).getBoolean("glass_effect", true);
        float density = context.getResources().getDisplayMetrics().density;
        Drawable background = popup.getBackground();
        if (!(background instanceof MenuSurfaceDrawable)
                || !((MenuSurfaceDrawable) background).isPrepared(density, glassEnabled, dark)) {
            applyListSurface(popup, density, glassEnabled, dark);
        }
        if (Build.VERSION.SDK_INT >= 23) popup.setOverlapAnchor(false);
    }

    public static void beforeAlbumShow(Object lpw, View label) {
        Activity owner = BarColors.owner(label);
        if (owner != null) ALBUM_POPUPS.put(owner, new WeakReference<>(lpw));
        try {
            ensureLpwReflection(lpw.getClass());
            if (albumAnchorField == null) {
                Class<?> type = lpw.getClass();
                albumAdapterField = findField(type, "O00000oO");
                albumWidthField = findField(type, "O0000OOo");
                albumHeightField = findField(type, "O0000O0o");
                albumAnchorField = findField(type, "O0000oo0");
            }
            PopupWindow popup = (PopupWindow) lpwPopupField.get(lpw);
            if (popup.isShowing()) return;
            View anchor = (View) albumAnchorField.get(lpw);
            View albumRoot = owner != null ? owner.findViewById(ALBUM_ROOT_ID) : null;
            if (anchor == null || albumRoot == null || !label.isLaidOut()) return;
            styleAlbumPopup(popup, owner);
            float density = label.getResources().getDisplayMetrics().density;

            Rect frame = new Rect();
            anchor.getWindowVisibleDisplayFrame(frame);
            int[] position = new int[2];
            albumRoot.getLocationOnScreen(position);
            if (!frame.intersect(position[0], position[1],
                    position[0] + albumRoot.getWidth(), position[1] + albumRoot.getHeight())) return;

            label.getLocationOnScreen(position);
            int labelRight = position[0] + label.getWidth();
            int left = albumPopupLeft(labelRight, frame.left, frame.right, density);
            int width = albumPopupWidth(left, frame.right, density);
            // A long album name can leave too little room for a usable row on its right.
            int top = Math.max(frame.top, position[1] + (left < labelRight ? label.getHeight() : 0));
            if (width == 0 || top >= frame.bottom) return;

            ListAdapter adapter = (ListAdapter) albumAdapterField.get(lpw);
            int rowHeight = label.getResources().getDimensionPixelSize(ALBUM_ROW_HEIGHT_ID);
            int rows = Math.min(6, adapter.getCount());
            int height = rows * rowHeight + 2 * Math.round(VERTICAL_PADDING_DP * density);
            anchor.getLocationOnScreen(position);
            lpwGravityField.setInt(lpw, Gravity.LEFT);
            lpwXOffsetField.setInt(lpw, left - position[0]);
            lpwYOffsetField.setInt(lpw, top - (position[1] + anchor.getHeight()));
            lpwYOffsetSetField.setBoolean(lpw, true);
            albumWidthField.setInt(lpw, width);
            albumHeightField.setInt(lpw, Math.min(height, frame.bottom - top));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    static void dismissAlbumPopup(Activity activity) {
        WeakReference<Object> reference = ALBUM_POPUPS.remove(activity);
        Object lpw = reference == null ? null : reference.get();
        if (lpw == null) return;
        try {
            ensureLpwReflection(lpw.getClass());
            PopupWindow popup = (PopupWindow) lpwPopupField.get(lpw);
            if (popup.isShowing()) {
                // Use ListPopupWindow's dismissal to clear its list and pending resize work.
                findNoArgMethod(lpw.getClass(), "dismiss").invoke(lpw);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    public static void afterAlbumShow(Object lpw, View label) {
        try {
            ensureLpwReflection(lpw.getClass());
            PopupWindow popup = (PopupWindow) lpwPopupField.get(lpw);
            ListView list = (ListView) lpwListField.get(lpw);
            if (!popup.isShowing() || list == null || !(popup.getBackground() instanceof MenuSurfaceDrawable)) return;
            MenuSurfaceDrawable surface = (MenuSurfaceDrawable) popup.getBackground();
            if (surface.albumAttached) return;
            View host = attachListSurface(list, surface, false);
            surface.albumAttached = true;
            new PopupController(list, host, label, BarColors.owner(label), surface,
                    surface.glassEnabled, surface.density, null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    public static View.OnTouchListener wrapAlbumDrag(Object lpw, View.OnTouchListener forwarding) {
        try {
            ensureLpwReflection(lpw.getClass());
            PopupWindow popup = (PopupWindow) lpwPopupField.get(lpw);
            return new View.OnTouchListener() {
                private Runnable pendingLongPressStyle;

                @Override public boolean onTouch(View label, MotionEvent event) {
                    int action = event.getActionMasked();
                    boolean down = action == MotionEvent.ACTION_DOWN;
                    if ((down || action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)
                            && pendingLongPressStyle != null) {
                        label.removeCallbacks(pendingLongPressStyle);
                        pendingLongPressStyle = null;
                    }
                    if ((down || action == MotionEvent.ACTION_MOVE) && !popup.isShowing()) {
                        beforeAlbumShow(lpw, label);
                    }
                    boolean consumed = forwarding.onTouch(label, event);
                    if (popup.isShowing()) {
                        afterAlbumShow(lpw, label);
                    } else if (down) {
                        // ForwardingListener opens asynchronously at the midpoint of these timeouts.
                        long delay = (ViewConfiguration.getTapTimeout() + ViewConfiguration.getLongPressTimeout()) / 2L;
                        pendingLongPressStyle = () -> {
                            pendingLongPressStyle = null;
                            if (popup.isShowing()) afterAlbumShow(lpw, label);
                        };
                        label.postDelayed(pendingLongPressStyle, delay + 1);
                    }
                    return consumed;
                }
            };
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return forwarding;
        }
    }

    public static void beforeShow(Object helper) {
        if (helper == null) return;
        try {
            ensureHelperReflection(helper.getClass());
            View anchor = (View) helperAnchorField.get(helper);
            Context context = (Context) helperContextField.get(helper);
            if (anchor == null || context == null) return;

            float density = anchor.getResources().getDisplayMetrics().density;
            int edgeMarginPx = Math.round(EDGE_MARGIN_DP * density);
            int verticalOffsetPx = Math.round(VERTICAL_OFFSET_DP * density);

            Rect display = new Rect();
            anchor.getWindowVisibleDisplayFrame(display);
            if (display.right <= display.left) {
                display.left = 0;
                display.right = anchor.getResources().getDisplayMetrics().widthPixels;
            }
            int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            int anchorLeft = loc[0];
            int anchorWidth = anchor.getWidth();
            int anchorRight = anchorLeft + anchorWidth;

            boolean rightAlign = shouldRightAlign(anchorLeft, anchorWidth, display.left, display.right);
            int targetGravity = rightAlign ? Gravity.END : Gravity.START;
            int xoff = rightAlign
                    ? rightAlignedHorizontalOffset(anchorRight, display.right, edgeMarginPx)
                    : leftAlignedHorizontalOffset(anchorLeft, display.left, edgeMarginPx);

            helperGravityField.setInt(helper, targetGravity);
            Object menuPopup = helperGetPopupMethod.invoke(helper);
            if (menuPopup == null) return;

            boolean glassEnabled = SplitPreference.prefs(context).getBoolean("glass_effect", true);
            boolean dark = !BarColors.light(BarColors.surface());

            String popupClass = menuPopup.getClass().getName();
            if ("O00OoOO".equals(popupClass)) {
                ensureStandardReflection(menuPopup.getClass());
                stdGravityField.setInt(menuPopup, targetGravity);
                Object lpw = stdLpwField.get(menuPopup);
                if (lpw != null) {
                    ensureLpwReflection(lpw.getClass());
                    lpwGravityField.setInt(lpw, targetGravity);
                    lpwXOffsetField.setInt(lpw, xoff);
                    lpwYOffsetField.setInt(lpw, verticalOffsetPx);
                    lpwYOffsetSetField.setBoolean(lpw, true);
                    PopupWindow pw = (PopupWindow) lpwPopupField.get(lpw);
                    if (pw != null) {
                        applyListSurface(pw, density, glassEnabled, dark);
                    }
                }
            } else if ("O00OOoo".equals(popupClass)) {
                ensureCascadeReflection(menuPopup.getClass());
                cascadeGravityField.setInt(menuPopup, targetGravity);
                cascadeHasXField.setBoolean(menuPopup, true);
                cascadeXField.setInt(menuPopup, xoff);
                cascadeHasYField.setBoolean(menuPopup, true);
                cascadeYField.setInt(menuPopup, verticalOffsetPx);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    public static void afterShow(Object helper) {
        if (helper == null) return;
        try {
            ensureHelperReflection(helper.getClass());
            View anchor = (View) helperAnchorField.get(helper);
            Context context = (Context) helperContextField.get(helper);
            Object menuPopup = helperPopupField.get(helper);
            if (anchor == null || context == null || menuPopup == null) return;

            boolean glassEnabled = SplitPreference.prefs(context).getBoolean("glass_effect", true);
            boolean dark = !BarColors.light(BarColors.surface());
            float density = anchor.getResources().getDisplayMetrics().density;
            Activity owner = BarColors.owner(anchor);

            List<Object> popups = collectListPopups(menuPopup);
            for (Object lpw : popups) {
                styleListPopup(lpw, anchor, owner, density, glassEnabled, dark);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    private static List<Object> collectListPopups(Object menuPopup) throws ReflectiveOperationException {
        List<Object> result = new ArrayList<>(2);
        String name = menuPopup.getClass().getName();
        if ("O00OoOO".equals(name)) {
            ensureStandardReflection(menuPopup.getClass());
            Object lpw = stdLpwField.get(menuPopup);
            if (lpw != null) result.add(lpw);
        } else if ("O00OOoo".equals(name)) {
            ensureCascadeReflection(menuPopup.getClass());
            Object listObj = cascadeListField.get(menuPopup);
            if (listObj instanceof List) {
                List<?> infos = (List<?>) listObj;
                for (Object info : infos) {
                    if (info == null) continue;
                    if (cascadeInfoLpwField == null) {
                        Field f = findField(info.getClass(), "O000000o");
                        cascadeInfoLpwField = f;
                    }
                    Object lpw = cascadeInfoLpwField != null ? cascadeInfoLpwField.get(info) : null;
                    if (lpw != null) result.add(lpw);
                }
            }
        }
        return result;
    }

    private static void styleListPopup(Object lpw, View anchor, Activity owner,
            float density, boolean glassEnabled, boolean dark) throws ReflectiveOperationException {
        ensureLpwReflection(lpw.getClass());
        PopupWindow pw = (PopupWindow) lpwPopupField.get(lpw);
        Object lvObj = lpwListField.get(lpw);
        if (pw == null || !(lvObj instanceof ListView)) return;
        ListView listView = (ListView) lvObj;

        int[] palette = resolveColors(glassEnabled, dark);
        int textColor = BarColors.foreground();
        int subColor = BarColors.secondary();
        int accentColor = BarColors.accent();
        int dividerColor = palette[4];
        Drawable background = pw.getBackground();
        if (!(background instanceof MenuSurfaceDrawable)) applyListSurface(pw, density, glassEnabled, dark);
        MenuSurfaceDrawable surface = (MenuSurfaceDrawable) pw.getBackground();
        View surfaceHost = attachListSurface(listView, surface, background != surface);

        Runnable styleRows = () -> styleMenuTree(listView, textColor, subColor, dividerColor, accentColor);
        styleRows.run();
        listView.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override public void onChildViewAdded(View parent, View child) {
                styleMenuTree(child, textColor, subColor, dividerColor, accentColor);
            }
            @Override public void onChildViewRemoved(View parent, View child) {}
        });

        new PopupController(listView, surfaceHost, anchor, owner, surface, glassEnabled, density, styleRows);
    }

    private static View attachListSurface(ListView list, MenuSurfaceDrawable surface, boolean refreshElevation) {
        View host = list.getParent() instanceof View ? (View) list.getParent() : list;
        if (host.getBackground() != surface) {
            host.setBackground(surface);
            host.setPadding(0, surface.vPadPx, 0, surface.vPadPx);
        }
        host.setClipToOutline(true);
        if (refreshElevation && host != list && host.getParent() instanceof View) {
            ((View) host.getParent()).setElevation(ELEVATION_DP * surface.density);
        }
        if (host == list) list.setClipToPadding(false);
        list.setOverScrollMode(View.OVER_SCROLL_NEVER);
        list.setVerticalScrollBarEnabled(false);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setSelector(buildSelector(surface.rippleColor));
        return host;
    }

    private static Drawable buildSelector(int rippleColor) {
        StateListDrawable pressed = new StateListDrawable();
        pressed.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(rippleColor));
        pressed.addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(rippleColor));
        pressed.addState(new int[0], new ColorDrawable(Color.TRANSPARENT));
        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, new ColorDrawable(Color.WHITE));
        }
        return pressed;
    }

    private static void styleMenuTree(View view, int textColor, int subColor, int dividerColor, int accentColor) {
        if (view == null) return;
        if (view instanceof CompoundButton) {
            CompoundButton cb = (CompoundButton) view;
            ColorStateList tint = new ColorStateList(
                    new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{accentColor, subColor});
            cb.setButtonTintList(tint);
            cb.setTextColor(cb.isEnabled() ? textColor : disabledColor(textColor));
        } else if (view instanceof TextView) {
            TextView tv = (TextView) view;
            String idName = resourceEntryName(tv);
            boolean secondary = "shortcut".equals(idName) || tv.getId() == android.R.id.title;
            int target = secondary ? subColor : textColor;
            if (!tv.isEnabled()) target = disabledColor(target);
            if (tv.getCurrentTextColor() != target) {
                tv.setTextColor(target);
            }
        } else if (view instanceof ImageView) {
            ImageView iv = (ImageView) view;
            String idName = resourceEntryName(iv);
            if ("group_divider".equals(idName)) {
                iv.setBackgroundColor(dividerColor);
                iv.setColorFilter(dividerColor, PorterDuff.Mode.SRC_IN);
            } else {
                Drawable d = iv.getDrawable();
                if (d != null && !BarColors.isBitmapDrawable(d)) {
                    int iconInk = iv.isEnabled() ? textColor : disabledColor(textColor);
                    iv.setColorFilter(iconInk, PorterDuff.Mode.SRC_IN);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            if (!(view instanceof ListView)) {
                Drawable bg = view.getBackground();
                if (bg instanceof ColorDrawable) {
                    view.setBackground(null);
                }
            }
            for (int i = 0; i < group.getChildCount(); i++) {
                styleMenuTree(group.getChildAt(i), textColor, subColor, dividerColor, accentColor);
            }
        }
    }

    private static int disabledColor(int color) {
        int alpha = Math.round(((color >>> 24) & 0xff) * 0.45f);
        return (alpha << 24) | (color & 0x00ffffff);
    }

    private static String resourceEntryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id == 0) return "";
        try {
            return view.getResources().getResourceEntryName(id);
        } catch (RuntimeException ignored) {
            return "";
        }
    }

    private static final class PopupController
            implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final ListView listView;
        private final View surfaceHost;
        private final View anchor;
        private final Activity owner;
        private final MenuSurfaceDrawable surface;
        private final boolean glassEnabled;
        private final float density;
        private final Runnable styleRows;
        private final Rect region = new Rect();
        private final Rect requested = new Rect();
        private final int[] pos = new int[2];
        private final Handler handler = new Handler(Looper.getMainLooper());
        private boolean closed;
        private boolean pending;
        private boolean edgeChecked;
        private int generation;

        PopupController(ListView listView, View surfaceHost, View anchor, Activity owner,
                MenuSurfaceDrawable surface, boolean glassEnabled, float density,
                Runnable styleRows) {
            this.listView = listView;
            this.surfaceHost = surfaceHost;
            this.anchor = anchor;
            this.owner = owner;
            this.surface = surface;
            this.glassEnabled = glassEnabled;
            this.density = density;
            this.styleRows = styleRows;
            listView.addOnAttachStateChangeListener(this);
            listView.getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override public boolean onPreDraw() {
            if (closed) return true;
            if (styleRows != null) styleRows.run();
            ensureRightEdgeInset();
            if (glassEnabled && Build.VERSION.SDK_INT >= 31) {
                maybeCaptureBackdrop();
            }
            return true;
        }

        private void ensureRightEdgeInset() {
            if (edgeChecked || surfaceHost.getWidth() <= 0) return;
            View root = surfaceHost.getRootView();
            if (root == null || !(root.getLayoutParams() instanceof WindowManager.LayoutParams)) return;
            edgeChecked = true;
            Rect display = new Rect();
            anchor.getWindowVisibleDisplayFrame(display);
            if (display.right <= display.left) return;
            surfaceHost.getLocationOnScreen(pos);
            int marginPx = Math.round(EDGE_MARGIN_DP * density);
            int overflowRight = (pos[0] + surfaceHost.getWidth()) - (display.right - marginPx);
            if (overflowRight > 1) {
                WindowManager wm = (WindowManager) root.getContext().getSystemService(Context.WINDOW_SERVICE);
                if (wm != null) {
                    WindowManager.LayoutParams lp = (WindowManager.LayoutParams) root.getLayoutParams();
                    lp.x -= overflowRight;
                    try {
                        wm.updateViewLayout(root, lp);
                    } catch (RuntimeException ignored) {
                    }
                }
            }
        }

        private boolean locateBackdropRegion() {
            if (owner == null || owner.isFinishing() || owner.isDestroyed()) return false;
            Window source = owner.getWindow();
            if (source == null) return false;
            View decor = source.peekDecorView();
            if (decor == null || !decor.isAttachedToWindow() || !surfaceHost.isHardwareAccelerated()) return false;
            if (decor.getDisplay() == null || surfaceHost.getDisplay() == null
                    || decor.getDisplay().getDisplayId() != surfaceHost.getDisplay().getDisplayId()) return false;
            if ((source.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) return false;
            int w = surfaceHost.getWidth();
            int h = surfaceHost.getHeight();
            if (w <= 0 || h <= 0) return false;

            surfaceHost.getLocationOnScreen(pos);
            region.set(pos[0], pos[1], pos[0] + w, pos[1] + h);
            decor.getLocationOnScreen(pos);
            region.offset(-pos[0], -pos[1]);
            if (region.left < 0) region.left = 0;
            if (region.top < 0) region.top = 0;
            if (region.right > decor.getWidth()) region.right = decor.getWidth();
            if (region.bottom > decor.getHeight()) region.bottom = decor.getHeight();
            if (region.width() < 8 || region.height() < 8) return false;
            decor.getLocationInWindow(pos);
            region.offset(pos[0], pos[1]);
            return true;
        }

        private void maybeCaptureBackdrop() {
            if (!locateBackdropRegion()) return;
            if (region.equals(requested) || pending) return;
            requested.set(region);
            int ticket = ++generation;
            int bw = Math.max(4, (region.width() + 3) / 4);
            int bh = Math.max(4, (region.height() + 3) / 4);
            Bitmap capture = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
            pending = true;
            try {
                PixelCopy.request(owner.getWindow(), new Rect(region), capture, result -> {
                    pending = false;
                    if (closed || ticket != generation || result != PixelCopy.SUCCESS) {
                        capture.recycle();
                        return;
                    }
                    surface.setBackdropBitmap(capture);
                    surfaceHost.invalidate();
                }, handler);
            } catch (IllegalArgumentException | IllegalStateException ignored) {
                pending = false;
                capture.recycle();
            }
        }

        @Override public void onViewAttachedToWindow(View v) {}

        @Override public void onViewDetachedFromWindow(View v) {
            closed = true;
            generation++;
            listView.removeOnAttachStateChangeListener(this);
            ViewTreeObserver observer = listView.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
            }
            surface.release();
        }
    }

    private static final class MenuSurfaceDrawable extends Drawable {
        private final float density;
        private final float radiusPx;
        private final int vPadPx;
        private final boolean glassEnabled;
        private final boolean dark;
        private final int rippleColor;
        private final int glassFill;
        private final int fallbackFill;
        private final int borderColor;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final RectF boundsF = new RectF();
        private final RectF borderF = new RectF();
        private final Path clipPath = new Path();
        private Object blurNode;
        private int blurWidth;
        private int blurHeight;
        private boolean albumAttached;

        MenuSurfaceDrawable(float density, boolean glassEnabled, boolean dark) {
            this.density = density;
            this.radiusPx = CORNER_RADIUS_DP * density;
            this.vPadPx = Math.round(VERTICAL_PADDING_DP * density);
            this.glassEnabled = glassEnabled;
            this.dark = dark;
            int[] colors = resolveColors(glassEnabled, dark);
            this.glassFill = colors[0];
            this.fallbackFill = colors[1];
            this.borderColor = colors[2];
            this.rippleColor = colors[3];
            fillPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(Math.max(1f, density * 0.75f));
            borderPaint.setColor(borderColor);
        }

        boolean isPrepared(float density, boolean glassEnabled, boolean dark) {
            return !albumAttached && this.density == density && this.glassEnabled == glassEnabled && this.dark == dark;
        }

        void setBackdropBitmap(Bitmap bitmap) {
            if (bitmap == null || bitmap.isRecycled()) return;
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    int w = bitmap.getWidth();
                    int h = bitmap.getHeight();
                    RenderNode node = new RenderNode("Share overflow menu backdrop");
                    node.setPosition(0, 0, w, h);
                    float blurRadius = 8f * density;
                    node.setRenderEffect(RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP));
                    Canvas record = node.beginRecording(w, h);
                    try {
                        record.drawBitmap(bitmap, null, new Rect(0, 0, w, h), bitmapPaint);
                    } finally {
                        node.endRecording();
                    }
                    blurNode = node;
                    blurWidth = w;
                    blurHeight = h;
                    invalidateSelf();
                } catch (RuntimeException ignored) {
                }
            }
            bitmap.recycle();
        }

        void release() {
            if (Build.VERSION.SDK_INT >= 31 && blurNode instanceof RenderNode) {
                ((RenderNode) blurNode).discardDisplayList();
            }
            blurNode = null;
        }

        @Override public boolean getPadding(Rect padding) {
            padding.set(0, vPadPx, 0, vPadPx);
            return true;
        }

        @Override protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            boundsF.set(bounds);
            float inset = borderPaint.getStrokeWidth() * 0.5f;
            borderF.set(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset);
            clipPath.rewind();
            clipPath.addRoundRect(boundsF, radiusPx, radiusPx, Path.Direction.CW);
        }

        @Override public void getOutline(Outline outline) {
            Rect b = getBounds();
            if (!b.isEmpty()) {
                outline.setRoundRect(b, radiusPx);
                outline.setAlpha(glassEnabled ? 0.68f : 1f);
            }
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int saved = canvas.save();
            canvas.clipPath(clipPath);
            boolean drewBlur = false;
            if (glassEnabled && Build.VERSION.SDK_INT >= 31 && blurNode instanceof RenderNode
                    && canvas.isHardwareAccelerated() && blurWidth > 0 && blurHeight > 0) {
                canvas.save();
                canvas.translate(b.left, b.top);
                canvas.scale(b.width() / (float) blurWidth, b.height() / (float) blurHeight);
                canvas.drawRenderNode((RenderNode) blurNode);
                canvas.restore();
                drewBlur = true;
            }
            fillPaint.setColor(drewBlur ? glassFill : fallbackFill);
            canvas.drawRoundRect(boundsF, radiusPx, radiusPx, fillPaint);
            canvas.restoreToCount(saved);

            float borderRadius = Math.max(0f, radiusPx - borderPaint.getStrokeWidth() * 0.5f);
            canvas.drawRoundRect(borderF, borderRadius, borderRadius, borderPaint);
        }

        @Override public void setAlpha(int alpha) {}

        @Override public void setColorFilter(ColorFilter colorFilter) {}

        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void ensureHelperReflection(Class<?> clazz) throws ReflectiveOperationException {
        if (helperReflectReady) return;
        helperContextField = findField(clazz, "O000000o");
        helperAnchorField = findField(clazz, "O00000oo");
        helperGravityField = findField(clazz, "O0000O0o");
        helperPopupField = findField(clazz, "O0000Oo");
        helperGetPopupMethod = findNoArgMethod(clazz, "O000000o");
        helperReflectReady = true;
    }

    private static void ensureStandardReflection(Class<?> clazz) throws ReflectiveOperationException {
        if (stdReflectReady) return;
        stdLpwField = findField(clazz, "O0000Oo");
        stdGravityField = findField(clazz, "O0000oOo");
        stdReflectReady = true;
    }

    private static void ensureCascadeReflection(Class<?> clazz) throws ReflectiveOperationException {
        if (cascadeReflectReady) return;
        cascadeListField = findField(clazz, "O0000Oo");
        cascadeGravityField = findField(clazz, "O0000o0O");
        cascadeHasXField = findField(clazz, "O0000oO");
        cascadeXField = findField(clazz, "O0000oOo");
        cascadeHasYField = findField(clazz, "O0000oOO");
        cascadeYField = findField(clazz, "O0000oo0");
        cascadeReflectReady = true;
    }

    private static void ensureLpwReflection(Class<?> clazz) throws ReflectiveOperationException {
        if (lpwReflectReady) return;
        lpwPopupField = findField(clazz, "O000O0oO");
        lpwListField = findField(clazz, "O00000oo");
        lpwXOffsetField = findField(clazz, "O0000Oo0");
        lpwYOffsetField = findField(clazz, "O0000Oo");
        lpwYOffsetSetField = findField(clazz, "O0000Ooo");
        lpwGravityField = findField(clazz, "O0000o0O");
        lpwReflectReady = true;
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name + " on " + clazz.getName());
    }

    private static Method findNoArgMethod(Class<?> clazz, String name) throws NoSuchMethodException {
        for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name + "() on " + clazz.getName());
    }
}
