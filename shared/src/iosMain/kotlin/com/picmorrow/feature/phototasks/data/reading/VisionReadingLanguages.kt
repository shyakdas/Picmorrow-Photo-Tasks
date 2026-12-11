package com.picmorrow.feature.phototasks.data.reading

/**
 * The languages to ask Vision's text recognizer for: English first, as today, plus Hindi, Marathi or
 * Nepali when this iOS version's accurate recognizer lists one of them in [supported]. Returns null
 * when it lists none, so the recognizer keeps its default languages and reads exactly as before.
 */
internal fun visionRecognitionLanguages(supported: List<String>): List<String>? {
    val devanagari = DevanagariLanguages.mapNotNull { code ->
        supported.firstOrNull { it == code || it.startsWith("$code-") }
    }
    return if (devanagari.isEmpty()) null else listOf(EnglishLanguage) + devanagari
}

private const val EnglishLanguage = "en-US"
private val DevanagariLanguages = listOf("hi", "mr", "ne")
