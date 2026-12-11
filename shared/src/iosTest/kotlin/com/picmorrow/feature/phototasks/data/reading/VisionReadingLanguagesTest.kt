package com.picmorrow.feature.phototasks.data.reading

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VisionReadingLanguagesTest {
    @Test
    fun withoutDevanagariVisionKeepsItsDefaults() {
        assertNull(visionRecognitionLanguages(listOf("en-US", "fr-FR", "zh-Hans")))
    }

    @Test
    fun supportedDevanagariLanguagesAreAddedAfterEnglish() {
        val languages = visionRecognitionLanguages(listOf("en-US", "hi-IN", "mr-IN", "de-DE"))

        assertEquals(listOf("en-US", "hi-IN", "mr-IN"), languages)
    }

    @Test
    fun bareLanguageCodesMatchToo() {
        assertEquals(listOf("en-US", "ne"), visionRecognitionLanguages(listOf("ne")))
    }
}
