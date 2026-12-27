package com.ultraboost.app.core.hardware

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.view.Display
import com.ultraboost.app.core.model.CpuCoreFreq
import com.ultraboost.app.core.model.DeviceInfo
import java.io.File

class HardwareDetector(private val context: Context) {

    fun detectDeviceInfo(): DeviceInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.blockCountLong * stat.blockSizeLong

        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val refreshRate = display?.refreshRate ?: 60f

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val thermalStatus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Normal"
                PowerManager.THERMAL_STATUS_LIGHT -> "Ligera"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderada"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severa"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Crítica"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergencia"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Apagado térmico"
                else -> "Desconocida"
            }
        } else {
            "API < 29 (limitada)"
        }

        val oemFamily = detectOemFamily(Build.MANUFACTURER, Build.BRAND)
        val capabilities = buildList {
            if (refreshRate >= 90f) add("Pantalla alta tasa (${refreshRate.toInt()} Hz)")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) add("Thermal API")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add("Game Mode API")
            add("Multi-core (${Runtime.getRuntime().availableProcessors()} núcleos)")
        }

        return DeviceInfo(
            manufacturer = Build.MANUFACTURER,
            brand = Build.BRAND,
            model = Build.MODEL,
            device = Build.DEVICE,
            oemFamily = oemFamily,
            androidVersion = Build.VERSION.RELEASE,
            apiLevel = Build.VERSION.SDK_INT,
            kernelVersion = readKernelVersion(),
            abiList = Build.SUPPORTED_ABIS.toList(),
            cpuHardware = readCpuHardware(),
            cpuCores = Runtime.getRuntime().availableProcessors(),
            gpuInfo = readGpuInfo(),
            refreshRateHz = refreshRate,
            totalRamBytes = memInfo.totalMem,
            totalStorageBytes = totalStorage,
            thermalStatus = thermalStatus,
            capabilities = capabilities
        )
    }

    fun readCpuCoreFrequencies(): List<CpuCoreFreq> {
        val cores = Runtime.getRuntime().availableProcessors()
        return (0 until cores).map { idx ->
            val base = "/sys/devices/system/cpu/cpu$idx/cpufreq"
            CpuCoreFreq(
                coreIndex = idx,
                currentKhz = readLongFile("$base/scaling_cur_freq"),
                minKhz = readLongFile("$base/scaling_min_freq"),
                maxKhz = readLongFile("$base/scaling_max_freq"),
                governor = readStringFile("$base/scaling_governor") ?: "restringido"
            )
        }
    }

    fun readSoCTemperatureC(): Float? {
        val zoneDir = File("/sys/class/thermal")
        val zones = zoneDir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: return null
        for (zone in zones) {
            val type = readStringFile("${zone.absolutePath}/type")?.lowercase() ?: continue
            if (type.contains("cpu") || type.contains("soc") || type.contains("tsens") || type.contains("ap")) {
                val raw = readLongFile("${zone.absolutePath}/temp")
                if (raw > 0) {
                    return if (raw > 1000) raw / 1000f else raw.toFloat()
                }
            }
        }
        return null
    }

    private fun detectOemFamily(manufacturer: String, brand: String): String {
        val key = "$manufacturer $brand".lowercase()
        return when {
            "samsung" in key -> "Samsung (One UI)"
            "xiaomi" in key || "redmi" in key || "poco" in key -> "Xiaomi / Redmi / POCO (HyperOS/MIUI)"
            "huawei" in key -> "Huawei (EMUI/HarmonyOS)"
            "honor" in key -> "Honor (MagicOS)"
            "motorola" in key -> "Motorola (MyUX)"
            "oppo" in key -> "OPPO (ColorOS)"
            "realme" in key -> "Realme (Realme UI)"
            "vivo" in key -> "Vivo (FuntouchOS/OriginOS)"
            "google" in key || "pixel" in key -> "Google Pixel (Stock)"
            "oneplus" in key -> "OnePlus (OxygenOS)"
            else -> "Android genérico ($manufacturer)"
        }
    }

    private fun readKernelVersion(): String {
        return System.getProperty("os.version")
            ?: readStringFile("/proc/version")?.take(80)
            ?: "Desconocido"
    }

    private fun readCpuHardware(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val soc = "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}".trim()
            if (soc.isNotBlank() && !soc.contains("unknown", true)) return soc
        }
        val cpuInfo = runCatching { File("/proc/cpuinfo").readLines() }.getOrDefault(emptyList())
        val hwLine = cpuInfo.firstOrNull { it.startsWith("Hardware") }
        return hwLine?.substringAfter(":")?.trim() ?: Build.HARDWARE
    }

    private fun readGpuInfo(): String {
        val candidates = listOf(
            "/sys/class/kgsl/kgsl-3d0/gpu_model",
            "/sys/devices/platform/mali/gpuinfo"
        )
        for (path in candidates) {
            val v = readStringFile(path)
            if (!v.isNullOrBlank()) return v
        }
        return "Detectable vía OpenGL/Vulkan"
    }

    private fun readStringFile(path: String): String? =
        runCatching { File(path).takeIf { it.canRead() }?.readText()?.trim() }.getOrNull()

    private fun readLongFile(path: String): Long =
        readStringFile(path)?.toLongOrNull() ?: -1L
}
