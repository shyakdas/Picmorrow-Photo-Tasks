package com.picmorrow.feature.phototasks.data.reminder

/** Clears a task's reminder notification from the shade. */
fun interface TaskReminderNotificationCanceller {
    fun cancel(taskId: Long)
}
