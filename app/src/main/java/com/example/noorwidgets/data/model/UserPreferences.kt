package com.example.noorwidgets.data.model

data class UserPreferences(
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val cityName: String = "Makkah",
    val countryCode: String = "SA",
    val calculationMethod: String = "UMM_AL_QURA", // Plus custom preset support (e.g., MOROCCO_HABOUS)
    val madhab: String = "SHAFI",                   // SHAFI or HANAFI
    val highLatitudeRule: String = "MIDDLE_OF_THE_NIGHT",
    val fajrAdjustmentMin: Int = 0,
    val sunriseAdjustmentMin: Int = 0,
    val dhuhrAdjustmentMin: Int = 0,
    val asrAdjustmentMin: Int = 0,
    val maghribAdjustmentMin: Int = 0,
    val ishaAdjustmentMin: Int = 0,
    val hijriDayOffset: Int = 0,                    // Range: -2 to +2 days
    val hijriRolloverAtMaghrib: Boolean = true,     // True = Hijri date increments at Maghrib
    val use24HourFormat: Boolean = true
)
