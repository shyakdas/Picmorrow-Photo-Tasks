package com.picmorrow.feature.phototasks

import com.picmorrow.feature.phototasks.presentation.model.ReminderPreset
import com.picmorrow.feature.phototasks.presentation.model.reminderTime
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class ReminderPresetTest {
    private val zone = TimeZone.UTC

    @Test
    fun oneHourIsRelativeToSelectionTime() {
        val now = at(2026, 9, 18, 9, 41, 32)

        assertEquals(at(2026, 9, 18, 10, 41, 32), reminderTime(now, zone, ReminderPreset.InOneHour))
    }

    @Test
    fun eveningRollsToTomorrowWhenAlreadyPast() {
        val now = at(2026, 9, 18, 20, 0)

        assertEquals(at(2026, 9, 19, 19, 0), reminderTime(now, zone, ReminderPreset.ThisEvening))
    }

    @Test
    fun tomorrowMorningUsesNineAm() {
        val now = at(2026, 9, 18, 9, 41)

        assertEquals(at(2026, 9, 19, 9, 0), reminderTime(now, zone, ReminderPreset.TomorrowMorning))
    }

    @Suppress("LongParameterList")
    private fun at(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int = 0,
    ): Instant = LocalDateTime(year, month, day, hour, minute, second).toInstant(zone)
}
