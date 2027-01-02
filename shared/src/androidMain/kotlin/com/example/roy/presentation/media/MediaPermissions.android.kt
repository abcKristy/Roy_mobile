package com.example.roy.presentation.media

import android.Manifest.permission.CAMERA
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.content.Context
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CompletableDeferred

@Composable
internal actual fun rememberMediaPermissions(): MediaPermissions {
    val context = LocalContext.current.applicationContext
    val pending = remember { PermissionRequest() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        pending.complete()
    }
    DisposableEffect(pending) { onDispose { pending.cancel() } }
    return remember(context, launcher, pending) {
        val preferences = context.getSharedPreferences("media_permissions", Context.MODE_PRIVATE)
        object : MediaPermissions {
            override fun authorization(permission: MediaPermission): MediaAuthorization {
                val granted = permission.platformNames().any { context.checkSelfPermission(it) == PERMISSION_GRANTED }
                return when {
                    granted -> MediaAuthorization.Allowed
                    preferences.getBoolean(permission.name, false) -> MediaAuthorization.Denied
                    else -> MediaAuthorization.NotAsked
                }
            }

            override suspend fun request(permission: MediaPermission): MediaAuthorization {
                val current = authorization(permission)
                if (current != MediaAuthorization.NotAsked) return current
                if (pending.isActive) return current
                preferences.edit().putBoolean(permission.name, true).apply()
                pending.await { launcher.launch(permission.platformNames()) }
                return authorization(permission)
            }
        }
    }
}

private fun MediaPermission.platformNames(): Array<String> = when (this) {
    MediaPermission.Camera -> arrayOf(CAMERA)
    MediaPermission.Gallery -> when {
        Build.VERSION.SDK_INT >= 34 -> arrayOf(READ_MEDIA_IMAGES, READ_MEDIA_VISUAL_USER_SELECTED)
        Build.VERSION.SDK_INT >= 33 -> arrayOf(READ_MEDIA_IMAGES)
        else -> arrayOf(READ_EXTERNAL_STORAGE)
    }
}

private class PermissionRequest {
    private var result: CompletableDeferred<Unit>? = null
    val isActive: Boolean get() = result != null

    suspend fun await(launch: () -> Unit) {
        val deferred = CompletableDeferred<Unit>()
        result = deferred
        try {
            launch()
        } catch (_: IllegalStateException) {
            complete()
        }
        deferred.await()
    }

    fun complete() {
        val pending = result
        result = null
        pending?.complete(Unit)
    }

    fun cancel() {
        result?.cancel()
        result = null
    }
}
