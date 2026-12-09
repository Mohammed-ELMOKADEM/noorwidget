package com.example.noorwidgets.widget.ui.layouts

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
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
import com.example.noorwidgets.widget.ui.components.GlancePrayerRow
import com.example.noorwidgets.widget.ui.components.WidgetContainerBox
import com.example.noorwidgets.widget.ui.components.WidgetPalette

@Composable
fun Widget3x4(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val visiblePrayers = if (config.showSunrise) {
        state.prayers
    } else {
        state.prayers.filter { it.type != PrayerType.SUNRISE }
    }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 14.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            DashboardHeroBanner(state = state, config = config, palette = palette)
            Spacer(modifier = GlanceModifier.height(10.dp))
            visiblePrayers.forEach { item ->
                GlancePrayerRow(
                    item = item,
                    palette = palette,
                    modifier = GlanceModifier.defaultWeight()
                )
            }
            if (state.showDhikrOnLargeWidgets && !state.activeDhikrText.isNullOrBlank()) {
                Spacer(modifier = GlanceModifier.height(6.dp))
                DhikrFooterStrip(state = state, palette = palette)
            }
        }
    }
}

@Composable
fun Widget4x4To5x5(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val visiblePrayers = if (config.showSunrise) {
        state.prayers
    } else {
        state.prayers.filter { it.type != PrayerType.SUNRISE }
    }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 16.dp) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            DashboardHeroBanner(state = state, config = config, palette = palette)

            Spacer(modifier = GlanceModifier.height(10.dp))

            visiblePrayers.forEach { item ->
                GlancePrayerRow(
                    item = item,
                    palette = palette,
                    modifier = GlanceModifier.defaultWeight()
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.divider)
            ) {}
            Spacer(modifier = GlanceModifier.height(8.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Middle of Night",
                        style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                    )
                    Text(
                        text = state.middleOfNightFormatted,
                        style = TextStyle(
                            color = palette.primaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                state.sunnahFastingLabel?.let { label ->
                    Box(
                        modifier = GlanceModifier
                            .background(palette.highlightSurface)
                            .cornerRadius(8.dp)
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                color = palette.accent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Last Third (Qiyam)",
                        style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                    )
                    Text(
                        text = state.lastThirdOfNightFormatted,
                        style = TextStyle(
                            color = palette.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            if (state.showDhikrOnLargeWidgets && !state.activeDhikrText.isNullOrBlank()) {
                Spacer(modifier = GlanceModifier.height(6.dp))
                DhikrFooterStrip(state = state, palette = palette)
            }
        }
    }
}

@Composable
private fun DhikrFooterStrip(
    state: PrayerWidgetState,
    palette: WidgetPalette
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(palette.highlightSurface)
            .cornerRadius(10.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = state.activeDhikrText.orEmpty(),
            maxLines = 1,
            style = TextStyle(
                color = palette.primaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = GlanceModifier.defaultWeight()
        )
        Text(
            text = "  · ${state.dhikrDailyCount}",
            style = TextStyle(
                color = palette.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
private fun DashboardHeroBanner(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(palette.highlightSurface)
            .cornerRadius(14.dp)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = GlanceModifier.defaultWeight()) {
            if (config.showCityName) {
                Text(
                    text = state.cityName,
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Text(
                text = "${state.hijriDay} ${state.hijriMonthNameEn} ${state.hijriYear}",
                style = TextStyle(
                    color = palette.primaryText,
                    fontSize = 15.sp,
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

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "Next: ${state.nextPrayer.displayName}",
                style = TextStyle(color = palette.secondaryText, fontSize = 11.sp)
            )
            GlanceChronometer(
                nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                textColorInt = palette.accentInt,
                textSizeSp = 16f
            )
        }
    }
}
