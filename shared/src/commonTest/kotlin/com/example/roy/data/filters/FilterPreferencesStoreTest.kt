package com.example.roy.data.filters

import com.example.roy.domain.map.PointFilter
import kotlin.test.Test
import kotlin.test.assertEquals

class FilterPreferencesStoreTest {
    @Test
    fun dropsTheRemovedTopicButKeepsSavedParticipantBounds() {
        val store = FilterPreferencesStore(
            readValue = { """{"topicKey":"mafia","peopleMin":2,"peopleMax":8}""" },
            writeValue = {},
        )

        assertEquals(PointFilter(peopleMin = 2, peopleMax = 8), store.read())
    }
}
