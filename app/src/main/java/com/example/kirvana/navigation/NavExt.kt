package com.example.kirvana.navigation

import androidx.navigation.NavHostController

/** Bottom-nav tab switch: one back stack per tab, Home at the root. */
fun NavHostController.navigateToTab(tab: MainTab) {
    navigate(tab.route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Leaves onboarding/auth for the main app. Clears the whole back stack, puts Home at the root
 * and, if [tab] is not Home, opens [tab] on top (so Back from Check returns to Home).
 */
fun NavHostController.enterMain(tab: MainTab = MainTab.HOME) {
    navigate(Routes.HOME) {
        popUpTo(graph.id) { inclusive = true }
    }
    if (tab != MainTab.HOME) {
        navigate(tab.route) { launchSingleTop = true }
    }
}

/** After sign-up/sign-in: go to Profile and drop the auth graph from the back stack. */
fun NavHostController.finishAuth() {
    navigate(Routes.PROFILE) {
        popUpTo(Routes.AUTH_GRAPH) { inclusive = true }
    }
}
