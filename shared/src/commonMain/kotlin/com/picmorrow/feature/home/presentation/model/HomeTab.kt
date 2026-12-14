package com.picmorrow.feature.home.presentation.model

/** The Home tabs. [screenName] is the screen_view each one sends when the user switches to it. */
enum class HomeTab(val screenName: String) {
    Active("home"),
    Completed("completed"),
}
