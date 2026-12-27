package com.ultraboost.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Inicio", Icons.Default.Speed)
    data object Gaming : Screen("gaming", "Gaming", Icons.Default.SportsEsports)
    data object Network : Screen("network", "Red", Icons.Default.NetworkCheck)
    data object Hardware : Screen("hardware", "CPU/GPU", Icons.Default.Memory)
    data object Managers : Screen("managers", "Gestor", Icons.Default.Build)
    data object Settings : Screen("settings", "Ajustes", Icons.Default.Settings)

    companion object {
        val items = listOf(Dashboard, Gaming, Network, Hardware, Managers, Settings)
    }
}
