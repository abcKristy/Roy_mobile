package com.example.roy.presentation.core

import org.jetbrains.compose.resources.StringResource

/** Chooses the correct ending for copy that stays Russian in every device language. */
internal fun russianCountResource(
    count: Long,
    one: StringResource,
    few: StringResource,
    many: StringResource,
): StringResource = when {
    count % 100 in 11L..14L -> many
    count % 10 == 1L -> one
    count % 10 in 2L..4L -> few
    else -> many
}
