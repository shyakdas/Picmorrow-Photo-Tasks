package com.picmorrow.feature.phototasks.presentation.common.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Colors for [com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskCategoryChip].
 * The chip itself is filled with its category's gradient, so only the selection ring varies by screen.
 */
@Immutable
data class CategoryChipColors(
    val selectedRing: Color,
)
