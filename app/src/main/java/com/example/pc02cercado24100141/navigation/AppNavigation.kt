package com.example.pc02cercado24100141.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pc02cercado24100141.data.repository.FirebaseRepository
import com.example.pc02cercado24100141.ui.screens.ConversionScreen
import com.example.pc02cercado24100141.ui.screens.LoginScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val startDestination = if (FirebaseRepository.isUserLoggedIn()) "conversion" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("conversion") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("conversion") {
            ConversionScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("conversion") { inclusive = true }
                    }
                }
            )
        }
    }
}
