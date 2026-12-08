package com.picmorrow.feature.phototasks.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.picmorrow.MainActivity
import com.picmorrow.R
import com.picmorrow.core.common.areNotificationsAllowed
import com.picmorrow.navigation.AppDestination

internal class AndroidTaskReminderNotifier(private val context: Context) :
    TaskReminderNotificationPublisher,
    TaskReminderNotificationCanceller {
    override fun show(taskId: Long, taskTitle: String) {
        createChannel()
        if (!context.areNotificationsAllowed()) return

        val notification = withBrandIcon(NotificationCompat.Builder(context, ChannelId))
            .setContentTitle(context.getString(R.string.reminder_notification_title))
            .setContentText(taskTitle)
            .setContentIntent(taskDetailsPendingIntent(taskId))
            .addAction(
                R.drawable.ic_notification_done,
                context.getString(R.string.reminder_action_done),
                completeTaskPendingIntent(taskId),
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId(taskId), notification)
        } catch (_: SecurityException) {
            // Permission can change between the check and notify call.
        }
    }

    override fun cancel(taskId: Long) {
        NotificationManagerCompat.from(context).cancel(notificationId(taskId))
    }

    /** The Picmorrow camera mark as the small icon, tinted brand coral (Android shows it as a silhouette). */
    internal fun withBrandIcon(builder: NotificationCompat.Builder): NotificationCompat.Builder = builder
        .setSmallIcon(R.drawable.ic_notification_reminder)
        .setColor(context.getColor(R.color.notification_accent))

    /** The broadcast the "Mark as done" button sends. */
    internal fun completeTaskIntent(taskId: Long): Intent =
        Intent(context, TaskReminderActionReceiver::class.java).apply {
            action = TaskReminderActionHandler.ActionComplete
            putExtra(TaskReminderActionHandler.ExtraTaskId, taskId)
        }

    /**
     * High importance, so a reminder pops up as a banner instead of only a status bar icon. A channel's
     * importance cannot change once created, so it has a new id and the old default-importance one goes.
     */
    private fun createChannel() {
        val channel = NotificationChannel(
            ChannelId,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
        }
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.deleteNotificationChannel(LegacyChannelId)
        notificationManager.createNotificationChannel(channel)
    }

    private fun taskDetailsPendingIntent(taskId: Long): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(MainActivity.EXTRA_START_DESTINATION, AppDestination.TaskDetails.route(taskId))
        }
        return PendingIntent.getActivity(
            context,
            notificationId(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun completeTaskPendingIntent(taskId: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        notificationId(taskId),
        completeTaskIntent(taskId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun notificationId(taskId: Long): Int = (taskId xor (taskId ushr Int.SIZE_BITS)).toInt()

    private companion object {
        const val ChannelId = "task_reminders_alerts"
        const val LegacyChannelId = "task_reminders"
    }
}
