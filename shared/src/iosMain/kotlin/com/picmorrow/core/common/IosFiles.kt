package com.picmorrow.core.common

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
internal fun documentsDirectoryPath(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "Documents directory is unavailable" }
}

private const val DocumentsSegment = "/Documents/"

/** Folder for captured task photos, created on first use. */
@OptIn(ExperimentalForeignApi::class)
internal fun photosDirectoryPath(): String {
    val path = "${documentsDirectoryPath()}/photos"
    NSFileManager.defaultManager.createDirectoryAtPath(
        path,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return path
}

/**
 * iOS moves the app container (and its Documents folder) when the app is updated or restored,
 * so stored absolute paths can go stale. Re-root a path under today's Documents folder when the
 * stored one no longer exists.
 */
internal fun resolvePhotoPath(storedPath: String): String {
    if (NSFileManager.defaultManager.fileExistsAtPath(storedPath)) return storedPath
    val relative = storedPath.substringAfter(DocumentsSegment, missingDelimiterValue = "")
    return if (relative.isEmpty()) storedPath else "${documentsDirectoryPath()}/$relative"
}

/**
 * Keeps everything Picmorrow stores in Documents (photos, the task database and settings) out of
 * iCloud and computer backups, matching Android's allowBackup=false and the privacy policy.
 * The flag on the folder covers files created in it later. Returns false if iOS refused it.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun excludeDocumentsFromBackup(): Boolean =
    NSURL.fileURLWithPath(documentsDirectoryPath()).setResourceValue(
        true,
        forKey = NSURLIsExcludedFromBackupKey,
        error = null,
    )
