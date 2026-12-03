package com.picmorrow.feature.phototasks.domain.photo

/** Checks that a captured photo still exists as a regular file on this device. */
fun interface PhotoFileChecker {
    fun isFile(path: String): Boolean
}
