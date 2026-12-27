package com.ultraboost.app.core.managers

import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.ultraboost.app.core.model.StorageSnapshot
import java.io.File

class StorageCleaner(private val context: Context) {

    fun getStorageSnapshot(): StorageSnapshot {
        val stat = StatFs(Environment.getDataDirectory().path)
        val total = (stat.blockCountLong * stat.blockSizeLong).coerceAtLeast(1L)
        val avail = stat.availableBlocksLong * stat.blockSizeLong
        val used = (total - avail).coerceAtLeast(0L)
        val percent = ((used * 100) / total).toInt().coerceIn(0, 100)
        val cacheBytes = calculateDirSize(context.cacheDir) +
            (context.externalCacheDir?.let { calculateDirSize(it) } ?: 0L)

        return StorageSnapshot(
            totalBytes = total,
            availableBytes = avail,
            usedBytes = used,
            usagePercent = percent,
            appCacheBytes = cacheBytes
        )
    }

    /**
     * Limpia únicamente la caché accesible de la propia aplicación.
     * Nunca elimina archivos personales ni datos de otras apps sin autorización.
     */
    fun cleanAppCache(): Long {
        val before = calculateDirSize(context.cacheDir) +
            (context.externalCacheDir?.let { calculateDirSize(it) } ?: 0L)
        deleteChildren(context.cacheDir)
        context.externalCacheDir?.let { deleteChildren(it) }
        val after = calculateDirSize(context.cacheDir) +
            (context.externalCacheDir?.let { calculateDirSize(it) } ?: 0L)
        return (before - after).coerceAtLeast(0L)
    }

    private fun calculateDirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        return dir.listFiles()?.sumOf { calculateDirSize(it) } ?: 0L
    }

    private fun deleteChildren(dir: File?) {
        dir?.listFiles()?.forEach { child ->
            if (child.isDirectory) deleteChildren(child)
            runCatching { child.delete() }
        }
    }
}
