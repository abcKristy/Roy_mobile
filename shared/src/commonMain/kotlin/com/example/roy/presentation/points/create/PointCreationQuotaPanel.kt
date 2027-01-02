package com.example.roy.presentation.points.create

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.roy.presentation.components.PrimaryButton
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.theme.AppTheme

@Composable
internal fun PointCreationQuotaPanel(
    title: String,
    supportingText: String,
    detail: String,
    confirm: String,
    cancel: String?,
    eventHandler: (CreatePointViewEvent) -> Unit,
    onScrimClick: () -> Unit,
) {
    PointCreationModal(
        onCancel = { eventHandler(CreatePointViewEvent.OnCancelDialog) },
        onScrimClick = onScrimClick,
    ) { panelModifier ->
        val dimensions = AppTheme.dimensions
        val colors = AppTheme.colors
        Column(
            modifier = panelModifier
                .background(colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                .verticalScroll(rememberScrollState()).padding(dimensions.spacing.large),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.large),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small)) {
                AppScreenHeader(title = title, format = AppHeaderFormat.Dialog)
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
