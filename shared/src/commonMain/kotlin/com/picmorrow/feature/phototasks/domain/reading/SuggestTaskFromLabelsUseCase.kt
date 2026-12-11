package com.picmorrow.feature.phototasks.domain.reading

import com.picmorrow.feature.phototasks.domain.model.TaskCategory

/**
 * Turns what a photo with no usable text shows (a dripping tap, a plant, a jacket) into a task title,
 * so the user starts from "Buy jacket" instead of an empty field.
 *
 * Nothing is made up: the title is the most confident thing the on-device model saw, phrased for the
 * category the user picked. Labels that say nothing useful about a task (a pattern, a room, a person)
 * are ignored, and a specific label ("houseplant") wins over a broad one ("plant"). There are no notes
 * and no category, because a label alone can't say what the user wants to do. A parking photo with no
 * text gets no suggestion: the place matters there, not the objects in the shot.
 */
class SuggestTaskFromLabelsUseCase {
    /**
     * @param chosenCategory the category the user picked before taking the photo, or null when the
     * photo decides (the title then reads as something to remember).
     */
    operator fun invoke(labels: List<PhotoLabel>, chosenCategory: TaskCategory?): TaskSuggestion? {
        if (chosenCategory == TaskCategory.Parking) return null
        val confident = labels
            .filter { it.confidence >= MIN_CONFIDENCE }
            .sortedByDescending { it.confidence }
            .map { normalised(it.name) }
            .filter { it.count(Char::isLetter) >= MIN_LABEL_LETTERS && it !in IgnoredLabels }
        val subject = confident.firstOrNull { it !in BroadLabels } ?: confident.firstOrNull()
        return subject?.let {
            TaskSuggestion(
                title = titleFor(chosenCategory ?: TaskCategory.Remember, it).take(TITLE_MAX_LENGTH).trim(),
                notes = "",
                source = SuggestionSource.PhotoContent,
            )
        }
    }

    private fun titleFor(category: TaskCategory, subject: String): String = when (category) {
        TaskCategory.Buy -> "Buy $subject"
        TaskCategory.Collect -> "Collect $subject"
        TaskCategory.Parking, TaskCategory.Remember -> subject.replaceFirstChar(Char::uppercaseChar)
    }

    /** "potted_plant" (Vision) and "Potted plant" both become "potted plant". */
    private fun normalised(name: String): String = name
        .replace(Separators, " ")
        .trim()
        .lowercase()

    private companion object {
        const val MIN_CONFIDENCE = 0.5f
        const val MIN_LABEL_LETTERS = 3
        const val TITLE_MAX_LENGTH = 60
        val Separators = Regex("[_\\s-]+")

        /** Shapes, scenes, materials, people and text: never a task title. */
        val IgnoredLabels = setOf(
            "pattern", "rectangle", "circle", "font", "text", "document", "paper", "poster",
            "handwriting", "printed page", "screenshot", "illustrations", "art", "sky", "night sky",
            "cloud", "night", "dark", "darkness", "light", "lighting", "room", "interior room",
            "indoor", "outdoor", "structure", "material", "textile", "wood processed", "wood natural",
            "metal", "plastic", "event", "fun", "smile", "selfie", "skin", "hair", "beard", "eyelash",
            "moustache", "ear", "hand", "nail", "tattoo", "person", "people", "adult", "child", "baby",
            "face", "crowd", "team", "close up", "macro photography", "monochrome", "black", "white",
        )

        /** Whole families of things: used only when nothing more specific was seen. */
        val BroadLabels = setOf(
            "clothing", "apparel", "food", "furniture", "vehicle", "conveyance", "animal", "plant",
            "container", "tool", "machine", "consumer electronics", "electronics", "equipment",
            "appliance", "housewares", "building", "land", "water body",
        )
    }
}
