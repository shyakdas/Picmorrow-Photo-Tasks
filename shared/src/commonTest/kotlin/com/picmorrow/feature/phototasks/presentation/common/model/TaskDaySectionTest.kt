package com.picmorrow.feature.phototasks.presentation.common.model

import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class TaskDaySectionTest {
    private val zone = TimeZone.UTC
    private val now = millis(2026, 12, 7, 22, 30)

    @Test
    fun splitsTasksIntoDayBucketsInOrder() {
        val tasks = listOf(
            task(1, captured = millis(2026, 12, 7, 0, 5)),
            task(2, captured = millis(2026, 12, 6, 23, 59)),
            task(3, captured = millis(2026, 12, 2, 9, 0)),
            task(4, captured = millis(2026, 11, 30, 9, 0)),
            task(5, captured = millis(2026, 12, 7, 21, 0)),
        )

        val groups = groupTasksByDay(tasks, now, zone) { it.activeSectionTime() }

        assertEquals(
            listOf(TaskDaySection.Today, TaskDaySection.Yesterday, TaskDaySection.ThisWeek, TaskDaySection.Earlier),
            groups.map { it.section },
        )
        assertEquals(listOf(1L, 5L), groups[0].tasks.map { it.id })
        assertEquals(listOf(2L), groups[1].tasks.map { it.id })
        assertEquals(listOf(3L), groups[2].tasks.map { it.id })
        assertEquals(listOf(4L), groups[3].tasks.map { it.id })
    }

    @Test
    fun futureTimesCountAsTodayAndEmptyBucketsAreLeftOut() {
        val groups = groupTasksByDay(listOf(task(1, captured = now + DAY)), now, zone) { it.activeSectionTime() }

        assertEquals(listOf(TaskDaySection.Today), groups.map { it.section })
    }

    @Test
    fun emptyListHasNoSections() {
        assertTrue(groupTasksByDay(emptyList(), now, zone) { it.activeSectionTime() }.isEmpty())
    }

    @Test
    fun completedTasksGroupByCompletionTimeAndFallBackToCaptureTime() {
        val done = task(1, captured = millis(2026, 11, 1, 9, 0), completed = millis(2026, 12, 6, 9, 0))
        val legacy = task(2, captured = millis(2026, 12, 7, 9, 0), completed = null)

        val groups = groupTasksByDay(listOf(done, legacy), now, zone) { it.completedSectionTime() }

        assertEquals(TaskDaySection.Today, groups[0].section)
        assertEquals(listOf(2L), groups[0].tasks.map { it.id })
        assertEquals(TaskDaySection.Yesterday, groups[1].section)
        assertEquals(listOf(1L), groups[1].tasks.map { it.id })
    }

    @Test
    fun layoutToggleFlipsBetweenCardsAndWall() {
        assertEquals(TaskListLayout.Wall, TaskListLayout.Cards.toggled())
        assertEquals(TaskListLayout.Cards, TaskListLayout.Wall.toggled())
    }

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        LocalDateTime(year, month, day, hour, minute).toInstant(zone).toEpochMilliseconds()

    private fun task(id: Long, captured: Long, completed: Long? = null) = PhotoTask(
        id = id,
        photoPath = "",
        category = TaskCategory.Parking,
        title = "Task $id",
        notes = "",
        reminderAtMillis = null,
        completedAtMillis = completed,
        capturedAtMillis = captured,
    )

    private companion object {
        const val DAY = 86_400_000L
    }
}
