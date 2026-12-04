package com.picmorrow.feature.phototasks.domain.model

/** What a photo task is for. Stored by [name] in the database. */
enum class TaskCategory {
    Parking,
    Buy,
    Collect,
    Remember,
    ;

    companion object {
        /** Parses a stored name; unknown values (never written by the app) fall back to [Remember]. */
        fun fromName(name: String): TaskCategory = entries.firstOrNull { it.name == name } ?: Remember
    }
}
