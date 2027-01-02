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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.domain.auth.AuthUser
import com.example.roy.domain.location.DeviceLocationResult
import com.example.roy.domain.profile.ProfileSport
import com.example.roy.presentation.components.AppActionButton
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.feedback.ErrorState
import com.example.roy.presentation.meetings.meetingLocalFields
import com.example.roy.presentation.core.russianCountResource
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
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
import roy.shared.generated.resources.profile_location_enable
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
import roy.shared.generated.resources.profile_recent_meetings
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
                val nextMeetingCard: @Composable (Modifier) -> Unit = { modifier ->
                    ProfileSummarySection(stringResource(Res.string.profile_next_meeting), modifier) {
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
                val meetingCountCard: @Composable (Modifier) -> Unit = { modifier ->
                    ProfileSummarySection(stringResource(Res.string.profile_recent_meetings), modifier) {
                        val count = overview.recentMeetingCount
                        val countLabel = russianCountResource(
                            count, Res.string.profile_meeting_count_one,
                            Res.string.profile_meeting_count_few, Res.string.profile_meeting_count_many,
                        )
                        ProfileOverviewText(stringResource(countLabel, count))
                    }
                }
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth >= 360.dp * LocalDensity.current.fontScale) {
                        Row(
                            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                        ) {
                            nextMeetingCard(Modifier.weight(2f).fillMaxHeight())
                            meetingCountCard(Modifier.weight(1f).fillMaxHeight())
                        }
                    } else {
                        Column(
                            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            verticalArrangement = Arrangement.spacedBy(spacing.medium),
                        ) {
                            nextMeetingCard(Modifier.weight(1f))
                            meetingCountCard(Modifier.weight(1f))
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
                    onClick = if (nearby?.points.isNullOrEmpty()) null else {
                        { eventHandler(ProfileViewEvent.OnNearbyGroupsRequested) }
                    },
                ) {
                    if (nearby != null) {
                        ProfileOverviewText(
                            if (nearby.count == 0L) stringResource(Res.string.profile_nearby_empty)
                            else nearby.sports.joinToString { it.label }.ifEmpty { stringResource(Res.string.profile_nearby_radius) },
                        )
                    } else {
                        val onSearch = { eventHandler(ProfileViewEvent.OnLocationRequested) }
                        if (state.isLocationAllowed) {
                            ProfileOverviewText(stringResource(when (state.locationProblem) {
                                DeviceLocationResult.Disabled -> Res.string.profile_location_disabled
                                DeviceLocationResult.Unavailable -> Res.string.profile_location_failed
                                else -> Res.string.profile_nearby_radius
                            }), live = state.locationProblem != null)
                            PrimaryButton(
                                stringResource(Res.string.profile_location_action),
                                onSearch,
                                modifier = Modifier.fillMaxWidth(),
                                isEnabled = state.isOnline && !state.isOverviewLoading && !state.isLocating,
                            )
                        } else {
                            ProfileOverviewText(stringResource(Res.string.profile_location_explanation))
                            AppActionButton(
                                text = stringResource(Res.string.profile_location_enable),
                                onClick = onSearch,
                                modifier = Modifier.fillMaxWidth(),
                                isEnabled = true,
                                isSubmitting = false,
                                background = SolidColor(AppTheme.colors.surfaceElevated),
                                textColor = AppTheme.colors.textPrimary,
                            )
                        }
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
            ProfileOverviewText(MobilePhoneNumber.display(user.phone))
            ProfileOverviewText(stringResource(russianCountResource(
                user.ageYears.toLong(), Res.string.profile_age_years_one,
                Res.string.profile_age_years_few, Res.string.profile_age_years_many,
            ), user.ageYears))
        }
    }
}

@Composable
internal fun ProfileSummarySection(
    title: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit,
) {
    AppCard(modifier = modifier.fillMaxWidth(), containerColor = AppTheme.colors.surface, onClick = onClick) {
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
