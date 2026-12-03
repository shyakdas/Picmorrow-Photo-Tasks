package com.picmorrow.core.common

import android.graphics.ImageDecoder
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

actual fun decodePhotoPreview(
    path: String,
    maxSize: Int,
): ImageBitmap? {
    val photoFile = File(path)
    if (!photoFile.isFile) return null
    return ImageDecoder.decodeBitmap(ImageDecoder.createSource(photoFile)) { decoder, info, _ ->
        val largestDimension = maxOf(info.size.width, info.size.height)
        decoder.setTargetSampleSize(maxOf(1, largestDimension / maxSize))
    }.asImageBitmap()
}
