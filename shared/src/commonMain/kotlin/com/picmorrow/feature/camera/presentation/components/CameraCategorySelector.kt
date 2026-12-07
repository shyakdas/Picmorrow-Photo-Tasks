@file:Suppress("MagicNumber")

package com.picmorrow.feature.camera.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.components.PhotoTaskCategoryChip
import com.picmorrow.feature.phototasks.presentation.common.model.CategoryChipColors
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.ui.motion.flip3dOnSelect
import com.picmorrow.ui.theme.PicmorrowTheme

@Composable
fun CameraCategorySelector(
    selectedCategory: PhotoTaskCategory?,
    onCategorySelected: (PhotoTaskCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = CATEGORY_ROW_HORIZONTAL_PADDING),
        horizontalArrangement = Arrangement.spacedBy(CATEGORY_CHIP_SPACING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhotoTaskCategory.entries.forEach { category ->
            PhotoTaskCategoryChip(
                category = category,
                selected = category == selectedCategory,
                colors = CameraChipColors,
                onClick = { onCategorySelected(category) },
                contentPadding = PaddingValues(horizontal = CHIP_HORIZONTAL_PADDING, vertical = CHIP_VERTICAL_PADDING),
                minWidth = category.chipWidth,
                minHeight = Dp.Unspecified,
                modifier = Modifier.flip3dOnSelect(category == selectedCategory),
            )
        }
    }
}

@Preview(
    name = "Camera category selector",
    showBackground = true,
    backgroundColor = 0xFF101010,
    widthDp = 423,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun CameraCategorySelectorPreview() {
    PicmorrowTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CameraBackground)
                .padding(vertical = 16.dp),
        ) {
            CameraCategorySelector(
                selectedCategory = PhotoTaskCategory.Remember,
                onCategorySelected = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val CATEGORY_ROW_HORIZONTAL_PADDING = 0.dp
private val CATEGORY_CHIP_SPACING = 8.dp

// The camera always has a dark preview behind it, so its chips use fixed colors in both themes.
private val CameraChipColors = CategoryChipColors(
    background = Color.White,
    border = Color(0xFFE8E5E1),
    content = Color(0xFF615E5B),
    selectedBackground = Color(0xFFE8FFFD),
    selectedBorder = Color(0xFF00A7A1),
    selectedContent = Color(0xFF087A77),
)
private val CHIP_HORIZONTAL_PADDING = 12.dp
private val CHIP_VERTICAL_PADDING = 10.dp
