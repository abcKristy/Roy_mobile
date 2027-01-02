package com.example.roy.presentation.map

import org.maplibre.compose.map.AndroidRenderMode
import org.maplibre.compose.map.MapUiOptions

// The map moves with its Compose content and has no separate window during tab transitions.
internal actual val tabMapUiOptions = MapUiOptions { renderMode = AndroidRenderMode.Texture }
