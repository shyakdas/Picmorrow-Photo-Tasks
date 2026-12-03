package com.picmorrow.core.common

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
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
    if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return null
    val data = NSData.dataWithContentsOfFile(path) ?: return null
    val bytes = ByteArray(data.length.toInt())
    if (bytes.isNotEmpty()) {
        bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, data.length) }
    }
    return Image.makeFromEncoded(bytes).toComposeImageBitmap()
}
