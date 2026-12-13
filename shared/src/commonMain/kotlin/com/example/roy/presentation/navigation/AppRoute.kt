package com.example.roy.presentation.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Preserve saved navigation identities across source renames.
@Serializable
@SerialName("com.example.roy.presentation.navigation.RoyRoute")
internal sealed interface AppRoute {
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.Login")
    data object Login : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.Register")
    data object Register : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.LegalDocument")
    data class LegalDocument(val url: String, val version: String, val isTerms: Boolean = false) : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.Profile")
    data object Profile : AppRoute
    @Serializable
    data object Settings : AppRoute
    @Serializable
    data class SettingsSection(val section: String) : AppRoute
    @Serializable
    data object About : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.Map")
    data object Map : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.MapFilters")
    data object MapFilters : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.Chats")
    data object Chats : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.Notifications")
    data class Notifications(val settings: Boolean = false) : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.PointDetails")
    data class PointDetails(
        val pointId: String,
        val topicId: String? = null,
        val offerAddTopic: Boolean = false,
    ) : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.TopicChat")
    data class TopicChat(
        val pointId: String,
        val topicId: String,
        val chatId: String,
        val isMember: Boolean,
        val scopeId: Long,
        val proposalId: String? = null,
    ) : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.ProtectedAuth")
    data class ProtectedAuth(val flowId: Long) : AppRoute
    @Serializable
    @SerialName("com.example.roy.presentation.navigation.RoyRoute.ProtectedTarget")
    data object ProtectedTarget : AppRoute
}
