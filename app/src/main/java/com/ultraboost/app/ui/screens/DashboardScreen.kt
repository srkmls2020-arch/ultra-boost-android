package com.ultraboost.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultraboost.app.ui.theme.*
import com.ultraboost.app.ui.viewmodel.UltraBoostUiState

@Composable
fun DashboardScreen(
    state: UltraBoostUiState,
    onOptimizeAll: () -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ULTRA BOOST", style = MaterialTheme.typography.headlineLarge, color = UbPrimary)
        Text(
            text = state.deviceInfo?.let { "${it.oemFamily} • ${it.model}" } ?: "Detectando hardware...",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(UbPrimary.copy(alpha = 0.25f), UbSurfaceAlt))),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onOptimizeAll,
                enabled = !state.isOptimizing,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = UbPrimary, contentColor = UbBg),
                modifier = Modifier.size(144.dp)
            ) {
                if (state.isOptimizing) {
                    CircularProgressIndicator(color = UbBg, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
                } else {
                    Text(
                        text = "OPTIMIZE\nALL",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        state.statusMessage?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium, color = UbSuccess)
        }

        Spacer(Modifier.height(20.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("RAM", "${state.ram?.usagePercent ?: 0}%", Modifier.weight(1f))
            MetricCard("Batería", "${state.battery?.levelPercent ?: 0}%", Modifier.weight(1f))
            MetricCard("Temp", "${state.battery?.temperatureC ?: 0f}°C", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Almac.", "${state.storage?.usagePercent ?: 0}%", Modifier.weight(1f))
            MetricCard("Red", state.network?.transportType ?: "N/A", Modifier.weight(1f))
            MetricCard("Root", if (state.rootStatus.isRootAvailable) "Activo" else "No", Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        state.lastReport?.let { report ->
            Card(
                colors = CardDefaults.cardColors(containerColor = UbSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Último Informe Verificado", style = MaterialTheme.typography.titleMedium, color = UbPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(report.summary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    report.actionsExecuted.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyMedium)
                    }
                    report.limitationsNoted.forEach {
                        Text("⚠ $it", style = MaterialTheme.typography.bodyMedium, color = UbWarning)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
            Text("Actualizar estado del sistema")
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = UbSurface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = UbTextPrimary)
        }
    }
}
