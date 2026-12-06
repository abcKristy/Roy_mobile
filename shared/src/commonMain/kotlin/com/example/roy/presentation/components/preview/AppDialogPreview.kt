package com.example.roy.presentation.components.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.SecondaryButton
import com.example.roy.presentation.components.overlays.AppDialog
import com.example.roy.presentation.theme.AppTheme

@Preview(name = "Confirm dialog light")
@Composable
fun AppDialogLightPreview() {
    AppTheme(darkTheme = false) { DialogPreviewContent(isDestructive = false) }
}

@Preview(name = "Confirm dialog dark")
@Composable
fun AppDialogDarkPreview() {
    AppTheme(darkTheme = true) { DialogPreviewContent(isDestructive = true) }
}

@Composable
private fun DialogPreviewContent(isDestructive: Boolean) {
    var isOpen by remember { mutableStateOf(false) }
    var confirmations by remember { mutableIntStateOf(0) }
    var cancellations by remember { mutableIntStateOf(0) }
    var isSubmitting by remember { mutableStateOf(false) }
    val colors = AppTheme.colors
    val spacing = AppTheme.dimensions.spacing
    Column(
        modifier = Modifier.fillMaxSize().background(colors.background).safeContentPadding().padding(spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        SecondaryButton("Открыть диалог", onClick = { isOpen = true })
        BasicText("Отмен: $cancellations", style = AppTheme.typography.body.copy(color = colors.textPrimary))
        BasicText("Подтверждений: $confirmations", style = AppTheme.typography.body.copy(color = colors.textPrimary))
    }
    if (isOpen) {
        AppDialog(
            title = "Удалить встречу?",
            body = "Участники больше не увидят встречу в списке.",
            confirmText = "Удалить",
            cancelText = "Отмена",
            onConfirm = {
                confirmations++
                isSubmitting = true
            },
            onCancel = {
                cancellations++
                isOpen = false
            },
            isSubmitting = isSubmitting,
            isDestructive = isDestructive,
        )
    }
}

@Preview(name = "Long dialog actions light", widthDp = 360)
@Composable
private fun LongDialogActionsLightPreview() {
    AppTheme(darkTheme = false) { LongDialogActionsContent() }
}

@Preview(name = "Long dialog actions dark", widthDp = 360, fontScale = 1.5f)
@Composable
private fun LongDialogActionsDarkPreview() {
    AppTheme(darkTheme = true) { LongDialogActionsContent() }
}

@Composable
private fun LongDialogActionsContent() {
    AppDialog(
        title = "Confirm action",
        body = "Action labels keep the full available dialog width.",
        confirmText = "\u041f\u0440\u043e\u0434\u043e\u043b\u0436\u0438\u0442\u044c",
        cancelText = "\u0412\u0435\u0440\u043d\u0443\u0442\u044c\u0441\u044f \u043d\u0430\u0437\u0430\u0434",
        onConfirm = {},
        onCancel = {},
    )
}
