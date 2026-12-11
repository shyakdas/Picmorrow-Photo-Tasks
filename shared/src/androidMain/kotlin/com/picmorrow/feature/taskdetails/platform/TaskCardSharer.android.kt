package com.picmorrow.feature.taskdetails.platform

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
actual fun rememberTaskCardSharer(): TaskCardSharer {
    val context = LocalContext.current
    return remember(context) { AndroidTaskCardSharer(context) }
}

/**
 * Writes the card to `cacheDir/shared_cards/` (declared in the app's `file_paths.xml`) and shares it
 * through the app's FileProvider, so no storage permission is needed. Older cards are removed first,
 * so the folder holds one image at most.
 */
private class AndroidTaskCardSharer(
    private val context: Context,
) : TaskCardSharer {
    override suspend fun share(image: ImageBitmap, text: String, chooserTitle: String) {
        val uri = withContext(Dispatchers.IO) { writePng(image) }
        val send = Intent(Intent.ACTION_SEND).apply {
            type = PngMimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            // ClipData lets the chooser show a preview and carries the read grant to the target.
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, chooserTitle)
        if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun writePng(image: ImageBitmap): Uri {
        val directory = File(context.cacheDir, SharedCardsDirectory)
        directory.listFiles()?.forEach { it.delete() }
        directory.mkdirs()
        val file = File(directory, "picmorrow-task-${System.currentTimeMillis()}.png")
        file.outputStream().use { output ->
            image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, PngQuality, output)
        }
        return FileProvider.getUriForFile(context, context.packageName + FileProviderSuffix, file)
    }

    private companion object {
        const val SharedCardsDirectory = "shared_cards"
        const val FileProviderSuffix = ".fileprovider"
        const val PngMimeType = "image/png"

        /** PNG is lossless; the quality value is ignored but required. */
        const val PngQuality = 100
    }
}
