package com.picmorrow.core.common

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Decodes the photo at [path] scaled down so its longest side is about [maxSize] pixels.
 * Returns null when the file is missing. Call off the main thread.
 */
expect fun decodePhotoPreview(
    path: String,
    maxSize: Int,
): ImageBitmap?
