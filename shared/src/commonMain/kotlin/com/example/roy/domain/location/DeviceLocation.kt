package com.example.roy.domain.location

import com.example.roy.domain.map.Position

/** Obtains a fix only when access is already granted; never opens permission UI. */
internal fun interface DeviceLocation {
    suspend fun locate(): DeviceLocationResult

    fun permissionStatus(): LocationPermission = LocationPermission.Unavailable
    suspend fun requestPermission(): LocationPermission = permissionStatus()
    fun openSettings() = Unit

    /** Checks access for an existing fix without requesting permission or location. */
    fun accessProblem(): DeviceLocationResult? = null
}

internal enum class LocationPermission { NotAsked, Allowed, Denied, Restricted, Unavailable }

internal sealed interface DeviceLocationResult {
    data class Located(val position: Position) : DeviceLocationResult
    data object Denied : DeviceLocationResult
    data object Restricted : DeviceLocationResult
    data object Disabled : DeviceLocationResult
    data object Unavailable : DeviceLocationResult
}
