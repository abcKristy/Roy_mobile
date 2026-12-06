package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.AppTheme

@Preview
@Composable
private fun NearbyLight() = AppTheme(darkTheme = false) { OnboardingView(OnboardingViewState(step = 0)) {} }

@Preview
@Composable
private fun NearbyDark() = AppTheme(darkTheme = true) { OnboardingView(OnboardingViewState(step = 0)) {} }

@Preview
@Composable
private fun ChatLight() = AppTheme(darkTheme = false) { OnboardingView(OnboardingViewState(step = 1)) {} }

@Preview
@Composable
private fun ChatDark() = AppTheme(darkTheme = true) { OnboardingView(OnboardingViewState(step = 1)) {} }

@Preview
@Composable
private fun PointLight() = AppTheme(darkTheme = false) { OnboardingView(OnboardingViewState(step = 2)) {} }

@Preview
@Composable
private fun PointDark() = AppTheme(darkTheme = true) { OnboardingView(OnboardingViewState(step = 2)) {} }
