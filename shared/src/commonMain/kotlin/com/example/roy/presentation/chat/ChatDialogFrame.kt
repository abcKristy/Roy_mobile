package com.example.roy.presentation.chat

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.registration_close

// Local chrome for the chat overlays; shared dialogs and their consumers stay unchanged.
@Composable
internal fun ChatDialogFrame(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = AppTheme.dimensions
    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isSubmitting,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding()
                .padding(dimensions.spacing.large),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()
                    .background(AppTheme.colors.surfaceElevated, RoundedCornerShape(dimensions.radii.dialog))
                    .verticalScroll(rememberScrollState()).padding(dimensions.spacing.comfortable),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacing.compact),
                content = content,
            )
        }
    }
}

@Composable
internal fun ChatDialogHeading(
    title: String,
    closeLabel: String,
    onClose: () -> Unit,
    isEnabled: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = AppTheme.typography.headingSmall.copy(color = AppTheme.colors.textPrimary),
        )
        ChatDialogCloseButton(closeLabel, onClose, isEnabled)
    }
}

@Composable
internal fun ChatDialogCloseButton(label: String, onClose: () -> Unit, isEnabled: Boolean = true) {
    Box(
        modifier = Modifier.size(AppTheme.dimensions.minimumTouchTarget)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClose),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.registration_close),
            contentDescription = label,
            colorFilter = ColorFilter.tint(if (isEnabled) AppTheme.colors.textPrimary else AppTheme.colors.textDisabled),
            modifier = Modifier.size(AppTheme.dimensions.iconSize),
        )
    }
}
