package com.picmorrow.feature.camera.domain

import kotlin.math.max
import kotlin.math.roundToInt

/** Longest edge, in pixels, that a captured photo is saved at (about 3 MP for a 4:3 photo). */
internal const val MaxPhotoLongEdgePx = 2048

/** Shorter edge of the 4:3 capture size that Android asks CameraX for. */
internal const val MaxPhotoShortEdgePx = MaxPhotoLongEdgePx * 3 / 4

/** JPEG quality, from 0 to 100, that captured photos are saved at. */
internal const val PhotoJpegQuality = 85

/**
 * Scales a photo of [width] x [height] down so its longer edge is at most [maxLongEdge], keeping
 * the aspect ratio. Photos that already fit keep their size.
 */
internal fun scaledPhotoSize(
    width: Double,
    height: Double,
    maxLongEdge: Int = MaxPhotoLongEdgePx,
): Pair<Double, Double> {
    val longEdge = max(width, height)
    if (longEdge <= maxLongEdge) return width to height
    val factor = maxLongEdge / longEdge
    return (width * factor).roundToInt().toDouble() to (height * factor).roundToInt().toDouble()
}
