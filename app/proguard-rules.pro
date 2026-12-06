# TrenCheck ProGuard / R8 rules

# Preserve enum names persisted in Jetpack DataStore (CommuterType, TicketMode, RailLine)
-keepclassmembers enum com.trencheck.app.data.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep enum com.trencheck.app.data.model.** { *; }

# Keep in-app update models & OkHttp classes under R8 minification
-keep class com.trencheck.app.data.update.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes Signature
-keepattributes *Annotation*
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
