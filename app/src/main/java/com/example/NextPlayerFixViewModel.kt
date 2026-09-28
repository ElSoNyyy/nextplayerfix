package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import com.elsony.nextplayerfix.FixConfig
import com.elsony.nextplayerfix.ModuleStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LogEntry(
    val timestamp: String,
    val level: String,
    val message: String
)

data class NextPlayerUiState(
    val isLsposedActive: Boolean = false,
    val isNextPlayerInstalled: Boolean = false,
    val nextPlayerVersion: String = "",
    val isLsposedManagerInstalled: Boolean = false,
    val config: FixConfig = FixConfig(),
    val logs: List<LogEntry> = emptyList(),
    val selectedTab: Int = 0,
    val statusMessage: String? = null
)

class NextPlayerFixViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(NextPlayerUiState())
    val uiState: StateFlow<NextPlayerUiState> = _uiState.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        loadInitialState()
    }

    fun loadInitialState() {
        val context = getApplication<Application>()
        val prefs = context.getSharedPreferences(FixConfig.PREFS_NAME, Context.MODE_PRIVATE)
        val loadedConfig = FixConfig.fromPreferences(prefs)

        val isActive = ModuleStatus.isModuleActive()
        val nextPlayerInfo = checkPackage(context, "dev.anilbeesetti.nextplayer")
            ?: checkPackage(context, "com.anilbeesetti.nextplayer")
        val isLsposedInstalled = checkPackage(context, "org.lsposed.manager") != null

        val initialLogs = mutableListOf<LogEntry>()
        val now = timeFormat.format(Date())
        initialLogs.add(LogEntry(now, "INFO", "NextPlayer Fix Manager started"))
        initialLogs.add(
            LogEntry(
                now,
                if (isActive) "SUCCESS" else "WARN",
                if (isActive) "LSPosed Hook is ACTIVE and confirmed operational"
                else "LSPosed Hook inactive or pending module activation"
            )
        )
        if (nextPlayerInfo != null) {
            initialLogs.add(LogEntry(now, "INFO", "Detected Next Player v${nextPlayerInfo.first}"))
        } else {
            initialLogs.add(LogEntry(now, "WARN", "Next Player is not currently installed on device"))
        }

        _uiState.value = _uiState.value.copy(
            isLsposedActive = isActive,
            isNextPlayerInstalled = nextPlayerInfo != null,
            nextPlayerVersion = nextPlayerInfo?.first ?: "Not installed",
            isLsposedManagerInstalled = isLsposedInstalled,
            config = loadedConfig,
            logs = initialLogs
        )
    }

    fun selectTab(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun updateConfig(newConfig: FixConfig) {
        val context = getApplication<Application>()
        FixConfig.saveToPreferences(context, newConfig)
        _uiState.value = _uiState.value.copy(config = newConfig)
        addLog("CONFIG", "Settings updated and synced to cross-process provider")
    }

    fun resetToDefaults() {
        val defaultConfig = FixConfig()
        updateConfig(defaultConfig)
        addLog("INFO", "Restored all tweaks to recommended defaults")
        _uiState.value = _uiState.value.copy(statusMessage = "Settings restored to defaults")
    }

    fun clearStatusMessage() {
        _uiState.value = _uiState.value.copy(statusMessage = null)
    }

    fun refreshStatus() {
        val context = getApplication<Application>()
        val isActive = ModuleStatus.isModuleActive()
        val nextPlayerInfo = checkPackage(context, "dev.anilbeesetti.nextplayer")
            ?: checkPackage(context, "com.anilbeesetti.nextplayer")
        val isLsposedInstalled = checkPackage(context, "org.lsposed.manager") != null

        _uiState.value = _uiState.value.copy(
            isLsposedActive = isActive,
            isNextPlayerInstalled = nextPlayerInfo != null,
            nextPlayerVersion = nextPlayerInfo?.first ?: "Not installed",
            isLsposedManagerInstalled = isLsposedInstalled,
            statusMessage = "Status refreshed"
        )
        addLog("CHECK", "Status refreshed: LSPosed active = $isActive, Target = ${nextPlayerInfo?.first ?: "none"}")
    }

    fun triggerSelfTest() {
        val isActive = ModuleStatus.isModuleActive()
        if (isActive) {
            addLog("SUCCESS", "Hook verification test PASSED! Module is correctly hooked by LSPosed")
            _uiState.value = _uiState.value.copy(
                isLsposedActive = true,
                statusMessage = "Self-Test Succeeded: Hook is active!"
            )
        } else {
            addLog("WARN", "Hook verification test: Inactive. Please check LSPosed Manager > Modules > NextPlayer Fix")
            _uiState.value = _uiState.value.copy(
                statusMessage = "Self-Test: Module is not active in LSPosed yet"
            )
        }
    }

    fun clearLogs() {
        _uiState.value = _uiState.value.copy(logs = emptyList())
    }

    fun openNextPlayer(context: Context) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("dev.anilbeesetti.nextplayer")
            ?: context.packageManager.getLaunchIntentForPackage("com.anilbeesetti.nextplayer")
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            try {
                val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=dev.anilbeesetti.nextplayer"))
                marketIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(marketIntent)
            } catch (e: Exception) {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/anilbeesetti/nextplayer"))
                browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(browserIntent)
            }
        }
    }

    fun openLsposedManager(context: Context) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage("org.lsposed.manager")
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/LSPosed/LSPosed/releases"))
            browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(browserIntent)
        }
    }

    private fun addLog(level: String, message: String) {
        val now = timeFormat.format(Date())
        val newEntry = LogEntry(now, level, message)
        val currentList = _uiState.value.logs.takeLast(99)
        _uiState.value = _uiState.value.copy(logs = currentList + newEntry)
    }

    private fun checkPackage(context: Context, packageName: String): Pair<String, Int>? {
        return try {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val info = pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
                Pair(info.versionName ?: "Unknown", info.versionCode)
            } else {
                @Suppress("DEPRECATION")
                val info = pm.getPackageInfo(packageName, 0)
                Pair(info.versionName ?: "Unknown", info.versionCode)
            }
        } catch (e: Exception) {
            null
        }
    }
}
