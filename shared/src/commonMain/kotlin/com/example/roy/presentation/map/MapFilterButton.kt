package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.roy.presentation.components.TertiaryButton
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_filter_active
import roy.shared.generated.resources.map_filter_inactive
import roy.shared.generated.resources.map_filter_short
import roy.shared.generated.resources.map_filter_short_active

@Composable
internal fun MapFilterButton(isActive: Boolean, onClick: () -> Unit) {
    val label = stringResource(if (isActive) Res.string.map_filter_short_active else Res.string.map_filter_short)
    val description = stringResource(if (isActive) Res.string.map_filter_active else Res.string.map_filter_inactive)
    TertiaryButton(label, onClick, modifier = Modifier.semantics { stateDescription = description })
}
