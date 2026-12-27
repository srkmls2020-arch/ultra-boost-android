package com.ultraboost.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ultraboost.app.ui.navigation.Screen
import com.ultraboost.app.ui.screens.*
import com.ultraboost.app.ui.theme.UbBg
import com.ultraboost.app.ui.theme.UbPrimary
import com.ultraboost.app.ui.theme.UbSurface
import com.ultraboost.app.ui.theme.UltraBoostTheme
import com.ultraboost.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UltraBoostTheme {
                UltraBoostRootApp()
            }
        }
    }
}

@Composable
fun UltraBoostRootApp(vm: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by vm.state.collectAsState()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        containerColor = UbBg,
        bottomBar = {
            NavigationBar(containerColor = UbSurface) {
                Screen.items.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Dashboard.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = UbPrimary,
                            selectedTextColor = UbPrimary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(state = state, onOptimizeAll = vm::runOptimizeAll, onRefresh = vm::refreshAll)
            }
            composable(Screen.Gaming.route) {
                GamingScreen(
                    state = state,
                    onSelectProfile = vm::setGameProfile,
                    onLaunchGame = vm::launchGameWithBoost
                )
            }
            composable(Screen.Network.route) {
                NetworkScreen(
                    state = state,
                    recommendedDns = vm.networkBooster.recommendedDnsServers(),
                    onRunTest = vm::runNetworkTest
                )
            }
            composable(Screen.Hardware.route) {
                HardwareScreen(state = state, onRefresh = vm::refreshAll)
            }
            composable(Screen.Managers.route) {
                ManagersScreen(
                    state = state,
                    onTrimRam = vm::trimRamManually,
                    onCleanCache = vm::cleanOwnCache
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    state = state,
                    onRestore = vm::restoreLog,
                    onClearLogs = vm::clearLogs
                )
            }
        }
    }
}
