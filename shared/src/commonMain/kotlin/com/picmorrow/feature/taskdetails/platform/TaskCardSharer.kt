package com.picmorrow.feature.taskdetails.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/**
 * Hands a rendered task card to the system share sheet: an Android chooser with the image as a PNG
 * through a FileProvider, or a UIActivityViewController on iOS. Only the image and [text] leave the
 * app, and only to the app the user picks.
 */
interface TaskCardSharer {
    /**
     * Opens the share sheet for [image], with [text] as the caption where the target app takes one.
     * [chooserTitle] heads the Android chooser. Call from the main thread.
     */
    suspend fun share(image: ImageBitmap, text: String, chooserTitle: String)
}

@Composable
expect fun rememberTaskCardSharer(): TaskCardSharer
