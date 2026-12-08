package com.picmorrow.feature.phototasks.data.reminder

import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.data.local.PhotoTaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** A DAO holding a few tasks, for the reminder alarm tests; [failure] makes reads throw. */
internal class FakeReminderDao(private val tasks: List<PhotoTaskEntity>) : PhotoTaskDao {
    var failure: Exception? = null

    override suspend fun insert(task: PhotoTaskEntity): Long = error("Not used")

    override suspend fun findById(id: Long): PhotoTaskEntity? {
        failure?.let { throw it }
        return tasks.firstOrNull { it.id == id }
    }

    override suspend fun findUpcomingReminders(afterMillis: Long): List<PhotoTaskEntity> {
        failure?.let { throw it }
        return tasks.filter { task ->
            task.completedAtMillis == null && (task.reminderAtMillis ?: Long.MIN_VALUE) > afterMillis
        }
    }

    override suspend fun hasTasks(): Boolean = tasks.isNotEmpty()

    override fun observeActive(): Flow<List<PhotoTaskEntity>> = emptyFlow()

    override fun observeCompleted(): Flow<List<PhotoTaskEntity>> = emptyFlow()

    override suspend fun complete(id: Long, completedAtMillis: Long, isSavedToGallery: Boolean): Int =
        error("Not used")

    override suspend fun delete(id: Long): Int = error("Not used")
}

internal fun reminderTask(id: Long, reminderAtMillis: Long?, completedAtMillis: Long? = null) = PhotoTaskEntity(
    id = id,
    photoPath = "/photos/$id.jpg",
    category = "Find",
    title = "Task $id",
    notes = "",
    reminderAtMillis = reminderAtMillis,
    completedAtMillis = completedAtMillis,
)
