package com.polytron.kotlin_lat2

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.polytron.kotlin_lat2.views.HomeScreen
import com.polytron.kotlin_lat2.views.LEDControlScreen

@Composable
fun Navigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController = navController)}
        composable("ledcontroller") { LEDControlScreen(navController = navController) }
    }
}