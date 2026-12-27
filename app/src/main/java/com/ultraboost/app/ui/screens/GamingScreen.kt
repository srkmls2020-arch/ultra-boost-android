package com.ultraboost.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraboost.app.core.model.GameProfile
import com.ultraboost.app.core.model.InstalledGame
import com.ultraboost.app.ui.theme.*
import com.ultraboost.app.ui.viewmodel.UltraBoostUiState

@Composable
fun GamingScreen(
    state: UltraBoostUiState,
    onSelectProfile: (String, GameProfile) -> Unit,
    onLaunchGame: (InstalledGame) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("EXTREME GAMING BOOST", style = MaterialTheme.typography.headlineLarge, color = UbPrimary)
        Text(
            "Perfiles reales sin promesas de FPS artificiales. Estado térmico: ${state.deviceInfo?.thermalStatus ?: "N/A"}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))

        if (state.installedGames.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = UbSurface), modifier = Modifier.fillMaxWidth()) {
                Text(
                    "No se detectaron apps clasificadas como juegos en este dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.installedGames, key = { it.packageName }) { game ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = UbSurface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(game.appName, style = MaterialTheme.typography.titleMedium)
                            Text(game.packageName, style = MaterialTheme.typography.labelSmall)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GameProfile.entries.forEach { profile ->
                                    FilterChip(
                                        selected = game.profile == profile,
                                        onClick = { onSelectProfile(game.packageName, profile) },
                                        label = { Text(profile.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { onLaunchGame(game) },
                                colors = ButtonDefaults.buttonColors(containerColor = UbPrimary, contentColor = UbBg),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Lanzar con ${game.profile.label}")
                            }
                        }
                    }
                }
            }
        }
    }
}
