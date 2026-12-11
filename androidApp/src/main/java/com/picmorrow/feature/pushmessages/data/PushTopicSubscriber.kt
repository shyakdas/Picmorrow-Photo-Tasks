package com.picmorrow.feature.pushmessages.data

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.picmorrow.feature.pushmessages.domain.PushMessages

/**
 * Subscribes this install to [PushMessages.UpdatesTopic]. Builds with the placeholder Firebase config
 * turn messaging's auto-init off in the manifest, and are left alone, so they never ask Firebase for
 * a token. Firebase keeps the subscription, so calling this on every launch is cheap.
 */
internal class PushTopicSubscriber(private val messaging: () -> FirebaseMessaging) {
    fun subscribe() {
        val instance = messaging()
        if (!instance.isAutoInitEnabled) return
        instance.subscribeToTopic(PushMessages.UpdatesTopic).addOnFailureListener { error ->
            Log.w(LogTag, "Could not subscribe to ${PushMessages.UpdatesTopic}", error)
        }
    }

    private companion object {
        const val LogTag = "PushTopics"
    }
}
