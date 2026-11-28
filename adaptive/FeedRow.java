package com.hengye.share.ui.adaptive;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.view.*;
import android.widget.*;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** kp is also embedded in detail pages. Only the feed factories enable this layout. */
public final class FeedRow extends LinearLayout implements AdaptiveWindow.Listener {
    public static final int DRAFT_ICON_DP = 20;
    public static final int DRAFT_TOUCH_TARGET_DP = FeedColumns.MORE_TARGET;

    private static volatile boolean textLayoutMethodsResolved;
    private static volatile Method getTextLayoutMethod;
    private static volatile Method setTextLayoutMethod;

    private LinearLayout header, actions, quote;
    private FrameLayout avatarBox;
    private View avatar, avatarBadge, headingBlock, text, quoteText, nameColumn, rightSlot, actionSpace, divider;
    private View actionRepost, actionComment, actionLike;
    private HomeFeed homeFeed;
    private ImageView shortcut, more;
    private TextView secondary;
    private DraftIconDrawable draftEditIcon, draftDeleteIcon;

    private int column, ink, contentWidth=-1, rowInset=-1, hit, photoSize;
    private int moreIconInset;
    private int baseHeaderTop, baseNameTop, baseRightTop, baseTextTopPad, baseQuoteTopMargin;
    private int baseActionSpaceHeight;
    private int[] baseActionTopPads, baseActionBottomPads, baseActionMinHeights;
    private int lastRootW = -1, lastRootH = -1, lastDensityDpi = -1;
    private int pinnedBannerId, quoteTextId, commentsStubId;
    private boolean compactOuter, compactApplied, card, draftMode, tinted;
    private FeedColumns.RowBounds bounds;
    private final WeakHashMap<View, Integer> baseTopMargins = new WeakHashMap<>();
    private final WeakHashMap<View, int[]> baseViewPaddings = new WeakHashMap<>();

    public FeedRow(Context c, AttributeSet attrs) { super(c,attrs); }
    private int dp(int n) { return AdaptiveWindow.dp(this,n); }
    private <T extends View> T named(String name) { return findViewById(AdaptiveWindow.id(this,name)); }

    public static void enable(View view) {
        if (view instanceof FeedRow) ((FeedRow)view).install(false);
    }

    /** Draft-list entry point: replaces feed star/overflow slots with monochrome edit/delete icons. */
    public static void enableDraft(View view) {
        if (view instanceof FeedRow) ((FeedRow) view).install(true);
    }

