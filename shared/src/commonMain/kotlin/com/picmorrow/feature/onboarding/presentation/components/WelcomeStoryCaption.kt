package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline
import com.picmorrow.resources.Res
import com.picmorrow.resources.welcome_body
import com.picmorrow.resources.welcome_story_list_body
import com.picmorrow.resources.welcome_story_list_title
import com.picmorrow.resources.welcome_story_reminder_body
import com.picmorrow.resources.welcome_story_reminder_title
import com.picmorrow.resources.welcome_story_snap_body
import com.picmorrow.resources.welcome_story_snap_title
import com.picmorrow.resources.welcome_title
import com.picmorrow.ui.accessibility.a11yHeading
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
                    modifier = Modifier.a11yHeading(),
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

private val CAPTION_SPACING = 12.dp
private val CAPTION_DRIFT = 24.dp
