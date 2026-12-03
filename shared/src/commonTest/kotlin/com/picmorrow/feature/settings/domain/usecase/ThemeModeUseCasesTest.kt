package com.picmorrow.feature.settings.domain.usecase

import com.picmorrow.feature.settings.domain.model.AppThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeModeUseCasesTest {
    @Test
    fun observeThemeModeEmitsRepositoryValue() = runTest {
        val repository = FakeThemePreferenceRepository(AppThemeMode.Dark)

        assertEquals(AppThemeMode.Dark, ObserveThemeModeUseCase(repository)().first())
    }

    @Test
    fun observeThemeModeFollowsRepositoryChanges() = runTest {
        val repository = FakeThemePreferenceRepository()
        val observe = ObserveThemeModeUseCase(repository)

        repository.themeMode.value = AppThemeMode.Light

        assertEquals(AppThemeMode.Light, observe().first())
    }

    @Test
    fun setThemeModeWritesToRepository() = runTest {
        val repository = FakeThemePreferenceRepository()

        SetThemeModeUseCase(repository)(AppThemeMode.Light)
        SetThemeModeUseCase(repository)(AppThemeMode.System)

        assertEquals(listOf(AppThemeMode.Light, AppThemeMode.System), repository.writes)
    }
}
