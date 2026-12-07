package com.picmorrow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalPicmorrowDarkTheme = staticCompositionLocalOf { false }

// Every Material role is filled in with the coral palette, so stock components (date and time
// pickers, dialogs, switches) never fall back to Material's default violet.
private val DarkColorScheme = darkColorScheme(
    primary = DarkCoral,
    onPrimary = DarkText,
    primaryContainer = DarkCoralContainer,
    onPrimaryContainer = OnDarkCoralContainer,
    secondary = DarkCoral,
    onSecondary = DarkText,
    secondaryContainer = DarkCoralContainer,
    onSecondaryContainer = OnDarkCoralContainer,
    tertiary = DarkCoral,
    onTertiary = DarkText,
    tertiaryContainer = DarkCoralContainer,
    onTertiaryContainer = OnDarkCoralContainer,
    background = DarkBackground,
    surface = DarkBackground,
    onBackground = DarkText,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkSecondaryText,
    surfaceContainerHigh = DarkDialogSurface,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkBorder,
)

private val LightColorScheme = lightColorScheme(
    primary = Coral,
    onPrimary = DarkText,
    primaryContainer = LightCoralContainer,
    onPrimaryContainer = OnLightCoralContainer,
    secondary = Coral,
    onSecondary = DarkText,
    secondaryContainer = LightCoralContainer,
    onSecondaryContainer = OnLightCoralContainer,
    tertiary = Coral,
    onTertiary = DarkText,
    tertiaryContainer = LightCoralContainer,
    onTertiaryContainer = OnLightCoralContainer,
    background = LightBackground,
    surface = LightBackground,
    onBackground = LightText,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightSecondaryText,
    surfaceContainerHigh = LightDialogSurface,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightBorder,
)

@Composable
fun PicmorrowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalPicmorrowDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

@Composable
fun isPicmorrowDarkTheme(): Boolean = LocalPicmorrowDarkTheme.current
