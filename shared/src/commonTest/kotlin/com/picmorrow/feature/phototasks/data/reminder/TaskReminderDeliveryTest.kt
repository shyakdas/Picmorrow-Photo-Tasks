package com.picmorrow.feature.phototasks.data.reminder

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.data.local.PhotoTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TaskReminderDeliveryTest {
    @Test
    fun matchingActiveTaskPublishesNotification() = runTest {
        val publisher = RecordingPublisher()
        val delivery = TaskReminderDelivery(FakeDao(activeTask), publisher)

        delivery.deliver(TaskId, ReminderAt)

        assertEquals(TaskId to "Buy milk", publisher.published)
    }

    @Test
    fun parkingSpotIsAddedWhenTheTitleDoesNotSayIt() = runTest {
        val publisher = RecordingPublisher()
        val task = activeTask.copy(title = "Find the car", spotLabel = "Level 3 · B42")

        TaskReminderDelivery(FakeDao(task), publisher).deliver(TaskId, ReminderAt)

        assertEquals(TaskId to "Find the car · Level 3 · B42", publisher.published)
    }

    @Test
    fun parkingSpotIsNotRepeatedWhenTheTitleSaysIt() = runTest {
        val publisher = RecordingPublisher()
        val task = activeTask.copy(title = "Parked at level 3, B42", spotLabel = "Level 3 · B42")

        TaskReminderDelivery(FakeDao(task), publisher).deliver(TaskId, ReminderAt)

        assertEquals(TaskId to "Parked at level 3, B42", publisher.published)
    }

    @Test
    fun missingCompletedOrRescheduledTaskDoesNotPublish() = runTest {
        val tasks = listOf(
            null,
            activeTask.copy(completedAtMillis = 2000L),
            activeTask.copy(reminderAtMillis = ReminderAt + 1),
        )

        tasks.forEach { task ->
            val publisher = RecordingPublisher()
            TaskReminderDelivery(FakeDao(task), publisher).deliver(TaskId, ReminderAt)
            assertEquals(null, publisher.published)
        }
    }

    @Test
    fun loggedOnlyWhenTheReminderIsShown() = runTest {
        val analytics = RecordingAnalyticsTracker()

        TaskReminderDelivery(FakeDao(activeTask), RecordingPublisher(), analytics).deliver(TaskId, ReminderAt)
        TaskReminderDelivery(FakeDao(null), RecordingPublisher(), analytics).deliver(TaskId, ReminderAt)

        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.ReminderShown), analytics.events)
    }

    private class RecordingPublisher : TaskReminderNotificationPublisher {
        var published: Pair<Long, String>? = null

        override fun show(taskId: Long, taskTitle: String) {
            published = taskId to taskTitle
        }
    }

    private class FakeDao(private val task: PhotoTaskEntity?) : PhotoTaskDao {
        override suspend fun insert(task: PhotoTaskEntity): Long = error("Not used")

        override suspend fun findById(id: Long): PhotoTaskEntity? = task

        override suspend fun findUpcomingReminders(afterMillis: Long): List<PhotoTaskEntity> = error("Not used")

        override suspend fun hasTasks(): Boolean = error("Not used")

        override fun observeActive(): Flow<List<PhotoTaskEntity>> = emptyFlow()

        override fun observeCompleted(): Flow<List<PhotoTaskEntity>> = emptyFlow()

        override suspend fun complete(id: Long, completedAtMillis: Long, isSavedToGallery: Boolean): Int =
            error("Not used")

        override suspend fun delete(id: Long): Int = error("Not used")
    }

    private companion object {
        const val TaskId = 42L
        const val ReminderAt = 1000L
        val activeTask = PhotoTaskEntity(
            id = TaskId,
            photoPath = "/photos/milk.jpg",
            category = "Buy",
            title = "Buy milk",
            notes = "",
            reminderAtMillis = ReminderAt,
        )
    }
}
