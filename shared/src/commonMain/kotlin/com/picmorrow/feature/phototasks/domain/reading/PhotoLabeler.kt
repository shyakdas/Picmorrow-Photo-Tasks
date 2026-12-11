package com.picmorrow.feature.phototasks.domain.reading

/**
 * Says what a task photo shows (a plant, a tap, a jacket) on the device: ML Kit image labeling on
 * Android, Apple Vision image classification on iOS. Used when the photo has no text worth reading.
 * Nothing is uploaded and there is no per-use cost.
 */
fun interface PhotoLabeler {
    /** Returns what the photo at [photoPath] shows, or null when the photo can't be looked at. */
    suspend fun label(photoPath: String): List<PhotoLabel>?
}
