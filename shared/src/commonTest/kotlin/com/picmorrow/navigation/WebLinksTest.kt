package com.picmorrow.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WebLinksTest {
    @Test
    fun mapsKnownLinksToRoutes() {
        assertEquals(AppDestination.Camera.route, WebLinks.routeFor(WebLinks.camera))
        assertEquals(AppDestination.Settings.route, WebLinks.routeFor(WebLinks.settings))
        assertEquals(AppDestination.TaskDetails.route(42), WebLinks.routeFor(WebLinks.task(42)))
    }

    @Test
    fun ignoresQueryFragmentTrailingSlashAndHostCase() {
        val link = "https://SHYAKDAS.github.io/Picmorrow-Photo-Tasks/open/camera/?utm_source=x#top"

        assertEquals(AppDestination.Camera.route, WebLinks.routeFor(link))
    }

    @Test
    fun theBareLinkJustOpensTheApp() {
        assertNull(WebLinks.routeFor(WebLinks.BaseUrl))
        assertNull(WebLinks.routeFor("${WebLinks.BaseUrl}/"))
        assertNull(WebLinks.routeFor("${WebLinks.BaseUrl}/something-new"))
    }

    @Test
    fun rejectsOtherAddresses() {
        listOf(
            null,
            "",
            "http://shyakdas.github.io/Picmorrow-Photo-Tasks/open/camera",
            "https://shyakdas.github.io.example.com/Picmorrow-Photo-Tasks/open/camera",
            "https://shyakdas.github.io@example.com/Picmorrow-Photo-Tasks/open/camera",
            "https://example.com/Picmorrow-Photo-Tasks/open/camera",
            "https://shyakdas.github.io/Picmorrow-Photo-Tasks/opener/camera",
            "https://shyakdas.github.io/Picmorrow-Photo-Tasks/privacy-policy.html",
        ).forEach { url -> assertNull(WebLinks.routeFor(url), "for $url") }
    }

    @Test
    fun rejectsMalformedTaskLinks() {
        listOf("task", "task/abc", "task/0", "task/-3", "task/42/edit", "camera/extra").forEach { path ->
            assertNull(WebLinks.routeFor("${WebLinks.BaseUrl}/$path"), "for $path")
        }
    }
}
