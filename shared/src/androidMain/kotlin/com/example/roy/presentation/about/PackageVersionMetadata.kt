package com.example.roy.presentation.about

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

@Suppress("DEPRECATION")
internal fun packageVersionMetadata(context: Context): String? = try {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    val name = info.versionName?.takeIf { it.isNotBlank() }
    val build = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode.toString() else info.versionCode.toString()
    name?.let { "$it ($build)" } ?: build
} catch (_: PackageManager.NameNotFoundException) {
    null
}
