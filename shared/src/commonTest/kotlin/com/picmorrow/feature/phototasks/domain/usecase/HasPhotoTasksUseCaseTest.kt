package com.picmorrow.feature.phototasks.domain.usecase

import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskStatusRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HasPhotoTasksUseCaseTest {
    @Test
    fun returnsTrueWhenRepositoryHasTasks() = runTest {
        val repository = FakeStatusRepository(hasTasks = true)

        assertTrue(HasPhotoTasksUseCase(repository)())
        assertEquals(1, repository.calls)
    }

    @Test
    fun returnsFalseWhenRepositoryIsEmpty() = runTest {
        assertFalse(HasPhotoTasksUseCase(FakeStatusRepository(hasTasks = false))())
    }

    private class FakeStatusRepository(private val hasTasks: Boolean) : PhotoTaskStatusRepository {
        var calls = 0

        override suspend fun hasPhotoTasks(): Boolean {
            calls++
            return hasTasks
        }
    }
}
