package com.picmorrow.feature.home.presentation

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.crash.RecordingCrashReporter
import com.picmorrow.feature.home.domain.repository.AiIntroRepository
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun viewModelStartsWithLoadingState() {
        val viewModel = HomeViewModel(FakeListingRepository(), FakeAiIntroRepository(seen = true))

        assertTrue(viewModel.contentState.value.isLoading)
    }

    @Test
    fun emptyRepositoryShowsEmptyContentAfterLoading() = runTest(dispatcher) {
        val viewModel = HomeViewModel(FakeListingRepository(), FakeAiIntroRepository(seen = true))
        assertTrue(viewModel.contentState.value.isLoading)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.contentState.collect {} }

        advanceUntilIdle()

        assertFalse(viewModel.contentState.value.isLoading)
        assertEquals(emptyList<PhotoTask>(), viewModel.contentState.value.activeTasks)
        assertEquals(emptyList<PhotoTask>(), viewModel.contentState.value.completedTasks)
    }

    @Test
    fun observesTasksAndCompletesSelectedTask() = runTest(dispatcher) {
        val repository = FakeListingRepository()
        val viewModel = HomeViewModel(repository, FakeAiIntroRepository(seen = true))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.contentState.collect {} }
        val task = PhotoTask(7, "/photo.jpg", TaskCategory.Parking, "Find car", "B2", null, null)

        repository.active.value = listOf(task)
        advanceUntilIdle()
        assertEquals(listOf(task), viewModel.contentState.value.activeTasks)

        viewModel.complete(task.id)
        advanceUntilIdle()
        assertEquals(task.id, repository.completedId)
        assertTrue(repository.completedAtMillis > 0)

        repository.active.value = emptyList()
        repository.completed.value = listOf(task.copy(completedAtMillis = repository.completedAtMillis))
        advanceUntilIdle()
        assertEquals(emptyList<PhotoTask>(), viewModel.contentState.value.activeTasks)
        assertEquals(task.id, viewModel.contentState.value.completedTasks.single().id)
    }

    @Test
    fun completionFailureDoesNotCrash() = runTest(dispatcher) {
        val repository = FakeListingRepository(completionError = IllegalStateException("Database unavailable"))
        val viewModel = HomeViewModel(repository, FakeAiIntroRepository(seen = true))

        viewModel.complete(7)
        advanceUntilIdle()

        assertEquals(null, repository.completedId)
    }

    @Test
    fun aiIntroShowsOnceWhenNotSeenYet() = runTest(dispatcher) {
        val aiIntro = FakeAiIntroRepository(seen = false)
        val viewModel = HomeViewModel(FakeListingRepository(), aiIntro)
        assertFalse(viewModel.aiIntroVisible.value)

        advanceUntilIdle()
        assertTrue(viewModel.aiIntroVisible.value)

        viewModel.dismissAiIntro()
        assertFalse(viewModel.aiIntroVisible.value)
        advanceUntilIdle()
        assertTrue(aiIntro.seen.value)
    }

    @Test
    fun aiIntroStaysHiddenOnceSeen() = runTest(dispatcher) {
        val viewModel = HomeViewModel(FakeListingRepository(), FakeAiIntroRepository(seen = true))

        advanceUntilIdle()

        assertFalse(viewModel.aiIntroVisible.value)
    }

    @Test
    fun aiBadgeReopensTheIntro() = runTest(dispatcher) {
        val viewModel = HomeViewModel(FakeListingRepository(), FakeAiIntroRepository(seen = true))
        advanceUntilIdle()

        viewModel.showAiIntro()
        assertTrue(viewModel.aiIntroVisible.value)

        viewModel.dismissAiIntro()
        advanceUntilIdle()
        assertFalse(viewModel.aiIntroVisible.value)
    }

    @Test
    fun logsAiIntroCompletionAndPermissionEvents() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        val repository = FakeListingRepository()
        val viewModel = HomeViewModel(repository, FakeAiIntroRepository(seen = false), analytics)
        advanceUntilIdle()

        viewModel.dismissAiIntro()
        viewModel.showAiIntro()
        viewModel.onNotificationPermissionResult(granted = false)
        viewModel.complete(7)
        advanceUntilIdle()

        assertEquals(
            listOf<AnalyticsEvent>(
                AnalyticsEvent.AiIntroShown(trigger = "auto"),
                AnalyticsEvent.AiIntroDismissed,
                AnalyticsEvent.AiIntroShown(trigger = "badge"),
                AnalyticsEvent.NotificationPermissionResult(granted = false),
                AnalyticsEvent.TaskCompleted(source = AnalyticsEvent.Source.Home),
            ),
            analytics.events,
        )
    }

    @Test
    fun completingATaskIsAReviewMoment() = runTest(dispatcher) {
        var moments = 0
        val viewModel = HomeViewModel(
            FakeListingRepository(),
            FakeAiIntroRepository(seen = true),
            reviewMoments = { moments++ },
        )

        viewModel.complete(7)
        advanceUntilIdle()

        assertEquals(1, moments)
    }

    @Test
    fun failedCompletionIsLoggedAsFailureAndReportedToCrashlytics() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        val crashReporter = RecordingCrashReporter()
        val error = IllegalStateException("Database unavailable")
        val viewModel = HomeViewModel(
            FakeListingRepository(completionError = error),
            FakeAiIntroRepository(seen = true),
            analytics,
            crashReporter = crashReporter,
        )

        viewModel.complete(7)
        advanceUntilIdle()

        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.TaskCompleteFailed(reason = "failed")), analytics.events)
        assertEquals(listOf<Throwable>(error), crashReporter.nonFatals)
    }

    @Test
    fun unreadableAiFlagIsReportedToCrashlytics() = runTest(dispatcher) {
        val crashReporter = RecordingCrashReporter()
        val error = IllegalStateException("Corrupt settings")
        HomeViewModel(
            FakeListingRepository(),
            FakeAiIntroRepository(seen = false, readError = error),
            crashReporter = crashReporter,
        )

        advanceUntilIdle()

        assertEquals(listOf<Throwable>(error), crashReporter.nonFatals)
    }

    @Test
    fun unreadableAiFlagKeepsTheIntroHidden() = runTest(dispatcher) {
        val aiIntro = FakeAiIntroRepository(seen = false, readError = IllegalStateException("Corrupt settings"))
        val viewModel = HomeViewModel(FakeListingRepository(), aiIntro)

        advanceUntilIdle()

        assertFalse(viewModel.aiIntroVisible.value)
    }

    @Test
    fun failingToSaveAiFlagDoesNotCrash() = runTest(dispatcher) {
        val aiIntro = FakeAiIntroRepository(seen = false, writeError = IllegalStateException("Disk full"))
        val viewModel = HomeViewModel(FakeListingRepository(), aiIntro)
        advanceUntilIdle()

        viewModel.dismissAiIntro()
        advanceUntilIdle()

        assertFalse(viewModel.aiIntroVisible.value)
        assertFalse(aiIntro.seen.value)
    }

    private class FakeAiIntroRepository(
        seen: Boolean,
        private val readError: Throwable? = null,
        private val writeError: Throwable? = null,
    ) : AiIntroRepository {
        val seen = MutableStateFlow(seen)

        override val introSeen: Flow<Boolean> = flow {
            readError?.let { throw it }
            emit(this@FakeAiIntroRepository.seen.value)
        }

        override suspend fun markIntroSeen() {
            writeError?.let { throw it }
            seen.value = true
        }
    }

    private class FakeListingRepository(
        private val completionError: Throwable? = null,
    ) : PhotoTaskListingRepository {
        val active = MutableStateFlow<List<PhotoTask>>(emptyList())
        val completed = MutableStateFlow<List<PhotoTask>>(emptyList())
        var completedId: Long? = null
        var completedAtMillis: Long = 0

        override fun observeActive(): Flow<List<PhotoTask>> = active

        override fun observeCompleted(): Flow<List<PhotoTask>> = completed

        override suspend fun complete(id: Long, completedAtMillis: Long) {
            completionError?.let { throw it }
            completedId = id
            this.completedAtMillis = completedAtMillis
        }
    }
}
