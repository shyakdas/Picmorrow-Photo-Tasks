package com.picmorrow.feature.phototasks.data.reading

import android.content.Context
import android.net.Uri
import co.touchlab.kermit.Logger
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeler
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabel
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabeler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Says what a photo shows with ML Kit's bundled image labeling model (about 400 everyday things):
 * on the device, offline, free, on every supported phone. Only labels the model is at least 50% sure
 * of come back (ML Kit's default threshold).
 *
 * Like [MlKitPhotoTextReader], the labeler is an app-wide singleton with one client for its whole
 * life, created the first time a photo needs it, and labels one photo at a time.
 */
class MlKitPhotoLabeler(private val context: Context) : PhotoLabeler {
    private val labeler: ImageLabeler by lazy { ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS) }
    private val labelLock = Mutex()

    override suspend fun label(photoPath: String): List<PhotoLabel>? = withContext(Dispatchers.Default) {
        val file = File(photoPath)
        if (!file.isFile || file.length() == 0L) {
            Logger.withTag(TAG).w { "No photo to label at $photoPath" }
            return@withContext null
        }
        val image = InputImage.fromFilePath(context, Uri.fromFile(file))
        labelLock.withLock { labeler.process(image).await() }
            .map { PhotoLabel(name = it.text, confidence = it.confidence) }
    }

    private companion object {
        const val TAG = "MlKitPhotoLabeler"
    }
}
