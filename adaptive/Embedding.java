package com.hengye.share.ui.adaptive;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.app.Application;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import androidx.window.WindowSdkExtensions;
import androidx.window.embedding.*;
import java.lang.ref.WeakReference;
import java.util.*;

public final class Embedding {
    public static final String PLAYER_DETAIL_TAG = "player-detail";
    public static final String ACTION_PLAYER_DETAIL_SPLIT = "com.hengye.share.PLAYER_DETAIL_SPLIT";
    public static final float PLAYER_DETAIL_RATIO = 0.58f;
    public static final int PLAYER_DETAIL_MIN_WIDTH_DP = 870;

    private static boolean initialized, supported;
    private static int extension;
    private static final Map<Activity,Long> lastLaunch = new WeakHashMap<>();
    private static final String MODULE = "com.hengye.share.module.";
    private static final String MEDIA_PLAYER_ACTIVITY = MODULE + "media.MediaPlayerActivity";
    private static final String STATUS_DETAIL_ACTIVITY = MODULE + "statusdetail.StatusDetailActivity";
    private static final String STATUS_DETAIL2_ACTIVITY = MODULE + "statusdetail.StatusDetail2Activity";

    private static final class PlayerEntry {
        final WeakReference<Activity> ref;
        boolean started;
        String statusId;
        String mediaKey;
        String videoUrl;

        PlayerEntry(Activity activity, boolean started) {
            this.ref = new WeakReference<>(activity);
            this.started = started;
        }
    }

    private static final List<PlayerEntry> playerActivities = new ArrayList<>();
    private static final List<WeakReference<Activity>> playerDetailSecondaries = new ArrayList<>();
    private static final List<Runnable> playerDetailSplitListeners = new ArrayList<>();

    public static void install(Context context) {
        AdaptiveWindow.install((Application)context);
    }

    public static boolean canPlayerDetailSplit(int widthDp, int heightDp) {
        return widthDp > heightDp && AdaptiveWindow.canSplit(widthDp, heightDp, PLAYER_DETAIL_RATIO);
    }

    public static boolean canPlayerDetailSplit(Activity activity) {
        if (!supported || activity == null) return false;
        int[] size = AdaptiveWindow.window(activity);
        return canPlayerDetailSplit(size[0], size[1]);
    }

    public static boolean shouldKeepPlayingForDetail(Activity activity) {
        return activity != null && (isEmbedded(activity) || canPlayerDetailSplit(activity));
    }

    public static float splitFractionForTag(String tag, int widthDp, int heightDp) {
        if ("settings".equals(tag) || "messages".equals(tag) || "settings-placeholder".equals(tag)) {
            return AdaptiveWindow.canSplit(widthDp, heightDp, .5f) ? .5f : 0f;
        }
        if (PLAYER_DETAIL_TAG.equals(tag)) {
            return canPlayerDetailSplit(widthDp, heightDp) ? PLAYER_DETAIL_RATIO : 0f;
        }
        return -1f;
    }

    public static Intent markPlayerDetailSplit(Intent intent) {
        if (intent != null) intent.setAction(ACTION_PLAYER_DETAIL_SPLIT);
        return intent;
    }

    public static boolean matchesPlayerDetailAction(String action) {
        return ACTION_PLAYER_DETAIL_SPLIT.equals(action);
    }

    public static boolean isPlayerDetailSplitIntent(Intent intent) {
        return intent != null && matchesPlayerDetailAction(intent.getAction());
    }

    public static Intent createStatusDetailIntent(Context context, Class<?> targetClass, String statusId) {
        Intent intent = new Intent(context, targetClass);
        intent.setData(Uri.parse("sinaweibo://detail?mblogid=" + statusId));
        return intent;
    }

    static void installRules(Activity activity) {
        if (initialized) return;
        initialized = true;
        if (Build.VERSION.SDK_INT < 32) return;
        try {
            SplitController controller = SplitController.getInstance(activity);
            supported = controller.getSplitSupportStatus() == SplitController.SplitSupportStatus.SPLIT_AVAILABLE;
            Log.i("ShareFold", "splitSupportStatus=" + controller.getSplitSupportStatus());
            if (!supported) return;
            extension = WindowSdkExtensions.getInstance().getExtensionVersion();
            if (extension >= 2) controller.setSplitAttributesCalculator(params -> {
                android.graphics.Rect bounds = params.getParentWindowMetrics().getBounds();
                int[] size = AdaptiveWindow.dimensions(bounds.width(), bounds.height(),
                        params.getParentConfiguration().densityDpi / 160f);
                String tag = params.getSplitRuleTag();
                float fraction = splitFractionForTag(tag, size[0], size[1]);
                if (fraction < 0f) return params.getDefaultSplitAttributes();
                SplitAttributes.Builder builder = new SplitAttributes.Builder().setSplitType(fraction == 0f
                        ? SplitAttributes.SplitType.SPLIT_TYPE_EXPAND : SplitAttributes.SplitType.ratio(fraction));
                if (PLAYER_DETAIL_TAG.equals(tag)) {
                    builder.setLayoutDirection(SplitAttributes.LayoutDirection.LEFT_TO_RIGHT);
                }
                return builder.build();
            });
            update(activity);
        } catch (RuntimeException | LinkageError unavailable) {
            supported = false;
            Log.w("ShareFold", "Activity embedding unavailable", unavailable);
        }
    }

