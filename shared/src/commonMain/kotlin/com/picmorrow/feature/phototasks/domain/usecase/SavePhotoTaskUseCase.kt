package com.picmorrow.feature.phototasks.domain.usecase

import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskRepository

class SavePhotoTaskUseCase(
    private val repository: PhotoTaskRepository,
    private val photoFileChecker: PhotoFileChecker,
) {
    suspend operator fun invoke(draft: PhotoTaskDraft): Long {
        require(draft.title.isNotBlank()) { "A title is required" }
        require(photoFileChecker.isFile(draft.photoPath)) { "The captured photo is unavailable" }

        return repository.savePhotoTask(
            draft.copy(
                title = draft.title.trim(),
                notes = draft.notes.trim(),
            ),
        )
    }
}
