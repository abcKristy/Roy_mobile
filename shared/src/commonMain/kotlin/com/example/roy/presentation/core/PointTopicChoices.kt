package com.example.roy.presentation.core

import com.example.roy.domain.points.MAFIA_TOPIC_KEY
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import com.example.roy.domain.points.TopicPreset

internal fun pointTopicChoices(presets: List<TopicPreset>, ownTopicLabel: String): List<TopicPreset> =
    listOf(TopicPreset(OTHER_TOPIC_KEY, ownTopicLabel)) +
        presets.filterNot { it.key == OTHER_TOPIC_KEY || it.key == MAFIA_TOPIC_KEY }
