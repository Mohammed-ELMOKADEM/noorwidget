package com.example.noorwidgets.widget.ui.components

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.unit.ColorProvider
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.data.model.WidgetThemeMode

data class WidgetPalette(
    val background: ColorProvider,
    val primaryText: ColorProvider,
    val secondaryText: ColorProvider,
    val accent: ColorProvider,
    val accentInt: Int,
    val highlightSurface: ColorProvider,
    val divider: ColorProvider
)

@Composable
fun rememberWidgetPalette(config: WidgetConfig): WidgetPalette {
    val context = LocalContext.current
    val opacity = config.backgroundOpacity.coerceIn(0f, 1f)

    return when (config.themeMode) {
        WidgetThemeMode.LIGHT -> buildStaticPalette(isDark = false, opacity = opacity)
        WidgetThemeMode.DARK -> buildStaticPalette(isDark = true, opacity = opacity)
        WidgetThemeMode.SYSTEM -> buildStaticPalette(
            isDark = isSystemInDarkTheme(context),
            opacity = opacity
        )
        WidgetThemeMode.MATERIAL_YOU -> {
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
                highlightSurface = ColorProvider(primaryContainer.copy(alpha = (opacity + 0.15f).coerceAtMost(1f))),
                divider = ColorProvider(onSurfaceVariant.copy(alpha = 0.22f))
            )
        }
    }
}

private fun buildStaticPalette(isDark: Boolean, opacity: Float): WidgetPalette {
    val bgBase = if (isDark) Color(0xFF101413) else Color(0xFFFAFBF9)
    val primary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF18181B)
    val secondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF52525B)
    val accent = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val highlight = if (isDark) Color(0xFF132A22) else Color(0xFFD1FAE5)
    val divider = if (isDark) Color(0x33FFFFFF) else Color(0x22000000)

    return WidgetPalette(
        background = ColorProvider(bgBase.copy(alpha = opacity)),
        primaryText = ColorProvider(primary),
        secondaryText = ColorProvider(secondary),
        accent = ColorProvider(accent),
        accentInt = accent.toArgb(),
        highlightSurface = ColorProvider(highlight.copy(alpha = (opacity + 0.15f).coerceAtMost(1f))),
        divider = ColorProvider(divider)
    )
}

private fun isSystemInDarkTheme(context: Context): Boolean {
    val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return nightMode == Configuration.UI_MODE_NIGHT_YES
}
