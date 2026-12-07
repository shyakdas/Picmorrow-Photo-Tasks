package com.picmorrow.feature.home.presentation.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskEmptyState
import com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskList
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskEmptyStateConfig
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.feature.phototasks.presentation.common.model.TaskListLayout
import com.picmorrow.feature.phototasks.presentation.common.model.activeSectionTime
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_empty_body
import com.picmorrow.resources.active_empty_title
import com.picmorrow.resources.active_take_photo
import com.picmorrow.resources.ic_empty_camera

@Composable
@Suppress("LongParameterList")
fun ActiveScreen(
    tasks: List<PhotoTask>,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    onCompleteClick: (Long) -> Unit,
    onTaskClick: (Long) -> Unit,
    onTakePhotoClick: () -> Unit,
    modifier: Modifier = Modifier,
    layout: TaskListLayout = TaskListLayout.Cards,
    topPadding: Dp = 8.dp,
) {
    if (tasks.isNotEmpty()) {
        PhotoTaskList(
            tasks = tasks,
            colors = colors,
            darkTheme = darkTheme,
            onCompleteClick = onCompleteClick,
            onTaskClick = onTaskClick,
            sectionTimeOf = { it.activeSectionTime() },
            modifier = modifier,
            layout = layout,
            topPadding = topPadding,
        )
    } else {
        PhotoTaskEmptyState(
            config = PhotoTaskEmptyStateConfig(
                titleRes = Res.string.active_empty_title,
                bodyRes = Res.string.active_empty_body,
                actionRes = Res.string.active_take_photo,
                iconRes = Res.drawable.ic_empty_camera,
                showMascot = true,
            ),
            colors = colors,
            onActionClick = onTakePhotoClick,
            modifier = modifier.fillMaxSize().padding(top = topPadding),
        )
    }
}
