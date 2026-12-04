package com.picmorrow.feature.camera.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class PhotoSizeTest {
    @Test
    fun landscapePhotoShrinksToMaxLongEdge() {
        assertEquals(2048.0 to 1536.0, scaledPhotoSize(4032.0, 3024.0))
    }

    @Test
    fun portraitPhotoShrinksToMaxLongEdge() {
        assertEquals(1536.0 to 2048.0, scaledPhotoSize(3024.0, 4032.0))
    }

    @Test
    fun smallPhotoKeepsItsSize() {
        assertEquals(1600.0 to 1200.0, scaledPhotoSize(1600.0, 1200.0))
    }

    @Test
    fun aspectRatioIsKeptForWidePhotos() {
        assertEquals(2048.0 to 1152.0, scaledPhotoSize(3840.0, 2160.0))
    }

    @Test
    fun androidCaptureBoundIsFourByThree() {
        assertEquals(2048, MaxPhotoLongEdgePx)
        assertEquals(1536, MaxPhotoShortEdgePx)
    }
}
