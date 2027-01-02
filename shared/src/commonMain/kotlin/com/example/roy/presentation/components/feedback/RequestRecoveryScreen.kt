package com.example.roy.presentation.components.feedback

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import com.example.roy.data.auth.RecoveryMessage
import com.example.roy.presentation.components.overlays.FullscreenDialogSystemBars
import com.example.roy.presentation.components.overlays.fullscreenDialogProperties
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.auth_network
import roy.shared.generated.resources.feedback_nearby_meetings_error
import roy.shared.generated.resources.feedback_request_error
import roy.shared.generated.resources.profile_overview_error

@Composable
internal fun RequestRecoveryScreen(message: RecoveryMessage, onRetry: () -> Unit) {
    val description = when (message) {
        RecoveryMessage.Request -> Res.string.feedback_request_error
        RecoveryMessage.ProfileOverview -> Res.string.profile_overview_error
        RecoveryMessage.NearbyMeetings -> Res.string.feedback_nearby_meetings_error
        RecoveryMessage.Offline -> Res.string.auth_network
    }
    Dialog(
        onDismissRequest = {},
        properties = fullscreenDialogProperties(dismissOnBackPress = false),
    ) {
        FullscreenDialogSystemBars(isDark = AppTheme.isDark)
        ErrorState(
            safeMessage = stringResource(description),
            isRetryEnabled = true,
            onRetry = onRetry,
            mode = ErrorMode.Fullscreen,
        )
    }
}
