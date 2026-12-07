package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline
import com.picmorrow.resources.Res
import com.picmorrow.resources.welcome_body
import com.picmorrow.resources.welcome_story_hint
import com.picmorrow.resources.welcome_story_list_body
import com.picmorrow.resources.welcome_story_list_title
import com.picmorrow.resources.welcome_story_reminder_body
import com.picmorrow.resources.welcome_story_reminder_title
import com.picmorrow.resources.welcome_story_snap_body
import com.picmorrow.resources.welcome_story_snap_title
import com.picmorrow.resources.welcome_story_start_hint
import com.picmorrow.resources.welcome_story_step
import com.picmorrow.resources.welcome_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** The title and body for each chapter; the first one is the classic welcome copy. */
private val ChapterCopy: List<Pair<StringResource, StringResource>> = listOf(
    Res.string.welcome_title to Res.string.welcome_body,
    Res.string.welcome_story_snap_title to Res.string.welcome_story_snap_body,
    Res.string.welcome_story_reminder_title to Res.string.welcome_story_reminder_body,
    Res.string.welcome_story_list_title to Res.string.welcome_story_list_body,
)

/**
 * The caption under the story. It fades between chapters as the story scrolls; every caption is laid out
 * (the others invisible and hidden from accessibility) so the area keeps the tallest one's height.
 */
@Composable
fun WelcomeStoryCaption(
    state: WelcomeStoryState,
    secondaryTextColor: Color,
    modifier: Modifier = Modifier,
) {
    val chapter by remember(state) { derivedStateOf { WelcomeStoryTimeline.chapterAt(state.progress) } }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val progress = state.progress
                alpha = WelcomeStoryTimeline.captionAlpha(progress)
                translationY = (progress.roundToInt() - progress) * CAPTION_DRIFT.toPx()
            },
    ) {
        ChapterCopy.forEachIndexed { index, (title, body) ->
            val hidden = if (index == chapter) Modifier else Modifier.alpha(0f).clearAndSetSemantics { }
            Column(modifier = hidden.fillMaxWidth()) {
                Text(
                    text = stringResource(title),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.headlineMedium.copy(lineBreak = LineBreak.Heading),
                )
                Spacer(modifier = Modifier.height(CAPTION_SPACING))
                Text(
                    text = stringResource(body),
                    color = secondaryTextColor,
                    style = MaterialTheme.typography.bodyLarge.copy(lineBreak = LineBreak.Paragraph),
                )
            }
        }
    }
}

/** Step dots with a coral marker that slides with the scroll, plus a swipe hint that fades once you start. */
@Composable
fun WelcomeStoryProgress(
    state: WelcomeStoryState,
    secondaryTextColor: Color,
    modifier: Modifier = Modifier,
) {
    val chapter by remember(state) { derivedStateOf { WelcomeStoryTimeline.chapterAt(state.progress) } }
    val stepLabel = stringResource(Res.string.welcome_story_step, chapter + 1, WelcomeStoryTimeline.ChapterCount)
    val dotColor = secondaryTextColor.copy(alpha = DOT_ALPHA)
    val markerColor = MaterialTheme.colorScheme.primary
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Canvas(
            modifier = Modifier
                .size(width = DOT_SPACING * (WelcomeStoryTimeline.ChapterCount - 1) + MARKER_RADIUS * 2, DOT_ROW_HEIGHT)
                .semantics { contentDescription = stepLabel },
        ) {
            val spacing = DOT_SPACING.toPx()
            val start = MARKER_RADIUS.toPx()
            repeat(WelcomeStoryTimeline.ChapterCount) { index ->
                drawCircle(dotColor, DOT_RADIUS.toPx(), Offset(start + spacing * index, center.y))
            }
            drawCircle(markerColor, MARKER_RADIUS.toPx(), Offset(start + spacing * state.progress, center.y))
        }
        Spacer(modifier = Modifier.width(HINT_SPACING))
        Box {
            Text(
                text = stringResource(Res.string.welcome_story_hint),
                color = secondaryTextColor,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.graphicsLayer {
                    alpha = 1f - WelcomeStoryTimeline.segment(state.progress, 0f, HINT_FADE_END)
                },
            )
            // On the last chapter, point to the one more swipe that brings in the start buttons.
            Text(
                text = stringResource(Res.string.welcome_story_start_hint),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.graphicsLayer {
                    val arriving = WelcomeStoryTimeline.segment(
                        state.progress,
                        WelcomeStoryTimeline.LastProgress - HINT_FADE_END,
                        WelcomeStoryTimeline.LastProgress,
                    )
                    alpha = arriving * (1f - state.actionsReveal)
                },
            )
        }
    }
}

private val CAPTION_SPACING = 12.dp
private val CAPTION_DRIFT = 24.dp
private val DOT_SPACING = 16.dp
private val DOT_ROW_HEIGHT = 12.dp
private val DOT_RADIUS = 3.dp
private val MARKER_RADIUS = 5.dp
private val HINT_SPACING = 12.dp
private const val DOT_ALPHA = 0.45f
private const val HINT_FADE_END = 0.3f
