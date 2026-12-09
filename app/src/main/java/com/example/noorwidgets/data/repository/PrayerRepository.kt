package com.example.noorwidgets.data.repository

import com.batoulapps.adhan2.CalculationMethod
import com.batoulapps.adhan2.CalculationParameters
import com.batoulapps.adhan2.Coordinates
import com.batoulapps.adhan2.HighLatitudeRule
import com.batoulapps.adhan2.Madhab
import com.batoulapps.adhan2.PrayerAdjustments
import com.batoulapps.adhan2.PrayerTimes
import com.batoulapps.adhan2.SunnahTimes
import com.batoulapps.adhan2.data.DateComponents
import com.example.noorwidgets.data.model.DhikrPreferences
import com.example.noorwidgets.data.model.PrayerItem
import com.example.noorwidgets.data.model.PrayerType
import com.example.noorwidgets.data.model.PrayerWidgetState
import com.example.noorwidgets.data.model.UserPreferences
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale

class PrayerRepository {

    fun computeWidgetState(
        prefs: UserPreferences,
        showSunrise: Boolean = true,
        dhikrPrefs: DhikrPreferences? = null,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): PrayerWidgetState {
        val nowMillis = now.toEpochMilli()
        val today = now.atZone(zoneId).toLocalDate()
        val tomorrow = today.plusDays(1)

        val coordinates = Coordinates(prefs.latitude, prefs.longitude)
        val params = buildCalculationParameters(prefs)

        val todayPrayers = PrayerTimes(
            coordinates,
            DateComponents(today.year, today.monthValue, today.dayOfMonth),
            params
        )
        val tomorrowPrayers = PrayerTimes(
            coordinates,
            DateComponents(tomorrow.year, tomorrow.monthValue, tomorrow.dayOfMonth),
            params
        )

        val fajrMs = todayPrayers.fajr.toEpochMilliseconds()
        val sunriseMs = todayPrayers.sunrise.toEpochMilliseconds()
        val dhuhrMs = todayPrayers.dhuhr.toEpochMilliseconds()
        val asrMs = todayPrayers.asr.toEpochMilliseconds()
        val maghribMs = todayPrayers.maghrib.toEpochMilliseconds()
        val ishaMs = todayPrayers.isha.toEpochMilliseconds()
        val tomorrowFajrMs = tomorrowPrayers.fajr.toEpochMilliseconds()

        val (currentPrayer, nextPrayer, nextPrayerMs) = resolveCurrentAndNextPrayer(
            nowMs = nowMillis,
            fajrMs = fajrMs,
            sunriseMs = sunriseMs,
            dhuhrMs = dhuhrMs,
            asrMs = asrMs,
            maghribMs = maghribMs,
            ishaMs = ishaMs,
            tomorrowFajrMs = tomorrowFajrMs
        )

        val timeFormatter = DateTimeFormatter.ofPattern(
            if (prefs.use24HourFormat) "HH:mm" else "h:mm a",
            Locale.getDefault()
        )
        fun formatMillis(ms: Long): String =
            Instant.ofEpochMilli(ms).atZone(zoneId).format(timeFormatter)

        val allItems = buildList {
            add(
                PrayerItem(
                    type = PrayerType.FAJR,
                    formattedTime = formatMillis(fajrMs),
                    epochMillis = fajrMs,
                    isCurrent = currentPrayer == PrayerType.FAJR,
                    isNext = nextPrayer == PrayerType.FAJR
                )
            )
            if (showSunrise) {
                add(
                    PrayerItem(
                        type = PrayerType.SUNRISE,
                        formattedTime = formatMillis(sunriseMs),
                        epochMillis = sunriseMs,
                        isCurrent = currentPrayer == PrayerType.SUNRISE,
                        isNext = false
                    )
                )
            }
            add(
                PrayerItem(
                    type = PrayerType.DHUHR,
                    formattedTime = formatMillis(dhuhrMs),
                    epochMillis = dhuhrMs,
                    isCurrent = currentPrayer == PrayerType.DHUHR,
                    isNext = nextPrayer == PrayerType.DHUHR
                )
            )
            add(
                PrayerItem(
                    type = PrayerType.ASR,
                    formattedTime = formatMillis(asrMs),
                    epochMillis = asrMs,
                    isCurrent = currentPrayer == PrayerType.ASR,
                    isNext = nextPrayer == PrayerType.ASR
                )
            )
            add(
                PrayerItem(
                    type = PrayerType.MAGHRIB,
                    formattedTime = formatMillis(maghribMs),
                    epochMillis = maghribMs,
                    isCurrent = currentPrayer == PrayerType.MAGHRIB,
                    isNext = nextPrayer == PrayerType.MAGHRIB
                )
            )
            add(
                PrayerItem(
                    type = PrayerType.ISHA,
                    formattedTime = formatMillis(ishaMs),
                    epochMillis = ishaMs,
                    isCurrent = currentPrayer == PrayerType.ISHA,
                    isNext = nextPrayer == PrayerType.ISHA
                )
            )
        }

        // Hijri calculation with Maghrib rollover and -2..+2 day offset
        val hijriBaseDate = if (prefs.hijriRolloverAtMaghrib && nowMillis >= maghribMs) {
            today.plusDays(1)
        } else {
            today
        }
        val hijriDate = HijrahDate.from(hijriBaseDate)
            .plus(prefs.hijriDayOffset.toLong(), ChronoUnit.DAYS) as HijrahDate

        val hijriDay = hijriDate.get(ChronoField.DAY_OF_MONTH)
        val hijriMonth = hijriDate.get(ChronoField.MONTH_OF_YEAR)
        val hijriYear = hijriDate.get(ChronoField.YEAR_OF_ERA)

        val gregorianFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())
        val gregorianFormatted = today.format(gregorianFormatter)

