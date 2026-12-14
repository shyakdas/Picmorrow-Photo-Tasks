@file:Suppress("MagicNumber", "LongMethod")

package com.picmorrow.feature.taskdetails.presentation.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.LogSheetOpened
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.presentation.common.components.CapturedPhotoImage
import com.picmorrow.feature.phototasks.presentation.common.components.CategoryBadge
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.taskdetails.presentation.components.TaskCompletionBottomSheet
import com.picmorrow.feature.taskdetails.presentation.components.TaskDetailsTopBar
import com.picmorrow.feature.taskdetails.presentation.components.TaskNotFound
import com.picmorrow.feature.taskdetails.presentation.components.TaskShareSheet
import com.picmorrow.feature.taskdetails.presentation.model.TaskDetailsUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.task_details_captured
import com.picmorrow.resources.task_details_completed
import com.picmorrow.resources.task_details_completing
import com.picmorrow.resources.task_details_done_stamp
import com.picmorrow.resources.task_details_mark_done
import com.picmorrow.resources.task_details_notes
import com.picmorrow.ui.accessibility.a11yHeading
import com.picmorrow.ui.mascot.KaiClip
import com.picmorrow.ui.mascot.LocalMascot
import com.picmorrow.ui.motion.ConfettiBurst
import com.picmorrow.ui.motion.FlipCard
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.glassBackdrop
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.motion.sharedTaskPhoto
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.scroll.collapseFraction
import com.picmorrow.ui.theme.ConfettiColors
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.DarkBorder
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.DarkSurfaceRaised
import com.picmorrow.ui.theme.LightBorder
import com.picmorrow.ui.theme.LightNavigationBar
import com.picmorrow.ui.theme.LightSecondaryText
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import org.jetbrains.compose.resources.stringResource

@Composable
@Suppress("LongParameterList")
fun TaskDetailsScreen(
    uiState: TaskDetailsUiState,
    onBackClick: () -> Unit,
    onSaveToGalleryClick: () -> Unit,
    onDeletePhotoAndTaskClick: () -> Unit,
    onReviewLaterClick: () -> Unit,
    modifier: Modifier = Modifier,
    onErrorShown: () -> Unit = {},
    darkTheme: Boolean = isPicmorrowDarkTheme(),
    onShareImage: (suspend (ImageBitmap) -> Unit)? = null,
) {
    var showCompletionSheet by rememberSaveable { mutableStateOf(false) }
    var showShareSheet by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessageRes = (uiState as? TaskDetailsUiState.Content)?.errorMessageRes
    val errorMessage = errorMessageRes?.let { stringResource(it) }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            // The sheet is a separate window, so close it or it would hide the message.
            showCompletionSheet = false
            snackbarHostState.showSnackbar(errorMessage)
            onErrorShown()
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        TaskDetailsBody(
            uiState = uiState,
            onBackClick = onBackClick,
            onDeleteClick = onDeletePhotoAndTaskClick,
            onMarkDoneClick = { showCompletionSheet = true },
            darkTheme = darkTheme,
            onShareClick = onShareImage?.let { { showShareSheet = true } },
        )
        Box(modifier = Modifier.fillMaxSize().navigationBarsPadding(), contentAlignment = Alignment.BottomCenter) {
            SnackbarHost(hostState = snackbarHostState)
        }
    }

    val content = uiState as? TaskDetailsUiState.Content
    if (showCompletionSheet && content != null && content.task.completedAtMillis == null) {
        LogSheetOpened(AnalyticsEvent.Sheet.TaskCompletion)
        TaskCompletionBottomSheet(
            isProcessing = content.isCompleting,
            darkTheme = darkTheme,
            onDismiss = { showCompletionSheet = false },
            onSaveToGallery = onSaveToGalleryClick,
            onDeletePhotoAndTask = onDeletePhotoAndTaskClick,
            onReviewLater = onReviewLaterClick,
        )
    }
    if (showShareSheet && content != null && onShareImage != null) {
        LogSheetOpened(AnalyticsEvent.Sheet.TaskShare)
        TaskShareSheet(
            task = content.task,
            darkTheme = darkTheme,
            onDismiss = { showShareSheet = false },
            onShare = { image ->
                onShareImage(image)
                showShareSheet = false
            },
        )
    }
}

