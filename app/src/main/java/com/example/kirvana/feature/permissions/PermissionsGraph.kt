package com.example.kirvana.feature.permissions

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen
import com.example.kirvana.navigation.enterMain

fun NavGraphBuilder.permissionsGraph(nav: NavHostController) {
    composable(Routes.LOCATION) {
        LocationRoute(vm = activityPermissionsViewModel(), onDone = { nav.navigate(Routes.CONSENT) })
    }
    composable(Routes.CONSENT) {
        StubScreen("S-12 Consent", "Continue" to { nav.navigate(Routes.NOTIFICATIONS) })
    }
    composable(Routes.CONSENT_DETAIL) {
        StubScreen("Consent detail", "Back" to { nav.popBackStack(); Unit })
    }
    composable(Routes.NOTIFICATIONS) {
        StubScreen("S-13 Notifications", "Continue" to { nav.navigate(Routes.ALL_SET) })
    }
    composable(Routes.ALL_SET) {
        StubScreen(
            "S-14 All set",
            "Start heart risk check" to { nav.enterMain(MainTab.CHECK) },
            "Go to Home" to { nav.enterMain(MainTab.HOME) },
        )
    }
}
