package com.example.roy.presentation.points.create

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.preview.AppPreviewSurface
import com.example.roy.presentation.core.formatLocalDateTime
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.create_point_blocked_body
import roy.shared.generated.resources.create_point_cancel
import roy.shared.generated.resources.create_point_continue
import roy.shared.generated.resources.create_point_last_slot_title
import roy.shared.generated.resources.create_point_ok
import roy.shared.generated.resources.create_point_quota_blocked_support
import roy.shared.generated.resources.create_point_quota_blocked_title
import roy.shared.generated.resources.create_point_quota_last_slot_consequence
import roy.shared.generated.resources.create_point_quota_last_slot_support

@Preview(name = "Last slot light")
@Composable
private fun LastSlotLightPreview() = PreviewQuotaPanel(false, isBlocked = false)

@Preview(name = "Last slot dark")
@Composable
private fun LastSlotDarkPreview() = PreviewQuotaPanel(true, isBlocked = false)

@Preview(name = "Blocked light")
@Composable
private fun BlockedLightPreview() = PreviewQuotaPanel(false, isBlocked = true)

@Preview(name = "Blocked dark")
@Composable
private fun BlockedDarkPreview() = PreviewQuotaPanel(true, isBlocked = true)

@Preview(name = "Last slot compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun LastSlotLargeTextPreview() = PreviewQuotaPanel(false, isBlocked = false)

@Preview(name = "Blocked compact large text", widthDp = 320, heightDp = 640, fontScale = 2f)
@Composable
private fun BlockedLargeTextPreview() = PreviewQuotaPanel(false, isBlocked = true)

@Composable
private fun PreviewQuotaPanel(darkTheme: Boolean, isBlocked: Boolean) {
    AppPreviewSurface(darkTheme = darkTheme) {
        PointCreationQuotaPanel(
            title = stringResource(if (isBlocked) Res.string.create_point_quota_blocked_title else Res.string.create_point_last_slot_title),
            supportingText = stringResource(if (isBlocked) Res.string.create_point_quota_blocked_support else Res.string.create_point_quota_last_slot_support),
            detail = if (isBlocked) {
                stringResource(Res.string.create_point_blocked_body, formatLocalDateTime(Instant.parse("2026-12-10T12:15:00Z")))
            } else {
                stringResource(Res.string.create_point_quota_last_slot_consequence)
            },
            confirm = stringResource(if (isBlocked) Res.string.create_point_ok else Res.string.create_point_continue),
            cancel = if (isBlocked) null else stringResource(Res.string.create_point_cancel),
            onScrimClick = {},
            eventHandler = {},
        )
    }
}
