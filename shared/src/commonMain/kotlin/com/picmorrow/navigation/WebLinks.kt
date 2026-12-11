package com.picmorrow.navigation

/**
 * Web links that open the app: Android App Links and iOS Universal Links under [BaseUrl]. The same
 * links open a web page when the app is not installed (`docs/open/`).
 *
 * | Link | Opens |
 * | --- | --- |
 * | `/open` | the app as usual |
 * | `/open/camera` | the camera |
 * | `/open/settings` | Settings |
 * | `/open/task/42` | that task's details (task ids exist on one device only) |
 *
 * Changing the host or path also needs the Android manifest intent filter, the iOS entitlements
 * (`iosApp/Configuration/iosApp.entitlements`) and the files in `docs/web-links/` to match.
 */
object WebLinks {
    const val Host = "shyakdas.github.io"
    const val PathPrefix = "/Picmorrow-Photo-Tasks/open"
    const val BaseUrl = "https://$Host$PathPrefix"

    private const val CameraSegment = "camera"
    private const val SettingsSegment = "settings"
    private const val TaskSegment = "task"

    val camera: String = "$BaseUrl/$CameraSegment"
    val settings: String = "$BaseUrl/$SettingsSegment"

    fun task(taskId: Long): String = "$BaseUrl/$TaskSegment/$taskId"

    /**
     * The in-app route for [url], or null when the link is not one of ours or names nothing more than
     * the app itself (the app then opens as usual). Query strings and fragments are ignored.
     */
    fun routeFor(url: String?): String? {
        val segments = url?.let(::pathAfterPrefix)?.split('/')?.filter { it.isNotEmpty() } ?: return null
        return when (segments.firstOrNull()) {
            CameraSegment -> AppDestination.Camera.route.takeIf { segments.size == 1 }
            SettingsSegment -> AppDestination.Settings.route.takeIf { segments.size == 1 }
            TaskSegment ->
                segments.getOrNull(1)
                    ?.toLongOrNull()
                    ?.takeIf { taskId -> taskId > 0 && segments.size == 2 }
                    ?.let(AppDestination.TaskDetails::route)
            else -> null
        }
    }

    /** The path below [PathPrefix] ("" for the prefix itself), or null for any other address. */
    private fun pathAfterPrefix(url: String): String? {
        val address = url.trim().substringBefore('#').substringBefore('?')
        val origin = "https://$Host"
        val path = if (address.startsWith(origin, ignoreCase = true)) address.substring(origin.length) else ""
        return when {
            path == PathPrefix -> ""
            path.startsWith("$PathPrefix/") -> path.removePrefix("$PathPrefix/")
            else -> null
        }
    }
}
