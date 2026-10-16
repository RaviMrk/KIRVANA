package com.example.kirvana.feature.permissions

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        LocationRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.CONSENT) { launchSingleTop = true } })
    }
    composable(Routes.CONSENT) {
        val vm: ConsentViewModel = viewModel(factory = ConsentViewModel.Factory)
        ConsentRoute(
            vm = vm,
            onBack = { nav.popBackStack() },
            onLearnMore = { item -> nav.navigate(Routes.consentDetail(item.routeArg)) { launchSingleTop = true } },
            onContinue = { nav.navigate(Routes.NOTIFICATIONS) { launchSingleTop = true } },
        )
    }
    composable(
        route = Routes.CONSENT_DETAIL,
        arguments = listOf(navArgument("item") { type = NavType.StringType }),
    ) { entry ->
        ConsentDetailScreen(
            item = ConsentItem.fromRouteArg(entry.arguments?.getString("item")),
            onBack = { nav.popBackStack() },
        )
    }
    composable(Routes.NOTIFICATIONS) {
        NotificationsRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.ALL_SET) { launchSingleTop = true } })
    }
    composable(Routes.ALL_SET) {
        val vm: AllSetViewModel = viewModel(factory = AllSetViewModel.Factory)
        AllSetRoute(
            vm = vm,
            onStartCheck = { nav.enterMain(MainTab.CHECK) },
            onGoHome = { nav.enterMain(MainTab.HOME) },
        )
    }
}
