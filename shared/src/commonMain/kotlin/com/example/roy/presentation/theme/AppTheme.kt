package com.example.roy.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalAppColors = compositionLocalOf<AppColors> { error("AppTheme is required") }
private val LocalAppTypography = staticCompositionLocalOf<AppTypography> { error("AppTheme is required") }
private val LocalAppDimensions = staticCompositionLocalOf<AppDimensions> { error("AppTheme is required") }
private val LocalAppDarkTheme = compositionLocalOf<Boolean> { error("AppTheme is required") }
private val defaultDimensions = AppDimensions()

object AppTheme {
    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalAppDarkTheme.current

    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current

    val typography: AppTypography
        @Composable @ReadOnlyComposable get() = LocalAppTypography.current

    val dimensions: AppDimensions
        @Composable @ReadOnlyComposable get() = LocalAppDimensions.current
}

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) AppDarkColors else AppLightColors
    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalAppTypography provides rememberAppTypography(),
        LocalAppDimensions provides defaultDimensions,
        LocalAppDarkTheme provides darkTheme,
        content = content,
    )
}
