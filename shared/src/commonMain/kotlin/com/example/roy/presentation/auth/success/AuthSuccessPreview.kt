package com.example.roy.presentation.auth.success

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.AppTheme
import io.github.alexzhirkevich.compottie.DotLottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_success_empty_body
import roy.shared.generated.resources.auth_success_empty_title
import roy.shared.generated.resources.auth_success_loading
import roy.shared.generated.resources.auth_success_map
import roy.shared.generated.resources.auth_success_nearby_count
import roy.shared.generated.resources.auth_success_nearest
import roy.shared.generated.resources.auth_success_retry
import roy.shared.generated.resources.auth_success_status
import roy.shared.generated.resources.auth_success_unavailable_body
import roy.shared.generated.resources.auth_success_unavailable_title
import roy.shared.generated.resources.auth_success_welcome_name

@Preview(name = "Success light")
@Composable
internal fun AuthSuccessLightPreview() = AppTheme(darkTheme = false) { SuccessPreviewContent() }

@Preview(name = "Success dark")
@Composable
internal fun AuthSuccessDarkPreview() = AppTheme(darkTheme = true) { SuccessPreviewContent() }

@Preview(name = "Success small with large text", widthDp = 320, heightDp = 480, fontScale = 2f)
@Composable
internal fun AuthSuccessLargeTextPreview() = AppTheme(darkTheme = false) { SuccessPreviewContent() }

@Preview(name = "Success loading")
@Composable
internal fun AuthSuccessLoadingPreview() = AppTheme(darkTheme = false) { SuccessPreviewContent(isLoading = true) }

@Preview(name = "Success error")
@Composable
internal fun AuthSuccessErrorPreview() = AppTheme(darkTheme = false) { SuccessPreviewContent(hasError = true) }

@Preview(name = "Success empty")
@Composable
internal fun AuthSuccessEmptyPreview() = AppTheme(darkTheme = false) { SuccessPreviewContent(isEmpty = true) }

@Composable
private fun SuccessPreviewContent(isLoading: Boolean = false, hasError: Boolean = false, isEmpty: Boolean = false) {
    val composition by rememberLottieComposition {
        LottieCompositionSpec.DotLottie(Res.readBytes("files/animations/auth_success.lottie"))
    }
    // Fixtures stay in tooling previews; production labels come from the real nearby feed.
    val nearby = listOf(
        AuthSuccessMeetingUi("Волейбол", "Сегодня, 19:00"),
        AuthSuccessMeetingUi("Пробежка", "Завтра, 07:30"),
        AuthSuccessMeetingUi("Баскетбол", "Завтра, 20:15"),
        AuthSuccessMeetingUi("Футбол 8×8", "1 дек., 10:00"),
    )
    AuthSuccessView(
        viewState = AuthSuccessViewState(displayName = "Анна", hasAnimationFinished = true),
        title = stringResource(Res.string.auth_success_welcome_name, "Анна"),
        status = stringResource(Res.string.auth_success_status),
        nearestTitle = stringResource(Res.string.auth_success_nearest),
        nearbyTitle = pluralStringResource(Res.plurals.auth_success_nearby_count, nearby.size, nearby.size),
        loadingLabel = stringResource(Res.string.auth_success_loading),
        emptyTitle = stringResource(Res.string.auth_success_empty_title),
        emptyBody = stringResource(Res.string.auth_success_empty_body),
        retryLabel = stringResource(Res.string.auth_success_retry),
        unavailableTitle = stringResource(Res.string.auth_success_unavailable_title),
        unavailableBody = stringResource(Res.string.auth_success_unavailable_body),
        actionLabel = stringResource(Res.string.auth_success_map),
        animationPainter = if (composition != null) rememberLottiePainter(composition, progress = { 1f }) else null,
        eventHandler = {},
        nearestMeeting = if (isEmpty) null else AuthSuccessMeetingUi("Футбол 5×5", "Сегодня, 18:30", "8 участников · 420 м"),
        nearbyMeetings = if (isEmpty) emptyList() else nearby,
        isLoadingMeetings = isLoading,
        hasMeetingsError = hasError,
    )
}
