package com.example.noorwidgets.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.DhikrAlertStyle
import com.example.noorwidgets.data.model.DhikrCategory
import com.example.noorwidgets.data.model.DhikrPreferences
import com.example.noorwidgets.data.model.QuietHoursMode
import com.example.noorwidgets.data.model.UserPreferences
import com.example.noorwidgets.dhikr.DhikrScheduler
import com.example.noorwidgets.widget.WidgetUpdater
import kotlinx.coroutines.launch

private val CALCULATION_METHODS = listOf(
    "MOROCCO_HABOUS" to "Morocco (Habous)",
    "UMM_AL_QURA" to "Umm al-Qura",
    "MUSLIM_WORLD_LEAGUE" to "Muslim World League",
    "EGYPTIAN" to "Egyptian",
    "KARACHI" to "Karachi",
    "NORTH_AMERICA" to "ISNA (North America)",
    "DUBAI" to "Dubai",
    "QATAR" to "Qatar",
    "KUWAIT" to "Kuwait",
    "SINGAPORE" to "Singapore",
    "TURKEY" to "Turkey (Diyanet)"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    app: NoorWidgetsApplication,
    prefs: UserPreferences,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dhikrPrefs by app.container.preferencesRepository.dhikrPreferencesFlow
        .collectAsStateWithLifecycle(initialValue = DhikrPreferences())

    fun saveAndSyncDhikr(updated: DhikrPreferences) {
        scope.launch {
            app.container.preferencesRepository.saveDhikrPreferences(updated)
            DhikrScheduler.syncSchedule(app, updated.enabled, updated.intervalMinutes)
            WidgetUpdater.updateAllWidgets(app)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            saveAndSyncDhikr(dhikrPrefs.copy(enabled = true))
        }
    }

    fun syncWidgetsAndAlarms() {
        scope.launch {
            WidgetUpdater.updateAllWidgets(app)
            app.container.alarmScheduler.scheduleNextFromPreferences()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Calculation Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CALCULATION_METHODS.forEach { (key, label) ->
                FilterChip(
                    selected = prefs.calculationMethod == key,
                    onClick = {
                        scope.launch {
                            app.container.preferencesRepository.updateCalculationSettings(
                                calculationMethod = key,
                                madhab = prefs.madhab,
                                highLatitudeRule = prefs.highLatitudeRule
                            )
                            syncWidgetsAndAlarms()
                        }
                    },
                    label = { Text(label) }
                )
            }
        }

        Text("Asr Juristic Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("SHAFI" to "Shafi'i / Maliki / Hanbali", "HANAFI" to "Hanafi").forEach { (key, label) ->
                FilterChip(
                    selected = prefs.madhab == key,
                    onClick = {
                        scope.launch {
                            app.container.preferencesRepository.updateCalculationSettings(
                                calculationMethod = prefs.calculationMethod,
                                madhab = key,
                                highLatitudeRule = prefs.highLatitudeRule
                            )
                            syncWidgetsAndAlarms()
                        }
                    },
                    label = { Text(label) }
                )
            }
        }

        // Time format
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Use 24-Hour Format", style = MaterialTheme.typography.bodyLarge)
            Switch(
                checked = prefs.use24HourFormat,
                onCheckedChange = { enabled ->
                    scope.launch {
                        app.container.preferencesRepository.updateTimeFormat(enabled)
                        syncWidgetsAndAlarms()
                    }
                }
            )
        }

        // Hijri Calendar Settings
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Hijri Calendar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rollover Hijri Date at Maghrib", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = prefs.hijriRolloverAtMaghrib,
                        onCheckedChange = { enabled ->
                            scope.launch {
                                app.container.preferencesRepository.updateHijriSettings(
                                    hijriDayOffset = prefs.hijriDayOffset,
                                    hijriRolloverAtMaghrib = enabled
                                )
                                syncWidgetsAndAlarms()
                            }
                        }
                    )
                }

                StepperRow(
                    label = "Hijri Day Offset",
                    valueText = "${if (prefs.hijriDayOffset > 0) "+" else ""}${prefs.hijriDayOffset} d",
                    onDecrement = {
                        scope.launch {
                            app.container.preferencesRepository.updateHijriSettings(
                                hijriDayOffset = (prefs.hijriDayOffset - 1).coerceIn(-2, 2),
                                hijriRolloverAtMaghrib = prefs.hijriRolloverAtMaghrib
                            )
                            syncWidgetsAndAlarms()
                        }
                    },
                    onIncrement = {
                        scope.launch {
                            app.container.preferencesRepository.updateHijriSettings(
                                hijriDayOffset = (prefs.hijriDayOffset + 1).coerceIn(-2, 2),
                                hijriRolloverAtMaghrib = prefs.hijriRolloverAtMaghrib
                            )
                            syncWidgetsAndAlarms()
                        }
                    }
                )
            }
        }

        // Per-Prayer Minute Offsets
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Prayer Minute Offsets (-30 to +30)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                fun updateOffset(
                    fajr: Int = prefs.fajrAdjustmentMin,
                    sunrise: Int = prefs.sunriseAdjustmentMin,
                    dhuhr: Int = prefs.dhuhrAdjustmentMin,
                    asr: Int = prefs.asrAdjustmentMin,
                    maghrib: Int = prefs.maghribAdjustmentMin,
                    isha: Int = prefs.ishaAdjustmentMin
                ) {
                    scope.launch {
                        app.container.preferencesRepository.updatePrayerAdjustments(
                            fajr, sunrise, dhuhr, asr, maghrib, isha
                        )
                        syncWidgetsAndAlarms()
                    }
                }

                StepperRow("Fajr", "${prefs.fajrAdjustmentMin} min",
                    onDecrement = { updateOffset(fajr = prefs.fajrAdjustmentMin - 1) },
                    onIncrement = { updateOffset(fajr = prefs.fajrAdjustmentMin + 1) })
                StepperRow("Sunrise", "${prefs.sunriseAdjustmentMin} min",
                    onDecrement = { updateOffset(sunrise = prefs.sunriseAdjustmentMin - 1) },
                    onIncrement = { updateOffset(sunrise = prefs.sunriseAdjustmentMin + 1) })
                StepperRow("Dhuhr", "${prefs.dhuhrAdjustmentMin} min",
                    onDecrement = { updateOffset(dhuhr = prefs.dhuhrAdjustmentMin - 1) },
                    onIncrement = { updateOffset(dhuhr = prefs.dhuhrAdjustmentMin + 1) })
                StepperRow("Asr", "${prefs.asrAdjustmentMin} min",
                    onDecrement = { updateOffset(asr = prefs.asrAdjustmentMin - 1) },
                    onIncrement = { updateOffset(asr = prefs.asrAdjustmentMin + 1) })
                StepperRow("Maghrib", "${prefs.maghribAdjustmentMin} min",
                    onDecrement = { updateOffset(maghrib = prefs.maghribAdjustmentMin - 1) },
                    onIncrement = { updateOffset(maghrib = prefs.maghribAdjustmentMin + 1) })
                StepperRow("Isha", "${prefs.ishaAdjustmentMin} min",
                    onDecrement = { updateOffset(isha = prefs.ishaAdjustmentMin - 1) },
                    onIncrement = { updateOffset(isha = prefs.ishaAdjustmentMin + 1) })
            }
        }

        // Dhikr & Salawat Periodic Reminders (F10)
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tasbih & Salawat Reminders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Periodic Dhikr Notifications", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = dhikrPrefs.enabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                saveAndSyncDhikr(dhikrPrefs.copy(enabled = enable))
                            }
                        }
                    )
                }

                Text("Interval", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(15, 30, 45, 60, 120, 180).forEach { mins ->
                        FilterChip(
                            selected = dhikrPrefs.intervalMinutes == mins,
                            onClick = { saveAndSyncDhikr(dhikrPrefs.copy(intervalMinutes = mins)) },
                            label = { Text("${mins}m") }
                        )
                    }
                }

                Text("Categories", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        DhikrCategory.TASBIH,
                        DhikrCategory.SALAWAT,
                        DhikrCategory.ISTIGHFAR,
                        DhikrCategory.HAWQALA
                    ).forEach { cat ->
                        val selected = cat in dhikrPrefs.enabledCategories
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val next = if (selected) {
                                    dhikrPrefs.enabledCategories - cat
                                } else {
                                    dhikrPrefs.enabledCategories + cat
                                }
                                saveAndSyncDhikr(dhikrPrefs.copy(enabledCategories = next))
                            },
                            label = { Text(cat.displayName) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Friday Salawat Boost (Thu–Fri Maghrib)", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = dhikrPrefs.fridaySalawatBoost,
                        onCheckedChange = { saveAndSyncDhikr(dhikrPrefs.copy(fridaySalawatBoost = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quiet Hours (Sleep Protection)", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = dhikrPrefs.quietHoursEnabled,
                        onCheckedChange = { saveAndSyncDhikr(dhikrPrefs.copy(quietHoursEnabled = it)) }
                    )
                }

                if (dhikrPrefs.quietHoursEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuietHoursMode.entries.forEach { mode ->
                            FilterChip(
                                selected = dhikrPrefs.quietMode == mode,
                                onClick = { saveAndSyncDhikr(dhikrPrefs.copy(quietMode = mode)) },
                                label = { Text(mode.displayName) }
                            )
                        }
                    }
                }

                Text("Alert Style", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DhikrAlertStyle.entries.forEach { style ->
                        FilterChip(
                            selected = dhikrPrefs.alertStyle == style,
                            onClick = { saveAndSyncDhikr(dhikrPrefs.copy(alertStyle = style)) },
                            label = { Text(style.displayName) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Active Dhikr on 3×4 / 4×4 Widgets", style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = dhikrPrefs.showOnLargeWidgets,
                        onCheckedChange = { saveAndSyncDhikr(dhikrPrefs.copy(showOnLargeWidgets = it)) }
                    )
                }
            }
        }

        // Battery Optimization Exemption
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Reliable Background Updates", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Devices from Xiaomi, Samsung, Oppo, or Huawei may freeze home screen widgets under aggressive battery savers. Exempting NoorWidgets ensures exact prayer transitions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Battery Optimization Settings")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onDecrement) { Text("−", style = MaterialTheme.typography.titleMedium) }
            Text(valueText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = onIncrement) { Text("+", style = MaterialTheme.typography.titleMedium) }
        }
    }
}
