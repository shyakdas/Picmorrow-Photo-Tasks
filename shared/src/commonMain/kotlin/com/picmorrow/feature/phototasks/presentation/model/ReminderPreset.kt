package com.picmorrow.feature.phototasks.presentation.model

import com.picmorrow.core.analytics.AnalyticsEvent
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

enum class ReminderPreset {
    InOneHour,
    ThisEvening,
    TomorrowMorning,
}

/** How this preset is named in the `reminder_set` analytics event. */
val ReminderPreset.analyticsChoice: AnalyticsEvent.ReminderChoice
    get() = when (this) {
        ReminderPreset.InOneHour -> AnalyticsEvent.ReminderChoice.InOneHour
        ReminderPreset.ThisEvening -> AnalyticsEvent.ReminderChoice.ThisEvening
        ReminderPreset.TomorrowMorning -> AnalyticsEvent.ReminderChoice.TomorrowMorning
    }

@OptIn(ExperimentalTime::class)
fun reminderTime(
    now: Instant,
    timeZone: TimeZone,
    preset: ReminderPreset,
): Instant {
    val today = now.toLocalDateTime(timeZone).date
    val tomorrow = today.plus(1, DateTimeUnit.DAY)
    return when (preset) {
        ReminderPreset.InOneHour -> now + 1.hours
        ReminderPreset.ThisEvening -> {
            val evening = today.at(EVENING_HOUR, timeZone)
            if (evening > now) evening else tomorrow.at(EVENING_HOUR, timeZone)
        }
        ReminderPreset.TomorrowMorning -> tomorrow.at(MORNING_HOUR, timeZone)
    }
}

@OptIn(ExperimentalTime::class)
private fun LocalDate.at(
    hour: Int,
    timeZone: TimeZone,
): Instant = LocalDateTime(this, LocalTime(hour, 0)).toInstant(timeZone)

private const val EVENING_HOUR = 19
private const val MORNING_HOUR = 9
