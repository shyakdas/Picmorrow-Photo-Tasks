@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_save
import com.picmorrow.resources.new_photo_task_saving
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.CoralGradientColors
import org.jetbrains.compose.resources.stringResource

@Composable
fun SaveTaskButton(
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaving: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(SAVE_BUTTON_CORNER_RADIUS)
    Surface(
        onClick = onSaveClick,
        enabled = !isSaving,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = SAVE_BUTTON_HEIGHT)
            .pressBounce(interactionSource)
            .shadow(SAVE_GLOW_ELEVATION, shape, ambientColor = Coral, spotColor = Coral),
        shape = shape,
        color = Color.Transparent,
    ) {
        Box(modifier = Modifier.fillMaxSize().background(SaveGradient).lightSweep(enabled = !isSaving)) {
            // "Save" rolls up into "Saving" so the press visibly does something.
            AnimatedContent(
                targetState = isSaving,
                transitionSpec = {
                    (slideInVertically { height -> height } + fadeIn()) togetherWith
                        (slideOutVertically { height -> -height } + fadeOut())
                },
                contentAlignment = Alignment.Center,
                label = "saveLabel",
            ) { saving ->
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(SPINNER_SIZE),
                            color = Color.White,
                            strokeWidth = SPINNER_STROKE,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.TaskAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(SPINNER_SIZE),
                        )
                    }
                    Spacer(Modifier.width(SPINNER_SPACING))
                    Text(
                        text = stringResource(
                            if (saving) Res.string.new_photo_task_saving else Res.string.new_photo_task_save,
                        ),
                        color = Color.White,
                        fontSize = SAVE_BUTTON_TEXT_SIZE,
                        lineHeight = SAVE_BUTTON_LINE_HEIGHT,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * A soft band of light that glides across the button every few seconds, like a glint on a
 * shutter button. Off while saving and when motion is reduced.
 */
private fun Modifier.lightSweep(enabled: Boolean): Modifier = composed {
    if (!enabled || !motionEnabled()) return@composed Modifier
    val sweep = rememberInfiniteTransition(label = "saveSweep").animateFloat(
        initialValue = SWEEP_START,
        targetValue = SWEEP_END,
        animationSpec = infiniteRepeatable(
            tween(SWEEP_PERIOD_MILLIS, delayMillis = SWEEP_PAUSE_MILLIS, easing = FastOutSlowInEasing),
        ),
        label = "saveSweepX",
    )
    drawWithContent {
        drawContent()
        val x = size.width * sweep.value
        val band = size.height * SWEEP_BAND_HEIGHTS
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = SWEEP_ALPHA), Color.Transparent),
                start = Offset(x - band, 0f),
                end = Offset(x + band, size.height),
            ),
        )
    }
}

@Preview(
    name = "Save task button - Light",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightNo,
)
@Preview(
    name = "Save task button - Dark",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightYes,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun SaveTaskButtonPreview() {
    NewPhotoTaskPreviewSurface {
        SaveTaskButton(onSaveClick = {}, modifier = Modifier.fillMaxWidth())
    }
}

private val SAVE_BUTTON_HEIGHT = 56.dp
private val SAVE_BUTTON_CORNER_RADIUS = 28.dp
private val SAVE_GLOW_ELEVATION = 12.dp
private val SaveGradient = Brush.horizontalGradient(CoralGradientColors)
private const val SWEEP_START = -0.3f
private const val SWEEP_END = 1.3f
private const val SWEEP_PERIOD_MILLIS = 1_400
private const val SWEEP_PAUSE_MILLIS = 2_600
private const val SWEEP_BAND_HEIGHTS = 1.2f
private const val SWEEP_ALPHA = 0.35f
private val SAVE_BUTTON_TEXT_SIZE = 16.sp
private val SAVE_BUTTON_LINE_HEIGHT = 20.sp

private val SPINNER_SIZE = 18.dp
private val SPINNER_STROKE = 2.dp
private val SPINNER_SPACING = 10.dp
