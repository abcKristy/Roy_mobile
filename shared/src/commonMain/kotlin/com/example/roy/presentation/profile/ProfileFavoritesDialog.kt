package com.example.roy.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun ProfileFavoritesDialog(state: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val dim = AppTheme.dimensions
    val colors = AppTheme.colors
    val busy = state.isFavoritesSaving
    val dismiss = { eventHandler(ProfileViewEvent.OnFavoritesEditorDismissed) }
    Dialog(
        onDismissRequest = dismiss,
        properties = DialogProperties(dismissOnBackPress = !busy, dismissOnClickOutside = false),
    ) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxWidth().imePadding()
                .background(AppTheme.colors.background, RoundedCornerShape(dim.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dim.spacing.comfortable),
            verticalArrangement = Arrangement.spacedBy(dim.spacing.medium),
        ) {
            AppScreenHeader(title = stringResource(Res.string.profile_favorite_sports), format = AppHeaderFormat.Dialog)
            ProfileOverviewText(stringResource(Res.string.profile_clear_sports_hint))
            Column(Modifier.fillMaxWidth()) {
                state.overview?.availableSports.orEmpty().forEach { sport ->
                    val selected = sport.key in state.favoriteSportKeysDraft
                    FlowRow(
                        modifier = Modifier.fillMaxWidth()
                            .sizeIn(minHeight = dim.minimumTouchTarget)
                            .toggleable(
                                value = selected,
                                enabled = state.canEditFavorites && !busy,
                                role = Role.Checkbox,
                                onValueChange = { eventHandler(ProfileViewEvent.OnFavoriteSportToggled(sport.key)) },
                            )
                            .padding(vertical = dim.spacing.compact),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(dim.spacing.extraSmall, Alignment.CenterVertically),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicText(
                            text = sport.label,
                            modifier = Modifier.padding(end = dim.spacing.small),
                            style = AppTheme.typography.body.copy(
                                color = colors.textPrimary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                        )
                        if (selected) {
                            BasicText(
                                text = stringResource(Res.string.profile_sport_selected),
                                modifier = Modifier.clearAndSetSemantics {},
                                style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
                            )
                        }
                    }
                    Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
                }
            }
            state.favoritesError?.let { ProfileOverviewText(stringResource(it.resource), live = true) }
            if (!state.isOnline) ProfileOverviewText(stringResource(Res.string.profile_offline), live = true)
            Column(verticalArrangement = Arrangement.spacedBy(dim.spacing.small)) {
                PrimaryButton(
                    text = stringResource(Res.string.profile_save_sports),
                    onClick = { eventHandler(ProfileViewEvent.OnSaveFavoriteSports) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = state.canSaveFavorites,
                    isSubmitting = busy,
                )
                TertiaryButton(
                    label = stringResource(Res.string.profile_cancel),
                    onClick = dismiss,
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = !busy,
                )
            }
        }
    }
}
