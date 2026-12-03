package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_details

@Composable
internal fun PointDetailsButton(isEnabled: Boolean, onClick: () -> Unit) {
    MapOverlayAction(
        label = stringResource(Res.string.map_details),
        onClick = onClick,
        isEnabled = isEnabled,
    )
}
