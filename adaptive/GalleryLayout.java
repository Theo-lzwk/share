package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import java.lang.ref.WeakReference;

public final class GalleryLayout extends FrameLayout implements AdaptiveWindow.Listener {
    static final boolean CORNER_BUTTONS = true;
    private LinearLayout buttons;
    private TextView thumbsButton, description;
    private int infoIndex = -1, infoCount = -1;
    private String infoCaption;
    private final android.content.SharedPreferences settings;
    private int[] windowSize;
    public void onWindowChanged(AdaptiveWindow.Mode mode, int w, int h, int sw) {
        windowSize = new int[]{w,h,sw};
        requestLayout();
    }
    public static float longImageScale(View image, int width, int height) {
        if (!containsImage(image)) return 0;
        int cap = AdaptiveWindow.window(image)[2] >= 600 ?
                AdaptiveWindow.dp(image,640) : image.getWidth();
        return MediaSizes.initial(image.getWidth(),image.getHeight(),width,height,cap);
    }

    public static float fitScale(View image, int width, int height) {
        return containsImage(image) ? MediaSizes.fit(image.getWidth(),image.getHeight(),width,height) : 0;
    }

    public static boolean toggleControls(View image) {
        return toggleControls(image,false);
    }

    public static boolean togglePhotoControls(View image) {
        return CORNER_BUTTONS && image != null && toggleControls(image,true);
    }

    private static boolean toggleControls(View image, boolean photo) {
        for (android.view.ViewParent p = image.getParent(); p != null; p = p.getParent()) {
            if (p instanceof GalleryLayout) {
                GalleryLayout gallery = (GalleryLayout)p;
                if (gallery.pages == null) return false;
                Context context = gallery.getContext();
                boolean useBack = !CORNER_BUTTONS || context.getSharedPreferences(
                        context.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                        .getBoolean("click_photo_back", true);
                if (useBack && (photo || AdaptiveWindow.window(gallery)[2] < 600)) return false;
                gallery.controlsVisible = !gallery.controlsVisible;
                gallery.requestLayout();
                return true;
            }
        }
        return false;
    }

    public static boolean containsImage(View image) {
        for (android.view.ViewParent p = image.getParent(); p != null; p = p.getParent())
            if (p instanceof GalleryLayout) return true;
        return false;
    }

    public interface Pages {
        int O00OoOo();
        int O00OoO0O();
        void selectImage(int index);
        String imageKey(int index);
        boolean loadThumbnail(int index, ImageView target);
        void clearThumbnail(ImageView target);
        String caption();
        boolean onLongClick(View source);
    }

    public interface ThumbnailSource { String thumbnailKey(); }
    private static final int THUMB_SIZE = 96;
    private static final class Thumbnails {
        static final LruCache<String, Bitmap> ready = new LruCache<>(64);
        static final LruCache<String, WeakReference<ImageView>> pending = new LruCache<>(64);
    }

    public static void remember(ImageView image, String key) {
        if (key == null || Thumbnails.ready.get(key) != null) return;
        if (image instanceof ThumbnailSource && !key.equals(((ThumbnailSource)image).thumbnailKey())) return;
        Drawable drawable = image.getDrawable();
        while (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable)drawable;
            int last = layers.getNumberOfLayers() - 1;
            drawable = last < 0 ? null : layers.getDrawable(last);
        }
        if (drawable == null || drawable instanceof ColorDrawable || drawable.getConstantState() == null) {
            WeakReference<ImageView> ref = Thumbnails.pending.get(key);
            if (image instanceof ThumbnailSource && (ref == null || ref.get() != image))
                Thumbnails.pending.put(key, new WeakReference<>(image));
            return;
        }
        Bitmap preview;
        if (drawable instanceof BitmapDrawable) {
            Bitmap source = ((BitmapDrawable)drawable).getBitmap();
            if (source == null || source.isRecycled()) return;
            int side = Math.min(source.getWidth(), source.getHeight());
            Matrix matrix = new Matrix();
            matrix.setScale((float)THUMB_SIZE/side, (float)THUMB_SIZE/side);
            preview = Bitmap.createBitmap(source, (source.getWidth()-side)/2, (source.getHeight()-side)/2,
                    side, side, matrix, true);
            if (preview == source) preview = source.copy(Bitmap.Config.ARGB_8888, false);
        } else {
            Drawable copy = drawable.getConstantState().newDrawable(image.getResources()).mutate();
            preview = Bitmap.createBitmap(THUMB_SIZE, THUMB_SIZE, Bitmap.Config.ARGB_8888);
            int width = Math.max(1,copy.getIntrinsicWidth()), height = Math.max(1,copy.getIntrinsicHeight());
            float scale = (float)THUMB_SIZE / Math.min(width,height);
            int dx = Math.round((THUMB_SIZE-width*scale)/2), dy = Math.round((THUMB_SIZE-height*scale)/2);
            copy.setBounds(dx,dy,THUMB_SIZE-dx,THUMB_SIZE-dy);
            copy.draw(new Canvas(preview));
        }
        if (preview != null) Thumbnails.ready.put(key,preview);
        Thumbnails.pending.remove(key);
    }

