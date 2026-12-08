package com.picmorrow.feature.phototasks.data.reminder

import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.domain.reading.ParkingSpot

fun interface TaskReminderNotificationPublisher {
    fun show(taskId: Long, taskTitle: String)
}

class TaskReminderDelivery(
    private val dao: PhotoTaskDao,
    private val notificationPublisher: TaskReminderNotificationPublisher,
) {
    suspend fun deliver(taskId: Long, scheduledReminderAt: Long) {
        val task = dao.findById(taskId)
        if (task != null && task.completedAtMillis == null && task.reminderAtMillis == scheduledReminderAt) {
            notificationPublisher.show(task.id, ParkingSpot.reminderText(task.title, task.spotLabel))
        }
    }
}
