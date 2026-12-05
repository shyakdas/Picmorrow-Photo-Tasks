package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.cascadeIn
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
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = MIN_TASK_COLUMN_WIDTH),
        modifier = modifier,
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
                    .cascadeIn(index, play = !hasEntered),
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

private val MIN_TASK_COLUMN_WIDTH = 360.dp
private const val EntranceWindowMillis = 600L