    private static Bitmap thumbnail(String key) {
        if (key == null) return null;
        Bitmap bitmap = Thumbnails.ready.get(key);
        if (bitmap != null) return bitmap;
        WeakReference<ImageView> ref = Thumbnails.pending.get(key);
        if (ref != null) {
            ImageView image = ref.get();
            if (image == null || !key.equals(((ThumbnailSource)image).thumbnailKey())) Thumbnails.pending.remove(key);
            else remember(image,key);
        }
        return Thumbnails.ready.get(key);
    }

    public static String plainCaption(String text) {
        if (text == null) return null;
        String plain = text.replace("\u200b","").replace("\ufffc","").trim();
        return plain.isEmpty() ? null : plain;
    }

    private Pages pages;
    private View pager;
    private LinearLayout footer, panel, strip;
    private HorizontalScrollView scroll;
    private int selected = -1, lastViewport, lastContentWidth;
    private TextView toggle;
    private boolean open, showThumbs = false, controlsVisible = true;
    private int bottom, safeLeft, safeRight, safeTop;
    public GalleryLayout(Context c, AttributeSet attrs) { super(c, attrs); settings = SplitPreference.prefs(c); }
    private int dp(int n) { return AdaptiveWindow.dp(this,n); }

    private TextView action(String label, LinearLayout parent) {
        TextView v = new TextView(getContext());
        v.setText(label);
        v.setTextColor(Color.WHITE);
        v.setGravity(Gravity.CENTER);
        v.setFocusable(true);
        parent.addView(v, -2, dp(48));
        v.setPadding(dp(12), 0, dp(12), 0);
        return v;
    }

    public void bind(Pages source) {
        pages = source;
        pager = findViewById(AdaptiveWindow.id(this,"apl"));
        footer = findViewById(AdaptiveWindow.id(this,"y9"));
        LinearLayout controls = buttons = new LinearLayout(getContext());
        controls.setGravity(CORNER_BUTTONS ? Gravity.RIGHT : Gravity.CENTER);
        controls.setTag("galleryControls");
        if (!CORNER_BUTTONS) footer.addView(controls);
        toggle = action("图片信息", controls);
        toggle.setOnClickListener(v -> { open = !open; requestLayout(); });
        if (CORNER_BUTTONS || pages.O00OoOo() > 1) {
            thumbsButton = action("缩略图", controls);
            thumbsButton.setOnClickListener(v -> {
                showThumbs = !showThumbs;
                requestLayout();
            });
        }
        if (CORNER_BUTTONS) {
            for (int i=0; i<controls.getChildCount(); i++) {
                View child = controls.getChildAt(i);
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams)child.getLayoutParams();
                lp.height = dp(40);
                lp.leftMargin = dp(8);
                GlassCapsule.apply(child,true);
            }
            controls.setPadding(0,dp(4),dp(8),0);
        }
        scroll = new HorizontalScrollView(getContext());
        strip = new LinearLayout(getContext());
        scroll.addView(strip);
        scroll.setPadding(dp(16),0,dp(16),0);
        scroll.setHorizontalScrollBarEnabled(false);
        TextView counter = footer.findViewById(AdaptiveWindow.id(this,"alr"));
        counter.setShadowLayer(dp(1),0,dp(1),Color.BLACK);
        footer.addView(scroll);
        if (CORNER_BUTTONS) footer.addView(controls);
        panel = new LinearLayout(getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(0xff212121);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        TextView caption = description = new TextView(getContext());
        caption.setText(pages.caption());
        caption.setTextColor(Color.WHITE);
        ScrollView body = new ScrollView(getContext());
        body.addView(caption);
        panel.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        action("图片操作", panel).setOnClickListener(v -> pages.onLongClick(v));
        addView(panel, new LayoutParams(-1, -2));
        requestLayout();
    }

