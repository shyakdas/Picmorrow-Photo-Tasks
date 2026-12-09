package com.picmorrow.feature.appupdate.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Offers a newer version without blocking the app ("soft" update). Android uses Google Play's
 * in-app updates, which download in the background; iOS compares the build with Remote Config's
 * `latest_version_code_ios` and sends the user to the App Store.
 */
interface SoftUpdateController {
    val state: StateFlow<SoftUpdateState>

    /** Looks for a newer version. Safe to call more than once. */
    fun check()

    /** The user tapped "Update". */
    fun startUpdate()

    /** The user tapped "Restart" after the download finished (Android only). */
    fun completeUpdate()

    /** The user tapped "Later": hide the offer until the next launch. */
    fun dismiss()
}

sealed interface SoftUpdateState {
    /** Nothing to offer, or the user said "Later". */
    data object None : SoftUpdateState

    /** A newer version exists. [storeUrl] is opened by the banner when the platform needs it (iOS). */
    data class Available(val storeUrl: String? = null) : SoftUpdateState

    /** Android finished downloading the update; restarting installs it. */
    data object ReadyToInstall : SoftUpdateState
}

/** Offers nothing. Used in previews, tests and builds without a store. */
object NoSoftUpdates : SoftUpdateController {
    override val state: StateFlow<SoftUpdateState> = MutableStateFlow(SoftUpdateState.None)

    override fun check() = Unit

    override fun startUpdate() = Unit

    override fun completeUpdate() = Unit

    override fun dismiss() = Unit
}
