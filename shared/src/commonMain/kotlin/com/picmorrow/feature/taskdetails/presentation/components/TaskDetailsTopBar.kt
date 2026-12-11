@file:Suppress("MagicNumber")

package com.picmorrow.feature.taskdetails.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.resources.Res
import com.picmorrow.resources.ic_arrow_back
import com.picmorrow.resources.task_details_back
import com.picmorrow.resources.task_details_delete
import com.picmorrow.resources.task_details_share
import com.picmorrow.resources.task_details_title
import com.picmorrow.ui.accessibility.a11yHeading
import com.picmorrow.ui.preview.PreviewUiMode
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
@Suppress("LongParameterList")
fun TaskDetailsTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDeleteAction: Boolean = false,
    deleteActionEnabled: Boolean = true,
    onDeleteClick: () -> Unit = {},
    onShareClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(painterResource(Res.drawable.ic_arrow_back), stringResource(Res.string.task_details_back))
        }
        Text(
            stringResource(Res.string.task_details_title),
            modifier = Modifier.a11yHeading(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onShareClick != null) {
                IconButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(Res.string.task_details_share),
                    )
                }
            }
            if (showDeleteAction) {
                IconButton(onClick = onDeleteClick, enabled = deleteActionEnabled) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(Res.string.task_details_delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            } else if (onShareClick == null) {
                Spacer(Modifier.size(48.dp))
            }
        }
    }
}

@Preview(name = "Task details top bar - Light", widthDp = 393, uiMode = PreviewUiMode.NightNo)
@Preview(name = "Task details top bar - Dark", widthDp = 393, uiMode = PreviewUiMode.NightYes)
@Composable
@Suppress("UnusedPrivateMember")
private fun TaskDetailsTopBarPreview() {
    val darkTheme = androidx.compose.foundation.isSystemInDarkTheme()
    PicmorrowTheme(darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TaskDetailsTopBar(onBackClick = {}, showDeleteAction = true)
        }
    }
}
