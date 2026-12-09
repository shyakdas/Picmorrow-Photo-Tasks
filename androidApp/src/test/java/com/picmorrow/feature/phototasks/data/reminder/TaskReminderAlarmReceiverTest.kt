package com.picmorrow.feature.phototasks.data.reminder

import android.content.Context
import android.content.Intent
import app.cash.paparazzi.Paparazzi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mockito.Mockito

class TaskReminderAlarmReceiverTest {
    @get:Rule
    val paparazzi = Paparazzi()

    private val shown = mutableListOf<Pair<Long, String>>()

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun alarmBroadcastShowsTheReminder() {
        val dao = FakeReminderDao(listOf(reminderTask(id = 7L, reminderAtMillis = 5_000L)))
        startKoin {
            modules(
                module {
                    single {
                        TaskReminderAlarmHandler(
                            delivery = TaskReminderDelivery(
                                dao = dao,
                                notificationPublisher = { taskId, title -> shown += taskId to title },
                            ),
                            // Unconfined runs the work right away, so the test can check it at once.
                            scope = CoroutineScope(Dispatchers.Unconfined),
                        )
                    }
                },
            )
        }
        val intent = Mockito.mock(Intent::class.java)
        Mockito.`when`(intent.action).thenReturn(TaskReminderAlarmReceiver.ActionDeliver)
        Mockito.`when`(
            intent.getLongExtra(TaskReminderAlarmReceiver.ExtraTaskId, TaskReminderAlarmReceiver.MissingValue),
        ).thenReturn(7L)
        Mockito.`when`(
            intent.getLongExtra(TaskReminderAlarmReceiver.ExtraReminderAt, TaskReminderAlarmReceiver.MissingValue),
        ).thenReturn(5_000L)

        TaskReminderAlarmReceiver().onReceive(Mockito.mock(Context::class.java), intent)

        assertEquals(listOf(7L to "Task 7"), shown)
    }
}
