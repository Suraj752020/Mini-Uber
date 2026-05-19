package com.example.projectandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.projectandroid.navigation.NavGraph
import com.example.projectandroid.ui.theme.ProjectAndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectAndroidTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // The padding is handled within the screens or NavHost if needed, 
                    // but for this app UI, screens use full size or their own padding.
                    // We'll pass it to NavGraph if we want to respect edge-to-edge in all screens,
                    // but usually, innerPadding from Scaffold is better used in a top-level Scaffold.
                    // To keep it simple, we'll just host the NavGraph.
                    NavGraph(navController = navController)
                }
            }
        }
    }
}
