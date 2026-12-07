package com.picmorrow.feature.phototasks.data.reminder

import android.util.Log
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class TaskReminderActionHandlerTest {
    private val repository = RecordingListingRepository()
    private val cancelled = mutableListOf<Long>()
    private val scope = TestScope(StandardTestDispatcher())
    private val handler = TaskReminderActionHandler(
        repository = repository,
        notificationCanceller = { taskId -> cancelled += taskId },
        scope = scope,
        nowMillis = { Now },
    )

    @Test
    fun markAsDoneCompletesTheTaskAndClearsTheNotification() = scope.runTest {
        var done = 0

        handler.handle(TaskReminderActionHandler.ActionComplete, TaskId) { done++ }
        advanceUntilIdle()

        assertEquals(listOf(TaskId to Now), repository.completed)
        assertEquals(listOf(TaskId), cancelled)
        assertEquals(1, done)
    }

    @Test
    fun otherActionsAndMissingTaskIdsAreIgnored() = scope.runTest {
        var done = 0

        handler.handle("com.example.OTHER", TaskId) { done++ }
        handler.handle(TaskReminderActionHandler.ActionComplete, TaskReminderActionHandler.MissingTaskId) { done++ }
        handler.handle(null, TaskId) { done++ }
        advanceUntilIdle()

        assertTrue(repository.completed.isEmpty())
        assertTrue(cancelled.isEmpty())
        assertEquals(3, done)
    }

    @Test
    fun aFailedCompletionKeepsTheNotificationAndStillFinishes() = scope.runTest {
        Mockito.mockStatic(Log::class.java).use {
            repository.failure = IllegalStateException("Database closed")
            var done = 0

            handler.handle(TaskReminderActionHandler.ActionComplete, TaskId) { done++ }
            advanceUntilIdle()

            assertTrue(cancelled.isEmpty())
            assertEquals(1, done)
        }
    }

    private class RecordingListingRepository : PhotoTaskListingRepository {
        val completed = mutableListOf<Pair<Long, Long>>()
        var failure: Exception? = null

        override fun observeActive(): Flow<List<PhotoTask>> = emptyFlow()

        override fun observeCompleted(): Flow<List<PhotoTask>> = emptyFlow()

        override suspend fun complete(id: Long, completedAtMillis: Long) {
            failure?.let { throw it }
            completed += id to completedAtMillis
        }
    }

    private companion object {
        const val TaskId = 42L
        const val Now = 1_700_000_000_000L
    }
}
