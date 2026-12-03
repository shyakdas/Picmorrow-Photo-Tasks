@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.core.common.decodePhotoPreview
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_photo_content_description
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.PicmorrowTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

@Composable
fun CapturedPhotoImage(
    photoPath: String,
    modifier: Modifier = Modifier,
    maxPreviewSize: Int = PHOTO_PREVIEW_MAX_SIZE,
) {
    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, photoPath, maxPreviewSize) {
        value = withContext(Dispatchers.IO) {
            runCatching { decodePhotoPreview(photoPath, maxPreviewSize) }.getOrNull()
        }
    }

    val loadedBitmap = imageBitmap
    if (loadedBitmap != null) {
        Image(
            bitmap = loadedBitmap,
            contentDescription = stringResource(Res.string.new_photo_task_photo_content_description),
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier.background(PhotoPlaceholderBackground),
        )
    }
}

@Preview(
    name = "Captured photo image - Light",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightNo,
)
@Preview(
    name = "Captured photo image - Dark",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightYes,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun CapturedPhotoImagePreview() {
    PicmorrowTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CapturedPhotoImage(
                photoPath = "",
                modifier = Modifier.size(width = 340.dp, height = 255.dp),
            )
        }
    }
}

private const val PHOTO_PREVIEW_MAX_SIZE = 1200
private val PhotoPlaceholderBackground = Color(0xFFB8A58C)
