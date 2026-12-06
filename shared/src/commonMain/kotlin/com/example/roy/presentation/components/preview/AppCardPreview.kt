package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.cards.AppCard
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Cards light")
@Composable
fun AppCardsLightPreview() {
    AppTheme(darkTheme = false) { AppCardPreviewContent() }
}

@Preview(name = "Cards dark")
@Composable
fun AppCardsDarkPreview() {
    AppTheme(darkTheme = true) { AppCardPreviewContent() }
}

@Composable
private fun AppCardPreviewContent() {
    var isSelected by remember { mutableStateOf(false) }
    val spacing = AppTheme.dimensions.spacing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppTheme.colors.background)
            .safeContentPadding()
            .padding(spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            isSelected = isSelected,
            onClick = { isSelected = !isSelected },
        ) {
            BasicText("Локация", style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary))
            BasicText("Все темы на локации", style = AppTheme.typography.bodySmall.copy(color = AppTheme.colors.textSecondary))
        }
        AppCard(modifier = Modifier.fillMaxWidth()) {
            BasicText("Описание", style = AppTheme.typography.body.copy(color = AppTheme.colors.textPrimary))
        }
    }
}
