@file:Suppress("MagicNumber", "LongMethod")

package com.picmorrow.feature.taskdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.core.common.rememberTimeFormatter
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.presentation.common.components.CapturedPhotoImage
import com.picmorrow.feature.phototasks.presentation.common.components.CategoryBadge
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.app_name
import com.picmorrow.resources.task_share_card_reminder
import com.picmorrow.resources.task_share_card_tagline
import com.picmorrow.ui.theme.CoralGradient
import com.picmorrow.ui.theme.LightSecondaryText
import com.picmorrow.ui.theme.LightText
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.stringResource

/**
 * The task as a branded card: photo, category, title, parking spot and reminder on the coral
 * gradient, signed with the app name. It always uses light colours, so the shared image looks the
 * same whatever theme the sender uses. Notes stay out: they are often private.
 */
@Composable
fun TaskShareCard(
    task: PhotoTask,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(CoralGradient)
            .padding(18.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PhotoAspectRatio)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.2f)),
        ) {
            CapturedPhotoImage(photoPath = task.photoPath, modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            CategoryBadge(category = PhotoTaskCategory.of(task.category))
            Spacer(Modifier.height(10.dp))
            Text(
                text = task.title,
                color = LightText,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            task.spotLabel?.let { spot ->
                Spacer(Modifier.height(6.dp))
                Text(text = spot, color = LightSecondaryText, fontSize = 15.sp)
            }
            task.reminderAtMillis?.let { reminderAt ->
                val formatTime = rememberTimeFormatter()
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        Res.string.task_share_card_reminder,
                        formatDate(reminderAt, AppDateFormat.DayMonth),
                        formatTime(reminderAt),
                    ),
                    color = LightSecondaryText,
                    fontSize = 15.sp,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.app_name),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(Res.string.task_share_card_tagline),
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private const val PhotoAspectRatio = 1.1f

@Preview(name = "Task share card", widthDp = 360)
@Composable
@Suppress("UnusedPrivateMember")
private fun TaskShareCardPreview() {
    PicmorrowTheme(darkTheme = false) {
        TaskShareCard(
            task = PhotoTask(
                id = 1,
                photoPath = "",
                category = TaskCategory.Parking,
                title = "Car - B2, pillar C14",
                notes = "",
                reminderAtMillis = 1_757_324_800_000L,
                completedAtMillis = null,
                spotLabel = "Level 2 · C14",
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}
