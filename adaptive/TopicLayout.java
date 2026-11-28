package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import java.lang.reflect.Method;

/** Aligns the topic information row with the post column below the app bar. */
public final class TopicLayout implements View.OnAttachStateChangeListener {
    private static final String ACTIVITY_CLASS =
            "com.hengye.share.module.topic.TopicHomePageActivity";

    private final View row;
    private final View parent;
    private final View content;
    private final View avatar;
    private final View checkIn;
    private final boolean initialCard;
    private final Method cardMode;
    private final ViewTreeObserver.OnPreDrawListener preDraw = this::onPreDraw;
    private ViewTreeObserver observer;
    private int consecutiveCancels;
    private int rootWidth = -1, rootHeight = -1, densityDpi = -1;
    private int windowWidth, shortSideDp;

    private TopicLayout(View row, View parent, View content, boolean card) {
        this.row = row;
        this.parent = parent;
        this.content = content;
        avatar = row.findViewById(AdaptiveWindow.id(row, "xc"));
        checkIn = row.findViewById(AdaptiveWindow.id(row, "z_"));
        initialCard = card;
        cardMode = findCardMode();
    }

    public static void install(Activity activity, boolean card) {
        View decor = activity.getWindow().getDecorView();
        View row = decor.findViewById(AdaptiveWindow.id(decor, "a03"));
        View content = decor.findViewById(AdaptiveWindow.id(decor, "content"));
        if (row == null || content == null || !(row.getParent() instanceof View)) return;
        TopicLayout layout = new TopicLayout(row, (View) row.getParent(), content, card);
        row.addOnAttachStateChangeListener(layout);
        if (row.isAttachedToWindow()) {
            layout.onViewAttachedToWindow(row);
        } else {
            layout.applyMargins();
        }
    }

    public static void installPosts(ViewGroup list) {
        Activity activity = AdaptiveWindow.owner(list);
        if (activity != null && AdaptiveWindow.isClassName(activity.getClass(), ACTIVITY_CLASS)) {
            FeedColumns.install(list);
        }
    }

    /** Insets of the visible post edges from the list's left and right edges, in pixels. */
    public static int[] postEdges(int width, int gutter, int avatarColumn, int columnCap,
            int baseLeft, int baseRight, int cardInset) {
        FeedColumns.Geometry geometry = FeedColumns.measure(width, gutter, avatarColumn, columnCap);
        return new int[]{baseLeft + geometry.left + cardInset, baseRight + geometry.right + cardInset};
    }

    public static int infoMargin(int listEdgeOffset, int postInset) {
        return Math.max(0, listEdgeOffset + postInset);
    }

    /** Child margins in pixels. The info insets are measured from the post row's raw edges. */
    public static int[] childInsets(int postWidth, int rowPadding, FeedColumns.RowDensity rd,
            boolean card, float density, int infoLeftInset, int infoRightInset) {
        int bodyInset = Math.round(rd.bodyInsetDp(card) * density);
        int hit = Math.round(FeedColumns.AVATAR_TARGET * density);
        int photo = Math.round(FeedColumns.AVATAR * density);
        int avatarOffset = FeedColumns.avatarOffset(hit, photo, rd.compactOuter);
        int contentWidth = postWidth - 2 * rowPadding;
        int column = Math.round(FeedColumns.AVATAR_COLUMN * density);
        FeedColumns.RowBounds bounds = FeedColumns.rowBounds(contentWidth, bodyInset, column, avatarOffset);
        return new int[]{
                Math.max(0, rowPadding + bounds.avatar - infoLeftInset),
                Math.max(0, rowPadding + contentWidth - bounds.end - infoRightInset)
        };
    }

