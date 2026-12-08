package com.picmorrow.feature.phototasks.data.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import app.cash.paparazzi.Paparazzi
import com.picmorrow.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito

class AndroidTaskReminderNotifierTest {
    @get:Rule
    val paparazzi = Paparazzi()

    @Test
    fun createsHighImportanceChannelAndSkipsNotificationWhenNotificationsAreBlocked() {
        val context = Mockito.mock(Context::class.java)
        val notificationManager = Mockito.mock(NotificationManager::class.java)
        Mockito.`when`(context.getString(R.string.reminder_channel_name)).thenReturn("Task reminders")
        Mockito.`when`(context.getString(R.string.reminder_channel_description)).thenReturn("Reminders for tasks")
        Mockito.`when`(context.getSystemService(NotificationManager::class.java)).thenReturn(notificationManager)
        Mockito.`when`(
            context.checkPermission(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt()),
        ).thenReturn(PackageManager.PERMISSION_DENIED)
        Mockito.`when`(notificationManager.areNotificationsEnabled()).thenReturn(false)

        AndroidTaskReminderNotifier(context).show(taskId = 7L, taskTitle = "Find car")

        val channel = ArgumentCaptor.forClass(NotificationChannel::class.java)
        Mockito.verify(notificationManager).createNotificationChannel(channel.capture())
        Mockito.verify(notificationManager).deleteNotificationChannel("task_reminders")
        assertEquals("task_reminders_alerts", channel.value.id)
        assertEquals("Task reminders", channel.value.name)
        assertEquals("Reminders for tasks", channel.value.description)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.value.importance)
        Mockito.verify(context, Mockito.never()).getString(R.string.reminder_notification_title)
    }

    @Test
    fun showsTheReminderWithTheAppCameraIconInTheBrandColor() {
        val notificationManager = Mockito.mock(NotificationManager::class.java)
        Mockito.`when`(notificationManager.areNotificationsEnabled()).thenReturn(true)
        val context = object : ContextWrapper(paparazzi.context) {
            override fun getSystemService(name: String): Any? =
                if (name == Context.NOTIFICATION_SERVICE) notificationManager else super.getSystemService(name)

            // The layoutlib context has no name for NotificationManager, so getSystemService(Class) needs one.
            override fun getSystemServiceName(serviceClass: Class<*>): String? =
                if (serviceClass == NotificationManager::class.java) {
                    Context.NOTIFICATION_SERVICE
                } else {
                    super.getSystemServiceName(serviceClass)
                }

            override fun checkPermission(permission: String, pid: Int, uid: Int): Int =
                PackageManager.PERMISSION_GRANTED

            override fun getApplicationContext(): Context = this
        }

        AndroidTaskReminderNotifier(context).show(taskId = 7L, taskTitle = "Find car")

        val notification = ArgumentCaptor.forClass(Notification::class.java)
        Mockito.verify(notificationManager).notify(Mockito.isNull(), Mockito.eq(7), notification.capture())
        assertEquals(R.drawable.ic_notification_reminder, notification.value.smallIcon.resId)
        assertEquals(context.getColor(R.color.notification_accent), notification.value.color)
        assertEquals("task_reminders_alerts", notification.value.channelId)
    }

    @Test
    fun markAsDoneIntentTargetsTheActionReceiverWithTheTaskId() {
        val context = Mockito.mock(Context::class.java)
        Mockito.`when`(context.packageName).thenReturn("com.picmorrow")

        val intent = AndroidTaskReminderNotifier(context).completeTaskIntent(taskId = 7L)

        assertEquals(TaskReminderActionHandler.ActionComplete, intent.action)
        assertEquals(7L, intent.getLongExtra(TaskReminderActionHandler.ExtraTaskId, 0L))
        assertEquals(TaskReminderActionReceiver::class.java.name, intent.component?.className)
    }

    @Test
    fun cancelClearsTheTasksNotification() {
        val context = Mockito.mock(Context::class.java)
        val notificationManager = Mockito.mock(NotificationManager::class.java)
        Mockito.`when`(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notificationManager)
        Mockito.`when`(context.getSystemService(NotificationManager::class.java)).thenReturn(notificationManager)

        AndroidTaskReminderNotifier(context).cancel(taskId = 7L)

        Mockito.verify(notificationManager).cancel(null, 7)
    }
}
