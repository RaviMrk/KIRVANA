package com.example.kirvana.feature.entry

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes

fun NavGraphBuilder.entryGraph(nav: NavHostController) {
    composable(Routes.SPLASH) {
        SplashScreen(
            onFinished = {
                nav.navigate(Routes.WELCOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
    composable(Routes.WELCOME) {
        WelcomeScreen(
            onGetStarted = { nav.navigate(Routes.TOUR) },
            onLogIn = { nav.navigate(Routes.LOGIN) },
        )
    }
    composable(Routes.TOUR) {
        // viewModel() inside TourRoute is scoped to this back-stack entry (SavedStateHandle provided by it).
        TourRoute(
            onSkip = { nav.navigate(Routes.CREATE_ACCOUNT) { launchSingleTop = true } },
            onDone = { nav.navigate(Routes.CREATE_ACCOUNT) { launchSingleTop = true } },
        )
    }
}
