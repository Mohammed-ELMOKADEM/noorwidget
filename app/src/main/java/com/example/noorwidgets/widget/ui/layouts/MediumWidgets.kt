package com.example.noorwidgets.widget.ui.layouts

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.noorwidgets.data.model.PrayerType
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.widget.ui.components.GlanceChronometer
import com.example.noorwidgets.widget.ui.components.GlancePrayerColumn
import com.example.noorwidgets.widget.ui.components.GlancePrayerRow
import com.example.noorwidgets.widget.ui.components.WidgetContainerBox
import com.example.noorwidgets.widget.ui.components.WidgetPalette

@Composable
fun Widget2x4Or2x5(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val visiblePrayers = if (config.showSunrise) {
        state.prayers
    } else {
        state.prayers.filter { it.type != PrayerType.SUNRISE }
    }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 12.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (config.showCityName) {
                Text(
                    text = state.cityName,
                    style = TextStyle(
                        color = palette.secondaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Text(
                text = "${state.hijriDay} ${state.hijriMonthNameEn}",
                style = TextStyle(
                    color = palette.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${state.nextPrayer.displayName} in ",
                    style = TextStyle(color = palette.secondaryText, fontSize = 12.sp)
                )
                GlanceChronometer(
                    nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                    textColorInt = palette.accentInt,
                    textSizeSp = 12f
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            visiblePrayers.forEach { item ->
                GlancePrayerRow(
                    item = item,
                    palette = palette,
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
    }
}

@Composable
fun Widget3x3Or2x3(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val mandatory = state.prayers.filter { it.type != PrayerType.SUNRISE }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 12.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "${state.hijriDay} ${state.hijriMonthNameEn}",
                        style = TextStyle(
                            color = palette.primaryText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (config.showCityName) {
                        Text(
                            text = state.cityName,
                            style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                        )
                    }
                }
                GlanceChronometer(
                    nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                    textColorInt = palette.accentInt,
                    textSizeSp = 14f
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            mandatory.forEach { item ->
                GlancePrayerRow(
                    item = item,
                    palette = palette,
                    compactLabel = true,
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
    }
}

@Composable
fun Widget3x2To5x2(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette,
    includeSunrise: Boolean = false
) {
    val items = if (includeSunrise && config.showSunrise) {
        state.prayers
    } else {
        state.prayers.filter { it.type != PrayerType.SUNRISE }
    }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 14.dp) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    val title = buildString {
                        if (config.showCityName) {
                            append(state.cityName)
                            append(" · ")
                        }
                        append("${state.hijriDay} ${state.hijriMonthNameEn} ${state.hijriYear}")
                    }
                    Text(
                        text = title,
                        style = TextStyle(
                            color = palette.primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (config.showGregorianDate) {
                        Text(
                            text = state.gregorianFormatted,
                            style = TextStyle(color = palette.secondaryText, fontSize = 11.sp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${state.nextPrayer.displayName} ",
                        style = TextStyle(color = palette.secondaryText, fontSize = 12.sp)
                    )
                    GlanceChronometer(
                        nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                        textColorInt = palette.accentInt,
                        textSizeSp = 14f
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    GlancePrayerColumn(
                        item = item,
                        palette = palette,
                        modifier = GlanceModifier.defaultWeight()
                    )
                }
            }
        }
    }
}
