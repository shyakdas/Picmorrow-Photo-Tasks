package com.picmorrow.feature.phototasks.data.reminder

import android.content.Context
import android.content.Intent
import app.cash.paparazzi.Paparazzi
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mockito.Mockito

class TaskReminderActionReceiverTest {
    @get:Rule
    val paparazzi = Paparazzi()

    private val completed = mutableListOf<Long>()
    private val cancelled = mutableListOf<Long>()

    @After
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun markAsDoneBroadcastCompletesTheTask() {
        val repository = object : PhotoTaskListingRepository {
            override fun observeActive(): Flow<List<PhotoTask>> = emptyFlow()

            override fun observeCompleted(): Flow<List<PhotoTask>> = emptyFlow()

            override suspend fun complete(id: Long, completedAtMillis: Long) {
                completed += id
            }
        }
        startKoin {
            modules(
                module {
                    single {
                        TaskReminderActionHandler(
                            repository = repository,
                            notificationCanceller = { cancelled += it },
                            // Unconfined runs the work right away, so the test can check it at once.
                            scope = CoroutineScope(Dispatchers.Unconfined),
                            nowMillis = { 0L },
                        )
                    }
                },
            )
        }
        val intent = Mockito.mock(Intent::class.java)
        Mockito.`when`(intent.action).thenReturn(TaskReminderActionHandler.ActionComplete)
        Mockito.`when`(
            intent.getLongExtra(TaskReminderActionHandler.ExtraTaskId, TaskReminderActionHandler.MissingTaskId),
        ).thenReturn(7L)

        TaskReminderActionReceiver().onReceive(Mockito.mock(Context::class.java), intent)

        assertEquals(listOf(7L), completed)
        assertEquals(listOf(7L), cancelled)
    }
}
