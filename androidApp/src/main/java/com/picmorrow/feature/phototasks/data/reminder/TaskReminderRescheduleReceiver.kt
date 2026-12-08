package com.picmorrow.feature.phototasks.data.reminder

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import com.picmorrow.di.ReminderScopeQualifier
import org.koin.core.component.inject

/**
 * Sets every upcoming reminder again after Android drops the alarms: on reboot, after an app update,
 * and when the user allows exact alarms (so inexact ones become exact).
 */
class TaskReminderRescheduleReceiver : BroadcastReceiver(), KoinComponent {
    private val rescheduler: TaskReminderRescheduler by inject()
    private val scope: CoroutineScope by inject(ReminderScopeQualifier)

    @Suppress("TooGenericExceptionCaught")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RescheduleActions) return
        // Null outside a real broadcast, such as in tests.
        val pendingResult: PendingResult? = goAsync()
        scope.launch {
            try {
                rescheduler.rescheduleAll()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(TAG, "Could not set reminders again", exception)
            } finally {
                pendingResult?.finish()
            }
        }
    }

    internal companion object {
        private const val TAG = "TaskReminderReschedule"

        val RescheduleActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}
