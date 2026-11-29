package com.example.roy.presentation.auth.success

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roy.domain.meetings.NearbyMeetingRepository
import kotlin.time.Clock
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.pluralStringResource
import com.example.roy.domain.auth.SessionCoordinator
import com.example.roy.presentation.core.CollectMviActions
import io.github.alexzhirkevich.compottie.DotLottie
import io.github.alexzhirkevich.compottie.LottieCancellationBehavior
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_success_nearby_count
import roy.shared.generated.resources.auth_success_nearest
import roy.shared.generated.resources.auth_success_loading
import roy.shared.generated.resources.auth_success_empty_title
import roy.shared.generated.resources.auth_success_empty_body
import roy.shared.generated.resources.auth_success_retry
import roy.shared.generated.resources.auth_success_source_map
import roy.shared.generated.resources.auth_success_source_location
import roy.shared.generated.resources.auth_success_more
import roy.shared.generated.resources.auth_success_meeting_details
import roy.shared.generated.resources.meetings_vote_count
import roy.shared.generated.resources.auth_success_continue
import roy.shared.generated.resources.auth_success_map
import roy.shared.generated.resources.auth_success_today
import roy.shared.generated.resources.auth_success_tomorrow
import roy.shared.generated.resources.auth_success_status
import roy.shared.generated.resources.auth_success_unavailable_body
import roy.shared.generated.resources.auth_success_unavailable_title
import roy.shared.generated.resources.auth_success_welcome
import roy.shared.generated.resources.auth_success_welcome_name

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun AuthSuccessScreen(
    session: SessionCoordinator,
    scopeId: Long,
    nearbyMeetings: NearbyMeetingRepository,
    meetingContext: () -> AuthSuccessMeetingContext,
    onContinue: () -> Unit,
    isReturningToAction: Boolean = false,
) {
    val model = viewModel(key = "auth-success/$scopeId") {
        val context = meetingContext()
        AuthSuccessViewModel(session, scopeId, nearbyMeetings, context.center, context.isUsingMapCenter)
    }
    val state by model.viewState.collectAsStateWithLifecycle()
    val resolveContext by rememberUpdatedState(meetingContext)
    val eventHandler: (AuthSuccessViewEvent) -> Unit = remember(model) {
        { event ->
            if (event == AuthSuccessViewEvent.OnRetry) {
                model.handleEvent(AuthSuccessViewEvent.OnContextChanged(resolveContext()))
            }
            model.handleEvent(event)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        model.handleEvent(AuthSuccessViewEvent.OnContextChanged(resolveContext()))
        model.handleEvent(AuthSuccessViewEvent.OnRetry)
    }
    BackHandler { eventHandler(AuthSuccessViewEvent.OnContinue) }
    CollectMviActions(model.viewAction) { action ->
        when (action) {
            AuthSuccessViewAction.Continue -> onContinue()
        }
    }
    val result = rememberLottieComposition {
        LottieCompositionSpec.DotLottie(Res.readBytes("files/animations/auth_success.lottie"))
    }
    val composition by result
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(composition, result.isFailure, lifecycle, state.hasAnimationFinished) {
        if (state.hasAnimationFinished) return@LaunchedEffect
        if (result.isFailure) {
            eventHandler(AuthSuccessViewEvent.OnAnimationFinished)
            return@LaunchedEffect
        }
        val loaded = composition ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            try {
                model.animation.animate(
                    composition = loaded,
                    iteration = model.animation.iteration,
                    iterations = 1,
                    initialProgress = model.animation.progress,
                    continueFromPreviousAnimate = false,
                    cancellationBehavior = LottieCancellationBehavior.Immediately,
                )
                eventHandler(AuthSuccessViewEvent.OnAnimationFinished)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                eventHandler(AuthSuccessViewEvent.OnAnimationFinished)
            }
        }
    }
    val painter = if (composition != null) rememberLottiePainter(
        composition = composition,
        progress = { model.animation.progress },
    ) else null
    val now = Clock.System.now()
    val todayLabel = stringResource(Res.string.auth_success_today)
    val tomorrowLabel = stringResource(Res.string.auth_success_tomorrow)
    val rows = state.meetings.map { meeting ->
        AuthSuccessMeetingUi(
            title = meeting.topicLabel,
            time = formatAgendaTime(meeting.startsAt, now, todayLabel, tomorrowLabel),
            details = stringResource(Res.string.auth_success_meeting_details,
                meeting.distanceMeters.roundToInt().toString(),
                stringResource(Res.string.meetings_vote_count, meeting.goingCount)),
        )
    }
    AuthSuccessView(
        viewState = state,
        title = state.displayName?.let { stringResource(Res.string.auth_success_welcome_name, it) }
            ?: stringResource(Res.string.auth_success_welcome),
        status = stringResource(Res.string.auth_success_status),
        nearestTitle = stringResource(Res.string.auth_success_nearest),
        nearbyTitle = pluralStringResource(Res.plurals.auth_success_nearby_count, rows.drop(1).size, rows.drop(1).size),
        loadingLabel = stringResource(Res.string.auth_success_loading),
        emptyTitle = stringResource(Res.string.auth_success_empty_title),
        emptyBody = stringResource(Res.string.auth_success_empty_body),
        retryLabel = stringResource(Res.string.auth_success_retry),
        nearestMeeting = rows.firstOrNull(),
        nearbyMeetings = rows.drop(1),
        isLoadingMeetings = state.isLoadingMeetings,
        hasMeetingsError = state.hasMeetingsError,
        sourceNote = state.meetingContext?.let { stringResource(if (it.isUsingMapCenter) Res.string.auth_success_source_map else Res.string.auth_success_source_location) },
        moreMeetingsNote = stringResource(Res.string.auth_success_more).takeIf { state.hasMoreMeetings },
        unavailableTitle = stringResource(Res.string.auth_success_unavailable_title),
        unavailableBody = stringResource(Res.string.auth_success_unavailable_body),
        actionLabel = stringResource(if (isReturningToAction) Res.string.auth_success_continue else Res.string.auth_success_map),
        animationPainter = painter,
        eventHandler = eventHandler,
    )
}
