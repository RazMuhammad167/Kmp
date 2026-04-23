package com.example.kmp

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kmp.screens.DashboardScreen
import com.example.kmp.screens.OnboardingScreen
import com.example.kmp.screens.SettingsScreen
import com.example.kmp.screens.SplashScreen
import com.example.kmp.theme.LuminaTheme

@Composable
fun App() {
    LuminaTheme {
        val vm: LightingViewModel = viewModel { LightingViewModel() }

        AnimatedContent(
            targetState    = vm.currentScreen,
            transitionSpec = {
                when (targetState) {
                    Screen.SPLASH      ->
                        fadeIn(tween(400)) togetherWith fadeOut(tween(300))
                    Screen.ONBOARDING  ->
                        (slideInHorizontally(tween(450)) { it } + fadeIn(tween(450))) togetherWith
                        (slideOutHorizontally(tween(350)) { -it } + fadeOut(tween(350)))
                    Screen.DASHBOARD   ->
                        (slideInVertically(tween(500)) { it } + fadeIn(tween(500))) togetherWith
                        fadeOut(tween(350))
                    Screen.SETTINGS    ->
                        (slideInHorizontally(tween(400)) { it } + fadeIn(tween(400))) togetherWith
                        (slideOutHorizontally(tween(350)) { -it/3 } + fadeOut(tween(300)))
                }
            },
            label = "screen_transition"
        ) { screen ->
            when (screen) {
                Screen.SPLASH      -> SplashScreen(vm)
                Screen.ONBOARDING  -> OnboardingScreen(vm)
                Screen.DASHBOARD   -> DashboardScreen(vm)
                Screen.SETTINGS    -> SettingsScreen(vm)
            }
        }
    }
}