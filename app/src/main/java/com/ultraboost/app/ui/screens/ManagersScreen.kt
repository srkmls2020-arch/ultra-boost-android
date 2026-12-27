package com.ultraboost.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultraboost.app.ui.theme.*
import com.ultraboost.app.ui.viewmodel.UltraBoostUiState

@Composable
fun ManagersScreen(
    state: UltraBoostUiState,
    onTrimRam: () -> Unit,
    onCleanCache: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("RAM • BATERÍA • ALMACENAMIENTO", style = MaterialTheme.typography.headlineLarge, color = UbPrimary)

        // RAM
        Card(colors = CardDefaults.cardColors(containerColor = UbSurface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("RAM Manager", style = MaterialTheme.typography.titleMedium, color = UbPrimary)
                val ram = state.ram
                Text("Uso: ${ram?.usagePercent ?: 0}% (${formatMb(ram?.usedBytes ?: 0)} / ${formatMb(ram?.totalBytes ?: 0)})", style = MaterialTheme.typography.bodyMedium)
                Text("Disponible: ${formatMb(ram?.availableBytes ?: 0)}", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onTrimRam, colors = ButtonDefaults.buttonColors(containerColor = UbPrimary, contentColor = UbBg)) {
                    Text("Cerrar apps en 2º plano (seguro)")
                }
            }
        }

        // Battery
        Card(colors = CardDefaults.cardColors(containerColor = UbSurface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Battery Optimizer", style = MaterialTheme.typography.titleMedium, color = UbPrimary)
                val bat = state.battery
                Text("Nivel: ${bat?.levelPercent ?: 0}% • ${if (bat?.isCharging == true) "Cargando" else "En descarga"}", style = MaterialTheme.typography.bodyMedium)
                Text("Temperatura: ${bat?.temperatureC ?: 0f} °C • Voltaje: ${bat?.voltageMv ?: 0} mV", style = MaterialTheme.typography.bodyMedium)
                Text("Salud: ${bat?.health ?: "Desconocida"} • Tecnología: ${bat?.technology ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Storage
        Card(colors = CardDefaults.cardColors(containerColor = UbSurface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Storage Cleaner", style = MaterialTheme.typography.titleMedium, color = UbPrimary)
                val st = state.storage
                Text("Uso: ${st?.usagePercent ?: 0}% (${formatGb(st?.usedBytes ?: 0)} / ${formatGb(st?.totalBytes ?: 0)})", style = MaterialTheme.typography.bodyMedium)
                Text("Caché propia de la app: ${(st?.appCacheBytes ?: 0) / 1024} KB", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onCleanCache, colors = ButtonDefaults.buttonColors(containerColor = UbPrimary, contentColor = UbBg)) {
                    Text("Limpiar caché segura")
                }
            }
        }
    }
}

private fun formatMb(bytes: Long): String = "${bytes / (1024 * 1024)} MB"
private fun formatGb(bytes: Long): String = "${"%.1f".format(bytes / (1024.0 * 1024.0 * 1024.0))} GB"
