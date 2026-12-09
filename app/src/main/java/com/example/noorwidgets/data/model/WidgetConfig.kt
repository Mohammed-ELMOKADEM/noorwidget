package com.example.noorwidgets.data.model

enum class WidgetThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    MATERIAL_YOU
}

enum class CompactMode {
    NEXT_PRAYER,
    HIJRI_DATE
}

data class WidgetConfig(
    val appWidgetId: Int,
    val themeMode: WidgetThemeMode = WidgetThemeMode.MATERIAL_YOU,
    val backgroundOpacity: Float = 0.85f,
    val cornerRadiusDp: Int = 20,
    val showSunrise: Boolean = true,
    val showGregorianDate: Boolean = true,
    val showCityName: Boolean = true,
    val compactModeType: CompactMode = CompactMode.NEXT_PRAYER
)
