package com.picmorrow.feature.phototasks.domain.model

data class PhotoTask(
    val id: Long,
    val photoPath: String,
    val category: TaskCategory,
    val title: String,
    val notes: String,
    val reminderAtMillis: Long?,
    val completedAtMillis: Long?,
    val capturedAtMillis: Long = 0,
    val isSavedToGallery: Boolean = false,
    /** Where the car is, read from a parking photo ("Level 3 · B42"), or null. */
    val spotLabel: String? = null,
)
