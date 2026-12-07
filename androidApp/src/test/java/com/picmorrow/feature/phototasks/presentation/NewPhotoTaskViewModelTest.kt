package com.picmorrow.feature.phototasks.presentation

import android.util.Log
import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskUseCase
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskRepository
import com.picmorrow.feature.phototasks.domain.usecase.SavePhotoTaskUseCase
import com.picmorrow.feature.phototasks.presentation.model.PhotoReadingUiState
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_save_failed
import com.picmorrow.resources.new_photo_task_title_required
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito

@OptIn(ExperimentalCoroutinesApi::class)
class NewPhotoTaskViewModelTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun blankTitleShowsErrorAndDoesNotSave() {
        val repository = RecordingRepository()
        val viewModel = newViewModel(repository)

        viewModel.save(draft().copy(title = "  "))

        assertEquals(Res.string.new_photo_task_title_required, viewModel.uiState.value.errorMessageRes)
        assertFalse(viewModel.uiState.value.isSaving)
        assertEquals(null, repository.savedDraft)

        viewModel.clearError()
        assertEquals(null, viewModel.uiState.value.errorMessageRes)
    }

    @Test
    fun saveShowsProgressThenSuccessAndIgnoresRepeatedTaps() = runTest(dispatcher) {
        val repository = RecordingRepository()
        val viewModel = newViewModel(repository)
        val draft = draft()

        viewModel.save(draft)
        viewModel.save(draft)
        assertTrue(viewModel.uiState.value.isSaving)
        runCurrent()
        assertEquals(1, repository.saveCount)

        repository.allowSave.complete(Unit)
        advanceUntilIdle()
        assertEquals(draft, repository.savedDraft)
        assertTrue(viewModel.uiState.value.isSaved)
        assertFalse(viewModel.uiState.value.isSaving)

        viewModel.save(draft)
        advanceUntilIdle()
        assertEquals(1, repository.saveCount)
    }

    @Test
    fun failedSaveShowsErrorAndCanRetry() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val repository = RecordingRepository().apply { failure = IllegalStateException("Storage full") }
            val viewModel = newViewModel(repository)
            val draft = draft()

            viewModel.save(draft)
            advanceUntilIdle()
            assertEquals(Res.string.new_photo_task_save_failed, viewModel.uiState.value.errorMessageRes)
            assertFalse(viewModel.uiState.value.isSaving)
            assertFalse(viewModel.uiState.value.isSaved)

            repository.failure = null
            repository.allowSave.complete(Unit)
            viewModel.clearError()
            viewModel.save(draft)
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.isSaved)
            assertEquals(2, repository.saveCount)
        }
    }

    @Test
    fun cancellationIsNotReportedAsSaveFailure() = runTest(dispatcher) {
        val repository = RecordingRepository().apply { failure = CancellationException("Screen closed") }
        val viewModel = newViewModel(repository)

        viewModel.save(draft())
        advanceUntilIdle()

        assertEquals(1, repository.saveCount)
        assertEquals(null, viewModel.uiState.value.errorMessageRes)
        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun viewModelStartsUnsaved() {
        val useCase = SavePhotoTaskUseCase(RecordingRepository(), FilePhotoChecker)

        val viewModel = NewPhotoTaskViewModel(useCase, RecordingPhotoStorage())

        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun cancelDeletesCaptureBeforeRequestingExit() = runTest(dispatcher) {
        val photoStorage = RecordingPhotoStorage()
        val viewModel = newViewModel(RecordingRepository(), photoStorage)

        viewModel.discardCapture("/private/capture.jpg", NewPhotoTaskExitAction.Cancel)
        advanceUntilIdle()

        assertEquals(listOf("/private/capture.jpg"), photoStorage.deletedPaths)
        assertEquals(
            NewPhotoTaskExitAction.Cancel,
            withTimeout(1_000) { viewModel.exitActions.first() },
        )
    }

    @Test
    fun failedCaptureDeletionStillRequestsRetakeExit() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val photoStorage = RecordingPhotoStorage().apply {
                deleteFailure = IllegalStateException("Delete failed")
            }
            val viewModel = newViewModel(RecordingRepository(), photoStorage)

            viewModel.discardCapture("/private/capture.jpg", NewPhotoTaskExitAction.Retake)
            advanceUntilIdle()

            assertEquals(
                NewPhotoTaskExitAction.Retake,
                withTimeout(1_000) { viewModel.exitActions.first() },
            )
        }
    }

    @Test
    fun discardIsIgnoredWhileCaptureIsBeingSaved() = runTest(dispatcher) {
        val repository = RecordingRepository()
        val photoStorage = RecordingPhotoStorage()
        val viewModel = newViewModel(repository, photoStorage)

        viewModel.save(draft())
        viewModel.discardCapture("/private/capture.jpg", NewPhotoTaskExitAction.Cancel)
        runCurrent()

        assertTrue(photoStorage.deletedPaths.isEmpty())
        repository.allowSave.complete(Unit)
        advanceUntilIdle()
    }

    @Test
    fun readingPhotoSuggestsTitleFromItsText() = runTest(dispatcher) {
        val reading = PhotoReading(
            imageAspectRatio = 0.75f,
            lines = listOf(ReadTextLine("OAT MILK 1L", left = 0.1f, top = 0.3f, right = 0.9f, bottom = 0.4f)),
        )
        val viewModel = readingViewModel { reading }

        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Buy)
        assertEquals(PhotoReadingUiState.Reading, viewModel.readingState.value)
        advanceUntilIdle()

        val state = viewModel.readingState.value as PhotoReadingUiState.Found
        assertEquals("Buy oat milk 1L", state.suggestion?.title)
    }

    @Test
    fun photoWithoutTextReportsNothingFound() = runTest(dispatcher) {
        val viewModel = readingViewModel { PhotoReading(imageAspectRatio = 1f, lines = emptyList()) }

        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
        advanceUntilIdle()

        assertEquals(PhotoReadingUiState.NothingFound, viewModel.readingState.value)
    }

    @Test
    fun unreadablePhotoReportsNothingFoundAndIsReadOnlyOnce() = runTest(dispatcher) {
        var reads = 0
        val viewModel = readingViewModel {
            reads++
            null
        }

        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
        advanceUntilIdle()

        assertEquals(PhotoReadingUiState.NothingFound, viewModel.readingState.value)
        assertEquals(1, reads)
    }

    @Test
    fun aNewPhotoIsReadAgain() = runTest(dispatcher) {
        val readPaths = mutableListOf<String>()
        val viewModel = readingViewModel { path ->
            readPaths += path
            PhotoReading(
                imageAspectRatio = 1f,
                lines = listOf(ReadTextLine("Water the plants", left = 0.1f, top = 0.3f, right = 0.9f, bottom = 0.4f)),
            )
        }

        viewModel.readPhoto("/private/first.jpg", chosenCategory = null)
        advanceUntilIdle()
        viewModel.readPhoto("/private/second.jpg", chosenCategory = null)
        advanceUntilIdle()

        assertEquals(listOf("/private/first.jpg", "/private/second.jpg"), readPaths)
        val state = viewModel.readingState.value as PhotoReadingUiState.Found
        assertEquals("Water the plants", state.suggestion?.title)
    }

    @Test
    fun readerFailureReportsNothingFound() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val viewModel = readingViewModel { throw IllegalStateException("Unreadable") }

            viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
            advanceUntilIdle()

            assertEquals(PhotoReadingUiState.NothingFound, viewModel.readingState.value)
        }
    }

    private fun readingViewModel(reader: PhotoTextReader) = NewPhotoTaskViewModel(
        SavePhotoTaskUseCase(RecordingRepository(), FilePhotoChecker),
        RecordingPhotoStorage(),
        reader,
        SuggestTaskUseCase(),
    )

    private fun newViewModel(
        repository: PhotoTaskRepository,
        photoStorage: TaskPhotoStorage = RecordingPhotoStorage(),
    ) = NewPhotoTaskViewModel(SavePhotoTaskUseCase(repository, FilePhotoChecker), photoStorage)

    private fun draft(): PhotoTaskDraft {
        val photo = File(temporaryFolder.root, "capture.jpg").apply { writeBytes(byteArrayOf(1)) }
        return PhotoTaskDraft(photo.absolutePath, TaskCategory.Parking, "Find car", "Level 2", 1234L)
    }

    private class RecordingRepository : PhotoTaskRepository {
        val allowSave = CompletableDeferred<Unit>()
        var savedDraft: PhotoTaskDraft? = null
        var saveCount = 0
        var failure: Exception? = null

        override suspend fun savePhotoTask(draft: PhotoTaskDraft): Long {
            saveCount++
            failure?.let { throw it }
            allowSave.await()
            savedDraft = draft
            return 42L
        }
    }

    private class RecordingPhotoStorage : TaskPhotoStorage {
        val deletedPaths = mutableListOf<String>()
        var deleteFailure: Exception? = null

        override suspend fun saveToGallery(photoPath: String) = Unit

        override suspend fun deleteLocalPhoto(photoPath: String) {
            deletedPaths += photoPath
            deleteFailure?.let { throw it }
        }
    }
}

private val FilePhotoChecker = PhotoFileChecker { path -> File(path).isFile }
