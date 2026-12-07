package com.picmorrow.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * A one-shot confetti burst drawn on a Canvas (no library). Each new [trigger] value above zero
 * fires a burst from [originFraction] of the area. Draws nothing when idle or when motion is reduced.
 */
@Composable
fun ConfettiBurst(
    trigger: Int,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    originFraction: Offset = Offset(CENTER, ORIGIN_Y),
) {
    val enabled = motionEnabled()
    val progress = remember { Animatable(1f) }
    val particles = remember(trigger) { createParticles(Random(trigger), colors) }
    LaunchedEffect(trigger) {
        if (trigger > 0 && enabled) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(BURST_MILLIS, easing = LinearEasing))
        }
    }
    Canvas(modifier = modifier) {
        val t = progress.value
        if (t >= 1f || trigger <= 0) return@Canvas
        val origin = Offset(size.width * originFraction.x, size.height * originFraction.y)
        val seconds = t * BURST_MILLIS / MILLIS_PER_SECOND
        val fade = (1f - t).coerceIn(0f, 1f)
        particles.forEach { particle ->
            val distance = particle.speed * size.minDimension
            val x = origin.x + cos(particle.angle) * distance * seconds
            val y = origin.y + sin(particle.angle) * distance * seconds + GRAVITY * size.height * seconds * seconds
            if (particle.round) {
                drawCircle(
                    color = particle.color.copy(alpha = fade),
                    radius = particle.size.width / 2f,
                    center = Offset(x, y),
                )
            } else {
                rotate(particle.spin * seconds, pivot = Offset(x, y)) {
                    drawRect(
                        color = particle.color.copy(alpha = fade),
                        topLeft = Offset(x - particle.size.width / 2f, y - particle.size.height / 2f),
                        size = particle.size,
                    )
                }
            }
        }
    }
}

private class Particle(
    val angle: Float,
    val speed: Float,
    val spin: Float,
    val size: Size,
    val color: Color,
    val round: Boolean,
)

private fun createParticles(random: Random, colors: List<Color>): List<Particle> =
    List(PARTICLE_COUNT) {
        // Mostly upward fan, so pieces rise then fall under gravity.
        val angle = (-PI / 2 + (random.nextFloat() - CENTER) * PI * FAN_WIDTH).toFloat()
        Particle(
            angle = angle,
            speed = MIN_SPEED + random.nextFloat() * SPEED_RANGE,
            spin = (random.nextFloat() - CENTER) * MAX_SPIN_DEGREES,
            size = Size(
                width = MIN_PIECE_PX + random.nextFloat() * PIECE_RANGE_PX,
                height = MIN_PIECE_PX / 2f + random.nextFloat() * PIECE_RANGE_PX,
            ),
            color = colors[random.nextInt(colors.size)],
            round = random.nextInt(ROUND_ONE_IN) == 0,
        )
    }

private const val PARTICLE_COUNT = 150
private const val BURST_MILLIS = 2_000
private const val MILLIS_PER_SECOND = 1_000f
private const val CENTER = 0.5f
private const val ORIGIN_Y = 0.4f
private const val FAN_WIDTH = 1.6
private const val MIN_SPEED = 0.6f
private const val SPEED_RANGE = 1.1f
private const val GRAVITY = 0.9f
private const val MAX_SPIN_DEGREES = 720f
private const val MIN_PIECE_PX = 14f
private const val PIECE_RANGE_PX = 18f
private const val ROUND_ONE_IN = 4
