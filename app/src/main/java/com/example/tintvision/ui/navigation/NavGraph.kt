package com.example.tintvision.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tintvision.ui.screens.*
import com.example.tintvision.ui.viewmodel.TintAnalysisViewModel

@Composable
fun NavGraph() {
    val nav = rememberNavController()
    val context = LocalContext.current

    val prefs = remember(context) {
        context.getSharedPreferences("tintvision_prefs", Context.MODE_PRIVATE)
    }
    val isOnboardingCompleted = remember(prefs) {
        prefs.getBoolean("onboarding_completed", false)
    }

    // Shared ViewModel لتقاسم الصورة والتحليل وإدارة السجل
    val analysisViewModel: TintAnalysisViewModel = viewModel()

    NavHost(navController = nav, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                val nextRoute = if (isOnboardingCompleted) Routes.HOME else Routes.ONBOARDING
                nav.navigate(nextRoute) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinished = {
                prefs.edit().putBoolean("onboarding_completed", true).apply()
                nav.navigate(Routes.HOME) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            })
        }

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = analysisViewModel,
                onStartAnalysis = { nav.navigate(Routes.CAPTURE) },
                onImageSelectedFromGallery = { nav.navigate(Routes.ANALYZING) },
                onNavigateToHistory = { nav.navigate(Routes.HISTORY) },
                onNavigateToStatistics = { nav.navigate(Routes.STATISTICS) },
                onNavigateToCompare = { nav.navigate(Routes.COMPARE) },
                onNavigateToAssistant = { nav.navigate(Routes.ASSISTANT) },
                onNavigateToSettings = { nav.navigate(Routes.SETTINGS) },
                onNavigateToLastResult = { nav.navigate(Routes.RESULT) }
            )
        }

        composable(Routes.CAPTURE) {
            CaptureScreen(
                viewModel = analysisViewModel,
                onImageCaptured = {
                    nav.navigate(Routes.ANALYZING)
                },
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.ANALYZING) {
            AnalyzingScreen(
                viewModel = analysisViewModel,
                onAnalysisComplete = {
                    nav.navigate(Routes.RESULT) {
                        popUpTo(Routes.CAPTURE) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.RESULT) {
            ResultScreen(
                viewModel = analysisViewModel,
                onAnalyzeAnother = {
                    nav.navigate(Routes.CAPTURE) {
                        popUpTo(Routes.HOME)
                    }
                },
                onSaveToHistory = {
                    nav.navigate(Routes.HISTORY) {
                        popUpTo(Routes.HOME)
                    }
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                viewModel = analysisViewModel,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.STATISTICS) {
            StatisticsScreen(
                viewModel = analysisViewModel,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.COMPARE) {
            CompareScreen(
                viewModel = analysisViewModel,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = analysisViewModel,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.ASSISTANT) {
            AiAssistantScreen(
                onBack = { nav.popBackStack() }
            )
        }
    }
}