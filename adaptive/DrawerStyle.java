package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.StateSet;
import android.view.*;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/** Own only the home drawer's profile block. The presenter keeps its original header and menu adapter. */
public final class DrawerStyle {
    private static final int ACCOUNT_TARGET_DP = 40;
    private static final int ACCOUNT_PLATE_DP = 32;
    private static final int ACCOUNT_ICON_DP = 18;
    private static final int ACCOUNT_GROUP_ICON = 0x7f0802e7; // @drawable/rn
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

    public static void styleAccountButton(ImageView button, TextView username, int color) {
        int target = AdaptiveWindow.dp(button, ACCOUNT_TARGET_DP);
        ViewGroup.LayoutParams params = button.getLayoutParams();
        if (params.width != target || params.height != target) {
            params.width = params.height = target;
            button.setLayoutParams(params);
        }
        int nameEnd = target + AdaptiveWindow.dp(button, 4);
        username.setPaddingRelative(username.getPaddingStart(), username.getPaddingTop(),
                nameEnd, username.getPaddingBottom());
        // The full target follows the username's existing click, including the area above its row.
        button.setOnClickListener(view -> username.callOnClick());

        int plate = AdaptiveWindow.dp(button, ACCOUNT_PLATE_DP);
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_selected}, accountPlate(target, plate, color, 0x42));
        background.addState(StateSet.WILD_CARD, accountPlate(target, plate, color, 0x24));
        button.setBackground(background);

        int iconSpace = target - AdaptiveWindow.dp(button, ACCOUNT_ICON_DP);
        int before = iconSpace / 2;
        int after = iconSpace - before;
        button.setPadding(before, before, after, after);
        button.setScaleType(ImageView.ScaleType.FIT_CENTER);
        button.setImageResource(ACCOUNT_GROUP_ICON);
        button.setImageTintList(ColorStateList.valueOf(color));
    }

    private static Drawable accountPlate(int target, int size, int color, int alpha) {
        GradientDrawable plate = new GradientDrawable();
        plate.setShape(GradientDrawable.OVAL);
        plate.setColor((color & 0x00ffffff) | (alpha << 24));
        int before = (target - size) / 2;
        int after = target - size - before;
        return new InsetDrawable(plate, before, before, after, after);
    }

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
        // Consume touches missed by drawer children before they reach HomeLayout.
        nav.setOnTouchListener((v, event) -> true);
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
