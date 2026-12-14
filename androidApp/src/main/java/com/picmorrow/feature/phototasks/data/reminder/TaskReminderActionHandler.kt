package com.picmorrow.feature.phototasks.data.reminder

import android.util.Log
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Does the work behind a reminder notification's buttons, kept apart from the receiver so it can be
 * tested. "Mark as done" completes the task (which also cancels its reminder) and clears the
 * notification. [onDone] always runs once, so the receiver can finish its broadcast.
 */
class TaskReminderActionHandler(
    private val repository: PhotoTaskListingRepository,
    private val notificationCanceller: TaskReminderNotificationCanceller,
    private val scope: CoroutineScope,
    private val nowMillis: () -> Long,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) {
    @Suppress("TooGenericExceptionCaught")
    fun handle(action: String?, taskId: Long, onDone: () -> Unit) {
        if (action != ActionComplete || taskId == MissingTaskId) {
            onDone()
            return
        }
        scope.launch {
            try {
                repository.complete(taskId, nowMillis())
                notificationCanceller.cancel(taskId)
                analytics.logEvent(AnalyticsEvent.ReminderMarkedDoneFromNotification)
                analytics.logEvent(AnalyticsEvent.TaskCompleted(source = AnalyticsEvent.Source.Notification))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "Could not complete task $taskId from its reminder", exception)
                analytics.logEvent(AnalyticsEvent.TaskCompleteFailed(reason = "failed"))
                crashReporter.recordNonFatal(exception)
            } finally {
                onDone()
            }
        }
    }

    companion object {
        const val ActionComplete = "com.picmorrow.action.COMPLETE_TASK"
        const val ExtraTaskId = "task_id"
        const val MissingTaskId = Long.MIN_VALUE
        private const val TAG = "TaskReminderAction"
    }
}
