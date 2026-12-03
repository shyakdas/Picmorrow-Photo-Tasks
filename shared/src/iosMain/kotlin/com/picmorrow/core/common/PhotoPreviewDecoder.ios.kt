package com.picmorrow.core.common

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

/**
 * iOS photos are written upright by the camera code (no EXIF rotation needed), so Skia can decode
 * them directly. The preview is drawn with ContentScale.Crop, so full resolution is acceptable here.
 */
@OptIn(ExperimentalForeignApi::class)
actual fun decodePhotoPreview(
    path: String,
    maxSize: Int,
): ImageBitmap? {
    val data = NSData.dataWithContentsOfFile(resolvePhotoPath(path))?.takeIf { it.length > 0u } ?: return null
    val bytes = ByteArray(data.length.toInt())
    bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, data.length) }
    return runCatching { Image.makeFromEncoded(bytes).toComposeImageBitmap() }.getOrNull()
}
