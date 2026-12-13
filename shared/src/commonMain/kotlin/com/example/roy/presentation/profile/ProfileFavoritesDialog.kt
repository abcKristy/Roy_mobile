package com.example.roy.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.*

@Composable
internal fun ProfileFavoritesDialog(state: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val dim = AppTheme.dimensions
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(dim.spacing.small),
                verticalArrangement = Arrangement.spacedBy(dim.spacing.small),
            ) {
                state.overview?.availableSports.orEmpty().forEach { sport ->
                    val selected = sport.key in state.favoriteSportKeysDraft
                    val shape = RoundedCornerShape(dim.radii.pill)
                    BasicText(
                        sport.label,
                        Modifier.sizeIn(minWidth = dim.minimumTouchTarget, minHeight = dim.minimumTouchTarget)
                            .clip(shape)
                            .background(if (selected) AppTheme.colors.secondary else AppTheme.colors.background)
                            .border(if (selected) 2.dp else 1.dp, if (selected) AppTheme.colors.textPrimary else AppTheme.colors.outline, shape)
                            .toggleable(
                                value = selected,
                                enabled = state.canEditFavorites && !busy,
                                role = Role.Checkbox,
                                onValueChange = { eventHandler(ProfileViewEvent.OnFavoriteSportToggled(sport.key)) },
                            )
                            .padding(horizontal = dim.spacing.medium, vertical = dim.spacing.compact),
                        style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textPrimary),
                    )
                }
            }
            state.favoritesError?.let { ProfileOverviewText(stringResource(it.resource), live = true) }
            if (!state.isOnline) ProfileOverviewText(stringResource(Res.string.profile_offline), live = true)
            PrimaryButton(
                text = stringResource(Res.string.profile_save_sports),
                onClick = { eventHandler(ProfileViewEvent.OnSaveFavoriteSports) },
                isEnabled = state.canSaveFavorites,
                isSubmitting = busy,
            )
            SecondaryButton(stringResource(Res.string.profile_cancel), dismiss, isEnabled = !busy)
        }
    }
}
