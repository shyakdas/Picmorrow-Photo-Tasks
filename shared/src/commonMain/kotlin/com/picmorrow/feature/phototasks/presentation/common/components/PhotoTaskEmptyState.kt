@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskEmptyStateConfig
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.ui.mascot.InlineKai
import com.picmorrow.ui.motion.cascadeIn

@Composable
fun PhotoTaskEmptyState(
    config: PhotoTaskEmptyStateConfig,
    colors: PhotoTaskListColors,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (config.showMascot && !LocalInspectionMode.current) {
            // Kai waves here, and plays "Wow, done!" in place when the last task was just completed.
            // On short screens he shrinks so he and his bubble stay clear of the header above.
            val mascotSize = (maxHeight / 2 - MASCOT_HEADROOM).coerceIn(MIN_MASCOT_SIZE, MAX_MASCOT_SIZE)
            InlineKai(
                size = mascotSize,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = -(COPY_HALF_HEIGHT + mascotSize / 2)),
            )
        } else {
            EmptyIcon(
                iconRes = config.iconRes,
                backgroundColor = colors.emptyIconBackground,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = EMPTY_ICON_CENTER_OFFSET),
            )
        }
        EmptyCopy(
            config = config,
            colors = colors,
            modifier = Modifier.align(Alignment.Center).cascadeIn(index = 1),
        )
        EmptyActionButton(
            config = config,
            onActionClick = onActionClick,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = EMPTY_BUTTON_CENTER_OFFSET)
                .cascadeIn(index = 2),
        )
    }
}

private val EMPTY_ICON_CENTER_OFFSET = (-118).dp
private val MAX_MASCOT_SIZE = 180.dp
private val MIN_MASCOT_SIZE = 72.dp

// Room the centred copy takes above the middle, and that plus the lift of Kai's bubble.
private val COPY_HALF_HEIGHT = 60.dp
private val MASCOT_HEADROOM = 92.dp

// Keeps the button's top edge where the old 46dp pill had it, now that it is a 72dp circle.
private val EMPTY_BUTTON_CENTER_OFFSET = 129.dp
