package com.picmorrow.feature.phototasks.data.reading

import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Reads photo text with ML Kit's bundled Latin text recognizer: on the device, offline, free.
 * `InputImage.fromFilePath` applies the photo's EXIF rotation, so boxes are in upright coordinates.
 */
class MlKitPhotoTextReader(private val context: Context) : PhotoTextReader {
    override suspend fun read(photoPath: String): PhotoReading? = withContext(Dispatchers.Default) {
        val image = InputImage.fromFilePath(context, Uri.fromFile(File(photoPath)))
        val width = image.width.toFloat()
        val height = image.height.toFloat()
        if (width <= 0f || height <= 0f) return@withContext null

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val text = recognizer.process(image).await()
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
        } finally {
            recognizer.close()
        }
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
