package com.ultraboost.app.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import com.ultraboost.app.core.model.NetworkStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs

class NetworkBooster(private val context: Context) {

    fun getQuickStatus(): NetworkStats {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(network)
        val isConnected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

        val transport = when {
            caps == null -> "Sin conexión"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Datos móviles"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Otro"
        }

        val dnsServers = cm.getLinkProperties(network)?.dnsServers
            ?.mapNotNull { it.hostAddress }
            ?: emptyList()

        val linkSpeed = if (transport == "Wi-Fi") {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            runCatching { wm.connectionInfo?.linkSpeed }.getOrNull()?.takeIf { it > 0 }
        } else null

        return NetworkStats(
            isConnected = isConnected,
            transportType = transport,
            wifiSsid = null,
            linkSpeedMbps = linkSpeed,
            dnsServers = dnsServers,
            pingMs = null,
            jitterMs = null,
            packetLossPercent = null,
            bufferbloatGrade = "Sin medir",
            lastTestedAt = 0L
        )
    }

    /**
     * Mide latencia real TCP (puerto 443), jitter y pérdida de paquetes contra un servidor DNS fiable.
     * No promete que cambiar DNS reduzca el ping de los videojuegos.
     */
    suspend fun runDiagnostics(host: String = "1.1.1.1", samples: Int = 8): NetworkStats =
        withContext(Dispatchers.IO) {
            val base = getQuickStatus()
            if (!base.isConnected) {
                return@withContext base.copy(lastTestedAt = System.currentTimeMillis())
            }

            val rtts = mutableListOf<Double>()
            var lost = 0

            repeat(samples) {
                val startNs = System.nanoTime()
                val ok = runCatching {
                    Socket().use { socket ->
                        socket.connect(InetSocketAddress(host, 443), 1500)
                    }
                }.isSuccess
                if (ok) {
                    val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0
                    rtts.add(elapsedMs)
                } else {
                    lost++
                }
            }

            val avgPing = if (rtts.isNotEmpty()) rtts.average() else null
            val jitter = if (rtts.size >= 2) {
                rtts.zipWithNext { a, b -> abs(b - a) }.average()
            } else null
            val lossPct = (lost * 100.0) / samples

            val grade = when {
                avgPing == null -> "Error"
                jitter != null && jitter < 5.0 && lossPct == 0.0 -> "A (Muy estable)"
                jitter != null && jitter < 15.0 && lossPct < 5.0 -> "B (Estable)"
                jitter != null && jitter < 30.0 -> "C (Moderado)"
                else -> "D (Inestable / posible bufferbloat)"
            }

            base.copy(
                pingMs = avgPing,
                jitterMs = jitter,
                packetLossPercent = lossPct,
                bufferbloatGrade = grade,
                lastTestedAt = System.currentTimeMillis()
            )
        }

    fun recommendedDnsServers(): List<Pair<String, String>> = listOf(
        "Cloudflare (baja latencia DNS)" to "1.1.1.1 / 1.0.0.1",
        "Google Public DNS" to "8.8.8.8 / 8.8.4.4",
        "Quad9 (seguridad)" to "9.9.9.9 / 149.112.112.112"
    )
}
