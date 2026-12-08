package com.picmorrow.feature.phototasks.domain.reading

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class FindDeadlineUseCaseTest {
    private val find = FindDeadlineUseCase()

    // Tuesday 8 Dec 2026, 10:00 UTC.
    private val now = Instant.parse("2026-12-08T10:00:00Z")
    private val zone = TimeZone.UTC

    @Test
    fun parkingTicketExpiryTimeIsToday() {
        val deadline = find(reading("PAY & DISPLAY", "Valid until 14:30"), now, zone)

        assertEquals(LocalDate(2026, 12, 8), deadline?.date)
        assertEquals(LocalTime(14, 30), deadline?.time)
        assertEquals("Valid until 14:30", deadline?.sourceText)
    }

    @Test
    fun twelveHourTimeIsRead() {
        val deadline = find(reading("Expires 2:45 PM"), now, zone)

        assertEquals(LocalTime(14, 45), deadline?.time)
    }

    @Test
    fun entryTimeOnATicketIsIgnored() {
        val deadline = find(reading("Entry 09:15", "Exit by 11:15"), now, zone)

        assertEquals(LocalTime(11, 15), deadline?.time)
    }

    @Test
    fun bareTimeWithoutADeadlineWordIsIgnored() {
        assertNull(find(reading("Thank you", "18:05"), now, zone))
    }

    @Test
    fun collectByDateWithMonthName() {
        val deadline = find(reading("PARCEL WAITING", "Collect by 12 Dec"), now, zone)

        assertEquals(LocalDate(2026, 12, 12), deadline?.date)
        assertNull(deadline?.time)
    }

    @Test
    fun monthNameFirstWithOrdinal() {
        val deadline = find(reading("Return by Dec 15th"), now, zone)

        assertEquals(LocalDate(2026, 12, 15), deadline?.date)
    }

    @Test
    fun dateWithoutYearThatHasPassedMeansNextYear() {
        val deadline = find(reading("Due 5 Jan"), now, zone)

        assertEquals(LocalDate(2027, 1, 5), deadline?.date)
    }

    @Test
    fun numericDateIsDayFirst() {
        val deadline = find(reading("Due date: 05/01/2027"), now, zone)

        assertEquals(LocalDate(2027, 1, 5), deadline?.date)
    }

    @Test
    fun numericDateIsMonthFirstWhenTheSecondNumberCannotBeAMonth() {
        val deadline = find(reading("Pay by 12/20/2026"), now, zone)

        assertEquals(LocalDate(2026, 12, 20), deadline?.date)
    }

    @Test
    fun manufacturingDateIsIgnoredAndExpiryWins() {
        val deadline = find(reading("MFG 01/11/2026", "Best before 20/12/2026"), now, zone)

        assertEquals(LocalDate(2026, 12, 20), deadline?.date)
    }

    @Test
    fun pastDatesAreIgnored() {
        assertNull(find(reading("Due 01/12/2026"), now, zone))
    }

    @Test
    fun datesMoreThanAYearAwayAreIgnored() {
        assertNull(find(reading("Valid until 01/01/2030"), now, zone))
    }

    @Test
    fun deadlineWordBeatsAnEarlierPlainDate() {
        val deadline = find(reading("Sale 10 Dec", "Collect by 14 Dec"), now, zone)

        assertEquals(LocalDate(2026, 12, 14), deadline?.date)
    }

    @Test
    fun dateAndTimeOnTheSameLineAreCombined() {
        val deadline = find(reading("Pick up before 9 Dec 6 pm"), now, zone)

        assertEquals(LocalDate(2026, 12, 9), deadline?.date)
        assertEquals(LocalTime(18, 0), deadline?.time)
    }

    @Test
    fun pricesAreNotTimes() {
        assertNull(find(reading("Oat milk", "Rs 120.50"), now, zone))
    }

    @Test
    fun isoDateIsRead() {
        assertEquals(LocalDate(2026, 12, 20), find(reading("Due 2026-12-20"), now, zone)?.date)
    }

    @Test
    fun twoDigitYearIsThisCentury() {
        assertEquals(LocalDate(2026, 12, 20), find(reading("Valid until 20-12-26"), now, zone)?.date)
    }

    @Test
    fun fullMonthNameWithYear() {
        assertEquals(LocalDate(2026, 12, 24), find(reading("Return by 24 December 2026"), now, zone)?.date)
    }

    @Test
    fun monthNameFirstWithYear() {
        assertEquals(LocalDate(2026, 12, 24), find(reading("Pay by December 24, 2026"), now, zone)?.date)
    }

    @Test
    fun impossibleDatesAreIgnored() {
        assertNull(find(reading("Due 31/02/2027"), now, zone))
        assertNull(find(reading("Due 31 Feb"), now, zone))
        assertNull(find(reading("Due 2027-13-01"), now, zone))
    }

    @Test
    fun twelveHourTimeWithDotsAndNoDate() {
        val deadline = find(reading("Expires 10.30 a.m."), now, zone)

        assertEquals(LocalDate(2026, 12, 8), deadline?.date)
        assertEquals(LocalTime(10, 30), deadline?.time)
    }

    @Test
    fun earliestPlainDateWinsWhenNoneHasADeadlineWord() {
        val deadline = find(reading("Sale 20 Dec", "Event 15 Dec"), now, zone)

        assertEquals(LocalDate(2026, 12, 15), deadline?.date)
    }

    @Test
    fun timeThatHasPassedTodayIsIgnored() {
        assertNull(find(reading("Expires 09:30"), now, zone))
    }

    private fun reading(vararg lines: String) = PhotoReading(
        imageAspectRatio = 1f,
        lines = lines.mapIndexed { index, text ->
            ReadTextLine(text = text, left = 0f, top = index * 0.1f, right = 1f, bottom = index * 0.1f + 0.05f)
        },
    )
}
