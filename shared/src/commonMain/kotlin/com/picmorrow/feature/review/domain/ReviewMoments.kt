package com.picmorrow.feature.review.domain

/** Happy moments that may lead to a review prompt. ViewModels report them; the rules live elsewhere. */
fun interface ReviewMoments {
    /** A task was marked done. */
    suspend fun onTaskCompleted()
}

/** Ignores every moment. The default in ViewModels, so tests and previews never prompt. */
val NoReviewMoments = ReviewMoments {}
