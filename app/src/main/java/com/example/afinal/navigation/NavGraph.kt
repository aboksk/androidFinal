package com.example.afinal.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.afinal.ui.add.AddExpenseScreen
import com.example.afinal.ui.add.AddExpenseViewModel
import com.example.afinal.ui.home.HomeScreen
import com.example.afinal.ui.home.HomeViewModel
import com.example.afinal.ui.stats.StatsScreen
import com.example.afinal.ui.stats.StatsViewModel

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Add : Screen("add")
    object Stats : Screen("stats")
    object Settings : Screen("settings")
    object ManageCategories : Screen("manage_categories")
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {
        
        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                onAddExpenseClick = { navController.navigate(Screen.Add.route) },
                onStatsClick = { navController.navigate(Screen.Stats.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onExpenseClick = { id -> navController.navigate("${Screen.Add.route}?expenseId=$id") }
            )
        }

        composable(
            route = "${Screen.Add.route}?expenseId={expenseId}",
            arguments = listOf(
                androidx.navigation.navArgument("expenseId") {
                    type = androidx.navigation.NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            val viewModel: AddExpenseViewModel = hiltViewModel()
            AddExpenseScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }

        composable(Screen.Stats.route) {
            val viewModel: StatsViewModel = hiltViewModel()
            StatsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            val viewModel: com.example.afinal.ui.settings.SettingsViewModel = hiltViewModel()
            com.example.afinal.ui.settings.SettingsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onManageCategoriesClick = { navController.navigate(Screen.ManageCategories.route) }
            )
        }

        composable(Screen.ManageCategories.route) {
            val viewModel: com.example.afinal.ui.settings.CategoryViewModel = hiltViewModel()
            com.example.afinal.ui.settings.ManageCategoriesScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
