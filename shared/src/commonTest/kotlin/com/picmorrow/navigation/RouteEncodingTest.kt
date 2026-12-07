package com.picmorrow.navigation

import kotlin.test.Test
import kotlin.test.assertEquals

class RouteEncodingTest {
    @Test
    fun lettersDigitsAndUnreservedPunctuationAreKept() {
        assertEquals("abcXYZ019-_.~", encodeRouteArgument("abcXYZ019-_.~"))
    }

    @Test
    fun emptyValueStaysEmpty() {
        assertEquals("", encodeRouteArgument(""))
    }

    @Test
    fun reservedCharactersArePercentEncodedInUppercaseHex() {
        assertEquals("%2F%3F%26%3D%23%25%20%2B", encodeRouteArgument("/?&=#% +"))
    }

    @Test
    fun nonAsciiCharactersAreEncodedAsUtf8Bytes() {
        assertEquals("caf%C3%A9", encodeRouteArgument("café"))
        assertEquals("%F0%9F%93%B7", encodeRouteArgument("📷"))
    }

    @Test
    fun photoPathRoundTripsThroughNewPhotoTaskRoute() {
        assertEquals(
            "new-photo-task?photoPath=%2Fvar%2Fmobile%2Fphotos%2Fpicmorrow-1.jpg&category=Buy",
            AppDestination.NewPhotoTask.route("/var/mobile/photos/picmorrow-1.jpg", "Buy"),
        )
    }

    @Test
    fun newPhotoTaskRouteLeavesOutAMissingCategory() {
        assertEquals(
            "new-photo-task?photoPath=%2Fp.jpg",
            AppDestination.NewPhotoTask.route("/p.jpg", categoryName = null),
        )
    }

    @Test
    fun taskDetailsRouteUsesTaskId() {
        assertEquals("task-detail/7", AppDestination.TaskDetails.route(7))
        assertEquals("taskId", AppDestination.TaskDetails.TaskIdArg)
        assertEquals("photoPath", AppDestination.NewPhotoTask.PhotoPathArg)
        assertEquals("category", AppDestination.NewPhotoTask.CategoryArg)
    }
}
