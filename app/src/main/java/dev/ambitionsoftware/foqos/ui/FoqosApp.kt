package dev.ambitionsoftware.foqos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.ambitionsoftware.foqos.ui.screens.*
import dev.ambitionsoftware.foqos.ui.viewmodel.MainViewModel
import dev.ambitionsoftware.foqos.util.NFCManager

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Foqos")
    object Settings : Screen("settings", "Settings")
    object ProfileDetail : Screen("profile_detail/{profileId}", "Profile") {
        fun createRoute(profileId: String) = "profile_detail/$profileId"
    }
    object CreateProfile : Screen("create_profile", "Create Profile")
    object QRScanner : Screen("qr_scanner", "Scan QR Code")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoqosApp(
    viewModel: MainViewModel,
    nfcManager: NFCManager
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Home.route } == true,
                    onClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )

                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Settings.route } == true,
                    onClick = {
                        navController.navigate(Screen.Settings.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onCreateProfile = { navController.navigate(Screen.CreateProfile.route) },
                    onProfileClick = { profileId ->
                        navController.navigate(Screen.ProfileDetail.createRoute(profileId))
                    },
                    onScanQR = { navController.navigate(Screen.QRScanner.route) }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(nfcManager = nfcManager)
            }

            composable(Screen.ProfileDetail.route) { backStackEntry ->
                val profileId = backStackEntry.arguments?.getString("profileId")
                if (profileId != null) {
                    ProfileDetailScreen(
                        viewModel = viewModel,
                        profileId = profileId,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }

            composable(Screen.CreateProfile.route) {
                CreateProfileScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.QRScanner.route) {
                QRScannerScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
