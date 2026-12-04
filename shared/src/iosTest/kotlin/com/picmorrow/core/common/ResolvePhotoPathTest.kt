package com.picmorrow.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class ResolvePhotoPathTest {
    private val documents = "/var/mobile/Containers/Data/Application/NEW/Documents"

    @Test
    fun relativePathResolvesUnderDocuments() {
        assertEquals(
            "$documents/photos/picmorrow-1.jpg",
            resolvePhotoPath("photos/picmorrow-1.jpg", documents) { false },
        )
    }

    @Test
    fun existingAbsolutePathIsKept() {
        val stored = "/var/mobile/Containers/Data/Application/OLD/Documents/photos/picmorrow-1.jpg"
        assertEquals(stored, resolvePhotoPath(stored, documents) { it == stored })
    }

    @Test
    fun staleAbsolutePathIsReRootedUnderTodaysDocuments() {
        val stored = "/var/mobile/Containers/Data/Application/OLD/Documents/photos/picmorrow-1.jpg"
        assertEquals("$documents/photos/picmorrow-1.jpg", resolvePhotoPath(stored, documents) { false })
    }

    @Test
    fun absolutePathOutsideDocumentsIsLeftAlone() {
        val stored = "/tmp/picmorrow-1.jpg"
        assertEquals(stored, resolvePhotoPath(stored, documents) { false })
    }

    @Test
    fun storedPhotoPathIsRelativeToDocuments() {
        assertEquals("photos/picmorrow-1.jpg", storedPhotoPath("picmorrow-1.jpg"))
    }
}
