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
fun HardwareScreen(state: UltraBoostUiState, onRefresh: () -> Unit) {
    val dev = state.deviceInfo
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("CPU & GPU MANAGER", style = MaterialTheme.typography.headlineLarge, color = UbPrimary)
        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = UbSurface),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Dispositivo: ${dev?.manufacturer} ${dev?.model}", style = MaterialTheme.typography.titleMedium)
                Text("OEM: ${dev?.oemFamily}", style = MaterialTheme.typography.bodyMedium)
                Text("Android: ${dev?.androidVersion} (API ${dev?.apiLevel})", style = MaterialTheme.typography.bodyMedium)
                Text("Kernel: ${dev?.kernelVersion}", style = MaterialTheme.typography.bodyMedium)
                Text("SoC / CPU: ${dev?.cpuHardware} (${dev?.cpuCores} núcleos)", style = MaterialTheme.typography.bodyMedium)
                Text("GPU: ${dev?.gpuInfo}", style = MaterialTheme.typography.bodyMedium)
                Text("Pantalla: ${dev?.refreshRateHz?.toInt() ?: 60} Hz", style = MaterialTheme.typography.bodyMedium)
                Text("Estado térmico: ${dev?.thermalStatus}", style = MaterialTheme.typography.bodyMedium)
                state.socTempC?.let {
                    Text("Temperatura SoC: ${"%.1f".format(it)} °C", style = MaterialTheme.typography.bodyMedium, color = UbWarning)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Frecuencias por núcleo", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))

        state.cpuCores.forEach { core ->
            Card(
                colors = CardDefaults.cardColors(containerColor = UbSurface),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("CPU ${core.coreIndex}", style = MaterialTheme.typography.titleMedium)
                    val mhz = if (core.currentKhz > 0) "${core.currentKhz / 1000} MHz" else "Restringido"
                    Text("$mhz • ${core.governor}", style = MaterialTheme.typography.bodyMedium, color = UbPrimary)
                }
            }
        }

        if (state.availableGovernors.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Gobernadores disponibles (Root): ${state.availableGovernors.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = UbSuccess
            )
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
            Text("Refrescar sensores")
        }
    }
}
