@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.gradientColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.parking_spot_remove
import com.picmorrow.ui.preview.PreviewUiMode
import org.jetbrains.compose.resources.stringResource

/**
 * Where the car is, read from the parking photo ("Level 3 · B42"), as a bold pill with a "P" mark,
 * so it can be read at a glance on the task card. On the new-task form it has a close button that
 * drops the spot when the photo was read wrong.
 */
@Composable
fun ParkingSpotBadge(
    label: String,
    textColor: Color,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
) {
    val accent = PhotoTaskCategory.Parking.gradientColors.first()
    val shape = RoundedCornerShape(BADGE_CORNER_RADIUS)
    Row(
        modifier = modifier
            .testTag("parking_spot_badge")
            .background(accent.copy(alpha = BADGE_WASH_ALPHA), shape)
            .border(BADGE_BORDER_WIDTH, accent.copy(alpha = BADGE_BORDER_ALPHA), shape)
            .padding(start = BADGE_START_PADDING, end = if (onRemove == null) BADGE_END_PADDING else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalParking,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(PARKING_ICON_SIZE),
        )
        Spacer(Modifier.width(BADGE_ICON_SPACING))
        Text(
            text = label,
            color = textColor,
            fontSize = BADGE_TEXT_SIZE,
            lineHeight = BADGE_LINE_HEIGHT,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            modifier = Modifier.padding(vertical = BADGE_VERTICAL_PADDING),
        )
        if (onRemove != null) {
            IconButton(onClick = onRemove, modifier = Modifier.size(REMOVE_BUTTON_SIZE)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(Res.string.parking_spot_remove),
                    tint = textColor.copy(alpha = REMOVE_ICON_ALPHA),
                    modifier = Modifier.size(REMOVE_ICON_SIZE),
                )
            }
        }
    }
}

@Preview(name = "Parking spot badge - Light", showBackground = true, uiMode = PreviewUiMode.NightNo)
@Composable
@Suppress("UnusedPrivateMember")
private fun ParkingSpotBadgePreview() {
    ParkingSpotBadge(label = "Level 3 · B42", textColor = Color.Black, onRemove = {})
}

private val BADGE_CORNER_RADIUS = 8.dp
private const val BADGE_WASH_ALPHA = 0.14f
private const val BADGE_BORDER_ALPHA = 0.4f
private val BADGE_BORDER_WIDTH = 1.dp
private val BADGE_START_PADDING = 6.dp
private val BADGE_END_PADDING = 10.dp
private val BADGE_VERTICAL_PADDING = 4.dp
private val PARKING_ICON_SIZE = 16.dp
private val BADGE_ICON_SPACING = 4.dp
private val BADGE_TEXT_SIZE = 13.sp
private val BADGE_LINE_HEIGHT = 16.sp
private val REMOVE_BUTTON_SIZE = 28.dp
private val REMOVE_ICON_SIZE = 14.dp
private const val REMOVE_ICON_ALPHA = 0.7f
