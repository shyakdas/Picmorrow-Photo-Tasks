package com.picmorrow.navigation

sealed class AppDestination(val route: String) {
    data object Welcome : AppDestination("welcome")
    data object Home : AppDestination("home")
    data object Settings : AppDestination("settings")
    data object About : AppDestination("about")
    data object PrivacyPolicy : AppDestination("privacy-policy")
    data object Camera : AppDestination("camera")
    data object TaskDetails : AppDestination("task-detail/{taskId}") {
        const val TaskIdArg = "taskId"

        fun route(taskId: Long): String = "task-detail/$taskId"
    }
    data object NewPhotoTask : AppDestination("new-photo-task?photoPath={photoPath}&category={category}") {
        const val PhotoPathArg = "photoPath"
        const val CategoryArg = "category"

        /** A null [categoryName] leaves the category to the photo's text. */
        fun route(photoPath: String, categoryName: String?): String =
            "new-photo-task?$PhotoPathArg=${encodeRouteArgument(photoPath)}" +
                categoryName?.let { "&$CategoryArg=${encodeRouteArgument(it)}" }.orEmpty()
    }
}
