package com.example.kirvana.feature.learn

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kirvana.navigation.Routes
import com.example.kirvana.navigation.StubScreen

fun NavGraphBuilder.learnGraph(nav: NavHostController) {
    composable(Routes.LEARN) {
        StubScreen(
            "S-15 Learn",
            "Open article" to { nav.navigate(Routes.article("bp-explained")) },
            "Open video" to { nav.navigate(Routes.video("gentle-exercises")) },
            "Open gallery" to { nav.navigate(Routes.gallery("heart-meals")) },
        )
    }
    composable(Routes.ARTICLE, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        StubScreen(
            "S-16 Article · ${entry.arguments?.getString("id").orEmpty()}",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
    composable(Routes.VIDEO, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        StubScreen(
            "S-17 Video · ${entry.arguments?.getString("id").orEmpty()}",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
    composable(Routes.GALLERY, arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
        StubScreen(
            "S-18 Gallery · ${entry.arguments?.getString("id").orEmpty()}",
            "Back" to {
                nav.popBackStack()
                Unit
            },
        )
    }
}
