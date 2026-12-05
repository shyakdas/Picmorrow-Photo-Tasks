package com.picmorrow.ui.mascot

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.mascot_got_it
import com.picmorrow.resources.mascot_wow
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Draws Kai over the whole app when a screen calls [MascotController.cheer]: he hops up from the
 * bottom-left corner with a speech bubble, plays his clip once and slides away. It never takes touches.
 */
@Composable
fun MascotOverlay(controller: MascotController, modifier: Modifier = Modifier) {
    val cheer = controller.cheer
    // Keep the last cheer around so its content stays visible while it animates out.
    var lastCheer by remember { mutableStateOf<MascotCheer?>(null) }
    SideEffect { if (cheer != null) lastCheer = cheer }
    val shown = cheer ?: lastCheer

    LaunchedEffect(cheer) {
        if (cheer != null) {
            delay(cheer.clip.showMillis)
            controller.dismiss(cheer)
        }
    }

    val animate = motionEnabled()
    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = cheer != null,
            enter = if (animate) {
                slideInVertically(PicmorrowMotion.bouncy()) { it } + fadeIn()
            } else {
                fadeIn()
            },
            exit = if (animate) slideOutVertically { it } + fadeOut() else fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = OVERLAY_START_PADDING, bottom = OVERLAY_BOTTOM_PADDING),
        ) {
            shown?.let { CheerContent(it) }
        }
    }
}

@Composable
private fun CheerContent(cheer: MascotCheer) {
    Column(horizontalAlignment = Alignment.Start) {
        SpeechBubble(text = cheer.bubbleText())
        // Keying on the id restarts the clip when the same cheer fires twice in a row.
        key(cheer.id) {
            KaiMascot(clip = cheer.clip, modifier = Modifier.size(MASCOT_SIZE))
        }
    }
}

@Composable
private fun SpeechBubble(text: String) {
    Surface(
        shape = RoundedCornerShape(BUBBLE_CORNER),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = BUBBLE_ELEVATION,
        modifier = Modifier
            .padding(start = BUBBLE_START_PADDING)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = BUBBLE_HORIZONTAL_PADDING, vertical = BUBBLE_VERTICAL_PADDING),
        )
    }
}

@Composable
private fun MascotCheer.bubbleText(): String = when (clip) {
    KaiClip.GotIt -> stringResource(Res.string.mascot_got_it)
    KaiClip.Wow -> stringResource(Res.string.mascot_wow)
    KaiClip.Hello -> ""
}

private val MASCOT_SIZE = 150.dp
private val OVERLAY_START_PADDING = 4.dp
private val OVERLAY_BOTTOM_PADDING = 76.dp
private val BUBBLE_CORNER = 18.dp
private val BUBBLE_ELEVATION = 6.dp
private val BUBBLE_START_PADDING = 56.dp
private val BUBBLE_HORIZONTAL_PADDING = 16.dp
private val BUBBLE_VERTICAL_PADDING = 10.dp
