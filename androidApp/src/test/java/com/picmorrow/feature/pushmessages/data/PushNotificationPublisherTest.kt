package com.picmorrow.feature.pushmessages.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import app.cash.paparazzi.Paparazzi
import com.picmorrow.MainActivity
import com.picmorrow.R
import com.picmorrow.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.mockito.ArgumentCaptor
import org.mockito.Mockito

class PushNotificationPublisherTest {
    @get:Rule
    val paparazzi = Paparazzi()

    @Test
    fun createsTheUpdatesChannelAtDefaultImportance() {
        val context = contextWith(Mockito.mock(NotificationManager::class.java))
        val notificationManager = context.getSystemService(NotificationManager::class.java)

        PushNotificationPublisher(context).createChannel()

        val channel = ArgumentCaptor.forClass(NotificationChannel::class.java)
        Mockito.verify(notificationManager).createNotificationChannel(channel.capture())
        assertEquals(PushNotificationPublisher.ChannelId, channel.value.id)
        assertEquals("Updates and news", channel.value.name)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, channel.value.importance)
    }

    @Test
    fun skipsMessagesWithoutTextAndWhenNotificationsAreBlocked() {
        val notificationManager = Mockito.mock(NotificationManager::class.java)
        val context = contextWith(notificationManager)
        Mockito.`when`(
            context.checkPermission(Mockito.anyString(), Mockito.anyInt(), Mockito.anyInt()),
        ).thenReturn(PackageManager.PERMISSION_DENIED)

        val publisher = PushNotificationPublisher(context)
        publisher.show(title = null, body = " ", open = null)
        Mockito.verify(notificationManager, Mockito.never()).createNotificationChannel(Mockito.any())

        publisher.show(title = "New in Picmorrow", body = "Share a task as a card", open = "camera")
        Mockito.verify(context, Mockito.never()).getColor(R.color.notification_accent)
    }

    @Test
    fun tapOpensTheNamedScreen() {
        val context = Mockito.mock(Context::class.java)
        Mockito.`when`(context.packageName).thenReturn("com.picmorrow")

        val intent = PushNotificationPublisher(context).openAppIntent(open = "camera")

        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertEquals(AppDestination.Camera.route, intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION))
    }

    @Test
    fun tapOnAnUnknownScreenJustOpensTheApp() {
        val context = Mockito.mock(Context::class.java)
        Mockito.`when`(context.packageName).thenReturn("com.picmorrow")

        val intent = PushNotificationPublisher(context).openAppIntent(open = "task-detail/1")

        assertNull(intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION))
    }

    private fun contextWith(notificationManager: NotificationManager): Context {
        val context = Mockito.mock(Context::class.java)
        Mockito.`when`(context.getString(R.string.updates_channel_name)).thenReturn("Updates and news")
        Mockito.`when`(context.getString(R.string.updates_channel_description)).thenReturn("News")
        Mockito.`when`(context.getSystemService(NotificationManager::class.java)).thenReturn(notificationManager)
        Mockito.`when`(notificationManager.areNotificationsEnabled()).thenReturn(false)
        return context
    }
}