    private void install(boolean draft) {
        if (header != null) {
            if (draft && !draftMode) applyDraftButtons();
            return;
        }
        draftMode = draft;
        header = named("zt");
        pinnedBannerId = AdaptiveWindow.id(this, "t_");
        quoteTextId = AdaptiveWindow.id(this, "an9");
        commentsStubId = AdaptiveWindow.id(this, "yu");
        headingBlock = header;
        while (headingBlock.getParent()!=this) headingBlock=(View)headingBlock.getParent();
        column = dp(FeedColumns.AVATAR_COLUMN);
        actions = named("zp");
        quote = named("acu");
        text = named("an6");
        if (quote != null && quoteTextId != 0) quoteText = quote.findViewById(quoteTextId);
        secondary = named("ajf");
        avatarBox = named("xc");
        nameColumn = named("a04");
        rightSlot = named("yr");
        actionSpace = named("abz");
        divider = named("m1");
        avatar = named("u9");
        int size = dp(FeedColumns.AVATAR), hit = dp(FeedColumns.AVATAR_TARGET);
        this.hit=hit;
        photoSize=size;
        FrameLayout.LayoutParams photo = (FrameLayout.LayoutParams)avatar.getLayoutParams();
        int top = photo.topMargin;
        baseHeaderTop = top;
        baseNameTop = topMarginOf(nameColumn);
        baseRightTop = topMarginOf(rightSlot);
        baseTextTopPad = text != null ? text.getPaddingTop() : 0;
        baseQuoteTopMargin = topMarginOf(quote);
        baseActionSpaceHeight = (actionSpace != null && actionSpace.getLayoutParams() != null)
                ? actionSpace.getLayoutParams().height : 0;
        if (actions != null) {
            actionRepost = named("amm");
            actionComment = named("ajf");
            actionLike = named("x_");
            View[] actionButtons = {actionRepost, actionComment, actionLike};
            baseActionTopPads = new int[actionButtons.length];
            baseActionBottomPads = new int[actionButtons.length];
            baseActionMinHeights = new int[actionButtons.length];
            for (int i = 0; i < actionButtons.length; i++) {
                View btn = actionButtons[i];
                if (btn != null) {
                    baseActionTopPads[i] = btn.getPaddingTop();
                    baseActionBottomPads[i] = btn.getPaddingBottom();
                    baseActionMinHeights[i] = btn.getMinimumHeight();
                }
            }
        }
        photo.width = photo.height = size;
        photo.leftMargin = photo.topMargin = (hit-size)/2;
        LinearLayout.LayoutParams box = (LinearLayout.LayoutParams)avatarBox.getLayoutParams();
        box.width = box.height = hit;
        box.topMargin = Math.max(0,top-photo.topMargin);
        box.setMarginEnd(column-hit);
        avatarBox.setTouchDelegate(new TouchDelegate(new Rect(0,0,hit,hit),avatar));
        avatarBadge = named("u_");
        FrameLayout.LayoutParams badgeParams = (FrameLayout.LayoutParams)avatarBadge.getLayoutParams();
        badgeParams.width = size;
        badgeParams.leftMargin = photo.leftMargin;
        badgeParams.topMargin = Math.max(0,badgeParams.topMargin-top+photo.topMargin);
        shortcut = named("v1");
        more = named("vj");
        View spacer = header.getChildAt(header.getChildCount()-1);
        if (spacer instanceof Space) spacer.setVisibility(GONE);
        // Bg already holds both buttons and Ag has registered the original click listeners.
        // Keep the optional favorite shortcut beside the overflow when enabled by the user.
        moveAction(shortcut,top);
        moveAction(more,top);
        moreIconInset = (dp(FeedColumns.MORE_TARGET)-dp(FeedColumns.MORE_ICON))/2;
        if (draftMode) {
            applyDraftButtons();
        } else {
            configureFeedOverflow();
        }
        actions.setWeightSum(6);
        // Sync outer-screen compact vs inner-screen density immediately.
        syncDensity(FeedColumns.isCompactOuter(FeedColumns.resolveViewSwDp(this)), true);
        if (isAttachedToWindow()) registerList();
        requestLayout();
    }

    private void configureFeedOverflow() {
        int icon = getResources().getIdentifier("abc_ic_menu_overflow_material","drawable",getContext().getPackageName());
        more.setImageResource(icon);
        int inset = moreIconInset;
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
        overflow.setMarginEnd(Math.max(0,header.getPaddingStart()-inset-header.getPaddingEnd()));
    }

    private void applyDraftButtons() {
        draftMode = true;
        int iconPx = dp(DRAFT_ICON_DP);
        float strokePx = Math.max(1.5f, 1.75f * getResources().getDisplayMetrics().density);
        int color = resolveSecondaryInk();
        if (shortcut != null) {
            draftEditIcon = new DraftIconDrawable(DraftIconDrawable.EDIT, iconPx, strokePx, color);
            shortcut.setVisibility(VISIBLE);
            shortcut.setPadding(0, 0, 0, 0);
            shortcut.setScaleType(ImageView.ScaleType.FIT_XY);
            shortcut.setImageTintList(null);
            shortcut.setImageDrawable(draftEditIcon);
            shortcut.setContentDescription("\u7f16\u8f91");
        }
        if (more != null) {
            draftDeleteIcon = new DraftIconDrawable(DraftIconDrawable.DELETE, iconPx, strokePx, color);
            more.setVisibility(VISIBLE);
            more.setPadding(0, 0, 0, 0);
            more.setScaleType(ImageView.ScaleType.FIT_XY);
            more.setImageMatrix(null);
            more.setCropToPadding(false);
            more.setImageTintList(null);
            more.setImageDrawable(draftDeleteIcon);
            more.setContentDescription("\u5220\u9664");
        }
        tinted = true;
        ink = color;
    }

