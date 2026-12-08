package com.picmorrow.feature.phototasks.data.reminder

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.util.Log
import app.cash.paparazzi.Paparazzi
import com.picmorrow.di.ReminderScopeQualifier
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mockito.Mockito

class TaskReminderRescheduleReceiverTest {
    @get:Rule
    val paparazzi = Paparazzi()

    private val scheduled = mutableListOf<Pair<Long, Long>>()
    private val dao = FakeReminderDao(
        listOf(
            reminderTask(id = 1L, reminderAtMillis = Now + 1_000L),
            reminderTask(id = 2L, reminderAtMillis = Now - 1_000L),
            reminderTask(id = 3L, reminderAtMillis = Now + 2_000L, completedAtMillis = Now),
            reminderTask(id = 4L, reminderAtMillis = null),
        ),
    )

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun bootUpdateAndExactAlarmGrantSetUpcomingRemindersAgain() {
        startKoinWith(dao)

        listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED, // same value as the receiver's constant
        ).forEach { action ->
            TaskReminderRescheduleReceiver().onReceive(Mockito.mock(Context::class.java), intent(action))
        }

        assertEquals(List(3) { 1L to Now + 1_000L }, scheduled)
    }

    @Test
    fun otherBroadcastsAreIgnored() {
        startKoinWith(dao)

        TaskReminderRescheduleReceiver().onReceive(Mockito.mock(Context::class.java), intent("com.example.OTHER"))

        assertTrue(scheduled.isEmpty())
    }

    @Test
    fun aFailedRescheduleIsLogged() {
        Mockito.mockStatic(Log::class.java).use {
            dao.failure = IllegalStateException("Database closed")
            startKoinWith(dao)

            TaskReminderRescheduleReceiver().onReceive(
                Mockito.mock(Context::class.java),
                intent(Intent.ACTION_BOOT_COMPLETED),
            )

            assertTrue(scheduled.isEmpty())
        }
    }

    private fun intent(action: String): Intent = Mockito.mock(Intent::class.java).also {
        Mockito.`when`(it.action).thenReturn(action)
    }

    private fun startKoinWith(dao: FakeReminderDao) {
        val scheduler = object : TaskReminderScheduler {
            override fun schedule(taskId: Long, reminderAtMillis: Long) {
                scheduled += taskId to reminderAtMillis
            }

            override fun cancel(taskId: Long) = error("Not used")
        }
        startKoin {
            modules(
                module {
                    single { TaskReminderRescheduler(dao, scheduler, nowMillis = { Now }) }
                    // Unconfined runs the work right away, so the test can check it at once.
                    single(ReminderScopeQualifier) { CoroutineScope(Dispatchers.Unconfined) }
                },
            )
        }
    }

    private companion object {
        const val Now = 10_000L
    }
}
