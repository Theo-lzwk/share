package com.hengye.share.ui.adaptive;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewParent;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Fixes home feed scroll offset saving (subtracting RecyclerView paddingTop) and ensures restored
 * positions survive delayed HomeFeed paddingTop updates (e.g. cold-start status-bar inset settling).
 */
public final class FeedScroll {
    public static final long RESTORE_SETTLE_WINDOW_MS = 600L;

    private static final WeakHashMap<View, PendingRestore> pendingRestores = new WeakHashMap<>();
    private static volatile Method scrollWithOffsetMethod;
    private static volatile boolean scrollMethodResolved;

    private static final class PendingRestore {
        final Object layoutManager;
        final int position;
        final int offset;
        final long createdAt;
        int appliedPaddingTop;

        PendingRestore(Object layoutManager, int position, int offset, int appliedPaddingTop, long createdAt) {
            this.layoutManager = layoutManager;
            this.position = position;
            this.offset = offset;
            this.appliedPaddingTop = appliedPaddingTop;
            this.createdAt = createdAt;
        }
    }

    private FeedScroll() {}

    /** Converts a child's raw top coordinate into the offset expected by scrollToPositionWithOffset. */
    public static int computeSavedOffset(int itemTop, int parentPaddingTop) {
        return itemTop - parentPaddingTop;
    }

    public static boolean shouldReapplyRestore(int appliedPaddingTop, int currentPaddingTop,
            long elapsedMs, long settleWindowMs) {
        return elapsedMs >= 0L && elapsedMs <= settleWindowMs && appliedPaddingTop != currentPaddingTop;
    }

    /** Called by StatusActivity.oooOoO() instead of raw View.getTop(). */
    public static int savedOffset(View item) {
        if (item == null) return 0;
        ViewParent parent = item.getParent();
        int paddingTop = parent instanceof View ? ((View) parent).getPaddingTop() : 0;
        return computeSavedOffset(item.getTop(), paddingTop);
    }

    /** Called by Te after invoking LinearLayoutManager.scrollToPositionWithOffset(position, offset). */
    public static void onRestoreScheduled(View recyclerView, Object layoutManager, int position, int offset) {
        if (recyclerView == null) return;
        ThemeTransition.onFeedBound(recyclerView);
        if (layoutManager == null || position < 0) return;
        pendingRestores.put(recyclerView, new PendingRestore(
                layoutManager, position, offset, recyclerView.getPaddingTop(), SystemClock.uptimeMillis()));
    }

    /** Called by HomeFeed.insetLists() whenever a list's paddingTop changes. */
    static void onPaddingTopUpdated(View recyclerView, int newPaddingTop) {
        if (recyclerView == null) return;
        PendingRestore pending = pendingRestores.get(recyclerView);
        if (pending == null) return;
        long elapsed = SystemClock.uptimeMillis() - pending.createdAt;
        if (elapsed > RESTORE_SETTLE_WINDOW_MS) {
            pendingRestores.remove(recyclerView);
            return;
        }
        if (shouldReapplyRestore(pending.appliedPaddingTop, newPaddingTop, elapsed, RESTORE_SETTLE_WINDOW_MS)) {
            pending.appliedPaddingTop = newPaddingTop;
            invokeScrollToPositionWithOffset(pending.layoutManager, pending.position, pending.offset);
        }
    }

    private static void invokeScrollToPositionWithOffset(Object layoutManager, int position, int offset) {
        if (layoutManager == null) return;
        try {
            if (!scrollMethodResolved) {
                Method m = null;
                for (Class<?> c = layoutManager.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    try {
                        m = c.getDeclaredMethod("O00000oo", int.class, int.class);
                        m.setAccessible(true);
                        break;
                    } catch (NoSuchMethodException ignored) {
                    }
                }
                scrollWithOffsetMethod = m;
                scrollMethodResolved = true;
            }
            Method m = scrollWithOffsetMethod;
            if (m != null) m.invoke(layoutManager, position, offset);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }
}
