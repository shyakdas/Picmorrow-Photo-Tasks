package com.picmorrow.feature.settings.domain.usecase

import com.picmorrow.feature.settings.domain.model.AppThemeMode
import com.picmorrow.feature.settings.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeThemePreferenceRepository(
    initial: AppThemeMode = AppThemeMode.System,
) : ThemePreferenceRepository {
    override val themeMode = MutableStateFlow(initial)
    val writes = mutableListOf<AppThemeMode>()

    override suspend fun setThemeMode(themeMode: AppThemeMode) {
        writes += themeMode
        this.themeMode.value = themeMode
    }
}
