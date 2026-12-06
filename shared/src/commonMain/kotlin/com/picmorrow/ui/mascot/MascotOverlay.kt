package com.picmorrow.ui.mascot

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.dp
import com.picmorrow.ui.motion.ConfettiBurst
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.theme.ConfettiColors
import kotlinx.coroutines.delay

/**
 * Draws Kai over the whole app when a screen calls [MascotController.cheer]: he springs up from the
 * bottom-left corner with a speech bubble, plays his clip once and drops away. A saved photo also
 * gets a confetti pop. It never takes touches, and it stays hidden while an inline Kai (the empty
 * home) is on screen, because that one plays the cheer in place.
 */
@Composable
fun MascotOverlay(controller: MascotController, modifier: Modifier = Modifier) {
    val cheer = controller.cheer
    // Keep the last cheer around so its content stays visible while it animates out.
    var lastCheer by remember { mutableStateOf<MascotCheer?>(null) }
    SideEffect { if (cheer != null) lastCheer = cheer }
    val shown = cheer ?: lastCheer
    // A short beat before Kai appears lets the next screen settle, and lets the empty home claim
    // the cheer when the last task was just completed.
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(cheer) {
        revealed = false
        if (cheer != null) {
            delay(REVEAL_DELAY_MILLIS)
            revealed = true
            delay(cheer.clip.showMillis)
            controller.dismiss(cheer)
        }
    }

    val animate = motionEnabled()
    val visible = cheer != null && revealed && controller.inlineHosts == 0
    Box(modifier = modifier.fillMaxSize()) {
        ConfettiBurst(
            trigger = cheer?.takeIf { visible && it.clip == KaiClip.GotIt }?.id ?: 0,
            colors = ConfettiColors,
            modifier = Modifier.fillMaxSize(),
            originFraction = Offset(CONFETTI_ORIGIN_X, CONFETTI_ORIGIN_Y),
        )
        AnimatedVisibility(
            visible = visible,
            enter = if (animate) {
                slideInVertically(PicmorrowMotion.bouncy()) { it } +
                    scaleIn(PicmorrowMotion.bouncy(), ENTER_SCALE, KaiOrigin) +
                    fadeIn()
            } else {
                fadeIn()
            },
            exit = if (animate) {
                slideOutVertically { it } + scaleOut(targetScale = ENTER_SCALE, transformOrigin = KaiOrigin) + fadeOut()
            } else {
                fadeOut()
            },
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
        MascotBubble(cheer = cheer, modifier = Modifier.padding(start = BUBBLE_START_PADDING))
        // Keying on the id restarts the clip when the same cheer fires twice in a row.
        key(cheer.id) {
            KaiMascot(clip = cheer.clip, modifier = Modifier.size(MASCOT_SIZE))
        }
    }
}

private const val REVEAL_DELAY_MILLIS = 250L
private const val ENTER_SCALE = 0.3f
private const val CONFETTI_ORIGIN_X = 0.2f
private const val CONFETTI_ORIGIN_Y = 0.8f
private const val KAI_ORIGIN_X = 0.2f
private val KaiOrigin = TransformOrigin(KAI_ORIGIN_X, 1f)
private val MASCOT_SIZE = 150.dp
private val OVERLAY_START_PADDING = 4.dp
private val OVERLAY_BOTTOM_PADDING = 76.dp
private val BUBBLE_START_PADDING = 56.dp
