package com.picmorrow.core.config

/**
 * Text settings that can be changed remotely (Firebase Remote Config). [key] is the Remote Config
 * parameter name; [defaultValue] applies offline, on first launch and where no backend exists.
 */
enum class RemoteText(val key: String, val defaultValue: String) {
    /** Where the "Update now" button sends Android users. */
    StoreUrlAndroid(
        key = "store_url_android",
        defaultValue = "https://play.google.com/store/apps/details?id=com.picmorrow",
    ),

    /** Where the "Update now" button sends iOS users; empty until the app is on the App Store. */
    StoreUrlIos(key = "store_url_ios", defaultValue = ""),
    ;

    companion object {
        /** Every setting's default, keyed by its Remote Config name. */
        fun defaults(): Map<String, String> = entries.associate { it.key to it.defaultValue }
    }
}
