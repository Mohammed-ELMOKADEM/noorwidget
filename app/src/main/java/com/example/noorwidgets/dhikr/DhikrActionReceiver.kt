package com.example.noorwidgets.dhikr

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DhikrActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_RECITED_INCREMENT) return

        val pendingResult = goAsync()
        val app = context.applicationContext as? NoorWidgetsApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                app.container.preferencesRepository.incrementDailyDhikrCount()
                NotificationHelper.dismissDhikrNotification(app)
                WidgetUpdater.updateAllWidgets(app)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_RECITED_INCREMENT = "com.example.noorwidgets.action.DHIKR_RECITED"
    }
}