    private static ComponentName component(Context app, String name) {
        return new ComponentName(app.getPackageName(), name);
    }

    private static SplitPairRule pair(Context app, String tag, String[] primary, String[] secondary) {
        Set<SplitPairFilter> filters = new HashSet<>();
        for (String left : primary) for (String right : secondary) {
            filters.add(new SplitPairFilter(component(app, MODULE + left), component(app, MODULE + right), null));
        }
        return new SplitPairRule.Builder(filters).setTag(tag).setMinWidthDp(840).setMinHeightDp(480)
                .setMinSmallestWidthDp(0).setMaxAspectRatioInPortrait(EmbeddingAspectRatio.ALWAYS_ALLOW)
                .setClearTop(true).setFinishPrimaryWithSecondary(SplitRule.FinishBehavior.NEVER)
                .setFinishSecondaryWithPrimary(SplitRule.FinishBehavior.ALWAYS).build();
    }

    public static boolean isEmbedded(Activity activity) {
        return supported && activity != null && ActivityEmbeddingController.getInstance(activity).isActivityEmbedded(activity);
    }

    public static boolean isMediaPlayerClassName(String className) {
        return MEDIA_PLAYER_ACTIVITY.equals(className);
    }

    public static boolean isStatusDetailClassName(String className) {
        return STATUS_DETAIL_ACTIVITY.equals(className) || STATUS_DETAIL2_ACTIVITY.equals(className);
    }

    public static boolean shouldSuppressInlineAutoPlay(
            boolean hasVisibleMediaPlayer,
            boolean hasAliveMediaPlayer,
            boolean inPlayerDetailSecondary) {
        return hasVisibleMediaPlayer || (hasAliveMediaPlayer && inPlayerDetailSecondary);
    }

    public static boolean suppressInlineAutoPlay(View view) {
        if (hasVisibleMediaPlayer()) return true;
        if (!hasAliveMediaPlayer()) return false;
        Activity owner = AdaptiveWindow.owner(view);
        return shouldSuppressInlineAutoPlay(false, true, isPlayerDetailSecondary(owner));
    }

    public static boolean hasAliveMediaPlayer() {
        prunePlayers();
        for (int i = playerActivities.size() - 1; i >= 0; i--) {
            if (isAlive(playerActivities.get(i).ref.get())) return true;
        }
        return false;
    }

    public static boolean hasVisibleMediaPlayer() {
        prunePlayers();
        for (int i = playerActivities.size() - 1; i >= 0; i--) {
            PlayerEntry entry = playerActivities.get(i);
            if (entry.started && isAlive(entry.ref.get())) return true;
        }
        return false;
    }

    public static Activity getActiveMediaPlayer() {
        PlayerEntry entry = findActiveMediaPlayerEntry();
        return entry != null ? entry.ref.get() : null;
    }

    public static boolean isPlayerDetailSplitActiveState(
            boolean hasAlivePlayer, boolean embedded, boolean hasAliveSecondary) {
        return hasAlivePlayer && embedded && hasAliveSecondary;
    }

    public static boolean isPlayerDetailSplitActive(Activity player) {
        return isPlayerDetailSplitActiveState(
                isAlive(player), isEmbedded(player), hasAlivePlayerDetailSecondary());
    }

    public static void closePlayerDetailSplit(Activity player) {
        List<Activity> secondaries = getAlivePlayerDetailSecondaries();
        playerDetailSecondaries.clear();
        boolean closedAny = false;
        for (int i = secondaries.size() - 1; i >= 0; i--) {
            Activity secondary = secondaries.get(i);
            if (secondary == null || secondary == player
                    || isMediaPlayerClassName(secondary.getClass().getName())) {
                continue;
            }
            if (!secondary.isFinishing() && !secondary.isDestroyed()) {
                secondary.finish();
                closedAny = true;
            }
        }
        if (closedAny) {
            notifyPlayerDetailSplitListeners();
        }
    }

