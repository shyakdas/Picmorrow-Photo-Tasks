package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory

/**
 * A title and notes written from the text in a photo, offered to the user to keep or edit.
 * [category] is the category the text clearly points to (a car park sign, a price tag, a parcel
 * label), or null when the text gives no such clue. [parkingSpot] is the level and bay read from a
 * parking photo, like "Level 3 · B42", kept with the task so it can be shown as a badge. [source] says
 * whether the suggestion was written from the photo's text or from what the photo shows.
 */
data class TaskSuggestion(
    val title: String,
    val notes: String,
    val category: TaskCategory? = null,
    val parkingSpot: String? = null,
    val source: SuggestionSource = SuggestionSource.Text,
)
