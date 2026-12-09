package com.picmorrow.feature.settings.presentation

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import com.picmorrow.feature.settings.domain.usecase.FakeThemePreferenceRepository
import com.picmorrow.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.picmorrow.feature.settings.domain.usecase.SetThemeModeUseCase
import com.picmorrow.feature.settings.presentation.model.ThemeSettingsUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ThemeSettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startsWithSystemThemeBeforeAnyValueArrives() {
        val viewModel = viewModel(FakeThemePreferenceRepository(AppThemeMode.Dark))

        assertEquals(ThemeSettingsUiState(), viewModel.uiState.value)
        assertEquals(AppThemeMode.System, viewModel.uiState.value.selectedThemeMode)
    }

    @Test
    fun uiStateReflectsStoredThemeWhileSubscribed() = runTest(dispatcher) {
        val repository = FakeThemePreferenceRepository(AppThemeMode.Dark)
        val viewModel = viewModel(repository)
        val collector = backgroundScope.launch { viewModel.uiState.collect {} }

        advanceUntilIdle()
        assertEquals(AppThemeMode.Dark, viewModel.uiState.value.selectedThemeMode)

        repository.themeMode.value = AppThemeMode.Light
        advanceUntilIdle()
        assertEquals(AppThemeMode.Light, viewModel.uiState.value.selectedThemeMode)

        collector.cancel()
    }

    @Test
    fun setThemeModePersistsSelectionAndUpdatesState() = runTest(dispatcher) {
        val repository = FakeThemePreferenceRepository()
        val viewModel = viewModel(repository)
        backgroundScope.launch { viewModel.uiState.collect {} }

        viewModel.setThemeMode(AppThemeMode.Dark)
        advanceUntilIdle()

        assertEquals(listOf(AppThemeMode.Dark), repository.writes)
        assertEquals(AppThemeMode.Dark, viewModel.uiState.value.selectedThemeMode)
    }

    @Test
    fun themeChangeIsLogged() = runTest(dispatcher) {
        val analytics = RecordingAnalyticsTracker()
        val viewModel = viewModel(FakeThemePreferenceRepository(), analytics)

        viewModel.setThemeMode(AppThemeMode.Dark)

        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.ThemeChanged(mode = "dark")), analytics.events)
    }

    private fun viewModel(
        repository: FakeThemePreferenceRepository,
        analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    ) = ThemeSettingsViewModel(
        observeThemeModeUseCase = ObserveThemeModeUseCase(repository),
        setThemeModeUseCase = SetThemeModeUseCase(repository),
        analytics = analytics,
    )
}
