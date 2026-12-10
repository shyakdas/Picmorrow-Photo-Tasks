@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.presentation.common.model.TaskListLayout
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_settings_content_description
import com.picmorrow.resources.home_layout_show_cards
import com.picmorrow.resources.home_layout_show_wall
import com.picmorrow.ui.accessibility.a11yHeading
import com.picmorrow.ui.motion.motionEnabled
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
@Suppress("LongParameterList")
internal fun HomeTopBar(
    titleRes: StringResource,
    iconTint: Color,
    onSettingsClick: () -> Unit,
    collapse: Float = 0f,
    layout: TaskListLayout? = null,
    onLayoutToggle: () -> Unit = {},
    aiAccent: Color = iconTint,
    onAiClick: (() -> Unit)? = null,
) {
    // The big title shrinks into a compact bar as the list slides under the glass header.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = lerp(TOP_BAR_TOP_PADDING, COLLAPSED_TOP_PADDING, collapse)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(titleRes),
            modifier = Modifier.a11yHeading(),
            color = iconTint,
            fontSize = lerp(SCREEN_TITLE_TEXT_SIZE, COLLAPSED_TITLE_TEXT_SIZE, collapse),
            lineHeight = lerp(SCREEN_TITLE_LINE_HEIGHT, COLLAPSED_TITLE_LINE_HEIGHT, collapse),
            fontWeight = FontWeight.Bold,
        )

        if (onAiClick != null) {
            Spacer(modifier = Modifier.width(AI_BADGE_GAP))
            AiBadge(accent = aiAccent, onClick = onAiClick)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (layout != null) {
            LayoutToggle(layout = layout, tint = iconTint, onClick = onLayoutToggle)
        }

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

/** Switches between roomy cards and the dense photo wall; the icon shows the layout you'll get. */
@Composable
private fun LayoutToggle(layout: TaskListLayout, tint: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(SETTINGS_BUTTON_SIZE)) {
        Crossfade(targetState = layout, label = "layoutToggle") { shown ->
            val wall = shown == TaskListLayout.Cards
            Icon(
                imageVector = if (wall) Icons.Rounded.GridView else Icons.Rounded.ViewAgenda,
                contentDescription = stringResource(
                    if (wall) Res.string.home_layout_show_wall else Res.string.home_layout_show_cards,
                ),
                modifier = Modifier.size(SETTINGS_ICON_SIZE),
                tint = tint,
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
private val AI_BADGE_GAP = 10.dp
private val SETTINGS_BUTTON_SIZE = 44.dp
private val SETTINGS_ICON_SIZE = 24.dp
private val SCREEN_TITLE_TEXT_SIZE = 28.sp
private val SCREEN_TITLE_LINE_HEIGHT = 34.sp
private val COLLAPSED_TOP_PADDING = 6.dp
private val COLLAPSED_TITLE_TEXT_SIZE = 20.sp
private val COLLAPSED_TITLE_LINE_HEIGHT = 26.sp
private const val SPIN_PERIOD_MILLIS = 8_000
private const val FULL_TURN_DEGREES = 360f
