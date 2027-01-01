package com.example.roy.push

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PushPermissionRequestTest {
    @Test
    fun repeatedTapAndLifecycleRefreshDoNotLaunchAnotherDialog() {
        var requests = 0
        val runtime = PushRuntime("test-installation", "android") { requests++ }
        runtime.requestPermission()
        runtime.updateAuthorization(PushAuthorization.NotAsked)
        runtime.requestPermission()
        assertEquals(1, requests)
        assertTrue(runtime.isRequestingPermission.value)
        runtime.updateAuthorization(PushAuthorization.Denied)
        assertTrue(runtime.isRequestingPermission.value)
        runtime.completePermissionRequest()
        assertFalse(runtime.isRequestingPermission.value)
        runtime.requestPermission()
        assertEquals(1, requests)
    }

    @Test
    fun denialRequiresSeparateExplicitSettingsAction() {
        var requests = 0
        var settings = 0
        val runtime = PushRuntime("test-installation", "ios", openAuthorizationSettings = { settings++ }) {
            requests++
        }
        runtime.updateAuthorization(PushAuthorization.Denied)
        runtime.requestPermission()
        assertEquals(0, requests)
        assertEquals(0, settings)
        assertFalse(runtime.isRequestingPermission.value)
        runtime.openSettings()
        assertEquals(1, settings)
    }

    @Test
    fun failedLaunchUnlocksAndExplicitRetryCanRequest() {
        var requests = 0
        val runtime = PushRuntime("test-installation", "android") {
            requests++
            if (requests == 1) throw IllegalStateException("No resumed activity")
        }
        runtime.requestPermission()
        assertFalse(runtime.isRequestingPermission.value)
        runtime.requestPermission()
        assertEquals(2, requests)
        assertTrue(runtime.isRequestingPermission.value)
        runtime.completePermissionRequest()
        assertFalse(runtime.isRequestingPermission.value)
    }

    @Test
    fun settingsCannotOpenOverAnOutstandingPermissionDialog() {
        var settings = 0
        val runtime = PushRuntime("test-installation", "android", openAuthorizationSettings = { settings++ }) {}
        runtime.requestPermission()
        runtime.openSettings()
        assertEquals(0, settings)
        runtime.updateAuthorization(PushAuthorization.Allowed)
        runtime.completePermissionRequest()
        runtime.requestPermission()
        assertFalse(runtime.isRequestingPermission.value)
    }
}
