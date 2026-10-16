package com.example.kirvana.feature.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.navigation.Routes

/** HOME, CHECK, ACCOUNT placeholders. LEARN lives in learnGraph (Track D). */
@Suppress("UNUSED_PARAMETER")
fun NavGraphBuilder.mainGraph(nav: NavHostController) {
    composable(Routes.HOME) { PlaceholderTabScreen(title = MainTab.HOME.label) }
    composable(Routes.CHECK) { PlaceholderTabScreen(title = MainTab.CHECK.label) }
    composable(Routes.ACCOUNT) { PlaceholderTabScreen(title = MainTab.ACCOUNT.label) }
}
