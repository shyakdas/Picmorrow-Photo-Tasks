package com.picmorrow.ui.mascot

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.picmorrow.resources.Res
import com.picmorrow.ui.motion.motionEnabled
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter

/**
 * Kai, the Picmorrow photographer, playing one [clip]. With Reduce Motion on he holds a still pose.
 * The caller sets the size; the artwork is square.
 */
@Composable
fun KaiMascot(
    clip: KaiClip,
    modifier: Modifier = Modifier,
) {
    val composition = rememberLottieComposition(clip) {
        LottieCompositionSpec.JsonString(Res.readBytes(clip.path).decodeToString())
    }.value
    val painter = if (motionEnabled()) {
        rememberLottiePainter(
            composition = composition,
            iterations = if (clip.loop) Compottie.IterateForever else 1,
        )
    } else {
        rememberLottiePainter(composition = composition, progress = { clip.stillProgress })
    }
    Image(painter = painter, contentDescription = null, modifier = modifier)
}
