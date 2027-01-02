package com.example.roy.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roy.domain.auth.MobilePhoneNumber
import com.example.roy.presentation.components.AppActionButton
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_account_name
import roy.shared.generated.resources.profile_age
import roy.shared.generated.resources.profile_back
import roy.shared.generated.resources.profile_check_deletion
import roy.shared.generated.resources.profile_delete_account
import roy.shared.generated.resources.profile_deletion_currently_available
import roy.shared.generated.resources.profile_deletion_uncertain
import roy.shared.generated.resources.profile_phone
import roy.shared.generated.resources.profile_settings_account
import roy.shared.generated.resources.profile_settings_logout

@Composable
internal fun ProfileAccountView(state: ProfileViewState, eventHandler: (ProfileViewEvent) -> Unit) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val spacing = dimensions.spacing
    val canGoBack = state.operation == null && !state.isPickerPending && state.dialog == null &&
        !state.isFavoritesSaving && !state.isFavoritesEditorOpen
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
                .padding(start = spacing.comfortable, end = spacing.comfortable, top = spacing.medium, bottom = spacing.comfortable),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.compact)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ScreenBackButton(
                        onClick = { eventHandler(ProfileViewEvent.OnSettingsDismissed) },
                        contentDescription = stringResource(Res.string.profile_back),
                        isEnabled = canGoBack,
                    )
                    BasicText(
                        text = stringResource(Res.string.profile_settings_account),
                        modifier = Modifier.weight(1f).semantics { heading() },
                        style = AppTheme.typography.headingSmall.copy(
                            color = colors.textPrimary, fontWeight = FontWeight.SemiBold, lineHeight = TextUnit.Unspecified,
                        ),
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 20.sp, stepSize = 0.5.sp),
                    )
                }
                ProfileLoadFeedback(state, eventHandler)
                state.user?.let { user ->
                    Column(Modifier.fillMaxWidth()) {
                        AccountDataRow(stringResource(Res.string.profile_account_name), user.displayName)
                        AccountDataRow(stringResource(Res.string.profile_phone), MobilePhoneNumber.display(user.phone))
                        AccountDataRow(stringResource(Res.string.profile_age), user.ageYears.toString())
                    }
                }
            }

            Column(Modifier.fillMaxWidth().padding(top = spacing.large)) {
                if (state.error != null && state.dialog == null && state.failedOperation != ProfileOperation.Load) {
                    ProfileText(stringResource(state.error.resource), live = true)
                }
                if (state.isDeletionUncertain && state.dialog == null) {
                    val message = if (state.notice == ProfileNotice.DeletionCheckAvailable) {
                        Res.string.profile_deletion_currently_available
                    } else Res.string.profile_deletion_uncertain
                    ProfileText(stringResource(message), live = true)
                    PrimaryButton(
                        stringResource(Res.string.profile_check_deletion),
                        { eventHandler(ProfileViewEvent.OnCheckDeletion) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = spacing.small),
                        isEnabled = state.isOnline && state.operation == null,
                        isSubmitting = state.operation == ProfileOperation.Deletion,
                    )
                }
                PrimaryButton(
                    stringResource(Res.string.profile_settings_logout),
                    { eventHandler(ProfileViewEvent.OnLogoutRequested) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = state.operation == null && state.dialog == null && !state.isPickerPending,
                )
                AppActionButton(
                    text = stringResource(Res.string.profile_delete_account),
                    onClick = { eventHandler(ProfileViewEvent.OnDeleteAccountRequested) },
                    modifier = Modifier.fillMaxWidth(),
                    isEnabled = state.canSubmit,
                    isSubmitting = false,
                    background = null,
                    textColor = if (state.canSubmit) colors.error else colors.textDisabled,
                )
            }
        }
    }
}

@Composable
private fun AccountDataRow(label: String, value: String) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val style = AppTheme.typography.body.copy(color = colors.textPrimary)
    Row(
        Modifier.fillMaxWidth().heightIn(min = dimensions.minimumTouchTarget)
            .padding(vertical = dimensions.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, Modifier.weight(1f), style)
        BasicText(value, Modifier.weight(2f), style.copy(textAlign = TextAlign.End))
    }
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(colors.outline))
}
