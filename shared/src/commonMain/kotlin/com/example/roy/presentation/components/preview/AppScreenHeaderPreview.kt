package com.example.roy.presentation.components.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.AppScreenHeader
import com.example.roy.presentation.components.AppHeaderFormat
import com.example.roy.presentation.components.ScreenBackButton
import com.example.roy.presentation.components.AppHeaderActionPlacement
import com.example.roy.presentation.components.TertiaryButton
import com.example.roy.presentation.profile.ProfileNotificationButton
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.profile_settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Preview(name = "Screen header light")
@Composable
internal fun AppScreenHeaderLightPreview() {
    AppButtonPreviewSurface(darkTheme = false) { HeaderContent() }
}

@Preview(name = "Screen header dark", fontScale = 2f)
@Composable
internal fun AppScreenHeaderDarkPreview() {
    AppButtonPreviewSurface(darkTheme = true) { HeaderContent() }
}

@Composable
private fun HeaderContent() {
    AppScreenHeader(
        title = "Настройки профиля",
        onBack = {},
        backLabel = "Назад",
        subtitle = "Управляйте данными своего профиля",
    )
}

@Preview(name = "Surface headers narrow light", widthDp = 280, fontScale = 1.5f)
@Composable
internal fun SurfaceHeadersNarrowLightPreview() {
    AppButtonPreviewSurface(darkTheme = false) { SurfaceHeadersContent() }
}

@Preview(name = "Surface headers narrow dark", widthDp = 280, fontScale = 2f)
@Composable
internal fun SurfaceHeadersNarrowDarkPreview() {
    AppButtonPreviewSurface(darkTheme = true) { SurfaceHeadersContent() }
}

@Composable
private fun SurfaceHeadersContent() {
    Column(Modifier.width(240.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AppScreenHeader(title = "Мои чаты", subtitle = "Обсуждения встреч")
        AppScreenHeader(title = "Профиль", actions = {
            ProfileNotificationButton(100L, {})
            Box(Modifier.size(AppTheme.dimensions.minimumTouchTarget).clickable(role = Role.Button, onClick = {}),
                contentAlignment = Alignment.Center) {
                Image(painterResource(Res.drawable.profile_settings), "Настройки",
                    Modifier.size(AppTheme.dimensions.iconSize), colorFilter = ColorFilter.tint(AppTheme.colors.textPrimary))
            }
        })
        AppScreenHeader(title = "Настройки уведомлений профиля", onBack = {}, backLabel = "Назад")
        AppScreenHeader(title = "Добавление новой темы", format = AppHeaderFormat.Sheet,
            onBack = {}, backLabel = "Назад", isBackEnabled = false,
            actionPlacement = AppHeaderActionPlacement.Below,
            actions = { TertiaryButton("Добавить тему", {}, isEnabled = false) })
        AppScreenHeader(title = "Подтверждение действия", subtitle = "Длинное пояснение к действию",
            format = AppHeaderFormat.Dialog)
    }
}
