package com.picmorrow.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class HomeViewModel(private val repository: PhotoTaskListingRepository) : ViewModel() {
    val contentState = combine(repository.observeActive(), repository.observeCompleted()) { active, completed ->
        HomeContentState(activeTasks = active, completedTasks = completed)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
        HomeContentState(isLoading = true),
    )

    @OptIn(ExperimentalTime::class)
    @Suppress("TooGenericExceptionCaught")
    fun complete(id: Long) {
        viewModelScope.launch {
            try {
                repository.complete(id, Clock.System.now().toEpochMilliseconds())
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // The task simply stays in the active list; an uncaught error here would crash the app.
                Logger.withTag("HomeViewModel").e(exception) { "Failed to complete task $id" }
            }
        }
    }

    private companion object {
        const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
