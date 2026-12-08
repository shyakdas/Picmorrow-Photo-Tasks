package com.picmorrow.feature.phototasks.data.reminder

import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.data.local.PhotoTaskEntity
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaskReminderReschedulerTest {
    @Test
    fun schedulesEveryUpcomingReminderAfterNow() = runTest {
        val dao = FakeDao(
            listOf(
                task(id = 1L, reminderAtMillis = 5_000L),
                task(id = 2L, reminderAtMillis = 9_000L),
                task(id = 3L, reminderAtMillis = null),
            ),
        )
        val scheduler = RecordingScheduler()

        TaskReminderRescheduler(dao, scheduler, nowMillis = { Now }).rescheduleAll()

        assertEquals(Now, dao.queriedAfter)
        assertEquals(listOf(1L to 5_000L, 2L to 9_000L), scheduler.scheduled)
    }

    @Test
    fun schedulesNothingWithoutUpcomingReminders() = runTest {
        val scheduler = RecordingScheduler()

        TaskReminderRescheduler(FakeDao(emptyList()), scheduler, nowMillis = { Now }).rescheduleAll()

        assertEquals(emptyList(), scheduler.scheduled)
    }

    @Test
    fun launchedRescheduleRunsInTheScopeAndThenFinishes() = runTest {
        val scheduler = RecordingScheduler()
        var done = 0

        TaskReminderRescheduler(FakeDao(listOf(task(id = 1L, reminderAtMillis = 5_000L))), scheduler) { Now }
            .launchRescheduleAll(this) { done++ }
            .join()

        assertEquals(listOf(1L to 5_000L), scheduler.scheduled)
        assertEquals(1, done)
    }

    @Test
    fun aFailedLaunchedRescheduleStillFinishes() = runTest {
        val dao = FakeDao(emptyList()).apply { failure = IllegalStateException("Database closed") }
        val scheduler = RecordingScheduler()
        var done = 0

        TaskReminderRescheduler(dao, scheduler) { Now }.launchRescheduleAll(this) { done++ }.join()

        assertEquals(emptyList(), scheduler.scheduled)
        assertEquals(1, done)
    }

    @Test
    fun aCancelledLaunchedRescheduleStillFinishes() = runTest {
        val dao = FakeDao(emptyList()).apply { failure = CancellationException("Stopped") }
        var done = 0

        val job = TaskReminderRescheduler(dao, RecordingScheduler()) { Now }.launchRescheduleAll(this) { done++ }
        job.join()

        assertTrue(job.isCancelled)
        assertEquals(1, done)
    }

    private fun task(id: Long, reminderAtMillis: Long?) = PhotoTaskEntity(
        id = id,
        photoPath = "/photos/$id.jpg",
        category = "Buy",
        title = "Task $id",
        notes = "",
        reminderAtMillis = reminderAtMillis,
    )

    private class RecordingScheduler : TaskReminderScheduler {
        val scheduled = mutableListOf<Pair<Long, Long>>()

        override fun schedule(taskId: Long, reminderAtMillis: Long) {
            scheduled += taskId to reminderAtMillis
        }

        override fun cancel(taskId: Long) = error("Not used")
    }

    private class FakeDao(private val upcoming: List<PhotoTaskEntity>) : PhotoTaskDao {
        var queriedAfter: Long? = null
        var failure: Exception? = null

        override suspend fun insert(task: PhotoTaskEntity): Long = error("Not used")

        override suspend fun findById(id: Long): PhotoTaskEntity? = error("Not used")

        override suspend fun findUpcomingReminders(afterMillis: Long): List<PhotoTaskEntity> {
            failure?.let { throw it }
            queriedAfter = afterMillis
            return upcoming
        }

        override suspend fun hasTasks(): Boolean = error("Not used")

        override fun observeActive(): Flow<List<PhotoTaskEntity>> = emptyFlow()

        override fun observeCompleted(): Flow<List<PhotoTaskEntity>> = emptyFlow()

        override suspend fun complete(id: Long, completedAtMillis: Long, isSavedToGallery: Boolean): Int =
            error("Not used")

        override suspend fun delete(id: Long): Int = error("Not used")
    }

    private companion object {
        const val Now = 1_000L
    }
}
