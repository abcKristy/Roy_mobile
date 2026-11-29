package com.example.roy.presentation.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.roy.presentation.theme.RoyTheme

@Preview
@Composable
private fun NearbyLight() = RoyTheme(darkTheme = false) { OnboardingView(OnboardingViewState(step = 0)) {} }

@Preview
@Composable
private fun NearbyDark() = RoyTheme(darkTheme = true) { OnboardingView(OnboardingViewState(step = 0)) {} }

@Preview
@Composable
private fun ChatLight() = RoyTheme(darkTheme = false) { OnboardingView(OnboardingViewState(step = 1)) {} }

@Preview
@Composable
private fun ChatDark() = RoyTheme(darkTheme = true) { OnboardingView(OnboardingViewState(step = 1)) {} }

@Preview
@Composable
private fun PointLight() = RoyTheme(darkTheme = false) { OnboardingView(OnboardingViewState(step = 2)) {} }

@Preview
@Composable
private fun PointDark() = RoyTheme(darkTheme = true) { OnboardingView(OnboardingViewState(step = 2)) {} }
