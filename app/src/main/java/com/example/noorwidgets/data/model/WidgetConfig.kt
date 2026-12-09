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

enum class BackgroundType {
    MATERIAL_YOU,
    SOLID_COLOR,
    GRADIENT,
    CUSTOM_IMAGE
}

enum class TextColorMode {
    AUTO_CONTRAST,
    PURE_WHITE,
    PURE_BLACK,
    GOLD_ACCENT
}

data class WidgetConfig(
    val appWidgetId: Int,
    val themeMode: WidgetThemeMode = WidgetThemeMode.MATERIAL_YOU,
    val backgroundType: BackgroundType = BackgroundType.MATERIAL_YOU,
    val customImagePath: String? = null,
    val imageScrimOpacity: Float = 0.45f,
    val textColorMode: TextColorMode = TextColorMode.AUTO_CONTRAST,
    val borderStrokeWidthDp: Int = 0,
    val backgroundOpacity: Float = 0.85f,
    val cornerRadiusDp: Int = 20,
    val showSunrise: Boolean = true,
    val showGregorianDate: Boolean = true,
    val showCityName: Boolean = true,
    val compactModeType: CompactMode = CompactMode.NEXT_PRAYER
)
