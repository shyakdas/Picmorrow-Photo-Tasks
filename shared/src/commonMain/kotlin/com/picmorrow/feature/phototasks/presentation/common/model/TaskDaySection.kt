package com.picmorrow.feature.phototasks.presentation.common.model

import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** The day buckets a long task list is split into, newest first. */
enum class TaskDaySection {
    Today,
    Yesterday,
    ThisWeek,
    Earlier,
}

/** One day bucket and the tasks that fall in it, in their original order. */
data class TaskSectionGroup(
    val section: TaskDaySection,
    val tasks: List<PhotoTask>,
)

/**
 * Splits [tasks] into day buckets by the time [timeOf] returns, counted in calendar days in
 * [timeZone]. Times in the future count as today. Empty buckets are left out and tasks keep the
 * order they came in.
 */
@OptIn(ExperimentalTime::class)
fun groupTasksByDay(
    tasks: List<PhotoTask>,
    nowMillis: Long,
    timeZone: TimeZone,
    timeOf: (PhotoTask) -> Long,
): List<TaskSectionGroup> {
    val today = Instant.fromEpochMilliseconds(nowMillis).toLocalDateTime(timeZone).date.toEpochDays()
    return tasks
        .groupBy { task ->
            val day = Instant.fromEpochMilliseconds(timeOf(task)).toLocalDateTime(timeZone).date.toEpochDays()
            sectionFor(today - day)
        }
        .map { (section, sectionTasks) -> TaskSectionGroup(section, sectionTasks) }
        .sortedBy { it.section.ordinal }
}

private fun sectionFor(daysAgo: Long): TaskDaySection = when {
    daysAgo <= 0L -> TaskDaySection.Today
    daysAgo == 1L -> TaskDaySection.Yesterday
    daysAgo < DAYS_IN_WEEK -> TaskDaySection.ThisWeek
    else -> TaskDaySection.Earlier
}

/** When a task belongs on the Active list: the moment its photo was taken. */
fun PhotoTask.activeSectionTime(): Long = capturedAtMillis

/** When a task belongs on the Completed list: the moment it was done, else when it was taken. */
fun PhotoTask.completedSectionTime(): Long = completedAtMillis ?: capturedAtMillis

private const val DAYS_IN_WEEK = 7L
