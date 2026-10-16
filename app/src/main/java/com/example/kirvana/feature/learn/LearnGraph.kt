package com.example.kirvana.feature.learn

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.Routes

private val idArgument = listOf(navArgument("id") { type = NavType.StringType })

fun NavGraphBuilder.learnGraph(nav: NavHostController) {
    val back: () -> Unit = { nav.popBackStack() }

    composable(Routes.LEARN) {
        LearnRoute(onOpen = { item -> nav.navigate(routeFor(item)) { launchSingleTop = true } })
    }

    composable(Routes.ARTICLE, arguments = idArgument) {
        // No launchSingleTop here: related article -> article is the same destination and would reuse the entry.
        ArticleRoute(onBack = back, onOpen = { item -> nav.navigate(routeFor(item)) })
    }

    composable(Routes.VIDEO, arguments = idArgument) {
        VideoRoute(onBack = back)
    }

    composable(Routes.GALLERY, arguments = idArgument) {
        GalleryRoute(onBack = back)
    }
}
