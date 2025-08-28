package com.cixiidae.heterogeneous.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.cixiidae.heterogeneous.ui.screens.*

/**
 * Sealed class to define the routes for each screen in a type-safe way.
 * This prevents typos and makes the code easier to manage.
 */
sealed class Screen(val route: String) {
    object Home : Screen("home_screen")
    object CameraFinder : Screen("camera_finder_screen")
    object Calibration : Screen("calibration_screen")
    object Homogenization : Screen("homogenization_screen")
    object Rectification : Screen("rectification_screen")
    object Disparity : Screen("disparity_screen")
}

/**
 * The main navigation graph for the application.
 * It defines all the possible navigation paths and which composable to show for each path.
 * @param navController The navigation controller that manages the navigation stack.
 */
@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route // The first screen to be displayed
    ) {
        // Route for the Home Screen
        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        // Route for the Camera Finder Screen
        composable(route = Screen.CameraFinder.route) {
            CameraFinderScreen()
        }
        // Route for the Calibration Screen
        composable(route = Screen.Calibration.route) {
            CalibrationScreen()
        }
        // Route for the Homogenization Screen
        composable(route = Screen.Homogenization.route) {
            HomogenizationScreen()
        }
        // Route for the Rectification Screen
        composable(route = Screen.Rectification.route) {
            RectificationScreen()
        }
        // Route for the Disparity Screen
        composable(route = Screen.Disparity.route) {
            DisparityScreen()
        }
    }
}
