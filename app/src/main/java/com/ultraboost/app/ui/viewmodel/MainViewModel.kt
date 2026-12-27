package com.ultraboost.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultraboost.app.UltraBoostApp
import com.ultraboost.app.core.gaming.GamingBoostManager
import com.ultraboost.app.core.hardware.HardwareDetector
import com.ultraboost.app.core.managers.BatteryManagerHelper
import com.ultraboost.app.core.managers.RamManager
import com.ultraboost.app.core.managers.StorageCleaner
import com.ultraboost.app.core.model.*
import com.ultraboost.app.core.network.NetworkBooster
import com.ultraboost.app.core.optimizer.OptimizationEngine
import com.ultraboost.app.core.root.RootManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UltraBoostUiState(
    val deviceInfo: DeviceInfo? = null,
    val ram: RamSnapshot? = null,
    val battery: BatterySnapshot? = null,
    val storage: StorageSnapshot? = null,
    val network: NetworkStats? = null,
    val cpuCores: List<CpuCoreFreq> = emptyList(),
    val socTempC: Float? = null,
    val rootStatus: RootStatus = RootStatus(false, false, "Comprobando...", "Desconocido"),
    val availableGovernors: List<String> = emptyList(),
    val installedGames: List<InstalledGame> = emptyList(),
    val logs: List<OptimizationActionLog> = emptyList(),
    val lastReport: OptimizationReport? = null,
    val isOptimizing: Boolean = false,
    val isTestingNetwork: Boolean = false,
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val logRepo = (application as UltraBoostApp).logRepository
    private val hardwareDetector = HardwareDetector(application)
    private val ramManager = RamManager(application)
    private val batteryHelper = BatteryManagerHelper(application)
    private val storageCleaner = StorageCleaner(application)
    val networkBooster = NetworkBooster(application)
    val gamingManager = GamingBoostManager(application)
    private val rootManager = RootManager(logRepo)
    private val engine = OptimizationEngine(
        ramManager = ramManager,
        batteryHelper = batteryHelper,
        storageCleaner = storageCleaner,
        networkBooster = networkBooster,
        rootManager = rootManager,
        logRepository = logRepo
    )

    private val _state = MutableStateFlow(UltraBoostUiState())
    val state: StateFlow<UltraBoostUiState> = _state.asStateFlow()

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            val root = rootManager.checkRootStatus()
            val govs = if (root.isRootAvailable) rootManager.readAvailableGovernors() else emptyList()
            _state.update {
                it.copy(
                    deviceInfo = hardwareDetector.detectDeviceInfo(),
                    ram = ramManager.getRamSnapshot(),
                    battery = batteryHelper.getBatterySnapshot(),
                    storage = storageCleaner.getStorageSnapshot(),
                    network = networkBooster.getQuickStatus(),
                    cpuCores = hardwareDetector.readCpuCoreFrequencies(),
                    socTempC = hardwareDetector.readSoCTemperatureC(),
                    rootStatus = root,
                    availableGovernors = govs,
                    installedGames = gamingManager.detectInstalledGames(),
                    logs = logRepo.getLogs()
                )
            }
        }
    }

    fun runOptimizeAll() {
        if (_state.value.isOptimizing) return
        viewModelScope.launch {
            _state.update { it.copy(isOptimizing = true, statusMessage = "Analizando y optimizando...") }
            val report = engine.runOptimizeAll()
            _state.update {
                it.copy(
                    isOptimizing = false,
                    lastReport = report,
                    ram = ramManager.getRamSnapshot(),
                    storage = storageCleaner.getStorageSnapshot(),
                    logs = logRepo.getLogs(),
                    statusMessage = report.summary
                )
            }
        }
    }

    fun runNetworkTest() {
        if (_state.value.isTestingNetwork) return
        viewModelScope.launch {
            _state.update { it.copy(isTestingNetwork = true) }
            val stats = networkBooster.runDiagnostics()
            _state.update { it.copy(isTestingNetwork = false, network = stats) }
        }
    }

    fun setGameProfile(packageName: String, profile: GameProfile) {
        _state.update { st ->
            st.copy(
                installedGames = st.installedGames.map {
                    if (it.packageName == packageName) it.copy(profile = profile) else it
                }
            )
        }
    }

    fun launchGameWithBoost(game: InstalledGame) {
        val dndOk = gamingManager.setDndEnabled(true)
        val launched = gamingManager.launchGame(game.packageName)
        _state.update {
            it.copy(
                statusMessage = when {
                    launched && dndOk -> "Iniciado ${game.appName} con perfil ${game.profile.label} y DND activo."
                    launched -> "Iniciado ${game.appName} con perfil ${game.profile.label} (otorga permiso DND para silenciar interrupciones)."
                    else -> "No se pudo abrir ${game.appName}."
                }
            )
        }
    }

    fun trimRamManually() {
        val closed = ramManager.trimBackgroundApps()
        _state.update {
            it.copy(
                ram = ramManager.getRamSnapshot(),
                statusMessage = "Solicitud enviada a $closed apps en segundo plano."
            )
        }
    }

    fun cleanOwnCache() {
        val freed = storageCleaner.cleanAppCache()
        _state.update {
            it.copy(
                storage = storageCleaner.getStorageSnapshot(),
                statusMessage = "Caché propia liberada: ${freed / 1024} KB."
            )
        }
    }

    fun restoreLog(entry: OptimizationActionLog) {
        viewModelScope.launch {
            val ok = rootManager.restoreLogEntry(entry)
            _state.update {
                it.copy(
                    logs = logRepo.getLogs(),
                    statusMessage = if (ok) "Valor restaurado correctamente." else "No se pudo restaurar este ajuste."
                )
            }
        }
    }

    fun clearLogs() {
        logRepo.clearLogs()
        _state.update { it.copy(logs = emptyList(), statusMessage = "Registro limpiado.") }
    }
}
