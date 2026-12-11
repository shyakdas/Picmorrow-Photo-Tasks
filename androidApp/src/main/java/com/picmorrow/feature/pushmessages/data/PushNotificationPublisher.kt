package com.picmorrow.feature.pushmessages.data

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
import com.picmorrow.feature.pushmessages.domain.PushMessages

/**
 * Shows push messages on the "Updates and news" channel, which people can switch off on its own in
 * the system settings without losing task reminders.
 */
internal class PushNotificationPublisher(private val context: Context) {
    /**
     * Firebase shows messages that arrive while the app is in the background itself, on the channel
     * named in the manifest, so the channel has to exist from the first launch.
     */
    fun createChannel() {
        val channel = NotificationChannel(
            ChannelId,
            context.getString(R.string.updates_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.updates_channel_description)
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Shows a message that arrived while the app was open. Does nothing without a title or text. */
    fun show(title: String?, body: String?, open: String?) {
        if (title.isNullOrBlank() && body.isNullOrBlank()) return
        createChannel()
        if (!context.areNotificationsAllowed()) return

        val notification = NotificationCompat.Builder(context, ChannelId)
            .setSmallIcon(R.drawable.ic_notification_reminder)
            .setColor(context.getColor(R.color.notification_accent))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openAppPendingIntent(open))
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NotificationTag, nextId(), notification)
        } catch (_: SecurityException) {
            // Permission can change between the check and notify call.
        }
    }

    /** Opens the app, on the screen [open] names when it is one [PushMessages] knows. */
    internal fun openAppIntent(open: String?): Intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        PushMessages.routeFor(open)?.let { putExtra(MainActivity.EXTRA_START_DESTINATION, it) }
    }

    private fun openAppPendingIntent(open: String?): PendingIntent = PendingIntent.getActivity(
        context,
        nextId(),
        openAppIntent(open),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun nextId(): Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()

    internal companion object {
        const val ChannelId = "updates_news"
        const val NotificationTag = "push"
    }
}
