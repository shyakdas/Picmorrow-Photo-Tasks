package com.picmorrow.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.graphics.TransformOrigin
import androidx.navigation.NavBackStackEntry
import com.picmorrow.ui.motion.PicmorrowMotion

private typealias NavEnter = AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition
private typealias NavExit = AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition

/**
 * Screen-to-screen motion: a shared-axis slide with fade for normal pushes and pops, the camera
 * grows out of the bottom-right FAB, and everything becomes a plain crossfade when motion is reduced.
 */
internal class NavTransitions(private val reduceMotion: Boolean) {
    val enter: NavEnter = {
        when {
            reduceMotion -> fadeIn(fade())
            targetState.isCamera() -> fadeIn(fade()) + scaleIn(slideScale(), CameraStartScale, CameraOrigin)
            else -> slideIntoContainer(SlideDirection.Start, slide(), ::partialOffset) +
                fadeIn(fade()) +
                scaleIn(slideScale(), PushEnterScale)
        }
    }

    val exit: NavExit = {
        when {
            reduceMotion || targetState.isCamera() -> fadeOut(fade())
            // The screen underneath sinks back a little, so the new one reads as coming forward.
            else -> slideOutOfContainer(SlideDirection.Start, slide(), ::partialOffset) +
                fadeOut(fade()) +
                scaleOut(slideScale(), SinkBackScale)
        }
    }

    val popEnter: NavEnter = {
        when {
            reduceMotion || initialState.isCamera() -> fadeIn(fade())
            else -> slideIntoContainer(SlideDirection.End, slide(), ::partialOffset) +
                fadeIn(fade()) +
                scaleIn(slideScale(), SinkBackScale)
        }
    }

    val popExit: NavExit = {
        when {
            reduceMotion -> fadeOut(fade())
            initialState.isCamera() -> fadeOut(fade()) + scaleOut(slideScale(), CameraStartScale, CameraOrigin)
            // Going back the screen shrinks away like a card being put down; the system back gesture
            // (Android predictive back, iOS swipe) scrubs this same animation with the finger.
            else -> slideOutOfContainer(SlideDirection.End, slide(), ::partialOffset) +
                fadeOut(fade()) +
                scaleOut(slideScale(), PopExitScale)
        }
    }

    private fun NavBackStackEntry.isCamera() = destination.route == AppDestination.Camera.route

    private fun partialOffset(fullOffset: Int) = fullOffset / PartialSlideDivisor

    private fun <T> fade() = tween<T>(PicmorrowMotion.FadeDurationMillis)

    private fun <T> slide() = tween<T>(PicmorrowMotion.ScreenDurationMillis, easing = FastOutSlowInEasing)

    private fun slideScale() = tween<Float>(PicmorrowMotion.ScreenDurationMillis, easing = FastOutSlowInEasing)

    private companion object {
        const val PartialSlideDivisor = 3
        const val CameraStartScale = 0.2f
        const val PopExitScale = 0.85f
        const val PushEnterScale = 0.9f
        const val SinkBackScale = 0.92f
        val CameraOrigin = TransformOrigin(0.9f, 0.9f)
    }
}
