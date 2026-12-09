package com.picmorrow.feature.home.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.feature.home.platform.RequestNotificationPermissionEffect
import com.picmorrow.feature.home.presentation.HomeViewModel
import com.picmorrow.feature.home.presentation.components.AiIntroSheet
import com.picmorrow.feature.home.presentation.model.homeColors
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onTakePhotoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val contentState by viewModel.contentState.collectAsStateWithLifecycle()
    val aiIntroVisible by viewModel.aiIntroVisible.collectAsStateWithLifecycle()

    RequestNotificationPermissionEffect(onResult = viewModel::onNotificationPermissionResult)

    HomeScreen(
        onTakePhotoClick = onTakePhotoClick,
        onSettingsClick = onSettingsClick,
        onCompleteClick = viewModel::complete,
        onTaskClick = onTaskClick,
        contentState = contentState,
        onAiBadgeClick = viewModel::showAiIntro,
    )

    if (aiIntroVisible) {
        AiIntroSheet(accent = homeColors(isPicmorrowDarkTheme()).aiAccent, onDismiss = viewModel::dismissAiIntro)
    }
}
