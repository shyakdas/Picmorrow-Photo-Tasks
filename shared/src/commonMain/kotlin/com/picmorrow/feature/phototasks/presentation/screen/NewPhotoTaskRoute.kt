package com.picmorrow.feature.phototasks.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.picmorrow.feature.phototasks.presentation.NewPhotoTaskExitAction
import com.picmorrow.feature.phototasks.presentation.NewPhotoTaskViewModel
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("DEPRECATION") // BackHandler: its navigationevent replacement is not on every target yet.
@Composable
fun NewPhotoTaskRoute(
    photoPath: String,
    selectedCategory: PhotoTaskCategory,
    onCancelClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onSaved: () -> Unit,
) {
    val viewModel: NewPhotoTaskViewModel = koinViewModel()
    val saveState by viewModel.uiState.collectAsStateWithLifecycle()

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
    BackHandler(enabled = !saveState.isSaving && !saveState.isSaved) {
        viewModel.discardCapture(photoPath, NewPhotoTaskExitAction.Cancel)
    }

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
    )
}
