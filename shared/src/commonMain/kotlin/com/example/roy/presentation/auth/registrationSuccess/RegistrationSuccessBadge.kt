package com.example.roy.presentation.auth.registrationSuccess

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.RoyTheme
import io.github.alexzhirkevich.compottie.DotLottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import roy.shared.generated.resources.Res

@Composable
internal fun RegistrationSuccessBadge(modifier: Modifier = Modifier) {
    val composition by rememberLottieComposition {
        LottieCompositionSpec.DotLottie(Res.readBytes("files/animations/auth_success.lottie"))
    }
    var finished by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (finished) 1f else 0f) }
    LaunchedEffect(composition) {
        if (composition != null && !finished) {
            // The supplied animation contains 72 frames at 60 fps.
            progress.animateTo(1f, tween(durationMillis = 1200, easing = LinearEasing))
            finished = true
        }
    }
    Box(
        modifier.clip(CircleShape).background(RoyTheme.colors.pin.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = rememberLottiePainter(composition, progress = { progress.value }),
            contentDescription = null,
            // The mark occupies only the center of the original 640 px canvas.
            modifier = Modifier.requiredSize(176.dp),
        )
    }
}
