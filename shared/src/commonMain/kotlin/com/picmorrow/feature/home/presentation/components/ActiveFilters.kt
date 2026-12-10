@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.home.presentation.model.HomeColors
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.gradientBrush
import com.picmorrow.resources.Res
import com.picmorrow.resources.filter_all
import com.picmorrow.resources.ic_filter_buy
import com.picmorrow.resources.ic_filter_car
import com.picmorrow.resources.ic_filter_grid
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.motion.wiggleOnSelect
import com.picmorrow.ui.theme.CoralGradient
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ActiveFilters(
    colors: HomeColors,
    selectedCategory: PhotoTaskCategory?,
    onCategorySelected: (PhotoTaskCategory?) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(FILTER_SPACING),
    ) {
        FilterChip(
            category = null,
            selected = selectedCategory == null,
            ringColor = colors.taskList.primaryText,
            onClick = { onCategorySelected(null) },
        )
        PhotoTaskCategory.entries.forEach { category ->
            FilterChip(
                category = category,
                selected = selectedCategory == category,
                ringColor = colors.taskList.primaryText,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    category: PhotoTaskCategory?,
    selected: Boolean,
    ringColor: Color,
    onClick: () -> Unit,
) {
    // Every chip is filled with its category's gradient (a coral one for All); the active filter gets a ring.
    val label = stringResource(category?.labelRes ?: Res.string.filter_all)
    val iconRes = category.filterIcon()
    val gradient = category?.gradientBrush ?: CoralGradient
    val ring by animateColorAsState(if (selected) ringColor else Color.Transparent)
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        onClick = {
            if (!selected) haptics.tick()
            onClick()
        },
        modifier = Modifier.semantics { this.selected = selected }.pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(CHIP_CORNER_RADIUS),
        color = Color.Transparent,
        border = BorderStroke(CHIP_RING_WIDTH, ring),
    ) {
        Row(
            modifier = Modifier
                .background(gradient)
                .heightIn(min = CHIP_HEIGHT)
                .padding(horizontal = CHIP_HORIZONTAL_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(CHIP_ICON_SIZE).wiggleOnSelect(selected),
                tint = Color.White,
            )

            Spacer(modifier = Modifier.width(CHIP_ICON_SPACING))

            Text(
                text = label,
                color = Color.White,
                fontSize = CHIP_TEXT_SIZE,
                lineHeight = CHIP_LINE_HEIGHT,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

private fun PhotoTaskCategory?.filterIcon(): DrawableResource = when (this) {
    null -> Res.drawable.ic_filter_grid
    PhotoTaskCategory.Parking -> Res.drawable.ic_filter_car
    PhotoTaskCategory.Buy -> Res.drawable.ic_filter_buy
    else -> iconRes
}

private val FILTER_SPACING = 8.dp
private val CHIP_HEIGHT = 40.dp
private val CHIP_CORNER_RADIUS = 20.dp
private val CHIP_RING_WIDTH = 2.dp
private val CHIP_HORIZONTAL_PADDING = 14.dp
private val CHIP_ICON_SIZE = 14.dp
private val CHIP_ICON_SPACING = 6.dp
private val CHIP_TEXT_SIZE = 14.sp
private val CHIP_LINE_HEIGHT = 20.sp
