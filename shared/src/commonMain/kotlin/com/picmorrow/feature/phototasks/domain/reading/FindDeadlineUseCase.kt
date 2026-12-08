package com.picmorrow.feature.phototasks.domain.reading

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Finds the deadline in the text read from a photo: "Expires 14:30", "Collect by 8 Dec",
 * "Due 15/12/2026". Runs entirely on the device, with no model, so it works on every phone.
 *
 * Only future deadlines within a year count. A line that names a past or unrelated date (made on,
 * packed on, invoice date) is ignored. A bare time counts only next to a deadline word, so the
 * time printed on a receipt is not mistaken for one. When several dates qualify, one next to a
 * deadline word wins, then the earliest.
 */
class FindDeadlineUseCase {
    @OptIn(ExperimentalTime::class)
    operator fun invoke(reading: PhotoReading, now: Instant, timeZone: TimeZone): PhotoDeadline? {
        val today = now.toLocalDateTime(timeZone).date
        return reading.lines
            .asSequence()
            .map { it.text.replace(Whitespace, " ").trim() }
            .filter { it.isNotEmpty() && !IgnoredDatePattern.containsMatchIn(it) }
            .mapNotNull { line -> candidateFrom(line, today) }
            .filter { candidate ->
                val at = LocalDateTime(candidate.deadline.date, candidate.deadline.time ?: EndOfDay)
                at.toInstant(timeZone) > now && candidate.deadline.date <= today.plus(1, DateTimeUnit.YEAR)
            }
            .sortedWith(compareByDescending<Candidate> { it.hasDeadlineWord }.thenBy { it.sortKey })
            .firstOrNull()
            ?.deadline
    }

    private fun candidateFrom(line: String, today: LocalDate): Candidate? {
        val hasDeadlineWord = DeadlineWordPattern.containsMatchIn(line)
        val date = findDate(line, today)
        val time = findTime(line)
        val deadlineDate = when {
            date != null -> date
            time != null && hasDeadlineWord -> today
            else -> null
        } ?: return null
        val deadline = PhotoDeadline(
            date = deadlineDate,
            time = time,
            sourceText = line.take(SOURCE_TEXT_MAX_LENGTH),
        )
        return Candidate(deadline, hasDeadlineWord)
    }

    private fun findDate(line: String, today: LocalDate): LocalDate? =
        isoDate(line) ?: numericDate(line) ?: dayMonthName(line, today) ?: monthNameDay(line, today)

    private fun isoDate(line: String): LocalDate? {
        val match = IsoDatePattern.find(line) ?: return null
        val (year, month, day) = match.destructured
        return dateOrNull(year.toInt(), month.toInt(), day.toInt())
    }

    /** "15/12/2026", "15-12-26", "8.12.2026": day first, unless the second number can't be a month. */
    private fun numericDate(line: String): LocalDate? {
        val match = NumericDatePattern.find(line) ?: return null
        val (first, second, yearText) = match.destructured
        val dayFirst = second.toInt() <= MONTHS_IN_YEAR
        val day = if (dayFirst) first.toInt() else second.toInt()
        val month = if (dayFirst) second.toInt() else first.toInt()
        val year = yearText.toInt().let { if (it < CENTURY) it + CURRENT_CENTURY else it }
        return dateOrNull(year, month, day)
    }

    private fun dayMonthName(line: String, today: LocalDate): LocalDate? {
        val match = DayMonthNamePattern.find(line) ?: return null
        val (day, monthName, year) = match.destructured
        return namedDate(day, monthName, year, today)
    }

    private fun monthNameDay(line: String, today: LocalDate): LocalDate? {
        val match = MonthNameDayPattern.find(line) ?: return null
        val (monthName, day, year) = match.destructured
        return namedDate(day, monthName, year, today)
    }

    /** A date written with a month name; with no year it is the next time that day comes round. */
    private fun namedDate(day: String, monthName: String, year: String, today: LocalDate): LocalDate? {
        val month = MonthNames.indexOf(monthName.take(MONTH_ABBREVIATION_LENGTH).lowercase()) + 1
        if (month == 0) return null
        val dayNumber = day.toInt()
        return if (year.isNotEmpty()) {
            dateOrNull(year.toInt(), month, dayNumber)
        } else {
            dateOrNull(today.year, month, dayNumber)
                ?.let { thisYear -> if (thisYear >= today) thisYear else dateOrNull(today.year + 1, month, dayNumber) }
        }
    }