@Composable
@Suppress("LongParameterList")
private fun TaskDetailsBody(
    uiState: TaskDetailsUiState,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMarkDoneClick: () -> Unit,
    darkTheme: Boolean,
    onShareClick: (() -> Unit)?,
) {
    when (uiState) {
        TaskDetailsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        TaskDetailsUiState.NotFound -> TaskNotFound(onBackClick)
        TaskDetailsUiState.Deleted -> Unit
        is TaskDetailsUiState.Content -> TaskDetailsContent(
            task = uiState.task,
            isCompleting = uiState.isCompleting,
            onBackClick = onBackClick,
            onDeleteClick = onDeleteClick,
            onMarkDoneClick = onMarkDoneClick,
            darkTheme = darkTheme,
            onShareClick = onShareClick,
        )
    }
}

@Preview(
    name = "Task Details - Light",
    showBackground = true,
    showSystemUi = true,
    widthDp = TASK_DETAILS_PREVIEW_WIDTH,
    heightDp = TASK_DETAILS_PREVIEW_HEIGHT,
    uiMode = PreviewUiMode.NightNo,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun TaskDetailsScreenLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        TaskDetailsScreen(
            uiState = TaskDetailsUiState.Content(previewTask),
            onBackClick = {},
            onSaveToGalleryClick = {},
            onDeletePhotoAndTaskClick = {},
            onReviewLaterClick = {},
            darkTheme = false,
        )
    }
}

@Preview(
    name = "Task Details - Dark",
    showBackground = true,
    showSystemUi = true,
    widthDp = TASK_DETAILS_PREVIEW_WIDTH,
    heightDp = TASK_DETAILS_PREVIEW_HEIGHT,
    uiMode = PreviewUiMode.NightYes,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun TaskDetailsScreenDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        TaskDetailsScreen(
            uiState = TaskDetailsUiState.Content(
                previewTask.copy(completedAtMillis = PREVIEW_CAPTURED_AT + ONE_DAY_MILLIS),
            ),
            onBackClick = {},
            onSaveToGalleryClick = {},
            onDeletePhotoAndTaskClick = {},
            onReviewLaterClick = {},
            darkTheme = true,
        )
    }
}

private const val TASK_DETAILS_PREVIEW_WIDTH = 393
private const val TASK_DETAILS_PREVIEW_HEIGHT = 852
private const val ONE_DAY_MILLIS = 86_400_000L
private const val PREVIEW_CAPTURED_AT = 1_757_324_800_000L

private val previewTask = PhotoTask(
    id = 1,
    photoPath = "",
    category = TaskCategory.Parking,
    title = "Car - B2, pillar C14",
    notes = "Near the lift",
    reminderAtMillis = null,
    completedAtMillis = null,
    capturedAtMillis = PREVIEW_CAPTURED_AT,
)

