-keep class com.hengye.share.ui.adaptive.** { *; }
-keep class com.hengye.share.ui.adaptive.EmoticonStore { *; }
-keep class com.hengye.share.ui.adaptive.SettingsSheet { *; }
-keep interface com.hengye.share.ui.adaptive.SettingsSheet$Host { *; }
-keep class com.hengye.share.ui.adaptive.ProfileLayout { *; }
-keep class com.hengye.share.ui.adaptive.DrawerStyle {
    public static void styleAccountButton(android.widget.ImageView, android.widget.TextView, int);
}
-keep class com.hengye.share.ui.adaptive.ProfileTopBar { *; }
-keep class com.hengye.share.ui.adaptive.GlassMenuPopup { *; }
-keep class com.hengye.share.ui.adaptive.HotSearchLayout { *; }
-keep class com.hengye.share.ui.adaptive.FeedScroll { *; }
-keep class com.hengye.share.ui.adaptive.ThemeTransition { *; }
-keep interface com.hengye.share.ui.adaptive.ThemeTransition$Host { *; }
-keep class com.hengye.share.ui.adaptive.EmoticonLayout { *; }
-keep class com.hengye.share.ui.adaptive.PublishLayout { *; }
-keep class com.hengye.share.ui.adaptive.PublishSheet {
    public static boolean toggleEmoticon(android.app.Activity, android.view.View, android.widget.EditText, boolean);
}
-keep class com.hengye.share.ui.adaptive.AtUserSearch { *; }
-keep class com.hengye.share.ui.adaptive.PublishFold { *; }
-keep class com.hengye.share.ui.adaptive.PublishWindow {
    public static void quickExit(android.app.Activity);
}
-keep class com.hengye.share.ui.adaptive.TopBar { *; }
-keep class com.hengye.share.ui.adaptive.FollowingLayout { *; }
-keep class com.hengye.share.ui.adaptive.FeedColumns { *; }
-keep class com.hengye.share.ui.adaptive.FeedRow { *; }
-keep class com.hengye.share.ui.adaptive.CommentFloorLayout { *; }
-keep class com.hengye.share.ui.adaptive.ShareSheet { *; }
-keep class com.hengye.share.ui.adaptive.TopicLayout { *; }
-keep class androidx.window.extensions.core.** { *; }
-repackageclasses com.hengye.share.ui.adaptive.internal
-dontoptimize
# The system supplies the optional Window Extensions classes at runtime.
-dontwarn androidx.window.extensions.**
-dontwarn androidx.window.sidecar.**
-dontwarn androidx.window.R$styleable
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
