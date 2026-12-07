@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.presentation.common.components.CapturedPhotoImage
import com.picmorrow.feature.phototasks.presentation.model.PhotoReadingUiState
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.ic_camera_off
import com.picmorrow.resources.new_photo_task_reading
import com.picmorrow.resources.new_photo_task_reading_found
import com.picmorrow.resources.new_photo_task_reading_none
import com.picmorrow.resources.new_photo_task_retake
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.preview.PreviewUiMode
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CapturedPhotoCard(
    photoPath: String,
    colors: NewPhotoTaskColors,
    onRetakeClick: () -> Unit,
    readingState: PhotoReadingUiState = PhotoReadingUiState.Idle,
    onReadingRevealed: () -> Unit = {},
) {
    // The fresh photo flips in like a Polaroid tossed onto the table, then develops.
    val animate = motionEnabled()
    val flip = remember { Animatable(if (animate) FLIP_START_DEGREES else 0f) }
    LaunchedEffect(Unit) { flip.animateTo(0f, PicmorrowMotion.bouncy()) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(PHOTO_ASPECT_RATIO)
            .graphicsLayer {
                rotationY = flip.value
                rotationZ = flip.value / FLIP_TILT_DIVISOR
                cameraDistance = FLIP_CAMERA_DISTANCE * density
            }
            .clip(RoundedCornerShape(PHOTO_CORNER_RADIUS))
            .background(colors.inputBackground),
    ) {
        CapturedPhotoImage(
            photoPath = photoPath,
            modifier = Modifier.fillMaxSize(),
            develop = true,
        )

        PhotoReadingOverlay(
            state = readingState,
            modifier = Modifier.fillMaxSize(),
            onRevealed = onReadingRevealed,
        )

        ReadingStatusPill(
            readingState = readingState,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(RETAKE_PADDING),
        )

        RetakeButton(
            onClick = onRetakeClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(RETAKE_PADDING),
        )
    }
}

@Composable
private fun RetakeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(RETAKE_CORNER_RADIUS),
        color = RetakeBackground,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = RETAKE_HORIZONTAL_PADDING,
                vertical = RETAKE_VERTICAL_PADDING,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_camera_off),
                contentDescription = null,
                modifier = Modifier.size(RETAKE_ICON_SIZE),
                tint = Color.White,
            )

            Spacer(modifier = Modifier.width(RETAKE_ICON_SPACING))

            Text(
                text = stringResource(Res.string.new_photo_task_retake),
                color = Color.White,
                fontSize = RETAKE_TEXT_SIZE,
                lineHeight = RETAKE_LINE_HEIGHT,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ReadingStatusPill(
    readingState: PhotoReadingUiState,
    modifier: Modifier = Modifier,
) {
    val label = when (readingState) {
        PhotoReadingUiState.Idle -> null
        PhotoReadingUiState.Reading -> Res.string.new_photo_task_reading
        is PhotoReadingUiState.Found -> Res.string.new_photo_task_reading_found
        PhotoReadingUiState.NothingFound -> Res.string.new_photo_task_reading_none
    }
    // Keep the last words on screen while the pill fades out, and let a result fade after a moment.
    var lastLabel by remember { mutableStateOf<StringResource?>(null) }
    var expired by remember(readingState) { mutableStateOf(false) }
    LaunchedEffect(readingState) {
        if (label != null) lastLabel = label
        if (readingState is PhotoReadingUiState.Found || readingState == PhotoReadingUiState.NothingFound) {
            delay(STATUS_VISIBLE_MILLIS)
            expired = true
        }
    }
    val shownLabel = label ?: lastLabel
    AnimatedVisibility(
        visible = label != null && !expired,
        modifier = modifier,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Surface(shape = RoundedCornerShape(RETAKE_CORNER_RADIUS), color = RetakeBackground) {
            Text(
                text = shownLabel?.let { "\u2728 " + stringResource(it) }.orEmpty(),
                modifier = Modifier.padding(
                    horizontal = RETAKE_HORIZONTAL_PADDING,
                    vertical = RETAKE_VERTICAL_PADDING,
                ),
                color = Color.White,
                fontSize = RETAKE_TEXT_SIZE,
                lineHeight = RETAKE_LINE_HEIGHT,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Preview(
    name = "Captured photo card - Light",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightNo,
)
@Preview(
    name = "Captured photo card - Dark",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightYes,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun CapturedPhotoCardPreview() {
    NewPhotoTaskPreviewSurface { colors ->
        CapturedPhotoCard(photoPath = "", colors = colors, onRetakeClick = {})
    }
}

private val PHOTO_CORNER_RADIUS = 14.dp
private const val PHOTO_ASPECT_RATIO = 1.33f
private val RETAKE_PADDING = 12.dp
private val RETAKE_CORNER_RADIUS = 20.dp
private val RETAKE_HORIZONTAL_PADDING = 10.dp
private val RETAKE_VERTICAL_PADDING = 7.dp
private val RETAKE_ICON_SIZE = 14.dp
private val RETAKE_ICON_SPACING = 5.dp
private val RETAKE_TEXT_SIZE = 13.sp
private val RETAKE_LINE_HEIGHT = 16.sp
private val RetakeBackground = Color(0xCC171717)

private const val STATUS_VISIBLE_MILLIS = 3_500L
private const val FLIP_START_DEGREES = -75f
private const val FLIP_TILT_DIVISOR = 10f
private const val FLIP_CAMERA_DISTANCE = 14f
