package com.picmorrow.feature.home.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNUserNotificationCenter

@Composable
actual fun RequestNotificationPermissionEffect(onResult: (granted: Boolean) -> Unit) {
    val currentOnResult by rememberUpdatedState(onResult)
    LaunchedEffect(Unit) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.getNotificationSettingsWithCompletionHandler { settings ->
            // iOS only shows the system prompt the first time; later calls return the stored answer.
            val promptShown = settings?.authorizationStatus == UNAuthorizationStatusNotDetermined
            center.requestAuthorizationWithOptions(
                UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
            ) { granted, _ -> if (promptShown) currentOnResult(granted) }
        }
    }
}
