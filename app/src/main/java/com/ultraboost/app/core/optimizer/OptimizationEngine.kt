package com.ultraboost.app.core.optimizer

import com.ultraboost.app.core.data.LogRepository
import com.ultraboost.app.core.managers.BatteryManagerHelper
import com.ultraboost.app.core.managers.RamManager
import com.ultraboost.app.core.managers.StorageCleaner
import com.ultraboost.app.core.model.OptimizationActionLog
import com.ultraboost.app.core.model.OptimizationReport
import com.ultraboost.app.core.network.NetworkBooster
import com.ultraboost.app.core.root.RootManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class OptimizationEngine(
    private val ramManager: RamManager,
    private val batteryHelper: BatteryManagerHelper,
    private val storageCleaner: StorageCleaner,
    private val networkBooster: NetworkBooster,
    private val rootManager: RootManager,
    private val logRepository: LogRepository
) {

    /**
     * Ejecuta el flujo real OPTIMIZE ALL:
     * analiza -> comprueba root -> ejecuta acciones permitidas -> verifica resultados -> genera informe.
     */
    suspend fun runOptimizeAll(): OptimizationReport = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        val ramBefore = ramManager.getRamSnapshot()
        val rootStatus = rootManager.checkRootStatus()
        val actions = mutableListOf<String>()
        val limitations = mutableListOf<String>()

        // 1. Limpieza segura de caché propia de la app
        val freedCache = storageCleaner.cleanAppCache()
        actions.add("Caché interna limpiada: ${formatBytes(freedCache)} liberados.")

        // 2. Gestión prudente de RAM (solo si el uso supera el 75% o lowMemory)
        if (ramBefore.lowMemory || ramBefore.usagePercent >= 75) {
            val trimmed = ramManager.trimBackgroundApps()
            actions.add("Solicitud de cierre seguro enviada a $trimmed apps en segundo plano.")
        } else {
            actions.add("RAM estable (${ramBefore.usagePercent}%): se evitó cerrar apps innecesariamente.")
        }

        // 3. Diagnóstico real de batería
        val battery = batteryHelper.getBatterySnapshot()
        if (battery.temperatureC >= 40f) {
            limitations.add("Temperatura alta (${battery.temperatureC}°C): se prioriza estabilidad térmica.")
        } else {
            actions.add("Temperatura de batería normal (${battery.temperatureC}°C).")
        }

        // 4. Diagnóstico real de red
        val net = networkBooster.runDiagnostics(samples = 4)
        if (net.isConnected && net.pingMs != null) {
            actions.add("Red verificada: ping ${"%.1f".format(net.pingMs)} ms, jitter ${"%.1f".format(net.jitterMs ?: 0.0)} ms.")
        } else {
            limitations.add("Sin conexión activa o sin respuesta ICMP/TCP durante el diagnóstico.")
        }

        // 5. Comprobación de capacidades Root
        if (rootStatus.isRootAvailable) {
            val govs = rootManager.readAvailableGovernors()
            if (govs.isNotEmpty()) {
                actions.add("Root (${rootStatus.rootMethod}) detectado: gobernadores disponibles (${govs.joinToString(", ")}).")
            } else {
                limitations.add("Root activo, pero el kernel restringe la lectura de cpufreq.")
            }
        } else {
            limitations.add("Sin root: ajustes de kernel/CPU/GPU permanecen en modo lectura (Modo Universal).")
        }

        val ramAfter = ramManager.getRamSnapshot()
        val completed = System.currentTimeMillis()
        val deltaBytes = ramAfter.availableBytes - ramBefore.availableBytes
        val summary = buildString {
            append("Optimización verificada en ${(completed - started)} ms. ")
            if (deltaBytes > 0) {
                append("RAM disponible aumentó en ${formatBytes(deltaBytes)}.")
            } else {
                append("Memoria ya equilibrada; sin cambios destructivos aplicados.")
            }
        }

        logRepository.addLog(
            OptimizationActionLog(
                id = UUID.randomUUID().toString(),
                timestamp = completed,
                category = "OPTIMIZE ALL",
                description = summary,
                reversible = false,
                verified = true
            )
        )

        OptimizationReport(
            startedAt = started,
            completedAt = completed,
            rootUsed = rootStatus.isRootAvailable,
            ramBeforeBytes = ramBefore.availableBytes,
            ramAfterBytes = ramAfter.availableBytes,
            actionsExecuted = actions,
            limitationsNoted = limitations,
            summary = summary
        )
    }

    private fun formatBytes(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024) "${"%.2f".format(mb / 1024.0)} GB" else "${"%.1f".format(mb)} MB"
    }
}
