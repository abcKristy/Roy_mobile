package com.example.roy.presentation.points.create

import androidx.compose.runtime.Composable
import com.example.roy.domain.map.Position
import com.example.roy.domain.points.NearbyPoint
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.components.preview.AppPreviewSurface
import org.jetbrains.compose.resources.stringResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.create_point_add_topic
import roy.shared.generated.resources.create_point_address_manual_help
import roy.shared.generated.resources.create_point_cancel
import roy.shared.generated.resources.create_point_confirm_address
import roy.shared.generated.resources.create_point_panel_address_label
import roy.shared.generated.resources.create_point_panel_address_title
import roy.shared.generated.resources.create_point_panel_save_topic
import roy.shared.generated.resources.create_point_panel_topic_help
import roy.shared.generated.resources.create_point_panel_topic_label

@Preview(name = "Custom topic light")
@Composable
private fun CustomTopicLightPreview() = PreviewTopicPanel(false)

@Preview(name = "Custom topic dark")
@Composable
private fun CustomTopicDarkPreview() = PreviewTopicPanel(true)

@Preview(name = "Address light")
@Composable
private fun AddressLightPreview() = PreviewAddressPanel(false)

@Preview(name = "Address dark")
@Composable
private fun AddressDarkPreview() = PreviewAddressPanel(true)

@Preview(name = "Nearby light")
@Composable
private fun NearbyLightPreview() = PreviewNearbyPanel(false)

@Preview(name = "Nearby dark")
@Composable
private fun NearbyDarkPreview() = PreviewNearbyPanel(true)

@Composable
private fun PreviewTopicPanel(darkTheme: Boolean) {
    AppPreviewSurface(darkTheme = darkTheme) {
        EditCreatePointFieldDialog(
            title = stringResource(Res.string.create_point_add_topic),
            body = stringResource(Res.string.create_point_panel_topic_help),
            label = stringResource(Res.string.create_point_panel_topic_label),
            maxLength = 40,
            text = "",
            fieldError = null,
            confirm = stringResource(Res.string.create_point_panel_save_topic),
            cancel = stringResource(Res.string.create_point_cancel),
            useTertiaryCancel = true,
            onScrimClick = {},
            eventHandler = {},
        )
    }
}

@Composable
private fun PreviewAddressPanel(darkTheme: Boolean) {
    AppPreviewSurface(darkTheme = darkTheme) {
        EditCreatePointFieldDialog(
            title = stringResource(Res.string.create_point_panel_address_title),
            body = stringResource(Res.string.create_point_address_manual_help),
            label = stringResource(Res.string.create_point_panel_address_label),
            maxLength = 300,
            text = "Тестовая улица, 12",
            fieldError = null,
            confirm = stringResource(Res.string.create_point_confirm_address),
            cancel = stringResource(Res.string.create_point_cancel),
            onScrimClick = {},
            eventHandler = {},
        )
    }
}

@Composable
private fun PreviewNearbyPanel(darkTheme: Boolean) {
    AppPreviewSurface(darkTheme = darkTheme) {
        NearbyPointCreationPanel(
            position = Position(55.7558, 37.6176),
            points = listOf(NearbyPoint("sample", Position(55.7563, 37.6176), "Тестовая улица, 10", 55.0)),
            eventHandler = {},
            showMap = false,
        )
    }
}
