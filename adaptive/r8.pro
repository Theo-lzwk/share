-keep class com.hengye.share.ui.adaptive.** { *; }
-keep class androidx.window.extensions.core.** { *; }
-repackageclasses com.hengye.share.ui.adaptive.internal
-dontoptimize
# The system supplies the optional Window Extensions classes at runtime.
-dontwarn androidx.window.extensions.**
-dontwarn androidx.window.sidecar.**
-dontwarn androidx.window.R$styleable
-dontwarn org.jetbrains.annotations.**
-dontwarn javax.annotation.**
