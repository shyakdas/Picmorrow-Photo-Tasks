package com.picmorrow.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.feature.settings.domain.model.AppThemeMode
import com.picmorrow.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.picmorrow.feature.settings.domain.usecase.SetThemeModeUseCase
import com.picmorrow.feature.settings.presentation.model.ThemeSettingsUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeSettingsViewModel(
    observeThemeModeUseCase: ObserveThemeModeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {
    val uiState =
        observeThemeModeUseCase()
            .map { themeMode -> ThemeSettingsUiState(selectedThemeMode = themeMode) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(StopTimeoutMillis),
                initialValue = ThemeSettingsUiState(),
            )

    fun setThemeMode(themeMode: AppThemeMode) {
        analytics.logEvent(AnalyticsEvent.ThemeChanged(mode = themeMode.name.lowercase()))
        viewModelScope.launch {
            setThemeModeUseCase(themeMode)
        }
    }

    private companion object {
        const val StopTimeoutMillis = 5_000L
    }
}
