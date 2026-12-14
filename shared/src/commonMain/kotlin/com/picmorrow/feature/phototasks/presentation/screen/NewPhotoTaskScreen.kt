@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.phototasks.presentation.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.LocalAnalyticsTracker
import com.picmorrow.core.analytics.LogSheetOpened
import com.picmorrow.feature.phototasks.domain.model.PhotoTaskDraft
import com.picmorrow.feature.phototasks.domain.reading.PhotoDeadline
import com.picmorrow.feature.phototasks.domain.reading.reminderAtMillis
import com.picmorrow.feature.phototasks.presentation.common.components.ParkingSpotBadge
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.components.CapturedPhotoCard
import com.picmorrow.feature.phototasks.presentation.components.CategorySelector
import com.picmorrow.feature.phototasks.presentation.components.FieldLabel
import com.picmorrow.feature.phototasks.presentation.components.NewPhotoTaskTopBar
import com.picmorrow.feature.phototasks.presentation.components.PhotoDeadlineChip
import com.picmorrow.feature.phototasks.presentation.components.ReminderBottomSheet
import com.picmorrow.feature.phototasks.presentation.components.ReminderDateTimePicker
import com.picmorrow.feature.phototasks.presentation.components.ReminderRow
import com.picmorrow.feature.phototasks.presentation.components.SaveTaskButton
import com.picmorrow.feature.phototasks.presentation.components.TaskNoteCard
import com.picmorrow.feature.phototasks.presentation.model.PhotoReadingUiState
import com.picmorrow.feature.phototasks.presentation.model.PhotoTaskSaveUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_category_label
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.motion.shakeOn
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Suppress("LongMethod", "LongParameterList")
@Composable
fun NewPhotoTaskScreen(
    photoPath: String,
    selectedCategory: PhotoTaskCategory?,
    onCancelClick: () -> Unit,
    onRetakeClick: () -> Unit,
    onSaveClick: (PhotoTaskDraft) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isPicmorrowDarkTheme(),
    saveState: PhotoTaskSaveUiState = PhotoTaskSaveUiState(),
    onFormChanged: () -> Unit = {},
    readingState: PhotoReadingUiState = PhotoReadingUiState.Idle,
) {
    val colors = newPhotoTaskColors(darkTheme)
    val haptics = rememberHaptics()
    LaunchedEffect(saveState.errorMessageRes) {
        if (saveState.errorMessageRes != null) haptics.reject()
    }
    var title by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    // Null until the user picks one or the photo's text has been read; see the effect below.
    var currentCategory by rememberSaveable { mutableStateOf(selectedCategory) }
    var reminderAtMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var showReminderSheet by rememberSaveable { mutableStateOf(false) }
    var showDateTimePicker by rememberSaveable { mutableStateOf(false) }
    var readingRevealed by rememberSaveable { mutableStateOf(false) }
    var suggestionApplied by rememberSaveable { mutableStateOf(false) }
    var spotLabel by rememberSaveable { mutableStateOf<String?>(null) }
    val analytics = LocalAnalyticsTracker.current
    val animateTyping = motionEnabled()

    // Once the overlay has shown where the text came from, the suggestion types itself into any
    // field the user has left empty. It never overwrites something they typed.
    val suggestion = (readingState as? PhotoReadingUiState.Found)?.suggestion

    // A deadline on the photo (a meter's expiry, a "collect by" date) becomes a one-tap reminder,
    // timed for the category: just before a parking meter runs out, the evening before for shopping.
    val deadline = (readingState as? PhotoReadingUiState.Found)?.deadline
    val deadlineReminderAt = rememberDeadlineReminderAt(deadline, currentCategory)

    // With no category picked before the shot, the photo's text picks one once it has been read, and
    // Remember is the fallback when the text names none. A category the user tapped is never changed.
    LaunchedEffect(readingState) {
        if (currentCategory == null) currentCategory = categoryFromReading(readingState)
    }
    LaunchedEffect(readingRevealed, suggestion) {
        if (!readingRevealed || suggestion == null || suggestionApplied) return@LaunchedEffect
        suggestionApplied = true
        spotLabel = suggestion.parkingSpot
        if (notes.isBlank()) notes = suggestion.notes
        if (title.isNotBlank()) return@LaunchedEffect
        haptics.tick()
        if (animateTyping) {
            for (length in 1..suggestion.title.length) {
                if (title != suggestion.title.take(length - 1)) return@LaunchedEffect
                title = suggestion.title.take(length)
                delay(TYPING_STEP_MILLIS)
            }
        } else {
            title = suggestion.title
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = FORM_CONTENT_MAX_WIDTH)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = SCREEN_HORIZONTAL_PADDING),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Spacer(modifier = Modifier.height(TOP_SPACING))

                    NewPhotoTaskTopBar(
                        colors = colors,
                        onCancelClick = onCancelClick,
                    )

                    Spacer(modifier = Modifier.height(PHOTO_TOP_SPACING))

                    CapturedPhotoCard(
                        photoPath = photoPath,
                        colors = colors,
                        onRetakeClick = onRetakeClick,
                        readingState = readingState,
                        onReadingRevealed = { readingRevealed = true },
                    )

                    Spacer(modifier = Modifier.height(SECTION_TOP_SPACING))

                    FieldLabel(
                        text = stringResource(Res.string.new_photo_task_category_label),
                        colors = colors,
                    )

                    Spacer(modifier = Modifier.height(CATEGORY_LABEL_BOTTOM_SPACING))

                    CategorySelector(
                        selectedCategory = currentCategory,
                        colors = colors,
                        onCategorySelected = {
                            analytics.logEvent(AnalyticsEvent.TaskCategoryChanged(it.name))
                            currentCategory = it
                            onFormChanged()
                        },
                    )

                    Spacer(modifier = Modifier.height(FIELD_TOP_SPACING))

                    TaskNoteCard(
                        title = title,
                        onTitleChange = {
                            title = it
                            onFormChanged()
                        },
                        notes = notes,
                        onNotesChange = {
                            notes = it
                            onFormChanged()
                        },
                        category = currentCategory,
                        colors = colors,
                    )

                    ParkingSpotRow(
                        spotLabel = spotLabelFor(spotLabel, currentCategory),
                        colors = colors,
                        onRemove = {
                            analytics.logEvent(AnalyticsEvent.ParkingSpotRemoved)
                            spotLabel = null
                            onFormChanged()
                        },
                    )

                    Spacer(modifier = Modifier.height(REMINDER_TOP_SPACING))

                    ReminderRow(
                        colors = colors,
                        reminderAtMillis = reminderAtMillis,
                        onClick = { showReminderSheet = true },
                    )

                    DeadlineReminderSuggestion(
                        readingRevealed = readingRevealed,
                        reminderSet = reminderAtMillis != null,
                        deadline = deadline,
                        reminderAt = deadlineReminderAt,
                        colors = colors,
                        onPick = { pickedAt ->
                            analytics.logEvent(AnalyticsEvent.ReminderSet(AnalyticsEvent.ReminderChoice.Deadline))
                            haptics.tick()
                            reminderAtMillis = pickedAt
                            onFormChanged()
                        },
                    )

                    Spacer(modifier = Modifier.height(BOTTOM_SPACING))
                }

                saveState.errorMessageRes?.let { messageRes ->
                    Text(
                        text = stringResource(messageRes),
                        color = colors.limitReached,
                        fontSize = SAVE_ERROR_TEXT_SIZE,
                        modifier = Modifier.padding(bottom = SAVE_ERROR_BOTTOM_SPACING),
                    )
                }

                SaveTaskButton(
                    onSaveClick = {
                        onSaveClick(
                            PhotoTaskDraft(
                                photoPath = photoPath,
                                category = currentCategory.orRemember().taskCategory,
                                title = title,
                                notes = notes,
                                reminderAtMillis = reminderAtMillis,
                                spotLabel = spotLabelFor(spotLabel, currentCategory),
                            ),
                        )
                    },
                    isSaving = saveState.isSaving,
                    modifier = Modifier.fillMaxWidth().shakeOn(saveState.errorMessageRes),
                )

                Spacer(modifier = Modifier.height(BOTTOM_SPACING))
            }
        }
    }

    if (showReminderSheet) {
        ReminderBottomSheet(
            darkTheme = darkTheme,
            onDismiss = { showReminderSheet = false },
            onPresetSelected = { reminderTime ->
                reminderAtMillis = reminderTime
                onFormChanged()
                showReminderSheet = false
            },
            onChooseCustom = {
                showReminderSheet = false
                showDateTimePicker = true
            },
            onRemove = {
                analytics.logEvent(AnalyticsEvent.ReminderRemoved)
                reminderAtMillis = null
                onFormChanged()
                showReminderSheet = false
            },
        )
    }

    if (showDateTimePicker) {
        LogSheetOpened(AnalyticsEvent.Sheet.ReminderDateTime)
        ReminderDateTimePicker(
            currentReminderMillis = reminderAtMillis,
            onSelected = {
                analytics.logEvent(AnalyticsEvent.ReminderSet(AnalyticsEvent.ReminderChoice.Custom))
                reminderAtMillis = it
                onFormChanged()
                showDateTimePicker = false
            },
            onDismiss = { showDateTimePicker = false },
        )
    }
}

