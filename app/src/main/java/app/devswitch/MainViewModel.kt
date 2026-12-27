// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.devswitch.privilege.RootGrant
import app.devswitch.shizuku.ShizukuBridge
import app.devswitch.shizuku.ShizukuStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

data class UiState(
    val hasPermission: Boolean = false,
    val state: DevState = DevState(),
    val shizuku: ShizukuStatus = ShizukuStatus.NotInstalled,
    val busy: Boolean = false,
    val message: String? = null,
    val tileMasterVisible: Boolean = false,
    val tileDevVisible: Boolean = true,
    val tileUsbVisible: Boolean = true,
    val tileWifiVisible: Boolean = true,
    val tileStayAwakeVisible: Boolean = false,
    val tileShowTapsVisible: Boolean = false,
    val tileLayoutBoundsVisible: Boolean = false,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val settings = DevSettings(app)
    private val shizuku = ShizukuBridge(app)

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    private val binderReceived = Shizuku.OnBinderReceivedListener { refresh() }
    private val binderDead = Shizuku.OnBinderDeadListener { refresh() }
    private val permissionResult = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh() }

    init {
        refresh()
        viewModelScope.launch {
            settings.observe().collect { state -> _ui.update { it.copy(state = state) } }
        }
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
        Shizuku.addRequestPermissionResultListener(permissionResult)
    }

    fun refresh() {
        _ui.update {
            it.copy(
                hasPermission = settings.hasWritePermission,
                shizuku = shizuku.status(),
                state = settings.read(),
                tileMasterVisible = isTileEnabled(app.devswitch.tiles.MasterControlTile::class.java, defaultEnabled = false),
                tileDevVisible = isTileEnabled(app.devswitch.tiles.DeveloperOptionsTile::class.java, defaultEnabled = true),
                tileUsbVisible = isTileEnabled(app.devswitch.tiles.UsbDebuggingTile::class.java, defaultEnabled = true),
                tileWifiVisible = isTileEnabled(app.devswitch.tiles.WirelessDebuggingTile::class.java, defaultEnabled = true),
                tileStayAwakeVisible = isTileEnabled(app.devswitch.tiles.StayAwakeTile::class.java, defaultEnabled = false),
                tileShowTapsVisible = isTileEnabled(app.devswitch.tiles.ShowTapsTile::class.java, defaultEnabled = false),
                tileLayoutBoundsVisible = isTileEnabled(app.devswitch.tiles.LayoutBoundsTile::class.java, defaultEnabled = false),
            )
        }
    }

    private fun isTileEnabled(tileClass: Class<*>, defaultEnabled: Boolean): Boolean {
        val pm = getApplication<Application>().packageManager
        val state = pm.getComponentEnabledSetting(android.content.ComponentName(getApplication(), tileClass))
        return when (state) {
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
            else -> defaultEnabled
        }
    }

    fun setTileVisible(tileClass: Class<*>, visible: Boolean) {
        val appCtx = getApplication<Application>()
        val newState = if (visible) {
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        appCtx.packageManager.setComponentEnabledSetting(
            android.content.ComponentName(appCtx, tileClass),
            newState,
            android.content.pm.PackageManager.DONT_KILL_APP,
        )
        refresh()
    }

    fun toggle(setting: DevSetting, enabled: Boolean) {
        if (setting == DevSetting.WIRELESS_DEBUGGING && enabled && !isWifiConnected()) {
            _ui.update { it.copy(message = "Wi-Fi is not on. Please turn on Wi-Fi first.") }
            return
        }
        try {
            settings.set(setting, enabled)
        } catch (e: SecurityException) {
            _ui.update {
                it.copy(hasPermission = false, message = "WRITE_SECURE_SETTINGS is not granted. See the setup card.")
            }
        } catch (e: RuntimeException) {
            _ui.update { it.copy(message = e.message ?: "Could not change ${setting.key}") }
        }
        _ui.update { it.copy(state = settings.read()) }
    }

    private fun isWifiConnected(): Boolean {
        val cm = getApplication<Application>().getSystemService(android.net.ConnectivityManager::class.java)
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun toggleStayAwake(enabled: Boolean) {
        try {
            settings.setStayAwake(enabled)
        } catch (e: SecurityException) {
            _ui.update {
                it.copy(hasPermission = false, message = "WRITE_SECURE_SETTINGS is not granted. See the setup card.")
            }
        } catch (e: RuntimeException) {
            _ui.update { it.copy(message = e.message ?: "Could not change stay_on_while_plugged_in") }
        }
        _ui.update { it.copy(state = settings.read()) }
    }

    fun toggleShowTaps(enabled: Boolean, onNeedPermission: () -> Unit) {
        if (!settings.hasModifySystemSettings) {
            onNeedPermission()
            _ui.update { it.copy(message = "Allow 'Modify system settings' for DevHub to toggle Show taps.") }
            return
        }
        try {
            settings.setShowTaps(enabled)
        } catch (e: RuntimeException) {
            _ui.update { it.copy(message = e.message ?: "Could not change show_touches") }
        }
        _ui.update { it.copy(state = settings.read()) }
    }

    fun toggleLayoutBounds(enabled: Boolean) {
        if (shizuku.status() != ShizukuStatus.Ready) {
            _ui.update { it.copy(message = "Layout bounds requires Shizuku to be running and allowed.") }
            return
        }
        viewModelScope.launch {
            runCatching {
                shizuku.runAsShell(listOf("setprop", "debug.layout", if (enabled) "true" else "false"))
            }.onFailure { e ->
                _ui.update { it.copy(message = "Layout bounds failed: ${e.message}") }
            }
        }
    }

    fun toggleMaster(enabled: Boolean) {
        val result = settings.setMaster(enabled)
        val hasPerm = settings.hasWritePermission
        val msg = when {
            result.isFullSuccess -> null
            result.isPartialSuccess -> {
                val failedKeys = result.failed.keys.joinToString { it.key }
                "Partial update: failed for $failedKeys"
            }
            else -> {
                val firstError = result.failed.values.firstOrNull() ?: "Operation failed"
                if (!hasPerm) "WRITE_SECURE_SETTINGS is not granted. See the setup card." else firstError
            }
        }
        _ui.update {
            it.copy(
                hasPermission = hasPerm,
                state = settings.read(),
                message = msg,
            )
        }
    }

    fun requestShizukuPermission() {
        runCatching { shizuku.requestPermission() }
            .onFailure { e -> _ui.update { it.copy(message = "Shizuku: ${e.message}") } }
    }

    fun grantWithShizuku() = grant("Shizuku") {
        shizuku.runAsShell(listOf("pm", "grant", packageName, PERMISSION))
    }

    fun grantWithRoot() = grant("root") {
        withContext(Dispatchers.IO) { RootGrant.grant(packageName, PERMISSION) }
    }

    private fun grant(via: String, block: suspend () -> String) {
        if (_ui.value.busy) return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true) }
            val result = runCatching { block() }
            refresh()
            _ui.update {
                it.copy(
                    busy = false,
                    message = when {
                        result.isFailure -> "Granting via $via failed: ${result.exceptionOrNull()?.message}"
                        it.hasPermission -> "Permission granted via $via."
                        else -> "The $via command ran but the permission is still missing. ${result.getOrNull()?.trim().orEmpty()}"
                    },
                )
            }
        }
    }

    fun clearMessage() = _ui.update { it.copy(message = null) }

    override fun onCleared() {
        Shizuku.removeBinderReceivedListener(binderReceived)
        Shizuku.removeBinderDeadListener(binderDead)
        Shizuku.removeRequestPermissionResultListener(permissionResult)
    }

    private val packageName: String
        get() = getApplication<Application>().packageName

    companion object {
        const val PERMISSION = "android.permission.WRITE_SECURE_SETTINGS"

        fun adbCommand(packageName: String) = "adb shell pm grant $packageName $PERMISSION"
    }
}