    public static void bindMediaPlayerVideo(
            Activity activity, String statusId, String mediaKey, String videoUrl) {
        if (activity == null) return;
        prunePlayers();
        for (int i = 0; i < playerActivities.size(); i++) {
            PlayerEntry entry = playerActivities.get(i);
            if (entry.ref.get() == activity) {
                entry.statusId = statusId;
                entry.mediaKey = mediaKey;
                entry.videoUrl = videoUrl;
                return;
            }
        }
        PlayerEntry entry = new PlayerEntry(activity, false);
        entry.statusId = statusId;
        entry.mediaKey = mediaKey;
        entry.videoUrl = videoUrl;
        playerActivities.add(entry);
    }

    public static String normalizeVideoUrl(String url) {
        if (url == null) return null;
        String trimmed = url.trim();
        if (trimmed.isEmpty()) return null;
        int hash = trimmed.indexOf('#');
        if (hash >= 0) trimmed = trimmed.substring(0, hash);
        int query = trimmed.indexOf('?');
        if (query > 0) {
            String base = trimmed.substring(0, query);
            int schemeEnd = base.indexOf("://");
            int pathStart = schemeEnd >= 0 ? base.indexOf('/', schemeEnd + 3) : base.indexOf('/');
            if (pathStart >= 0 && pathStart < base.length() - 1) return base;
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static boolean isSameVideoIdentity(
            String activeStatusId, String activeMediaKey, String activeUrl,
            String targetStatusId, String targetMediaKey, String targetUrl) {
        String aStatus = nonEmpty(activeStatusId);
        String tStatus = nonEmpty(targetStatusId);
        String aMedia = nonEmpty(activeMediaKey);
        String tMedia = nonEmpty(targetMediaKey);
        if (aStatus != null && tStatus != null) {
            if (!aStatus.equals(tStatus)) return false;
            if (aMedia != null && tMedia != null && !aMedia.equals(tMedia)) return false;
            return true;
        }
        if (aMedia != null && tMedia != null) {
            return aMedia.equals(tMedia);
        }
        String aUrl = normalizeVideoUrl(activeUrl);
        String tUrl = normalizeVideoUrl(targetUrl);
        return aUrl != null && tUrl != null && aUrl.equals(tUrl);
    }

    public static boolean handleVideoClickInSplitDetail(
            Context context, String statusId, String mediaKey, String videoUrl) {
        Activity caller = AdaptiveWindow.owner(context);
        if (!isPlayerDetailSecondary(caller)) return false;
        PlayerEntry active = findActiveMediaPlayerEntry();
        if (active == null) return false;
        Activity player = active.ref.get();
        if (!isAlive(player)) return false;
        boolean same = isSameVideoIdentity(
                active.statusId, active.mediaKey, active.videoUrl,
                statusId, mediaKey, videoUrl);
        closePlayerDetailSplit(player);
        if (same) {
            return true;
        }
        finishAliveMediaPlayers();
        return false;
    }

    public static boolean hasAlivePlayerDetailSecondary() {
        pruneSecondaries();
        for (int i = playerDetailSecondaries.size() - 1; i >= 0; i--) {
            if (isAlive(playerDetailSecondaries.get(i).get())) return true;
        }
        return false;
    }

    public static boolean isPlayerDetailSecondary(Activity activity) {
        if (!isAlive(activity)) return false;
        pruneSecondaries();
        for (int i = playerDetailSecondaries.size() - 1; i >= 0; i--) {
            if (playerDetailSecondaries.get(i).get() == activity) return true;
        }
        return false;
    }

    public static List<Activity> getAlivePlayerDetailSecondaries() {
        pruneSecondaries();
        List<Activity> result = new ArrayList<>();
        for (int i = 0; i < playerDetailSecondaries.size(); i++) {
            Activity a = playerDetailSecondaries.get(i).get();
            if (isAlive(a)) result.add(a);
        }
        return result;
    }

    public static void registerPlayerDetailSplitListener(Runnable listener) {
        if (listener != null && !playerDetailSplitListeners.contains(listener)) {
            playerDetailSplitListeners.add(listener);
        }
    }

    public static void unregisterPlayerDetailSplitListener(Runnable listener) {
        playerDetailSplitListeners.remove(listener);
    }

    static void onActivityCreated(Activity activity) {
        if (activity == null) return;
        String name = activity.getClass().getName();
        if (isMediaPlayerClassName(name)) {
            registerMediaPlayer(activity, false);
            return;
        }
        if (isPlayerDetailSplitIntent(activity.getIntent()) && isStatusDetailClassName(name)) {
            if (registerPlayerDetailSecondary(activity)) notifyPlayerDetailSplitListeners();
            return;
        }
        if (hasAliveMediaPlayer() && hasAlivePlayerDetailSecondary() && isEmbedded(activity)) {
            if (registerPlayerDetailSecondary(activity)) notifyPlayerDetailSplitListeners();
        }
    }

    static void onActivityStarted(Activity activity) {
        if (activity == null) return;
        String name = activity.getClass().getName();
        if (isMediaPlayerClassName(name)) {
            registerMediaPlayer(activity, true);
            return;
        }
        if (isPlayerDetailSplitIntent(activity.getIntent()) && isStatusDetailClassName(name)) {
            if (registerPlayerDetailSecondary(activity)) notifyPlayerDetailSplitListeners();
            return;
        }
        if (hasAliveMediaPlayer() && hasAlivePlayerDetailSecondary() && isEmbedded(activity)) {
            if (registerPlayerDetailSecondary(activity)) notifyPlayerDetailSplitListeners();
        }
    }

    static void onActivityStopped(Activity activity) {
        if (activity == null) return;
        if (isMediaPlayerClassName(activity.getClass().getName())) {
            setMediaPlayerStarted(activity, false);
            return;
        }
        if (activity.isFinishing() && removePlayerDetailSecondary(activity)) {
            notifyPlayerDetailSplitListeners();
        }
    }

    static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        boolean secondaryRemoved = removePlayerDetailSecondary(activity);
        if (isMediaPlayerClassName(activity.getClass().getName())) {
            removeMediaPlayer(activity);
        }
        if (secondaryRemoved) {
            notifyPlayerDetailSplitListeners();
        }
    }

    private static boolean isAlive(Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static String nonEmpty(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static PlayerEntry findActiveMediaPlayerEntry() {
        prunePlayers();
        PlayerEntry fallback = null;
        for (int i = playerActivities.size() - 1; i >= 0; i--) {
            PlayerEntry entry = playerActivities.get(i);
            Activity a = entry.ref.get();
            if (!isAlive(a)) continue;
            if (entry.started) return entry;
            if (fallback == null) fallback = entry;
        }
        return fallback;
    }

    private static void finishAliveMediaPlayers() {
        prunePlayers();
        for (int i = playerActivities.size() - 1; i >= 0; i--) {
            Activity a = playerActivities.get(i).ref.get();
            if (isAlive(a)) a.finish();
        }
    }

    private static void prunePlayers() {
        for (int i = playerActivities.size() - 1; i >= 0; i--) {
            Activity a = playerActivities.get(i).ref.get();
            if (a == null || a.isDestroyed()) playerActivities.remove(i);
        }
    }

    private static void pruneSecondaries() {
        for (int i = playerDetailSecondaries.size() - 1; i >= 0; i--) {
            Activity a = playerDetailSecondaries.get(i).get();
            if (a == null || a.isDestroyed()) playerDetailSecondaries.remove(i);
        }
    }

    private static void registerMediaPlayer(Activity activity, boolean started) {
        prunePlayers();
        for (int i = 0; i < playerActivities.size(); i++) {
            PlayerEntry entry = playerActivities.get(i);
            if (entry.ref.get() == activity) {
                if (started) entry.started = true;
                return;
            }
        }
        playerActivities.add(new PlayerEntry(activity, started));
    }

    private static void setMediaPlayerStarted(Activity activity, boolean started) {
        prunePlayers();
        for (int i = 0; i < playerActivities.size(); i++) {
            PlayerEntry entry = playerActivities.get(i);
            if (entry.ref.get() == activity) {
                entry.started = started;
                return;
            }
        }
    }

    private static void removeMediaPlayer(Activity activity) {
        for (int i = playerActivities.size() - 1; i >= 0; i--) {
            Activity a = playerActivities.get(i).ref.get();
            if (a == null || a == activity || a.isDestroyed()) playerActivities.remove(i);
        }
    }

    private static boolean registerPlayerDetailSecondary(Activity activity) {
        pruneSecondaries();
        for (int i = 0; i < playerDetailSecondaries.size(); i++) {
            if (playerDetailSecondaries.get(i).get() == activity) return false;
        }
        playerDetailSecondaries.add(new WeakReference<>(activity));
        return true;
    }

    private static boolean removePlayerDetailSecondary(Activity activity) {
        boolean removed = false;
        for (int i = playerDetailSecondaries.size() - 1; i >= 0; i--) {
            Activity a = playerDetailSecondaries.get(i).get();
            if (a == null || a == activity || a.isDestroyed()) {
                playerDetailSecondaries.remove(i);
                if (a == activity) removed = true;
            }
        }
        return removed;
    }

    private static void notifyPlayerDetailSplitListeners() {
        if (playerDetailSplitListeners.isEmpty()) return;
        List<Runnable> snapshot = new ArrayList<>(playerDetailSplitListeners);
        for (int i = 0; i < snapshot.size(); i++) {
            snapshot.get(i).run();
        }
    }

    public static boolean launchAllowed(boolean embedded, boolean originalLockOpen, Long previous, long now) {
        return embedded ? previous == null || now - previous >= 300 : originalLockOpen;
    }

    public static boolean allowLaunch(Activity activity, boolean originalLockOpen) {
        boolean embedded = isEmbedded(activity);
        if (!embedded) return originalLockOpen;
        long now = SystemClock.uptimeMillis();
        if (!launchAllowed(embedded, originalLockOpen, lastLaunch.get(activity), now)) return false;
        lastLaunch.put(activity, now);
        return true;
    }

    private static SplitPairRule playerDetailPair(Context app) {
        Set<SplitPairFilter> filters = new HashSet<>();
        ComponentName primary = component(app, MODULE + "media.MediaPlayerActivity");
        for (String right : new String[]{"statusdetail.StatusDetailActivity", "statusdetail.StatusDetail2Activity"}) {
            filters.add(new SplitPairFilter(primary, component(app, MODULE + right), ACTION_PLAYER_DETAIL_SPLIT));
        }
        SplitAttributes defaults = new SplitAttributes.Builder()
                .setSplitType(SplitAttributes.SplitType.ratio(PLAYER_DETAIL_RATIO))
                .setLayoutDirection(SplitAttributes.LayoutDirection.LEFT_TO_RIGHT)
                .build();
        return new SplitPairRule.Builder(filters)
                .setTag(PLAYER_DETAIL_TAG)
                .setMinWidthDp(PLAYER_DETAIL_MIN_WIDTH_DP)
                .setMinHeightDp(480)
                .setMinSmallestWidthDp(0)
                .setMaxAspectRatioInPortrait(EmbeddingAspectRatio.ALWAYS_DISALLOW)
                .setMaxAspectRatioInLandscape(EmbeddingAspectRatio.ALWAYS_ALLOW)
                .setDefaultSplitAttributes(defaults)
                .setClearTop(true)
                .setFinishPrimaryWithSecondary(SplitRule.FinishBehavior.NEVER)
                .setFinishSecondaryWithPrimary(SplitRule.FinishBehavior.ADJACENT)
                .build();
    }

    public static void update(Context app) {
        if (!supported) return;
        Set<EmbeddingRule> rules = new HashSet<>();
        Set<ActivityFilter> full = new HashSet<>();
        for (String name : new String[]{"util.image.GalleryActivity", "story.VVSActivity",
                "photoedit.PhotoEditActivity", "photoedit.CropImageActivity",
                "sso.*", "other.GuidanceActivity", "util.web.WebViewActivity", "util.web.TransparentWebViewActivity"})
            full.add(new ActivityFilter(component(app, MODULE + name), null));
        for (String name : new String[]{"com.zhihu.matisse.ui.MatisseActivity", "com.yalantis.ucrop.UCropActivity"})
            full.add(new ActivityFilter(component(app, name), null));
        full.add(new ActivityFilter(component(app, MODULE + "publish.StatusPublishActivity"), "com.hengye.share.FULL_PUBLISH"));
        rules.add(new ActivityRule.Builder(full).setAlwaysExpand(true).build());
        rules.add(pair(app, "messages", new String[]{"directmessage.DirectMessageUsersActivity"},
                new String[]{"directmessage.DirectMessageChatActivity"}));
        rules.add(pair(app, "settings", new String[]{"setting.SettingActivity"},
                new String[]{"setting.SettingChildActivity", "pay.SharePurchaseActivity"}));
        rules.add(playerDetailPair(app));
        ActivityFilter settings = new ActivityFilter(component(app, MODULE + "setting.SettingActivity"), null);
        rules.add(new SplitPlaceholderRule.Builder(Collections.singleton(settings),
                new android.content.Intent(app, SettingsPlaceholderActivity.class))
                .setTag("settings-placeholder").setSticky(false).setMinWidthDp(840).setMinHeightDp(480)
                .setMinSmallestWidthDp(0).setMaxAspectRatioInPortrait(EmbeddingAspectRatio.ALWAYS_ALLOW).build());
        RuleController.getInstance(app).setRules(rules);
        if (extension >= 3) SplitController.getInstance(app).invalidateTopVisibleSplitAttributes();
    }

}
