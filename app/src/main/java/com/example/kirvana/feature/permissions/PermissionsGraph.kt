package com.example.kirvana.feature.permissions

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        StubScreen(
            "S-11 Location",
            "Allow location" to { nav.navigate(Routes.CONSENT) },
            "Enter ZIP code instead" to { nav.navigate(Routes.CONSENT) },
            "Not now" to { nav.navigate(Routes.CONSENT) },
        )
    }
    composable(Routes.CONSENT) {
        StubScreen(
            "S-12 Your privacy",
            "Continue" to { nav.navigate(Routes.NOTIFICATIONS) },
            "Learn more" to { nav.navigate(Routes.consentDetail("hipaa")) },
        )
    }
    composable(
        route = Routes.CONSENT_DETAIL,
        arguments = listOf(navArgument("item") { type = NavType.StringType }),
    ) { entry ->
        val item = entry.arguments?.getString("item").orEmpty()
        StubScreen(
            "S-12 Learn more · $item",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
    composable(Routes.NOTIFICATIONS) {
        StubScreen(
            "S-13 Notifications",
            "Allow notifications" to { nav.navigate(Routes.ALL_SET) },
            "Maybe later" to { nav.navigate(Routes.ALL_SET) },
        )
    }
    composable(Routes.ALL_SET) {
        StubScreen(
            "S-14 All set",
            "Start heart risk check" to { nav.enterMain(MainTab.CHECK) },
            "Go to Home" to { nav.enterMain(MainTab.HOME) },
        )
    }
}
