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
fun NetworkScreen(
    state: UltraBoostUiState,
    recommendedDns: List<Pair<String, String>>,
    onRunTest: () -> Unit
) {
    val net = state.network
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("NETWORK BOOSTER", style = MaterialTheme.typography.headlineLarge, color = UbPrimary)
        Text("Diagnóstico real de latencia, jitter y pérdida de paquetes.", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onRunTest,
            enabled = !state.isTestingNetwork,
            colors = ButtonDefaults.buttonColors(containerColor = UbPrimary, contentColor = UbBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (state.isTestingNetwork) "Midiendo latencia..." else "Ejecutar diagnóstico de red")
        }
        Spacer(Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = UbSurface),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Transporte: ${net?.transportType ?: "Desconocido"}", style = MaterialTheme.typography.titleMedium)
                net?.linkSpeedMbps?.let { Text("Velocidad enlace Wi-Fi: $it Mbps", style = MaterialTheme.typography.bodyMedium) }
                Text("Ping promedio: ${net?.pingMs?.let { "%.1f ms".format(it) } ?: "Sin medir"}", style = MaterialTheme.typography.bodyMedium)
                Text("Jitter: ${net?.jitterMs?.let { "%.1f ms".format(it) } ?: "Sin medir"}", style = MaterialTheme.typography.bodyMedium)
                Text("Pérdida de paquetes: ${net?.packetLossPercent?.let { "%.1f%%".format(it) } ?: "Sin medir"}", style = MaterialTheme.typography.bodyMedium)
                Text("Estabilidad / Bufferbloat: ${net?.bufferbloatGrade ?: "Sin medir"}", style = MaterialTheme.typography.bodyMedium)
                Text("DNS actual: ${net?.dnsServers?.joinToString().orEmpty().ifEmpty { "No disponible" }}", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("DNS recomendados (informativo)", style = MaterialTheme.typography.titleMedium)
        Text(
            "Nota: cambiar DNS mejora resolución de nombres, pero no garantiza reducir el ping dentro de videojuegos.",
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(Modifier.height(8.dp))
        recommendedDns.forEach { (name, ips) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = UbSurface),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium)
                    Text(ips, style = MaterialTheme.typography.bodyMedium, color = UbPrimary)
                }
            }
        }
    }
}
