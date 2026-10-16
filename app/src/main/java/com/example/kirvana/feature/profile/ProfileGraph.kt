package com.example.kirvana.feature.profile

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes

fun NavGraphBuilder.profileGraph(nav: NavHostController) {
    composable(Routes.PROFILE) {
        val vm: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
        ProfileRoute(
            vm = vm,
            onExit = { nav.popBackStack() },
            onFinished = { nav.navigate(Routes.LOCATION) { launchSingleTop = true } },
        )
    }
}
