@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_settings_content_description
import com.picmorrow.ui.motion.motionEnabled
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeTopBar(
    titleRes: StringResource,
    iconTint: Color,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = TOP_BAR_TOP_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(titleRes),
            color = iconTint,
            fontSize = SCREEN_TITLE_TEXT_SIZE,
            lineHeight = SCREEN_TITLE_LINE_HEIGHT,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = onSettingsClick, modifier = Modifier.size(SETTINGS_BUTTON_SIZE)) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(Res.string.active_settings_content_description),
                modifier = Modifier
                    .size(SETTINGS_ICON_SIZE)
                    .slowSpin(),
                tint = iconTint,
            )
        }
    }
}

/** Turns the gear slowly and endlessly, like a cog at work. Stays still when motion is reduced. */
private fun Modifier.slowSpin(): Modifier = composed {
    if (!motionEnabled()) return@composed Modifier
    val rotation = rememberInfiniteTransition(label = "settingsSpin").animateFloat(
        initialValue = 0f,
        targetValue = FULL_TURN_DEGREES,
        animationSpec = infiniteRepeatable(tween(SPIN_PERIOD_MILLIS, easing = LinearEasing)),
        label = "settingsSpinDegrees",
    )
    // Read the angle in the layer block so each frame only redraws, without recomposing.
    graphicsLayer { rotationZ = rotation.value }
}

private val TOP_BAR_TOP_PADDING = 20.dp
private val SETTINGS_BUTTON_SIZE = 44.dp
private val SETTINGS_ICON_SIZE = 24.dp
private val SCREEN_TITLE_TEXT_SIZE = 28.sp
private val SCREEN_TITLE_LINE_HEIGHT = 34.sp
private const val SPIN_PERIOD_MILLIS = 8_000
private const val FULL_TURN_DEGREES = 360f
