package com.picmorrow.feature.review.domain

/**
 * When to ask for a rating: only after the user has finished a few tasks, has used the app on more
 * than one day, and has not been asked in the last four months. Both stores add their own caps
 * (Apple: three times a year), so this only decides when asking makes sense.
 */
object ReviewPromptPolicy {
    const val MinUseMillis = 24L * 60 * 60 * 1000
    const val MinGapMillis = 120L * 24 * 60 * 60 * 1000

    fun shouldAsk(history: ReviewHistory, nowMillis: Long, minCompletedTasks: Long): Boolean {
        val firstCompletion = history.firstCompletionAtMillis
        val lastPrompt = history.lastPromptAtMillis
        return firstCompletion != null &&
            history.completedTasks >= minCompletedTasks &&
            nowMillis - firstCompletion >= MinUseMillis &&
            (lastPrompt == null || nowMillis - lastPrompt >= MinGapMillis)
    }
}
