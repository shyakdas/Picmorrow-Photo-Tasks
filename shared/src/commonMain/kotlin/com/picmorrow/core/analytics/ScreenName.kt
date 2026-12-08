package com.picmorrow.core.analytics

/**
 * Turns a navigation route into a screen name without ids or arguments, so `task-detail/{taskId}`
 * and `task-detail/42` both become `task-detail`. Returns null for a missing or blank route.
 */
fun screenNameForRoute(route: String?): String? =
    route
        ?.substringBefore('/')
        ?.substringBefore('?')
        ?.takeIf { it.isNotBlank() }
