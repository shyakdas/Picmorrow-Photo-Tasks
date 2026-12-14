package com.picmorrow.feature.camera.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import com.picmorrow.core.common.photosDirectoryPath
import com.picmorrow.core.common.storedPhotoPath
import com.picmorrow.feature.camera.domain.MaxPhotoLongEdgePx
import com.picmorrow.feature.camera.domain.PhotoJpegQuality
import com.picmorrow.feature.camera.domain.scaledPhotoSize
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVCaptureDeviceInput
import platform.AVFoundation.AVCapturePhoto
import platform.AVFoundation.AVCapturePhotoCaptureDelegateProtocol
import platform.AVFoundation.AVCapturePhotoOutput
import platform.AVFoundation.AVCapturePhotoSettings
import platform.AVFoundation.AVCaptureSession
import platform.AVFoundation.AVCaptureSessionPresetPhoto
import platform.AVFoundation.AVCaptureTorchModeOff
import platform.AVFoundation.AVCaptureTorchModeOn
import platform.AVFoundation.AVCaptureVideoPreviewLayer
import platform.AVFoundation.AVLayerVideoGravityResizeAspectFill
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.fileDataRepresentation
import platform.AVFoundation.hasTorch
import platform.AVFoundation.torchMode
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSError
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_queue_create

private const val JpegQualityScale = 100.0
private const val MillisPerSecond = 1000

/** AVFoundation back camera. Session work runs on a private serial queue, callbacks on main. */
@OptIn(ExperimentalForeignApi::class)
private class IosCameraCaptureController : CameraCaptureController {
    val session = AVCaptureSession().apply { sessionPreset = AVCaptureSessionPresetPhoto }
    private val photoOutput = AVCapturePhotoOutput()
    private val sessionQueue = dispatch_queue_create("com.picmorrow.camera", null)
    private var device: AVCaptureDevice? = null
    private var flashEnabled = false

    // AVFoundation holds its capture delegate weakly, so keep the in-flight one alive here.
    private var inFlightDelegate: PhotoCaptureDelegate? = null

    fun start() {
        dispatch_async(sessionQueue) {
            if (device == null) configureSession()
            if (!session.running) session.startRunning()
            applyTorch()
        }
    }

    fun stop() {
        dispatch_async(sessionQueue) {
            setTorch(on = false)
            if (session.running) session.stopRunning()
        }
    }

    fun updateFlash(enabled: Boolean) {
        dispatch_async(sessionQueue) {
            flashEnabled = enabled
            applyTorch()
        }
    }

    override fun capturePhoto(
        onSaved: (photoPath: String) -> Unit,
        onError: (Throwable) -> Unit,
    ) {
        dispatch_async(sessionQueue) {
            if (device == null || !session.running) {
                dispatch_async(dispatch_get_main_queue()) {
                    onError(PhotoCaptureException("The camera is not running"))
                }
                return@dispatch_async
            }
            val delegate = PhotoCaptureDelegate { data ->
                val savedPath = data?.let(::writeUprightJpeg)
                dispatch_async(dispatch_get_main_queue()) {
                    inFlightDelegate = null
                    if (savedPath != null) {
                        onSaved(savedPath)
                    } else {
                        onError(PhotoCaptureException("The photo could not be saved"))
                    }
                }
            }
            inFlightDelegate = delegate
            photoOutput.capturePhotoWithSettings(AVCapturePhotoSettings.photoSettings(), delegate)
        }
    }

    private fun configureSession() {
        val camera = AVCaptureDevice.defaultDeviceWithMediaType(AVMediaTypeVideo) ?: return
        val input = AVCaptureDeviceInput.deviceInputWithDevice(camera, null) ?: return
        session.beginConfiguration()
        if (session.canAddInput(input)) session.addInput(input)
        if (session.canAddOutput(photoOutput)) session.addOutput(photoOutput)
        session.commitConfiguration()
        device = camera
    }

    private fun applyTorch() = setTorch(on = flashEnabled && session.running)

    private fun setTorch(on: Boolean) {
        val camera = device ?: return
        if (!camera.hasTorch || !camera.lockForConfiguration(null)) return
        camera.torchMode = if (on) AVCaptureTorchModeOn else AVCaptureTorchModeOff
        camera.unlockForConfiguration()
    }
}

private class PhotoCaptureDelegate(
    private val onFinished: (NSData?) -> Unit,
) : NSObject(),
    AVCapturePhotoCaptureDelegateProtocol {
    override fun captureOutput(
        output: AVCapturePhotoOutput,
        didFinishProcessingPhoto: AVCapturePhoto,
        error: NSError?,
    ) {
        onFinished(if (error == null) didFinishProcessingPhoto.fileDataRepresentation() else null)
    }
}

/**
 * Camera data carries its rotation as EXIF metadata. Redraw it upright so every reader
 * (Compose previews, the gallery) shows it the right way up, shrunk so its longer edge is at
 * most [MaxPhotoLongEdgePx], then save it as JPEG.
 */
@OptIn(ExperimentalForeignApi::class)
private fun writeUprightJpeg(data: NSData): String? {
    val jpeg = UIImage.imageWithData(data)
        ?.let(::redrawUpright)
        ?.let { UIImageJPEGRepresentation(it, PhotoJpegQuality / JpegQualityScale) }
    val millis = (NSDate().timeIntervalSince1970 * MillisPerSecond).toLong()
    val fileName = "picmorrow-$millis.jpg"
    val written = jpeg?.writeToFile("${photosDirectoryPath()}/$fileName", atomically = true) == true
    return if (written) storedPhotoPath(fileName) else null
}

@OptIn(ExperimentalForeignApi::class)
private fun redrawUpright(image: UIImage): UIImage {
    val (width, height) = image.size.useContents { scaledPhotoSize(width, height) }
    val format = UIGraphicsImageRendererFormat.defaultFormat().apply { scale = 1.0 }
    val renderer = UIGraphicsImageRenderer(size = CGSizeMake(width, height), format = format)
    return renderer.imageWithActions { image.drawInRect(CGRectMake(0.0, 0.0, width, height)) }
}

/** Hosts the preview layer and keeps it sized to the view. */
@OptIn(ExperimentalForeignApi::class)
private class CameraPreviewUIView(
    session: AVCaptureSession,
) : UIView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    private val previewLayer = AVCaptureVideoPreviewLayer(session = session).apply {
        videoGravity = AVLayerVideoGravityResizeAspectFill
    }

    init {
        layer.addSublayer(previewLayer)
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        previewLayer.frame = bounds
    }
}

@Composable
actual fun rememberCameraCaptureController(): CameraCaptureController = remember { IosCameraCaptureController() }

@Composable
actual fun CameraPreview(
    captureController: CameraCaptureController,
    flashEnabled: Boolean,
    modifier: Modifier,
) {
    val controller = captureController as IosCameraCaptureController
    DisposableEffect(controller) {
        controller.start()
        onDispose { controller.stop() }
    }
    LaunchedEffect(controller, flashEnabled) { controller.updateFlash(flashEnabled) }
    UIKitView(
        factory = { CameraPreviewUIView(controller.session) },
        modifier = modifier,
    )
}
