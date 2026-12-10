package com.example.projectandroid.navigation
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.projectandroid.ui.screens.AnimatedSplashScreen
import com.example.projectandroid.ui.screens.ConfirmationScreen
import com.example.projectandroid.ui.screens.DriverDetailsScreen
import com.example.projectandroid.ui.screens.FareDisplayScreen
import com.example.projectandroid.ui.screens.LoginScreen
import com.example.projectandroid.ui.screens.MapScreen
import com.example.projectandroid.ui.screens.ProfileScreen
import com.example.projectandroid.ui.screens.RentalScreen
import com.example.projectandroid.ui.screens.RentalConfirmationScreen
import com.example.projectandroid.ui.screens.RideSelectionScreen
import com.example.projectandroid.ui.screens.SignUpScreen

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
            LoginScreen(
                onLoginClick = {
                    navController.navigate("map") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate("signup")
                }
            )
        }
        
        composable("signup") {
            SignUpScreen(
                onBackClick = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate("map") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        
        composable("map") {
            MapScreen(
                onSearchClick = {
                    navController.navigate("ride_selection")
                },
                onProfileClick = {
                    navController.navigate("profile")
                },
                onRentalClick = {
                    navController.navigate("rentals")
                }
            )
        }

        composable("rentals") {
            RentalScreen(
                onBackClick = { navController.popBackStack() },
                onBookClick = { vehicle ->
                    navController.navigate("rental_confirmation/${vehicle.id}")
                }
            )
        }
        
        composable("rental_confirmation/{vehicleId}") { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId") ?: "1"
            RentalConfirmationScreen(
                vehicleId = vehicleId,
                onBackClick = { navController.popBackStack() },
                onConfirmClick = {
                    // Navigate to final success screen, using the existing ConfirmationScreen
                    navController.navigate("confirmation") {
                        popUpTo("map") { inclusive = false }
                    }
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
