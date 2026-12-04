package com.picmorrow.core.common

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.posix.memcpy

private const val PreviewJpegQuality = 0.85

/**
 * Camera photos are full sensor size (12 MP or more), so decoding them whole would cost tens of
 * megabytes per preview and quickly exhaust memory in a list. UIKit's thumbnail API decodes
 * straight to the requested size instead. iOS photos are written upright by the camera code, so no
 * EXIF rotation is needed.
 */
@OptIn(ExperimentalForeignApi::class)
actual fun decodePhotoPreview(
    path: String,
    maxSize: Int,
): ImageBitmap? {
    val image = UIImage.imageWithContentsOfFile(resolvePhotoPath(path)) ?: return null
    val (width, height) = image.size.useContents { width to height }
    if (width <= 0.0 || height <= 0.0) return null

    val scale = minOf(1.0, maxSize / maxOf(width, height))
    val thumbnail = image.imageByPreparingThumbnailOfSize(CGSizeMake(width * scale, height * scale)) ?: return null
    val jpeg = UIImageJPEGRepresentation(thumbnail, PreviewJpegQuality) ?: return null
    return runCatching { Image.makeFromEncoded(jpeg.toByteArray()).toComposeImageBitmap() }.getOrNull()
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val bytes = ByteArray(length.toInt())
    if (bytes.isNotEmpty()) {
        bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), this.bytes, length) }
    }
    return bytes
}
