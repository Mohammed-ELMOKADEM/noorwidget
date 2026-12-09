package com.example.noorwidgets.scheduler

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.noorwidgets.widget.WidgetUpdater
import java.util.concurrent.TimeUnit

class WidgetRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        WidgetUpdater.updateAllWidgets(applicationContext)
        PrayerAlarmScheduler(applicationContext).scheduleNextFromPreferences()
        return Result.success()
    }

    companion object {
        private const val UNIQUE_NAME = "noor_widget_safety_refresh"

        fun ensureScheduled(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(
                15,
                TimeUnit.MINUTES
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
