package com.example.roy.presentation.media

import androidx.compose.runtime.Composable

internal enum class MediaPermission { Camera, Gallery }

internal enum class MediaAuthorization { NotAsked, Denied, Allowed }

internal interface MediaPermissions {
    fun authorization(permission: MediaPermission): MediaAuthorization
    suspend fun request(permission: MediaPermission): MediaAuthorization
}

@Composable
internal expect fun rememberMediaPermissions(): MediaPermissions
