package com.example.noorwidgets.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.noorwidgets.data.model.BackgroundType
import com.example.noorwidgets.data.model.CompactMode
import com.example.noorwidgets.data.model.PrayerType
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.TextColorMode
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.data.model.WidgetThemeMode
import com.example.noorwidgets.widget.WidgetBackgroundManager

enum class PreviewSize(val label: String) {
    SIZE_1X1("1×1"),
    SIZE_1X2("1×2"),
    SIZE_1X3("1×3"),
    SIZE_1X4("1×4"),
    SIZE_4X1("4×1"),
    SIZE_2X4("2×4"),
    SIZE_4X2("4×2"),
    SIZE_3X4("3×4"),
    SIZE_4X4("4×4")
}

@Composable
fun WidgetPreviewCard(
    state: PrayerWidgetState,
    config: WidgetConfig,
    previewSize: PreviewSize,
    modifier: Modifier = Modifier
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (config.themeMode) {
        WidgetThemeMode.DARK -> true
        WidgetThemeMode.LIGHT -> false
        WidgetThemeMode.SYSTEM, WidgetThemeMode.MATERIAL_YOU -> systemDark
    }

    val opacity = config.backgroundOpacity.coerceIn(0f, 1f)
    val bgBase = when {
        config.backgroundType == BackgroundType.CUSTOM_IMAGE -> Color(0xFF101413)
        config.backgroundType == BackgroundType.GRADIENT ->
            if (useDark) Color(0xFF0C231D) else Color(0xFFE6F4EF)
        config.themeMode == WidgetThemeMode.MATERIAL_YOU -> MaterialTheme.colorScheme.surface
        else -> if (useDark) Color(0xFF101413) else Color(0xFFFAFBF9)
    }
    val basePrimary = when {
        config.backgroundType == BackgroundType.CUSTOM_IMAGE -> Color(0xFFF4F4F5)
        config.themeMode == WidgetThemeMode.MATERIAL_YOU -> MaterialTheme.colorScheme.onSurface
        else -> if (useDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    }
    val baseSecondary = when {
        config.backgroundType == BackgroundType.CUSTOM_IMAGE -> Color(0xFFD4D4D8)
        config.themeMode == WidgetThemeMode.MATERIAL_YOU -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> if (useDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    }
    val baseAccent = when {
        config.backgroundType == BackgroundType.CUSTOM_IMAGE -> Color(0xFF34D399)
        config.themeMode == WidgetThemeMode.MATERIAL_YOU -> MaterialTheme.colorScheme.primary
        else -> if (useDark) Color(0xFF34D399) else Color(0xFF059669)
    }

    val primaryText = when (config.textColorMode) {
        TextColorMode.AUTO_CONTRAST -> basePrimary
        TextColorMode.PURE_WHITE -> Color.White
        TextColorMode.PURE_BLACK -> Color(0xFF09090B)
        TextColorMode.GOLD_ACCENT -> basePrimary
    }
    val secondaryText = when (config.textColorMode) {
        TextColorMode.AUTO_CONTRAST -> baseSecondary
        TextColorMode.PURE_WHITE -> Color(0xFFD4D4D8)
        TextColorMode.PURE_BLACK -> Color(0xFF3F3F46)
        TextColorMode.GOLD_ACCENT -> baseSecondary
    }
    val accent = when (config.textColorMode) {
        TextColorMode.AUTO_CONTRAST -> baseAccent
        TextColorMode.PURE_WHITE -> Color(0xFF34D399)
        TextColorMode.PURE_BLACK -> Color(0xFF047857)
        TextColorMode.GOLD_ACCENT -> Color(0xFFF59E0B)
    }
    val highlightBg = when {
        config.backgroundType == BackgroundType.CUSTOM_IMAGE ->
            Color(0xFF132A22).copy(alpha = 0.65f)
        config.themeMode == WidgetThemeMode.MATERIAL_YOU ->
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = (opacity + 0.15f).coerceAtMost(1f))
        else -> (if (useDark) Color(0xFF132A22) else Color(0xFFD1FAE5)).copy(alpha = (opacity + 0.15f).coerceAtMost(1f))
    }

    val customBitmap = remember(config.backgroundType, config.customImagePath) {
        if (config.backgroundType == BackgroundType.CUSTOM_IMAGE) {
            WidgetBackgroundManager.loadBitmap(config.customImagePath)?.asImageBitmap()
        } else {
            null
        }
    }

    val shape = RoundedCornerShape(config.cornerRadiusDp.dp)
    val borderMod = if (config.borderStrokeWidthDp > 0) {
        Modifier.border(config.borderStrokeWidthDp.dp, Color.White.copy(alpha = 0.35f), shape)
    } else {
        Modifier
    }
    val nextItem = state.prayers.firstOrNull { it.type == state.nextPrayer }
    val mandatory = state.prayers.filter { it.type != PrayerType.SUNRISE }
    val visiblePrayers = if (config.showSunrise) state.prayers else mandatory

    // Simulated wallpaper backdrop so transparency slider is immediately visible
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F3D33),
                        Color(0xFF1E293B),
                        Color(0xFF0F172A)
                    )
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .then(previewDimensionsModifier(previewSize))
                .clip(shape)
                .then(borderMod)
                .background(bgBase.copy(alpha = opacity)),
            contentAlignment = Alignment.Center
        ) {
            if (customBitmap != null) {
                Image(
                    bitmap = customBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = config.imageScrimOpacity.coerceIn(0f, 0.85f)))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
            when (previewSize) {
                PreviewSize.SIZE_1X1 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (config.compactModeType == CompactMode.HIJRI_DATE) {
                        Text("${state.hijriDay}", color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(state.hijriMonthNameEn.take(3), color = primaryText, fontSize = 11.sp)
                    } else {
                        Text(state.nextPrayer.shortName, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(nextItem?.formattedTime ?: "--:--", color = primaryText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                PreviewSize.SIZE_1X2 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.hijriDay} ${state.hijriMonthNameEn.take(3)}", color = secondaryText, fontSize = 10.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = secondaryText.copy(alpha = 0.25f))
                    Text(state.nextPrayer.displayName, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(nextItem?.formattedTime ?: "--:--", color = primaryText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                PreviewSize.SIZE_1X3 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.hijriDay} ${state.hijriMonthNameEn.take(3)}", color = secondaryText, fontSize = 10.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(state.nextPrayer.shortName, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("01:14:20", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(nextItem?.formattedTime ?: "--:--", color = primaryText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    val nextIdx = mandatory.indexOfFirst { it.type == state.nextPrayer }.coerceAtLeast(0)
                    val following = mandatory[(nextIdx + 1) % mandatory.size]
                    Text("${following.type.shortName} ${following.formattedTime}", color = secondaryText, fontSize = 10.sp)
                }

                PreviewSize.SIZE_1X4 -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${state.hijriDay} ${state.hijriMonthNameEn.take(3)}", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    mandatory.forEach { item ->
                        PreviewPrayerRow(item.type.shortName, item.formattedTime, item.isNext, primaryText, secondaryText, accent, highlightBg)
                    }
                }

                PreviewSize.SIZE_4X1 -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${state.hijriDay} ${state.hijriMonthNameEn}", color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if (config.showGregorianDate) {
                            Text(state.gregorianFormatted, color = secondaryText, fontSize = 10.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text("Next: ${state.nextPrayer.displayName}", color = secondaryText, fontSize = 10.sp)
                        Text("01:14:20", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(highlightBg)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(nextItem?.formattedTime ?: "--:--", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                PreviewSize.SIZE_2X4 -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (config.showCityName) Text(state.cityName, color = secondaryText, fontSize = 10.sp)
                    Text("${state.hijriDay} ${state.hijriMonthNameEn}", color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("${state.nextPrayer.displayName} in 01:14:20", color = accent, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    visiblePrayers.forEach { item ->
                        PreviewPrayerRow(item.type.displayName, item.formattedTime, item.isNext, primaryText, secondaryText, accent, highlightBg)
                    }
                }

                PreviewSize.SIZE_4X2 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            val title = buildString {
                                if (config.showCityName) append("${state.cityName} · ")
                                append("${state.hijriDay} ${state.hijriMonthNameEn} ${state.hijriYear}")
                            }
                            Text(title, color = primaryText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (config.showGregorianDate) Text(state.gregorianFormatted, color = secondaryText, fontSize = 10.sp)
                        }
                        Text("${state.nextPrayer.displayName} 01:14:20", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        mandatory.forEach { item ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .then(if (item.isNext) Modifier.background(highlightBg) else Modifier)
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(item.type.shortName, color = if (item.isNext) accent else secondaryText, fontSize = 10.sp, textAlign = TextAlign.Center)
                                Text(item.formattedTime, color = if (item.isNext) accent else primaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                PreviewSize.SIZE_3X4, PreviewSize.SIZE_4X4 -> Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(highlightBg)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            if (config.showCityName) Text(state.cityName, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("${state.hijriDay} ${state.hijriMonthNameEn} ${state.hijriYear}", color = primaryText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            if (config.showGregorianDate) Text(state.gregorianFormatted, color = secondaryText, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Next: ${state.nextPrayer.displayName}", color = secondaryText, fontSize = 10.sp)
                            Text("01:14:20", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    visiblePrayers.forEach { item ->
                        PreviewPrayerRow(item.type.displayName, item.formattedTime, item.isNext, primaryText, secondaryText, accent, highlightBg)
                    }
                    if (previewSize == PreviewSize.SIZE_4X4) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = secondaryText.copy(alpha = 0.25f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Middle of Night", color = secondaryText, fontSize = 9.sp)
                                Text(state.middleOfNightFormatted, color = primaryText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Last Third (Qiyam)", color = secondaryText, fontSize = 9.sp)
                                Text(state.lastThirdOfNightFormatted, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun PreviewPrayerRow(
    label: String,
    time: String,
    isNext: Boolean,
    primaryText: Color,
    secondaryText: Color,
    accent: Color,
    highlightBg: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .then(if (isNext) Modifier.background(highlightBg) else Modifier)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (isNext) accent else primaryText, fontSize = 11.sp, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium)
        Text(time, color = if (isNext) accent else secondaryText, fontSize = 11.sp, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal)
    }
}

private fun previewDimensionsModifier(size: PreviewSize): Modifier = when (size) {
    PreviewSize.SIZE_1X1 -> Modifier.width(88.dp).height(88.dp)
    PreviewSize.SIZE_1X2 -> Modifier.width(92.dp).height(140.dp)
    PreviewSize.SIZE_1X3 -> Modifier.width(96.dp).height(190.dp)
    PreviewSize.SIZE_1X4 -> Modifier.width(110.dp).height(225.dp)
    PreviewSize.SIZE_4X1 -> Modifier.fillMaxWidth().height(76.dp)
    PreviewSize.SIZE_2X4 -> Modifier.width(175.dp).height(255.dp)
    PreviewSize.SIZE_4X2 -> Modifier.fillMaxWidth().height(132.dp)
    PreviewSize.SIZE_3X4 -> Modifier.width(245.dp).height(275.dp)
    PreviewSize.SIZE_4X4 -> Modifier.fillMaxWidth().height(305.dp)
}
