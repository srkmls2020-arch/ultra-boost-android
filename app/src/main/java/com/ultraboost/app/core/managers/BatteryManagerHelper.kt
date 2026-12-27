package com.ultraboost.app.core.managers

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.ultraboost.app.core.model.BatterySnapshot

class BatteryManagerHelper(private val context: Context) {

    fun getBatterySnapshot(): BatterySnapshot {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else 0

        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val tempRaw = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempRaw / 10f
        val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Li-ion"

        val health = when (intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Buena"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Sobrecalentamiento"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degradada"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Sobrevoltaje"
            BatteryManager.BATTERY_HEALTH_COLD -> "Fría"
            else -> "Desconocida"
        }

        return BatterySnapshot(
            levelPercent = percent,
            isCharging = isCharging,
            temperatureC = tempC,
            voltageMv = voltageMv,
            health = health,
            technology = tech
        )
    }

    fun getRecommendations(snapshot: BatterySnapshot): List<String> = buildList {
        if (snapshot.temperatureC >= 40f) {
            add("Temperatura elevada (${snapshot.temperatureC}°C): evita cargar mientras juegas.")
        }
        if (snapshot.levelPercent < 20 && !snapshot.isCharging) {
            add("Nivel bajo (${snapshot.levelPercent}%): activa el ahorro de batería o reduce el brillo.")
        }
        add("Usa frecuencia adaptativa de pantalla cuando no estés jugando.")
        add("Restringe en segundo plano las apps que no requieran notificaciones instantáneas.")
    }
}
