package com.picmorrow.feature.phototasks.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.picmorrow.feature.phototasks.presentation.NewPhotoTaskExitAction
import com.picmorrow.feature.phototasks.presentation.NewPhotoTaskViewModel
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NewPhotoTaskRoute(
    photoPath: String,
    selectedCategory: PhotoTaskCategory?,
    onCancelClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel: NewPhotoTaskViewModel = koinViewModel()
    val saveState by viewModel.uiState.collectAsStateWithLifecycle()
    val readingState by viewModel.readingState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, photoPath) {
        viewModel.readPhoto(photoPath, selectedCategory?.taskCategory)
    }

    LaunchedEffect(saveState.isSaved) {
        if (saveState.isSaved) onSaved()
    }

    LaunchedEffect(viewModel) {
        viewModel.exitActions.collect { action ->
            when (action) {
                NewPhotoTaskExitAction.Cancel -> onCancelClick()
                NewPhotoTaskExitAction.Retake -> onRetakeClick()
            }
        }
    }

    // System back (Android back, iOS swipe) must discard the capture like Cancel does, or the
    // photo file would stay in private storage with no task pointing at it.
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = !saveState.isSaving && !saveState.isSaved,
        onBackCompleted = { viewModel.discardCapture(photoPath, NewPhotoTaskExitAction.Cancel) },
    )

    NewPhotoTaskScreen(
        photoPath = photoPath,
        selectedCategory = selectedCategory,
        onCancelClick = {
            viewModel.discardCapture(photoPath, NewPhotoTaskExitAction.Cancel)
        },
        onRetakeClick = {
            viewModel.discardCapture(photoPath, NewPhotoTaskExitAction.Retake)
        },
        onSaveClick = viewModel::save,
        onFormChanged = viewModel::clearError,
        saveState = saveState,
        readingState = readingState,
    )
}
