package com.picmorrow.feature.phototasks.data.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Receives the buttons on a reminder notification and hands them to [TaskReminderActionHandler],
 * which completes the task in the background without opening the app.
 */
class TaskReminderActionReceiver : BroadcastReceiver(), KoinComponent {
    private val handler: TaskReminderActionHandler by inject()

    override fun onReceive(context: Context, intent: Intent) {
        // Null outside a real broadcast, such as in tests.
        val pendingResult: PendingResult? = goAsync()
        val taskId = intent.getLongExtra(TaskReminderActionHandler.ExtraTaskId, TaskReminderActionHandler.MissingTaskId)
        handler.handle(intent.action, taskId) { pendingResult?.finish() }
    }
}
