package com.example.noorwidgets.widget.receivers

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.scheduler.WidgetRefreshWorker
import com.example.noorwidgets.widget.CompactPrayerGlanceWidget
import com.example.noorwidgets.widget.DashboardPrayerGlanceWidget
import com.example.noorwidgets.widget.MediumPrayerGlanceWidget
import com.example.noorwidgets.widget.WidgetBackgroundManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

abstract class BasePrayerWidgetReceiver : GlanceAppWidgetReceiver() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextTransition(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        scheduleNextTransition(context)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        val app = context.applicationContext as? NoorWidgetsApplication ?: return
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            appWidgetIds.forEach { id ->
                app.container.preferencesRepository.deleteWidgetConfig(id)
                WidgetBackgroundManager.deleteBackground(context, id)
            }
        }
    }

    private fun scheduleNextTransition(context: Context) {
        WidgetRefreshWorker.ensureScheduled(context.applicationContext)
        val app = context.applicationContext as? NoorWidgetsApplication ?: return
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            app.container.alarmScheduler.scheduleNextFromPreferences()
        }
    }
}

class CompactPrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactPrayerGlanceWidget()
}

class Compact1x2PrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactPrayerGlanceWidget()
}

class Compact1x3PrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactPrayerGlanceWidget()
}

class TallStripPrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactPrayerGlanceWidget()
}

class WideStripPrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CompactPrayerGlanceWidget()
}

class MediumPrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MediumPrayerGlanceWidget()
}

class MediumTallPrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MediumPrayerGlanceWidget()
}

class Dashboard3x4PrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DashboardPrayerGlanceWidget()
}

class DashboardPrayerWidgetReceiver : BasePrayerWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DashboardPrayerGlanceWidget()
}
