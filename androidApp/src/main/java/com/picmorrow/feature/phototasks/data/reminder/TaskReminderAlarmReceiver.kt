package com.picmorrow.feature.phototasks.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Fired by a reminder's alarm; [TaskReminderAlarmHandler] shows the notification in the background. */
class TaskReminderAlarmReceiver : BroadcastReceiver(), KoinComponent {
    private val handler: TaskReminderAlarmHandler by inject()

    override fun onReceive(context: Context, intent: Intent) {
        // Null outside a real broadcast, such as in tests.
        val pendingResult: PendingResult? = goAsync()
        handler.handle(
            action = intent.action,
            taskId = intent.getLongExtra(ExtraTaskId, MissingValue),
            reminderAtMillis = intent.getLongExtra(ExtraReminderAt, MissingValue),
        ) { pendingResult?.finish() }
    }

    companion object {
        const val ActionDeliver = "com.picmorrow.action.DELIVER_REMINDER"
        const val ExtraTaskId = "task_id"
        const val ExtraReminderAt = "reminder_at"
        const val MissingValue = Long.MIN_VALUE
    }
}
