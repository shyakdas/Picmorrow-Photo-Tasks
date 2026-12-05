package com.picmorrow.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Tilts the element in 3D toward the finger while it is pressed, with a soft light glare under the
 * finger, then springs back flat on release. Watches touches without consuming them, so clicks and
 * scrolling keep working; if a parent starts scrolling, the card settles back at once.
 */
fun Modifier.tiltOnTouch(
    maxDegrees: Float = DefaultMaxTiltDegrees,
    cornerRadius: Dp = DefaultGlareCornerRadius,
): Modifier = composed {
    if (!motionEnabled()) return@composed Modifier
    val tilt = remember { TiltState() }
    val scope = rememberCoroutineScope()
    Modifier
        .pointerInput(maxDegrees) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                tilt.aim(scope, down.position, size.width.toFloat(), size.height.toFloat(), maxDegrees)
                var tracking = true
                while (tracking) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.firstOrNull { it.id == down.id }
                    tracking = change != null && change.pressed && !change.isConsumed
                    if (change != null && tracking) {
                        tilt.aim(scope, change.position, size.width.toFloat(), size.height.toFloat(), maxDegrees)
                    }
                }
                tilt.release(scope)
            }
        }
        .graphicsLayer {
            rotationX = tilt.rotationX.value
            rotationY = tilt.rotationY.value
            cameraDistance = TiltCameraDistance * density
        }
        .drawWithContent {
            drawContent()
            val glare = tilt.glare.value
            if (glare > 0f && tilt.touch.isSpecified) {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = GlareAlpha * glare), Color.Transparent),
                        center = tilt.touch,
                        radius = size.maxDimension * GlareRadiusFraction,
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx()),
                )
            }
        }
}

private class TiltState {
    val rotationX = Animatable(0f)
    val rotationY = Animatable(0f)
    val glare = Animatable(0f)
    var touch by mutableStateOf(Offset.Unspecified)

    fun aim(scope: CoroutineScope, position: Offset, width: Float, height: Float, maxDegrees: Float) {
        if (width <= 0f || height <= 0f) return
        touch = position
        val x = ((position.x / width) - CENTER) * 2f
        val y = ((position.y / height) - CENTER) * 2f
        scope.launch { rotationY.animateTo(x.coerceIn(-1f, 1f) * maxDegrees, PicmorrowMotion.snappy()) }
        scope.launch { rotationX.animateTo(-y.coerceIn(-1f, 1f) * maxDegrees, PicmorrowMotion.snappy()) }
        scope.launch { glare.animateTo(1f, tween(GlareInMillis)) }
    }

    fun release(scope: CoroutineScope) {
        scope.launch { rotationX.animateTo(0f, PicmorrowMotion.bouncy()) }
        scope.launch { rotationY.animateTo(0f, PicmorrowMotion.bouncy()) }
        scope.launch { glare.animateTo(0f, tween(GlareOutMillis)) }
    }

    private companion object {
        const val CENTER = 0.5f
    }
}

private const val DefaultMaxTiltDegrees = 8f
private val DefaultGlareCornerRadius = 16.dp
private const val TiltCameraDistance = 14f
private const val GlareAlpha = 0.3f
private const val GlareRadiusFraction = 0.6f
private const val GlareInMillis = 150
private const val GlareOutMillis = 260
