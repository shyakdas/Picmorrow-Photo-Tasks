package com.picmorrow.feature.pushmessages.domain

import com.picmorrow.navigation.AppDestination

/**
 * Push messages for re-engagement and update news, sent from the Firebase console to [UpdatesTopic].
 * A message can carry the custom data key [OpenKey] to open a screen when it is tapped; any other
 * value, or none, just opens the app.
 */
object PushMessages {
    /** The topic every install subscribes to. Send campaigns to this topic in the Firebase console. */
    const val UpdatesTopic = "updates"

    /** Custom data key that names the screen a tap opens. */
    const val OpenKey = "open"

    private val destinations =
        mapOf(
            "camera" to AppDestination.Camera.route,
            "settings" to AppDestination.Settings.route,
        )

    /** The values [OpenKey] accepts, for the docs and the Firebase console. */
    val openValues: Set<String> get() = destinations.keys

    /** The in-app route for an [OpenKey] value, or null to open the app on its usual first screen. */
    fun routeFor(open: String?): String? = open?.trim()?.lowercase()?.let(destinations::get)
}
