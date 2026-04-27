package com.zli164.urguide

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zli164.urguide.ui.screens.DetailScreen
import com.zli164.urguide.ui.screens.HomeScreen
import com.zli164.urguide.ui.screens.InfoScreen
import com.zli164.urguide.ui.screens.LegalScreen
import com.zli164.urguide.ui.screens.ListScreen
import com.zli164.urguide.ui.screens.SettingsScreen

enum class Screen(val route: String) {
    Home("home"),
    ApiA_List("list"),
    ApiB_Detail("detail/{placeId}"),
    Settings("settings"),
    Info("info"),
    Legal("legal")
}

@Composable
fun URTourApp(viewModel: MainViewModel) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(navController, viewModel = viewModel)
            }
            composable("list") {
                ListScreen(navController, viewModel = viewModel)
            }
            composable(
                route = "detail/{placeName}",
                arguments = listOf(navArgument("placeName") { type = NavType.StringType })
            ) { backStackEntry ->
                val name = backStackEntry.arguments?.getString("placeName")
                DetailScreen(navController, viewModel = viewModel, placeName = name)
            }

            composable(Screen.Settings.route) { SettingsScreen(navController,viewModel = viewModel ) }
            composable(Screen.Legal.route) { LegalScreen(navController) }
            composable(Screen.Info.route) { InfoScreen(navController) }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        Screen.Home to R.string.nav_home,
        Screen.ApiA_List to R.string.nav_places,
        Screen.Settings to R.string.nav_settings
    )

    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { (screen, stringResId) ->
            NavigationBarItem(
                icon = { /* TODO */ },
                label = { Text(stringResource(stringResId)) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}