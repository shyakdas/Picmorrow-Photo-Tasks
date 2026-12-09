package com.picmorrow.feature.settings.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.feature.settings.platform.rememberPlatformSettingsActions
import com.picmorrow.feature.settings.presentation.PrivacySettingsViewModel
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import com.picmorrow.resources.Res
import com.picmorrow.resources.settings_camera_shortcut_label
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    onAboutClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    viewModel: ThemeSettingsViewModel = koinViewModel(),
    privacyViewModel: PrivacySettingsViewModel = koinViewModel(),
) {
    val actions = rememberPlatformSettingsActions()
    val analytics = koinInject<AnalyticsTracker>()
    val shortcutLabel = stringResource(Res.string.settings_camera_shortcut_label)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dataSharing by privacyViewModel.dataSharing.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var notificationsAllowed by remember { mutableStateOf(false) }
    var isCameraShortcutPinned by remember { mutableStateOf(actions.isCameraShortcutPinned()) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        scope.launch { notificationsAllowed = actions.areNotificationsAllowed() }
        isCameraShortcutPinned = actions.isCameraShortcutPinned()
    }

    SettingsScreen(
        uiState = uiState,
        notificationsAllowed = notificationsAllowed,
        isCameraShortcutPinned = isCameraShortcutPinned,
        onBackClick = onBackClick,
        onThemeModeSelected = viewModel::setThemeMode,
        onNotificationClick = {
            analytics.logEvent(AnalyticsEvent.NotificationSettingsOpened)
            actions.openNotificationSettings()
        },
        onAddCameraShortcutClick = {
            analytics.logEvent(AnalyticsEvent.CameraShortcutRequested)
            actions.requestCameraShortcut(shortcutLabel)
        },
        onAboutClick = onAboutClick,
        onPrivacyPolicyClick = onPrivacyPolicyClick,
        showCameraShortcut = actions.isCameraShortcutSupported,
        dataSharing = dataSharing,
        onUsageDataChange = privacyViewModel::setUsageData,
        onCrashReportsChange = privacyViewModel::setCrashReports,
    )
}
