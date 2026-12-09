package com.example.noorwidgets.widget.ui.components

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.unit.ColorProvider
import com.example.noorwidgets.data.model.BackgroundType
import com.example.noorwidgets.data.model.TextColorMode
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.data.model.WidgetThemeMode
import com.example.noorwidgets.ui.MainActivity
import com.example.noorwidgets.widget.WidgetBackgroundManager

data class WidgetPalette(
    val background: ColorProvider,
    val primaryText: ColorProvider,
    val secondaryText: ColorProvider,
    val accent: ColorProvider,
    val accentInt: Int,
    val highlightSurface: ColorProvider,
    val divider: ColorProvider,
    val borderColor: ColorProvider
)

@Composable
fun rememberWidgetPalette(config: WidgetConfig): WidgetPalette {
    val context = LocalContext.current
    val opacity = config.backgroundOpacity.coerceIn(0f, 1f)

    val base = when {
        config.backgroundType == BackgroundType.CUSTOM_IMAGE -> {
            buildStaticPalette(isDark = true, opacity = opacity)
        }
        config.backgroundType == BackgroundType.GRADIENT -> {
            val isDark = config.themeMode != WidgetThemeMode.LIGHT
            val bg = if (isDark) Color(0xFF0C231D) else Color(0xFFE6F4EF)
            buildStaticPalette(isDark = isDark, opacity = opacity, overrideBg = bg)
        }
        config.themeMode == WidgetThemeMode.LIGHT -> buildStaticPalette(isDark = false, opacity = opacity)
        config.themeMode == WidgetThemeMode.DARK -> buildStaticPalette(isDark = true, opacity = opacity)
        config.themeMode == WidgetThemeMode.SYSTEM -> buildStaticPalette(
            isDark = isSystemInDarkTheme(context),
            opacity = opacity
        )
        else -> {
            val surface = GlanceTheme.colors.surface.getColor(context)
            val accentColor = GlanceTheme.colors.primary.getColor(context)
            val onSurface = GlanceTheme.colors.onSurface.getColor(context)
            val onSurfaceVariant = GlanceTheme.colors.onSurfaceVariant.getColor(context)
            val primaryContainer = GlanceTheme.colors.primaryContainer.getColor(context)

            WidgetPalette(
                background = ColorProvider(surface.copy(alpha = opacity)),
                primaryText = ColorProvider(onSurface),
                secondaryText = ColorProvider(onSurfaceVariant),
                accent = ColorProvider(accentColor),
                accentInt = accentColor.toArgb(),
                highlightSurface = ColorProvider(
                    primaryContainer.copy(alpha = (opacity + 0.15f).coerceAtMost(1f))
                ),
                divider = ColorProvider(onSurfaceVariant.copy(alpha = 0.22f)),
                borderColor = ColorProvider(onSurfaceVariant.copy(alpha = 0.28f))
            )
        }
    }

    return applyTextColorMode(base, config.textColorMode)
}

private fun applyTextColorMode(
    palette: WidgetPalette,
    mode: TextColorMode
): WidgetPalette {
    return when (mode) {
        TextColorMode.AUTO_CONTRAST -> palette
        TextColorMode.PURE_WHITE -> palette.copy(
            primaryText = ColorProvider(Color.White),
            secondaryText = ColorProvider(Color(0xFFD4D4D8)),
            accent = ColorProvider(Color(0xFF34D399)),
            accentInt = Color(0xFF34D399).toArgb()
        )
        TextColorMode.PURE_BLACK -> palette.copy(
            primaryText = ColorProvider(Color(0xFF09090B)),
            secondaryText = ColorProvider(Color(0xFF3F3F46)),
            accent = ColorProvider(Color(0xFF047857)),
            accentInt = Color(0xFF047857).toArgb()
        )
        TextColorMode.GOLD_ACCENT -> {
            val gold = Color(0xFFF59E0B)
            palette.copy(
                accent = ColorProvider(gold),
                accentInt = gold.toArgb()
            )
        }
    }
}

private fun buildStaticPalette(
    isDark: Boolean,
    opacity: Float,
    overrideBg: Color? = null
): WidgetPalette {
    val bgBase = overrideBg ?: if (isDark) Color(0xFF101413) else Color(0xFFFAFBF9)
    val primary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    val secondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    val accent = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val highlight = if (isDark) Color(0xFF132A22) else Color(0xFFD1FAE5)
    val divider = if (isDark) Color(0x33FFFFFF) else Color(0x22000000)
    val border = if (isDark) Color(0x44FFFFFF) else Color(0x22000000)

    return WidgetPalette(
        background = ColorProvider(bgBase.copy(alpha = opacity)),
        primaryText = ColorProvider(primary),
        secondaryText = ColorProvider(secondary),
        accent = ColorProvider(accent),
        accentInt = accent.toArgb(),
        highlightSurface = ColorProvider(highlight.copy(alpha = (opacity + 0.15f).coerceAtMost(1f))),
        divider = ColorProvider(divider),
        borderColor = ColorProvider(border)
    )
}

@Composable
fun WidgetContainerBox(
    config: WidgetConfig,
    palette: WidgetPalette,
    contentPadding: Dp = 10.dp,
    content: @Composable () -> Unit
) {
    val bitmap = remember(config.backgroundType, config.customImagePath) {
        if (config.backgroundType == BackgroundType.CUSTOM_IMAGE) {
            WidgetBackgroundManager.loadBitmap(config.customImagePath)
        } else {
            null
        }
    }

    val radius = config.cornerRadiusDp.dp
    val borderDp = config.borderStrokeWidthDp.coerceIn(0, 2).dp

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(radius)
            .then(
                if (borderDp > 0.dp) {
                    GlanceModifier.background(palette.borderColor).padding(borderDp)
                } else {
                    GlanceModifier
                }
            )
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(radius)
                .background(palette.background)
        ) {
            if (bitmap != null) {
                Image(
                    provider = ImageProvider(bitmap),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = GlanceModifier.fillMaxSize()
                )
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(
                            ColorProvider(
                                Color.Black.copy(alpha = config.imageScrimOpacity.coerceIn(0f, 0.85f))
                            )
                        )
                ) {}
            }

            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(contentPadding)
            ) {
                content()
            }
        }
    }
}

private fun isSystemInDarkTheme(context: Context): Boolean {
    val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return nightMode == Configuration.UI_MODE_NIGHT_YES
}
