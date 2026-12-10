package com.picmorrow.ui.accessibility

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** Marks a screen or section title, so TalkBack and VoiceOver users can jump between headings. */
fun Modifier.a11yHeading(): Modifier = semantics { heading() }
