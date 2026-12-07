@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.maxTextLength
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.gradientColors
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_character_count
import com.picmorrow.resources.new_photo_task_notes_label
import com.picmorrow.resources.new_photo_task_notes_placeholder
import com.picmorrow.resources.new_photo_task_title_label
import com.picmorrow.resources.new_photo_task_title_placeholder
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.Coral
import org.jetbrains.compose.resources.stringResource

/**
 * The title and notes as one index card: a ribbon down the left edge in the chosen category's
 * gradient, a big bold title, a perforated tear line, and notes written on faint ruled lines. Each
 * field has a small ring that fills as you type. The card's edge glows in the ribbon colors while
 * you type in it.
 */
@Composable
@Suppress("LongParameterList") // Two fields' values and callbacks, plus the category and colors.
fun TaskNoteCard(
    title: String,
    onTitleChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
    category: PhotoTaskCategory?,
    colors: NewPhotoTaskColors,
    modifier: Modifier = Modifier,
) {
    val titleInteraction = remember { MutableInteractionSource() }
    val notesInteraction = remember { MutableInteractionSource() }
    val titleFocused by titleInteraction.collectIsFocusedAsState()
    val notesFocused by notesInteraction.collectIsFocusedAsState()
    val accent = category?.gradientColors ?: listOf(Coral, Coral)
    val glow by animateFloatAsState(if (titleFocused || notesFocused) 1f else 0f, PicmorrowMotion.snappy())
    val borderWidth by animateDpAsState(if (glow > 0f) FOCUSED_BORDER_WIDTH else BORDER_WIDTH, PicmorrowMotion.snappy())
    val shape = RoundedCornerShape(CARD_CORNER_RADIUS)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.inputBackground)
            .border(borderWidth, Brush.linearGradient(accent.map { lerp(colors.border, it, glow) }), shape)
            .height(IntrinsicSize.Min),
    ) {
        Box(
            modifier = Modifier
                .width(RIBBON_WIDTH)
                .fillMaxHeight()
                .background(Brush.verticalGradient(accent)),
        )
        Column(modifier = Modifier.padding(start = CARD_PADDING, end = CARD_PADDING, top = 14.dp, bottom = 16.dp)) {
            NoteField(
                label = stringResource(Res.string.new_photo_task_title_label),
                value = title,
                onValueChange = onTitleChange,
                placeholder = stringResource(Res.string.new_photo_task_title_placeholder),
                maxLength = TITLE_MAX_LENGTH,
                style = NoteFieldStyle.Title,
                colors = colors,
                interactionSource = titleInteraction,
            )
            TearLine(color = colors.border, modifier = Modifier.padding(vertical = 14.dp))
            NoteField(
                label = stringResource(Res.string.new_photo_task_notes_label),
                value = notes,
                onValueChange = onNotesChange,
                placeholder = stringResource(Res.string.new_photo_task_notes_placeholder),
                maxLength = NOTES_MAX_LENGTH,
                style = NoteFieldStyle.Notes,
                colors = colors,
                interactionSource = notesInteraction,
            )
        }
    }
}

private enum class NoteFieldStyle(val fontSize: Int, val lineHeight: Int, val bold: Boolean, val singleLine: Boolean) {
    Title(fontSize = 20, lineHeight = 26, bold = true, singleLine = true),
    Notes(fontSize = 15, lineHeight = 24, bold = false, singleLine = false),
}

