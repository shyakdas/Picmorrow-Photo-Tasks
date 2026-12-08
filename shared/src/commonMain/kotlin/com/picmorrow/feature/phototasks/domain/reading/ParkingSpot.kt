package com.picmorrow.feature.phototasks.domain.reading

/**
 * Where a car is parked, read from a sign: a [level] ("3"), a [bay] ("B42"), or both.
 * [title] is how it reads inside a task title ("level 3, B42"); [label] is the short badge
 * shown on the task card and in the reminder ("Level 3 · B42").
 */
data class ParkingSpot(
    val level: String?,
    val bay: String?,
) {
    val title: String
        get() = when {
            level != null && bay != null -> "level $level, $bay"
            level != null -> "level $level"
            else -> "bay $bay"
        }

    val label: String
        get() = listOfNotNull(level?.let { "Level $it" }, bay?.let { if (level == null) "Bay $it" else it })
            .joinToString(separator = LABEL_SEPARATOR)

    companion object {
        private const val LABEL_SEPARATOR = " · "

        /**
         * Whether a task [title] already says where the car is, so a reminder doesn't repeat it.
         * Each part of the [label] ("Level 3", "B42") must appear in the title, ignoring case.
         */
        fun isMentionedIn(title: String, label: String): Boolean =
            label.split(LABEL_SEPARATOR).all { part -> title.contains(part.removePrefix("Bay "), ignoreCase = true) }

        /** The reminder text for a task: its title, followed by the parking spot when the title doesn't say it. */
        fun reminderText(title: String, label: String?): String =
            if (label.isNullOrBlank() || isMentionedIn(title, label)) title else "$title$LABEL_SEPARATOR$label"
    }
}
