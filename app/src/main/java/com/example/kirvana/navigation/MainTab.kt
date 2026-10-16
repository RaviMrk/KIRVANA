package com.example.kirvana.navigation

/** Bottom-nav destinations. Icons (home, monitor_heart, local_library, person) are resolved in KBottomNav. */
enum class MainTab(val route: String, val label: String) {
    HOME(Routes.HOME, "Home"),
    CHECK(Routes.CHECK, "Check"),
    LEARN(Routes.LEARN, "Learn"),
    ACCOUNT(Routes.ACCOUNT, "Account");

    companion object {
        /** The tab whose route equals [route], or null for every non-tab destination. */
        fun fromRoute(route: String?): MainTab? = entries.firstOrNull { it.route == route }
    }
}
