package com.example.roy.presentation.about

import platform.Foundation.NSBundle

internal fun bundleVersionMetadata(): String? {
    val bundle = NSBundle.mainBundle
    val version = (bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String)?.takeIf { it.isNotBlank() }
    val build = (bundle.objectForInfoDictionaryKey("CFBundleVersion") as? String)?.takeIf { it.isNotBlank() }
    return when {
        version != null && build != null -> "$version ($build)"
        version != null -> version
        else -> build
    }
}
