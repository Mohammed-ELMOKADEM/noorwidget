package com.example.noorwidgets.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.BackgroundType
import com.example.noorwidgets.data.model.CompactMode
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.TextColorMode
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.data.model.WidgetThemeMode
import com.example.noorwidgets.ui.components.PreviewSize
import com.example.noorwidgets.ui.components.WidgetPreviewCard
import com.example.noorwidgets.widget.CompactPrayerGlanceWidget
import com.example.noorwidgets.widget.DashboardPrayerGlanceWidget
import com.example.noorwidgets.widget.MediumPrayerGlanceWidget
import com.example.noorwidgets.widget.WidgetBackgroundManager
import com.example.noorwidgets.widget.WidgetFamily
import com.example.noorwidgets.widget.receivers.Compact1x2PrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.Compact1x3PrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.CompactPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.Dashboard3x4PrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.DashboardPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.MediumPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.MediumTallPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.TallStripPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.WideStripPrayerWidgetReceiver
import com.example.noorwidgets.widget.receivers.WidgetPinSuccessReceiver
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetStudioScreen(
    app: NoorWidgetsApplication,
    state: PrayerWidgetState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var previewSize by remember { mutableStateOf(PreviewSize.SIZE_4X4) }
    var config by remember {
        mutableStateOf(WidgetConfig(appWidgetId = WidgetPinSuccessReceiver.PENDING_CONFIG_ID))
    }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showFallbackGuide by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = WidgetBackgroundManager.saveAndDownscaleImage(
                    context = context,
                    sourceUri = uri,
                    targetId = WidgetPinSuccessReceiver.PENDING_CONFIG_ID
                )
                result.onSuccess { path ->
                    config = config.copy(
                        backgroundType = BackgroundType.CUSTOM_IMAGE,
                        customImagePath = path
                    )
                    statusMessage = "Photo ready (downscaled ≤ 800px WebP)."
                }.onFailure { err ->
                    statusMessage = err.message ?: "Failed to process image."
                }
            }
        }
    }

    val targetFamily = when (previewSize) {
        PreviewSize.SIZE_1X1, PreviewSize.SIZE_1X2, PreviewSize.SIZE_1X3,
        PreviewSize.SIZE_1X4, PreviewSize.SIZE_4X1 -> WidgetFamily.COMPACT
        PreviewSize.SIZE_2X4, PreviewSize.SIZE_4X2 -> WidgetFamily.MEDIUM
        PreviewSize.SIZE_3X4, PreviewSize.SIZE_4X4 -> WidgetFamily.DASHBOARD
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Widget Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        WidgetPreviewCard(
            state = state,
            config = config,
            previewSize = previewSize
        )

        Text("Grid Size", style = MaterialTheme.typography.titleSmall)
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

        Text("Background Style", style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                BackgroundType.MATERIAL_YOU to "Material You",
                BackgroundType.SOLID_COLOR to "Solid",
                BackgroundType.GRADIENT to "Gradient",
                BackgroundType.CUSTOM_IMAGE to "Custom Photo"
            ).forEach { (type, label) ->
                FilterChip(
                    selected = config.backgroundType == type,
                    onClick = { config = config.copy(backgroundType = type) },
                    label = { Text(label) }
                )
            }
        }

        if (config.backgroundType == BackgroundType.CUSTOM_IMAGE) {
            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.height(0.dp))
                Text("  Choose Photo from Gallery")
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Photo Scrim Darkness", style = MaterialTheme.typography.titleSmall)
                    Text("${(config.imageScrimOpacity * 100).roundToInt()}%")
                }
                Slider(
                    value = config.imageScrimOpacity,
                    onValueChange = { config = config.copy(imageScrimOpacity = it) },
                    valueRange = 0f..0.85f
                )
            }
        } else {
            Text("Theme", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WidgetThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.themeMode == mode,
                        onClick = { config = config.copy(themeMode = mode) },
                        label = { Text(mode.name.replace('_', ' ')) }
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Background Opacity", style = MaterialTheme.typography.titleSmall)
                    Text("${(config.backgroundOpacity * 100).roundToInt()}%")
                }
                Slider(
                    value = config.backgroundOpacity,
                    onValueChange = { config = config.copy(backgroundOpacity = it) },
                    valueRange = 0f..1f
                )
            }
        }

        Text("Text Color", style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                TextColorMode.AUTO_CONTRAST to "Auto",
                TextColorMode.PURE_WHITE to "White",
                TextColorMode.PURE_BLACK to "Black",
                TextColorMode.GOLD_ACCENT to "Gold Accent"
            ).forEach { (mode, label) ->
                FilterChip(
                    selected = config.textColorMode == mode,
                    onClick = { config = config.copy(textColorMode = mode) },
                    label = { Text(label) }
                )
            }
        }

        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Corner Radius", style = MaterialTheme.typography.titleSmall)
                Text("${config.cornerRadiusDp} dp")
            }
            Slider(
                value = config.cornerRadiusDp.toFloat(),
                onValueChange = { config = config.copy(cornerRadiusDp = it.roundToInt()) },
                valueRange = 0f..32f
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Subtle Border Stroke (${config.borderStrokeWidthDp} dp)", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 1, 2).forEach { stroke ->
                    FilterChip(
                        selected = config.borderStrokeWidthDp == stroke,
                        onClick = { config = config.copy(borderStrokeWidthDp = stroke) },
                        label = { Text("${stroke}dp") }
                    )
                }
            }
        }

        StudioToggle("Show Sunrise", config.showSunrise) {
            config = config.copy(showSunrise = it)
        }
        StudioToggle("Show Gregorian Date", config.showGregorianDate) {
            config = config.copy(showGregorianDate = it)
        }
        StudioToggle("Show City Name", config.showCityName) {
            config = config.copy(showCityName = it)
        }

        if (previewSize == PreviewSize.SIZE_1X1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = config.compactModeType == CompactMode.NEXT_PRAYER,
                    onClick = { config = config.copy(compactModeType = CompactMode.NEXT_PRAYER) },
                    label = { Text("1×1: Next Prayer") }
                )
                FilterChip(
                    selected = config.compactModeType == CompactMode.HIJRI_DATE,
                    onClick = { config = config.copy(compactModeType = CompactMode.HIJRI_DATE) },
                    label = { Text("1×1: Hijri Date") }
                )
            }
        }

        statusMessage?.let { msg ->
            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        if (showFallbackGuide) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Manual Pinning Required", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Your launcher blocked automatic pinning. Long-press an empty space on your home screen → Widgets → NoorWidgets → drag your preferred size.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Button(
            onClick = {
                scope.launch {
                    val awManager = AppWidgetManager.getInstance(context)
                    if (!awManager.isRequestPinAppWidgetSupported) {
                        showFallbackGuide = true
                        return@launch
                    }

                    app.container.preferencesRepository.saveWidgetConfig(config)

                    val callbackIntent = Intent(context, WidgetPinSuccessReceiver::class.java).apply {
                        putExtra(WidgetPinSuccessReceiver.EXTRA_WIDGET_FAMILY, targetFamily.name)
                    }
                    val successCallback = PendingIntent.getBroadcast(
                        context,
                        targetFamily.ordinal,
                        callbackIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                    )

                    val glanceManager = GlanceAppWidgetManager(context)
                    val pinned = when (previewSize) {
                        PreviewSize.SIZE_1X1 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = CompactPrayerWidgetReceiver::class.java,
                            preview = CompactPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_1X2 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = Compact1x2PrayerWidgetReceiver::class.java,
                            preview = CompactPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_1X3 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = Compact1x3PrayerWidgetReceiver::class.java,
                            preview = CompactPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_1X4 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = TallStripPrayerWidgetReceiver::class.java,
                            preview = CompactPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_4X1 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = WideStripPrayerWidgetReceiver::class.java,
                            preview = CompactPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_2X4 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = MediumTallPrayerWidgetReceiver::class.java,
                            preview = MediumPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_4X2 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = MediumPrayerWidgetReceiver::class.java,
                            preview = MediumPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_3X4 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = Dashboard3x4PrayerWidgetReceiver::class.java,
                            preview = DashboardPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                        PreviewSize.SIZE_4X4 -> glanceManager.requestPinGlanceAppWidget(
                            receiver = DashboardPrayerWidgetReceiver::class.java,
                            preview = DashboardPrayerGlanceWidget(),
                            successCallback = successCallback
                        )
                    }
                    if (!pinned) {
                        showFallbackGuide = true
                    } else {
                        statusMessage = "Pin request sent to launcher."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.AddToHomeScreen, contentDescription = null)
            Text("  Add to Home Screen")
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun StudioToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
