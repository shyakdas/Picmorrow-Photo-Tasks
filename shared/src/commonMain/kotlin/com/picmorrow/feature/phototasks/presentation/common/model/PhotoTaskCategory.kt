package com.picmorrow.feature.phototasks.presentation.common.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
    val labelRes: StringResource,
    val iconRes: DrawableResource,
    val chipWidth: Dp,
) {
    Parking(Res.string.camera_category_parking, Res.drawable.ic_camera_car, 100.dp),
    Buy(Res.string.camera_category_buy, Res.drawable.ic_camera_shopping_bag, 78.dp),
    Collect(Res.string.camera_category_collect, Res.drawable.ic_camera_package, 96.dp),
    Remember(Res.string.camera_category_remember, Res.drawable.ic_camera_bookmark, 124.dp),
}
