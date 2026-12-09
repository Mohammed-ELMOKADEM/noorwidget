package com.example.noorwidgets.widget.receivers

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.widget.CompactPrayerGlanceWidget
import com.example.noorwidgets.widget.DashboardPrayerGlanceWidget
import com.example.noorwidgets.widget.MediumPrayerGlanceWidget
import com.example.noorwidgets.widget.WidgetBackgroundManager
import com.example.noorwidgets.widget.WidgetFamily
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WidgetPinSuccessReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return

        val familyName = intent.getStringExtra(EXTRA_WIDGET_FAMILY) ?: WidgetFamily.DASHBOARD.name
        val family = runCatching { WidgetFamily.valueOf(familyName) }.getOrDefault(WidgetFamily.DASHBOARD)

        val pendingResult = goAsync()
        val app = context.applicationContext as? NoorWidgetsApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val pendingConfig = app.container.preferencesRepository.getWidgetConfig(PENDING_CONFIG_ID)
                val promotedPath = WidgetBackgroundManager.promotePendingBackground(
                    context = app,
                    pendingId = PENDING_CONFIG_ID,
                    realAppWidgetId = appWidgetId
                )
                val finalConfig = pendingConfig.copy(
                    appWidgetId = appWidgetId,
                    customImagePath = promotedPath ?: pendingConfig.customImagePath
                )
                app.container.preferencesRepository.saveWidgetConfig(finalConfig)

                val glanceId = GlanceAppWidgetManager(app).getGlanceIdBy(appWidgetId)
                when (family) {
                    WidgetFamily.COMPACT -> CompactPrayerGlanceWidget().update(app, glanceId)
                    WidgetFamily.MEDIUM -> MediumPrayerGlanceWidget().update(app, glanceId)
                    WidgetFamily.DASHBOARD -> DashboardPrayerGlanceWidget().update(app, glanceId)
                }
                app.container.alarmScheduler.scheduleNextFromPreferences()
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val PENDING_CONFIG_ID = -999
        const val EXTRA_WIDGET_FAMILY = "extra_widget_family"
    }
}
