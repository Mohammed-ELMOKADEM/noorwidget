package com.example.noorwidgets.data.model

enum class PrayerType(val displayName: String, val shortName: String) {
    FAJR("Fajr", "Fajr"),
    SUNRISE("Sunrise", "Sun"),
    DHUHR("Dhuhr", "Dhuhr"),
    ASR("Asr", "Asr"),
    MAGHRIB("Maghrib", "Magh"),
    ISHA("Isha", "Isha")
}

data class PrayerItem(
    val type: PrayerType,
    val formattedTime: String,
    val epochMillis: Long,
    val isCurrent: Boolean,
    val isNext: Boolean
)

data class PrayerWidgetState(
    val cityName: String,
    val hijriDay: Int,
    val hijriMonthNameEn: String,
    val hijriMonthNameAr: String,
    val hijriYear: Int,
    val gregorianFormatted: String,
    val prayers: List<PrayerItem>,
    val currentPrayer: PrayerType,
    val nextPrayer: PrayerType,
    val nextPrayerEpochMillis: Long,
    val middleOfNightFormatted: String,
    val lastThirdOfNightFormatted: String,
    val sunnahFastingLabel: String? = null,
    val activeDhikrText: String? = null,
    val dhikrDailyCount: Int = 0,
    val showDhikrOnLargeWidgets: Boolean = true
)
