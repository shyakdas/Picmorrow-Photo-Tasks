package com.picmorrow

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import com.picmorrow.feature.appupdate.domain.CheckForceUpdateUseCase
import com.picmorrow.feature.appupdate.domain.InstalledAppInfo
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskStatusRepository
import com.picmorrow.feature.phototasks.domain.usecase.HasPhotoTasksUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noTasksOpensIntroduction() = runTest(dispatcher) {
        val viewModel = createViewModel(hasTasks = false)

        assertEquals(MainUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(MainUiState.Introduction, viewModel.uiState.value)
    }

    @Test
    fun existingTasksOpenHome() = runTest(dispatcher) {
        val viewModel = createViewModel(hasTasks = true)

        advanceUntilIdle()

        assertEquals(MainUiState.Home, viewModel.uiState.value)
    }

    @Test
    fun databaseFailureFallsBackToIntroduction() = runTest(dispatcher) {
        val repository = PhotoTaskStatusRepository { error("Database unavailable") }
        val viewModel = mainViewModel(repository)

        advanceUntilIdle()

        assertEquals(MainUiState.Introduction, viewModel.uiState.value)
    }

    @Test
    fun remainsLoadingWhileDatabaseQueryIsSuspended() = runTest(dispatcher) {
        val queryResult = CompletableDeferred<Boolean>()
        val repository = PhotoTaskStatusRepository {
            queryResult.await()
        }
        val viewModel = mainViewModel(repository)

        dispatcher.scheduler.runCurrent()
        assertEquals(MainUiState.Loading, viewModel.uiState.value)
        queryResult.complete(true)
        advanceUntilIdle()

        assertEquals(MainUiState.Home, viewModel.uiState.value)
    }

    @Test
    fun suspendedDatabaseFailureFallsBackToIntroduction() = runTest(dispatcher) {
        val queryResult = CompletableDeferred<Boolean>()
        val repository = PhotoTaskStatusRepository { queryResult.await() }
        val viewModel = mainViewModel(repository)

        dispatcher.scheduler.runCurrent()
        queryResult.completeExceptionally(IllegalStateException("Database unavailable"))
        advanceUntilIdle()

        assertEquals(MainUiState.Introduction, viewModel.uiState.value)
    }

    @Test
    fun tooOldBuildShowsUpdateRequiredInsteadOfHome() = runTest(dispatcher) {
        val flags = FakeFlags(minimumVersionCode = 10L)
        val viewModel = mainViewModel(PhotoTaskStatusRepository { true }, flags)

        advanceUntilIdle()

        assertEquals(UpdateRequiredOnAndroid, viewModel.uiState.value)
    }

    @Test
    fun minimumRaisedByTheRefreshBlocksTheApp() = runTest(dispatcher) {
        val flags = FakeFlags(minimumVersionCode = 0L, minimumAfterRefresh = 10L)
        val viewModel = mainViewModel(PhotoTaskStatusRepository { true }, flags)

        advanceUntilIdle()

        assertEquals(1, flags.refreshCount)
        assertEquals(UpdateRequiredOnAndroid, viewModel.uiState.value)
    }

    @Test
    fun minimumLoweredByTheRefreshOpensTheStartScreen() = runTest(dispatcher) {
        val flags = FakeFlags(minimumVersionCode = 10L, minimumAfterRefresh = 0L)
        val viewModel = mainViewModel(PhotoTaskStatusRepository { false }, flags)

        advanceUntilIdle()

        assertEquals(MainUiState.Introduction, viewModel.uiState.value)
    }

    @Test
    fun failedRefreshKeepsTheStartScreen() = runTest(dispatcher) {
        val flags = FakeFlags(refreshFailure = IllegalStateException("Offline"))
        val viewModel = mainViewModel(PhotoTaskStatusRepository { true }, flags)

        advanceUntilIdle()

        assertEquals(MainUiState.Home, viewModel.uiState.value)
    }

    @Test
    fun cancelledRefreshStopsWithoutRecheckingTheUpdate() = runTest(dispatcher) {
        val flags = FakeFlags(minimumAfterRefresh = 10L, refreshFailure = CancellationException("Screen closed"))
        val viewModel = mainViewModel(PhotoTaskStatusRepository { true }, flags)

        advanceUntilIdle()

        assertEquals(MainUiState.Home, viewModel.uiState.value)
    }

    @Test
    fun forceUpdateIsLoggedOnceWhenShownAndWhenTapped() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        val flags = FakeFlags(minimumVersionCode = 10L, minimumAfterRefresh = 10L)
        val viewModel = mainViewModel(PhotoTaskStatusRepository { true }, flags, analytics)

        advanceUntilIdle()
        viewModel.onForceUpdateTapped()

        assertEquals(
            listOf<AnalyticsEvent>(AnalyticsEvent.ForceUpdateShown, AnalyticsEvent.ForceUpdateTapped),
            analytics.events,
        )
    }

    @Test
    fun supportedBuildLogsNothing() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        mainViewModel(PhotoTaskStatusRepository { true }, analytics = analytics)

        advanceUntilIdle()

        assertTrue(analytics.events.isEmpty())
    }

    private fun createViewModel(hasTasks: Boolean): MainViewModel =
        mainViewModel(PhotoTaskStatusRepository { hasTasks })

    private fun mainViewModel(
        repository: PhotoTaskStatusRepository,
        flags: FakeFlags = FakeFlags(),
        analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    ) = MainViewModel(
        hasPhotoTasks = HasPhotoTasksUseCase(repository),
        checkForceUpdate = CheckForceUpdateUseCase(flags, InstalledAppInfo.android(versionCode = 5)),
        featureFlags = flags,
        analytics = analytics,
    )

    private class FakeFlags(
        private var minimumVersionCode: Long = 0L,
        private val minimumAfterRefresh: Long? = null,
        private val refreshFailure: Exception? = null,
    ) : FeatureFlags {
        var refreshCount = 0

        override fun isEnabled(flag: FeatureFlag): Boolean = flag.defaultValue

        override fun number(setting: RemoteNumber): Long = minimumVersionCode

        override fun text(setting: RemoteText): String = setting.defaultValue

        override suspend fun refresh() {
            refreshCount++
            minimumAfterRefresh?.let { minimumVersionCode = it }
            refreshFailure?.let { throw it }
        }
    }

    private companion object {
        val UpdateRequiredOnAndroid = MainUiState.UpdateRequired(RemoteText.StoreUrlAndroid.defaultValue)
    }
}
