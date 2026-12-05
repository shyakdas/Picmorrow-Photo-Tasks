package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.model.CategoryChipColors
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics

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
    val contentColor by animateColorAsState(if (selected) colors.selectedContent else colors.content)
    val containerColor by animateColorAsState(if (selected) colors.selectedBackground else colors.background)
    val borderColor by animateColorAsState(if (selected) colors.selectedBorder else colors.border)
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = {
            if (!selected) haptics.tick()
            onClick()
        },
        modifier = modifier.pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(CornerRadius),
        color = containerColor,
        border = BorderStroke(width = BorderWidth, color = borderColor),
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryLabel(
                category = category,
                color = contentColor,
                wiggleSelected = selected,
            )
        }
    }
}

private val CornerRadius = 20.dp
private val BorderWidth = 1.dp
private val DefaultHorizontalPadding = 14.dp
private val DefaultMinHeight = 40.dp
