package com.tanuh.phq9.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tanuh.phq9.presentation.history.HistoryScreen
import com.tanuh.phq9.presentation.login.LoginScreen
import com.tanuh.phq9.presentation.signup.SignupScreen
import com.tanuh.phq9.presentation.phq9.Phq9Screen

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                },
                onSignupSuccess = {
                    navController.navigate(Screen.Phq9.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Phq9.route) {
            Phq9Screen(navController = navController)
        }
        composable(
            route = Screen.Result.route,
            arguments = listOf(
                androidx.navigation.navArgument("score") { type = androidx.navigation.NavType.IntType },
                androidx.navigation.navArgument("category") { type = androidx.navigation.NavType.StringType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val category = backStackEntry.arguments?.getString("category") ?: ""
            com.tanuh.phq9.presentation.result.ResultScreen(
                navController = navController,
                score = score,
                category = category
            )
        }
        composable(Screen.History.route) {
            HistoryScreen(navController = navController)
        }
        // Result screen is currently handled via History, but if we wanted a dedicated one:
        /*
        composable(
            route = Screen.Result.route,
            arguments = listOf(navArgument("submissionId") { type = NavType.StringType })
        ) {
            ResultScreen(navController = navController)
        }
        */
    }
}
