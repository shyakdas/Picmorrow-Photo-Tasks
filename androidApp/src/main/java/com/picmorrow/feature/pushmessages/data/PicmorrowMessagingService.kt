package com.picmorrow.feature.pushmessages.data

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.picmorrow.feature.pushmessages.domain.PushMessages

/**
 * Receives Firebase Cloud Messaging messages. Messages sent while the app is in the background are
 * shown by Firebase itself; this shows the ones that arrive while it is open. Picmorrow only sends to
 * topics, so a new registration token just renews the topic subscription.
 */
class PicmorrowMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        val notification = message.notification
        PushNotificationPublisher(applicationContext).show(
            title = notification?.title ?: message.data[TitleKey],
            body = notification?.body ?: message.data[BodyKey],
            open = message.data[PushMessages.OpenKey],
        )
    }

    override fun onNewToken(token: String) {
        PushTopicSubscriber(FirebaseMessaging::getInstance).subscribe()
    }

    private companion object {
        // Data-only messages (sent with the Admin SDK) carry their text in these keys.
        const val TitleKey = "title"
        const val BodyKey = "body"
    }
}