    private fun findTime(line: String): LocalTime? {
        TwelveHourPattern.find(line)?.let { match ->
            val (hourText, minuteText, meridiem) = match.destructured
            val afternoon = if (meridiem.equals("p", ignoreCase = true)) HALF_DAY_HOURS else 0
            val hour = hourText.toInt() % HALF_DAY_HOURS + afternoon
            return LocalTime(hour, minuteText.ifEmpty { "0" }.toInt())
        }
        return TwentyFourHourPattern.find(line)?.let { match ->
            val (hour, minute) = match.destructured
            LocalTime(hour.toInt(), minute.toInt())
        }
    }

    private fun dateOrNull(year: Int, month: Int, day: Int): LocalDate? =
        if (month in 1..MONTHS_IN_YEAR && day in 1..MAX_DAY_OF_MONTH) {
            runCatching { LocalDate(year, month, day) }.getOrNull()
        } else {
            null
        }

    private data class Candidate(val deadline: PhotoDeadline, val hasDeadlineWord: Boolean) {
        val sortKey: LocalDateTime get() = LocalDateTime(deadline.date, deadline.time ?: EndOfDay)
    }

    private companion object {
        const val SOURCE_TEXT_MAX_LENGTH = 48
        const val MONTHS_IN_YEAR = 12
        const val MAX_DAY_OF_MONTH = 31
        const val CENTURY = 100
        const val CURRENT_CENTURY = 2000
        const val HALF_DAY_HOURS = 12
        const val MONTH_ABBREVIATION_LENGTH = 3
        val EndOfDay = LocalTime(23, 59)
        val Whitespace = Regex("\\s+")

        val MonthNames = listOf("jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec")
        const val MONTH =
            "(january|february|march|april|may|june|july|august|september|october|november|december|" +
                "jan|feb|mar|apr|jun|jul|aug|sept|sep|oct|nov|dec)\\.?"
        const val ORDINAL = "(?:st|nd|rd|th)?"

        val IsoDatePattern = Regex("\\b(20\\d{2})-(\\d{1,2})-(\\d{1,2})\\b")
        val NumericDatePattern = Regex("\\b(\\d{1,2})[/.-](\\d{1,2})[/.-](\\d{4}|\\d{2})\\b")
        val DayMonthNamePattern = Regex("(?i)\\b(\\d{1,2})$ORDINAL\\s?(?:of\\s)?$MONTH,?(?:\\s(20\\d{2}))?\\b")
        val MonthNameDayPattern = Regex("(?i)\\b$MONTH\\s(\\d{1,2})$ORDINAL,?(?:\\s(20\\d{2}))?\\b")
        val TwelveHourPattern = Regex("(?i)\\b(1[0-2]|0?[1-9])(?:[:.]([0-5]\\d))?\\s?([ap])\\.?m\\b\\.?")
        val TwentyFourHourPattern = Regex("\\b([01]?\\d|2[0-3]):([0-5]\\d)\\b")

        /** Words that say a date is a limit: when something ends or must be done. */
        val DeadlineWordPattern = Regex(
            "(?i)\\b(?:expir\\w*|exp|valid\\s(?:until|till|thru|through|up\\s?to)|until|till|due|by|before|" +
                "return|collect\\w*|pick\\s?-?up|pay\\w*\\sby|last\\s(?:date|day)|ends?|deadline|use\\sby|upto)\\b",
        )

        /** Lines whose date is in the past by nature: when something was made, packed or billed. */
        val IgnoredDatePattern = Regex(
            "(?i)\\b(?:mfg|mfd|manufactur\\w*|packed|pkd|pkg|issued|printed|invoice\\sdate|bill\\sdate|" +
                "order\\sdate|ordered|purchased|paid\\son|date\\sof\\s(?:issue|purchase)|entry|entered)\\b",
        )
    }
}
