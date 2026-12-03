package com.picmorrow.feature.settings.platform

import androidx.compose.runtime.Composable

/** System integrations the Settings screen needs: notification status and the camera shortcut. */
interface PlatformSettingsActions {
    val isCameraShortcutSupported: Boolean

    suspend fun areNotificationsAllowed(): Boolean

    fun openNotificationSettings()

    fun isCameraShortcutPinned(): Boolean

    fun requestCameraShortcut(label: String)
}

@Composable
expect fun rememberPlatformSettingsActions(): PlatformSettingsActions
