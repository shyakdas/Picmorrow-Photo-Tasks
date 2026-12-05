@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.picmorrow.ui.motion

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/** The [SharedTransitionScope] around the nav graph; null in previews, tests and isolated screens. */
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** The animated scope of the current nav destination; null outside the nav graph. */
val LocalNavAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Lets a task's photo fly between screens (list card -> details). Does nothing when there is no
 * shared transition around it or when motion is reduced.
 */
fun Modifier.sharedTaskPhoto(taskId: Long): Modifier = composed {
    val sharedScope = LocalSharedTransitionScope.current
    val visibilityScope = LocalNavAnimatedVisibilityScope.current
    if (sharedScope == null || visibilityScope == null || !motionEnabled()) {
        Modifier
    } else {
        with(sharedScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = taskPhotoKey(taskId)),
                animatedVisibilityScope = visibilityScope,
                boundsTransform = PhotoBoundsTransform,
            )
        }
    }
}

/** The photo overshoots a touch as it lands, so the flight feels thrown rather than slid. */
private val PhotoBoundsTransform = BoundsTransform { _, _ ->
    spring(dampingRatio = PHOTO_FLIGHT_DAMPING, stiffness = Spring.StiffnessMediumLow)
}

private const val PHOTO_FLIGHT_DAMPING = 0.72f

private fun taskPhotoKey(taskId: Long) = "task-photo-$taskId"
