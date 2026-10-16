package com.example.kirvana.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kirvana.feature.auth.authGraph
import com.example.kirvana.feature.entry.entryGraph
import com.example.kirvana.feature.learn.learnGraph
import com.example.kirvana.feature.main.mainGraph
import com.example.kirvana.feature.permissions.permissionsGraph
import com.example.kirvana.feature.profile.profileGraph
import com.example.kirvana.ui.components.KBottomNav
import com.example.kirvana.ui.theme.KColors

/** Screens call `LocalSnackbarHostState.current.showSnackbar("Saved to your list")`. */
val LocalSnackbarHostState: ProvidableCompositionLocal<SnackbarHostState> =
    staticCompositionLocalOf { error("LocalSnackbarHostState not provided; wrap content in KirvanaRoot") }

internal const val BOTTOM_NAV_TAG = "kirvana_bottom_nav"

@Composable
fun KirvanaRoot(navController: NavHostController = rememberNavController()) {
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = MainTab.fromRoute(backStackEntry?.destination?.route)

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            containerColor = KColors.ScreenBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    // With no bottom bar, keep the snackbar above the gesture/nav bar.
                    modifier = if (currentTab == null) Modifier.navigationBarsPadding() else Modifier,
                )
            },
            bottomBar = {
                if (currentTab != null) {
                    KBottomNav(
                        current = currentTab,
                        onSelect = { tab -> navController.navigateToTab(tab) },
                        modifier = Modifier.testTag(BOTTOM_NAV_TAG),
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                entryGraph(navController)
                authGraph(navController)
                profileGraph(navController)
                permissionsGraph(navController)
                mainGraph(navController)
                learnGraph(navController)
            }
        }
    }
}
