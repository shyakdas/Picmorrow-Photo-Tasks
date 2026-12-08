package com.picmorrow.feature.phototasks.domain.model

import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
data class PhotoTaskDraft(
    val photoPath: String,
    val category: TaskCategory,
    val title: String,
    val notes: String,
    val reminderAtMillis: Long?,
    val capturedAtMillis: Long = Clock.System.now().toEpochMilliseconds(),
    val spotLabel: String? = null,
)
