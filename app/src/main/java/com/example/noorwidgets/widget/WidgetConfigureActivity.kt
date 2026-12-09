package com.example.noorwidgets.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.CompactMode
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.data.model.WidgetThemeMode
import com.example.noorwidgets.ui.components.PreviewSize
import com.example.noorwidgets.ui.components.WidgetPreviewCard
import com.example.noorwidgets.ui.theme.NoorWidgetsTheme
import com.example.noorwidgets.widget.receivers.DashboardPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.MediumPrayerWidgetReceiver
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class WidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_CANCELED)

        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val providerClassName = AppWidgetManager.getInstance(this)
            .getAppWidgetInfo(appWidgetId)
            ?.provider
            ?.className
            .orEmpty()

        val initialPreviewSize = when {
            providerClassName.endsWith(DashboardPrayerWidgetReceiver::class.java.simpleName) ->
                PreviewSize.SIZE_4X4
            providerClassName.endsWith(MediumPrayerWidgetReceiver::class.java.simpleName) ->
                PreviewSize.SIZE_4X2
            else -> PreviewSize.SIZE_1X1
        }

        val app = application as NoorWidgetsApplication

        setContent {
            NoorWidgetsTheme {
                WidgetConfigureScreen(
                    app = app,
                    appWidgetId = appWidgetId,
                    providerClassName = providerClassName,
                    initialPreviewSize = initialPreviewSize,
                    onSaved = {
                        val resultIntent = Intent().putExtra(
                            AppWidgetManager.EXTRA_APPWIDGET_ID,
                            appWidgetId
                        )
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WidgetConfigureScreen(
    app: NoorWidgetsApplication,
    appWidgetId: Int,
    providerClassName: String,
    initialPreviewSize: PreviewSize,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var config by remember { mutableStateOf(WidgetConfig(appWidgetId = appWidgetId)) }
    var previewState by remember { mutableStateOf<PrayerWidgetState?>(null) }
    var previewSize by remember { mutableStateOf(initialPreviewSize) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(appWidgetId, config.showSunrise) {
        val loadedConfig = app.container.preferencesRepository.getWidgetConfig(appWidgetId)
        if (previewState == null) {
            config = loadedConfig
        }
        val prefs = app.container.preferencesRepository.getUserPreferences()
        previewState = app.container.prayerRepository.computeWidgetState(
            prefs = prefs,
            showSunrise = config.showSunrise
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Customize Widget") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            previewState?.let { state ->
                WidgetPreviewCard(
                    state = state,
                    config = config,
                    previewSize = previewSize
                )
            }

            Text("Preview Size", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewSize.entries.forEach { sizeOption ->
                    FilterChip(
                        selected = previewSize == sizeOption,
                        onClick = { previewSize = sizeOption },
                        label = { Text(sizeOption.label) }
                    )
                }
            }

            Text("Theme", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WidgetThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.themeMode == mode,
                        onClick = { config = config.copy(themeMode = mode) },
                        label = {
                            Text(
                                when (mode) {
                                    WidgetThemeMode.MATERIAL_YOU -> "Material You"
                                    WidgetThemeMode.SYSTEM -> "System"
                                    WidgetThemeMode.LIGHT -> "Light"
                                    WidgetThemeMode.DARK -> "Dark"
                                }
                            )
                        }
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Background Opacity", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${(config.backgroundOpacity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = config.backgroundOpacity,
                    onValueChange = { config = config.copy(backgroundOpacity = it) },
                    valueRange = 0f..1f
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Corner Radius", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${config.cornerRadiusDp} dp",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = config.cornerRadiusDp.toFloat(),
                    onValueChange = { config = config.copy(cornerRadiusDp = it.roundToInt()) },
                    valueRange = 0f..32f
                )
            }

            Text("1×1 Micro Tile Mode", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = config.compactModeType == CompactMode.NEXT_PRAYER,
                    onClick = { config = config.copy(compactModeType = CompactMode.NEXT_PRAYER) },
                    label = { Text("Next Prayer") }
                )
                FilterChip(
                    selected = config.compactModeType == CompactMode.HIJRI_DATE,
                    onClick = { config = config.copy(compactModeType = CompactMode.HIJRI_DATE) },
                    label = { Text("Hijri Date") }
                )
            }

            ConfigToggleRow(
                title = "Show Sunrise",
                checked = config.showSunrise,
                onCheckedChange = { config = config.copy(showSunrise = it) }
            )
            ConfigToggleRow(
                title = "Show Gregorian Date",
                checked = config.showGregorianDate,
                onCheckedChange = { config = config.copy(showGregorianDate = it) }
            )
            ConfigToggleRow(
                title = "Show City Name",
                checked = config.showCityName,
                onCheckedChange = { config = config.copy(showCityName = it) }
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    scope.launch {
                        app.container.preferencesRepository.saveWidgetConfig(config)
                        val glanceManager = GlanceAppWidgetManager(app)
                        val glanceId = glanceManager.getGlanceIdBy(appWidgetId)
                        when {
                            providerClassName.endsWith(DashboardPrayerWidgetReceiver::class.java.simpleName) ->
                                DashboardPrayerGlanceWidget().update(app, glanceId)
                            providerClassName.endsWith(MediumPrayerWidgetReceiver::class.java.simpleName) ->
                                MediumPrayerGlanceWidget().update(app, glanceId)
                            else ->
                                CompactPrayerGlanceWidget().update(app, glanceId)
                        }
                        app.container.alarmScheduler.scheduleNextFromPreferences()
                        onSaved()
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isSaving) "Saving..." else "Save & Apply Widget")
            }
        }
    }
}

@Composable
private fun ConfigToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