    private void moveAction(ImageView button,int top) {
        if (button == null) return;
        actions.removeView(button);
        int target = dp(FeedColumns.MORE_TARGET);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(target,target);
        lp.topMargin = Math.max(0,top-dp(4));
        header.addView(button,lp);
    }

    private static int topMarginOf(View v) {
        if (v == null || !(v.getLayoutParams() instanceof MarginLayoutParams)) return 0;
        return ((MarginLayoutParams) v.getLayoutParams()).topMargin;
    }

    private static void setTopMargin(View v, int topMargin) {
        if (v == null || !(v.getLayoutParams() instanceof MarginLayoutParams)) return;
        MarginLayoutParams lp = (MarginLayoutParams) v.getLayoutParams();
        if (lp.topMargin != topMargin) {
            lp.topMargin = topMargin;
        }
    }

    private int resolveSecondaryInk() {
        if (secondary != null) {
            int c = secondary.getCurrentTextColor();
            if (c != 0) return c;
        }
        return BarColors.secondary();
    }

    private boolean refreshCompactFlag() {
        View root = getRootView();
        int rw = root != null ? root.getWidth() : 0;
        int rh = root != null ? root.getHeight() : 0;
        int dpi = getResources().getDisplayMetrics().densityDpi;
        boolean hasCard = getBackground() instanceof InsetDrawable;
        if (compactApplied && rw == lastRootW && rh == lastRootH && dpi == lastDensityDpi
                && hasCard == card) {
            return compactOuter;
        }
        lastRootW = rw;
        lastRootH = rh;
        lastDensityDpi = dpi;
        boolean next = FeedColumns.isCompactOuter(FeedColumns.resolveViewSwDp(this));
        syncDensity(next, !compactApplied);
        return compactOuter;
    }

