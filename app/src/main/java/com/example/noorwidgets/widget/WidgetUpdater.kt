package com.example.noorwidgets.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

object WidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        CompactPrayerGlanceWidget().updateAll(context)
        MediumPrayerGlanceWidget().updateAll(context)
        DashboardPrayerGlanceWidget().updateAll(context)
    }
}
