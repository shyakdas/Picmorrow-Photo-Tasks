package com.picmorrow.feature.completed

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.home.presentation.model.HomeTab
import com.picmorrow.feature.home.presentation.screen.HomeScreen
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.testing.stillSnapshot
import com.picmorrow.ui.theme.PicmorrowTheme
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class CompletedScreenScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun completed_tasks_light() {
        paparazzi.stillSnapshot { CompletedSnapshotContent(darkTheme = false, populated = true) }
    }

    @Test
    fun completed_tasks_dark() {
        paparazzi.stillSnapshot { CompletedSnapshotContent(darkTheme = true, populated = true) }
    }

    @Test
    fun completed_empty_light() {
        paparazzi.stillSnapshot { CompletedSnapshotContent(darkTheme = false) }
    }

    @Test
    fun completed_empty_dark() {
        paparazzi.stillSnapshot { CompletedSnapshotContent(darkTheme = true) }
    }
}

@Composable
private fun CompletedSnapshotContent(darkTheme: Boolean, populated: Boolean = false) {
    PicmorrowTheme(darkTheme = darkTheme) {
        HomeScreen(
            darkTheme = darkTheme,
            initialTab = HomeTab.Completed,
            onTakePhotoClick = {},
            onSettingsClick = {},
            contentState = if (populated) {
                HomeContentState(
                    completedTasks = listOf(
                        completedTask(1, TaskCategory.Parking, "Car - B2, pillar C14", "2026-09-07T12:00:00Z"),
                        completedTask(2, TaskCategory.Buy, "Check this bulb size", "2026-09-06T12:00:00Z"),
                        completedTask(3, TaskCategory.Buy, "Find this coffee again", "2026-09-05T12:00:00Z"),
                        completedTask(
                            4,
                            TaskCategory.Remember,
                            "Router cable position",
                            "2026-09-03T12:00:00Z",
                            isSavedToGallery = true,
                        ),
                    ),
                )
            } else {
                HomeContentState()
            },
        )
    }
}

private fun completedTask(
    id: Long,
    category: TaskCategory,
    title: String,
    iso: String,
    isSavedToGallery: Boolean = false,
): PhotoTask = PhotoTask(
    id = id,
    photoPath = "",
    category = category,
    title = title,
    notes = "",
    reminderAtMillis = null,
    completedAtMillis = Instant.parse(iso).toEpochMilli(),
    isSavedToGallery = isSavedToGallery,
)
