@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_camera_content_description
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeCameraFab(
    onTakePhotoClick: () -> Unit,
    showBottomBar: Boolean,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    // Pops in with a bounce (tab switch, scrolling back up) and shrinks away when hidden.
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = scaleIn(PicmorrowMotion.bouncy()) + fadeIn(),
        exit = scaleOut(PicmorrowMotion.snappy()) + fadeOut(),
    ) {
        CameraFab(
            onClick = {
                haptics.confirm()
                onTakePhotoClick()
            },
            showBottomBar = showBottomBar,
            interactionSource = interactionSource,
        )
    }
}

@Composable
private fun CameraFab(
    onClick: () -> Unit,
    showBottomBar: Boolean,
    interactionSource: MutableInteractionSource,
) {
    FloatingActionButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(
                end = FAB_END_PADDING,
                bottom = if (showBottomBar) BOTTOM_BAR_HEIGHT + FAB_BOTTOM_SPACING else FAB_BOTTOM_SPACING,
            )
            .size(FAB_SIZE)
            .pressBounce(interactionSource, pressedScale = FAB_PRESSED_SCALE),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(FAB_CORNER_RADIUS),
    ) {
        Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = stringResource(Res.string.active_camera_content_description),
            modifier = Modifier.size(FAB_ICON_SIZE),
        )
    }
}

private val BOTTOM_BAR_HEIGHT = 72.dp
private val FAB_SIZE = 56.dp
private const val FAB_PRESSED_SCALE = 0.88f
private val FAB_ICON_SIZE = 28.dp
private val FAB_CORNER_RADIUS = 16.dp
private val FAB_END_PADDING = 22.dp
private val FAB_BOTTOM_SPACING = 20.dp
