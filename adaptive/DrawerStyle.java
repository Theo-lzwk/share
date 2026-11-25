package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.*;
import android.widget.FrameLayout;

/** Own only the home drawer's profile block. The presenter keeps its original header and menu adapter. */
final class DrawerStyle {
    private final Activity activity;
    private FrameLayout navigation;
    private ViewGroup profile;
    private View header, menu;
    private int lastSurface, lastInset = -1;
    private boolean opened, darkStatusIcons;
    private Drawable sampledBackground;
    private final ColorDrawable drawerBackground = new DrawerSurface();

    /**
     * The app's DrawerLayout (smali/oOoOo0O0.10.smali drawChild, ~2747-2822) clips the content
     * and the scrim out of the whole drawer rect when the drawer background reports OPAQUE.
     * The drawer's rounded right corners would then show the bare window color, so the plain
     * fill reports TRANSLUCENT. The corners stay rounded only by the single outline clip below.
     */
    static final class DrawerSurface extends ColorDrawable {
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
    private final Bitmap pixel = Bitmap.createBitmap(1,1,Bitmap.Config.ARGB_8888);
    private final Canvas sample = new Canvas(pixel);

    DrawerStyle(Activity activity) { this.activity = activity; }

    private boolean bind() {
        View root = activity.getWindow().getDecorView();
        FrameLayout nav = root.findViewById(AdaptiveWindow.id(root,"a5v"));
        if (nav == null) return false;
        ViewGroup block = nav.findViewById(AdaptiveWindow.id(nav,"a_k"));
        View list = nav.findViewById(AdaptiveWindow.id(nav,"lj"));
        if (block == null || list == null || !(block.getParent() instanceof ViewGroup)) return false;
        navigation = nav;
        profile = block;
        header = (ViewGroup)block.getParent(); // Both the optional cover image and profile.
        menu = list;
        ((ViewGroup)header.getParent()).removeView(header);
        nav.addView(header,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
        final int radius = AdaptiveWindow.dp(nav,16);
        // Composite the cover and opaque surface together before masking their shared edge.
        nav.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        nav.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline outline) {
                outline.setRoundRect(-radius,0,v.getWidth(),v.getHeight(),radius);
            }
        });
        nav.setClipToOutline(true);
        return true;
    }

    void update(int inset, int surface, boolean dark) {
        if (navigation == null && !bind()) return;
        if (lastInset != inset) {
            lastInset = inset;
            // Original header has equal base top and bottom padding; use the live cutout inset.
            profile.setPadding(profile.getPaddingLeft(),profile.getPaddingBottom()+inset,
                    profile.getPaddingRight(),profile.getPaddingBottom());
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams)menu.getLayoutParams();
        if (lp.topMargin != header.getHeight()) {
            lp.topMargin = header.getHeight();
            menu.setLayoutParams(lp);
        }
        int color = dark ? surface | 0xff000000 : Color.WHITE;
        if (lastSurface != color) {
            lastSurface = color;
            drawerBackground.setColor(color);
        }
        if (navigation.getBackground() != drawerBackground) navigation.setBackground(drawerBackground);
        if (Build.VERSION.SDK_INT < 23) return;
        boolean visible = navigation.isShown() && navigation.getRight() > 0;
        Drawable bg = profile.getBackground();
        if (visible && (!opened || sampledBackground != bg)) {
            sampledBackground = bg;
            pixel.eraseColor(color);
            int saved = sample.save();
            sample.translate(-profile.getWidth()/2f,-Math.max(0,inset/2));
            try { header.draw(sample); }
            catch (IllegalArgumentException | IllegalStateException hardwareImage) {
                if (bg instanceof android.graphics.drawable.GradientDrawable) bg.draw(sample);
            } finally { sample.restoreToCount(saved); }
            int rgb = pixel.getPixel(0,0);
            darkStatusIcons = Color.red(rgb)*299+Color.green(rgb)*587+Color.blue(rgb)*114 >= 128000;
        }
        View decor = activity.getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        int next = (visible ? darkStatusIcons : !dark) ? flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                : flags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (next != flags) decor.setSystemUiVisibility(next);
        opened = visible;
    }
}
