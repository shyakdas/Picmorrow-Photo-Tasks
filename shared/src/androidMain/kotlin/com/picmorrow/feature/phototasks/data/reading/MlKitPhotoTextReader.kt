package com.picmorrow.feature.phototasks.data.reading

import android.content.Context
import android.net.Uri
import co.touchlab.kermit.Logger
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Reads photo text with ML Kit's bundled Latin text recognizer: on the device, offline, free.
 * `InputImage.fromFilePath` applies the photo's EXIF rotation, so boxes are in upright coordinates.
 *
 * The reader is an app-wide singleton and keeps one recognizer for its whole life, so a retake or a
 * second photo never reaches a recognizer that an earlier read already closed, and the model is not
 * loaded again for every photo. Reads run one at a time.
 */
class MlKitPhotoTextReader(private val context: Context) : PhotoTextReader {
    private val recognizer: TextRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }
    private val readLock = Mutex()

    override suspend fun read(photoPath: String): PhotoReading? = withContext(Dispatchers.Default) {
        val file = File(photoPath)
        if (!file.isFile || file.length() == 0L) {
            Logger.withTag(TAG).w { "No photo to read at $photoPath" }
            return@withContext null
        }
        val image = InputImage.fromFilePath(context, Uri.fromFile(file))
        val width = image.width.toFloat()
        val height = image.height.toFloat()
        if (width <= 0f || height <= 0f) return@withContext null

        val text = readLock.withLock { recognizer.process(image).await() }
        val lines = text.textBlocks.flatMap { it.lines }.mapNotNull { line ->
            val box = line.boundingBox ?: return@mapNotNull null
            ReadTextLine(
                text = line.text,
                left = (box.left / width).coerceIn(0f, 1f),
                top = (box.top / height).coerceIn(0f, 1f),
                right = (box.right / width).coerceIn(0f, 1f),
                bottom = (box.bottom / height).coerceIn(0f, 1f),
            )
        }
        PhotoReading(imageAspectRatio = width / height, lines = lines)
    }

    private companion object {
        const val TAG = "MlKitPhotoTextReader"
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        val error = task.exception
        when {
            error != null -> continuation.resumeWithException(error)
            task.isCanceled -> continuation.cancel()
            else -> continuation.resume(task.result)
        }
    }
}
