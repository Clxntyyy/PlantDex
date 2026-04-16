package com.example.plantdex.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Scan : Screen("scan")
    object PlantDetail : Screen("plant_detail/{plantId}") {
        fun createRoute(plantId: String) = "plant_detail/$plantId"
    }
    object Library : Screen("library")
    object Favorites : Screen("favorites")
    object AdminDashboard : Screen("admin_dashboard")
}