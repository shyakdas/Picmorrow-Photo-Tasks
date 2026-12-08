package com.picmorrow.feature.phototasks.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoTaskDao {
    @Insert
    suspend fun insert(task: PhotoTaskEntity): Long

    @Query("SELECT * FROM photo_tasks WHERE id = :id")
    suspend fun findById(id: Long): PhotoTaskEntity?

    /** Active tasks whose reminder is still ahead, so their alarms can be set again after a reboot. */
    @Query("SELECT * FROM photo_tasks WHERE completedAtMillis IS NULL AND reminderAtMillis > :afterMillis")
    suspend fun findUpcomingReminders(afterMillis: Long): List<PhotoTaskEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM photo_tasks LIMIT 1)")
    suspend fun hasTasks(): Boolean

    @Query("SELECT * FROM photo_tasks WHERE completedAtMillis IS NULL ORDER BY id DESC")
    fun observeActive(): Flow<List<PhotoTaskEntity>>

    @Query("SELECT * FROM photo_tasks WHERE completedAtMillis IS NOT NULL ORDER BY completedAtMillis DESC")
    fun observeCompleted(): Flow<List<PhotoTaskEntity>>

    @Query(
        """
        UPDATE photo_tasks
        SET completedAtMillis = :completedAtMillis, isSavedToGallery = :isSavedToGallery
        WHERE id = :id AND completedAtMillis IS NULL
        """,
    )
    suspend fun complete(id: Long, completedAtMillis: Long, isSavedToGallery: Boolean = false): Int

    @Query("DELETE FROM photo_tasks WHERE id = :id")
    suspend fun delete(id: Long): Int
}
