package com.picmorrow.core.common

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

private const val DocumentsSegment = "/Documents/"
private const val PhotosFolder = "photos"

@OptIn(ExperimentalForeignApi::class)
private fun userDirectoryPath(directory: NSSearchPathDirectory): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = directory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(url?.path) { "User directory $directory is unavailable" }
}

/** Documents holds the captured task photos. */
internal fun documentsDirectoryPath(): String = userDirectoryPath(NSDocumentDirectory)

/** Application Support holds app-internal data the user never sees: the database and settings. */
internal fun applicationSupportDirectoryPath(): String = userDirectoryPath(NSApplicationSupportDirectory)

/** Folder for captured task photos, created on first use. */
@OptIn(ExperimentalForeignApi::class)
internal fun photosDirectoryPath(): String {
    val path = "${documentsDirectoryPath()}/$PhotosFolder"
    NSFileManager.defaultManager.createDirectoryAtPath(
        path,
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    return path
}

/**
 * The path stored for a new photo called [fileName]. It is relative to Documents because iOS moves
 * the app container (and its absolute path) when the app is updated or restored.
 */
internal fun storedPhotoPath(fileName: String): String = "$PhotosFolder/$fileName"

/**
 * Turns a stored photo path into today's absolute path. New photos are stored relative to
 * Documents; older ones were stored as absolute paths, which are re-rooted under today's Documents
 * folder when the container has moved.
 */
internal fun resolvePhotoPath(storedPath: String): String =
    resolvePhotoPath(storedPath, documentsDirectoryPath()) { NSFileManager.defaultManager.fileExistsAtPath(it) }

/** Pure form of [resolvePhotoPath], separated so it can be tested without the file system. */
internal fun resolvePhotoPath(
    storedPath: String,
    documentsPath: String,
    fileExists: (String) -> Boolean,
): String {
    val relative = when {
        !storedPath.startsWith("/") -> storedPath
        fileExists(storedPath) -> null
        else -> storedPath.substringAfter(DocumentsSegment, missingDelimiterValue = "").ifEmpty { null }
    }
    return relative?.let { "$documentsPath/$it" } ?: storedPath
}

/**
 * Moves [fileName] from Documents (where earlier builds kept the database and settings) into
 * Application Support, once. Does nothing when there is nothing to move or it was moved already.
 */
@OptIn(ExperimentalForeignApi::class)
internal fun moveLegacyDocumentsFile(fileName: String) {
    val fileManager = NSFileManager.defaultManager
    val legacy = "${documentsDirectoryPath()}/$fileName"
    val target = "${applicationSupportDirectoryPath()}/$fileName"
    if (fileManager.fileExistsAtPath(legacy) && !fileManager.fileExistsAtPath(target)) {
        fileManager.moveItemAtPath(legacy, toPath = target, error = null)
    }
}

/**
 * Keeps everything Picmorrow stores (photos in Documents, the database and settings in
 * Application Support) out of iCloud and computer backups, matching Android's
 * allowBackup=false and the privacy policy. The flag on a folder covers files created in it later.
 * Returns false if iOS refused it for either folder.
 */
internal fun excludeAppDataFromBackup(): Boolean =
    listOf(documentsDirectoryPath(), applicationSupportDirectoryPath())
        .map(::excludeFromBackup)
        .all { it }

@OptIn(ExperimentalForeignApi::class)
private fun excludeFromBackup(path: String): Boolean =
    NSURL.fileURLWithPath(path).setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