@Composable
@Suppress("LongParameterList")
private fun TaskDetailsContent(
    task: PhotoTask,
    isCompleting: Boolean,
    onBackClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMarkDoneClick: () -> Unit,
    darkTheme: Boolean,
    onShareClick: (() -> Unit)?,
) {
    val active = task.completedAtMillis == null
    val secondary = if (darkTheme) DarkSecondaryText else LightSecondaryText
    val cardBackground = if (darkTheme) DarkSurfaceRaised else LightNavigationBar
    val border = if (darkTheme) DarkBorder else LightBorder
    val scrollState = rememberScrollState()
    val glassRangePx = with(LocalDensity.current) { GLASS_RANGE.toPx() }
    val parallax = motionEnabled()
    val haptics = rememberHaptics()
    val mascot = LocalMascot.current
    // Completing the task while this screen is open earns a confetti burst and a success haptic.
    var confettiTrigger by remember { mutableIntStateOf(0) }
    val wasActive = remember { BooleanHolder(active) }
    LaunchedEffect(active) {
        if (wasActive.value && !active) {
            confettiTrigger++
            haptics.confirm()
            mascot.cheer(KaiClip.Wow)
        }
        wasActive.value = active
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = DETAILS_CONTENT_MAX_WIDTH)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            TaskDetailsTopBar(
                modifier = Modifier
                    .zIndex(1f)
                    .glassBackdrop(
                        fraction = scrollState.collapseFraction(glassRangePx),
                        color = MaterialTheme.colorScheme.background,
                        hairline = MaterialTheme.colorScheme.outlineVariant,
                    ),
                onBackClick = onBackClick,
                showDeleteAction = !active,
                deleteActionEnabled = !isCompleting,
                onDeleteClick = onDeleteClick,
                onShareClick = onShareClick,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
            ) {
                // The photo drifts slower than the page (parallax) and turns over to a DONE stamp when completed.
                FlipCard(
                    flipped = !active,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = DETAILS_IMAGE_MAX_WIDTH)
                        .fillMaxWidth()
                        .aspectRatio(1.1f)
                        .graphicsLayer {
                            if (parallax) translationY = scrollState.value * PARALLAX_FACTOR
                        },
                    back = { DoneStampFace(task = task) },
                ) {
                    CapturedPhotoImage(
                        photoPath = task.photoPath,
                        modifier = Modifier
                            .fillMaxSize()
                            .sharedTaskPhoto(task.id)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
                Spacer(Modifier.height(20.dp))
                CategoryBadge(category = PhotoTaskCategory.of(task.category))
                Spacer(Modifier.height(18.dp))
                Text(
                    task.title,
                    modifier = Modifier.a11yHeading(),
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (task.capturedAtMillis > 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(
                            Res.string.task_details_captured,
                            formatDate(task.capturedAtMillis, AppDateFormat.DayMonthYear),
                        ),
                        color = secondary,
                        fontSize = 15.sp,
                    )
                }
                if (task.notes.isNotBlank()) {
                    Spacer(Modifier.height(20.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = cardBackground,
                        border = BorderStroke(1.dp, border),
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                stringResource(Res.string.task_details_notes),
                                color = secondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(task.notes, fontSize = 17.sp, lineHeight = 24.sp)
                        }
                    }
                }
                task.completedAtMillis?.let {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(
                            Res.string.task_details_completed,
                            formatDate(it, AppDateFormat.DayMonthYear),
                        ),
                        color = secondary,
                        fontSize = 15.sp,
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
            if (active) {
                val markDoneInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onMarkDoneClick,
                    enabled = !isCompleting,
                    interactionSource = markDoneInteraction,
                    modifier = Modifier
                        .pressBounce(markDoneInteraction)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 24.dp)
                        .widthIn(max = DETAILS_IMAGE_MAX_WIDTH)
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(
                        if (isCompleting) {
                            stringResource(Res.string.task_details_completing)
                        } else {
                            stringResource(Res.string.task_details_mark_done)
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        ConfettiBurst(trigger = confettiTrigger, colors = ConfettiColors, modifier = Modifier.fillMaxSize())
    }
}

/** Back of the photo card: the photo, dimmed, with a rubber-stamp DONE that thumps down onto it. */
@Composable
private fun DoneStampFace(task: PhotoTask) {
    val animate = motionEnabled()
    val stampScale = remember { Animatable(if (animate) STAMP_START_SCALE else 1f) }
    LaunchedEffect(Unit) { stampScale.animateTo(1f, PicmorrowMotion.bouncy()) }
    Box(
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        CapturedPhotoImage(
            photoPath = task.photoPath,
            modifier = Modifier.fillMaxSize().sharedTaskPhoto(task.id).graphicsLayer { alpha = DONE_PHOTO_ALPHA },
        )
        Text(
            text = stringResource(Res.string.task_details_done_stamp),
            color = Coral,
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 4.sp,
            modifier = Modifier
                .graphicsLayer {
                    rotationZ = STAMP_ROTATION
                    scaleX = stampScale.value
                    scaleY = stampScale.value
                }
                .background(Color.White.copy(alpha = STAMP_BACKGROUND_ALPHA), RoundedCornerShape(12.dp))
                .border(4.dp, Coral, RoundedCornerShape(12.dp))
                .padding(horizontal = 20.dp, vertical = 6.dp),
        )
    }
}

/** Plain holder so an effect can compare against the previous value without recomposing. */
private class BooleanHolder(var value: Boolean)

private val DETAILS_CONTENT_MAX_WIDTH = 960.dp
private val DETAILS_IMAGE_MAX_WIDTH = 640.dp
private const val PARALLAX_FACTOR = 0.35f
private const val STAMP_START_SCALE = 1.8f
private const val STAMP_ROTATION = -14f
private const val STAMP_BACKGROUND_ALPHA = 0.85f
private const val DONE_PHOTO_ALPHA = 0.55f

private val GLASS_RANGE = 48.dp
