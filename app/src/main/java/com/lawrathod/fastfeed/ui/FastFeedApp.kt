package com.lawrathod.fastfeed.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lawrathod.fastfeed.ui.config.ConfigScreen
import com.lawrathod.fastfeed.ui.home.HomeScreen
import com.lawrathod.fastfeed.ui.permissions.PermissionsScreen
import com.lawrathod.fastfeed.ui.stats.StatsScreen

@Composable
fun FastFeedApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("config") { ConfigScreen(navController) }
        composable("stats") { StatsScreen(navController) }
        composable("permissions") { PermissionsScreen(navController) }
    }
}
