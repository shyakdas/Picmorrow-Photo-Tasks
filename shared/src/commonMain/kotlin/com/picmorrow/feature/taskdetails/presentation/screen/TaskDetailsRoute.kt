package com.picmorrow.feature.taskdetails.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.feature.taskdetails.platform.TaskCardSharer
import com.picmorrow.feature.taskdetails.platform.rememberTaskCardSharer
import com.picmorrow.feature.taskdetails.presentation.TaskDetailsViewModel
import com.picmorrow.feature.taskdetails.presentation.model.TaskDetailsUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.task_share_chooser_title
import com.picmorrow.resources.task_share_text
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TaskDetailsRoute(
    taskId: Long,
    onBackClick: () -> Unit,
    viewModel: TaskDetailsViewModel = koinViewModel(parameters = { parametersOf(taskId) }),
    cardSharer: TaskCardSharer = rememberTaskCardSharer(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val shareText = stringResource(Res.string.task_share_text)
    val chooserTitle = stringResource(Res.string.task_share_chooser_title)

    LaunchedEffect(uiState) {
        if (uiState === TaskDetailsUiState.Deleted) {
            onBackClick()
        }
    }

    TaskDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onSaveToGalleryClick = viewModel::saveToGalleryAndComplete,
        onDeletePhotoAndTaskClick = viewModel::deletePhotoAndTask,
        onReviewLaterClick = viewModel::completeForReview,
        onErrorShown = viewModel::clearError,
        onShareImage = { image ->
            cardSharer.share(image = image, text = shareText, chooserTitle = chooserTitle)
            viewModel.onCardShared()
        },
    )
}
