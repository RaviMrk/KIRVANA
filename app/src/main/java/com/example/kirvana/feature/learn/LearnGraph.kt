package com.example.kirvana.feature.learn

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

private val idArgument = listOf(navArgument("id") { type = NavType.StringType })

fun NavGraphBuilder.learnGraph(nav: NavHostController) {
    val back: () -> Unit = { nav.popBackStack() }

    composable(Routes.LEARN) {
        LearnRoute(onOpen = { item -> nav.navigate(routeFor(item)) })
    }

    // ARTICLE: replaced in Task 20
    composable(Routes.ARTICLE, arguments = idArgument) { entry ->
        StubScreen("Article ${entry.arguments?.getString("id")}", "Back" to back)
    }

    // VIDEO: replaced in Task 21
    composable(Routes.VIDEO, arguments = idArgument) { entry ->
        StubScreen("Video ${entry.arguments?.getString("id")}", "Back" to back)
    }

    // GALLERY: replaced in Task 22
    composable(Routes.GALLERY, arguments = idArgument) { entry ->
        StubScreen("Gallery ${entry.arguments?.getString("id")}", "Back" to back)
    }
}
