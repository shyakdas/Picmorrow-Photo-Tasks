@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.picmorrow.resources.ic_alarm_clock
import com.picmorrow.resources.new_photo_task_set_reminder
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.wiggleOnSelect
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.Coral
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The reminder as a ticket. With no reminder it is an open, dashed slot with a "+" that invites a tap.
 * Once a time is picked the slot fills with a warm coral wash, the time is shown big, and the alarm
 * clock gives a little ring.
 */
@Composable
fun ReminderRow(
    colors: NewPhotoTaskColors,
    reminderAtMillis: Long?,
    onClick: () -> Unit,
) {
    val formatTime = rememberTimeFormatter()
    val isSet = reminderAtMillis != null
    val reminderLabel = reminderAtMillis?.let {
        val day = formatDate(it, AppDateFormat.MonthDay)
        "$day, ${formatTime(it)}"
    } ?: stringResource(Res.string.new_photo_task_set_reminder)
    val outline by animateColorAsState(if (isSet) Coral else colors.border)
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(REMINDER_CORNER_RADIUS)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .testTag("reminder_row")
            .pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = shape,
        color = colors.inputBackground,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = REMINDER_HEIGHT)
                .background(if (isSet) SetWash else EmptyWash)
                .ticketOutline(outline, dashed = !isSet)
                .padding(horizontal = REMINDER_HORIZONTAL_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AlarmBubble(ringing = isSet)

            Spacer(modifier = Modifier.width(REMINDER_TEXT_SPACING))

            AnimatedContent(
                targetState = reminderLabel,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "reminderLabel",
            ) { label ->
                Text(
                    text = label,
                    color = if (isSet) colors.primaryText else colors.secondaryText,
                    fontSize = if (isSet) SET_TEXT_SIZE else REMINDER_TEXT_SIZE,
                    lineHeight = REMINDER_LINE_HEIGHT,
                    fontWeight = if (isSet) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            TrailingBadge(isSet = isSet, colors = colors)
        }
    }
}

/** The alarm clock in a soft coral circle; it rings once when a reminder is set. */
@Composable
private fun AlarmBubble(ringing: Boolean) {
    Box(
        modifier = Modifier
            .size(BUBBLE_SIZE)
            .background(Coral.copy(alpha = BUBBLE_ALPHA), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_alarm_clock),
            contentDescription = null,
            modifier = Modifier
                .size(REMINDER_ICON_SIZE)
                .wiggleOnSelect(ringing),
            tint = Color.Unspecified,
        )
    }
}

/** A coral "+" coin while the slot is empty, and a quiet chevron to change it once set. */
@Composable
private fun TrailingBadge(isSet: Boolean, colors: NewPhotoTaskColors) {
    if (isSet) {
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.secondaryText,
            modifier = Modifier.size(TRAILING_ICON_SIZE),
        )
    } else {
        Box(
            modifier = Modifier
                .size(PLUS_COIN_SIZE)
                .background(Coral, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(PLUS_ICON_SIZE),
            )
        }
    }
}

/** A dashed outline for an empty slot, and a solid one once it is filled. */
private fun Modifier.ticketOutline(color: Color, dashed: Boolean): Modifier = drawBehind {
    val stroke = OUTLINE_WIDTH.toPx()
    val inset = stroke / 2
    drawRoundRect(
        color = color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(REMINDER_CORNER_RADIUS.toPx() - inset),
        style = Stroke(
            width = stroke,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())) else null,
        ),
    )
}

@Preview(name = "Reminder row - Light", showBackground = true, widthDp = 393, uiMode = PreviewUiMode.NightNo)
@Preview(name = "Reminder row - Dark", showBackground = true, widthDp = 393, uiMode = PreviewUiMode.NightYes)
@Composable
@Suppress("UnusedPrivateMember")
private fun ReminderRowPreview() {
    NewPhotoTaskPreviewSurface { colors ->
        ReminderRow(colors = colors, reminderAtMillis = null, onClick = {})
    }
}

private val EmptyWash = SolidColor(Color.Transparent)
private val SetWash = Brush.horizontalGradient(listOf(Coral.copy(alpha = 0.22f), Coral.copy(alpha = 0.04f)))
private val REMINDER_HEIGHT = 64.dp
private val REMINDER_CORNER_RADIUS = 18.dp
private val OUTLINE_WIDTH = 1.5.dp
private val REMINDER_HORIZONTAL_PADDING = 12.dp
private val BUBBLE_SIZE = 40.dp
private const val BUBBLE_ALPHA = 0.16f
private val REMINDER_ICON_SIZE = 22.dp
private val REMINDER_TEXT_SPACING = 12.dp
private val REMINDER_TEXT_SIZE = 16.sp
private val SET_TEXT_SIZE = 17.sp
private val REMINDER_LINE_HEIGHT = 22.sp
private val TRAILING_ICON_SIZE = 26.dp
private val PLUS_COIN_SIZE = 28.dp
private val PLUS_ICON_SIZE = 18.dp
