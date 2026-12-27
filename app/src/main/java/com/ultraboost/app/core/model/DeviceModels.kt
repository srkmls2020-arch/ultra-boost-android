package com.ultraboost.app.core.model

data class DeviceInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val oemFamily: String,
    val androidVersion: String,
    val apiLevel: Int,
    val kernelVersion: String,
    val abiList: List<String>,
    val cpuHardware: String,
    val cpuCores: Int,
    val gpuInfo: String,
    val refreshRateHz: Float,
    val totalRamBytes: Long,
    val totalStorageBytes: Long,
    val thermalStatus: String,
    val capabilities: List<String>
)

data class RamSnapshot(
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val lowMemory: Boolean,
    val usagePercent: Int
)

data class CpuCoreFreq(
    val coreIndex: Int,
    val currentKhz: Long,
    val minKhz: Long,
    val maxKhz: Long,
    val governor: String
)

data class BatterySnapshot(
    val levelPercent: Int,
    val isCharging: Boolean,
    val temperatureC: Float,
    val voltageMv: Int,
    val health: String,
    val technology: String
)

data class StorageSnapshot(
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val usagePercent: Int,
    val appCacheBytes: Long
)

data class NetworkStats(
    val isConnected: Boolean,
    val transportType: String,
    val wifiSsid: String?,
    val linkSpeedMbps: Int?,
    val dnsServers: List<String>,
    val pingMs: Double?,
    val jitterMs: Double?,
    val packetLossPercent: Double?,
    val bufferbloatGrade: String,
    val lastTestedAt: Long
)

data class RootStatus(
    val isRootAvailable: Boolean,
    val hasMagisk: Boolean,
    val rootMethod: String,
    val seLinuxMode: String
)

enum class GameProfile(val label: String, val description: String) {
    BALANCED("BALANCED", "Equilibrio entre rendimiento y batería"),
    PERFORMANCE("PERFORMANCE", "Prioridad al rendimiento y baja latencia"),
    EXTREME("EXTREME", "Máxima prioridad permitida por el hardware")
}

data class InstalledGame(
    val packageName: String,
    val appName: String,
    val profile: GameProfile = GameProfile.BALANCED,
    val isActive: Boolean = false
)

data class OptimizationActionLog(
    val id: String,
    val timestamp: Long,
    val category: String,
    val description: String,
    val previousValue: String? = null,
    val newValue: String? = null,
    val targetPath: String? = null,
    val reversible: Boolean = false,
    val verified: Boolean = true
)

data class OptimizationReport(
    val startedAt: Long,
    val completedAt: Long,
    val rootUsed: Boolean,
    val ramBeforeBytes: Long,
    val ramAfterBytes: Long,
    val actionsExecuted: List<String>,
    val limitationsNoted: List<String>,
    val summary: String
)
