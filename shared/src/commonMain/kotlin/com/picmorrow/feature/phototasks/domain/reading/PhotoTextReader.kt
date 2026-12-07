package com.picmorrow.feature.phototasks.domain.reading

/**
 * Reads the text in a task photo on the device (ML Kit on Android, Apple Vision on iOS).
 * Nothing is uploaded and there is no per-use cost.
 */
fun interface PhotoTextReader {
    /** Returns the text found in the photo at [photoPath], or null when the photo can't be read. */
    suspend fun read(photoPath: String): PhotoReading?
}
