package com.picmorrow.feature.home.presentation

import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeContentStateTest {
    private val parking = task(1, TaskCategory.Parking)
    private val buy = task(2, TaskCategory.Buy)
    private val state = HomeContentState(activeTasks = listOf(parking, buy))

    @Test
    fun noFilterKeepsEveryActiveTask() {
        assertEquals(listOf(parking, buy), state.activeTasksIn(null))
    }

    @Test
    fun categoryFilterKeepsOnlyMatchingTasks() {
        assertEquals(listOf(buy), state.activeTasksIn(TaskCategory.Buy))
        assertEquals(emptyList(), state.activeTasksIn(TaskCategory.Collect))
    }

    @Test
    fun hasActiveTasksFollowsTheFilter() {
        assertTrue(state.hasActiveTasksIn(null))
        assertTrue(state.hasActiveTasksIn(TaskCategory.Parking))
        assertFalse(state.hasActiveTasksIn(TaskCategory.Remember))
    }

    @Test
    fun noActiveTasksWhileLoadingOrEmpty() {
        assertFalse(state.copy(isLoading = true).hasActiveTasksIn(null))
        assertFalse(HomeContentState().hasActiveTasksIn(null))
    }

    private fun task(id: Long, category: TaskCategory) =
        PhotoTask(id, "/p$id.jpg", category, "Task $id", "", null, null)
}
