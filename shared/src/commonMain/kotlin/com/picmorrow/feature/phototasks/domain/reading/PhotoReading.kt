package com.picmorrow.feature.phototasks.domain.reading

/**
 * The text lines found in an upright photo. [imageAspectRatio] is width / height of that photo, so the
 * UI can map each line's fractional box onto the cropped preview.
 */
data class PhotoReading(
    val imageAspectRatio: Float,
    val lines: List<ReadTextLine>,
)
