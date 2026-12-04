package com.picmorrow.feature.taskdetails.data

import com.picmorrow.core.common.resolvePhotoPath
import com.picmorrow.feature.taskdetails.domain.GalleryAccessDeniedException
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.Photos.PHAccessLevelAddOnly
import platform.Photos.PHAssetChangeRequest
import platform.Photos.PHAuthorizationStatusDenied
import platform.Photos.PHAuthorizationStatusRestricted
import platform.Photos.PHPhotoLibrary
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Copies task photos to the user's photo library (add-only access). Paths already exported are
 * remembered so a second save does not create a duplicate, matching the Android behaviour.
 */
class IosTaskPhotoStorage : TaskPhotoStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override suspend fun saveToGallery(photoPath: String) {
        val path = resolvePhotoPath(photoPath)
        require(NSFileManager.defaultManager.fileExistsAtPath(path)) { "The task photo is unavailable" }
        val fileName = path.substringAfterLast('/')
        val exported = exportedFileNames()
        if (fileName in exported) return
        if (isAddAccessDenied()) throw GalleryAccessDeniedException()

        suspendCancellableCoroutine { continuation ->
            PHPhotoLibrary.sharedPhotoLibrary().performChanges(
                {
                    PHAssetChangeRequest.creationRequestForAssetFromImageAtFileURL(NSURL.fileURLWithPath(path))
                },
                completionHandler = { success, error ->
                    when {
                        success -> continuation.resume(Unit)
                        // The first request shows the system prompt; a refusal there lands here.
                        isAddAccessDenied() -> continuation.resumeWithException(GalleryAccessDeniedException())
                        else -> {
                            val reason = error?.localizedDescription ?: "Unable to save the photo"
                            continuation.resumeWithException(IllegalStateException(reason))
                        }
                    }
                },
            )
        }
        defaults.setObject(exported + fileName, forKey = ExportedKey)
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun deleteLocalPhoto(photoPath: String) {
        val path = resolvePhotoPath(photoPath)
        val fileManager = NSFileManager.defaultManager
        check(!fileManager.fileExistsAtPath(path) || fileManager.removeItemAtPath(path, error = null)) {
            "Unable to delete the task photo"
        }
    }

    private fun isAddAccessDenied(): Boolean =
        when (PHPhotoLibrary.authorizationStatusForAccessLevel(PHAccessLevelAddOnly)) {
            PHAuthorizationStatusDenied, PHAuthorizationStatusRestricted -> true
            else -> false
        }

    private fun exportedFileNames(): List<String> =
        defaults.stringArrayForKey(ExportedKey).orEmpty().filterIsInstance<String>()

    private companion object {
        const val ExportedKey = "exported_gallery_photos"
    }
}
