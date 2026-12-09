package com.picmorrow.core.config

/**
 * Switches that can be changed remotely (Firebase Remote Config on Android). [key] is the Remote
 * Config parameter name; [defaultValue] applies offline, on first launch and where no backend exists.
 */
enum class FeatureFlag(val key: String, val defaultValue: Boolean) {
    WelcomeStoryEnabled(key = "welcome_story_enabled", defaultValue = true),
    AiAutofillEnabled(key = "ai_autofill_enabled", defaultValue = true),

    /** Off stops the in-app rating prompt. */
    ReviewPromptEnabled(key = "review_prompt_enabled", defaultValue = true),
    ;

    companion object {
        /** Every flag's default, keyed by its Remote Config name. */
        fun defaults(): Map<String, Boolean> = entries.associate { it.key to it.defaultValue }
    }
}