/** The spot read from the photo, as a removable badge; nothing when there is no spot. */
@Composable
private fun ParkingSpotRow(spotLabel: String?, colors: NewPhotoTaskColors, onRemove: () -> Unit) {
    if (spotLabel == null) return
    Spacer(modifier = Modifier.height(SPOT_BADGE_TOP_SPACING))
    ParkingSpotBadge(label = spotLabel, textColor = colors.primaryText, onRemove = onRemove)
}

/** A spot only belongs to a parking task: switching category away from Parking drops it. */
private fun spotLabelFor(spotLabel: String?, category: PhotoTaskCategory?): String? =
    spotLabel.takeIf { category == PhotoTaskCategory.Parking }

/** When to remind for [deadline], timed for [category]; null with no deadline or none still ahead. */
@OptIn(ExperimentalTime::class)
@Composable
private fun rememberDeadlineReminderAt(deadline: PhotoDeadline?, category: PhotoTaskCategory?): Long? =
    remember(deadline, category) {
        deadline?.reminderAtMillis(
            category = category.orRemember().taskCategory,
            now = Clock.System.now(),
            timeZone = TimeZone.currentSystemDefault(),
        )
    }

/** The one-tap reminder suggested by a deadline on the photo, shown until a reminder is set. */
@Suppress("LongParameterList")
@Composable
private fun DeadlineReminderSuggestion(
    readingRevealed: Boolean,
    reminderSet: Boolean,
    deadline: PhotoDeadline?,
    reminderAt: Long?,
    colors: NewPhotoTaskColors,
    onPick: (Long) -> Unit,
) {
    AnimatedVisibility(visible = readingRevealed && !reminderSet && deadline != null && reminderAt != null) {
        if (deadline != null && reminderAt != null) {
            Column {
                Spacer(modifier = Modifier.height(DEADLINE_CHIP_TOP_SPACING))
                PhotoDeadlineChip(
                    sourceText = deadline.sourceText,
                    reminderAtMillis = reminderAt,
                    colors = colors,
                    onClick = { onPick(reminderAt) },
                )
            }
        }
    }
}

