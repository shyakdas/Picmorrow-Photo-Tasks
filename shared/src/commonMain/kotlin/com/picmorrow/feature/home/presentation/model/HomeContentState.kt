package com.picmorrow.feature.home.presentation.model

import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory

data class HomeContentState(
    val activeTasks: List<PhotoTask> = emptyList(),
    val completedTasks: List<PhotoTask> = emptyList(),
    val isLoading: Boolean = false,
) {
    /** The active tasks shown under the [category] filter, or all of them when it is null. */
    fun activeTasksIn(category: TaskCategory?): List<PhotoTask> =
        activeTasks.filter { category == null || it.category == category }

    /**
     * True once loading is done and the Active list has a task to show. While it is false the empty
     * state's own camera button is on screen, so the floating camera button stays hidden.
     */
    fun hasActiveTasksIn(category: TaskCategory?): Boolean = !isLoading && activeTasksIn(category).isNotEmpty()
}
