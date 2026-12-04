package com.picmorrow.feature.phototasks.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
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
    fun createsReminderChannelAndSkipsNotificationWhenNotificationsAreBlocked() {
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
        assertEquals("task_reminders", channel.value.id)
        assertEquals("Task reminders", channel.value.name)
        assertEquals("Reminders for tasks", channel.value.description)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, channel.value.importance)
        Mockito.verify(context, Mockito.never()).getString(R.string.reminder_notification_title)
    }
}
