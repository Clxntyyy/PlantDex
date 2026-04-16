package com.example.plantdex.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.plantdex.ui.screens.SplashScreen
import com.example.plantdex.ui.screens.LoginScreen
import com.example.plantdex.ui.screens.RegisterScreen
import com.example.plantdex.ui.screens.HomeScreen
import com.example.plantdex.ui.screens.ScanScreen
import com.example.plantdex.ui.screens.PlantDetailScreen
import com.example.plantdex.ui.screens.LibraryScreen
import com.example.plantdex.ui.screens.FavoritesScreen
import com.example.plantdex.ui.screens.AdminDashboardScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            fadeIn(animationSpec = tween(400)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(400)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(400)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(400)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(400)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(400)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(400)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(400)
            )
        }
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Register.route) { RegisterScreen(navController) }
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.Scan.route) { ScanScreen(navController) }
        composable(Screen.PlantDetail.route) { backStackEntry ->
            val plantName = backStackEntry.arguments?.getString("plantId")
            PlantDetailScreen(navController, plantName)
        }
        composable(Screen.Library.route) { LibraryScreen(navController) }
        composable(Screen.Favorites.route) { FavoritesScreen(navController) }
        composable(Screen.AdminDashboard.route) { AdminDashboardScreen(navController) }
    }
}
