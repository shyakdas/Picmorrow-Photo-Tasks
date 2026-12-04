package com.picmorrow.feature.phototasks.presentation.common.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.camera_category_buy
import com.picmorrow.resources.camera_category_collect
import com.picmorrow.resources.camera_category_parking
import com.picmorrow.resources.camera_category_remember
import com.picmorrow.resources.ic_camera_bookmark
import com.picmorrow.resources.ic_camera_car
import com.picmorrow.resources.ic_camera_package
import com.picmorrow.resources.ic_camera_shopping_bag
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * @property chipWidth minimum camera chip width; chips grow past it for larger text sizes.
 */
enum class PhotoTaskCategory(
    val taskCategory: TaskCategory,
    val labelRes: StringResource,
    val iconRes: DrawableResource,
    val chipWidth: Dp,
) {
    Parking(TaskCategory.Parking, Res.string.camera_category_parking, Res.drawable.ic_camera_car, 100.dp),
    Buy(TaskCategory.Buy, Res.string.camera_category_buy, Res.drawable.ic_camera_shopping_bag, 78.dp),
    Collect(TaskCategory.Collect, Res.string.camera_category_collect, Res.drawable.ic_camera_package, 96.dp),
    Remember(TaskCategory.Remember, Res.string.camera_category_remember, Res.drawable.ic_camera_bookmark, 124.dp),
    ;

    companion object {
        /** The label and icon for a domain [category]. */
        fun of(category: TaskCategory): PhotoTaskCategory = entries.first { it.taskCategory == category }

        /** Parses a category name from a route argument, or null when it is not a known category. */
        fun fromName(name: String?): PhotoTaskCategory? = entries.firstOrNull { it.name == name }
    }
}