        val sunnahTimes = SunnahTimes(todayPrayers)
        val middleOfNightFormatted = formatMillis(sunnahTimes.middleOfTheNight.toEpochMilliseconds())
        val lastThirdOfNightFormatted = formatMillis(sunnahTimes.lastThirdOfTheNight.toEpochMilliseconds())
        val sunnahFastingLabel = resolveSunnahFastingLabel(
            dayOfWeek = hijriBaseDate.dayOfWeek.value,
            hijriMonth = hijriMonth,
            hijriDay = hijriDay
        )

        return PrayerWidgetState(
            cityName = prefs.cityName,
            hijriDay = hijriDay,
            hijriMonthNameEn = HIJRI_MONTHS_EN.getOrElse(hijriMonth - 1) { "" },
            hijriMonthNameAr = HIJRI_MONTHS_AR.getOrElse(hijriMonth - 1) { "" },
            hijriYear = hijriYear,
            gregorianFormatted = gregorianFormatted,
            prayers = allItems,
            currentPrayer = currentPrayer,
            nextPrayer = nextPrayer,
            nextPrayerEpochMillis = nextPrayerMs,
            middleOfNightFormatted = middleOfNightFormatted,
            lastThirdOfNightFormatted = lastThirdOfNightFormatted,
            sunnahFastingLabel = sunnahFastingLabel,
            activeDhikrText = dhikrPrefs?.activePhraseText,
            dhikrDailyCount = dhikrPrefs?.dailyCount ?: 0,
            showDhikrOnLargeWidgets = dhikrPrefs?.showOnLargeWidgets ?: false
        )
    }

    fun isInIshaToFajrQuietWindow(
        prefs: UserPreferences,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        val nowMs = now.toEpochMilli()
        val zoned = now.atZone(zoneId)
        val today = zoned.toLocalDate()
        val coordinates = Coordinates(prefs.latitude, prefs.longitude)
        val params = buildCalculationParameters(prefs)
        val todayPrayers = PrayerTimes(
            coordinates,
            DateComponents(today.year, today.monthValue, today.dayOfMonth),
            params
        )
        val fajrMs = todayPrayers.fajr.toEpochMilliseconds()
        val ishaMs = todayPrayers.isha.toEpochMilliseconds()
        // Before today's Fajr OR after today's Isha
        return nowMs < fajrMs || nowMs >= ishaMs
    }

    fun isThursdayMaghribToFridayMaghrib(
        prefs: UserPreferences,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        val zoned = now.atZone(zoneId)
        val dayOfWeek = zoned.dayOfWeek
        val today = zoned.toLocalDate()
        val coordinates = Coordinates(prefs.latitude, prefs.longitude)
        val params = buildCalculationParameters(prefs)
        val todayPrayers = PrayerTimes(
            coordinates,
            DateComponents(today.year, today.monthValue, today.dayOfMonth),
            params
        )
        val maghribMs = todayPrayers.maghrib.toEpochMilliseconds()
        val nowMs = now.toEpochMilli()

        return when (dayOfWeek) {
            java.time.DayOfWeek.THURSDAY -> nowMs >= maghribMs
            java.time.DayOfWeek.FRIDAY -> nowMs < maghribMs
            else -> false
        }
    }

    /**
     * Returns the earliest upcoming transition timestamp (next prayer or next midnight)
     * for scheduling exact AlarmManager widget updates.
     */
    fun computeNextTransitionEpochMillis(
        prefs: UserPreferences,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val state = computeWidgetState(prefs, showSunrise = true, now = now, zoneId = zoneId)
        val nextMidnightMs = now.atZone(zoneId)
            .toLocalDate()
            .plusDays(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        return minOf(state.nextPrayerEpochMillis, nextMidnightMs)
    }

    private fun resolveSunnahFastingLabel(
        dayOfWeek: Int,
        hijriMonth: Int,
        hijriDay: Int
    ): String? {
        return when {
            hijriMonth == 12 && hijriDay == 9 -> "Day of Arafah"
            hijriMonth == 1 && hijriDay == 10 -> "Day of Ashura"
            hijriDay in 13..15 -> "Ayyam al-Bid ($hijriDay)"
            hijriMonth == 9 -> "Ramadan"
            dayOfWeek == 1 -> "Sunnah Fast (Mon)"
            dayOfWeek == 4 -> "Sunnah Fast (Thu)"
            else -> null
        }
    }

    private fun resolveCurrentAndNextPrayer(
        nowMs: Long,
        fajrMs: Long,
        sunriseMs: Long,
        dhuhrMs: Long,
        asrMs: Long,
        maghribMs: Long,
        ishaMs: Long,
        tomorrowFajrMs: Long
    ): Triple<PrayerType, PrayerType, Long> {
        return when {
            nowMs < fajrMs -> Triple(PrayerType.ISHA, PrayerType.FAJR, fajrMs)
            nowMs < sunriseMs -> Triple(PrayerType.FAJR, PrayerType.DHUHR, dhuhrMs)
            nowMs < dhuhrMs -> Triple(PrayerType.SUNRISE, PrayerType.DHUHR, dhuhrMs)
            nowMs < asrMs -> Triple(PrayerType.DHUHR, PrayerType.ASR, asrMs)
            nowMs < maghribMs -> Triple(PrayerType.ASR, PrayerType.MAGHRIB, maghribMs)
            nowMs < ishaMs -> Triple(PrayerType.MAGHRIB, PrayerType.ISHA, ishaMs)
            else -> Triple(PrayerType.ISHA, PrayerType.FAJR, tomorrowFajrMs)
        }
    }

    private fun buildCalculationParameters(prefs: UserPreferences): CalculationParameters {
        val base = when (prefs.calculationMethod) {
            "MUSLIM_WORLD_LEAGUE" -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
            "UMM_AL_QURA" -> CalculationMethod.UMM_AL_QURA.parameters
            "EGYPTIAN" -> CalculationMethod.EGYPTIAN.parameters
            "KARACHI" -> CalculationMethod.KARACHI.parameters
            "NORTH_AMERICA" -> CalculationMethod.NORTH_AMERICA.parameters
            "DUBAI" -> CalculationMethod.DUBAI.parameters
            "QATAR" -> CalculationMethod.QATAR.parameters
            "KUWAIT" -> CalculationMethod.KUWAIT.parameters
            "SINGAPORE" -> CalculationMethod.SINGAPORE.parameters
            "TURKEY" -> CalculationMethod.TURKEY.parameters
            "MOROCCO_HABOUS" -> CalculationMethod.OTHER.parameters.copy(
                fajrAngle = 19.0,
                ishaAngle = 17.0
            )
            else -> CalculationMethod.UMM_AL_QURA.parameters
        }

        val madhab = when (prefs.madhab) {
            "HANAFI" -> Madhab.HANAFI
            else -> Madhab.SHAFI
        }

        val highLatitudeRule = when (prefs.highLatitudeRule) {
            "SEVENTH_OF_THE_NIGHT" -> HighLatitudeRule.SEVENTH_OF_THE_NIGHT
            "TWILIGHT_ANGLE" -> HighLatitudeRule.TWILIGHT_ANGLE
            else -> HighLatitudeRule.MIDDLE_OF_THE_NIGHT
        }

        val adjustments = PrayerAdjustments(
            fajr = prefs.fajrAdjustmentMin,
            sunrise = prefs.sunriseAdjustmentMin,
            dhuhr = prefs.dhuhrAdjustmentMin,
            asr = prefs.asrAdjustmentMin,
            maghrib = prefs.maghribAdjustmentMin,
            isha = prefs.ishaAdjustmentMin
        )

        return base.copy(
            madhab = madhab,
            highLatitudeRule = highLatitudeRule,
            prayerAdjustments = adjustments
        )
    }

    companion object {
        val HIJRI_MONTHS_EN = listOf(
            "Muharram",
            "Safar",
            "Rabi' al-Awwal",
            "Rabi' al-Thani",
            "Jumada al-Ula",
            "Jumada al-Thani",
            "Rajab",
            "Sha'ban",
            "Ramadan",
            "Shawwal",
            "Dhu al-Qi'dah",
            "Dhu al-Hijjah"
        )

        val HIJRI_MONTHS_AR = listOf(
            "محرم",
            "صفر",
            "ربيع الأول",
            "ربيع الثاني",
            "جمادى الأولى",
            "جمادى الآخرة",
            "رجب",
            "شعبان",
            "رمضان",
            "شوال",
            "ذو القعدة",
            "ذو الحجة"
        )
    }
}
