package com.example.roy.presentation.navigation

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalSerializationApi::class)
class NavigationRouteCompatibilityTest {
    private val legacyName = "com.example.roy.presentation.navigation.RoyRoute"

    @Test
    fun renamedRoutesKeepSavedNavigationIdentities() {
        assertEquals(legacyName, AppRoute.serializer().descriptor.serialName)
        val routes = listOf(
            AppRoute.Login to "Login",
            AppRoute.Register to "Register",
            AppRoute.LegalDocument("https://example.test/terms", "v1", true) to "LegalDocument",
            AppRoute.Profile to "Profile",
            AppRoute.Map to "Map",
            AppRoute.MapFilters to "MapFilters",
            AppRoute.Chats to "Chats",
            AppRoute.Notifications(true) to "Notifications",
            AppRoute.PointDetails("point", "topic", true) to "PointDetails",
            AppRoute.TopicChat("point", "topic", "chat", true, 7L, "proposal") to "TopicChat",
            AppRoute.ProtectedAuth(9L) to "ProtectedAuth",
            AppRoute.ProtectedTarget to "ProtectedTarget",
        )
        for ((route, name) in routes) {
            val encoded = Json.encodeToString(AppRoute.serializer(), route)
            assertEquals("$legacyName.$name", Json.parseToJsonElement(encoded).jsonObject.getValue("type").jsonPrimitive.content)
            assertEquals(route, Json.decodeFromString(AppRoute.serializer(), encoded))
        }
        val descriptors = listOf(
            AppRoute.Login.serializer().descriptor to "Login",
            AppRoute.Register.serializer().descriptor to "Register",
            AppRoute.LegalDocument.serializer().descriptor to "LegalDocument",
            AppRoute.Profile.serializer().descriptor to "Profile",
            AppRoute.Map.serializer().descriptor to "Map",
            AppRoute.MapFilters.serializer().descriptor to "MapFilters",
            AppRoute.Chats.serializer().descriptor to "Chats",
            AppRoute.Notifications.serializer().descriptor to "Notifications",
            AppRoute.PointDetails.serializer().descriptor to "PointDetails",
            AppRoute.TopicChat.serializer().descriptor to "TopicChat",
            AppRoute.ProtectedAuth.serializer().descriptor to "ProtectedAuth",
            AppRoute.ProtectedTarget.serializer().descriptor to "ProtectedTarget",
        )
        for ((descriptor, name) in descriptors) {
            assertEquals("$legacyName.$name", descriptor.serialName)
        }
    }

    @Test
    fun savedRoutesWithOmittedOptionalArgumentsStillDecode() {
        assertEquals(
            AppRoute.PointDetails("point"),
            Json.decodeFromString(AppRoute.serializer(), """{"type":"$legacyName.PointDetails","pointId":"point"}"""),
        )
        assertEquals(
            AppRoute.TopicChat("point", "topic", "chat", true, 7L),
            Json.decodeFromString(AppRoute.serializer(), """{"type":"$legacyName.TopicChat","pointId":"point","topicId":"topic","chatId":"chat","isMember":true,"scopeId":7}"""),
        )
        assertEquals(
            AppRoute.Notifications(),
            Json.decodeFromString(AppRoute.serializer(), """{"type":"$legacyName.Notifications"}"""),
        )
    }
}
