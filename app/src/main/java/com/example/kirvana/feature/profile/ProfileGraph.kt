package com.example.kirvana.feature.profile

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.Routes

fun NavGraphBuilder.profileGraph(nav: NavHostController) {
    composable(Routes.PROFILE) {
        val context = LocalContext.current
        val vm: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
        ProfileRoute(
            vm = vm,
            onExit = {
                // After finishAuth() Profile is the back-stack root: Back from step 1 leaves the app.
                if (nav.previousBackStackEntry != null) nav.popBackStack() else context.findActivity()?.finish()
            },
            canExitFromTopBar = nav.previousBackStackEntry != null,
            onFinished = { nav.navigate(Routes.LOCATION) { launchSingleTop = true } },
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
