package com.example.roy.presentation.map

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.semantics.Role
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import roy.shared.generated.resources.map_information
import roy.shared.generated.resources.map_show_attribution
import roy.shared.generated.resources.map_hide_attribution
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_attribution_openfreemap
import roy.shared.generated.resources.map_attribution_openmaptiles
import roy.shared.generated.resources.map_attribution_openstreetmap

@Composable
internal fun MapAttribution(onOpenLink: (String) -> Unit, modifier: Modifier = Modifier) {
    var isExpanded by rememberSaveable { mutableStateOf(true) }
    var hasInteracted by rememberSaveable { mutableStateOf(false) }
    // OSM attribution may collapse after five seconds, but remains discoverable on the map.
    LaunchedEffect(hasInteracted) {
        if (!hasInteracted) {
            delay(5_000)
            isExpanded = false
        }
    }
    val colors = AppTheme.colors
    val dimensions = AppTheme.dimensions
    val shape = RoundedCornerShape(dimensions.radii.small)

    FlowRow(
        modifier = modifier.clip(shape).background(colors.surfaceElevated),
    ) {
        Box(
            modifier = Modifier.size(dimensions.minimumTouchTarget)
                .clickable(role = Role.Button) {
                    hasInteracted = true
                    isExpanded = !isExpanded
                },
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.map_information),
                contentDescription = stringResource(if (isExpanded) Res.string.map_hide_attribution else Res.string.map_show_attribution),
                modifier = Modifier.size(dimensions.iconSize),
                colorFilter = ColorFilter.tint(colors.textPrimary),
            )
        }
        if (isExpanded) for (link in AttributionLink.entries) {
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = dimensions.minimumTouchTarget, minHeight = dimensions.minimumTouchTarget)
                    .clickable(role = Role.Button) { hasInteracted = true; onOpenLink(link.url) }
                    .padding(horizontal = dimensions.spacing.extraSmall),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = stringResource(link.label),
                    style = AppTheme.typography.caption.copy(
                        color = colors.textPrimary,
                        textDecoration = TextDecoration.Underline,
                    ),
                )
            }
        }
    }
}

private enum class AttributionLink(val label: StringResource, val url: String) {
    OpenFreeMap(Res.string.map_attribution_openfreemap, "https://openfreemap.org/"),
    OpenMapTiles(Res.string.map_attribution_openmaptiles, "https://openmaptiles.org/"),
    OpenStreetMap(Res.string.map_attribution_openstreetmap, "https://www.openstreetmap.org/copyright"),
}

@Preview(name = "Map attribution light")
@Composable
private fun MapAttributionLightPreview() {
    AppTheme(darkTheme = false) { MapAttribution(onOpenLink = {}) }
}

@Preview(name = "Map attribution dark")
@Composable
private fun MapAttributionDarkPreview() {
    AppTheme(darkTheme = true) { MapAttribution(onOpenLink = {}) }
}
