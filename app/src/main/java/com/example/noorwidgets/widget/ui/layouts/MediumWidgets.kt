package com.example.noorwidgets.widget.ui.layouts

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.noorwidgets.data.model.PrayerType
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.widget.ui.components.GlanceChronometer
import com.example.noorwidgets.widget.ui.components.GlancePrayerColumn
import com.example.noorwidgets.widget.ui.components.GlancePrayerRow
import com.example.noorwidgets.widget.ui.components.WidgetPalette

@Composable
fun Widget2x4(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val visiblePrayers = if (config.showSunrise) {
        state.prayers
    } else {
        state.prayers.filter { it.type != PrayerType.SUNRISE }
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(palette.background)
            .cornerRadius(config.cornerRadiusDp.dp)
            .padding(12.dp)
    ) {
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
                style = TextStyle(
                    color = palette.secondaryText,
                    fontSize = 12.sp
                )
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

@Composable
fun Widget4x2(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val mandatory = state.prayers.filter { it.type != PrayerType.SUNRISE }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(palette.background)
            .cornerRadius(config.cornerRadiusDp.dp)
            .padding(14.dp),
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
                        style = TextStyle(
                            color = palette.secondaryText,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${state.nextPrayer.displayName} ",
                    style = TextStyle(
                        color = palette.secondaryText,
                        fontSize = 12.sp
                    )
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
            mandatory.forEach { item ->
                GlancePrayerColumn(
                    item = item,
                    palette = palette,
                    modifier = GlanceModifier.defaultWeight()
                )
            }
        }
    }
}
