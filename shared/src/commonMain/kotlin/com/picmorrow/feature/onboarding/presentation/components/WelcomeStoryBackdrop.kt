@file:Suppress("MagicNumber")

package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline.lerp
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/** Where the shutter fires in the first transition: the car park gives way to the Polaroid. */
internal const val SHUTTER_AT = 0.55f

/** Paper, the car park sketch with its camera push-in, the coral paint flood and the night sky. */
internal fun DrawScope.drawStoryBackdrop(story: WelcomeStoryDrawContext) {
    drawRect(story.colors.paper)
    if (story.snap < SHUTTER_AT) drawPushedInCarPark(story)
    drawPaintFlood(story)
    drawNightSky(story)
}

private fun DrawScope.drawPushedInCarPark(story: WelcomeStoryDrawContext) {
    val push = story.ease(story.window(story.snap, 0f, 0.5f))
    val zoom = lerp(1f, 1.3f, push)
    withTransform({ scale(zoom, zoom, pivot = Offset(size.width / 2f, size.height * 0.49f)) }) {
        drawCarPark(story, Rect(Offset.Zero, size))
    }
}

/** The ink sketch of a car park with the hero pillar, drawn to fill [area]. */
internal fun DrawScope.drawCarPark(story: WelcomeStoryDrawContext, area: Rect) {
    val ink = story.colors.ink
    val stroke = area.width * 0.008f
    val vanishing = Offset(area.center.x, area.top + area.height * 0.52f)
    for (index in 0..4) {
        val start = Offset(area.left + area.width * index / 4f, area.bottom)
        drawLine(ink, start, lerp(start, vanishing, 0.55f), stroke)
    }
    val horizon = area.top + area.height * 0.7f
    drawLine(ink.copy(alpha = ink.alpha * 0.6f), Offset(area.left, horizon), Offset(area.right, horizon), stroke)
    drawLine(ink, area.topLeft, lerp(area.topLeft, vanishing, 0.35f), stroke)
    drawLine(ink, area.topRight, lerp(area.topRight, vanishing, 0.35f), stroke)
    drawSidePillar(ink, area, left = 0.05f, stroke = stroke)
    drawSidePillar(ink, area, left = 0.85f, stroke = stroke)
    drawCar(story, area, left = 0.08f, stroke = stroke)
    drawCar(story, area, left = 0.66f, stroke = stroke)
    drawHeroPillar(story, area, stroke)
}

/** The coral sign on the hero pillar, so the Polaroid can glow around it. */
internal fun pillarSignRect(area: Rect): Rect = Rect(
    left = area.left + area.width * 0.4f,
    top = area.top + area.height * 0.34f,
    right = area.left + area.width * 0.6f,
    bottom = area.top + area.height * 0.5f,
)

private fun DrawScope.drawSidePillar(ink: Color, area: Rect, left: Float, stroke: Float) {
    drawRect(
        color = ink,
        topLeft = Offset(area.left + area.width * left, area.top + area.height * 0.08f),
        size = Size(area.width * 0.1f, area.height * 0.7f),
        style = Stroke(stroke),
    )
}

private fun DrawScope.drawCar(story: WelcomeStoryDrawContext, area: Rect, left: Float, stroke: Float) {
    val ink = story.colors.ink
    val x = area.left + area.width * left
    val width = area.width * 0.26f
    val bodyTop = area.top + area.height * 0.74f
    val bodyBottom = area.top + area.height * 0.86f
    val roof = Path().apply {
        moveTo(x + width * 0.16f, bodyTop)
        lineTo(x + width * 0.3f, area.top + area.height * 0.66f)
        lineTo(x + width * 0.7f, area.top + area.height * 0.66f)
        lineTo(x + width * 0.84f, bodyTop)
    }
    drawPath(roof, ink, style = Stroke(stroke))
    drawRoundRect(
        color = ink,
        topLeft = Offset(x, bodyTop),
        size = Size(width, bodyBottom - bodyTop),
        cornerRadius = CornerRadius(width * 0.08f),
        style = Stroke(stroke),
    )
    val wheel = width * 0.1f
    for (fraction in listOf(0.22f, 0.78f)) {
        val center = Offset(x + width * fraction, bodyBottom)
        drawCircle(story.colors.paper, wheel, center)
        drawCircle(ink, wheel, center, style = Stroke(stroke))
    }
}

private fun DrawScope.drawHeroPillar(story: WelcomeStoryDrawContext, area: Rect, stroke: Float) {
    val colors = story.colors
    val pillar = Rect(
        left = area.left + area.width * 0.4f,
        top = area.top + area.height * 0.12f,
        right = area.left + area.width * 0.6f,
        bottom = area.top + area.height * 0.86f,
    )
    drawRect(colors.concrete, pillar.topLeft, pillar.size)
    drawRect(colors.ink, pillar.topLeft, pillar.size, style = Stroke(stroke))
    val sign = pillarSignRect(area)
    drawRect(colors.coral, sign.topLeft, sign.size)
    with(story) {
        drawCenteredText(
            text = labels.signLevel,
            center = Offset(pillar.center.x, area.top + area.height * 0.25f),
            fontPx = min(area.width * 0.036f, area.height * 0.045f),
            color = colors.ink.copy(alpha = 1f),
            bold = true,
        )
        drawCenteredText(
            text = labels.signBay,
            center = sign.center,
            fontPx = min(sign.height * 0.6f, area.width * 0.08f),
            color = Color.White,
            bold = true,
        )
    }
}

/** Coral paint pours down from the top edge after the shutter, a nod to the paint band in the website. */
private fun DrawScope.drawPaintFlood(story: WelcomeStoryDrawContext) {
    val flood = story.ease(story.window(story.snap, SHUTTER_AT, 0.85f))
    if (flood <= 0f) return
    if (flood >= 1f) {
        drawRect(story.backdrop)
        return
    }
    val edge = size.height * flood
    val drip = size.height * 0.04f * (1f - flood)
    val path = Path().apply {
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        for (step in DRIP_STEPS downTo 0) {
            val x = size.width * step / DRIP_STEPS
            lineTo(x, edge + drip * sin(x / size.width * 2f * PI.toFloat() * 3f))
        }
        close()
    }
    drawPath(path, story.backdrop)
}

/** The night tint, a crescent moon and a few stars: added in code, not in the illustration. */
private fun DrawScope.drawNightSky(story: WelcomeStoryDrawContext) {
    val sky = story.night * (1f - story.morning)
    if (sky <= 0f) return
    val unit = min(size.width, size.height)
    val radius = unit * 0.06f
    val moon = Offset(
        x = size.width * 0.84f,
        y = lerp(size.height * 0.3f, size.height * 0.12f, story.night) + size.height * 0.2f * story.morning,
    )
    drawCircle(story.colors.moon, radius, moon, alpha = sky)
    drawCircle(story.backdrop, radius * 0.85f, moon + Offset(radius * 0.45f, -radius * 0.2f), alpha = sky)
    for (star in STARS) {
        drawCircle(
            color = story.colors.moon,
            radius = unit * 0.008f,
            center = Offset(size.width * star.x, size.height * star.y),
            alpha = sky * 0.85f,
        )
    }
}

private const val DRIP_STEPS = 32
private val STARS = listOf(Offset(0.12f, 0.1f), Offset(0.26f, 0.22f), Offset(0.6f, 0.07f), Offset(0.92f, 0.36f))
