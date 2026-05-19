package com.example.projectandroid.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.projectandroid.ui.screens.*

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            AnimatedSplashScreen(onFinished = {
                navController.navigate("login") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }

        composable("login") {
            LoginScreen(onLoginClick = {
                navController.navigate("map") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        
        composable("map") {
            MapScreen(
                onSearchClick = {
                    navController.navigate("ride_selection")
                },
                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }

        composable("profile") {
            ProfileScreen(onBackClick = { navController.popBackStack() })
        }
        
        composable("ride_selection") {
            RideSelectionScreen(
                onBackClick = { navController.popBackStack() },
                onConfirmRide = { 
                    navController.navigate("fare")
                }
            )
        }
        
        composable("fare") {
            FareDisplayScreen(
                onBackClick = { navController.popBackStack() },
                onProceedClick = {
                    navController.navigate("driver")
                }
            )
        }
        
        composable("driver") {
            DriverDetailsScreen(
                onCancelClick = {
                    navController.popBackStack("map", inclusive = false)
                },
                onArrivedClick = {
                    navController.navigate("confirmation")
                }
            )
        }
        
        composable("confirmation") {
            ConfirmationScreen(onBackToHome = {
                navController.navigate("map") {
                    popUpTo("map") { inclusive = true }
                }
            })
        }
    }
}
