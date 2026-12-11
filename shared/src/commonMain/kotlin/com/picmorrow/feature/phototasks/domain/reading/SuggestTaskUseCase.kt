package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory

/**
 * Turns the text read from a photo into a task title, notes and, when the text makes it clear, a
 * category. The most prominent line with real words in it (the tallest one, like a headline or a
 * sign) becomes the title, phrased for the category; the next few lines become the notes. Parking
 * photos look for a level and bay, like "Level 3" and "B42".
 *
 * Nothing is made up: a category is only suggested when the text names it (a car park word, a price,
 * a parcel word), and when no line has real words in it there is no suggestion at all.
 *
 * Hindi, Marathi and Nepali text works too: Devanagari vowel signs count as part of a word, and the
 * category clue words include their Hindi forms ("पार्किंग", "कीमत", "पार्सल").
 */
class SuggestTaskUseCase {
    /**
     * @param chosenCategory the category the user picked before taking the photo, or null to let the
     * text decide.
     */
    operator fun invoke(reading: PhotoReading, chosenCategory: TaskCategory?): TaskSuggestion? {
        val lines = reading.lines
            .map { it.copy(text = cleanLine(it.text)) }
            .filter { it.text.count(::isWordCharacter) >= MIN_LINE_CHARACTERS }
        return if (lines.isEmpty()) null else suggestFrom(lines, chosenCategory)
    }

    private fun suggestFrom(lines: List<ReadTextLine>, chosenCategory: TaskCategory?): TaskSuggestion? {
        val detectedCategory = detectCategory(lines)
        val category = chosenCategory ?: detectedCategory ?: TaskCategory.Remember
        val parkingSpot = if (category == TaskCategory.Parking) findParkingSpot(lines) else null
        val spotTitle = parkingSpot?.title
        val headline = lines
            .filter { it.text.count(::isLetterOrSign) >= MIN_HEADLINE_LETTERS }
            .maxByOrNull { it.height }
        if (headline == null && parkingSpot == null) return null

        val subject = spotTitle ?: sentenceCase(requireNotNull(headline).text)
        val title = titleFor(category, subject)
            .take(TITLE_MAX_LENGTH)
            .trim()

        val notes = lines
            .sortedBy { it.top }
            .map { it.text }
            .filter { it != headline?.text && (spotTitle == null || !spotTitle.contains(it, ignoreCase = true)) }
            .take(NOTE_LINE_COUNT)
            .joinToString(separator = NOTE_SEPARATOR)
            .take(NOTES_MAX_LENGTH)
            .trim()
        return TaskSuggestion(
            title = title,
            notes = notes,
            category = detectedCategory,
            parkingSpot = parkingSpot?.label,
        )
    }

    private fun titleFor(category: TaskCategory, subject: String): String = when (category) {
        TaskCategory.Parking -> "Parked at $subject"
        TaskCategory.Buy -> "Buy $subject"
        TaskCategory.Collect -> "Collect $subject"
        TaskCategory.Remember -> capitalised(subject)
    }

    /** The category whose clue words appear most often in the text, or null when none appear. */
    private fun detectCategory(lines: List<ReadTextLine>): TaskCategory? {
        val text = lines.joinToString(" ") { it.text }
        return CategoryClues
            .map { (category, clues) -> category to clues.sumOf { clue -> clue.findAll(text).count() } }
            .filter { (_, score) -> score > 0 }
            .maxByOrNull { (_, score) -> score }
            ?.first
    }

    private fun findParkingSpot(lines: List<ReadTextLine>): ParkingSpot? {
        val text = lines.sortedBy { it.top }.joinToString(" ") { it.text }
        val level = LevelPattern.find(text)?.groupValues?.get(1)
        val bay = BayPattern.findAll(text)
            .map { it.value }
            .firstOrNull { level == null || !it.equals("P$level", ignoreCase = true) }
        return if (level == null && bay == null) null else ParkingSpot(level = level, bay = bay)
    }

    private fun cleanLine(text: String): String = text.replace(Whitespace, " ").trim()

    private fun capitalised(text: String): String = text.replaceFirstChar(Char::uppercaseChar)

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

        val CategoryClues: List<Pair<TaskCategory, List<Regex>>> = listOf(
            TaskCategory.Parking to listOf(
                Regex("(?i)\\b(?:parking|car\\s?park|valet|pay\\s?(?:and|&)\\s?display)\\b"),
                // Hindi clue words have no \b: word boundaries split Devanagari words at their vowel signs.
                Regex("पार्किंग|वाहन\\s?स्थल"),
                Regex("(?i)\\b(?:level|lvl|deck|bay|basement|pillar)\\s*-?\\s*[A-Z]?\\d{1,3}\\b"),
            ),
            TaskCategory.Buy to listOf(
                Regex("[₹$€£¥]\\s?[\\d०-९]"),
                Regex("(?:रु|रू)\\.?\\s?[\\d०-९]"),
                Regex("मूल्य|कीमत|एमआरपी|छूट|ऑफर"),
                Regex("(?i)\\b(?:rs\\.?|inr|usd|eur|gbp)\\s?\\d"),
                Regex("(?i)\\b(?:mrp|price|sale|offer|discount|net\\s?wt|best\\s?before)\\b"),
                Regex("(?i)\\d+\\s?%\\s?off\\b"),
                Regex("(?i)\\b\\d+(?:[.,]\\d+)?\\s?(?:ml|ltr|kg|gm|oz|lb|pcs)\\b"),
            ),
            TaskCategory.Collect to listOf(
                Regex("(?i)\\b(?:parcel|package|pick\\s?-?up|pickup|tracking|awb|shipment|courier|locker)\\b"),
                Regex("(?i)\\b(?:order|collect|collection|delivery)\\s?(?:no\\.?|number|id|#|point|by)\\b"),
                Regex("(?i)\\bready\\s(?:for|to)\\s(?:collect|collection|pick)"),
                Regex("पार्सल|पैकेट|कूरियर|डिलीवरी|ऑर्डर|पिकअप|शिपमेंट"),
            ),
        )
    }
}

private fun isWordCharacter(char: Char): Boolean = char.isLetterOrDigit() || isVowelSign(char)

private fun isLetterOrSign(char: Char): Boolean = char.isLetter() || isVowelSign(char)

/** Vowel signs like the "ू" in "दूध" are marks, not letters, but they are part of the word. */
private fun isVowelSign(char: Char): Boolean =
    char.category == CharCategory.NON_SPACING_MARK || char.category == CharCategory.COMBINING_SPACING_MARK
