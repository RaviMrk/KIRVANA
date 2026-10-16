package com.example.kirvana.feature.entry

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.entryGraph(nav: NavHostController) {
    composable(Routes.SPLASH) {
        StubScreen(
            "S-01 Splash",
            "Continue" to {
                nav.navigate(Routes.WELCOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            },
        )
    }
    composable(Routes.WELCOME) {
        StubScreen(
            "S-02 Welcome",
            "Get started" to { nav.navigate(Routes.TOUR) },
            "Log in" to { nav.navigate(Routes.LOGIN) },
        )
    }
    composable(Routes.TOUR) {
        StubScreen(
            "S-03 Tour",
            "Skip" to { nav.navigate(Routes.CREATE_ACCOUNT) },
            "Get started" to { nav.navigate(Routes.CREATE_ACCOUNT) },
        )
    }
}
