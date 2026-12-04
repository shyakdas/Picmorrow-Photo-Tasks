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
)