    private void syncDensity(boolean nextCompact, boolean force) {
        if (header == null) return;
        boolean hasCard = getBackground() instanceof InsetDrawable;
        if (!force && compactApplied && nextCompact == compactOuter && (!nextCompact || hasCard == card)) {
            card = hasCard;
            return;
        }
        compactOuter = nextCompact;
        card = hasCard;
        compactApplied = true;
        FeedColumns.RowDensity rd = FeedColumns.rowDensity(compactOuter);

        // 1. Card background supplies the row padding. Flat rows can be rebound from a card.
        syncCardInset(rd);
        if (compactOuter && !card && (getPaddingLeft() != 0 || getPaddingRight() != 0)) {
            setPadding(0, getPaddingTop(), 0, getPaddingBottom());
        }

        // 2. The outer avatar starts at the row inset, with the remaining hit area to its right.
        int inset = dp(rd.bodyInsetDp(card));
        int avatarOffset = FeedColumns.avatarOffset(hit, photoSize, compactOuter);
        ((FrameLayout.LayoutParams) avatar.getLayoutParams()).leftMargin = avatarOffset;
        ((FrameLayout.LayoutParams) avatarBadge.getLayoutParams()).leftMargin = avatarOffset;
        if (header.getPaddingStart() != inset) {
            header.setPaddingRelative(inset, header.getPaddingTop(), header.getPaddingEnd(), header.getPaddingBottom());
        }
        int headerTrim = dp(rd.headerTopTrimDp);
        int top = Math.max(dp(4), baseHeaderTop - headerTrim);
        setTopMargin(avatarBox, Math.max(0, top - (hit - photoSize) / 2));
        setTopMargin(nameColumn, Math.max(dp(4), baseNameTop - headerTrim));
        setTopMargin(rightSlot, Math.max(dp(4), baseRightTop - headerTrim));
        int actionTop = Math.max(0, top - dp(4));
        setTopMargin(shortcut, actionTop);
        setTopMargin(more, actionTop);
        if (more != null && more.getLayoutParams() instanceof LayoutParams) {
            int iconInset = draftMode ? (dp(DRAFT_TOUCH_TARGET_DP) - dp(DRAFT_ICON_DP)) / 2 : moreIconInset;
            int targetEnd = Math.max(0, inset - iconInset - header.getPaddingEnd());
            LayoutParams mlp = (LayoutParams) more.getLayoutParams();
            if (mlp.getMarginEnd() != targetEnd) {
                mlp.setMarginEnd(targetEnd);
            }
            if (!draftMode) {
                // Shift the icon inside its target when the body inset is narrower than its icon padding.
                int endPadding = Math.max(0, Math.min(iconInset, inset - header.getPaddingEnd()));
                if (more.getPaddingRight() != endPadding) {
                    more.setPadding(2 * iconInset - endPadding, iconInset, endPadding, iconInset);
                }
            }
        }

        // 3. Body text padding (horizontal matches inset; top trimmed on outer; lineSpacing untouched).
        if (text != null) {
            int textTop = Math.max(dp(4), baseTextTopPad - dp(rd.bodyTopTrimDp));
            if (text.getPaddingStart() != inset || text.getPaddingEnd() != inset || text.getPaddingTop() != textTop) {
                text.setPaddingRelative(inset, textTop, inset, text.getPaddingBottom());
            }
        }

        // 4. Quote block marginTop and internal padding.
        if (quote != null) {
            int quoteTop = Math.max(dp(2), baseQuoteTopMargin - dp(rd.quoteTopTrimDp));
            setTopMargin(quote, quoteTop);
            if (quote instanceof QuoteBlock) {
                ((QuoteBlock) quote).applyFeedPadding(compactOuter);
            }
        }

        // 5. Bottom action bar spacer and button vertical padding.
        if (actionSpace != null && actionSpace.getLayoutParams() != null && baseActionSpaceHeight > 0) {
            int targetH = Math.max(dp(2), baseActionSpaceHeight - dp(rd.actionSpaceTrimDp));
            if (actionSpace.getLayoutParams().height != targetH) {
                actionSpace.getLayoutParams().height = targetH;
            }
        }
        if (baseActionTopPads != null) {
            View[] actionButtons = {actionRepost, actionComment, actionLike};
            int trimV = dp(rd.actionPadVTrimDp);
            int minPadV = dp(6);
            int compactMinH = dp(FeedColumns.OUTER_MIN_ACTION_HEIGHT_DP);
            for (int i = 0; i < actionButtons.length; i++) {
                View btn = actionButtons[i];
                if (btn == null) continue;
                int pTop = compactOuter ? Math.max(minPadV, baseActionTopPads[i] - trimV) : baseActionTopPads[i];
                int pBot = compactOuter ? Math.max(minPadV, baseActionBottomPads[i] - trimV) : baseActionBottomPads[i];
                if (btn.getPaddingTop() != pTop || btn.getPaddingBottom() != pBot) {
                    btn.setPaddingRelative(btn.getPaddingStart(), pTop, btn.getPaddingEnd(), pBot);
                }
                int minH = compactOuter ? Math.min(baseActionMinHeights[i], compactMinH) : baseActionMinHeights[i];
                if (btn.getMinimumHeight() != minH) {
                    btn.setMinimumHeight(minH);
                }
            }
        }
        // Invalidate cached row bounds so onMeasure recomputes with new inset/contentWidth.
        rowInset = -1;
        bounds = null;
    }

    private void syncCardInset(FeedColumns.RowDensity rd) {
        Drawable bg = getBackground();
        if (!(bg instanceof InsetDrawable) || Build.VERSION.SDK_INT < 23) return;
        int targetH = dp(rd.cardInsetHDp);
        int targetV = dp(rd.cardInsetVDp);
        if (getPaddingLeft() == targetH && getPaddingTop() == targetV
                && getPaddingRight() == targetH && getPaddingBottom() == targetV) {
            return;
        }
        Drawable inner = ((InsetDrawable) bg).getDrawable();
        if (inner == null) return;
        setBackground(new InsetDrawable(inner, targetH, targetV, targetH, targetV));
    }

