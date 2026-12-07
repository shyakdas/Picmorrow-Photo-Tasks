package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.cascadeIn
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.delay

@Composable
@Suppress("LongParameterList")
fun PhotoTaskList(
    tasks: List<PhotoTask>,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    onCompleteClick: ((Long) -> Unit)?,
    onTaskClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 100.dp,
) {
    // Only the first screenful cascades in; items scrolled into view later just appear.
    var hasEntered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(EntranceWindowMillis)
        hasEntered = true
    }
    val gridState = rememberLazyGridState()
    val depthEffect = motionEnabled()
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = MIN_TASK_COLUMN_WIDTH),
        modifier = modifier,
        state = gridState,
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(tasks, key = { _, task -> task.id }) { index, task ->
            SwipeToCompleteBox(
                enabled = onCompleteClick != null,
                onComplete = { onCompleteClick?.invoke(task.id) },
                modifier = Modifier
                    .animateItem(fadeInSpec = null, placementSpec = PicmorrowMotion.snappy())
                    .cascadeIn(index, play = !hasEntered)
                    .rolodexDepth(enabled = depthEffect, gridState = gridState, key = task.id),
            ) {
                PhotoTaskCard(
                    task = task,
                    colors = colors,
                    darkTheme = darkTheme,
                    onCompleteClick = onCompleteClick?.let { { it(task.id) } },
                    onClick = { onTaskClick(task.id) },
                )
            }
        }
    }
}

/**
 * Rolodex depth: cards tip back in 3D and shrink a little as they near the top or bottom edge of
 * the list, so scrolling feels like flipping through a card file. Reads scroll state only in the
 * layer, so it never recomposes.
 */
private fun Modifier.rolodexDepth(enabled: Boolean, gridState: LazyGridState, key: Long): Modifier {
    if (!enabled) return this
    return graphicsLayer {
        val info = gridState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return@graphicsLayer
        val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
        if (viewport <= 0f) return@graphicsLayer
        val band = viewport * EDGE_BAND_FRACTION
        val center = item.offset.y + item.size.height / 2f
        // Only an edge the list can scroll past tips cards back, so a list resting at the top (or a
        // short list) keeps its first and last cards flat.
        val nearTop = if (gridState.canScrollBackward) edgeAmount(center - info.viewportStartOffset, band) else 0f
        val nearBottom = if (gridState.canScrollForward) edgeAmount(info.viewportEndOffset - center, band) else 0f
        val edge = maxOf(nearTop, nearBottom)
        rotationX = (nearBottom - nearTop) * EDGE_TILT_DEGREES
        val scale = 1f - edge * EDGE_SHRINK
        scaleX = scale
        scaleY = scale
        cameraDistance = DEPTH_CAMERA_DISTANCE * density
        transformOrigin = TransformOrigin(CENTER, if (nearBottom > nearTop) 0f else 1f)
    }
}

private fun edgeAmount(distanceFromEdge: Float, band: Float): Float =
    ((band - distanceFromEdge) / band).coerceIn(0f, 1f)

private val MIN_TASK_COLUMN_WIDTH = 360.dp
private const val EDGE_BAND_FRACTION = 0.18f
private const val EDGE_TILT_DEGREES = 14f
private const val EDGE_SHRINK = 0.08f
private const val DEPTH_CAMERA_DISTANCE = 12f
private const val CENTER = 0.5f
private const val EntranceWindowMillis = 600L
