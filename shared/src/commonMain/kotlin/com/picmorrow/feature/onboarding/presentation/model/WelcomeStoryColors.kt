@file:Suppress("MagicNumber")

package com.picmorrow.feature.onboarding.presentation.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.DarkCoral
import com.picmorrow.ui.theme.DarkSurfaceRaised
import com.picmorrow.ui.theme.DarkText
import com.picmorrow.ui.theme.LightText

/** The welcome story's illustration palette: ink sketches on warm paper, with the brand coral as paint. */
@Immutable
class WelcomeStoryColors(
    val paper: Color,
    val ink: Color,
    val concrete: Color,
    val coral: Color,
    val card: Color,
    val cardText: Color,
) {
    val evening: Color = Color(0xFF2B2A55)
    val moon: Color = Color(0xFFFFF1CF)
    val polaroid: Color = Color(0xFFFFFDF9)
    val polaroidInk: Color = Color(0xFF3A3633)
    val phone: Color = Color(0xFF1C1B1A)
    val glow: Color = Color(0xFFFFC145)
    val scan: Color = Color(0xFF9B7BFF)
    val categoryTints: List<Color> = listOf(Color(0xFF3CC4A8), Color(0xFF6C8CFF))

    companion object {
        fun forTheme(darkTheme: Boolean): WelcomeStoryColors =
            if (darkTheme) {
                WelcomeStoryColors(
                    paper = DarkSurfaceRaised,
                    ink = DarkText.copy(alpha = 0.42f),
                    concrete = Color(0xFF3A3938),
                    coral = DarkCoral,
                    card = Color(0xFF2F2E2D),
                    cardText = DarkText,
                )
            } else {
                WelcomeStoryColors(
                    paper = Color(0xFFF3EEE7),
                    ink = LightText.copy(alpha = 0.5f),
                    concrete = Color(0xFFE2DBD2),
                    coral = Coral,
                    card = Color.White,
                    cardText = LightText,
                )
            }
    }
}
