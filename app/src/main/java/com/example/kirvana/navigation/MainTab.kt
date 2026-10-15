package com.example.kirvana.navigation

/** Bottom-nav destinations. Icons are resolved in KBottomNav: home, monitor_heart, local_library, person. */
enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    CHECK("check", "Check"),
    LEARN("learn", "Learn"),
    ACCOUNT("account", "Account"),
}
