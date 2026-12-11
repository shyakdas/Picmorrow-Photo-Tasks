package com.picmorrow.feature.phototasks.data.reading

import com.picmorrow.core.common.resolvePhotoPath
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSURL
import platform.UIKit.UIImage
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNRecognizeTextRequest
import platform.Vision.VNRecognizedText
import platform.Vision.VNRecognizedTextObservation
import platform.Vision.VNRequestTextRecognitionLevelAccurate

/**
 * Reads photo text with Apple Vision: on the device, offline, free, on every supported iOS version.
 * Saved photos are already redrawn upright, so Vision's boxes match the picture. Vision puts the
 * origin at the bottom left; boxes are flipped here to the top-left origin the UI uses.
 *
 * Hindi, Marathi and Nepali are added to the languages read whenever this iOS version's recognizer
 * supports them (see [visionRecognitionLanguages]); otherwise Vision reads with its defaults.
 */
@OptIn(ExperimentalForeignApi::class)
class VisionPhotoTextReader : PhotoTextReader {
    override suspend fun read(photoPath: String): PhotoReading? = withContext(Dispatchers.IO) {
        val path = resolvePhotoPath(photoPath)
        val aspectRatio = UIImage.imageWithContentsOfFile(path)
            ?.size
            ?.useContents { if (height > 0.0) (width / height).toFloat() else 0f }
            ?: 0f
        if (aspectRatio <= 0f) return@withContext null

        val request = VNRecognizeTextRequest()
        request.recognitionLevel = VNRequestTextRecognitionLevelAccurate
        request.usesLanguageCorrection = true
        val supportedLanguages = request.supportedRecognitionLanguagesAndReturnError(null)
            .orEmpty()
            .filterIsInstance<String>()
        visionRecognitionLanguages(supportedLanguages)?.let { request.recognitionLanguages = it }
        val handler = VNImageRequestHandler(uRL = NSURL.fileURLWithPath(path), options = emptyMap<Any?, Any?>())
        if (!handler.performRequests(listOf(request), null)) return@withContext null

        val lines = request.results.orEmpty()
            .mapNotNull { it as? VNRecognizedTextObservation }
            .mapNotNull { observation ->
                val candidate = observation.topCandidates(1uL).firstOrNull() as? VNRecognizedText
                    ?: return@mapNotNull null
                observation.boundingBox.useContents {
                    ReadTextLine(
                        text = candidate.string,
                        left = origin.x.toFloat(),
                        top = (1.0 - origin.y - size.height).toFloat(),
                        right = (origin.x + size.width).toFloat(),
                        bottom = (1.0 - origin.y).toFloat(),
                    )
                }
            }
        PhotoReading(imageAspectRatio = aspectRatio, lines = lines)
    }
}
