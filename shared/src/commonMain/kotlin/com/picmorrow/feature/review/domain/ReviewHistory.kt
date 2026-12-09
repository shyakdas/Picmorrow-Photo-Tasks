package com.picmorrow.feature.review.domain

/** What the review rules need to know, kept on the device only. */
data class ReviewHistory(
    val completedTasks: Int = 0,
    val firstCompletionAtMillis: Long? = null,
    val lastPromptAtMillis: Long? = null,
)
