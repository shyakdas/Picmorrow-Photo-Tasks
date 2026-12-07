@file:Suppress("MagicNumber")

package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

internal fun DrawScope.polaroidPose(story: WelcomeStoryDrawContext): PolaroidPose {
    val width = min(size.width * 0.56f, size.height * 0.66f / POLAROID_ASPECT)
    val height = width * POLAROID_ASPECT
    val lift = story.ease(story.window(story.snap, SHUTTER_AT, 0.8f))
    val rise = story.ease(story.window(story.lockIn, 0f, 0.5f))
    val fly = story.ease(story.window(story.landing, 0.2f, 0.8f))
    val list = TaskListLayout(size)
    val rest = Offset(size.width / 2f, size.height * (0.46f - 0.08f * rise))
    return PolaroidPose(
        center = lerp(rest, list.thumbCenter(0), fly),
        width = width,
        height = height,
        scale = lerp(lerp(1.1f, 1f, lift), list.thumb / height, fly),
        rotation = lerp(lerp(0f, -5f, lift), 0f, fly),
        lift = lift,
    )
}

/** A phone rises into frame and lines up the pillar, until the shutter fires. */
internal fun DrawScope.drawPhone(story: WelcomeStoryDrawContext) {
    val rise = story.ease(story.window(story.snap, 0.15f, 0.5f))
    if (rise <= 0f || story.snap >= SHUTTER_AT) return
    val width = size.width * 0.44f
    val height = min(size.height * 0.84f, width * 2f)
    val top = lerp(size.height, (size.height - height) / 2f, rise)
    val phone = Rect(Offset((size.width - width) / 2f, top), Size(width, height))
    val phoneCorner = CornerRadius(width * 0.16f)
    val screen = Path().apply { addRoundRect(RoundRect(phone, phoneCorner)) }
    clipPath(screen, clipOp = ClipOp.Difference) {
        drawRect(Color.Black, alpha = 0.22f * rise)
    }
    val bezel = width * 0.06f
    drawRoundRect(
        color = story.colors.phone,
        topLeft = phone.topLeft,
        size = phone.size,
        cornerRadius = phoneCorner,
        style = Stroke(bezel),
    )
    drawRoundRect(
        color = story.colors.phone,
        topLeft = Offset(phone.center.x - width * 0.14f, phone.top + bezel * 0.6f),
        size = Size(width * 0.28f, bezel * 0.9f),
        cornerRadius = CornerRadius(bezel),
    )
    val shutter = Offset(phone.center.x, phone.bottom - bezel - width * 0.12f)
    drawCircle(Color.White, width * 0.08f, shutter)
    drawCircle(Color.White, width * 0.1f, shutter, style = Stroke(width * 0.015f))
}

/** A white flash at the shutter, which also hides the swap from car park to Polaroid. */
internal fun DrawScope.drawShutterFlash(story: WelcomeStoryDrawContext) {
    val flash = (1f - abs(story.snap - SHUTTER_AT) / FLASH_HALF_WIDTH).coerceIn(0f, 1f)
    if (flash > 0f) drawRect(Color.White, alpha = flash)
}

internal fun DrawScope.drawPolaroid(story: WelcomeStoryDrawContext) {
    if (story.snap < SHUTTER_AT) return
    val pose = polaroidPose(story)
    withTransform({
        translate(pose.center.x, pose.center.y)
        rotate(pose.rotation, pivot = Offset.Zero)
        scale(pose.scale, pose.scale, pivot = Offset.Zero)
    }) {
        val frame = Rect(-pose.width / 2f, -pose.height / 2f, pose.width / 2f, pose.height / 2f)
        val corner = CornerRadius(pose.width * 0.025f)
        val shadowOffset = Offset(0f, pose.width * 0.035f * pose.lift)
        drawRoundRect(Color.Black, frame.topLeft + shadowOffset, frame.size, corner, alpha = 0.18f)
        drawRoundRect(story.colors.polaroid, frame.topLeft, frame.size, corner)
        val border = pose.width * 0.06f
        val photo = Rect(frame.left + border, frame.top + border, frame.right - border, frame.bottom - border * 3.4f)
        drawPolaroidPhoto(story, photo)
        with(story) {
            drawCenteredText(
                text = labels.photoCaption,
                center = Offset(0f, (photo.bottom + frame.bottom) / 2f),
                fontPx = border * 1.15f,
                color = colors.polaroidInk,
                bold = true,
            )
        }
    }
}

private fun DrawScope.drawPolaroidPhoto(story: WelcomeStoryDrawContext, photo: Rect) {
    clipRect(photo.left, photo.top, photo.right, photo.bottom) {
        drawRect(story.colors.paper, photo.topLeft, photo.size)
        val scene = Rect(
            offset = Offset(photo.center.x - photo.width, photo.center.y - photo.height * 1.25f * 0.49f),
            size = Size(photo.width * 2f, photo.height * 1.25f),
        )
        drawCarPark(story, scene)
        drawSignGlow(story, pillarSignRect(scene))
        drawScanSweep(story, photo)
    }
}

/** For the reminder, the bay number on the photo lights up as if it was just read. */
private fun DrawScope.drawSignGlow(story: WelcomeStoryDrawContext, sign: Rect) {
    val glow = story.window(story.lockIn, 0.05f, 0.35f) * (1f - story.window(story.landing, 0.1f, 0.4f))
    if (glow <= 0f) return
    val halo = sign.inflate(sign.height * 0.22f)
    val corner = CornerRadius(sign.height * 0.3f)
    drawRoundRect(story.colors.glow, halo.topLeft, halo.size, corner, alpha = 0.3f * glow)
    drawRoundRect(story.colors.glow, halo.topLeft, halo.size, corner, style = Stroke(sign.height * 0.12f), alpha = glow)
}

/** A light band with a bright leading edge sweeps down the new photo. */
private fun DrawScope.drawScanSweep(story: WelcomeStoryDrawContext, photo: Rect) {
    val sweep = story.window(story.snap, 0.68f, 1f)
    if (sweep <= 0f || sweep >= 1f) return
    val strength = sin(PI.toFloat() * sweep)
    val edge = photo.top + photo.height * sweep
    val band = photo.height * 0.35f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                story.colors.coral.copy(alpha = 0.25f),
                story.colors.scan.copy(alpha = 0.55f),
            ),
            startY = edge - band,
            endY = edge,
        ),
        topLeft = Offset(photo.left, edge - band),
        size = Size(photo.width, band),
        alpha = strength,
    )
    drawLine(Color.White, Offset(photo.left, edge), Offset(photo.right, edge), photo.height * 0.012f, alpha = strength)
}

private const val POLAROID_ASPECT = 1.2f
private const val FLASH_HALF_WIDTH = 0.07f
