package com.picmorrow.feature.phototasks.presentation

import android.util.Log
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.performance.PerformanceMonitor
import com.picmorrow.core.performance.PerformanceTrace
import com.picmorrow.core.performance.TraceMetric
import com.picmorrow.core.performance.TraceName
import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabel
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabeler
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskUseCase
import com.picmorrow.feature.phototasks.domain.reading.SuggestionSource
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskRepository
import com.picmorrow.feature.phototasks.domain.usecase.SavePhotoTaskUseCase
import com.picmorrow.feature.phototasks.presentation.model.PhotoReadingUiState
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_save_failed
import com.picmorrow.resources.new_photo_task_title_required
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
import java.io.File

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

    @Test
    fun readingIsTimedWithItsLineCount() = runTest(dispatcher) {
        val performance = RecordingPerformanceMonitor()
        val viewModel = readingViewModel(performance = performance) {
            PhotoReading(
                imageAspectRatio = 1f,
                lines = listOf(
                    ReadTextLine("Pay rent", left = 0.1f, top = 0.1f, right = 0.9f, bottom = 0.2f),
                    ReadTextLine("by Friday", left = 0.1f, top = 0.3f, right = 0.9f, bottom = 0.4f),
                ),
            )
        }

        viewModel.readPhoto("/private/capture.jpg", chosenCategory = null)
        advanceUntilIdle()

        assertEquals(
            listOf("new ${TraceName.PhotoTextRead}", "start", "metric ${TraceMetric.TextLines}=2", "stop"),
            performance.calls,
        )
    }

    @Test
    fun readerFailureIsReportedAndTheTraceStillStops() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val crashReporter = RecordingCrashReporter()
            val performance = RecordingPerformanceMonitor()
            val failure = IllegalStateException("Unreadable")
            val viewModel = readingViewModel(crashReporter, performance) { throw failure }

            viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
            advanceUntilIdle()

            assertEquals(listOf<Throwable>(failure), crashReporter.nonFatals)
            assertEquals("stop", performance.calls.last())
        }
    }

    @Test
    fun failedSaveIsReportedAsNonFatal() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val crashReporter = RecordingCrashReporter()
            val failure = IllegalStateException("Storage full")
            val repository = RecordingRepository().apply { this.failure = failure }
            val viewModel = NewPhotoTaskViewModel(
                SavePhotoTaskUseCase(repository, FilePhotoChecker),
                RecordingPhotoStorage(),
                crashReporter = crashReporter,
            )

            viewModel.save(draft())
            advanceUntilIdle()

            assertEquals(listOf<Throwable>(failure), crashReporter.nonFatals)
        }
    }

    @Test
    fun failedCaptureDeletionIsReportedAsNonFatal() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val crashReporter = RecordingCrashReporter()
            val failure = IllegalStateException("Delete failed")
            val viewModel = NewPhotoTaskViewModel(
                SavePhotoTaskUseCase(RecordingRepository(), FilePhotoChecker),
                RecordingPhotoStorage().apply { deleteFailure = failure },
                crashReporter = crashReporter,
            )

            viewModel.discardCapture("/private/capture.jpg", NewPhotoTaskExitAction.Cancel)
            advanceUntilIdle()

            assertEquals(listOf<Throwable>(failure), crashReporter.nonFatals)
        }
    }

    @Test
    fun readingResultsAreLoggedWithoutTheText() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val analytics = RecordingAnalytics()
            val found = readingViewModel(analytics = analytics) { milkReading() }
            val empty = readingViewModel(analytics = analytics) { PhotoReading(1f, emptyList()) }
            val broken = readingViewModel(analytics = analytics) { throw IllegalStateException("Unreadable") }

            found.readPhoto("/private/a.jpg", TaskCategory.Buy)
            empty.readPhoto("/private/b.jpg", null)
            broken.readPhoto("/private/c.jpg", null)
            advanceUntilIdle()

            assertEquals(listOf("found", "nothing", "error"), analytics.events.map { it.params["result"] })
            assertEquals("1-5", analytics.events.first().params["lines"])
            assertTrue(analytics.events.all { it.name == "photo_text_read" })
        }
    }

    @Test
    fun savedTaskIsLoggedWithWhetherTheAiTitleWasKept() = runTest(dispatcher) {
        val analytics = RecordingAnalytics()
        val repository = RecordingRepository().apply { allowSave.complete(Unit) }
        val viewModel = readingViewModel(analytics = analytics, repository = repository) { milkReading() }
        viewModel.readPhoto("/private/a.jpg", TaskCategory.Buy)
        advanceUntilIdle()

        viewModel.save(draft().copy(category = TaskCategory.Buy, title = "Buy oat milk 1L", notes = ""))
        advanceUntilIdle()

        assertEquals(
            AnalyticsEvent.TaskCreated(
                category = "Buy",
                aiSuggested = true,
                aiTitleKept = true,
                hasReminder = true,
                hasNotes = false,
                deadlineSuggested = false,
            ),
            analytics.events.last(),
        )
    }

    @Test
    fun blankTitleFailedSaveAndDiscardAreLogged() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val analytics = RecordingAnalytics()
            val failing = RecordingRepository().apply { failure = IllegalStateException("Storage full") }
            val viewModel = newViewModel(failing, analytics = analytics)

            viewModel.save(draft().copy(title = " "))
            viewModel.save(draft())
            advanceUntilIdle()
            viewModel.discardCapture("/private/capture.jpg", NewPhotoTaskExitAction.Retake)
            advanceUntilIdle()

            assertEquals(
                listOf(
                    AnalyticsEvent.TaskTitleMissing,
                    AnalyticsEvent.TaskSaveFailed,
                    AnalyticsEvent.TaskDiscarded("retake"),
                ),
                analytics.events,
            )
        }
    }

    @Test
    fun photoWithoutTextIsTitledFromWhatItShows() = runTest(dispatcher) {
        val viewModel = readingViewModel(labeler = { listOf(PhotoLabel("Jacket", 0.9f)) }) {
            PhotoReading(imageAspectRatio = 0.75f, lines = emptyList())
        }

        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Collect)
        advanceUntilIdle()

        val state = viewModel.readingState.value as PhotoReadingUiState.Found
        assertEquals("Collect jacket", state.suggestion?.title)
        assertEquals(SuggestionSource.PhotoContent, state.suggestion?.source)
        assertTrue(state.reading.lines.isEmpty())
    }

    @Test
    fun unreadableTextStillLetsThePhotoSuggestATitle() = runTest(dispatcher) {
        val viewModel = readingViewModel(labeler = { listOf(PhotoLabel("Flowerpot", 0.8f)) }) { null }

        viewModel.readPhoto("/private/capture.jpg", chosenCategory = null)
        advanceUntilIdle()

        val state = viewModel.readingState.value as PhotoReadingUiState.Found
        assertEquals("Flowerpot", state.suggestion?.title)
    }

    @Test
    fun textWithoutRealWordsFallsBackToWhatThePhotoShows() = runTest(dispatcher) {
        val viewModel = readingViewModel(labeler = { listOf(PhotoLabel("Tap", 0.8f)) }) {
            PhotoReading(1f, listOf(ReadTextLine("-", left = 0.1f, top = 0.3f, right = 0.2f, bottom = 0.4f)))
        }

        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
        advanceUntilIdle()

        val state = viewModel.readingState.value as PhotoReadingUiState.Found
        assertEquals("Tap", state.suggestion?.title)
        assertEquals(1, state.reading.lines.size)
    }

    @Test
    fun photoWithUsefulTextIsNotLabelled() = runTest(dispatcher) {
        var labelled = 0
        val viewModel = readingViewModel(
            labeler = {
                labelled++
                listOf(PhotoLabel("Bottle", 0.9f))
            },
        ) { milkReading() }

        viewModel.readPhoto("/private/capture.jpg", TaskCategory.Buy)
        advanceUntilIdle()

        val state = viewModel.readingState.value as PhotoReadingUiState.Found
        assertEquals("Buy oat milk 1L", state.suggestion?.title)
        assertEquals(SuggestionSource.Text, state.suggestion?.source)
        assertEquals(0, labelled)
    }

    @Test
    fun labelingFailureIsReportedAndLeavesNothingFound() = runTest(dispatcher) {
        Mockito.mockStatic(Log::class.java).use {
            val crashReporter = RecordingCrashReporter()
            val failure = IllegalStateException("No model")
            val viewModel = readingViewModel(crashReporter = crashReporter, labeler = { throw failure }) {
                PhotoReading(1f, emptyList())
            }

            viewModel.readPhoto("/private/capture.jpg", TaskCategory.Remember)
            advanceUntilIdle()

            assertEquals(PhotoReadingUiState.NothingFound, viewModel.readingState.value)
            assertEquals(listOf<Throwable>(failure), crashReporter.nonFatals)
        }
    }

    @Test
    fun titleFromWhatThePhotoShowsIsLoggedWithItsSource() = runTest(dispatcher) {
        val analytics = RecordingAnalytics()
        val labelled = readingViewModel(analytics = analytics, labeler = { listOf(PhotoLabel("Plant", 0.9f)) }) {
            PhotoReading(1f, emptyList())
        }
        val read = readingViewModel(analytics = analytics) { milkReading() }

        labelled.readPhoto("/private/a.jpg", null)
        read.readPhoto("/private/b.jpg", TaskCategory.Buy)
        advanceUntilIdle()

        assertEquals(listOf("nothing", "found"), analytics.events.map { it.params["result"] })
        assertEquals(listOf("image", "text"), analytics.events.map { it.params["suggestion_source"] })
    }

    @Test
    fun readingWithADeadlineButNoWordsIsLogged() = runTest(dispatcher) {
        val analytics = RecordingAnalytics()
        val date = java.time.LocalDate.now().plusDays(30)
        val text = "Best before %02d/%02d/%d".format(date.dayOfMonth, date.monthValue, date.year)
        val viewModel = readingViewModel(analytics = analytics) {
            PhotoReading(1f, listOf(ReadTextLine(text, left = 0f, top = 0f, right = 1f, bottom = 0.1f)))
        }

        viewModel.readPhoto("/private/a.jpg", null)
        advanceUntilIdle()

        assertEquals("true", analytics.events.single().params["deadline_found"])
    }

    @Test
    fun taskSavedWithoutAReadingIsLoggedAsNotSuggested() = runTest(dispatcher) {
        val analytics = RecordingAnalytics()
        val repository = RecordingRepository().apply { allowSave.complete(Unit) }
        val viewModel = newViewModel(repository, analytics = analytics)

        viewModel.save(draft().copy(reminderAtMillis = null))
        advanceUntilIdle()

        assertEquals(
            AnalyticsEvent.TaskCreated(
                category = "Parking",
                aiSuggested = false,
                aiTitleKept = false,
                hasReminder = false,
                hasNotes = true,
                deadlineSuggested = false,
            ),
            analytics.events.single(),
        )
    }

    @Test
    fun readingWithoutWordsHasNoSuggestedCategory() = runTest(dispatcher) {
        val analytics = RecordingAnalytics()
        val viewModel = readingViewModel(analytics = analytics) {
            PhotoReading(1f, listOf(ReadTextLine("1234 5678", left = 0f, top = 0f, right = 1f, bottom = 0.1f)))
        }

        viewModel.readPhoto("/private/a.jpg", null)
        advanceUntilIdle()

        assertEquals("none", analytics.events.single().params["suggested_category"])
    }

    @Test
    fun editedAiTitleIsLoggedAsNotKept() = runTest(dispatcher) {
        val analytics = RecordingAnalytics()
        val repository = RecordingRepository().apply { allowSave.complete(Unit) }
        val viewModel = readingViewModel(analytics = analytics, repository = repository) { milkReading() }
        viewModel.readPhoto("/private/a.jpg", TaskCategory.Buy)
        advanceUntilIdle()

        viewModel.save(draft().copy(title = "Get milk on the way home"))
        advanceUntilIdle()

        val created = analytics.events.last()
        assertEquals("true", created.params["ai_suggested"])
        assertEquals("false", created.params["ai_title_kept"])
    }

    private fun milkReading() = PhotoReading(
        imageAspectRatio = 0.75f,
        lines = listOf(ReadTextLine("OAT MILK 1L", left = 0.1f, top = 0.3f, right = 0.9f, bottom = 0.4f)),
    )

    private class RecordingAnalytics : AnalyticsTracker {
        val events = mutableListOf<AnalyticsEvent>()

        override fun logEvent(event: AnalyticsEvent) {
            events += event
        }

        override fun logScreen(screenName: String) = Unit

        override fun setCollectionEnabled(enabled: Boolean) = Unit
    }

    @Suppress("LongParameterList") // Every collaborator has a default, so each test names only what it checks.
    private fun readingViewModel(
        crashReporter: CrashReporter = RecordingCrashReporter(),
        performance: PerformanceMonitor = RecordingPerformanceMonitor(),
        analytics: AnalyticsTracker = RecordingAnalytics(),
        repository: PhotoTaskRepository = RecordingRepository(),
        labeler: PhotoLabeler = PhotoLabeler { null },
        reader: PhotoTextReader,
    ) = NewPhotoTaskViewModel(
        SavePhotoTaskUseCase(repository, FilePhotoChecker),
        RecordingPhotoStorage(),
        reader,
        SuggestTaskUseCase(),
        crashReporter = crashReporter,
        performance = performance,
        analytics = analytics,
        photoLabeler = labeler,
    )

    private fun newViewModel(
        repository: PhotoTaskRepository,
        photoStorage: TaskPhotoStorage = RecordingPhotoStorage(),
        analytics: AnalyticsTracker = RecordingAnalytics(),
    ) = NewPhotoTaskViewModel(SavePhotoTaskUseCase(repository, FilePhotoChecker), photoStorage, analytics = analytics)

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
    private class RecordingCrashReporter : CrashReporter {
        val nonFatals = mutableListOf<Throwable>()

        override fun log(message: String) = Unit

        override fun recordNonFatal(throwable: Throwable) {
            nonFatals += throwable
        }

        override fun setCollectionEnabled(enabled: Boolean) = Unit
    }

    private class RecordingPerformanceMonitor : PerformanceMonitor {
        val calls = mutableListOf<String>()

        override fun createTrace(name: String): PerformanceTrace {
            calls += "new $name"
            return object : PerformanceTrace {
                override fun start() {
                    calls += "start"
                }

                override fun putMetric(name: String, value: Long) {
                    calls += "metric $name=$value"
                }

                override fun putAttribute(name: String, value: String) {
                    calls += "attribute $name=$value"
                }

                override fun stop() {
                    calls += "stop"
                }
            }
        }

        override fun setCollectionEnabled(enabled: Boolean) = Unit
    }
}

private val FilePhotoChecker = PhotoFileChecker { path -> File(path).isFile }
