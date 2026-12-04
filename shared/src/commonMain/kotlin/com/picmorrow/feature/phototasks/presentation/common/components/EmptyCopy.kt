@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskEmptyStateConfig
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskListColors
import com.picmorrow.feature.phototasks.presentation.common.model.photoTaskListColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_empty_body
import com.picmorrow.resources.active_empty_title
import com.picmorrow.resources.active_take_photo
import com.picmorrow.resources.ic_empty_camera
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun EmptyCopy(
    config: PhotoTaskEmptyStateConfig,
    colors: PhotoTaskListColors,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(config.titleRes),
            color = colors.primaryText,
            fontSize = EMPTY_TITLE_TEXT_SIZE,
            lineHeight = EMPTY_TITLE_LINE_HEIGHT,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.copy(lineBreak = LineBreak.Heading),
        )

        Spacer(modifier = Modifier.height(EMPTY_BODY_TOP_SPACING))

        Text(
            text = stringResource(config.bodyRes),
            color = colors.secondaryText,
            fontSize = EMPTY_BODY_TEXT_SIZE,
            lineHeight = EMPTY_BODY_LINE_HEIGHT,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(
    name = "Empty Copy - Light",
    showBackground = true,
    widthDp = COMPONENT_PREVIEW_WIDTH,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun EmptyCopyLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        EmptyCopyPreviewContent(darkTheme = false)
    }
}

@Preview(
    name = "Empty Copy - Dark",
    showBackground = true,
    widthDp = COMPONENT_PREVIEW_WIDTH,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun EmptyCopyDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        EmptyCopyPreviewContent(darkTheme = true)
    }
}

@Composable
private fun EmptyCopyPreviewContent(darkTheme: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.padding(COMPONENT_PREVIEW_PADDING),
    ) {
        EmptyCopy(
            config = previewEmptyStateConfig(),
            colors = photoTaskListColors(darkTheme),
        )
    }
}

fun previewEmptyStateConfig(): PhotoTaskEmptyStateConfig =
    PhotoTaskEmptyStateConfig(
        titleRes = Res.string.active_empty_title,
        bodyRes = Res.string.active_empty_body,
        actionRes = Res.string.active_take_photo,
        iconRes = Res.drawable.ic_empty_camera,
    )

private val EMPTY_BODY_TOP_SPACING = 14.dp
private val EMPTY_TITLE_TEXT_SIZE = 24.sp
private val EMPTY_TITLE_LINE_HEIGHT = 29.sp
private val EMPTY_BODY_TEXT_SIZE = 15.sp
private val EMPTY_BODY_LINE_HEIGHT = 22.5.sp
private val COMPONENT_PREVIEW_PADDING = 24.dp
private const val COMPONENT_PREVIEW_WIDTH = 411
