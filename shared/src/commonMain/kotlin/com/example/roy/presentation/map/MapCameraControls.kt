package com.example.roy.presentation.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_zoom_in
import roy.shared.generated.resources.map_zoom_out

@Composable
internal fun MapCameraControls(
    camera: MapCamera,
    isLocating: Boolean,
    eventHandler: (MapViewEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppTheme.dimensions.spacing.small)) {
        MapCameraButton(Res.drawable.map_zoom_in, stringResource(Res.string.map_zoom_in), camera.zoom < 20.0) {
            eventHandler(MapViewEvent.OnZoomIn)
        }
        MapCameraButton(Res.drawable.map_zoom_out, stringResource(Res.string.map_zoom_out), camera.zoom > 0.0) {
            eventHandler(MapViewEvent.OnZoomOut)
        }
        MapLocationButton(isLocating = isLocating, isEnabled = !isLocating,
            onClick = { eventHandler(MapViewEvent.OnLocateRequested) })
    }
}

@Composable
internal fun MapCameraButton(image: DrawableResource, label: String, isEnabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(AppTheme.dimensions.minimumTouchTarget).clip(CircleShape)
            .background(AppTheme.colors.surfaceElevated)
            .clickable(enabled = isEnabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(painterResource(image), contentDescription = label,
            modifier = Modifier.size(AppTheme.dimensions.iconSize),
            colorFilter = ColorFilter.tint(if (isEnabled) AppTheme.colors.textPrimary else AppTheme.colors.textDisabled))
    }
}
