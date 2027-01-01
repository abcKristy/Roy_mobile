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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.domain.profile.ProfileSport
import com.example.roy.presentation.auth.components.PhoneNumberVisualTransformation
import com.example.roy.presentation.components.AppActionButton
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.meetings.meetingLocalFields
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_age_years_few
import roy.shared.generated.resources.profile_age_years_many
import roy.shared.generated.resources.profile_age_years_one
import roy.shared.generated.resources.profile_cached
import roy.shared.generated.resources.profile_choose_sports
import roy.shared.generated.resources.profile_favorite_sports
import roy.shared.generated.resources.profile_favorite_sports_empty
import roy.shared.generated.resources.profile_intro
import roy.shared.generated.resources.profile_location_action
import roy.shared.generated.resources.profile_location_denied
import roy.shared.generated.resources.profile_location_disabled
import roy.shared.generated.resources.profile_location_explanation
import roy.shared.generated.resources.profile_location_failed
import roy.shared.generated.resources.profile_meeting_count_few
import roy.shared.generated.resources.profile_meeting_count_many
import roy.shared.generated.resources.profile_meeting_count_one
import roy.shared.generated.resources.profile_meeting_details
import roy.shared.generated.resources.profile_nearby_empty
import roy.shared.generated.resources.profile_nearby_group_count_few
import roy.shared.generated.resources.profile_nearby_group_count_many
import roy.shared.generated.resources.profile_nearby_group_count_one
import roy.shared.generated.resources.profile_nearby_groups
import roy.shared.generated.resources.profile_nearby_radius
import roy.shared.generated.resources.profile_next_meeting
import roy.shared.generated.resources.profile_next_meeting_empty
import roy.shared.generated.resources.profile_offline
import roy.shared.generated.resources.profile_overview_error
import roy.shared.generated.resources.profile_recent_meeting_count
import roy.shared.generated.resources.profile_settings
import roy.shared.generated.resources.profile_settings_heading
import roy.shared.generated.resources.profile_today
import roy.shared.generated.resources.tab_profile
import kotlin.time.Clock

@Composable
internal fun ProfileOverviewContent(
    state: ProfileViewState,
    eventHandler: (ProfileViewEvent) -> Unit,
    unreadNotificationCount: Long? = null,
) {
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    Column(
        Modifier.fillMaxSize().background(AppTheme.colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.comfortable)
            .padding(top = spacing.medium, bottom = spacing.comfortable),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        AppScreenHeader(
            title = stringResource(Res.string.tab_profile),
            actions = {
                ProfileNotificationButton(unreadNotificationCount, eventHandler)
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
            style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary),
        )
        if (!state.isOnline) ProfileOverviewText(stringResource(Res.string.profile_offline), live = true)
        if (state.isCached) ProfileOverviewText(stringResource(Res.string.profile_cached))
        val user = state.user
        if (state.error != null && (user == null || state.failedOperation == ProfileOperation.Load)) {
            ErrorState(stringResource(state.error.resource), state.isOnline, { eventHandler(ProfileViewEvent.OnLoad) })
        }
        if (user != null) {
            ProfileHero(user, state)
            state.overviewError?.let {
                ErrorState(
                    stringResource(Res.string.profile_overview_error),
                    state.isOnline && !state.isOverviewLoading,
                    { eventHandler(ProfileViewEvent.OnOverviewRetry) },
                )
            }
            state.overview?.let { overview ->
                val nextMeetingContent: @Composable () -> Unit = {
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
                val statisticsContent: @Composable () -> Unit = {
                    ProfileSummarySection(
                        stringResource(russianCountResource(
                            overview.meetingCount, Res.string.profile_meeting_count_one,
                            Res.string.profile_meeting_count_few, Res.string.profile_meeting_count_many,
                        ), overview.meetingCount),
                    ) {
                        ProfileOverviewText(stringResource(Res.string.profile_recent_meeting_count, overview.recentMeetingCount))
                    }
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // Each card must retain readable line lengths as the effective text size grows.
                    if (maxWidth >= 360.dp * LocalDensity.current.fontScale) {
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                            Box(Modifier.weight(2f)) { nextMeetingContent() }
                            Box(Modifier.weight(1f)) { statisticsContent() }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                            nextMeetingContent()
                            statisticsContent()
                        }
                    }
                }
                ProfileSummarySection(stringResource(Res.string.profile_favorite_sports)) {
                    if (overview.favoriteSports.isEmpty()) {
                        ProfileOverviewText(stringResource(Res.string.profile_favorite_sports_empty))
                        val sportsActionColor = if (AppTheme.isDark) AppTheme.colors.primaryHover
                            else AppTheme.colors.primaryActionBackground
                        AppActionButton(
                            text = stringResource(Res.string.profile_choose_sports),
                            onClick = { eventHandler(ProfileViewEvent.OnFavoritesEditorOpened) },
                            modifier = Modifier.fillMaxWidth(),
                            isEnabled = state.canEditFavorites,
                            isSubmitting = false,
                            background = if (AppTheme.isDark) null else SolidColor(AppTheme.colors.surfaceElevated),
                            textColor = if (state.canEditFavorites) sportsActionColor
                                else AppTheme.colors.textSecondary,
                            outlineColor = if (state.canEditFavorites) sportsActionColor
                                else AppTheme.colors.outline,
                        )
                    } else ProfileSportLabels(overview.favoriteSports)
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
                        PrimaryButton(
                            stringResource(Res.string.profile_location_action),
                            { eventHandler(ProfileViewEvent.OnLocationRequested) },
                            modifier = Modifier.fillMaxWidth(),
                            isEnabled = state.isOnline && !state.isOverviewLoading && !state.isLocating,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHero(user: AuthUser, state: ProfileViewState) {
    val spacing = AppTheme.dimensions.spacing
    BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = spacing.small)) {
        if (maxWidth < 280.dp || LocalDensity.current.fontScale >= 1.5f) {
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
            style = AppTheme.typography.headingLarge.copy(color = AppTheme.colors.textPrimary),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
            verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.extraSmall),
        ) {
            ProfileOverviewText(PhoneNumberVisualTransformation.filter(AnnotatedString(user.phone)).text.text)
            ProfileOverviewText(stringResource(russianCountResource(
                user.ageYears.toLong(), Res.string.profile_age_years_one,
                Res.string.profile_age_years_few, Res.string.profile_age_years_many,
            ), user.ageYears))
        }
    }
}

@Composable
internal fun ProfileSummarySection(title: String, content: @Composable () -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth(), containerColor = AppTheme.colors.surface) {
        BasicText(
            title, Modifier.semantics { heading() },
            style = AppTheme.typography.body.copy(fontWeight = FontWeight.SemiBold, color = AppTheme.colors.textPrimary),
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
