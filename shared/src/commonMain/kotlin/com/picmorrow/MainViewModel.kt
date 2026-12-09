package com.picmorrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.feature.appupdate.domain.CheckForceUpdateUseCase
import com.picmorrow.feature.phototasks.domain.usecase.HasPhotoTasksUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Picks the first screen. A build that Remote Config marks as too old gets [MainUiState.UpdateRequired]
 * instead: checked first with the values already on the device, then again once fresh values arrive.
 */
class MainViewModel(
    private val hasPhotoTasks: HasPhotoTasksUseCase,
    private val checkForceUpdate: CheckForceUpdateUseCase,
    private val featureFlags: FeatureFlags,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val startScreen =
                runCatching { hasPhotoTasks() }
                    .fold(
                        onSuccess = { hasTasks ->
                            if (hasTasks) MainUiState.Home else MainUiState.Introduction
                        },
                        onFailure = { MainUiState.Introduction },
                    )
            showScreen(updateRequiredOr(startScreen))
            refreshRemoteSettings()
            showScreen(updateRequiredOr(startScreen))
        }
    }

    /** The user tapped "Update" on the force update screen. */
    fun onForceUpdateTapped() {
        analytics.logEvent(AnalyticsEvent.ForceUpdateTapped)
    }

    private fun showScreen(screen: MainUiState) {
        val wasBlocked = _uiState.value is MainUiState.UpdateRequired
        _uiState.value = screen
        if (screen is MainUiState.UpdateRequired && !wasBlocked) analytics.logEvent(AnalyticsEvent.ForceUpdateShown)
    }

    private fun updateRequiredOr(startScreen: MainUiState): MainUiState =
        checkForceUpdate()?.let { MainUiState.UpdateRequired(it.storeUrl) } ?: startScreen

    @Suppress("TooGenericExceptionCaught")
    private suspend fun refreshRemoteSettings() {
        try {
            featureFlags.refresh()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Logger.withTag(TAG).w(exception) { "Could not refresh remote settings" }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}

sealed interface MainUiState {
    data object Loading : MainUiState

    data object Introduction : MainUiState

    data object Home : MainUiState

    /** This build is no longer supported; [storeUrl] opens the store page, when there is one. */
    data class UpdateRequired(val storeUrl: String?) : MainUiState
}
