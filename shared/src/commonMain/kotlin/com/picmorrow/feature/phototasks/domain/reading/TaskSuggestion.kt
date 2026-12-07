package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory

/**
 * A title and notes written from the text in a photo, offered to the user to keep or edit.
 * [category] is the category the text clearly points to (a car park sign, a price tag, a parcel
 * label), or null when the text gives no such clue.
 */
data class TaskSuggestion(
    val title: String,
    val notes: String,
    val category: TaskCategory? = null,
)
