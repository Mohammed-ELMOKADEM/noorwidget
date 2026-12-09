package com.example.noorwidgets.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.noorwidgets.data.model.CompactMode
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
    }

    private fun widgetThemeKey(id: Int) = stringPreferencesKey("widget_${id}_theme")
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
            prefs.remove(widgetOpacityKey(appWidgetId))
            prefs.remove(widgetCornerRadiusKey(appWidgetId))
            prefs.remove(widgetShowSunriseKey(appWidgetId))
            prefs.remove(widgetShowGregorianKey(appWidgetId))
            prefs.remove(widgetShowCityKey(appWidgetId))
            prefs.remove(widgetCompactModeKey(appWidgetId))
        }
    }

    private fun readWidgetConfig(prefs: Preferences, appWidgetId: Int): WidgetConfig {
        val themeName = prefs[widgetThemeKey(appWidgetId)] ?: WidgetThemeMode.MATERIAL_YOU.name
        val compactName = prefs[widgetCompactModeKey(appWidgetId)] ?: CompactMode.NEXT_PRAYER.name
        return WidgetConfig(
            appWidgetId = appWidgetId,
            themeMode = runCatching { WidgetThemeMode.valueOf(themeName) }
                .getOrDefault(WidgetThemeMode.MATERIAL_YOU),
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
