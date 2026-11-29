package com.example.roy.presentation.components.feedback

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.DotLottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import roy.shared.generated.resources.Res

@Composable
internal fun FeedbackAnimation(isError: Boolean, isCompact: Boolean = false) {
    val errorScale = if (isCompact) 96f / 204f else 1f
    val composition by rememberLottieComposition(isError) {
        LottieCompositionSpec.DotLottie(
            Res.readBytes(if (isError) "files/animations/content_error.lottie" else "files/animations/content_loading.lottie"),
        )
    }
    // The error export has a 472 x 612 canvas around a much smaller mark.
    // Scale canvas and slot together; contain flying fragments within the illustration slot.
    Box(
        modifier = Modifier.size(if (isError) 204.dp * errorScale else 180.dp).clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = rememberLottiePainter(composition, iterations = Compottie.IterateForever),
            contentDescription = null,
            modifier = if (isError) Modifier.requiredSize(472.dp * errorScale, 612.dp * errorScale) else Modifier.size(180.dp),
        )
    }
}
