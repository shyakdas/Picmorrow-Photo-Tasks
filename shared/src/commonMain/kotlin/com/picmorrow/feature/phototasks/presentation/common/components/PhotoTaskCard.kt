@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.feature.phototasks.presentation.common.model.photoTaskListColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.ic_task_check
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
import org.jetbrains.compose.resources.painterResource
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
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .pressBounce(cardInteraction, pressedScale = CardPressedScale)
            .tiltOnTouch()
            .then(if (task.completedAtMillis != null) Modifier.sheenOnce(16.dp) else Modifier),
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(16.dp),
        color = colors.cardBackground,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = elevation,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CapturedPhotoImage(
                photoPath = task.photoPath,
                modifier = Modifier.size(88.dp).sharedTaskPhoto(task.id).clip(RoundedCornerShape(12.dp)),
                maxPreviewSize = 256,
            )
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
                CompleteTaskButton(taskTitle = task.title, borderColor = colors.cardBorder, onClick = onCompleteClick)
            }
        }
    }
}

@Composable
private fun CompleteTaskButton(taskTitle: String, borderColor: Color, onClick: () -> Unit) {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.confirm()
            onClick()
        },
        modifier = Modifier.size(40.dp).pressBounce(interactionSource, pressedScale = CheckPressedScale),
        interactionSource = interactionSource,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_task_check),
            contentDescription = stringResource(Res.string.task_complete_content_description, taskTitle),
            modifier = Modifier.padding(7.dp),
            tint = Color.Unspecified,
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
            CategoryBadge(category = category, darkTheme = darkTheme)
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

@Composable
fun CategoryBadge(category: PhotoTaskCategory, darkTheme: Boolean) {
    val (background, foreground) = when (category) {
        PhotoTaskCategory.Parking ->
            if (darkTheme) Color(0xFF263A4A) to Color(0xFF8EC3F4) else Color(0xFFFFE7E1) to Color(0xFF25558E)
        PhotoTaskCategory.Buy ->
            if (darkTheme) Color(0xFF493B24) to Color(0xFFF6C982) else Color(0xFFFFF8E9) to Color(0xFF95600C)
        PhotoTaskCategory.Collect ->
            if (darkTheme) Color(0xFF26433B) to Color(0xFF8ED7B9) else Color(0xFFE8F5ED) to Color(0xFF237454)
        PhotoTaskCategory.Remember ->
            if (darkTheme) Color(0xFF224344) to Color(0xFF83D5D3) else Color(0xFFE7F5F3) to Color(0xFF167B7E)
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = background,
    ) {
        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            CategoryLabel(category = category, color = foreground, compact = true)
        }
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
            task = PhotoTask(1, "", TaskCategory.Parking, "Car - B2, pillar C14", "", null, null),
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
