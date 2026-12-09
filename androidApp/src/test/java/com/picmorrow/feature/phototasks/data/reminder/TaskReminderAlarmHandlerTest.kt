package com.picmorrow.feature.phototasks.data.reminder

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class TaskReminderAlarmHandlerTest {
    private val dao = FakeReminderDao(listOf(reminderTask(id = TaskId, reminderAtMillis = ReminderAt)))
    private val shown = mutableListOf<Pair<Long, String>>()
    private val scope = TestScope(StandardTestDispatcher())
    private val handler = TaskReminderAlarmHandler(
        delivery = TaskReminderDelivery(dao, notificationPublisher = { taskId, title -> shown += taskId to title }),
        scope = scope,
    )

    @Test
    fun alarmShowsTheReminderAndFinishes() = scope.runTest {
        var done = 0

        handler.handle(TaskReminderAlarmReceiver.ActionDeliver, TaskId, ReminderAt) { done++ }
        advanceUntilIdle()

        assertEquals(listOf(TaskId to "Task $TaskId"), shown)
        assertEquals(1, done)
    }

    @Test
    fun otherActionsAndMissingExtrasAreIgnored() = scope.runTest {
        var done = 0
        val missing = TaskReminderAlarmReceiver.MissingValue

        handler.handle("com.example.OTHER", TaskId, ReminderAt) { done++ }
        handler.handle(null, TaskId, ReminderAt) { done++ }
        handler.handle(TaskReminderAlarmReceiver.ActionDeliver, missing, ReminderAt) { done++ }
        handler.handle(TaskReminderAlarmReceiver.ActionDeliver, TaskId, missing) { done++ }
        advanceUntilIdle()

        assertTrue(shown.isEmpty())
        assertEquals(4, done)
    }

    @Test
    fun aFailedDeliveryStillFinishes() = scope.runTest {
        Mockito.mockStatic(Log::class.java).use {
            dao.failure = IllegalStateException("Database closed")
            var done = 0

            handler.handle(TaskReminderAlarmReceiver.ActionDeliver, TaskId, ReminderAt) { done++ }
            advanceUntilIdle()

            assertTrue(shown.isEmpty())
            assertEquals(1, done)
        }
    }

    @Test
    fun aCancelledDeliveryStillFinishes() = scope.runTest {
        dao.failure = CancellationException("Stopped")
        var done = 0

        handler.handle(TaskReminderAlarmReceiver.ActionDeliver, TaskId, ReminderAt) { done++ }
        advanceUntilIdle()

        assertTrue(shown.isEmpty())
        assertEquals(1, done)
    }

    private companion object {
        const val TaskId = 7L
        const val ReminderAt = 5_000L
    }
}
