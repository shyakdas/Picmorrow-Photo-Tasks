package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.model.CategoryChipColors
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.gradientBrush
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics

/**
 * Selectable category chip used by the camera and the New Task form. It is filled with the category's
 * own gradient, and the selected chip gets a ring. Sizes are minimums, so the chip grows with the
 * user's text size instead of clipping its label.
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
    val ringColor by animateColorAsState(if (selected) colors.selectedRing else Color.Transparent)
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = {
            if (!selected) haptics.tick()
            onClick()
        },
        modifier = modifier.semantics { this.selected = selected }.pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(CornerRadius),
        color = Color.Transparent,
        border = BorderStroke(width = RingWidth, color = ringColor),
    ) {
        Row(
            modifier = Modifier
                .background(category.gradientBrush)
                .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryLabel(
                category = category,
                color = Color.White,
                wiggleSelected = selected,
            )
        }
    }
}

private val CornerRadius = 20.dp
private val RingWidth = 2.dp
private val DefaultHorizontalPadding = 14.dp
private val DefaultMinHeight = 40.dp
