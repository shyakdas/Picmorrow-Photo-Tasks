package com.picmorrow.feature.phototasks.domain.usecase

import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class SavePhotoTaskUseCaseTest {
    private val photoPath = "/photos/photo.jpg"
    private val existingPhoto = PhotoFileChecker { it == photoPath }

    @Test
    fun savesPhotoMetadataAndTrimsText() = runTest {
        val repository = FakePhotoTaskRepository()
        val draft = PhotoTaskDraft(photoPath, TaskCategory.Parking, "  Find car  ", "  Level 2  ", 1234L)

        val id = SavePhotoTaskUseCase(repository, existingPhoto)(draft)

        assertEquals(42L, id)
        assertEquals(draft.copy(title = "Find car", notes = "Level 2"), repository.savedDraft)
    }

    @Test
    fun rejectsBlankTitleWithoutWriting() = runTest {
        val repository = FakePhotoTaskRepository()
        val draft = PhotoTaskDraft(photoPath, TaskCategory.Buy, "   ", "", null)

        assertFailsWith<IllegalArgumentException> {
            SavePhotoTaskUseCase(repository, existingPhoto)(draft)
        }
        assertNull(repository.savedDraft)
    }

    @Test
    fun rejectsMissingPhotoWithoutWriting() = runTest {
        val repository = FakePhotoTaskRepository()
        val draft = PhotoTaskDraft("/missing/photo.jpg", TaskCategory.Remember, "Remember code", "", null)

        assertFailsWith<IllegalArgumentException> {
            SavePhotoTaskUseCase(repository, existingPhoto)(draft)
        }
        assertNull(repository.savedDraft)
    }

    private class FakePhotoTaskRepository : PhotoTaskRepository {
        var savedDraft: PhotoTaskDraft? = null

        override suspend fun savePhotoTask(draft: PhotoTaskDraft): Long {
            savedDraft = draft
            return 42L
        }
    }
}
