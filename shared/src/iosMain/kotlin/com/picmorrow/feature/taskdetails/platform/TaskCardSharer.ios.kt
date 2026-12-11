package com.picmorrow.feature.taskdetails.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.UIKit.popoverPresentationController

@Composable
actual fun rememberTaskCardSharer(): TaskCardSharer = remember { IosTaskCardSharer() }

/** Presents the system share sheet over the top view controller of the active window scene. */
private class IosTaskCardSharer : TaskCardSharer {
    override suspend fun share(image: ImageBitmap, text: String, chooserTitle: String) {
        val uiImage = image.toUIImage()
        val presenter = topViewController()
        if (uiImage != null && presenter != null) {
            val controller =
                UIActivityViewController(activityItems = listOf(uiImage, text), applicationActivities = null)
            present(controller, presenter)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun present(controller: UIActivityViewController, presenter: UIViewController) {
        // On iPad the sheet is a popover and needs an anchor; the middle of the screen is fine.
        controller.popoverPresentationController?.let { popover ->
            val view = presenter.view
            popover.sourceView = view
            popover.sourceRect = view.bounds.useContents { CGRectMake(size.width / 2, size.height / 2, 0.0, 0.0) }
        }
        presenter.presentViewController(controller, animated = true, completion = null)
    }

    private fun topViewController(): UIViewController? {
        val scene = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
        var controller = scene?.keyWindow?.rootViewController
        while (controller?.presentedViewController != null) {
            controller = controller.presentedViewController
        }
        return controller
    }
}

private fun ImageBitmap.toUIImage(): UIImage? =
    Image.makeFromBitmap(asSkiaBitmap())
        .encodeToData(EncodedImageFormat.PNG)
        ?.bytes
        ?.let { png -> UIImage.imageWithData(png.toNSData()) }

@OptIn(ExperimentalForeignApi::class)
private fun ByteArray.toNSData(): NSData =
    usePinned { pinned -> NSData.create(bytes = pinned.addressOf(0), length = size.toULong()) }
