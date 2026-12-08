package com.picmorrow.feature.settings.platform

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.picmorrow.core.common.StartDestinationExtra
import com.picmorrow.core.common.areNotificationsAllowed
import com.picmorrow.navigation.AppDestination

@Composable
actual fun rememberPlatformSettingsActions(): PlatformSettingsActions {
    val applicationContext = LocalContext.current.applicationContext
    return remember(applicationContext) { AndroidPlatformSettingsActions(applicationContext) }
}

private class AndroidPlatformSettingsActions(
    private val context: Context,
) : PlatformSettingsActions {
    private val shortcutManager: ShortcutManager
        get() = context.getSystemService(ShortcutManager::class.java)

    override val isCameraShortcutSupported: Boolean = true

    /** Reminders need both: permission to post, and "Alarms & reminders" so they arrive on time. */
    override suspend fun areNotificationsAllowed(): Boolean =
        context.areNotificationsAllowed() && canScheduleExactAlarms()

    /** Opens whichever of the two is still missing, notifications first. */
    @SuppressLint("InlinedApi") // ACTION_REQUEST_SCHEDULE_EXACT_ALARM is only used from Android 12 (S) on.
    override fun openNotificationSettings() {
        val exactAlarmsMissing = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canScheduleExactAlarms()
        val intent = if (context.areNotificationsAllowed() && exactAlarmsMissing) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:${context.packageName}".toUri())
        } else {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    override fun isCameraShortcutPinned(): Boolean =
        shortcutManager.pinnedShortcuts.any { shortcut -> shortcut.id == CameraShortcutId }

    override fun requestCameraShortcut(label: String) {
        if (!shortcutManager.isRequestPinShortcutSupported || isCameraShortcutPinned()) return
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return

        val cameraIntent = Intent(launchIntent).apply {
            action = Intent.ACTION_VIEW
            putExtra(StartDestinationExtra, AppDestination.Camera.route)
        }
        val shortcut = ShortcutInfo.Builder(context, CameraShortcutId)
            .setShortLabel(label)
            .setIcon(Icon.createWithResource(context, context.applicationInfo.icon))
            .setIntent(cameraIntent)
            .build()
        shortcutManager.requestPinShortcut(shortcut, null)
    }

    private companion object {
        const val CameraShortcutId = "picmorrow-camera"
    }
}
