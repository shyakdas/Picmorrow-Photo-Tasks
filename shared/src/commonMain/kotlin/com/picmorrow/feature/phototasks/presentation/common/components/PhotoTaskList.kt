@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.feature.phototasks.presentation.common.model.TaskDaySection
import com.picmorrow.feature.phototasks.presentation.common.model.TaskListLayout
import com.picmorrow.feature.phototasks.presentation.common.model.TaskSectionGroup
import com.picmorrow.feature.phototasks.presentation.common.model.groupTasksByDay
import com.picmorrow.resources.Res
import com.picmorrow.resources.task_section_earlier
import com.picmorrow.resources.task_section_this_week
import com.picmorrow.resources.task_section_today
import com.picmorrow.resources.task_section_yesterday
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.cascadeIn
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.theme.CoralGradient
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * The task list, split into day sections (Today, Yesterday, Earlier this week, Earlier) so a long
 * list has a rhythm. [layout] picks roomy cards or a dense wall of photo tiles; [topPadding] lets
 * the list start below a see-through header and scroll on underneath it.
 */
@Composable
@Suppress("LongParameterList")
fun PhotoTaskList(
    tasks: List<PhotoTask>,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    onCompleteClick: ((Long) -> Unit)?,
    onTaskClick: (Long) -> Unit,
    sectionTimeOf: (PhotoTask) -> Long,
    modifier: Modifier = Modifier,
    layout: TaskListLayout = TaskListLayout.Cards,
    topPadding: Dp = 8.dp,
    bottomPadding: Dp = 100.dp,
) {
    val sections = rememberDaySections(tasks, sectionTimeOf)
    Crossfade(targetState = layout, modifier = modifier, label = "taskListLayout") { shownLayout ->
        val gridState = rememberLazyGridState()
        val cascade = rememberEntranceCascade()
        val depthEffect = motionEnabled() && shownLayout == TaskListLayout.Cards
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = shownLayout.minColumnWidth()),
            state = gridState,
            contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(shownLayout.spacing()),
            horizontalArrangement = Arrangement.spacedBy(shownLayout.spacing()),
        ) {
            var index = 0
            sections.forEach { group ->
                sectionHeaderItem(group, colors)
                group.tasks.forEach { task ->
                    val position = index++
                    item(key = task.id) {
                        val itemModifier = Modifier
                            .animateItem(fadeInSpec = null, placementSpec = PicmorrowMotion.snappy())
                            .cascadeIn(position, play = cascade)
                            .rolodexDepth(enabled = depthEffect, gridState = gridState, key = task.id)
                        TaskItem(task, shownLayout, colors, darkTheme, onCompleteClick, onTaskClick, itemModifier)
                    }
                }
            }
        }
    }
}

@Composable
@Suppress("LongParameterList")
private fun TaskItem(
    task: PhotoTask,
    layout: TaskListLayout,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    onCompleteClick: ((Long) -> Unit)?,
    onTaskClick: (Long) -> Unit,
    modifier: Modifier,
) {
    val complete = onCompleteClick?.let { { it(task.id) } }
    when (layout) {
        TaskListLayout.Cards -> SwipeToCompleteBox(
            enabled = complete != null,
            onComplete = { complete?.invoke() },
            modifier = modifier,
        ) {
            PhotoTaskCard(
                task = task,
                colors = colors,
                darkTheme = darkTheme,
                onCompleteClick = complete,
                onClick = { onTaskClick(task.id) },
            )
        }

        TaskListLayout.Wall -> PhotoWallTile(
            task = task,
            onCompleteClick = complete,
            onClick = { onTaskClick(task.id) },
            modifier = modifier,
        )
    }
}

private fun LazyGridScope.sectionHeaderItem(group: TaskSectionGroup, colors: PhotoTaskListColors) {
    item(key = "section-${group.section.name}", span = { GridItemSpan(maxLineSpan) }, contentType = "section") {
        SectionHeader(group, colors)
    }
}

/** "Today · 3" with a short coral underline, so sections read like chapters of the list. */
@Composable
private fun SectionHeader(group: TaskSectionGroup, colors: PhotoTaskListColors) {
    Row(
        modifier = Modifier
            .padding(top = SECTION_TOP_PADDING, start = 4.dp)
            .semantics(mergeDescendants = true) { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(4.dp).height(16.dp).background(CoralGradient, CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(group.section.titleRes()),
            color = colors.primaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "  ·  ${group.tasks.size}",
            color = colors.secondaryText,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

private fun TaskDaySection.titleRes() = when (this) {
    TaskDaySection.Today -> Res.string.task_section_today
    TaskDaySection.Yesterday -> Res.string.task_section_yesterday
    TaskDaySection.ThisWeek -> Res.string.task_section_this_week
    TaskDaySection.Earlier -> Res.string.task_section_earlier
}

@OptIn(ExperimentalTime::class)
@Composable
private fun rememberDaySections(
    tasks: List<PhotoTask>,
    sectionTimeOf: (PhotoTask) -> Long,
): List<TaskSectionGroup> = remember(tasks) {
    groupTasksByDay(
        tasks = tasks,
        nowMillis = Clock.System.now().toEpochMilliseconds(),
        timeZone = TimeZone.currentSystemDefault(),
        timeOf = sectionTimeOf,
    )
}

/** True during the first moment on screen: only the first screenful cascades in. */
@Composable
private fun rememberEntranceCascade(): Boolean {
    var hasEntered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(EntranceWindowMillis)
        hasEntered = true
    }
    return !hasEntered
}

private fun TaskListLayout.minColumnWidth(): Dp =
    if (this == TaskListLayout.Cards) MIN_CARD_COLUMN_WIDTH else MIN_TILE_WIDTH

private fun TaskListLayout.spacing(): Dp = if (this == TaskListLayout.Cards) 12.dp else 10.dp

/**
 * Rolodex depth: cards tip back in 3D and shrink a little as they near the top or bottom edge of
 * the list, so scrolling feels like flipping through a card file. The top edge is the bottom of
 * the header padding, so cards tip as they slide under the glass header. Reads scroll state only
 * in the layer, so it never recomposes.
 */
private fun Modifier.rolodexDepth(enabled: Boolean, gridState: LazyGridState, key: Long): Modifier {
    if (!enabled) return this
    return graphicsLayer {
        val info = gridState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return@graphicsLayer
        val top = info.viewportStartOffset + info.beforeContentPadding
        val viewport = (info.viewportEndOffset - top).toFloat()
        if (viewport <= 0f) return@graphicsLayer
        val band = viewport * EDGE_BAND_FRACTION
        val center = item.offset.y + item.size.height / 2f
        // Only an edge the list can scroll past tips cards back, so a list resting at the top (or a
        // short list) keeps its first and last cards flat.
        val nearTop = if (gridState.canScrollBackward) edgeAmount(center - top, band) else 0f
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

private val MIN_CARD_COLUMN_WIDTH = 360.dp
private val MIN_TILE_WIDTH = 150.dp
private val SECTION_TOP_PADDING = 6.dp
private const val EDGE_BAND_FRACTION = 0.18f
private const val EDGE_TILT_DEGREES = 14f
private const val EDGE_SHRINK = 0.08f
private const val DEPTH_CAMERA_DISTANCE = 12f
private const val CENTER = 0.5f
private const val EntranceWindowMillis = 600L
