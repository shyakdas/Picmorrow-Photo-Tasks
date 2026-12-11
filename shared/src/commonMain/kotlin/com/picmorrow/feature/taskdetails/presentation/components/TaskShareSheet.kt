@file:Suppress("MagicNumber", "LongMethod")

package com.picmorrow.feature.taskdetails.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.resources.Res
import com.picmorrow.resources.task_share_button
import com.picmorrow.resources.task_share_preparing
import com.picmorrow.resources.task_share_sheet_title
import com.picmorrow.ui.accessibility.a11yHeading
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Shows the [TaskShareCard] the user is about to send, with a Share button. The card is drawn into a
 * graphics layer as it is shown, so the shared image is exactly the preview, rendered at the screen's
 * density. [onShare] gets that image.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskShareSheet(
    task: PhotoTask,
    darkTheme: Boolean,
    onDismiss: () -> Unit,
    onShare: suspend (ImageBitmap) -> Unit,
) {
    val cardLayer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    var isPreparing by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (darkTheme) DarkShareSheetBackground else LightShareSheetBackground,
        scrimColor = Color.Black.copy(alpha = 0.36f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 18.dp, bottom = 16.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.task_share_sheet_title),
                modifier = Modifier.fillMaxWidth().a11yHeading(),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            TaskShareCard(
                task = task,
                modifier = Modifier
                    .widthIn(max = ShareCardMaxWidth)
                    .fillMaxWidth()
                    .drawWithContent {
                        cardLayer.record { this@drawWithContent.drawContent() }
                        drawLayer(cardLayer)
                    },
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    isPreparing = true
                    scope.launch {
                        try {
                            onShare(cardLayer.toImageBitmap())
                        } finally {
                            isPreparing = false
                        }
                    }
                },
                enabled = !isPreparing,
                modifier = Modifier
                    .widthIn(max = ShareCardMaxWidth)
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Icon(imageVector = Icons.Outlined.Share, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = if (isPreparing) {
                        stringResource(Res.string.task_share_preparing)
                    } else {
                        stringResource(Res.string.task_share_button)
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

private val ShareCardMaxWidth = 420.dp
private val LightShareSheetBackground = Color(0xFFFAF9F7)
private val DarkShareSheetBackground = Color(0xFF1F1F1F)
