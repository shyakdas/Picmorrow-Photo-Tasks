@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.core.common.decodePhotoPreview
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_photo_content_description
import com.picmorrow.ui.motion.motionEnabled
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
    develop: Boolean = false,
) {
    val imageBitmap by produceState(
        initialValue = PhotoPreviewCache.best(photoPath, maxPreviewSize)?.bitmap,
        photoPath,
        maxPreviewSize,
    ) {
        val cached = PhotoPreviewCache.best(photoPath, maxPreviewSize)
        if (cached != null) value = cached.bitmap
        if (cached?.exact != true) {
            val decoded = withContext(Dispatchers.IO) {
                runCatching { decodePhotoPreview(photoPath, maxPreviewSize) }.getOrNull()
            }
            if (decoded != null) PhotoPreviewCache.put(photoPath, maxPreviewSize, decoded)
            value = decoded ?: value
        }
    }

    val loadedBitmap = imageBitmap
    // "Develop" like an instant photo: starts washed out and grey, then blooms into full colour.
    val animateDevelop = develop && motionEnabled()
    val developProgress = remember { Animatable(if (animateDevelop) 0f else 1f) }
    LaunchedEffect(loadedBitmap != null) {
        if (loadedBitmap != null) developProgress.animateTo(1f, tween(DEVELOP_MILLIS, easing = LinearOutSlowInEasing))
    }
    if (loadedBitmap != null) {
        val progress = developProgress.value
        Image(
            bitmap = loadedBitmap,
            contentDescription = stringResource(Res.string.new_photo_task_photo_content_description),
            modifier = modifier.drawWithContent {
                drawContent()
                if (progress < 1f) drawRect(Color.White.copy(alpha = (1f - progress) * DEVELOP_WASH_ALPHA))
            },
            contentScale = ContentScale.Crop,
            colorFilter = if (progress < 1f) {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(progress) })
            } else {
                null
            },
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

private const val DEVELOP_MILLIS = 1_400
private const val DEVELOP_WASH_ALPHA = 0.75f
