package com.example.noorwidgets

import android.app.Application
import com.example.noorwidgets.data.location.LocationTracker
import com.example.noorwidgets.data.repository.PrayerRepository
import com.example.noorwidgets.data.repository.PreferencesRepository
import com.example.noorwidgets.scheduler.PrayerAlarmScheduler

class AppContainer(application: Application) {
    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(application.applicationContext)
    }
    val prayerRepository: PrayerRepository by lazy {
        PrayerRepository()
    }
    val locationTracker: LocationTracker by lazy {
        LocationTracker(application.applicationContext)
    }
    val alarmScheduler: PrayerAlarmScheduler by lazy {
        PrayerAlarmScheduler(application.applicationContext)
    }
}

class NoorWidgetsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
