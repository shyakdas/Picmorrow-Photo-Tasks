package com.picmorrow.feature.home.presentation

import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun viewModelStartsWithLoadingState() {
        val viewModel = HomeViewModel(FakeListingRepository())

        assertTrue(viewModel.contentState.value.isLoading)
    }

    @Test
    fun emptyRepositoryShowsEmptyContentAfterLoading() = runTest(dispatcher) {
        val viewModel = HomeViewModel(FakeListingRepository())
        assertTrue(viewModel.contentState.value.isLoading)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.contentState.collect {} }

        advanceUntilIdle()

        assertFalse(viewModel.contentState.value.isLoading)
        assertEquals(emptyList<PhotoTask>(), viewModel.contentState.value.activeTasks)
        assertEquals(emptyList<PhotoTask>(), viewModel.contentState.value.completedTasks)
    }

    @Test
    fun observesTasksAndCompletesSelectedTask() = runTest(dispatcher) {
        val repository = FakeListingRepository()
        val viewModel = HomeViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.contentState.collect {} }
        val task = PhotoTask(7, "/photo.jpg", TaskCategory.Parking, "Find car", "B2", null, null)

        repository.active.value = listOf(task)
        advanceUntilIdle()
        assertEquals(listOf(task), viewModel.contentState.value.activeTasks)

        viewModel.complete(task.id)
        advanceUntilIdle()
        assertEquals(task.id, repository.completedId)
        assertTrue(repository.completedAtMillis > 0)

        repository.active.value = emptyList()
        repository.completed.value = listOf(task.copy(completedAtMillis = repository.completedAtMillis))
        advanceUntilIdle()
        assertEquals(emptyList<PhotoTask>(), viewModel.contentState.value.activeTasks)
        assertEquals(task.id, viewModel.contentState.value.completedTasks.single().id)
    }

    @Test
    fun completionFailureDoesNotCrash() = runTest(dispatcher) {
        val repository = FakeListingRepository(completionError = IllegalStateException("Database unavailable"))
        val viewModel = HomeViewModel(repository)

        viewModel.complete(7)
        advanceUntilIdle()

        assertEquals(null, repository.completedId)
    }

    private class FakeListingRepository(
        private val completionError: Throwable? = null,
    ) : PhotoTaskListingRepository {
        val active = MutableStateFlow<List<PhotoTask>>(emptyList())
        val completed = MutableStateFlow<List<PhotoTask>>(emptyList())
        var completedId: Long? = null
        var completedAtMillis: Long = 0

        override fun observeActive(): Flow<List<PhotoTask>> = active

        override fun observeCompleted(): Flow<List<PhotoTask>> = completed

        override suspend fun complete(id: Long, completedAtMillis: Long) {
            completionError?.let { throw it }
            completedId = id
            this.completedAtMillis = completedAtMillis
        }
    }
}
