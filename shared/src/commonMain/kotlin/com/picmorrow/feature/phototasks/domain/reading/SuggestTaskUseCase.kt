package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory

/**
 * Turns the text read from a photo into a task title and notes. The most prominent line (the
 * tallest text, like a headline or a sign) becomes the title, phrased for the category; the next
 * few lines become the notes. Parking photos look for a level and bay, like "Level 3" and "B42".
 */
class SuggestTaskUseCase {
    operator fun invoke(reading: PhotoReading, category: TaskCategory): TaskSuggestion? {
        val lines = reading.lines
            .map { it.copy(text = cleanLine(it.text)) }
            .filter { it.text.count(Char::isLetterOrDigit) >= MIN_LINE_CHARACTERS }
        if (lines.isEmpty()) return null

        val parkingSpot = if (category == TaskCategory.Parking) findParkingSpot(lines) else null
        val headline = lines.filter { it.text.count(Char::isLetter) >= MIN_HEADLINE_LETTERS }
            .maxByOrNull { it.height }
            ?: lines.maxBy { it.height }
        val subject = parkingSpot ?: sentenceCase(headline.text)
        val title = titleFor(category, subject).take(TITLE_MAX_LENGTH).trim()

        val notes = lines
            .sortedBy { it.top }
            .map { it.text }
            .filter { it != headline.text && (parkingSpot == null || !parkingSpot.contains(it, ignoreCase = true)) }
            .take(NOTE_LINE_COUNT)
            .joinToString(separator = NOTE_SEPARATOR)
            .take(NOTES_MAX_LENGTH)
            .trim()
        return TaskSuggestion(title = title, notes = notes)
    }

    private fun titleFor(category: TaskCategory, subject: String): String = when (category) {
        TaskCategory.Parking -> "Parked at $subject"
        TaskCategory.Buy -> "Buy $subject"
        TaskCategory.Collect -> "Collect $subject"
        TaskCategory.Remember -> subject.replaceFirstChar(Char::uppercaseChar)
    }

    private fun findParkingSpot(lines: List<ReadTextLine>): String? {
        val text = lines.sortedBy { it.top }.joinToString(" ") { it.text }
        val level = LevelPattern.find(text)?.groupValues?.get(1)
        val bay = BayPattern.findAll(text)
            .map { it.value }
            .firstOrNull { level == null || !it.equals("P$level", ignoreCase = true) }
        return when {
            level != null && bay != null -> "level $level, $bay"
            level != null -> "level $level"
            bay != null -> "bay $bay"
            else -> null
        }
    }

    private fun cleanLine(text: String): String = text.replace(Whitespace, " ").trim()

    /** Signs and labels are often in capitals; "OAT MILK 1L" reads better as "oat milk 1L" in a title. */
    private fun sentenceCase(text: String): String {
        val letters = text.filter(Char::isLetter)
        val mostlyCapitals = letters.isNotEmpty() && letters.count(Char::isUpperCase) * 2 > letters.length
        return if (mostlyCapitals) {
            text.split(" ").joinToString(" ") { word ->
                if (word.any(Char::isDigit)) word else word.lowercase()
            }
        } else {
            text
        }
    }

    private companion object {
        const val MIN_LINE_CHARACTERS = 2
        const val MIN_HEADLINE_LETTERS = 3
        const val NOTE_LINE_COUNT = 3
        const val NOTE_SEPARATOR = " · "
        const val TITLE_MAX_LENGTH = 60
        const val NOTES_MAX_LENGTH = 200
        val Whitespace = Regex("\\s+")
        val LevelPattern = Regex("(?i)\\b(?:level|lvl|floor|deck|p)\\s*-?\\s*(\\d{1,2})\\b")
        val BayPattern = Regex("\\b[A-Z]{1,2}\\s?-?\\d{1,4}\\b")
    }
}
