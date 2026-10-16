package com.example.kirvana.feature.entry

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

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
        StubScreen("S-03 Tour", "Get started" to { nav.navigate(Routes.CREATE_ACCOUNT) })
    }
}
