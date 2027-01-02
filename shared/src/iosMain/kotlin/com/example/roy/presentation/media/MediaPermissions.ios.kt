package com.example.roy.presentation.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.AVFoundation.requestAccessForMediaType
import platform.Photos.PHAccessLevelReadWrite
import platform.Photos.PHAuthorizationStatusAuthorized
import platform.Photos.PHAuthorizationStatusLimited
import platform.Photos.PHAuthorizationStatusNotDetermined
import platform.Photos.PHPhotoLibrary

@Composable
internal actual fun rememberMediaPermissions(): MediaPermissions = remember { IosMediaPermissions() }

@OptIn(ExperimentalForeignApi::class)
private class IosMediaPermissions : MediaPermissions {
    override fun authorization(permission: MediaPermission): MediaAuthorization = when (permission) {
        MediaPermission.Camera -> when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
            AVAuthorizationStatusAuthorized -> MediaAuthorization.Allowed
            AVAuthorizationStatusNotDetermined -> MediaAuthorization.NotAsked
            else -> MediaAuthorization.Denied
        }
        MediaPermission.Gallery -> when (PHPhotoLibrary.authorizationStatusForAccessLevel(PHAccessLevelReadWrite)) {
            PHAuthorizationStatusAuthorized, PHAuthorizationStatusLimited -> MediaAuthorization.Allowed
            PHAuthorizationStatusNotDetermined -> MediaAuthorization.NotAsked
            else -> MediaAuthorization.Denied
        }
    }

    override suspend fun request(permission: MediaPermission): MediaAuthorization {
        val current = authorization(permission)
        if (current != MediaAuthorization.NotAsked) return current
        suspendCancellableCoroutine<Unit> { continuation ->
            val finished = { if (continuation.isActive) continuation.resume(Unit) }
            when (permission) {
                MediaPermission.Camera -> AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { finished() }
                MediaPermission.Gallery -> PHPhotoLibrary.requestAuthorizationForAccessLevel(PHAccessLevelReadWrite) { finished() }
            }
        }
        return authorization(permission)
    }
}