    @Override public void onWindowChanged(AdaptiveWindow.Mode mode, int widthDp, int heightDp, int swDp) {
        if (header == null) return;
        lastRootW = -1;
        lastRootH = -1;
        syncDensity(FeedColumns.isCompactOuter(swDp), true);
        requestLayout();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (header==null) return;
        registerList();
        lastRootW = -1;
        refreshCompactFlag();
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

    private void syncChildVerticalSpacing(View child, int inset) {
        if (child == null || child == headingBlock || child == text || child == quote
                || child == actions || child == actionSpace || child == divider
                || child instanceof Space || child instanceof ViewStub) {
            return;
        }
        if (pinnedBannerId != 0 && child.getId() == pinnedBannerId) {
            int[] base = baseViewPaddings.get(child);
            if (base == null) {
                base = new int[]{child.getPaddingStart(), child.getPaddingTop(), child.getPaddingEnd(), child.getPaddingBottom()};
                baseViewPaddings.put(child, base);
            }
            int trim = compactOuter ? dp(FeedColumns.OUTER_HEADER_TOP_TRIM_DP) : 0;
            int pTop = compactOuter ? Math.max(dp(4), base[1] - trim) : base[1];
            int pBot = compactOuter ? Math.max(dp(4), base[3] - trim) : base[3];
            int pStart = compactOuter ? Math.min(base[0], inset) : base[0];
            int pEnd = compactOuter ? Math.min(base[2], inset) : base[2];
            if (child.getPaddingStart() != pStart || child.getPaddingTop() != pTop
                    || child.getPaddingEnd() != pEnd || child.getPaddingBottom() != pBot) {
                child.setPaddingRelative(pStart, pTop, pEnd, pBot);
            }
            return;
        }
        if (child instanceof TextView) {
            int[] base = baseViewPaddings.get(child);
            if (base == null) {
                base = new int[]{child.getPaddingStart(), child.getPaddingTop(), child.getPaddingEnd(), child.getPaddingBottom()};
                baseViewPaddings.put(child, base);
            }
            int pStart = compactOuter ? Math.min(base[0], inset) : base[0];
            int pEnd = compactOuter ? Math.min(base[2], inset) : base[2];
            if (child.getPaddingStart() != pStart || child.getPaddingEnd() != pEnd) {
                child.setPaddingRelative(pStart, child.getPaddingTop(), pEnd, child.getPaddingBottom());
            }
            return;
        }
        if (child.getLayoutParams() instanceof MarginLayoutParams) {
            MarginLayoutParams lp = (MarginLayoutParams) child.getLayoutParams();
            Integer baseTop = baseTopMargins.get(child);
            if (baseTop == null) {
                baseTop = lp.topMargin;
                baseTopMargins.put(child, baseTop);
            }
            if (baseTop > 0) {
                int trim = compactOuter ? dp(FeedColumns.OUTER_MEDIA_TOP_TRIM_DP) : 0;
                int target = compactOuter ? Math.max(dp(4), baseTop - trim) : baseTop;
                if (lp.topMargin != target) {
                    lp.topMargin = target;
                }
            }
        }
    }

    private void bodyChild(View child) {
        int inset = header.getPaddingStart();
        syncChildVerticalSpacing(child, inset);
        int start=bounds.start, end=contentWidth-bounds.end;
        if ((child==quote && !compactOuter) || child==text || child instanceof TextView) {
            start-=child.getPaddingStart();
            end-=child.getPaddingEnd();
        }
        horizontalMargins(child,Math.max(0,start),Math.max(0,end));
    }

    public static int childContentWidth(int parentContentWidth, int leftMargin, int rightMargin,
            int paddingLeft, int paddingRight) {
        return Math.max(1, parentContentWidth - leftMargin - rightMargin - paddingLeft - paddingRight);
    }

    private static int childContentWidth(int parentContentWidth, View child) {
        if (child == null) return Math.max(1, parentContentWidth);
        int leftMargin = 0;
        int rightMargin = 0;
        ViewGroup.LayoutParams rawLp = child.getLayoutParams();
        if (rawLp instanceof MarginLayoutParams) {
            MarginLayoutParams lp = (MarginLayoutParams) rawLp;
            leftMargin = lp.leftMargin;
            rightMargin = lp.rightMargin;
        }
        return childContentWidth(parentContentWidth, leftMargin, rightMargin,
                child.getPaddingLeft(), child.getPaddingRight());
    }

    /**
     * Reconciles ShareTextLayoutView (LOy) StaticLayout width with the exact measured available width
     * on both outer and inner screens and after live fold/unfold, preserving original TextPaint and
     * line spacing (font_spacing_value untouched).
     */
    private static void syncShareTextLayout(View view, int targetWidth) {
        if (view == null || view.getVisibility() == GONE || view instanceof TextView || targetWidth <= 0) {
            return;
        }
        try {
            if (!textLayoutMethodsResolved) {
                resolveTextLayoutMethods(view.getClass());
            }
            Method getter = getTextLayoutMethod;
            Method setter = setTextLayoutMethod;
            if (getter == null || setter == null || !getter.getDeclaringClass().isInstance(view)) {
                return;
            }
            Object raw = getter.invoke(view);
            if (!(raw instanceof Layout)) return;
            Layout current = (Layout) raw;
            if (current.getWidth() == targetWidth) return;
            CharSequence src = current.getText();
            if (src == null) src = "";
            TextPaint paint = current.getPaint();
            if (paint == null) return;
            Layout.Alignment align = current.getAlignment() != null
                    ? current.getAlignment() : Layout.Alignment.ALIGN_NORMAL;
            StaticLayout rebuilt = new StaticLayout(src, paint, targetWidth, align,
                    current.getSpacingMultiplier(), current.getSpacingAdd(), true);
            setter.invoke(view, rebuilt);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    private static void resolveTextLayoutMethods(Class<?> cls) {
        try {
            Method g = cls.getMethod("getLayout");
            Method s = cls.getMethod("setTextLayout", Layout.class);
            getTextLayoutMethod = g;
            setTextLayoutMethod = s;
        } catch (NoSuchMethodException ignored) {
        }
        textLayoutMethodsResolved = true;
    }

    @Override protected void onMeasure(int w,int h) {
        if (header!=null) {
            refreshCompactFlag();
            int width=MeasureSpec.getSize(w)-getPaddingLeft()-getPaddingRight();
            int inset=header.getPaddingStart();
            if (width!=contentWidth || inset!=rowInset || bounds==null) {
                contentWidth=width;
                rowInset=inset;
                bounds=FeedColumns.rowBounds(width,inset,column,FeedColumns.avatarOffset(hit,photoSize,compactOuter));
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
            // Keep ShareTextLayoutView (AMOLED / non-TextView path) measured strictly to its content box.
            if (bounds.width > 0) {
                syncShareTextLayout(text, childContentWidth(contentWidth, text));
                if (quote != null && quote.getVisibility() == VISIBLE) {
                    if (quoteText == null && quoteTextId != 0) quoteText = quote.findViewById(quoteTextId);
                    int quoteAvail = childContentWidth(contentWidth, quote);
                    syncShareTextLayout(quoteText, childContentWidth(quoteAvail, quoteText));
                }
                if (commentsStubId != 0) {
                    View commentsBox = findViewById(commentsStubId);
                    if (commentsBox instanceof ViewGroup && commentsBox.getVisibility() == VISIBLE) {
                        ViewGroup cg = (ViewGroup) commentsBox;
                        int commentAvail = childContentWidth(contentWidth, cg);
                        for (int i = 0; i < cg.getChildCount(); i++) {
                            View commentChild = cg.getChildAt(i);
                            syncShareTextLayout(commentChild, childContentWidth(commentAvail, commentChild));
                        }
                    }
                }
            }
            if (draftMode) {
                if (shortcut != null && shortcut.getVisibility() != VISIBLE) shortcut.setVisibility(VISIBLE);
                if (more != null && more.getVisibility() != VISIBLE) more.setVisibility(VISIBLE);
            }
            int color=resolveSecondaryInk();
            if (!tinted || color!=ink) {
                if (draftMode) {
                    if (draftEditIcon != null) draftEditIcon.setColor(color);
                    if (draftDeleteIcon != null) draftDeleteIcon.setColor(color);
                } else if (more != null) {
                    more.setImageTintList(ColorStateList.valueOf(color));
                }
                tinted=true;
                ink=color;
            }
        }
        super.onMeasure(w,h);
    }

    /** Crisp monochrome line icons drawn in Java for draft rows (edit pencil & delete trash). */
    private static final class DraftIconDrawable extends Drawable {
        static final int EDIT = 1;
        static final int DELETE = 2;

        private final int kind;
        private final int iconSizePx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        DraftIconDrawable(int kind, int iconSizePx, float strokePx, int color) {
            this.kind = kind;
            this.iconSizePx = iconSizePx;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(strokePx);
            paint.setColor(color);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override public int getIntrinsicWidth() { return iconSizePx; }
        @Override public int getIntrinsicHeight() { return iconSizePx; }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float size = Math.min(iconSizePx, Math.min(b.width(), b.height()));
            float left = b.exactCenterX() - size / 2f;
            float top = b.exactCenterY() - size / 2f;
            float s = size / 24f;
            canvas.save();
            canvas.translate(left, top);
            if (kind == EDIT) {
                // Monochrome line pencil (24x24 viewport): diagonal body + tip + cap line + baseline.
                path.rewind();
                path.moveTo(16.2f * s, 3.8f * s);
                path.lineTo(20.2f * s, 7.8f * s);
                path.lineTo(8.5f * s, 19.5f * s);
                path.lineTo(3.8f * s, 20.2f * s);
                path.lineTo(4.5f * s, 15.5f * s);
                path.close();
                canvas.drawPath(path, paint);
                canvas.drawLine(13.8f * s, 6.2f * s, 17.8f * s, 10.2f * s, paint);
                canvas.drawLine(12.5f * s, 20.2f * s, 20.2f * s, 20.2f * s, paint);
            } else {
                // Monochrome line trash can (24x24 viewport): lid + handle + tapered body + 2 inner ribs.
                canvas.drawLine(4.0f * s, 6.5f * s, 20.0f * s, 6.5f * s, paint);
                path.rewind();
                path.moveTo(9.0f * s, 6.5f * s);
                path.lineTo(9.0f * s, 4.5f * s);
                path.quadTo(9.0f * s, 3.5f * s, 10.0f * s, 3.5f * s);
                path.lineTo(14.0f * s, 3.5f * s);
                path.quadTo(15.0f * s, 3.5f * s, 15.0f * s, 4.5f * s);
                path.lineTo(15.0f * s, 6.5f * s);
                canvas.drawPath(path, paint);

                path.rewind();
                path.moveTo(6.0f * s, 6.5f * s);
                path.lineTo(7.0f * s, 18.8f * s);
                path.quadTo(7.15f * s, 20.5f * s, 8.8f * s, 20.5f * s);
                path.lineTo(15.2f * s, 20.5f * s);
                path.quadTo(16.85f * s, 20.5f * s, 17.0f * s, 18.8f * s);
                path.lineTo(18.0f * s, 6.5f * s);
                canvas.drawPath(path, paint);

                canvas.drawLine(10.0f * s, 10.5f * s, 10.4f * s, 16.8f * s, paint);
                canvas.drawLine(14.0f * s, 10.5f * s, 13.6f * s, 16.8f * s, paint);
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter colorFilter) { paint.setColorFilter(colorFilter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
