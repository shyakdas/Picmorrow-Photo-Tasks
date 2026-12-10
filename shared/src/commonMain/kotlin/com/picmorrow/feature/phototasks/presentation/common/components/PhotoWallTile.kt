@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.common.rememberTimeFormatter
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.gradientBrush
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_completed_tab
import com.picmorrow.resources.task_complete_content_description
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.motion.sharedTaskPhoto
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A photo-first tile for the dense wall layout: the picture fills the tile, the title sits on a dark
 * fade at the bottom, a category badge rides the top-left corner and a frosted tick (Active) or a
 * gradient done mark (Completed) sits top-right.
 */
@Composable
internal fun PhotoWallTile(
    task: PhotoTask,
    onCompleteClick: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val category = PhotoTaskCategory.of(task.category)
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(TILE_ASPECT)
            .pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = TileShape,
        color = Color.Black,
    ) {
        Box(modifier = Modifier.border(1.5.dp, category.gradientBrush, TileShape)) {
            CapturedPhotoImage(
                photoPath = task.photoPath,
                modifier = Modifier.fillMaxSize().sharedTaskPhoto(task.id).clip(TileShape),
                maxPreviewSize = 384,
            )
            Box(modifier = Modifier.fillMaxSize().background(BottomFade))
            CategoryCorner(category, Modifier.align(Alignment.TopStart).padding(8.dp))
            if (onCompleteClick != null) {
                WallCompleteButton(task.title, onCompleteClick, Modifier.align(Alignment.TopEnd).padding(6.dp))
            } else {
                DoneMark(category, Modifier.align(Alignment.TopEnd).padding(8.dp))
            }
            TileCaption(task, Modifier.align(Alignment.BottomStart).padding(10.dp))
        }
    }
}

@Composable
private fun CategoryCorner(category: PhotoTaskCategory, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(category.gradientBrush),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(category.iconRes),
            contentDescription = stringResource(category.labelRes),
            modifier = Modifier.size(15.dp),
            tint = Color.White,
        )
    }
}

@Composable
private fun WallCompleteButton(title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.confirm()
            onClick()
        },
        modifier = modifier.size(36.dp).pressBounce(interactionSource, pressedScale = 0.85f),
        interactionSource = interactionSource,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.35f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.8f)),
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = stringResource(Res.string.task_complete_content_description, title),
            modifier = Modifier.padding(8.dp),
            tint = Color.White,
        )
    }
}

@Composable
private fun DoneMark(category: PhotoTaskCategory, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(category.gradientBrush)
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Rounded.Check,
            contentDescription = stringResource(Res.string.active_completed_tab),
            modifier = Modifier.size(15.dp),
            tint = Color.White,
        )
    }
}

@Composable
private fun TileCaption(task: PhotoTask, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = task.title,
            color = Color.White,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val reminder = task.reminderAtMillis
        if (reminder != null && task.completedAtMillis == null) {
            val formatTime = rememberTimeFormatter()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = Color.White.copy(alpha = 0.85f),
                )
                Text(
                    text = " " + formatTime(reminder),
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

private val TileShape = RoundedCornerShape(22.dp)
private const val TILE_ASPECT = 0.82f
private val BottomFade = Brush.verticalGradient(
    0.45f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.72f),
)
