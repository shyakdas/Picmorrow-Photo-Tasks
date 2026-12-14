package com.picmorrow.feature.phototasks.data.reminder

import android.util.Log
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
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
    private val events = mutableListOf<AnalyticsEvent>()
    private val analytics = object : AnalyticsTracker {
        override fun logEvent(event: AnalyticsEvent) {
            events += event
        }

        override fun logScreen(screenName: String) = Unit

        override fun setCollectionEnabled(enabled: Boolean) = Unit
    }
    private val nonFatals = mutableListOf<Throwable>()
    private val crashReporter = object : CrashReporter {
        override fun log(message: String) = Unit

        override fun recordNonFatal(throwable: Throwable) {
            nonFatals += throwable
        }

        override fun setCollectionEnabled(enabled: Boolean) = Unit
    }
    private val handler = TaskReminderActionHandler(
        repository = repository,
        notificationCanceller = { taskId -> cancelled += taskId },
        scope = scope,
        nowMillis = { Now },
        analytics = analytics,
        crashReporter = crashReporter,
    )

    @Test
    fun markAsDoneCompletesTheTaskAndClearsTheNotification() = scope.runTest {
        var done = 0

        handler.handle(TaskReminderActionHandler.ActionComplete, TaskId) { done++ }
        advanceUntilIdle()

        assertEquals(listOf(TaskId to Now), repository.completed)
        assertEquals(listOf(TaskId), cancelled)
        assertEquals(1, done)
        assertEquals(
            listOf(
                AnalyticsEvent.ReminderMarkedDoneFromNotification,
                AnalyticsEvent.TaskCompleted(source = AnalyticsEvent.Source.Notification),
            ),
            events,
        )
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
            val error = IllegalStateException("Database closed")
            repository.failure = error
            var done = 0

            handler.handle(TaskReminderActionHandler.ActionComplete, TaskId) { done++ }
            advanceUntilIdle()

            assertTrue(cancelled.isEmpty())
            assertEquals(1, done)
            assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.TaskCompleteFailed(reason = "failed")), events)
            assertEquals(listOf<Throwable>(error), nonFatals)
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