@Preview(showBackground = true, uiMode = PreviewUiMode.NightNo)
@Composable
@Suppress("UnusedPrivateMember")
private fun NewPhotoTaskScreenLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        NewPhotoTaskScreen(
            photoPath = "",
            selectedCategory = PhotoTaskCategory.Remember,
            onCancelClick = {},
            onRetakeClick = {},
            onSaveClick = {},
            darkTheme = false,
        )
    }
}

@Preview(showBackground = true, uiMode = PreviewUiMode.NightYes)
@Composable
@Suppress("UnusedPrivateMember")
private fun NewPhotoTaskScreenDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        NewPhotoTaskScreen(
            photoPath = "",
            selectedCategory = PhotoTaskCategory.Remember,
            onCancelClick = {},
            onRetakeClick = {},
            onSaveClick = {},
            darkTheme = true,
        )
    }
}

/**
 * The category the read photo text points to once reading has finished, with Remember as the
 * fallback when the text names none; null while the photo is still being read.
 */
private fun categoryFromReading(readingState: PhotoReadingUiState): PhotoTaskCategory? = when (readingState) {
    is PhotoReadingUiState.Found ->
        readingState.suggestion?.category?.let(PhotoTaskCategory::of) ?: PhotoTaskCategory.Remember
    PhotoReadingUiState.NothingFound -> PhotoTaskCategory.Remember
    else -> null
}

private fun PhotoTaskCategory?.orRemember(): PhotoTaskCategory = this ?: PhotoTaskCategory.Remember

private val SCREEN_HORIZONTAL_PADDING = 20.dp
private val FORM_CONTENT_MAX_WIDTH = 720.dp
private val TOP_SPACING = 18.dp
private val PHOTO_TOP_SPACING = 12.dp
private val SECTION_TOP_SPACING = 22.dp
private val CATEGORY_LABEL_BOTTOM_SPACING = 8.dp
private val FIELD_TOP_SPACING = 20.dp
private val REMINDER_TOP_SPACING = 20.dp
private val BOTTOM_SPACING = 22.dp
private val SPOT_BADGE_TOP_SPACING = 10.dp
private val DEADLINE_CHIP_TOP_SPACING = 10.dp
private val SAVE_ERROR_TEXT_SIZE = 13.sp
private val SAVE_ERROR_BOTTOM_SPACING = 8.dp
private const val TYPING_STEP_MILLIS = 28L
