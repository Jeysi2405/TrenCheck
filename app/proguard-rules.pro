# TrenCheck ProGuard / R8 rules

# Preserve enum names persisted in Jetpack DataStore (CommuterType, TicketMode, RailLine)
-keepclassmembers enum com.trencheck.app.data.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep enum com.trencheck.app.data.model.** { *; }
