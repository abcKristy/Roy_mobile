package com.example.roy.presentation.startup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.alexzhirkevich.compottie.DotLottie
import io.github.alexzhirkevich.compottie.LottieCancellationBehavior
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.startup_loading
import roy.shared.generated.resources.startup_subtitle
import roy.shared.generated.resources.startup_tagline
import roy.shared.generated.resources.startup_title

@Composable
internal fun StartupScreen(viewModel: StartupViewModel) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val eventHandler: (StartupViewEvent) -> Unit = viewModel::handleEvent
    val result = rememberLottieComposition {
        LottieCompositionSpec.DotLottie(Res.readBytes("files/animations/startup_loading.lottie"))
    }
    val composition by result
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(composition, result.isFailure, lifecycle, viewState.isBlocking) {
        if (!viewState.isBlocking) return@LaunchedEffect
        if (result.isFailure) {
            eventHandler(StartupViewEvent.OnAnimationFailed)
            return@LaunchedEffect
        }
        val loaded = composition ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                viewModel.animation.animate(
                    composition = loaded,
                    iteration = viewModel.animation.iteration,
                    iterations = 2,
                    initialProgress = viewModel.animation.progress,
                    continueFromPreviousAnimate = false,
                    cancellationBehavior = LottieCancellationBehavior.Immediately,
                )
                // Keep the final frame in composition before releasing the launch gate.
                withFrameNanos { }
                eventHandler(StartupViewEvent.OnAnimationCompleted)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                eventHandler(StartupViewEvent.OnAnimationFailed)
            }
        }
    }
    val painter = if (composition != null) rememberLottiePainter(
        composition = composition,
        progress = { viewModel.animation.progress },
    ) else null
    StartupView(
        title = stringResource(Res.string.startup_title),
        tagline = stringResource(Res.string.startup_tagline),
        subtitle = stringResource(Res.string.startup_subtitle),
        loadingDescription = stringResource(Res.string.startup_loading),
        logoPainter = painter,
    )
}
