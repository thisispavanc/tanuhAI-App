package com.tanuh.phq9.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Phq9 : Screen("phq9")
    object Result : Screen("result/{score}/{category}") {
        fun createRoute(score: Int, category: String) = "result/$score/$category"
    }
    object History : Screen("history")
}
