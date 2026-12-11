package com.picmorrow.feature.widget.domain

import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NextReminderTest {
    @Test
    fun picksTheEarliestReminderStillAhead() {
        val tasks = listOf(
            task(id = 1, reminderAt = 500),
            task(id = 2, reminderAt = 200),
            task(id = 3, reminderAt = 50),
            task(id = 4, reminderAt = null),
        )

        assertEquals(
            NextReminder(taskId = 2, title = "Task 2", category = TaskCategory.Buy, reminderAtMillis = 200),
            nextReminder(tasks, nowMillis = 100),
        )
    }

    @Test
    fun skipsCompletedTasksAndRemindersThatHavePassed() {
        val tasks = listOf(
            task(id = 1, reminderAt = 300, completedAt = 90),
            task(id = 2, reminderAt = 100),
        )

        assertNull(nextReminder(tasks, nowMillis = 100))
    }

    @Test
    fun sameTimeGoesToTheOlderTask() {
        val tasks = listOf(task(id = 9, reminderAt = 200), task(id = 3, reminderAt = 200))

        assertEquals(3L, nextReminder(tasks, nowMillis = 0)?.taskId)
    }

    @Test
    fun followsChangesToOpenTasks() = runTest {
        val active = MutableStateFlow(listOf(task(id = 1, reminderAt = 500)))
        val useCase = ObserveNextReminderUseCase(FakeListing(active)) { 100L }
        val seen = mutableListOf<NextReminder?>()

        val job = launch { useCase().take(2).toList(seen) }
        yield()
        active.value = emptyList()
        job.join()

        assertEquals(listOf(1L, null), seen.map { it?.taskId })
    }

    @Test
    fun noTasksMeansNoReminder() = runTest {
        assertNull(ObserveNextReminderUseCase(FakeListing(MutableStateFlow(emptyList()))) { 0L }().first())
    }

    @Test
    fun usesTheClockByDefault() = runTest {
        val farAhead = MutableStateFlow(listOf(task(id = 5, reminderAt = Long.MAX_VALUE)))

        assertEquals(5L, ObserveNextReminderUseCase(FakeListing(farAhead))().first()?.taskId)
    }

    private fun task(id: Long, reminderAt: Long?, completedAt: Long? = null) = PhotoTask(
        id = id,
        photoPath = "photo-$id.jpg",
        category = TaskCategory.Buy,
        title = "Task $id",
        notes = "",
        reminderAtMillis = reminderAt,
        completedAtMillis = completedAt,
    )

    private class FakeListing(private val active: Flow<List<PhotoTask>>) : PhotoTaskListingRepository {
        override fun observeActive(): Flow<List<PhotoTask>> = active

        override fun observeCompleted(): Flow<List<PhotoTask>> = emptyFlow()

        override suspend fun complete(id: Long, completedAtMillis: Long) = Unit
    }
}
