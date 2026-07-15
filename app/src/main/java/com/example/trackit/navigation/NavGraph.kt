package com.example.trackit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.trackit.ui.components.AddEditScreen
import com.example.trackit.ui.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoutes {
    @Serializable
    object HomeScreen : NavRoutes()

    @Serializable
    data class AddEditScreen(val applicationId: String? = null) : NavRoutes()
}

@Composable
fun MainNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavRoutes.HomeScreen) {
        composable<NavRoutes.HomeScreen> {
            HomeScreen(
                onAddApplication = {
                    navController.navigate(NavRoutes.AddEditScreen())
                },
                onEditApplication = { id ->
                    navController.navigate(NavRoutes.AddEditScreen(applicationId = id))
                }
            )
        }
        composable<NavRoutes.AddEditScreen> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.AddEditScreen>()
            AddEditScreen(
                applicationId = route.applicationId,
                onNavigateBack  = { navController.popBackStack() }
            )
        }
    }
}