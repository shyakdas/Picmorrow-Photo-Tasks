package com.picmorrow.feature.phototasks.data.reminder

import android.content.Context
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.data.local.PhotoTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito

class TaskReminderWorkerTest {
    private val publisher = RecordingPublisher()

    @Test
    fun deliversReminderForActiveTaskWithMatchingSchedule() = runTest {
        val worker = worker(
            task = task(reminderAtMillis = ReminderAt),
            inputData = workDataOf(
                TaskReminderWorker.TaskIdKey to TaskId,
                TaskReminderWorker.ReminderAtKey to ReminderAt,
            ),
        )

        assertEquals(ListenableWorker.Result.success(), worker.doWork())
        assertEquals(listOf(TaskId to "Find car"), publisher.shown)
    }

    @Test
    fun succeedsWithoutNotifyingWhenReminderWasRescheduled() = runTest {
        val worker = worker(
            task = task(reminderAtMillis = ReminderAt + 1),
            inputData = workDataOf(
                TaskReminderWorker.TaskIdKey to TaskId,
                TaskReminderWorker.ReminderAtKey to ReminderAt,
            ),
        )

        assertEquals(ListenableWorker.Result.success(), worker.doWork())
        assertTrue(publisher.shown.isEmpty())
    }

    @Test
    fun failsWhenTaskIdIsMissing() = runTest {
        val worker = worker(
            task = task(reminderAtMillis = ReminderAt),
            inputData = workDataOf(TaskReminderWorker.ReminderAtKey to ReminderAt),
        )

        assertEquals(ListenableWorker.Result.failure(), worker.doWork())
        assertTrue(publisher.shown.isEmpty())
    }

    @Test
    fun failsWhenReminderTimeIsMissing() = runTest {
        val worker = worker(
            task = task(reminderAtMillis = ReminderAt),
            inputData = workDataOf(TaskReminderWorker.TaskIdKey to TaskId),
        )

        assertEquals(ListenableWorker.Result.failure(), worker.doWork())
        assertTrue(publisher.shown.isEmpty())
    }

    @Test
    fun failsWhenInputIsEmpty() = runTest {
        val worker = worker(task = null, inputData = Data.EMPTY)

        assertEquals(ListenableWorker.Result.failure(), worker.doWork())
    }

    private fun worker(task: PhotoTaskEntity?, inputData: Data): TaskReminderWorker {
        val parameters = Mockito.mock(WorkerParameters::class.java)
        Mockito.`when`(parameters.inputData).thenReturn(inputData)
        return TaskReminderWorker(
            Mockito.mock(Context::class.java),
            parameters,
            TaskReminderDelivery(SingleTaskDao(task), publisher),
        )
    }

    private fun task(reminderAtMillis: Long?) = PhotoTaskEntity(
        id = TaskId,
        photoPath = "/photos/capture.jpg",
        category = "Parking",
        title = "Find car",
        notes = "",
        reminderAtMillis = reminderAtMillis,
    )

    private class RecordingPublisher : TaskReminderNotificationPublisher {
        val shown = mutableListOf<Pair<Long, String>>()

        override fun show(taskId: Long, taskTitle: String) {
            shown += taskId to taskTitle
        }
    }

    private class SingleTaskDao(private val task: PhotoTaskEntity?) : PhotoTaskDao {
        override suspend fun insert(task: PhotoTaskEntity): Long = error("Not used")

        override suspend fun findById(id: Long): PhotoTaskEntity? = task?.takeIf { it.id == id }

        override suspend fun hasTasks(): Boolean = task != null

        override fun observeActive(): Flow<List<PhotoTaskEntity>> = emptyFlow()

        override fun observeCompleted(): Flow<List<PhotoTaskEntity>> = emptyFlow()

        override suspend fun complete(id: Long, completedAtMillis: Long, isSavedToGallery: Boolean): Int = 0

        override suspend fun delete(id: Long): Int = 0
    }

    private companion object {
        const val TaskId = 42L
        const val ReminderAt = 1_700_000_000_000L
    }
}
