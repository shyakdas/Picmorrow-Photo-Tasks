@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.core.common.rememberTimeFormatter
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.feature.phototasks.presentation.common.model.gradientBrush
import com.picmorrow.feature.phototasks.presentation.common.model.gradientColors
import com.picmorrow.feature.phototasks.presentation.common.model.photoTaskListColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.task_complete_content_description
import com.picmorrow.resources.task_completed_on
import com.picmorrow.resources.task_saved_to_gallery
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.motion.sharedTaskPhoto
import com.picmorrow.ui.motion.sheenOnce
import com.picmorrow.ui.motion.tiltOnTouch
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.DarkCoral
import com.picmorrow.ui.theme.DarkEmptyIconBackground
import com.picmorrow.ui.theme.LightEmptyIconBackground
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.stringResource

@Composable
@Suppress("LongParameterList")
fun PhotoTaskCard(
    task: PhotoTask,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    onCompleteClick: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val category = PhotoTaskCategory.of(task.category)
    val cardInteraction = remember { MutableInteractionSource() }
    // Pressing lifts the card: its shadow grows while it tilts toward the finger.
    val pressed by cardInteraction.collectIsPressedAsState()
    val restingElevation = if (darkTheme) 0.dp else 2.dp
    val elevation by animateDpAsState(
        targetValue = if (pressed && motionEnabled()) LiftedElevation else restingElevation,
        animationSpec = PicmorrowMotion.snappy(),
    )
    val edge = Brush.linearGradient(category.gradientColors.map { it.copy(alpha = BORDER_ALPHA) })
    // A wash of the category's color glows in from behind the photo and fades across the card.
    val wash = Brush.horizontalGradient(
        listOf(category.gradientColors.first().copy(alpha = WASH_ALPHA), Color.Transparent),
    )
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .pressBounce(cardInteraction, pressedScale = CardPressedScale)
            .tiltOnTouch()
            .then(if (task.completedAtMillis != null) Modifier.sheenOnce(16.dp) else Modifier),
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(20.dp),
        color = colors.cardBackground,
        border = BorderStroke(1.dp, edge),
        shadowElevation = elevation,
    ) {
        Row(
            modifier = Modifier.background(wash).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PhotoWithRing(task = task, category = category)
            Spacer(Modifier.width(16.dp))
            PhotoTaskCardDetails(
                task = task,
                category = category,
                colors = colors,
                darkTheme = darkTheme,
                modifier = Modifier.weight(1f),
            )
            if (onCompleteClick != null) {
                Spacer(Modifier.width(8.dp))
                CompleteTaskButton(
                    taskTitle = task.title,
                    category = category,
                    idleColor = colors.cardBorder,
                    onClick = onCompleteClick,
                )
            }
        }
    }
}

/** The photo framed by a ring in the category's gradient, like a story bubble. */
@Composable
private fun PhotoWithRing(task: PhotoTask, category: PhotoTaskCategory) {
    Box(
        modifier = Modifier
            .size(PHOTO_SIZE + RING_GAP * 2)
            .border(RING_WIDTH, category.gradientBrush, RoundedCornerShape(PHOTO_CORNER + RING_GAP))
            .padding(RING_GAP),
    ) {
        CapturedPhotoImage(
            photoPath = task.photoPath,
            modifier = Modifier.size(PHOTO_SIZE).sharedTaskPhoto(task.id).clip(RoundedCornerShape(PHOTO_CORNER)),
            maxPreviewSize = 256,
        )
    }
}

/**
 * An empty circle that fills with the category's gradient as you press it, so the tick is already
 * "done" by the time you let go.
 */
