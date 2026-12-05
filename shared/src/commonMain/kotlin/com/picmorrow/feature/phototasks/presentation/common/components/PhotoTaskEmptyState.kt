@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskEmptyStateConfig
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.ui.mascot.KaiClip
import com.picmorrow.ui.mascot.KaiMascot
import com.picmorrow.ui.mascot.LocalMascot
import com.picmorrow.ui.motion.cascadeIn

@Composable
fun PhotoTaskEmptyState(
    config: PhotoTaskEmptyStateConfig,
    colors: PhotoTaskListColors,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        if (config.showMascot && !LocalInspectionMode.current) {
            // Only one Kai at a time: step aside while the overlay Kai is cheering.
            AnimatedVisibility(
                visible = LocalMascot.current.cheer == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = EMPTY_MASCOT_CENTER_OFFSET),
            ) {
                KaiMascot(clip = KaiClip.Hello, modifier = Modifier.size(EMPTY_MASCOT_SIZE))
            }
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
private val EMPTY_MASCOT_CENTER_OFFSET = (-150).dp
private val EMPTY_MASCOT_SIZE = 180.dp
private val EMPTY_BUTTON_CENTER_OFFSET = 116.dp
