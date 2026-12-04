package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.model.CategoryChipColors
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory

/**
 * Selectable category chip used by the camera and the New Task form. Sizes are minimums, so the
 * chip grows with the user's text size instead of clipping its label.
 */
@Composable
@Suppress("LongParameterList") // Layout knobs differ between the camera and the form.
fun PhotoTaskCategoryChip(
    category: PhotoTaskCategory,
    selected: Boolean,
    colors: CategoryChipColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = DefaultHorizontalPadding),
    minWidth: Dp = Dp.Unspecified,
    minHeight: Dp = DefaultMinHeight,
) {
    val contentColor = if (selected) colors.selectedContent else colors.content

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(CornerRadius),
        color = if (selected) colors.selectedBackground else colors.background,
        border = BorderStroke(
            width = BorderWidth,
            color = if (selected) colors.selectedBorder else colors.border,
        ),
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryLabel(category = category, color = contentColor)
        }
    }
}

private val CornerRadius = 20.dp
private val BorderWidth = 1.dp
private val DefaultHorizontalPadding = 14.dp
private val DefaultMinHeight = 40.dp
