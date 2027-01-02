package com.example.roy.data.filters

import com.example.roy.domain.map.PointFilter
import com.example.roy.domain.map.PointFilterStore
import com.example.roy.domain.points.MAFIA_TOPIC_KEY
import com.example.roy.domain.points.OTHER_TOPIC_KEY
import kotlinx.serialization.json.Json

internal class FilterPreferencesStore(
    private val readValue: () -> String?,
    private val writeValue: (String) -> Unit,
) : PointFilterStore {
    override fun read(): PointFilter {
        val value = readValue() ?: return PointFilter()
        return try {
            val saved = Json.decodeFromString<PointFilter>(value)
            val filter = if (saved.topicKey == MAFIA_TOPIC_KEY) {
                saved.copy(topicKey = null, customTopicLabel = null)
            } else {
                saved
            }
            val min = filter.peopleMin ?: 0
            val max = filter.peopleMax ?: 50
            if (min in 0..max && max <= 50 &&
                (filter.customTopicLabel == null || filter.topicKey == OTHER_TOPIC_KEY)
            ) filter else PointFilter()
        } catch (_: IllegalArgumentException) {
            PointFilter()
        }
    }

    override fun save(filter: PointFilter) {
        writeValue(Json.encodeToString(filter))
    }
}
