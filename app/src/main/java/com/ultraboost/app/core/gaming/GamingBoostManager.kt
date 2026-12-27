package com.ultraboost.app.core.gaming

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import com.ultraboost.app.core.model.GameProfile
import com.ultraboost.app.core.model.InstalledGame

class GamingBoostManager(private val context: Context) {

    fun detectInstalledGames(): List<InstalledGame> {
        val pm = context.packageManager
        val apps = runCatching { pm.getInstalledApplications(0) }.getOrDefault(emptyList())
        val games = mutableListOf<InstalledGame>()

        for (app in apps) {
            val isGame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                app.category == ApplicationInfo.CATEGORY_GAME
            } else {
                @Suppress("DEPRECATION")
                (app.flags and ApplicationInfo.FLAG_IS_GAME) != 0
            }
            if (isGame) {
                val label = pm.getApplicationLabel(app).toString()
                games.add(
                    InstalledGame(
                        packageName = app.packageName,
                        appName = label,
                        profile = GameProfile.BALANCED,
                        isActive = false
                    )
                )
            }
        }
        return games.sortedBy { it.appName.lowercase() }
    }

    fun hasDndPermission(): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return nm.isNotificationPolicyAccessGranted
    }

    /**
     * Activa o desactiva el modo No Molestar si el usuario otorgó el permiso.
     */
    fun setDndEnabled(enabled: Boolean): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!nm.isNotificationPolicyAccessGranted) return false
        nm.setInterruptionFilter(
            if (enabled) NotificationManager.INTERRUPTION_FILTER_PRIORITY
            else NotificationManager.INTERRUPTION_FILTER_ALL
        )
        return true
    }

    fun launchGame(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        context.startActivity(intent)
        return true
    }
}