    private static Method findCardMode() {
        try {
            // Same theme predicate as TopicHomePageActivity.onCreate and the post adapter.
            return Class.forName("_b").getMethod("O00O0oOO");
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private boolean isCardTheme() {
        if (cardMode == null) return initialCard;
        try {
            return (Boolean) cardMode.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return initialCard;
        }
    }

    private boolean applyMargins() {
        View root = row.getRootView();
        int width = root.getWidth();
        int height = root.getHeight();
        int dpi = row.getResources().getDisplayMetrics().densityDpi;
        float density = row.getResources().getDisplayMetrics().density;
        if (width != rootWidth || height != rootHeight || dpi != densityDpi || windowWidth <= 0) {
            rootWidth = width;
            rootHeight = height;
            densityDpi = dpi;
            int[] window = AdaptiveWindow.window(row);
            windowWidth = Math.round(window[0] * density);
            shortSideDp = window[2];
        }
        int available = FeedColumns.resolveWidth(content.getWidth(), parent.getWidth(), width, windowWidth);
        if (available <= 0 || !(row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return false;
        int gutter = FeedColumns.contentGutter(row, available, AdaptiveWindow.useRail(shortSideDp));
        int avatarColumn = AdaptiveWindow.dp(row, FeedColumns.AVATAR_COLUMN);
        int columnCap = AdaptiveWindow.dp(row, FeedColumns.MAX_COLUMN_DP);
        boolean card = isCardTheme();
        FeedColumns.RowDensity rd = FeedColumns.rowDensity(shortSideDp);
        int cardInset = card ? AdaptiveWindow.dp(row, rd.cardInsetHDp) : 0;
        // The topic page sets both original list side paddings to zero before installing FeedColumns.
        int[] edges = postEdges(available, gutter, avatarColumn, columnCap, 0, 0, cardInset);
        int leftOffset = 0;
        int rightOffset = 0;
        if (parent.isLaidOut() && content.isLaidOut()) {
            // The scrolling behavior can apply different horizontal window insets to these siblings.
            int offset = leftInRoot(content) - leftInRoot(parent);
            leftOffset = offset - parent.getPaddingLeft();
            rightOffset = parent.getWidth() - parent.getPaddingRight() - offset - available;
        }
        int left = infoMargin(leftOffset, edges[0]);
        int right = infoMargin(rightOffset, edges[1]);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
        boolean changed = FeedColumns.needsMargins(params.getMarginStart(), params.getMarginEnd(),
                params.leftMargin, params.rightMargin, left, right);
        if (changed) {
            params.setMarginStart(left);
            params.setMarginEnd(right);
            params.leftMargin = left;
            params.rightMargin = right;
            row.setLayoutParams(params);
        }
        int postLeft = edges[0] - cardInset;
        int postRight = edges[1] - cardInset;
        int[] insets = childInsets(available - postLeft - postRight, cardInset, rd, card, density,
                left - leftOffset - postLeft, right - rightOffset - postRight);
        changed |= setChildMargin(avatar, true, insets[0]);
        changed |= setChildMargin(checkIn, false, insets[1]);
        return changed;
    }

    private static boolean setChildMargin(View view, boolean start, int inset) {
        if (view == null || !(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return false;
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
        if ((start ? params.getMarginStart() : params.getMarginEnd()) == inset) return false;
        if (start) params.setMarginStart(inset);
        else params.setMarginEnd(inset);
        view.setLayoutParams(params);
        return true;
    }

    private static int leftInRoot(View view) {
        int left = view.getLeft();
        for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
            View ancestor = (View) parent;
            left += ancestor.getLeft() - ancestor.getScrollX();
        }
        return left;
    }

    private boolean onPreDraw() {
        boolean changed = applyMargins();
        if (FeedColumns.shouldCancelDraw(changed, consecutiveCancels, FeedColumns.MAX_CONSECUTIVE_CANCELS)) {
            consecutiveCancels++;
            return false;
        }
        consecutiveCancels = 0;
        return true;
    }

    @Override public void onViewAttachedToWindow(View view) {
        removePreDraw();
        observer = view.getViewTreeObserver();
        if (observer.isAlive()) observer.addOnPreDrawListener(preDraw);
        consecutiveCancels = 0;
        rootWidth = -1;
        applyMargins();
    }

    @Override public void onViewDetachedFromWindow(View view) {
        removePreDraw();
        consecutiveCancels = 0;
    }

    private void removePreDraw() {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(preDraw);
        observer = null;
    }
}
