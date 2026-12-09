package com.example.noorwidgets.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.noorwidgets.data.model.BackgroundType
import com.example.noorwidgets.data.model.CompactMode
import com.example.noorwidgets.data.model.DhikrAlertStyle
import com.example.noorwidgets.data.model.DhikrCategory
import com.example.noorwidgets.data.model.DhikrPreferences
import com.example.noorwidgets.data.model.QuietHoursMode
import com.example.noorwidgets.data.model.TextColorMode
import com.example.noorwidgets.data.model.UserPreferences
import com.example.noorwidgets.data.model.WidgetConfig
import com.example.noorwidgets.data.model.WidgetThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "noor_widgets_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_CODE = stringPreferencesKey("country_code")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val MADHAB = stringPreferencesKey("madhab")
        val HIGH_LATITUDE_RULE = stringPreferencesKey("high_latitude_rule")
        val FAJR_ADJ = intPreferencesKey("fajr_adjustment_min")
        val SUNRISE_ADJ = intPreferencesKey("sunrise_adjustment_min")
        val DHUHR_ADJ = intPreferencesKey("dhuhr_adjustment_min")
        val ASR_ADJ = intPreferencesKey("asr_adjustment_min")
        val MAGHRIB_ADJ = intPreferencesKey("maghrib_adjustment_min")
        val ISHA_ADJ = intPreferencesKey("isha_adjustment_min")
        val HIJRI_DAY_OFFSET = intPreferencesKey("hijri_day_offset")
        val HIJRI_ROLLOVER_MAGHRIB = booleanPreferencesKey("hijri_rollover_at_maghrib")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour_format")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val QADA_FAJR = intPreferencesKey("qada_fajr")
        val QADA_DHUHR = intPreferencesKey("qada_dhuhr")
        val QADA_ASR = intPreferencesKey("qada_asr")
        val QADA_MAGHRIB = intPreferencesKey("qada_maghrib")
        val QADA_ISHA = intPreferencesKey("qada_isha")

        // Dhikr & Salawat Reminder keys
        val DHIKR_ENABLED = booleanPreferencesKey("dhikr_enabled")
        val DHIKR_INTERVAL_MIN = intPreferencesKey("dhikr_interval_min")
        val DHIKR_CATEGORIES = stringSetPreferencesKey("dhikr_categories")
        val DHIKR_FRIDAY_BOOST = booleanPreferencesKey("dhikr_friday_boost")
        val DHIKR_QUIET_ENABLED = booleanPreferencesKey("dhikr_quiet_enabled")
        val DHIKR_QUIET_MODE = stringPreferencesKey("dhikr_quiet_mode")
        val DHIKR_QUIET_START = intPreferencesKey("dhikr_quiet_start")
        val DHIKR_QUIET_END = intPreferencesKey("dhikr_quiet_end")
        val DHIKR_ALERT_STYLE = stringPreferencesKey("dhikr_alert_style")
        val DHIKR_SHOW_ON_WIDGETS = booleanPreferencesKey("dhikr_show_on_widgets")
        val DHIKR_DAILY_COUNT = intPreferencesKey("dhikr_daily_count")
        val DHIKR_LAST_RESET_DAY = longPreferencesKey("dhikr_last_reset_day")
        val DHIKR_ACTIVE_PHRASE = stringPreferencesKey("dhikr_active_phrase")
    }

    private fun widgetThemeKey(id: Int) = stringPreferencesKey("widget_${id}_theme")
    private fun widgetBgTypeKey(id: Int) = stringPreferencesKey("widget_${id}_bg_type")
    private fun widgetCustomImageKey(id: Int) = stringPreferencesKey("widget_${id}_custom_image")
    private fun widgetScrimOpacityKey(id: Int) = floatPreferencesKey("widget_${id}_scrim_opacity")
    private fun widgetTextColorModeKey(id: Int) = stringPreferencesKey("widget_${id}_text_color_mode")
    private fun widgetBorderWidthKey(id: Int) = intPreferencesKey("widget_${id}_border_width")
    private fun widgetOpacityKey(id: Int) = floatPreferencesKey("widget_${id}_opacity")
    private fun widgetCornerRadiusKey(id: Int) = intPreferencesKey("widget_${id}_corner_radius")
    private fun widgetShowSunriseKey(id: Int) = booleanPreferencesKey("widget_${id}_show_sunrise")
    private fun widgetShowGregorianKey(id: Int) = booleanPreferencesKey("widget_${id}_show_gregorian")
    private fun widgetShowCityKey(id: Int) = booleanPreferencesKey("widget_${id}_show_city")
    private fun widgetCompactModeKey(id: Int) = stringPreferencesKey("widget_${id}_compact_mode")

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            cityName = prefs[Keys.CITY_NAME] ?: "Makkah",
            countryCode = prefs[Keys.COUNTRY_CODE] ?: "SA",
            calculationMethod = prefs[Keys.CALCULATION_METHOD] ?: "UMM_AL_QURA",
            madhab = prefs[Keys.MADHAB] ?: "SHAFI",
            highLatitudeRule = prefs[Keys.HIGH_LATITUDE_RULE] ?: "MIDDLE_OF_THE_NIGHT",
            fajrAdjustmentMin = prefs[Keys.FAJR_ADJ] ?: 0,
            sunriseAdjustmentMin = prefs[Keys.SUNRISE_ADJ] ?: 0,
            dhuhrAdjustmentMin = prefs[Keys.DHUHR_ADJ] ?: 0,
            asrAdjustmentMin = prefs[Keys.ASR_ADJ] ?: 0,
            maghribAdjustmentMin = prefs[Keys.MAGHRIB_ADJ] ?: 0,
            ishaAdjustmentMin = prefs[Keys.ISHA_ADJ] ?: 0,
            hijriDayOffset = (prefs[Keys.HIJRI_DAY_OFFSET] ?: 0).coerceIn(-2, 2),
            hijriRolloverAtMaghrib = prefs[Keys.HIJRI_ROLLOVER_MAGHRIB] ?: true,
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: true
        )
    }

    suspend fun getUserPreferences(): UserPreferences = userPreferencesFlow.first()

    suspend fun updateLocation(
        latitude: Double,
        longitude: Double,
        cityName: String,
        countryCode: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
            prefs[Keys.CITY_NAME] = cityName
            prefs[Keys.COUNTRY_CODE] = countryCode
        }
    }

    suspend fun updateCalculationSettings(
        calculationMethod: String,
        madhab: String,
        highLatitudeRule: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CALCULATION_METHOD] = calculationMethod
            prefs[Keys.MADHAB] = madhab
            prefs[Keys.HIGH_LATITUDE_RULE] = highLatitudeRule
        }
    }

    suspend fun updatePrayerAdjustments(
        fajr: Int,
        sunrise: Int,
        dhuhr: Int,
        asr: Int,
        maghrib: Int,
        isha: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FAJR_ADJ] = fajr.coerceIn(-30, 30)
            prefs[Keys.SUNRISE_ADJ] = sunrise.coerceIn(-30, 30)
            prefs[Keys.DHUHR_ADJ] = dhuhr.coerceIn(-30, 30)
            prefs[Keys.ASR_ADJ] = asr.coerceIn(-30, 30)
            prefs[Keys.MAGHRIB_ADJ] = maghrib.coerceIn(-30, 30)
            prefs[Keys.ISHA_ADJ] = isha.coerceIn(-30, 30)
        }
    }

    suspend fun updateHijriSettings(
        hijriDayOffset: Int,
        hijriRolloverAtMaghrib: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HIJRI_DAY_OFFSET] = hijriDayOffset.coerceIn(-2, 2)
            prefs[Keys.HIJRI_ROLLOVER_MAGHRIB] = hijriRolloverAtMaghrib
        }
    }

    suspend fun updateTimeFormat(use24HourFormat: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_24_HOUR] = use24HourFormat
        }
    }

    fun widgetConfigFlow(appWidgetId: Int): Flow<WidgetConfig> =
        context.dataStore.data.map { prefs ->
            readWidgetConfig(prefs, appWidgetId)
        }

    suspend fun getWidgetConfig(appWidgetId: Int): WidgetConfig =
        widgetConfigFlow(appWidgetId).first()

    suspend fun saveWidgetConfig(config: WidgetConfig) {
        val id = config.appWidgetId
        context.dataStore.edit { prefs ->
            prefs[widgetThemeKey(id)] = config.themeMode.name
            prefs[widgetBgTypeKey(id)] = config.backgroundType.name
            if (config.customImagePath != null) {
                prefs[widgetCustomImageKey(id)] = config.customImagePath
            } else {
                prefs.remove(widgetCustomImageKey(id))
            }
            prefs[widgetScrimOpacityKey(id)] = config.imageScrimOpacity.coerceIn(0f, 0.85f)
            prefs[widgetTextColorModeKey(id)] = config.textColorMode.name
            prefs[widgetBorderWidthKey(id)] = config.borderStrokeWidthDp.coerceIn(0, 2)
            prefs[widgetOpacityKey(id)] = config.backgroundOpacity.coerceIn(0f, 1f)
            prefs[widgetCornerRadiusKey(id)] = config.cornerRadiusDp.coerceIn(0, 32)
            prefs[widgetShowSunriseKey(id)] = config.showSunrise
            prefs[widgetShowGregorianKey(id)] = config.showGregorianDate
            prefs[widgetShowCityKey(id)] = config.showCityName
            prefs[widgetCompactModeKey(id)] = config.compactModeType.name
        }
    }

    suspend fun deleteWidgetConfig(appWidgetId: Int) {
        context.dataStore.edit { prefs ->
            prefs.remove(widgetThemeKey(appWidgetId))
            prefs.remove(widgetBgTypeKey(appWidgetId))
            prefs.remove(widgetCustomImageKey(appWidgetId))
            prefs.remove(widgetScrimOpacityKey(appWidgetId))
            prefs.remove(widgetTextColorModeKey(appWidgetId))
            prefs.remove(widgetBorderWidthKey(appWidgetId))
            prefs.remove(widgetOpacityKey(appWidgetId))
            prefs.remove(widgetCornerRadiusKey(appWidgetId))
            prefs.remove(widgetShowSunriseKey(appWidgetId))
            prefs.remove(widgetShowGregorianKey(appWidgetId))
            prefs.remove(widgetShowCityKey(appWidgetId))
            prefs.remove(widgetCompactModeKey(appWidgetId))
        }
    }

    val tasbihCountFlow: Flow<Int> = context.dataStore.data.map { it[Keys.TASBIH_COUNT] ?: 0 }

    suspend fun setTasbihCount(count: Int) {
        context.dataStore.edit { it[Keys.TASBIH_COUNT] = count.coerceAtLeast(0) }
    }

    val qadaCountsFlow: Flow<Map<String, Int>> = context.dataStore.data.map { prefs ->
        mapOf(
            "Fajr" to (prefs[Keys.QADA_FAJR] ?: 0),
            "Dhuhr" to (prefs[Keys.QADA_DHUHR] ?: 0),
            "Asr" to (prefs[Keys.QADA_ASR] ?: 0),
            "Maghrib" to (prefs[Keys.QADA_MAGHRIB] ?: 0),
            "Isha" to (prefs[Keys.QADA_ISHA] ?: 0)
        )
    }

    suspend fun updateQadaCount(prayer: String, delta: Int) {
        val key = when (prayer) {
            "Fajr" -> Keys.QADA_FAJR
            "Dhuhr" -> Keys.QADA_DHUHR
            "Asr" -> Keys.QADA_ASR
            "Maghrib" -> Keys.QADA_MAGHRIB
            "Isha" -> Keys.QADA_ISHA
            else -> return
        }
        context.dataStore.edit { prefs ->
            prefs[key] = ((prefs[key] ?: 0) + delta).coerceAtLeast(0)
        }
    }

    val dhikrPreferencesFlow: Flow<DhikrPreferences> = context.dataStore.data.map { prefs ->
        val rawCats = prefs[Keys.DHIKR_CATEGORIES]
        val categories = if (rawCats != null) {
            rawCats.mapNotNull { name -> runCatching { DhikrCategory.valueOf(name) }.getOrNull() }.toSet()
        } else {
            DhikrPreferences().enabledCategories
        }
        val quietMode = runCatching {
            QuietHoursMode.valueOf(prefs[Keys.DHIKR_QUIET_MODE] ?: QuietHoursMode.ISHA_TO_FAJR.name)
        }.getOrDefault(QuietHoursMode.ISHA_TO_FAJR)
        val alertStyle = runCatching {
            DhikrAlertStyle.valueOf(prefs[Keys.DHIKR_ALERT_STYLE] ?: DhikrAlertStyle.GENTLE_CHIME.name)
        }.getOrDefault(DhikrAlertStyle.GENTLE_CHIME)

        val todayEpochDay = java.time.LocalDate.now().toEpochDay()
        val lastReset = prefs[Keys.DHIKR_LAST_RESET_DAY] ?: 0L
        val dailyCount = if (lastReset == todayEpochDay) (prefs[Keys.DHIKR_DAILY_COUNT] ?: 0) else 0

        DhikrPreferences(
            enabled = prefs[Keys.DHIKR_ENABLED] ?: false,
            intervalMinutes = prefs[Keys.DHIKR_INTERVAL_MIN] ?: 30,
            enabledCategories = categories,
            fridaySalawatBoost = prefs[Keys.DHIKR_FRIDAY_BOOST] ?: true,
            quietHoursEnabled = prefs[Keys.DHIKR_QUIET_ENABLED] ?: true,
            quietMode = quietMode,
            customQuietStartMinutes = prefs[Keys.DHIKR_QUIET_START] ?: (22 * 60 + 30),
            customQuietEndMinutes = prefs[Keys.DHIKR_QUIET_END] ?: (6 * 60 + 30),
            alertStyle = alertStyle,
            showOnLargeWidgets = prefs[Keys.DHIKR_SHOW_ON_WIDGETS] ?: true,
            dailyCount = dailyCount,
            lastCountResetEpochDay = lastReset,
            activePhraseText = prefs[Keys.DHIKR_ACTIVE_PHRASE]
        )
    }

    suspend fun getDhikrPreferences(): DhikrPreferences = dhikrPreferencesFlow.first()

    suspend fun saveDhikrPreferences(dhikr: DhikrPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DHIKR_ENABLED] = dhikr.enabled
            prefs[Keys.DHIKR_INTERVAL_MIN] = dhikr.intervalMinutes.coerceAtLeast(15)
            prefs[Keys.DHIKR_CATEGORIES] = dhikr.enabledCategories.map { it.name }.toSet()
            prefs[Keys.DHIKR_FRIDAY_BOOST] = dhikr.fridaySalawatBoost
            prefs[Keys.DHIKR_QUIET_ENABLED] = dhikr.quietHoursEnabled
            prefs[Keys.DHIKR_QUIET_MODE] = dhikr.quietMode.name
            prefs[Keys.DHIKR_QUIET_START] = dhikr.customQuietStartMinutes
            prefs[Keys.DHIKR_QUIET_END] = dhikr.customQuietEndMinutes
            prefs[Keys.DHIKR_ALERT_STYLE] = dhikr.alertStyle.name
            prefs[Keys.DHIKR_SHOW_ON_WIDGETS] = dhikr.showOnLargeWidgets
        }
    }

    suspend fun saveActiveDhikrPhrase(text: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DHIKR_ACTIVE_PHRASE] = text
        }
    }

    suspend fun incrementDailyDhikrCount(): Int {
        val todayEpochDay = java.time.LocalDate.now().toEpochDay()
        var updated = 1
        context.dataStore.edit { prefs ->
            val lastReset = prefs[Keys.DHIKR_LAST_RESET_DAY] ?: 0L
            val current = if (lastReset == todayEpochDay) (prefs[Keys.DHIKR_DAILY_COUNT] ?: 0) else 0
            updated = current + 1
            prefs[Keys.DHIKR_DAILY_COUNT] = updated
            prefs[Keys.DHIKR_LAST_RESET_DAY] = todayEpochDay
        }
        return updated
    }

    private fun readWidgetConfig(prefs: Preferences, appWidgetId: Int): WidgetConfig {
        val themeName = prefs[widgetThemeKey(appWidgetId)] ?: WidgetThemeMode.MATERIAL_YOU.name
        val bgTypeName = prefs[widgetBgTypeKey(appWidgetId)] ?: BackgroundType.MATERIAL_YOU.name
        val textModeName = prefs[widgetTextColorModeKey(appWidgetId)] ?: TextColorMode.AUTO_CONTRAST.name
        val compactName = prefs[widgetCompactModeKey(appWidgetId)] ?: CompactMode.NEXT_PRAYER.name
        return WidgetConfig(
            appWidgetId = appWidgetId,
            themeMode = runCatching { WidgetThemeMode.valueOf(themeName) }
                .getOrDefault(WidgetThemeMode.MATERIAL_YOU),
            backgroundType = runCatching { BackgroundType.valueOf(bgTypeName) }
                .getOrDefault(BackgroundType.MATERIAL_YOU),
            customImagePath = prefs[widgetCustomImageKey(appWidgetId)],
            imageScrimOpacity = prefs[widgetScrimOpacityKey(appWidgetId)] ?: 0.45f,
            textColorMode = runCatching { TextColorMode.valueOf(textModeName) }
                .getOrDefault(TextColorMode.AUTO_CONTRAST),
            borderStrokeWidthDp = prefs[widgetBorderWidthKey(appWidgetId)] ?: 0,
            backgroundOpacity = prefs[widgetOpacityKey(appWidgetId)] ?: 0.85f,
            cornerRadiusDp = prefs[widgetCornerRadiusKey(appWidgetId)] ?: 20,
            showSunrise = prefs[widgetShowSunriseKey(appWidgetId)] ?: true,
            showGregorianDate = prefs[widgetShowGregorianKey(appWidgetId)] ?: true,
            showCityName = prefs[widgetShowCityKey(appWidgetId)] ?: true,
            compactModeType = runCatching { CompactMode.valueOf(compactName) }
                .getOrDefault(CompactMode.NEXT_PRAYER)
        )
    }
}
