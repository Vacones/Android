package com.example.vacones.Navigation

/** Routes of the authenticated bottom tabs and the login flow. */
sealed class Screen(val route: String) {
    data object Gate : Screen("gate")
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Cows : Screen("cows")
    data object Analyze : Screen("analyze")
    data object History : Screen("history")
    data object Profile : Screen("profile")
    data object Settings : Screen("settings")

    companion object {
        val tabs = listOf(Home, Cows, Analyze, History, Settings)
    }
}
