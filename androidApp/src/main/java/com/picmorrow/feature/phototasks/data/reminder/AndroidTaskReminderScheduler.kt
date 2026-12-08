package com.picmorrow.feature.phototasks.data.reminder

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.net.toUri
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler

/**
 * Sets each reminder as an [AlarmManager] alarm that fires [TaskReminderAlarmReceiver] at the chosen
 * time, even when the phone is idle (Doze). WorkManager was used before, but it treats delays as a
 * hint: on a sleeping phone, or in a rarely used app, the work ran hours late or not at all.
 *
 * With the "Alarms & reminders" permission the alarm is exact. Without it (Android 14 and later deny it
 * by default) Android still fires it within about an hour of the time, and never before.
 */
class AndroidTaskReminderScheduler internal constructor(
    private val context: Context,
    private val alarmManager: AlarmManager,
    private val sdkInt: Int,
    private val pendingIntentFor: (Intent) -> PendingIntent,
) : TaskReminderScheduler {
    constructor(context: Context) : this(
        context = context.applicationContext,
        alarmManager = context.getSystemService(AlarmManager::class.java),
        sdkInt = Build.VERSION.SDK_INT,
        pendingIntentFor = { intent ->
            PendingIntent.getBroadcast(
                context.applicationContext,
                RequestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        },
    )

    override fun schedule(taskId: Long, reminderAtMillis: Long) {
        val pendingIntent = alarmPendingIntent(taskId, reminderAtMillis)
        if (canScheduleExactAlarms()) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAtMillis, pendingIntent)
                return
            } catch (_: SecurityException) {
                // The permission was revoked between the check and the call: fall back to inexact.
            }
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderAtMillis, pendingIntent)
    }

    override fun cancel(taskId: Long) {
        alarmManager.cancel(alarmPendingIntent(taskId, reminderAtMillis = 0L))
    }

    /** True when the app may set exact alarms; always true before Android 12. */
    @SuppressLint("NewApi") // canScheduleExactAlarms (API 31) only runs once sdkInt is at least S.
    private fun canScheduleExactAlarms(): Boolean =
        sdkInt < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /**
     * The broadcast an alarm sends. Its data URI makes it one per task (extras are not part of the
     * match), so a new time replaces the old alarm and cancel finds it.
     */
    internal fun alarmIntent(taskId: Long, reminderAtMillis: Long): Intent =
        Intent(context, TaskReminderAlarmReceiver::class.java).apply {
            action = TaskReminderAlarmReceiver.ActionDeliver
            data = "picmorrow://reminder/$taskId".toUri()
            putExtra(TaskReminderAlarmReceiver.ExtraTaskId, taskId)
            putExtra(TaskReminderAlarmReceiver.ExtraReminderAt, reminderAtMillis)
        }

    private fun alarmPendingIntent(taskId: Long, reminderAtMillis: Long): PendingIntent =
        pendingIntentFor(alarmIntent(taskId, reminderAtMillis))

    private companion object {
        const val RequestCode = 0
    }
}
