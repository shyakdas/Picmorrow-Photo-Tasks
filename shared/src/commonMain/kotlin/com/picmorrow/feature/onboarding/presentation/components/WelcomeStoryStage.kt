package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryColors
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline
import com.picmorrow.resources.Res
import com.picmorrow.resources.welcome_story_next
import com.picmorrow.resources.welcome_story_photo_caption
import com.picmorrow.resources.welcome_story_reminder_chip
import com.picmorrow.resources.welcome_story_sign_bay
import com.picmorrow.resources.welcome_story_sign_level
import com.picmorrow.resources.welcome_story_task_milk
import com.picmorrow.resources.welcome_story_task_parcel
import com.picmorrow.resources.welcome_story_task_parking
import com.picmorrow.ui.mascot.KaiClip
import com.picmorrow.ui.mascot.KaiMascot
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * The welcome story's picture: a car park photo becomes a Polaroid, gets a reminder at night and lands in
 * the task list, all drawn in code and scrubbed by [state]'s scroll progress. Kai waves at the start and
 * cheers at the end, his Lottie clip following the scroll too. Tapping the picture shows the next step.
 */
@Composable
fun WelcomeStoryStage(
    state: WelcomeStoryState,
    modifier: Modifier = Modifier,
) {
    val colors = WelcomeStoryColors.forTheme(isPicmorrowDarkTheme())
    val labels = rememberWelcomeStoryLabels()
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()
    val animate = motionEnabled()
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(STAGE_CORNER))
            .clickable(
                interactionSource = null,
                indication = null,
                onClickLabel = stringResource(Res.string.welcome_story_next),
                role = Role.Button,
            ) { scope.launch { state.showNext(animate) } },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawWelcomeStory(WelcomeStoryDrawContext(state.progress, colors, labels, textMeasurer))
        }
        // Lottie loads asynchronously, so previews and snapshots leave Kai out.
        if (!LocalInspectionMode.current) {
            StoryKai(state = state, size = minOf(maxWidth, maxHeight) * KAI_SIZE_FRACTION)
        }
    }
}

private fun DrawScope.drawWelcomeStory(story: WelcomeStoryDrawContext) {
    drawStoryBackdrop(story)
    drawPhone(story)
    drawTaskList(story)
    drawPolaroid(story)
    drawReminderChip(story)
    drawShutterFlash(story)
}

@Composable
private fun BoxScope.StoryKai(state: WelcomeStoryState, size: Dp) {
    val waving by remember(state) { derivedStateOf { state.progress < KAI_WAVE_END } }
    val cheering by remember(state) { derivedStateOf { state.progress > KAI_CHEER_START } }
    if (waving) {
        KaiMascot(
            clip = KaiClip.Hello,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(size)
                .graphicsLayer { alpha = 1f - WelcomeStoryTimeline.segment(state.progress, 0f, KAI_WAVE_END) },
        )
    }
    if (cheering) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(size)
                .graphicsLayer {
                    val enter = WelcomeStoryTimeline.segment(state.progress, KAI_CHEER_START, KAI_CHEER_SETTLED)
                    alpha = enter
                    translationY = (1f - enter) * this.size.height * KAI_RISE_FRACTION
                },
        ) {
            KaiMascot(
                clip = KaiClip.Wow,
                modifier = Modifier.fillMaxSize(),
                progress = {
                    WelcomeStoryTimeline.segment(state.progress, KAI_CHEER_START, WelcomeStoryTimeline.LastProgress)
                },
            )
        }
    }
}

@Composable
private fun rememberWelcomeStoryLabels(): WelcomeStoryLabels {
    val signLevel = stringResource(Res.string.welcome_story_sign_level)
    val signBay = stringResource(Res.string.welcome_story_sign_bay)
    val photoCaption = stringResource(Res.string.welcome_story_photo_caption)
    val reminder = stringResource(Res.string.welcome_story_reminder_chip)
    val parking = stringResource(Res.string.welcome_story_task_parking)
    val parcel = stringResource(Res.string.welcome_story_task_parcel)
    val milk = stringResource(Res.string.welcome_story_task_milk)
    return remember(signLevel, signBay, photoCaption, reminder, parking, parcel, milk) {
        WelcomeStoryLabels(signLevel, signBay, photoCaption, reminder, listOf(parking, parcel, milk))
    }
}

private val STAGE_CORNER = 28.dp
private const val KAI_SIZE_FRACTION = 0.34f
private const val KAI_WAVE_END = 0.25f
private const val KAI_CHEER_START = 2.5f
private const val KAI_CHEER_SETTLED = 2.75f
private const val KAI_RISE_FRACTION = 0.4f
