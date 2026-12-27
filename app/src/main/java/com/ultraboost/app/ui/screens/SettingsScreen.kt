package com.ultraboost.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraboost.app.core.model.OptimizationActionLog
import com.ultraboost.app.ui.theme.*
import com.ultraboost.app.ui.viewmodel.UltraBoostUiState

@Composable
fun SettingsScreen(
    state: UltraBoostUiState,
    onRestore: (OptimizationActionLog) -> Unit,
    onClearLogs: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("AJUSTES • ROOT • REGISTRO", style = MaterialTheme.typography.headlineLarge, color = UbPrimary)
        Spacer(Modifier.height(10.dp))

        Card(colors = CardDefaults.cardColors(containerColor = UbSurface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Estado Root: ${state.rootStatus.rootMethod}", style = MaterialTheme.typography.titleMedium)
                Text("Magisk detectado: ${if (state.rootStatus.hasMagisk) "Sí" else "No"}", style = MaterialTheme.typography.bodyMedium)
                Text("SELinux: ${state.rootStatus.seLinuxMode} (no se modifica)", style = MaterialTheme.typography.bodyMedium)
                Text("Seguridad térmica: Siempre activa", style = MaterialTheme.typography.bodyMedium, color = UbSuccess)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Historial de operaciones", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = onClearLogs) { Text("Limpiar") }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.logs, key = { it.id }) { entry ->
                Card(colors = CardDefaults.cardColors(containerColor = UbSurface), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(entry.category, style = MaterialTheme.typography.labelSmall, color = UbPrimary)
                        Text(entry.description, style = MaterialTheme.typography.bodyMedium)
                        if (entry.reversible) {
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(onClick = { onRestore(entry) }) {
                                Text("Restaurar valor original")
                            }
                        }
                    }
                }
            }
        }
    }
}