@Composable
private fun CompleteTaskButton(
    taskTitle: String,
    category: PhotoTaskCategory,
    idleColor: Color,
    onClick: () -> Unit,
) {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val fill by animateFloatAsState(if (pressed) 1f else 0f, PicmorrowMotion.snappy())
    val tickColor by animateColorAsState(if (pressed) Color.White else category.gradientColors.last())
    val ring = Brush.linearGradient(category.gradientColors.map { lerp(idleColor, it, IDLE_RING_TINT) })
    Surface(
        onClick = {
            haptics.confirm()
            onClick()
        },
        modifier = Modifier.size(44.dp).pressBounce(interactionSource, pressedScale = CheckPressedScale),
        interactionSource = interactionSource,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(2.dp, ring),
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer { alpha = fill }
                .background(category.gradientBrush),
        )
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = stringResource(Res.string.task_complete_content_description, taskTitle),
            modifier = Modifier.padding(10.dp),
            tint = tickColor,
        )
    }
}

@Composable
private fun PhotoTaskCardDetails(
    task: PhotoTask,
    category: PhotoTaskCategory,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = task.title,
            color = colors.primaryText,
            fontSize = 18.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryBadge(category = category)
            task.completedAtMillis?.let { completedAt ->
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        Res.string.task_completed_on,
                        formatDate(completedAt, AppDateFormat.DayMonth),
                    ),
                    color = colors.secondaryText,
                    modifier = Modifier.weight(1f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false,
                )
            }
        }
        task.spotLabel?.let { spot ->
            Spacer(Modifier.size(6.dp))
            ParkingSpotBadge(label = spot, textColor = colors.primaryText)
        }
        val reminderAt = task.reminderAtMillis
        if (reminderAt != null && task.completedAtMillis == null) {
            Spacer(Modifier.size(6.dp))
            ReminderChip(reminderAtMillis = reminderAt, color = colors.secondaryText)
        }
        if (task.isSavedToGallery) {
            Spacer(Modifier.size(6.dp))
            SavedToGalleryBadge(darkTheme)
        }
    }
}

@Composable
private fun SavedToGalleryBadge(darkTheme: Boolean) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (darkTheme) DarkEmptyIconBackground else LightEmptyIconBackground,
    ) {
        Text(
            text = stringResource(Res.string.task_saved_to_gallery),
            color = if (darkTheme) DarkCoral else Coral,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** When the reminder will ring, with a small bell, under the category badge. */
@Composable
private fun ReminderChip(reminderAtMillis: Long, color: Color) {
    val formatTime = rememberTimeFormatter()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.NotificationsActive,
            contentDescription = null,
            tint = Coral,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "${formatDate(reminderAtMillis, AppDateFormat.MonthDay)}, ${formatTime(reminderAtMillis)}",
            color = color,
            fontSize = 12.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** The category as a small pill filled with its gradient and a white label. */
@Composable
fun CategoryBadge(category: PhotoTaskCategory) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(category.gradientBrush)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        CategoryLabel(category = category, color = Color.White, compact = true)
    }
}

@Preview(name = "Photo task card - Light", uiMode = PreviewUiMode.NightNo, showBackground = true)
@Preview(name = "Photo task card - Dark", uiMode = PreviewUiMode.NightYes, showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun PhotoTaskCardPreview() {
    val darkTheme = isSystemInDarkTheme()
    PicmorrowTheme(darkTheme = darkTheme) {
        PhotoTaskCard(
            task = PhotoTask(
                1,
                "",
                TaskCategory.Parking,
                "Car - B2, pillar C14",
                "",
                null,
                null,
                spotLabel = "Level 2 · C14",
            ),
            colors = photoTaskListColors(darkTheme),
            darkTheme = darkTheme,
            onCompleteClick = {},
            onClick = {},
        )
    }
}

private const val CardPressedScale = 0.97f
private val LiftedElevation = 10.dp
private const val CheckPressedScale = 0.8f
private const val BORDER_ALPHA = 0.35f
private const val WASH_ALPHA = 0.14f
private const val IDLE_RING_TINT = 0.45f
private val PHOTO_SIZE = 84.dp
private val PHOTO_CORNER = 12.dp
private val RING_GAP = 3.dp
private val RING_WIDTH = 2.dp
