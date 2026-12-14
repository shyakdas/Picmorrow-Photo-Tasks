package com.picmorrow.feature.phototasks.data.reminder

import android.util.Log
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Does the work behind a reminder alarm, kept apart from the receiver so it can be tested:
 * [TaskReminderDelivery] shows the notification if the task is still open and the time still matches.
 * [onDone] always runs once, so the receiver can finish its broadcast.
 */
class TaskReminderAlarmHandler(
    private val delivery: TaskReminderDelivery,
    private val scope: CoroutineScope,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) {
    @Suppress("TooGenericExceptionCaught")
    fun handle(action: String?, taskId: Long, reminderAtMillis: Long, onDone: () -> Unit) {
        val missing = TaskReminderAlarmReceiver.MissingValue
        if (action != TaskReminderAlarmReceiver.ActionDeliver || taskId == missing || reminderAtMillis == missing) {
            onDone()
            return
        }
        scope.launch {
            try {
                delivery.deliver(taskId, reminderAtMillis)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "Could not show the reminder for task $taskId", exception)
                crashReporter.recordNonFatal(exception)
            } finally {
                onDone()
            }
        }
    }

    private companion object {
        const val TAG = "TaskReminderAlarm"
    }
}
