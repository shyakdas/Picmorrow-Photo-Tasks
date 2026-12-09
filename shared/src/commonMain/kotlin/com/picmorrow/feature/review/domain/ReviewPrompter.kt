package com.picmorrow.feature.review.domain

/**
 * Shows the store's own rating sheet: Google Play's in-app review on Android, StoreKit on iOS. The
 * stores decide whether it really appears (they cap how often) and never say what the user chose.
 */
fun interface ReviewPrompter {
    /** Asks the store to show its rating sheet over the current screen. Call on the main thread. */
    fun requestReview()
}

/** Never asks. Used in previews, tests and builds without a store. */
val NoReviewPrompter = ReviewPrompter {}
