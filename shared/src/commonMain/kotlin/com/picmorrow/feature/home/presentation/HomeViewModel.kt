package com.picmorrow.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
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
    fun complete(id: Long) {
        viewModelScope.launch { repository.complete(id, Clock.System.now().toEpochMilliseconds()) }
    }

    private companion object {
        const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
