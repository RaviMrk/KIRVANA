package com.example.kirvana.feature.profile

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.profileGraph(nav: NavHostController) {
    composable(Routes.PROFILE) {
        StubScreen(
            "S-10 Profile",
            "Finish profile" to { nav.navigate(Routes.LOCATION) },
        )
    }
}
