package com.picmorrow.feature.phototasks.domain.reading

/**
 * One thing the photo shows, as the platform model names it ("Flowerpot" from ML Kit, "potted_plant"
 * from Vision), with the model's [confidence] from 0 to 1.
 */
data class PhotoLabel(
    val name: String,
    val confidence: Float,
)
