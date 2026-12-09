package com.example.noorwidgets.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.noorwidgets.NoorWidgetsApplication

class PrayerAlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleNextUpdate(triggerAtMillis: Long) {
        val pendingIntent = buildPendingIntent()
        alarmManager.cancel(pendingIntent)

        if (canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    suspend fun scheduleNextFromPreferences() {
        val app = context.applicationContext as? NoorWidgetsApplication ?: return
        val prefs = app.container.preferencesRepository.getUserPreferences()
        // Add 1.5s buffer so AlarmManager wakes up cleanly after the exact transition timestamp
        val nextTransitionMs = app.container.prayerRepository.computeNextTransitionEpochMillis(prefs) + 1500L
        scheduleNextUpdate(nextTransitionMs)
    }

    fun cancel() {
        alarmManager.cancel(buildPendingIntent())
    }

    private fun buildPendingIntent(): PendingIntent {
        val intent = Intent(context, PrayerUpdateReceiver::class.java).apply {
            action = ACTION_UPDATE_PRAYER_WIDGET
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_PRAYER_UPDATE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_UPDATE_PRAYER_WIDGET =
            "com.example.noorwidgets.action.UPDATE_PRAYER_WIDGET"
        private const val REQUEST_CODE_PRAYER_UPDATE = 1001
    }
}
