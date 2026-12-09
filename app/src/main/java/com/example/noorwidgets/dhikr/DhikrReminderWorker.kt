package com.example.noorwidgets.dhikr

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.DhikrCategory
import com.example.noorwidgets.data.model.DhikrPhrase
import com.example.noorwidgets.data.model.DhikrPhraseBank
import com.example.noorwidgets.data.model.QuietHoursMode
import com.example.noorwidgets.widget.WidgetUpdater
import java.time.Instant
import java.time.ZoneId
import kotlin.random.Random

class DhikrReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? NoorWidgetsApplication ?: return Result.success()
        val dhikrPrefs = app.container.preferencesRepository.getDhikrPreferences()
        if (!dhikrPrefs.enabled) return Result.success()

        val userPrefs = app.container.preferencesRepository.getUserPreferences()
        val now = Instant.now()
        val zoneId = ZoneId.systemDefault()

        // 1. Quiet Hours Enforcement
        if (dhikrPrefs.quietHoursEnabled) {
            val isQuiet = when (dhikrPrefs.quietMode) {
                QuietHoursMode.ISHA_TO_FAJR ->
                    app.container.prayerRepository.isInIshaToFajrQuietWindow(userPrefs, now, zoneId)
                QuietHoursMode.CUSTOM_WINDOW -> {
                    val localTime = now.atZone(zoneId).toLocalTime()
                    val minuteOfDay = localTime.hour * 60 + localTime.minute
                    val start = dhikrPrefs.customQuietStartMinutes
                    val end = dhikrPrefs.customQuietEndMinutes
                    if (start <= end) {
                        minuteOfDay in start until end
                    } else {
                        minuteOfDay >= start || minuteOfDay < end
                    }
                }
            }
            if (isQuiet) return Result.success()
        }

        // 2. Friday Salawat Boost (Thu Maghrib -> Fri Maghrib, 85% weight)
        val isFridayWindow = dhikrPrefs.fridaySalawatBoost &&
            app.container.prayerRepository.isThursdayMaghribToFridayMaghrib(userPrefs, now, zoneId)

        val pool = DhikrPhraseBank.BUILT_IN.filter { it.category in dhikrPrefs.enabledCategories }
            .ifEmpty { DhikrPhraseBank.BUILT_IN }

        val selectedPhrase: DhikrPhrase = if (isFridayWindow && Random.nextFloat() < 0.85f) {
            DhikrPhraseBank.BUILT_IN.filter { it.category == DhikrCategory.SALAWAT }.random()
        } else {
            pool.random()
        }

        // 3. Persist active phrase for large widgets, refresh widgets, and post notification 4001
        app.container.preferencesRepository.saveActiveDhikrPhrase(selectedPhrase.arabic)
        WidgetUpdater.updateAllWidgets(app)

        NotificationHelper.postDhikrNotification(
            context = app,
            phrase = selectedPhrase,
            dailyCount = dhikrPrefs.dailyCount,
            alertStyle = dhikrPrefs.alertStyle
        )

        return Result.success()
    }
}
