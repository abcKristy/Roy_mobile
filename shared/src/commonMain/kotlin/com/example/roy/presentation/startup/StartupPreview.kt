package com.example.roy.presentation.startup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.RoyTheme
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.startup_loading
import roy.shared.generated.resources.startup_subtitle
import roy.shared.generated.resources.startup_tagline
import roy.shared.generated.resources.startup_title

@Preview(name = "Startup light", widthDp = 412, heightDp = 915)
@Composable
fun StartupLightPreview() {
    RoyTheme(darkTheme = false) { StartupPreviewContent() }
}

@Preview(name = "Startup dark", widthDp = 412, heightDp = 915)
@Composable
fun StartupDarkPreview() {
    RoyTheme(darkTheme = true) { StartupPreviewContent() }
}

@Composable
private fun StartupPreviewContent() {
    StartupView(
        title = stringResource(Res.string.startup_title),
        tagline = stringResource(Res.string.startup_tagline),
        subtitle = stringResource(Res.string.startup_subtitle),
        loadingDescription = stringResource(Res.string.startup_loading),
    )
}
