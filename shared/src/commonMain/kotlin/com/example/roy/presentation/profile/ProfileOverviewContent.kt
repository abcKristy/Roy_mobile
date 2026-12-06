package com.example.roy.presentation.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.domain.profile.ProfileSport
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.components.feedback.LoadingMode
import com.example.roy.presentation.components.feedback.LoadingState
import com.example.roy.presentation.meetings.meetingLocalFields
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*
import kotlin.time.Clock

@Composable
internal fun ProfileOverviewContent(state: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState()).padding(spacing.comfortable),
        verticalArrangement = Arrangement.spacedBy(spacing.compact),
    ) {
        AppScreenHeader(
            title = stringResource(Res.string.tab_profile),
            modifier = Modifier.heightIn(min = dimensions.minimumTouchTarget),
            actions = {
                Box(
                    Modifier.size(dimensions.minimumTouchTarget)
                        .clickable(role = Role.Button) { eventHandler(ProfileViewEvent.OnSettingsOpened) },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(Res.drawable.profile_settings),
                        contentDescription = stringResource(Res.string.profile_settings_heading),
                        modifier = Modifier.size(dimensions.iconSize),
                        colorFilter = ColorFilter.tint(AppTheme.colors.textPrimary),
                    )
                }
            },
        )
        BasicText(
            stringResource(Res.string.profile_intro),
            style = AppTheme.typography.bodySmall.copy(fontSize = 15.sp, color = AppTheme.colors.textSecondary),
        )
        if (!state.isOnline) ProfileOverviewText(stringResource(Res.string.profile_offline), live = true)
        if (state.isCached) ProfileOverviewText(stringResource(Res.string.profile_cached))
        val user = state.user
        if (user == null && state.operation == ProfileOperation.Load) {
            LoadingState(LoadingMode.Inline, stringResource(Res.string.profile_loading))
        }
        if (state.error != null && (user == null || state.failedOperation == ProfileOperation.Load)) {
            ErrorState(stringResource(state.error.resource), state.isOnline, { eventHandler(ProfileViewEvent.OnLoad) })
        }
        if (user != null) {
            ProfileHero(user, state)
            if (state.isOverviewLoading) {
                LoadingState(LoadingMode.Inline, stringResource(Res.string.profile_overview_loading))
            }
            state.overviewError?.let {
                ErrorState(
                    stringResource(Res.string.profile_overview_error),
                    state.isOnline && !state.isOverviewLoading,
                    { eventHandler(ProfileViewEvent.OnOverviewRetry) },
                )
            }
            state.overview?.let { overview ->
                ProfileSummarySection(stringResource(Res.string.profile_favorite_sports)) {
                    if (overview.favoriteSports.isEmpty()) {
                        ProfileOverviewText(stringResource(Res.string.profile_favorite_sports_empty))
                        TertiaryButton(
                            stringResource(Res.string.profile_choose_sports),
                            { eventHandler(ProfileViewEvent.OnFavoritesEditorOpened) },
                            isEnabled = state.canEditFavorites,
                        )
                    } else ProfileSportLabels(overview.favoriteSports)
                }
                ProfileSummarySection(
                    stringResource(russianCountResource(
                        overview.meetingCount, Res.string.profile_meeting_count_one,
                        Res.string.profile_meeting_count_few, Res.string.profile_meeting_count_many,
                    ), overview.meetingCount),
                ) {
                    ProfileOverviewText(stringResource(Res.string.profile_recent_meeting_count, overview.recentMeetingCount))
                }
                val nearby = overview.nearbyGroups
                ProfileSummarySection(
                    if (nearby == null) stringResource(Res.string.profile_nearby_groups)
                    else stringResource(russianCountResource(
                        nearby.count, Res.string.profile_nearby_group_count_one,
                        Res.string.profile_nearby_group_count_few, Res.string.profile_nearby_group_count_many,
                    ), nearby.count),
                ) {
                    if (nearby != null) {
                        ProfileOverviewText(
                            if (nearby.count == 0L) stringResource(Res.string.profile_nearby_empty)
                            else nearby.sports.joinToString { it.label }.ifEmpty { stringResource(Res.string.profile_nearby_radius) },
                        )
                    } else {
                        ProfileOverviewText(stringResource(when (state.locationProblem) {
                            DeviceLocationResult.Denied, DeviceLocationResult.Restricted -> Res.string.profile_location_denied
                            DeviceLocationResult.Disabled -> Res.string.profile_location_disabled
                            DeviceLocationResult.Unavailable -> Res.string.profile_location_failed
                            else -> Res.string.profile_location_explanation
                        }), live = state.locationProblem != null)
                        if (state.isLocating) LoadingState(LoadingMode.Inline, stringResource(Res.string.profile_location_loading))
                        else TertiaryButton(
                            stringResource(Res.string.profile_location_action),
                            { eventHandler(ProfileViewEvent.OnLocationRequested) },
                            isEnabled = state.isOnline && !state.isOverviewLoading,
                        )
                    }
                }
                ProfileSummarySection(stringResource(Res.string.profile_next_meeting)) {
                    val meeting = overview.nextMeeting
                    ProfileOverviewText(if (meeting == null) stringResource(Res.string.profile_next_meeting_empty) else {
                        val (date, time) = meetingLocalFields(meeting.startsAt)
                        val today = meetingLocalFields(Clock.System.now()).first
                        stringResource(
                            Res.string.profile_meeting_details,
                            if (date == today) stringResource(Res.string.profile_today) else date,
                            time, meeting.address,
                        )
                    })
                }
            }
        }
    }
}