@Composable
@Suppress("LongParameterList", "LongMethod")
private fun NoteField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    maxLength: Int,
    style: NoteFieldStyle,
    colors: NewPhotoTaskColors,
    interactionSource: MutableInteractionSource,
) {
    val count = value.codePointLength()
    val atLimit = count == maxLength
    val focused by interactionSource.collectIsFocusedAsState()
    val labelColor by animateColorAsState(if (focused) Coral else colors.secondaryText)
    val textStyle = TextStyle(
        color = colors.primaryText,
        fontSize = style.fontSize.sp,
        lineHeight = style.lineHeight.sp,
        fontWeight = if (style.bold) FontWeight.Bold else FontWeight.Normal,
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label.uppercase(),
            color = labelColor,
            fontSize = LABEL_TEXT_SIZE,
            lineHeight = LABEL_LINE_HEIGHT,
            fontWeight = FontWeight.Bold,
            letterSpacing = LABEL_LETTER_SPACING,
            modifier = Modifier.weight(1f),
        )
        CharacterRing(count = count, maxLength = maxLength, atLimit = atLimit, colors = colors)
    }
    Spacer(modifier = Modifier.height(6.dp))
    BasicTextField(
        value = value,
        onValueChange = { updated -> if (updated.codePointLength() <= maxLength) onValueChange(updated) },
        singleLine = style.singleLine,
        minLines = if (style.singleLine) 1 else NOTES_MIN_LINES,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(Coral),
        textStyle = textStyle,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MIN_TOUCH_HEIGHT)
            .semantics { maxTextLength = maxLength },
        decorationBox = { innerTextField ->
            Box(
                modifier = if (style.singleLine) Modifier else Modifier.ruledLines(colors.border, style.lineHeight),
                contentAlignment = if (style.singleLine) Alignment.CenterStart else Alignment.TopStart,
            ) {
                if (value.isEmpty()) {
                    Text(text = placeholder, style = textStyle.copy(color = colors.placeholderText))
                }
                innerTextField()
            }
        },
    )
}

/** A tiny ring that fills as the field fills, next to the "17 / 60" count. */
@Composable
private fun CharacterRing(count: Int, maxLength: Int, atLimit: Boolean, colors: NewPhotoTaskColors) {
    val progress by animateFloatAsState(count.toFloat() / maxLength, PicmorrowMotion.snappy())
    val ringColor = if (atLimit) colors.limitReached else Coral
    val track = colors.border
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.new_photo_task_character_count, count, maxLength),
            color = if (atLimit) colors.limitReached else colors.placeholderText,
            fontSize = COUNTER_TEXT_SIZE,
            lineHeight = COUNTER_LINE_HEIGHT,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Canvas(modifier = Modifier.size(RING_SIZE)) {
            val stroke = RING_STROKE.toPx()
            drawCircle(color = track, style = Stroke(width = stroke))
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}

/** A dashed line, like the perforation between the two halves of a ticket. */
@Composable
private fun TearLine(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
        )
    }
}

/** Faint notebook lines under each line of text. */
private fun Modifier.ruledLines(color: Color, lineHeightSp: Int): Modifier = drawBehind {
    val step = lineHeightSp.sp.toPx()
    var y = step
    while (y <= size.height) {
        drawLine(color.copy(alpha = RULE_ALPHA), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        y += step
    }
}

@Preview(name = "Task note card - Light", showBackground = true, widthDp = 393, uiMode = PreviewUiMode.NightNo)
@Preview(name = "Task note card - Dark", showBackground = true, widthDp = 393, uiMode = PreviewUiMode.NightYes)
@Composable
@Suppress("UnusedPrivateMember")
private fun TaskNoteCardPreview() {
    NewPhotoTaskPreviewSurface { colors ->
        TaskNoteCard(
            title = "Parked at Classic",
            onTitleChange = {},
            notes = "Level B2, pillar C14",
            onNotesChange = {},
            category = PhotoTaskCategory.Parking,
            colors = colors,
        )
    }
}

private const val TITLE_MAX_LENGTH = 60
private const val NOTES_MAX_LENGTH = 200
private const val NOTES_MIN_LINES = 3
private const val RULE_ALPHA = 0.6f
private val CARD_CORNER_RADIUS = 18.dp
private val CARD_PADDING = 16.dp
private val RIBBON_WIDTH = 5.dp
private val BORDER_WIDTH = 1.dp
private val FOCUSED_BORDER_WIDTH = 1.5.dp
private val MIN_TOUCH_HEIGHT = 32.dp
private val LABEL_TEXT_SIZE = 11.sp
private val LABEL_LINE_HEIGHT = 14.sp
private val LABEL_LETTER_SPACING = 1.2.sp
private val COUNTER_TEXT_SIZE = 11.sp
private val COUNTER_LINE_HEIGHT = 14.sp
private val RING_SIZE = 14.dp
private val RING_STROKE = 2.dp

/** Counts Unicode code points, so an emoji made of a surrogate pair counts as one character. */
private fun String.codePointLength(): Int {
    var count = 0
    var index = 0
    while (index < length) {
        val isSurrogatePair = this[index].isHighSurrogate() && index + 1 < length && this[index + 1].isLowSurrogate()
        index += if (isSurrogatePair) 2 else 1
        count++
    }
    return count
}