    @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
        if (CORNER_BUTTONS && buttons != null && controlsVisible) {
            boolean blur = settings.getBoolean("glass_effect",true);
            for (int i=0; i<buttons.getChildCount(); i++) {
                View button = buttons.getChildAt(i);
                GlassCapsule glass = (GlassCapsule)button.getBackground();
                glass.configureGalleryButton(button,blur);
                glass.capture(pager,button,getDrawingTime());
            }
            if (open) updateDescription();
        }
        super.dispatchDraw(canvas);
    }

    private void updateDescription() {
        int index = pages.O00OoO0O(), count = pages.O00OoOo();
        String caption = pages.caption();
        if (index == infoIndex && count == infoCount && android.text.TextUtils.equals(caption,infoCaption)) return;
        infoIndex = index;
        infoCount = count;
        infoCaption = caption;
        String position = "第 " + (index+1) + " / " + count + " 张";
        description.setText(android.text.TextUtils.isEmpty(caption) ? position : position + "\n\n" + caption);
    }

    /** Coordinates include the content padding. Keep an already visible item stationary. */
    public static int scrollTarget(int left,int width,int viewport,int current,int content,int padding) {
        int target=current;
        if (left-padding<current) target=left-padding;
        else if (left+width+padding>current+viewport) target=left+width+padding-viewport;
        return Math.max(0,Math.min(target,content-viewport));
    }

    public static boolean isThumbnailTier(String url) {
        if (url==null) return false;
        return android.net.Uri.parse(url).getPathSegments().contains("thumbnail");
    }

    public static boolean originalTier(String url,String largeUrl) {
        java.util.List<String> parts=android.net.Uri.parse(url).getPathSegments();
        if (parts.contains("large") || parts.contains("woriginal")) return true;
        if (!url.equals(largeUrl)) return false;
        for (String tier : new String[]{"thumbnail","or480","wap360","webp360","bmiddle","wap720"})
            if (parts.contains(tier)) return false;
        return true;
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable shape=new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(6));
        return shape;
    }

    // Glide may change the intrinsic drawable size. This target already has two fixed dimensions.
    private static final class Preview extends ImageView {
        private boolean changingDrawable;
        Preview(Context context) { super(context); setScaleType(ScaleType.CENTER_CROP); }
        @Override public void setImageDrawable(Drawable drawable) {
            changingDrawable=true;
            try { super.setImageDrawable(drawable); }
            finally { changingDrawable=false; }
            invalidate();
        }
        @Override public void requestLayout() {
            if (!changingDrawable) super.requestLayout();
        }
        @Override protected void onDraw(Canvas canvas) {
            if (getDrawable()!=null) canvas.drawColor(0xff303030);
            super.onDraw(canvas);
        }
    }

    private final class Cell extends FrameLayout {
        final int index;
        final Preview image;
        final GradientDrawable border;
        String key;
        boolean loading;

        Cell(int index) {
            super(GalleryLayout.this.getContext());
            this.index=index;
            setBackground(rounded(0xff303030));
            setClipToOutline(true);
            border=rounded(Color.TRANSPARENT);
            border.setStroke(dp(2),Color.WHITE);
            TextView number=new TextView(getContext());
            number.setText(String.valueOf(index+1));
            number.setGravity(Gravity.CENTER);
            number.setTextColor(Color.WHITE);
            addView(number,new LayoutParams(-1,-1));
            image=new Preview(getContext());
            addView(image,new LayoutParams(dp(56),dp(56)));
            setContentDescription("第 " + (index+1) + " 张");
            setFocusable(true);
            setOnClickListener(v -> pages.selectImage(index));
            highlight(false);
        }
        void highlight(boolean active) {
            setForeground(active ? border : null);
            setAlpha(active ? 1f : .7f);
        }
        void bindKey(String next) {
            if (android.text.TextUtils.equals(key,next)) return;
            clear();
            key=next;
            image.setImageDrawable(null);
            if (isAttachedToWindow()) load();
        }
        void load() {
            if (key==null || loading || image.getDrawable()!=null) return;
            Bitmap bitmap = thumbnail(key);
            if (bitmap!=null) image.setImageBitmap(bitmap);
            else loading=pages.loadThumbnail(index,image);
        }
        void clear() {
            if (loading) pages.clearThumbnail(image);
            loading=false;
        }
        @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); load(); }
        @Override protected void onDetachedFromWindow() { clear(); super.onDetachedFromWindow(); }
    }

    private void thumbnails() {
        int count=pages.O00OoOo();
        if (strip.getChildCount()>count) strip.removeViews(count,strip.getChildCount()-count);
        for (int i=0;i<count;i++) {
            Cell cell=(Cell)strip.getChildAt(i);
            if (cell==null) {
                cell=new Cell(i);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(56),dp(56));
                lp.leftMargin=i==0 ? 0 : dp(4);
                strip.addView(cell,lp);
            }
            cell.bindKey(pages.imageKey(i));
        }
    }

    public static void pageChanged(View pager,int index) {
        if (pager!=null && pager.getParent() instanceof GalleryLayout)
            ((GalleryLayout)pager.getParent()).follow(index);
    }
    private void follow(int index) {
        if (scroll==null || !scroll.isShown() || index<0 || index>=strip.getChildCount()) return;
        Cell item=(Cell)strip.getChildAt(index);
        if (item.getWidth()==0 || scroll.getWidth()==0 || strip.isLayoutRequested()) return;
        boolean resized=lastViewport!=scroll.getWidth() || lastContentWidth!=strip.getWidth();
        if (selected==index && !resized) return;
        boolean animate=selected>=0 && selected!=index && !resized;
        if (selected!=index) {
            Cell old=(Cell)strip.getChildAt(selected);
            if (old!=null) old.highlight(false);
            item.highlight(true);
        }
        selected=index;
        lastViewport=scroll.getWidth();
        lastContentWidth=strip.getWidth();
        int padding=scroll.getPaddingLeft();
        int target=scrollTarget(padding+item.getLeft(),item.getWidth(),lastViewport,scroll.getScrollX(),
                lastContentWidth+2*padding,padding);
        if (scroll.getScrollX()!=target) {
            if (animate) scroll.smoothScrollTo(target,0);
            else scroll.scrollTo(target,0);
        }
    }
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b) {
        super.onLayout(changed,l,t,r,b);
        if (pages!=null) follow(pages.O00OoO0O());
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        bottom = AdaptiveWindow.bottomInset(insets, dp(24));
        if (android.os.Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
            safeLeft = insets.getDisplayCutout().getSafeInsetLeft();
            safeRight = insets.getDisplayCutout().getSafeInsetRight();
            safeTop = insets.getDisplayCutout().getSafeInsetTop();
        } else { safeLeft = safeRight = safeTop = 0; }
        requestLayout();
        return super.onApplyWindowInsets(insets);
    }

    @Override protected void onMeasure(int w, int h) {
        if (pages != null) {
            int[] size = windowSize != null ? windowSize : AdaptiveWindow.window(this);
            int width = size[0];
            int height = size[1];
            boolean wide = AdaptiveWindow.useRail(size[2]);
            boolean side = (wide || (CORNER_BUTTONS && width >= 600)) && width > height;
            boolean visible = (wide || CORNER_BUTTONS) && open && controlsVisible;
            footer.setVisibility((!CORNER_BUTTONS && !wide) || controlsVisible ? VISIBLE : GONE);
            LayoutParams info = (LayoutParams) panel.getLayoutParams();
            info.gravity = side ? Gravity.RIGHT : Gravity.BOTTOM;
            info.width = side ? dp(360) : -1;
            info.height = side ? -1 : MeasureSpec.getSize(h)/3;
            info.bottomMargin = side ? 0 : bottom;
            panel.setPadding(dp(16)+safeLeft, dp(16)+safeTop, dp(16)+safeRight, dp(16)+(side ? bottom : 0));
            panel.setVisibility(visible ? VISIBLE : GONE);
            LayoutParams stage = (LayoutParams) pager.getLayoutParams();
            stage.rightMargin = visible && side ? info.width : 0;
            stage.bottomMargin = visible && !side ? info.height + bottom : 0;
            LayoutParams foot = (LayoutParams) footer.getLayoutParams();
            foot.bottomMargin = Math.max(dp(25), bottom + dp(8)) + (visible && !side ? info.height : 0);
            foot.leftMargin = safeLeft;
            foot.rightMargin = stage.rightMargin + safeRight;
            buttons.setVisibility(wide || CORNER_BUTTONS ? VISIBLE : GONE);
            if (thumbsButton != null) thumbsButton.setVisibility(pages.O00OoOo() > 1 ? VISIBLE : GONE);
            boolean show = (wide || CORNER_BUTTONS) && showThumbs && pages.O00OoOo() > 1;
            scroll.setVisibility(show ? VISIBLE : GONE);
            if (show) thumbnails();
            else lastViewport=0;
        }
        super.onMeasure(w,h);
    }
}
