package com.example.roy.presentation.points.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.theme.AppTheme

// Full-screen quota sources are adapted to the existing modal actions and policy.
// This frame belongs only to LastSlot/Blocked; the accepted editor/nearby panels are unchanged.
@Composable
internal fun PointCreationQuotaPanel(
    title: String,
    supportingText: String,
    detail: String,
    confirm: String,
    cancel: String?,
    eventHandler: (CreatePointViewEvent) -> Unit,
) {
    Dialog(
        onDismissRequest = { eventHandler(CreatePointViewEvent.OnCancelDialog) },
        properties = DialogProperties(dismissOnClickOutside = false),
    ) {
        val dimensions = AppTheme.dimensions
        val colors = AppTheme.colors
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().imePadding()
                .background(colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.large),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
                BasicText(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = AppTheme.typography.headingMedium.copy(color = colors.textPrimary),
                )
                BasicText(
                    text = supportingText,
                    style = AppTheme.typography.bodySmall.copy(color = colors.textSecondary),
                )
            }
            AppCard(modifier = Modifier.fillMaxWidth(), containerColor = colors.surface) {
                BasicText(
                    text = detail,
                    style = AppTheme.typography.body.copy(color = colors.textPrimary),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
                PrimaryButton(
                    text = confirm,
                    onClick = { eventHandler(CreatePointViewEvent.OnConfirmDialog) },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (cancel != null) {
                    SecondaryButton(
                        text = cancel,
                        onClick = { eventHandler(CreatePointViewEvent.OnCancelDialog) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
