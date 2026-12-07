package com.picmorrow.feature.phototasks.domain.reading

/** One line of text and its box, as fractions (0 to 1) of the upright photo's width and height. */
data class ReadTextLine(
    val text: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val height: Float get() = bottom - top
}
