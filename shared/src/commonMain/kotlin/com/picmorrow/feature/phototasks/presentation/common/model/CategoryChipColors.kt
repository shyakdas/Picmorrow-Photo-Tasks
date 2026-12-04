package com.picmorrow.feature.phototasks.presentation.common.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Colors for [com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskCategoryChip]. */
@Immutable
data class CategoryChipColors(
    val background: Color,
    val border: Color,
    val content: Color,
    val selectedBackground: Color,
    val selectedBorder: Color,
    val selectedContent: Color,
)
