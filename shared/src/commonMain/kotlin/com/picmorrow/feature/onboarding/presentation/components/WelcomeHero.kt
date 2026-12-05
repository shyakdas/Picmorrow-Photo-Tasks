package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.tiltOnTouch
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun WelcomeHero(
    heroRes: DrawableResource,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (compact) 0.dp else HERO_TOP_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        // The hero floats in 3D: a slow figure-eight sway, and it tilts toward a finger on touch.
        val animate = motionEnabled()
        val sway = rememberInfiniteTransition(label = "heroSway")
        val swayX by sway.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(SWAY_X_MILLIS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "heroSwayX",
        )
        val swayY by sway.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(SWAY_Y_MILLIS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "heroSwayY",
        )
        Image(
            painter = painterResource(heroRes),
            contentDescription = null,
            modifier = Modifier
                .size(width = HERO_WIDTH, height = HERO_HEIGHT)
                .tiltOnTouch(maxDegrees = HERO_TOUCH_TILT, cornerRadius = 0.dp)
                .graphicsLayer {
                    if (animate) {
                        rotationY = swayX * HERO_SWAY_DEGREES
                        rotationX = swayY * HERO_SWAY_DEGREES / 2f
                        translationY = swayY * HERO_FLOAT_DISTANCE.toPx()
                        cameraDistance = HERO_CAMERA_DISTANCE * density
                    }
                },
            contentScale = ContentScale.Fit,
        )
    }
}

@Preview(name = "Welcome Hero - Light", showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun WelcomeHeroLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            WelcomeHero(heroRes = Res.drawable.onboarding_hero_light)
        }
    }
}

@Preview(name = "Welcome Hero - Dark", showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun WelcomeHeroDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            WelcomeHero(heroRes = Res.drawable.onboarding_hero_dark)
        }
    }
}

private val HERO_TOP_PADDING = 72.dp
private val HERO_WIDTH = 260.dp
private val HERO_HEIGHT = 228.dp
private const val SWAY_X_MILLIS = 3_200
private const val SWAY_Y_MILLIS = 2_300
private const val HERO_SWAY_DEGREES = 8f
private const val HERO_TOUCH_TILT = 14f
private val HERO_FLOAT_DISTANCE = 6.dp
private const val HERO_CAMERA_DISTANCE = 12f
