package com.picmorrow.feature.settings.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

@Composable
actual fun rememberPlatformSettingsActions(): PlatformSettingsActions = remember { IosPlatformSettingsActions() }

private class IosPlatformSettingsActions : PlatformSettingsActions {
    // iOS has no pinned launcher shortcuts, so the Settings row is hidden.
    override val isCameraShortcutSupported: Boolean = false

    override suspend fun areNotificationsAllowed(): Boolean =
        suspendCancellableCoroutine { continuation ->
            val center = UNUserNotificationCenter.currentNotificationCenter()
            center.getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                continuation.resume(
                    status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional,
                )
            }
        }

    override fun openNotificationSettings() {
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    override fun isCameraShortcutPinned(): Boolean = false

    override fun requestCameraShortcut(label: String) = Unit
}
