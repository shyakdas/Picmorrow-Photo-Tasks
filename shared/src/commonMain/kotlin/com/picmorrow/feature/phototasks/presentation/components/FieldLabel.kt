package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskColors
import com.picmorrow.resources.Res
import com.picmorrow.resources.new_photo_task_category_label
import com.picmorrow.ui.preview.PreviewUiMode
import org.jetbrains.compose.resources.stringResource

@Composable
fun FieldLabel(
    text: String,
    colors: NewPhotoTaskColors,
) {
    Text(
        text = text,
        color = colors.secondaryText,
        fontSize = LABEL_TEXT_SIZE,
        lineHeight = LABEL_LINE_HEIGHT,
        fontWeight = FontWeight.Bold,
    )
}

@Preview(
    name = "Field label - Light",
    showBackground = true,
    uiMode = PreviewUiMode.NightNo,
)
@Preview(
    name = "Field label - Dark",
    showBackground = true,
    uiMode = PreviewUiMode.NightYes,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun FieldLabelPreview() {
    NewPhotoTaskPreviewSurface { colors ->
        FieldLabel(text = stringResource(Res.string.new_photo_task_category_label), colors = colors)
    }
}

private val LABEL_TEXT_SIZE = 14.sp
private val LABEL_LINE_HEIGHT = 18.sp
