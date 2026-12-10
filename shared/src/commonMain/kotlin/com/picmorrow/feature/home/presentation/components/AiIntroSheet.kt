@file:Suppress("MagicNumber")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.resources.Res
import com.picmorrow.resources.ai_intro_deadline
import com.picmorrow.resources.ai_intro_fill
import com.picmorrow.resources.ai_intro_got_it
import com.picmorrow.resources.ai_intro_parking
import com.picmorrow.resources.ai_intro_privacy
import com.picmorrow.resources.ai_intro_subtitle
import com.picmorrow.resources.ai_intro_title
import com.picmorrow.ui.accessibility.a11yHeading
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The "AI is on" sheet: shown once after the update, and again from the AI badge. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiIntroSheet(
    accent: Color,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        AiIntroSheetContent(accent = accent, onGotIt = onDismiss)
    }
}

/** What on-device AI does for a photo, the privacy promise, and a button to close. */
@Composable
fun AiIntroSheetContent(
    accent: Color,
    onGotIt: () -> Unit,
) {
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .testTag(AiIntroSheetTestTag)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(accent.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(Res.string.ai_intro_title),
            modifier = Modifier.a11yHeading(),
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.ai_intro_subtitle),
            fontSize = 15.sp,
            lineHeight = 21.sp,
            color = secondaryText,
        )
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AiIntroFeatures.forEach { (icon, text) -> AiIntroRow(icon = icon, textRes = text, accent = accent) }
        }
        Spacer(Modifier.height(18.dp))
        PrivacyNote(accent = accent, textColor = secondaryText)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onGotIt,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
        ) {
            Text(text = stringResource(Res.string.ai_intro_got_it), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AiIntroRow(icon: ImageVector, textRes: StringResource, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = stringResource(textRes),
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PrivacyNote(accent: Color, textColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(accent.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Lock, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(Res.string.ai_intro_privacy),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = textColor,
        )
    }
}

private val AiIntroFeatures = listOf(
    Icons.Rounded.TextFields to Res.string.ai_intro_fill,
    Icons.Rounded.Event to Res.string.ai_intro_deadline,
    Icons.Rounded.LocalParking to Res.string.ai_intro_parking,
)

internal const val AiIntroSheetTestTag = "ai_intro_sheet"
