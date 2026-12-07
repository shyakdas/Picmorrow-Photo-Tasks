package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskCategoryChip
import com.picmorrow.feature.phototasks.presentation.common.model.CategoryChipColors
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.screen.NewPhotoTaskColors
import com.picmorrow.ui.preview.PreviewUiMode

@Composable
fun CategorySelector(
    selectedCategory: PhotoTaskCategory?,
    colors: NewPhotoTaskColors,
    onCategorySelected: (PhotoTaskCategory) -> Unit,
) {
    val chipColors = remember(colors) {
        CategoryChipColors(
            background = colors.inputBackground,
            border = colors.border,
            content = colors.secondaryText,
            selectedBackground = colors.selectedChipBackground,
            selectedBorder = colors.selectedChipBorder,
            selectedContent = colors.selectedChipContent,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(CATEGORY_SPACING),
    ) {
        PhotoTaskCategory.entries.forEach { category ->
            PhotoTaskCategoryChip(
                category = category,
                selected = category == selectedCategory,
                colors = chipColors,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Preview(
    name = "Category selector - Light",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightNo,
)
@Preview(
    name = "Category selector - Dark",
    showBackground = true,
    widthDp = 393,
    uiMode = PreviewUiMode.NightYes,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun CategorySelectorPreview() {
    NewPhotoTaskPreviewSurface { colors ->
        CategorySelector(
            selectedCategory = PhotoTaskCategory.Buy,
            colors = colors,
            onCategorySelected = {},
        )
    }
}

private val CATEGORY_SPACING = 10.dp
