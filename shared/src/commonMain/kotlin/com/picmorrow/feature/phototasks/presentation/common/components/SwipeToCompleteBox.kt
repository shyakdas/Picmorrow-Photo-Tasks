package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.reminder_action_done
import com.picmorrow.ui.motion.rememberHaptics
import org.jetbrains.compose.resources.stringResource

/**
 * Swipe a task card to the right to complete it: a coral strip with a check grows in behind the
 * card as it slides. With [enabled] false the card is shown as is.
 */
@Composable
fun SwipeToCompleteBox(
    enabled: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        Box(modifier) { content() }
        return
    }
    val haptics = rememberHaptics()
    val currentOnComplete by rememberUpdatedState(onComplete)
    val state = rememberSwipeToDismissBoxState()
    // Screen reader users can't swipe the card, so offer the same action from the actions menu.
    val markDoneLabel = stringResource(Res.string.reminder_action_done)
    SwipeToDismissBox(
        state = state,
        modifier = modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction(markDoneLabel) {
                    currentOnComplete()
                    true
                },
            )
        },
        enableDismissFromEndToStart = false,
        onDismiss = { direction ->
            if (direction == SwipeToDismissBoxValue.StartToEnd) {
                haptics.confirm()
                currentOnComplete()
            }
        },
        backgroundContent = { SwipeCompleteBackground(state) },
    ) {
        content()
    }
}

@Composable
private fun SwipeCompleteBackground(state: SwipeToDismissBoxState) {
    val swiping = state.dismissDirection == SwipeToDismissBoxValue.StartToEnd
    val progress = if (swiping) state.progress.coerceIn(0f, 1f) else 0f
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = progress }
            .background(primary.copy(alpha = BackgroundAlpha), RoundedCornerShape(CornerRadius)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .padding(start = IconStartPadding)
                .size(IconSize)
                .graphicsLayer {
                    val scale = IconMinScale + (1f - IconMinScale) * progress
                    scaleX = scale
                    scaleY = scale
                    rotationZ = (1f - progress) * IconStartRotation
                }
                .background(primary, RoundedCornerShape(IconSize / 2))
                .padding(IconInnerPadding),
        )
    }
}

private const val BackgroundAlpha = 0.85f
private val CornerRadius = 16.dp
private val IconStartPadding = 24.dp
private val IconSize = 36.dp
private val IconInnerPadding = 6.dp
private const val IconMinScale = 0.4f
private const val IconStartRotation = -90f
