package com.example.roy.presentation.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.DrawableResource
import roy.shared.generated.resources.Res
import roy.shared.generated.resources.map_four
import roy.shared.generated.resources.map_four_selected
import roy.shared.generated.resources.map_selected
import roy.shared.generated.resources.map_single
import roy.shared.generated.resources.map_three
import roy.shared.generated.resources.map_three_selected
import roy.shared.generated.resources.map_two
import roy.shared.generated.resources.map_two_selected

internal fun mapTopicPinImage(topicCount: Int, isSelected: Boolean): DrawableResource = when (topicCount) {
    2 -> if (isSelected) Res.drawable.map_two_selected else Res.drawable.map_two
    3 -> if (isSelected) Res.drawable.map_three_selected else Res.drawable.map_three
    in 4..Int.MAX_VALUE -> if (isSelected) Res.drawable.map_four_selected else Res.drawable.map_four
    else -> if (isSelected) Res.drawable.map_selected else Res.drawable.map_single
}

@Composable
internal fun MapMultiTopicPin(
    topicCount: Int,
    isSelected: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MapPinBody(mapTopicPinImage(topicCount, isSelected), isSelected, contentDescription, onClick, modifier)
}
