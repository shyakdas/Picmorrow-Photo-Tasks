package com.picmorrow.feature.phototasks.data.reminder

import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler

/**
 * Sets every upcoming reminder again. Android drops its alarms on reboot, on force stop and when
 * exact alarms are switched off, so the app calls this on start and from the boot receiver.
 * Scheduling the same task twice replaces its alarm, so running it more than once is safe.
 */
class TaskReminderRescheduler(
    private val dao: PhotoTaskDao,
    private val scheduler: TaskReminderScheduler,
    private val nowMillis: () -> Long,
) {
    suspend fun rescheduleAll() {
        dao.findUpcomingReminders(nowMillis()).forEach { task ->
            task.reminderAtMillis?.let { scheduler.schedule(task.id, it) }
        }
    }
}
