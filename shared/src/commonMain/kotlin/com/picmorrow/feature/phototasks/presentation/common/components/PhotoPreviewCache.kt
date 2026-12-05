package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Keeps the last few decoded photo previews so a freshly composed image (the incoming side of a
 * shared element flight, or a list card after navigating back) can show the photo on its first frame
 * instead of the placeholder. Only touched from the main thread.
 */
internal object PhotoPreviewCache {
    private val previews = LinkedHashMap<Pair<String, Int>, ImageBitmap>()

    /** The preview decoded at [maxSize], or else any smaller preview of the same photo to show meanwhile. */
    fun best(photoPath: String, maxSize: Int): CachedPreview? {
        previews[photoPath to maxSize]?.let { return CachedPreview(it, exact = true) }
        val stand = previews.entries
            .filter { (key, _) -> key.first == photoPath }
            .maxByOrNull { (key, _) -> key.second }
            ?.value
        return stand?.let { CachedPreview(it, exact = false) }
    }

    fun put(photoPath: String, maxSize: Int, bitmap: ImageBitmap) {
        val key = photoPath to maxSize
        previews.remove(key)
        previews[key] = bitmap
        while (previews.size > MaxEntries) previews.remove(previews.keys.first())
    }

    private const val MaxEntries = 16
}

internal class CachedPreview(val bitmap: ImageBitmap, val exact: Boolean)
