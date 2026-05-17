package com.kutirakone.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Map : Screen("map")
    object Upload : Screen("upload")
    object Profile : Screen("profile")
    object Details : Screen("details/{scrapId}") {
        fun createRoute(scrapId: String) = "details/$scrapId"
    }
    object Request : Screen("request/{scrapId}") {
        fun createRoute(scrapId: String) = "request/$scrapId"
    }
    object MyRequests : Screen("my_requests")
}
