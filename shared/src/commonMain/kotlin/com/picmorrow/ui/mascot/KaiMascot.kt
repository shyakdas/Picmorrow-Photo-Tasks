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
 * Pass [progress] to drive the clip yourself (for example from a scroll position) instead of playing it.
 * The caller sets the size; the artwork is square.
 */
@Composable
fun KaiMascot(
    clip: KaiClip,
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
) {
    val composition = rememberLottieComposition(clip) {
        LottieCompositionSpec.JsonString(Res.readBytes(clip.path).decodeToString())
    }.value
    val painter = when {
        progress != null -> rememberLottiePainter(composition = composition, progress = progress)
        motionEnabled() -> rememberLottiePainter(
            composition = composition,
            iterations = if (clip.loop) Compottie.IterateForever else 1,
        )
        else -> rememberLottiePainter(composition = composition, progress = { clip.stillProgress })
    }
    Image(painter = painter, contentDescription = null, modifier = modifier)
}
