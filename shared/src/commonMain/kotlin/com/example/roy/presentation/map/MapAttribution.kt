package com.example.roy.presentation.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_attribution_openmaptiles
import roy.shared.generated.resources.map_attribution_openstreetmap

@Composable
internal fun MapAttribution(
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
    isPlain: Boolean = false,
) {
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val shape = RoundedCornerShape(dimensions.radii.small)

    FlowRow(
        modifier = if (isPlain) modifier else modifier.clip(shape).background(colors.surfaceElevated),
        horizontalArrangement = Arrangement.spacedBy(if (isPlain) dimensions.spacing.small else 0.dp),
    ) {
        for (link in AttributionLink.entries) {
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = dimensions.minimumTouchTarget, minHeight = dimensions.minimumTouchTarget)
                    .clickable(role = Role.Button) { onOpenLink(link.url) }
                    .then(if (isPlain) Modifier else Modifier.padding(horizontal = dimensions.spacing.extraSmall)),
                contentAlignment = if (isPlain) Alignment.TopStart else Alignment.Center,
            ) {
                BasicText(
                    text = stringResource(link.label),
                    style = AppTheme.typography.caption.copy(
                        // Explicit map design: black attribution text in both themes.
                        color = if (isPlain) Color.Black else colors.textPrimary,
                        textDecoration = TextDecoration.Underline,
                    ),
                )
            }
        }
    }
}

private enum class AttributionLink(val label: StringResource, val url: String) {
    OpenMapTiles(Res.string.map_attribution_openmaptiles, "https://openmaptiles.org/"),
    OpenStreetMap(Res.string.map_attribution_openstreetmap, "https://www.openstreetmap.org/copyright"),
}

@Preview(name = "Map attribution light")
@Composable
private fun MapAttributionLightPreview() {
    AppTheme(darkTheme = false) { MapAttribution(onOpenLink = {}, isPlain = true) }
}

@Preview(name = "Map attribution dark")
@Composable
private fun MapAttributionDarkPreview() {
    AppTheme(darkTheme = true) { MapAttribution(onOpenLink = {}, isPlain = true) }
}

@Preview(name = "Narrow map attribution light")
@Composable
private fun MapAttributionNarrowLightPreview() {
    AppTheme(darkTheme = false) { MapAttribution(onOpenLink = {}, modifier = Modifier.widthIn(max = 160.dp), isPlain = true) }
}

@Preview(name = "Narrow map attribution dark")
@Composable
private fun MapAttributionNarrowDarkPreview() {
    AppTheme(darkTheme = true) { MapAttribution(onOpenLink = {}, modifier = Modifier.widthIn(max = 160.dp), isPlain = true) }
}
