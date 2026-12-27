package com.ultraboost.app.core.data

import android.content.Context
import com.ultraboost.app.core.model.OptimizationActionLog
import org.json.JSONArray
import org.json.JSONObject

class LogRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ultra_boost_logs", Context.MODE_PRIVATE)
    private val keyLogs = "action_logs"

    @Synchronized
    fun addLog(entry: OptimizationActionLog) {
        val current = getLogs().toMutableList()
        current.add(0, entry)
        val trimmed = current.take(150)
        saveLogs(trimmed)
    }

    @Synchronized
    fun getLogs(): List<OptimizationActionLog> {
        val raw = prefs.getString(keyLogs, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<OptimizationActionLog>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                OptimizationActionLog(
                    id = obj.getString("id"),
                    timestamp = obj.getLong("timestamp"),
                    category = obj.getString("category"),
                    description = obj.getString("description"),
                    previousValue = obj.optString("previousValue").ifEmpty { null },
                    newValue = obj.optString("newValue").ifEmpty { null },
                    targetPath = obj.optString("targetPath").ifEmpty { null },
                    reversible = obj.optBoolean("reversible", false),
                    verified = obj.optBoolean("verified", true)
                )
            )
        }
        return list
    }

    @Synchronized
    fun clearLogs() {
        prefs.edit().remove(keyLogs).apply()
    }

    private fun saveLogs(logs: List<OptimizationActionLog>) {
        val arr = JSONArray()
        for (entry in logs) {
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("timestamp", entry.timestamp)
                    put("category", entry.category)
                    put("description", entry.description)
                    put("previousValue", entry.previousValue ?: "")
                    put("newValue", entry.newValue ?: "")
                    put("targetPath", entry.targetPath ?: "")
                    put("reversible", entry.reversible)
                    put("verified", entry.verified)
                }
            )
        }
        prefs.edit().putString(keyLogs, arr.toString()).apply()
    }
}
