# Keep Glance and Widget receivers
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }

# Keep Adhan2 models
-keep class com.batoulapps.adhan.** { *; }
