package com.example.noorwidgets.data.repository

import com.example.noorwidgets.data.model.PrayerType
import com.example.noorwidgets.data.model.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class PrayerRepositoryTest {

    private val repository = PrayerRepository()

    @Test
    fun `computes Morocco Habous prayer times and post-Isha rollover to tomorrow Fajr`() {
        val zone = ZoneId.of("Africa/Casablanca")
        val prefs = UserPreferences(
            latitude = 33.5731,
            longitude = -7.5898,
            cityName = "Casablanca",
            countryCode = "MA",
            calculationMethod = "MOROCCO_HABOUS",
            madhab = "SHAFI"
        )

        val lateNight = LocalDateTime.of(2026, 5, 10, 23, 30)
            .atZone(zone)
            .toInstant()

        val state = repository.computeWidgetState(prefs, showSunrise = true, now = lateNight, zoneId = zone)

        assertEquals(PrayerType.ISHA, state.currentPrayer)
        assertEquals(PrayerType.FAJR, state.nextPrayer)
        assertTrue(state.nextPrayerEpochMillis > lateNight.toEpochMilli())
        assertEquals(6, state.prayers.size)
    }

    @Test
    fun `hijri date increments at Maghrib when rollover enabled and respects offset`() {
        val zone = ZoneId.of("Asia/Riyadh")
        val prefsBeforeMaghrib = UserPreferences(
            hijriRolloverAtMaghrib = true,
            hijriDayOffset = 0
        )

        val midday = LocalDateTime.of(2026, 5, 10, 12, 0).atZone(zone).toInstant()
        val night = LocalDateTime.of(2026, 5, 10, 20, 0).atZone(zone).toInstant()

        val stateMidday = repository.computeWidgetState(prefsBeforeMaghrib, now = midday, zoneId = zone)
        val stateNight = repository.computeWidgetState(prefsBeforeMaghrib, now = night, zoneId = zone)

        assertTrue(stateNight.hijriDay != stateMidday.hijriDay || stateNight.hijriMonthNameEn != stateMidday.hijriMonthNameEn)

        val offsetState = repository.computeWidgetState(
            prefsBeforeMaghrib.copy(hijriDayOffset = 1),
            now = midday,
            zoneId = zone
        )
        assertTrue(offsetState.hijriDay != stateMidday.hijriDay || offsetState.hijriMonthNameEn != stateMidday.hijriMonthNameEn)
    }

    @Test
    fun `next transition timestamp is always strictly in the future`() {
        val now = Instant.parse("2026-05-10T10:00:00Z")
        val prefs = UserPreferences()
        val next = repository.computeNextTransitionEpochMillis(prefs, now = now, zoneId = ZoneId.of("UTC"))
        assertTrue(next > now.toEpochMilli())
    }
}
