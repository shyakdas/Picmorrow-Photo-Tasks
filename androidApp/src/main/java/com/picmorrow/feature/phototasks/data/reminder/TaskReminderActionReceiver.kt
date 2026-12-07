package com.picmorrow.feature.phototasks.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Handles the buttons on a reminder notification. "Mark as done" completes the task in the background,
 * without opening the app, and clears the notification. Completing a task also cancels its reminder.
 */
class TaskReminderActionReceiver : BroadcastReceiver(), KoinComponent {
    private val repository: PhotoTaskListingRepository by inject()

    @Suppress("TooGenericExceptionCaught")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ActionComplete) return
        val taskId = intent.getLongExtra(ExtraTaskId, MissingTaskId)
        if (taskId == MissingTaskId) return

        val pendingResult = goAsync()
        receiverScope.launch {
            try {
                repository.complete(taskId, System.currentTimeMillis())
                NotificationManagerCompat.from(context).cancel(reminderNotificationId(taskId))
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "Could not complete task $taskId from its reminder", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ActionComplete = "com.picmorrow.action.COMPLETE_TASK"
        const val ExtraTaskId = "task_id"
        private const val MissingTaskId = Long.MIN_VALUE
        private const val TAG = "TaskReminderAction"
        private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

/** The notification id a task's reminder is shown under, shared by the notifier and the receiver. */
internal fun reminderNotificationId(taskId: Long): Int = (taskId xor (taskId ushr Int.SIZE_BITS)).toInt()
