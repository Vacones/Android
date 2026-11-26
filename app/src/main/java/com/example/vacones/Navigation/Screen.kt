package com.example.vacones.Navigation

/** Routes of the authenticated bottom tabs, the login flow and the first-run setup. */
sealed class Screen(val route: String) {
    data object Gate : Screen("gate")
    data object Tutorial : Screen("tutorial")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Setup : Screen("setup")
    data object Ranch : Screen("ranch")
    data object Invitations : Screen("invitations")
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
