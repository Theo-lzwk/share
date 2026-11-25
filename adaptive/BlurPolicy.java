package com.hengye.share.ui.adaptive;

public final class BlurPolicy {
    public static final int WINDOW = 120;
    public static final int LIMIT = 3;

    public static boolean late(long duration, long deadline) {
        return deadline > 0 && duration - deadline > deadline;
    }

    /** Partial windows never change the streak, including a discarded window after idle. */
    public static int streak(int previous, int frames, int late) {
        if (frames < WINDOW) return previous;
        return late > 12 ? previous + 1 : 0;
    }
}
