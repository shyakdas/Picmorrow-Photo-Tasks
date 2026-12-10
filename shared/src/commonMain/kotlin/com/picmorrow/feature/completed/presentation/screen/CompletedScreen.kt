@file:Suppress("MagicNumber", "LongMethod")

package com.picmorrow.feature.completed.presentation.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskList
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.feature.phototasks.presentation.common.model.TaskListLayout
import com.picmorrow.feature.phototasks.presentation.common.model.completedSectionTime
import com.picmorrow.feature.phototasks.presentation.common.model.gradientColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.completed_empty_body
import com.picmorrow.resources.completed_empty_storage_note
import com.picmorrow.resources.completed_empty_title
import com.picmorrow.ui.accessibility.a11yHeading
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.CoralGradient
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
@Suppress("LongParameterList")
fun CompletedScreen(
    tasks: List<PhotoTask>,
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    onTaskClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    layout: TaskListLayout = TaskListLayout.Cards,
    topPadding: Dp = 8.dp,
) {
    if (tasks.isNotEmpty()) {
        PhotoTaskList(
            tasks = tasks,
            colors = colors,
            darkTheme = darkTheme,
            onCompleteClick = null,
            onTaskClick = onTaskClick,
            sectionTimeOf = { it.completedSectionTime() },
            modifier = modifier,
            layout = layout,
            topPadding = topPadding,
            bottomPadding = 16.dp,
        )
    } else {
        CompletedEmptyState(
            colors = colors,
            darkTheme = darkTheme,
            modifier = modifier.fillMaxSize().padding(top = topPadding),
        )
    }
}

@Composable
private fun CompletedEmptyState(
    colors: PhotoTaskListColors,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-40).dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DoneShelf(outline = colors.secondaryText, darkTheme = darkTheme)
            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(Res.string.completed_empty_title),
                modifier = Modifier.a11yHeading(),
                color = colors.primaryText,
                fontSize = 24.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(Res.string.completed_empty_body),
                color = colors.secondaryText,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(40.dp))
            StorageNote(colors = colors, darkTheme = darkTheme)
        }
    }
}

/**
 * Three empty photo frames fanned out like a shelf waiting to be filled, with a glowing coral tick
 * floating in front and little sparks in the category colors orbiting it.
 */
@Composable
private fun DoneShelf(outline: Color, darkTheme: Boolean) {
    val animate = motionEnabled()
    val transition = rememberInfiniteTransition(label = "doneShelf")
    val orbit by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(ORBIT_MILLIS, easing = LinearEasing)),
        label = "doneShelfOrbit",
    )
    val float by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(FLOAT_MILLIS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "doneShelfFloat",
    )
    val frameFill = if (darkTheme) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f)
    Box(modifier = Modifier.size(SHELF_SIZE), contentAlignment = Alignment.Center) {
        listOf(-16f to (-44).dp, 16f to 44.dp, 0f to 0.dp).forEach { (angle, shift) ->
            Box(
                modifier = Modifier
                    .offset(x = shift, y = if (angle == 0f) (-6).dp else 6.dp)
                    .graphicsLayer { rotationZ = angle }
                    .size(width = 74.dp, height = 92.dp)
                    .background(frameFill, RoundedCornerShape(10.dp))
                    .dashedOutline(outline.copy(alpha = 0.4f)),
            )
        }
        Canvas(modifier = Modifier.size(SHELF_SIZE)) {
            val radius = size.minDimension / 2 - SPARK_RADIUS.toPx() * 2
            SparkColors.forEachIndexed { index, color ->
                val degrees = (if (animate) orbit else 0f) + index * (360f / SparkColors.size)
                val radians = degrees * PI.toFloat() / 180f
                drawCircle(
                    color = color,
                    radius = SPARK_RADIUS.toPx() * (1f + 0.3f * (index % 2)),
                    center = center + Offset(cos(radians) * radius, sin(radians) * radius * 0.55f),
                )
            }
        }
        Box(
            modifier = Modifier
                .graphicsLayer { if (animate) translationY = float * FLOAT_DISTANCE.toPx() }
                .size(TICK_SIZE)
                .shadow(14.dp, CircleShape, ambientColor = Coral, spotColor = Coral)
                .background(CoralGradient, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(38.dp),
                tint = Color.White,
            )
        }
    }
}

/** The storage reminder as a soft pill instead of a loose line of text. */
@Composable
private fun StorageNote(colors: PhotoTaskListColors, darkTheme: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (darkTheme) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Coral,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.completed_empty_storage_note),
                color = colors.secondaryText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

private fun Modifier.dashedOutline(color: Color): Modifier = drawBehind {
    val stroke = 1.5.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(10.dp.toPx()),
        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
    )
}

private val SparkColors = listOf(
    PhotoTaskCategory.Parking,
    PhotoTaskCategory.Buy,
    PhotoTaskCategory.Collect,
    PhotoTaskCategory.Remember,
).map { it.gradientColors.first() }
private val SHELF_SIZE = 190.dp
private val TICK_SIZE = 76.dp
private val SPARK_RADIUS = 4.dp
private val FLOAT_DISTANCE = 5.dp
private const val ORBIT_MILLIS = 9_000
private const val FLOAT_MILLIS = 1_800
