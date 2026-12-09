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
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.noorwidgets.data.model.CompactMode
import com.example.noorwidgets.data.model.PrayerType
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.widget.ui.components.GlanceChronometer
import com.example.noorwidgets.widget.ui.components.GlancePrayerRow
import com.example.noorwidgets.widget.ui.components.WidgetContainerBox
import com.example.noorwidgets.widget.ui.components.WidgetPalette

@Composable
fun Widget1x1(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 8.dp) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.compactModeType == CompactMode.HIJRI_DATE) {
                Text(
                    text = state.hijriDay.toString(),
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = state.hijriMonthNameEn.take(3),
                    style = TextStyle(
                        color = palette.primaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            } else {
                Text(
                    text = state.nextPrayer.shortName,
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(2.dp))
                Text(
                    text = nextItem?.formattedTime ?: "--:--",
                    style = TextStyle(
                        color = palette.primaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun Widget2x2(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 12.dp) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = GlanceModifier
                    .background(palette.highlightSurface)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${state.hijriDay} ${state.hijriMonthNameEn.take(3)}",
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "Next: ${state.nextPrayer.displayName}",
                style = TextStyle(color = palette.secondaryText, fontSize = 11.sp)
            )
            GlanceChronometer(
                nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                textColorInt = palette.accentInt,
                textSizeSp = 17f
            )
            Text(
                text = nextItem?.formattedTime ?: "--:--",
                style = TextStyle(
                    color = palette.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            if (config.showCityName) {
                Text(
                    text = state.cityName,
                    style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                )
            }
        }
    }
}

@Composable
fun Widget2x1Or3x1(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 12.dp) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "${state.hijriDay} ${state.hijriMonthNameEn.take(3)}",
                    style = TextStyle(
                        color = palette.primaryText,
                        fontSize = 13.sp,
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
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${state.nextPrayer.shortName} · ${nextItem?.formattedTime ?: "--:--"}",
                    style = TextStyle(
                        color = palette.primaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                GlanceChronometer(
                    nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                    textColorInt = palette.accentInt,
                    textSizeSp = 13f
                )
            }
        }
    }
}

@Composable
fun Widget1x2(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 10.dp) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${state.hijriDay} ${state.hijriMonthNameEn.take(3)}",
                style = TextStyle(
                    color = palette.secondaryText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.divider)
            ) {}
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = state.nextPrayer.displayName,
                style = TextStyle(
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = nextItem?.formattedTime ?: "--:--",
                style = TextStyle(
                    color = palette.primaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun Widget1x3(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val mandatory = state.prayers.filter { it.type != PrayerType.SUNRISE }
    val nextIndex = mandatory.indexOfFirst { it.type == state.nextPrayer }.coerceAtLeast(0)
    val nextItem = mandatory.getOrNull(nextIndex)
    val followingItem = mandatory.getOrNull((nextIndex + 1) % mandatory.size)

    WidgetContainerBox(config = config, palette = palette, contentPadding = 10.dp) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${state.hijriDay} ${state.hijriMonthNameEn.take(3)}",
                style = TextStyle(
                    color = palette.secondaryText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = state.nextPrayer.shortName,
                style = TextStyle(
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            GlanceChronometer(
                nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                textColorInt = palette.accentInt,
                textSizeSp = 13f
            )
            Text(
                text = nextItem?.formattedTime ?: "--:--",
                style = TextStyle(
                    color = palette.primaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            if (followingItem != null) {
                Text(
                    text = "${followingItem.type.shortName} ${followingItem.formattedTime}",
                    style = TextStyle(color = palette.secondaryText, fontSize = 10.sp)
                )
            }
        }
    }
}

@Composable
fun Widget1x4Or1x5(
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

    WidgetContainerBox(config = config, palette = palette, contentPadding = 8.dp) {
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${state.hijriDay} ${state.hijriMonthNameEn.take(3)}",
                style = TextStyle(
                    color = palette.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            items.forEach { item ->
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
fun Widget4x1Or5x1(
    state: PrayerWidgetState,
    config: WidgetConfig,
    palette: WidgetPalette
) {
    val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }

    WidgetContainerBox(config = config, palette = palette, contentPadding = 12.dp) {
        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "${state.hijriDay} ${state.hijriMonthNameEn} ${state.hijriYear}",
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

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = GlanceModifier.padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "Next: ${state.nextPrayer.displayName}",
                    style = TextStyle(color = palette.secondaryText, fontSize = 11.sp)
                )
                GlanceChronometer(
                    nextPrayerEpochMillis = state.nextPrayerEpochMillis,
                    textColorInt = palette.accentInt,
                    textSizeSp = 15f
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            Box(
                modifier = GlanceModifier
                    .fillMaxHeight()
                    .background(palette.highlightSurface)
                    .cornerRadius(12.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nextItem?.formattedTime ?: "--:--",
                    style = TextStyle(
                        color = palette.accent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
