package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

@OptIn(ExperimentalTime::class)
class PhotoDeadlineTest {
    private val now = Instant.parse("2026-12-08T10:00:00Z")
    private val zone = TimeZone.UTC

    @Test
    fun parkingRemindsFifteenMinutesBeforeExpiry() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 8), LocalTime(14, 30), "Valid until 14:30")

        assertEquals(millis("2026-12-08T14:15:00Z"), deadline.reminderAtMillis(TaskCategory.Parking, now, zone))
    }

    @Test
    fun otherCategoriesRemindAnHourBeforeATime() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 9), LocalTime(18, 0), "Pick up before 6 pm")

        assertEquals(millis("2026-12-09T17:00:00Z"), deadline.reminderAtMillis(TaskCategory.Collect, now, zone))
    }

    @Test
    fun shortlyBeforeTheDeadlineItFallsBackToFiveMinutesBefore() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 8), LocalTime(10, 10), "Expires 10:10")

        assertEquals(millis("2026-12-08T10:05:00Z"), deadline.reminderAtMillis(TaskCategory.Parking, now, zone))
    }

    @Test
    fun noReminderWhenTheDeadlineIsAboutToPass() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 8), LocalTime(10, 3), "Expires 10:03")

        assertNull(deadline.reminderAtMillis(TaskCategory.Parking, now, zone))
    }

    @Test
    fun dayOnlyDeadlineRemindsThatMorning() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 12), null, "Collect by 12 Dec")

        assertEquals(millis("2026-12-12T09:00:00Z"), deadline.reminderAtMillis(TaskCategory.Collect, now, zone))
    }

    @Test
    fun buyDeadlineRemindsTheEveningBefore() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 12), null, "Offer ends 12 Dec")

        assertEquals(millis("2026-12-11T19:00:00Z"), deadline.reminderAtMillis(TaskCategory.Buy, now, zone))
    }

    @Test
    fun deadlineTodayAfterTheMorningRemindsThatEvening() {
        val deadline = PhotoDeadline(LocalDate(2026, 12, 8), null, "Collect by 8 Dec")

        assertEquals(millis("2026-12-08T19:00:00Z"), deadline.reminderAtMillis(TaskCategory.Collect, now, zone))
    }

    private fun millis(iso: String) = Instant.parse(iso).toEpochMilliseconds()
}
