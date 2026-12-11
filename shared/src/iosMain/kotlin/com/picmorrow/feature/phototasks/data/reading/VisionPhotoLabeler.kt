package com.picmorrow.feature.phototasks.data.reading

import com.picmorrow.core.common.resolvePhotoPath
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabel
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabeler
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Vision.VNClassificationObservation
import platform.Vision.VNClassifyImageRequest
import platform.Vision.VNImageRequestHandler

/**
 * Says what a photo shows with Apple Vision's built-in image classifier: on the device, offline,
 * free, on every supported iOS version. Vision scores every one of its classes, so only those it is
 * reasonably sure of are passed on; the shared rules pick the title from them.
 */
@OptIn(ExperimentalForeignApi::class)
class VisionPhotoLabeler : PhotoLabeler {
    override suspend fun label(photoPath: String): List<PhotoLabel>? = withContext(Dispatchers.IO) {
        val path = resolvePhotoPath(photoPath)
        if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return@withContext null

        val request = VNClassifyImageRequest()
        val handler = VNImageRequestHandler(uRL = NSURL.fileURLWithPath(path), options = emptyMap<Any?, Any?>())
        if (!handler.performRequests(listOf(request), null)) return@withContext null

        request.results.orEmpty()
            .mapNotNull { it as? VNClassificationObservation }
            .filter { it.confidence >= MIN_CONFIDENCE }
            .map { PhotoLabel(name = it.identifier, confidence = it.confidence) }
    }

    private companion object {
        const val MIN_CONFIDENCE = 0.1f
    }
}
