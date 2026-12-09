package com.picmorrow.feature.settings.presentation

import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.core.performance.NoOpPerformanceMonitor
import com.picmorrow.core.privacy.TelemetryConsent
import com.picmorrow.feature.settings.domain.model.DataSharing
import com.picmorrow.feature.settings.domain.repository.DataSharingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class PrivacySettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val analytics = RecordingAnalyticsTracker()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheStoredChoice() = runTest(dispatcher) {
        val viewModel = viewModel(FakeRepository(DataSharing(usageData = false, crashReports = true)))
        backgroundScope.launch { viewModel.dataSharing.collect {} }

        advanceUntilIdle()

        assertEquals(DataSharing(usageData = false, crashReports = true), viewModel.dataSharing.value)
    }

    @Test
    fun turningUsageDataOffSavesItAndStopsAnalytics() = runTest(dispatcher) {
        val repository = FakeRepository()
        val viewModel = viewModel(repository)

        viewModel.setUsageData(false)
        advanceUntilIdle()

        assertEquals(DataSharing(usageData = false, crashReports = true), repository.state.value)
        assertEquals(false, analytics.collectionEnabled)
    }

    @Test
    fun turningCrashReportsOffSavesIt() = runTest(dispatcher) {
        val repository = FakeRepository()
        val viewModel = viewModel(repository)

        viewModel.setCrashReports(false)
        advanceUntilIdle()

        assertEquals(DataSharing(usageData = true, crashReports = false), repository.state.value)
        assertEquals(true, analytics.collectionEnabled)
    }

    @Test
    fun aFailedSaveLeavesCollectionUntouched() = runTest(dispatcher) {
        val viewModel = viewModel(FakeRepository(failure = IllegalStateException("Disk full")))

        viewModel.setUsageData(false)
        advanceUntilIdle()

        assertEquals(null, analytics.collectionEnabled)
    }

    @Test
    fun aCancelledSaveLeavesCollectionUntouched() = runTest(dispatcher) {
        val viewModel = viewModel(FakeRepository(failure = CancellationException("Screen closed")))

        viewModel.setCrashReports(false)
        advanceUntilIdle()

        assertEquals(null, analytics.collectionEnabled)
    }

    private fun viewModel(repository: DataSharingRepository) = PrivacySettingsViewModel(
        repository = repository,
        consent = TelemetryConsent(analytics, NoOpCrashReporter, NoOpPerformanceMonitor),
    )

    private class FakeRepository(
        initial: DataSharing = DataSharing(),
        private val failure: Exception? = null,
    ) : DataSharingRepository {
        val state = MutableStateFlow(initial)
        override val dataSharing = state

        override suspend fun setUsageData(enabled: Boolean) {
            failure?.let { throw it }
            state.update { it.copy(usageData = enabled) }
        }

        override suspend fun setCrashReports(enabled: Boolean) {
            failure?.let { throw it }
            state.update { it.copy(crashReports = enabled) }
        }
    }
}
