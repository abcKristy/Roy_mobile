package com.example.roy.presentation.components.overlays

import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

@Composable
internal actual fun FullscreenDialogSystemBars(isDark: Boolean) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    DisposableEffect(window, isDark) {
        if (window == null) return@DisposableEffect onDispose {}
        val decor = window.decorView
        var restoreAppearance: (() -> Unit)? = null
        fun applyAppearance() {
            if (restoreAppearance != null) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val controller = window.insetsController ?: return
                val mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
                val previousAppearance = controller.systemBarsAppearance
                controller.setSystemBarsAppearance(if (isDark) 0 else mask, mask)
                restoreAppearance = { controller.setSystemBarsAppearance(previousAppearance, mask) }
            } else {
                @Suppress("DEPRECATION")
                val mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                @Suppress("DEPRECATION")
                val previousAppearance = decor.systemUiVisibility and mask
                @Suppress("DEPRECATION")
                decor.systemUiVisibility = (decor.systemUiVisibility and mask.inv()) or (if (isDark) 0 else mask)
                restoreAppearance = {
                    @Suppress("DEPRECATION")
                    decor.systemUiVisibility = (decor.systemUiVisibility and mask.inv()) or previousAppearance
                }
            }
        }
        val applyAfterAttach = Runnable { applyAppearance() }
        val listener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) { decor.post(applyAfterAttach) }
            override fun onViewDetachedFromWindow(view: View) = Unit
        }
        decor.addOnAttachStateChangeListener(listener)
        applyAppearance()
        if (restoreAppearance == null && decor.isAttachedToWindow) decor.post(applyAfterAttach)
        onDispose {
            decor.removeOnAttachStateChangeListener(listener)
            decor.removeCallbacks(applyAfterAttach)
            restoreAppearance?.invoke()
        }
    }
}
