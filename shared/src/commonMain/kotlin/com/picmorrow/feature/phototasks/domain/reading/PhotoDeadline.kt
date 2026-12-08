package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toInstant
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * A deadline read from a task photo: a parking meter's expiry, a "collect by" date, a due date.
 * [time] is null when the photo gives only a day. [sourceText] is the line it was read from, shown
 * to the user so they can see where the suggestion came from.
 */
data class PhotoDeadline(
    val date: LocalDate,
    val time: LocalTime?,
    val sourceText: String,
)

/**
 * When to remind the user about this deadline, as epoch millis, or null when there is no sensible
 * time left before it. With a time on the photo the reminder comes a little before it (15 minutes
 * for parking, an hour otherwise). With only a day it comes on the morning of that day, or the
 * evening before for things to buy, falling back to the evening of the day itself.
 */
@OptIn(ExperimentalTime::class)
fun PhotoDeadline.reminderAtMillis(category: TaskCategory, now: Instant, timeZone: TimeZone): Long? {
    val reminder = if (time != null) {
        timedReminder(LocalDateTime(date, time).toInstant(timeZone), category, now)
    } else {
        dayReminderCandidates(category)
            .map { (day, hour) -> LocalDateTime(day, LocalTime(hour, 0)).toInstant(timeZone) }
            .firstOrNull { it > now }
    }
    return reminder?.toEpochMilliseconds()
}

@OptIn(ExperimentalTime::class)
private fun timedReminder(deadline: Instant, category: TaskCategory, now: Instant): Instant? {
    val lead = if (category == TaskCategory.Parking) PARKING_LEAD_MINUTES.minutes else 1.hours
    val lastChance = deadline - LAST_CHANCE_MINUTES.minutes
    return when {
        deadline - lead > now -> deadline - lead
        lastChance > now -> lastChance
        else -> null
    }
}

private fun PhotoDeadline.dayReminderCandidates(category: TaskCategory): List<Pair<LocalDate, Int>> {
    val sameDay = listOf(date to MORNING_HOUR, date to EVENING_HOUR)
    return if (category == TaskCategory.Buy) {
        listOf(date.minus(1, DateTimeUnit.DAY) to EVENING_HOUR) + sameDay
    } else {
        sameDay
    }
}

private const val PARKING_LEAD_MINUTES = 15
private const val LAST_CHANCE_MINUTES = 5
private const val MORNING_HOUR = 9
private const val EVENING_HOUR = 19
