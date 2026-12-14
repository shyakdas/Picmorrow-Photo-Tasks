package com.picmorrow.feature.phototasks.data.reminder

import co.touchlab.kermit.Logger
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Sets every upcoming reminder again. Android drops its alarms on reboot, on force stop and when
 * exact alarms are switched off, so the app calls this on start and from the boot receiver.
 * Scheduling the same task twice replaces its alarm, so running it more than once is safe.
 */
class TaskReminderRescheduler(
    private val dao: PhotoTaskDao,
    private val scheduler: TaskReminderScheduler,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
    private val nowMillis: () -> Long,
) {
    suspend fun rescheduleAll() {
        dao.findUpcomingReminders(nowMillis()).forEach { task ->
            task.reminderAtMillis?.let { scheduler.schedule(task.id, it) }
        }
    }

    /** Runs [rescheduleAll] in [scope], logging a failure; [onDone] always runs once afterwards. */
    @Suppress("TooGenericExceptionCaught")
    fun launchRescheduleAll(scope: CoroutineScope, onDone: () -> Unit = {}): Job = scope.launch {
        try {
            rescheduleAll()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Logger.withTag("TaskReminderRescheduler").e(exception) { "Could not set reminders again" }
            crashReporter.recordNonFatal(exception)
        } finally {
            onDone()
        }
    }
}
