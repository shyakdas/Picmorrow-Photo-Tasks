package com.picmorrow.feature.phototasks.domain.reading

/** A title and notes written from the text in a photo, offered to the user to keep or edit. */
data class TaskSuggestion(
    val title: String,
    val notes: String,
)
