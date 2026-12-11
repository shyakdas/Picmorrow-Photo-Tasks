package com.picmorrow.feature.phototasks.data.reading

import android.content.Context
import android.net.Uri
import co.touchlab.kermit.Logger
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import com.picmorrow.feature.phototasks.domain.reading.mergeDevanagariLines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Reads photo text with ML Kit's bundled Latin and Devanagari text recognizers: on the device,
 * offline, free. The Devanagari model reads Hindi, Marathi and Nepali; its lines are merged with the
 * Latin ones by [mergeDevanagariLines], so an English-only photo reads exactly as the Latin model
 * reads it. `InputImage.fromFilePath` applies the photo's EXIF rotation, so boxes are in upright
 * coordinates.
 *
 * The reader is an app-wide singleton and keeps one recognizer per script for its whole life, so a
 * retake or a second photo never reaches a recognizer that an earlier read already closed, and the
 * models are not loaded again for every photo. Reads run one at a time.
 */
class MlKitPhotoTextReader(private val context: Context) : PhotoTextReader {
    private val latinRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }
    private val devanagariRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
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

        val (latin, devanagari) = readLock.withLock {
            latinRecognizer.process(image).await() to devanagariRecognizer.process(image).await()
        }
        val lines = mergeDevanagariLines(
            latin = latin.toLines(width, height),
            devanagari = devanagari.toLines(width, height),
        )
        PhotoReading(imageAspectRatio = width / height, lines = lines)
    }

    private fun Text.toLines(width: Float, height: Float): List<ReadTextLine> =
        textBlocks.flatMap { it.lines }.mapNotNull { line ->
            val box = line.boundingBox ?: return@mapNotNull null
            ReadTextLine(
                text = line.text,
                left = (box.left / width).coerceIn(0f, 1f),
                top = (box.top / height).coerceIn(0f, 1f),
                right = (box.right / width).coerceIn(0f, 1f),
                bottom = (box.bottom / height).coerceIn(0f, 1f),
            )
        }

    private companion object {
        const val TAG = "MlKitPhotoTextReader"
    }
}

/** Waits for a Google Play services [Task] without blocking, so a cancelled read stops waiting. */
internal suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        val error = task.exception
        when {
            error != null -> continuation.resumeWithException(error)
            task.isCanceled -> continuation.cancel()
            else -> continuation.resume(task.result)
        }
    }
}
