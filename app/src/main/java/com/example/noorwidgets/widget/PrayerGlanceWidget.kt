package com.example.noorwidgets.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.example.noorwidgets.NoorWidgetsApplication
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.widget.ui.components.rememberWidgetPalette
import com.example.noorwidgets.widget.ui.layouts.Widget1x1
import com.example.noorwidgets.widget.ui.layouts.Widget1x2
import com.example.noorwidgets.widget.ui.layouts.Widget1x3
import com.example.noorwidgets.widget.ui.layouts.Widget1x4Or1x5
import com.example.noorwidgets.widget.ui.layouts.Widget2x1Or3x1
import com.example.noorwidgets.widget.ui.layouts.Widget2x2
import com.example.noorwidgets.widget.ui.layouts.Widget2x4Or2x5
import com.example.noorwidgets.widget.ui.layouts.Widget3x2To5x2
import com.example.noorwidgets.widget.ui.layouts.Widget3x3Or2x3
import com.example.noorwidgets.widget.ui.layouts.Widget3x4
import com.example.noorwidgets.widget.ui.layouts.Widget4x1Or5x1
import com.example.noorwidgets.widget.ui.layouts.Widget4x4To5x5

enum class WidgetFamily {
    COMPACT,
    MEDIUM,
    DASHBOARD
}

abstract class BasePrayerGlanceWidget(
    private val family: WidgetFamily
) : GlanceAppWidget() {

    override val sizeMode: SizeMode
        get() = when (family) {
            WidgetFamily.COMPACT -> SizeMode.Responsive(
                setOf(SIZE_1X1, SIZE_2X1, SIZE_4X1, SIZE_1X2, SIZE_1X3, SIZE_1X4, SIZE_1X5, SIZE_2X2)
            )
            WidgetFamily.MEDIUM -> SizeMode.Responsive(
                setOf(SIZE_3X2, SIZE_4X2, SIZE_5X2, SIZE_2X3, SIZE_3X3, SIZE_2X4)
            )
            WidgetFamily.DASHBOARD -> SizeMode.Responsive(
                setOf(SIZE_3X4, SIZE_4X4, SIZE_5X4)
            )
        }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as NoorWidgetsApplication
        val appWidgetId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val prefs = app.container.preferencesRepository.getUserPreferences()
        val dhikrPrefs = app.container.preferencesRepository.getDhikrPreferences()
        val config = app.container.preferencesRepository.getWidgetConfig(appWidgetId)
        val state = app.container.prayerRepository.computeWidgetState(
            prefs = prefs,
            showSunrise = config.showSunrise,
            dhikrPrefs = dhikrPrefs
        )

        provideContent {
            GlanceTheme {
                WidgetContent(
                    family = family,
                    state = state,
                    config = config
                )
            }
        }
    }

    companion object {
        // 11 DpSize buckets covering 1x1 through 5x5 across 4/5/6-column launchers
        val SIZE_1X1 = DpSize(56.dp, 56.dp)
        val SIZE_2X1 = DpSize(120.dp, 56.dp)
        val SIZE_4X1 = DpSize(250.dp, 56.dp)
        val SIZE_1X2 = DpSize(56.dp, 120.dp)
        val SIZE_1X3 = DpSize(56.dp, 195.dp)
        val SIZE_1X4 = DpSize(56.dp, 275.dp)
        val SIZE_1X5 = DpSize(56.dp, 345.dp)
        val SIZE_2X2 = DpSize(120.dp, 120.dp)
        val SIZE_3X2 = DpSize(190.dp, 120.dp)
        val SIZE_4X2 = DpSize(250.dp, 120.dp)
        val SIZE_5X2 = DpSize(320.dp, 120.dp)
        val SIZE_2X3 = DpSize(120.dp, 195.dp)
        val SIZE_3X3 = DpSize(195.dp, 195.dp)
        val SIZE_2X4 = DpSize(120.dp, 275.dp)
        val SIZE_3X4 = DpSize(210.dp, 275.dp)
        val SIZE_4X4 = DpSize(275.dp, 275.dp)
        val SIZE_5X4 = DpSize(330.dp, 275.dp)
    }
}

@Composable
private fun WidgetContent(
    family: WidgetFamily,
    state: PrayerWidgetState,
    config: WidgetConfig
) {
    val size = LocalSize.current
    val palette = rememberWidgetPalette(config)

    when (family) {
        WidgetFamily.COMPACT -> when {
            size.width >= 240.dp && size.height <= 105.dp -> Widget4x1Or5x1(state, config, palette)
            size.width >= 115.dp && size.height <= 105.dp -> Widget2x1Or3x1(state, config, palette)
            size.width >= 115.dp && size.height >= 115.dp -> Widget2x2(state, config, palette)
            size.height >= 335.dp -> Widget1x4Or1x5(state, config, palette, includeSunrise = true)
            size.height >= 265.dp -> Widget1x4Or1x5(state, config, palette, includeSunrise = false)
            size.height >= 185.dp -> Widget1x3(state, config, palette)
            size.height >= 110.dp -> Widget1x2(state, config, palette)
            else -> Widget1x1(state, config, palette)
        }
        WidgetFamily.MEDIUM -> when {
            size.width >= 310.dp && size.height < 220.dp ->
                Widget3x2To5x2(state, config, palette, includeSunrise = true)
            size.width >= 185.dp && size.height < 185.dp ->
                Widget3x2To5x2(state, config, palette, includeSunrise = false)
            size.height < 250.dp -> Widget3x3Or2x3(state, config, palette)
            else -> Widget2x4Or2x5(state, config, palette)
        }
        WidgetFamily.DASHBOARD -> when {
            size.width >= 270.dp -> Widget4x4To5x5(state, config, palette)
            else -> Widget3x4(state, config, palette)
        }
    }
}

class CompactPrayerGlanceWidget : BasePrayerGlanceWidget(WidgetFamily.COMPACT)
class MediumPrayerGlanceWidget : BasePrayerGlanceWidget(WidgetFamily.MEDIUM)
class DashboardPrayerGlanceWidget : BasePrayerGlanceWidget(WidgetFamily.DASHBOARD)
