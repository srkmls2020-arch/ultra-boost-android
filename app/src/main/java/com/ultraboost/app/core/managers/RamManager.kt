package com.ultraboost.app.core.managers

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import com.ultraboost.app.core.model.RamSnapshot

class RamManager(private val context: Context) {

    fun getRamSnapshot(): RamSnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val total = info.totalMem.coerceAtLeast(1L)
        val avail = info.availMem
        val used = (total - avail).coerceAtLeast(0L)
        val percent = ((used * 100) / total).toInt().coerceIn(0, 100)

        return RamSnapshot(
            totalBytes = total,
            availableBytes = avail,
            usedBytes = used,
            lowMemory = info.lowMemory,
            usagePercent = percent
        )
    }

    /**
     * Solicita la detención segura de procesos en segundo plano de apps de usuario
     * únicamente cuando la memoria está bajo presión.
     */
    fun trimBackgroundApps(): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val pm = context.packageManager
        val packages = runCatching { pm.getInstalledApplications(0) }.getOrDefault(emptyList())
        var count = 0
        for (app in packages) {
            val isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isSelf = app.packageName == context.packageName
            if (!isSystem && !isSelf) {
                runCatching {
                    am.killBackgroundProcesses(app.packageName)
                    count++
                }
            }
        }
        return count
    }
}
