package com.ultraboost.app.core.root

import com.ultraboost.app.core.data.LogRepository
import com.ultraboost.app.core.model.OptimizationActionLog
import com.ultraboost.app.core.model.RootStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Integración segura y controlada con Magisk / su.
 * Nunca desactiva thermal throttling, SELinux ni protecciones del sistema.
 */
class RootManager(private val logRepository: LogRepository) {

    private val blockedPathFragments = listOf(
        "thermal",
        "selinux",
        "enforce",
        "voltage",
        "uv_mv"
    )

    suspend fun checkRootStatus(): RootStatus = withContext(Dispatchers.IO) {
        val suBinaries = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/debug_ramdisk/su",
            "/data/adb/magisk/magisk"
        )
        val hasBinary = suBinaries.any { File(it).exists() }
        val hasMagisk = File("/data/adb/magisk").exists() ||
            runExec("which magisk")?.contains("magisk") == true

        val uid = if (hasBinary) runSuCommand("id -u")?.trim() else null
        val rootAvailable = uid == "0"

        val seLinux = runExec("getenforce")?.trim()?.ifEmpty { "Desconocido" } ?: "Enforcing/Restringido"

        RootStatus(
            isRootAvailable = rootAvailable,
            hasMagisk = hasMagisk,
            rootMethod = when {
                rootAvailable && hasMagisk -> "Magisk"
                rootAvailable -> "su genérico"
                else -> "Sin root (Modo Universal)"
            },
            seLinuxMode = seLinux
        )
    }

    suspend fun readAvailableGovernors(): List<String> = withContext(Dispatchers.IO) {
        val raw = runSuCommand("cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_available_governors")
            ?: runCatching {
                File("/sys/devices/system/cpu/cpu0/cpufreq/scaling_available_governors").readText()
            }.getOrNull()
        raw?.trim()?.split(Regex("\\s+"))?.filter { it.isNotBlank() } ?: emptyList()
    }

    suspend fun readKernelParam(path: String): String? = withContext(Dispatchers.IO) {
        if (!path.startsWith("/sys/") && !path.startsWith("/proc/")) return@withContext null
        runSuCommand("cat $path")?.trim()
    }

    /**
     * Aplica un cambio reversible únicamente sobre rutas seguras (no térmicas ni de seguridad).
     */
    suspend fun writeSafeKernelParam(
        path: String,
        newValue: String,
        category: String,
        description: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (blockedPathFragments.any { path.lowercase().contains(it) }) {
            logRepository.addLog(
                OptimizationActionLog(
                    id = UUID.randomUUID().toString(),
                    timestamp = System.currentTimeMillis(),
                    category = category,
                    description = "BLOQUEADO por seguridad: $description ($path)",
                    reversible = false,
                    verified = false
                )
            )
            return@withContext false
        }

        val previous = readKernelParam(path)
        if (previous == null) return@withContext false

        runSuCommand("printf '%s' '$newValue' > '$path'")
        val verifiedValue = readKernelParam(path)
        val success = verifiedValue == newValue

        logRepository.addLog(
            OptimizationActionLog(
                id = UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                category = category,
                description = description,
                previousValue = previous,
                newValue = verifiedValue ?: newValue,
                targetPath = path,
                reversible = success,
                verified = success
            )
        )
        success
    }

    suspend fun restoreLogEntry(entry: OptimizationActionLog): Boolean = withContext(Dispatchers.IO) {
        if (!entry.reversible || entry.targetPath == null || entry.previousValue == null) return@withContext false
        runSuCommand("printf '%s' '${entry.previousValue}' > '${entry.targetPath}'")
        val current = readKernelParam(entry.targetPath)
        val restored = current == entry.previousValue
        logRepository.addLog(
            OptimizationActionLog(
                id = UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                category = "RESTAURACIÓN",
                description = "Restaurado ${entry.targetPath} a ${entry.previousValue}",
                previousValue = entry.newValue,
                newValue = current,
                targetPath = entry.targetPath,
                reversible = false,
                verified = restored
            )
        )
        restored
    }

    private fun runSuCommand(command: String): String? = runCatching {
        val process = ProcessBuilder("su", "-c", command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        val exit = process.waitFor()
        if (exit == 0) output else null
    }.getOrNull()

    private fun runExec(command: String): String? = runCatching {
        val process = ProcessBuilder("sh", "-c", command)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        process.waitFor()
        output
    }.getOrNull()
}