@Composable
private fun ProfileHero(user: AuthUser, state: ProfileViewState) {
    val spacing = AppTheme.dimensions.spacing
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = spacing.compact, vertical = spacing.extraSmall)) {
        if (maxWidth < 320.dp && LocalDensity.current.fontScale >= 1.5f) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                ProfileAvatarImage(user.displayName, state.avatar, isHero = true)
                ProfileHeroIdentity(user, Modifier.fillMaxWidth())
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileAvatarImage(user.displayName, state.avatar, isHero = true)
                ProfileHeroIdentity(user, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileHeroIdentity(user: AuthUser, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        BasicText(
            user.displayName,
            Modifier.semantics { heading() },
            style = AppTheme.typography.headingMedium.copy(
                fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = AppTheme.colors.textPrimary,
            ),
        )
        ProfileOverviewText(stringResource(
            Res.string.profile_identity_metadata, profilePhoneLabel(user.phone),
            stringResource(russianCountResource(
                user.ageYears.toLong(), Res.string.profile_age_years_one,
                Res.string.profile_age_years_few, Res.string.profile_age_years_many,
            ), user.ageYears),
        ))
    }
}

@Composable
internal fun ProfileSummarySection(title: String, content: @Composable () -> Unit) {
    val spacing = AppTheme.dimensions.spacing
    Column(
        Modifier.fillMaxWidth().padding(spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        BasicText(
            title, Modifier.semantics { heading() },
            style = AppTheme.typography.body.copy(
                lineHeight = 21.sp, fontWeight = FontWeight.Bold, color = AppTheme.colors.textPrimary,
            ),
        )
        content()
    }
}

@Composable
internal fun ProfileSportLabels(sports: List<ProfileSport>) {
    val spacing = AppTheme.dimensions.spacing
    FlowRow(
        maxItemsInEachRow = 3,
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        sports.forEach { sport ->
            BasicText(
                sport.label,
                Modifier.border(1.dp, AppTheme.colors.outline, RoundedCornerShape(AppTheme.dimensions.radii.pill))
                    .padding(horizontal = spacing.compact, vertical = spacing.small),
                style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textPrimary),
            )
        }
    }
}

@Composable
internal fun ProfileOverviewText(text: String, live: Boolean = false) {
    BasicText(
        text,
        if (live) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier,
        style = AppTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 17.sp, color = AppTheme.colors.textSecondary),
    )
}

/** The current profile copy is Russian, including when it is the device-language fallback. */
private fun russianCountResource(
    count: Long,
    one: StringResource,
    few: StringResource,
    many: StringResource,
): StringResource = when {
    count % 100 in 11L..14L -> many
    count % 10 == 1L -> one
    count % 10 in 2L..4L -> few
    else -> many
}

private fun profilePhoneLabel(phone: String): String =
    if (phone.matches(Regex("\\+7[0-9]{10}"))) {
        "+7 ${phone.substring(2, 5)} ${phone.substring(5, 8)}-${phone.substring(8, 10)}-${phone.substring(10, 12)}"
    } else phone
