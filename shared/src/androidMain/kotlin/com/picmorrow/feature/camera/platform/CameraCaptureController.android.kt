package com.picmorrow.feature.camera.platform

import android.annotation.SuppressLint
import android.content.Context
import android.util.Size
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.picmorrow.feature.camera.domain.MaxPhotoLongEdgePx
import com.picmorrow.feature.camera.domain.MaxPhotoShortEdgePx
import com.picmorrow.feature.camera.domain.PhotoJpegQuality
import java.io.File

private class AndroidCameraCaptureController(
    private val context: Context,
) : CameraCaptureController {
    val imageCapture: ImageCapture =
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(photoResolutionSelector)
            .setJpegQuality(PhotoJpegQuality)
            .build()

    override fun capturePhoto(
        onSaved: (photoPath: String) -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        val photoDirectory = File(context.filesDir, PHOTO_DIRECTORY_NAME).apply { mkdirs() }
        val outputFile = File(photoDirectory, "picmorrow-${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(outputFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    onSaved(outputFile.absolutePath)
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception)
                }
            },
        )
    }
}

@Composable
actual fun rememberCameraCaptureController(): CameraCaptureController {
    val context = LocalContext.current.applicationContext
    return remember(context) { AndroidCameraCaptureController(context) }
}

@SuppressLint("MissingPermission")
@Composable
actual fun CameraPreview(
    captureController: CameraCaptureController,
    flashEnabled: Boolean,
    modifier: Modifier,
) {
    val imageCapture = (captureController as AndroidCameraCaptureController).imageCapture
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember(context) { ProcessCameraProvider.getInstance(context) }
    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(camera, flashEnabled) {
        imageCapture.flashMode =
            if (flashEnabled) {
                ImageCapture.FLASH_MODE_ON
            } else {
                ImageCapture.FLASH_MODE_OFF
            }
        if (camera?.cameraInfo?.hasFlashUnit() == true) {
            camera?.cameraControl?.enableTorch(flashEnabled)
        }
    }

    AndroidView(
        factory = { previewContext ->
            PreviewView(previewContext).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                previewView = this
            }
        },
        modifier = modifier,
    )

    DisposableEffect(cameraProviderFuture, lifecycleOwner, previewView, imageCapture) {
        val currentPreviewView = previewView ?: return@DisposableEffect onDispose {}
        val executor = ContextCompat.getMainExecutor(context)
        val bindCamera = Runnable {
            camera = bindCameraUseCases(
                cameraProvider = cameraProviderFuture.get(),
                lifecycleOwner = lifecycleOwner,
                previewView = currentPreviewView,
                imageCapture = imageCapture,
            )
        }

        cameraProviderFuture.addListener(bindCamera, executor)

        onDispose {
            runCatching {
                if (cameraProviderFuture.isDone) {
                    if (camera?.cameraInfo?.hasFlashUnit() == true) {
                        camera?.cameraControl?.enableTorch(false)
                    }
                    cameraProviderFuture.get().unbindAll()
                }
            }
            camera = null
        }
    }
}

private fun bindCameraUseCases(
    cameraProvider: ProcessCameraProvider,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    imageCapture: ImageCapture,
): Camera {
    val preview =
        Preview.Builder()
            .build()
            .also { cameraPreview ->
                cameraPreview.setSurfaceProvider(previewView.surfaceProvider)
            }

    cameraProvider.unbindAll()
    return cameraProvider.bindToLifecycle(
        lifecycleOwner,
        CameraSelector.DEFAULT_BACK_CAMERA,
        preview,
        imageCapture,
    )
}

private const val PHOTO_DIRECTORY_NAME = "photos"

/**
 * Photos only need to be clear on a phone screen, so capture at about 3 MP (2048 x 1536) instead of
 * the full sensor size. This keeps each file well under 1 MB. CameraX picks the closest supported
 * size at or below the bound, or the next one above it on devices that have nothing smaller.
 */
private val photoResolutionSelector: ResolutionSelector =
    ResolutionSelector.Builder()
        .setResolutionStrategy(
            ResolutionStrategy(
                Size(MaxPhotoLongEdgePx, MaxPhotoShortEdgePx),
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER,
            ),
        )
        .build()
