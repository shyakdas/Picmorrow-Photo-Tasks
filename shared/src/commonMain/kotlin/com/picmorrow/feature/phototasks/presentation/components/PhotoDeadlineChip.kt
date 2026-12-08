@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.core.common.rememberTimeFormatter
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.photo_deadline_remind_at
import com.picmorrow.resources.photo_deadline_source
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.Coral
import org.jetbrains.compose.resources.stringResource

/**
 * A one-tap reminder suggestion read from the photo, shown under the empty reminder slot: the line
 * it came from ("From the photo: Expires 14:30") and the time Picmorrow suggests ("Remind me Dec 8,
 * 2:15 PM"). Tapping it sets that reminder.
 */
@Composable
fun PhotoDeadlineChip(
    sourceText: String,
    reminderAtMillis: Long,
    colors: NewPhotoTaskColors,
    onClick: () -> Unit,
) {
    val formatTime = rememberTimeFormatter()
    val reminderLabel = "${formatDate(reminderAtMillis, AppDateFormat.MonthDay)}, ${formatTime(reminderAtMillis)}"
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(CHIP_CORNER_RADIUS)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .testTag("photo_deadline_chip")
            .fillMaxWidth()
            .pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = shape,
        color = Coral.copy(alpha = CHIP_WASH_ALPHA),
    ) {
        Row(
            modifier = Modifier
                .border(CHIP_BORDER_WIDTH, Coral.copy(alpha = CHIP_BORDER_ALPHA), shape)
                .padding(horizontal = CHIP_HORIZONTAL_PADDING, vertical = CHIP_VERTICAL_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(SPARKLE_BUBBLE_SIZE)
                    .background(Coral, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(SPARKLE_ICON_SIZE),
                )
            }

            Spacer(modifier = Modifier.width(CHIP_TEXT_SPACING))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.photo_deadline_remind_at, reminderLabel),
                    color = colors.primaryText,
                    fontSize = REMIND_TEXT_SIZE,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(Res.string.photo_deadline_source, sourceText),
                    color = colors.secondaryText,
                    fontSize = SOURCE_TEXT_SIZE,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(name = "Photo deadline chip - Light", showBackground = true, widthDp = 393, uiMode = PreviewUiMode.NightNo)
@Preview(name = "Photo deadline chip - Dark", showBackground = true, widthDp = 393, uiMode = PreviewUiMode.NightYes)
@Composable
@Suppress("UnusedPrivateMember")
private fun PhotoDeadlineChipPreview() {
    NewPhotoTaskPreviewSurface { colors ->
        PhotoDeadlineChip(
            sourceText = "Valid until 14:30",
            reminderAtMillis = 1_765_184_400_000L,
            colors = colors,
            onClick = {},
        )
    }
}

private val CHIP_CORNER_RADIUS = 16.dp
private const val CHIP_WASH_ALPHA = 0.08f
private const val CHIP_BORDER_ALPHA = 0.35f
private val CHIP_BORDER_WIDTH = 1.dp
private val CHIP_HORIZONTAL_PADDING = 12.dp
private val CHIP_VERTICAL_PADDING = 10.dp
private val SPARKLE_BUBBLE_SIZE = 28.dp
private val SPARKLE_ICON_SIZE = 16.dp
private val CHIP_TEXT_SPACING = 10.dp
private val REMIND_TEXT_SIZE = 15.sp
private val SOURCE_TEXT_SIZE = 12.sp
