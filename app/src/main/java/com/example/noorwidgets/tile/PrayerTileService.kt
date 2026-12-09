package com.example.noorwidgets.tile

import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PrayerTileService : TileService() {

    private var scope: CoroutineScope? = null

    override fun onStartListening() {
        super.onStartListening()
        scope?.cancel()
        val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope = serviceScope

        serviceScope.launch {
            val app = applicationContext as? NoorWidgetsApplication ?: return@launch
            val prefs = app.container.preferencesRepository.getUserPreferences()
            val state = app.container.prayerRepository.computeWidgetState(prefs)
            val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }

            qsTile?.apply {
                state.nextPrayer.displayName.let { nextName ->
                    label = "$nextName ${nextItem?.formattedTime ?: ""}".trim()
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    subtitle = "${state.hijriDay} ${state.hijriMonthNameEn.take(3)}"
                }
                icon = Icon.createWithResource(applicationContext, android.R.drawable.ic_menu_recent_history)
                this.state = Tile.STATE_ACTIVE
                updateTile()
            }
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = android.app.PendingIntent.getActivity(
                this,
                0,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    override fun onStopListening() {
        super.onStopListening()
        scope?.cancel()
        scope = null
    }
}
