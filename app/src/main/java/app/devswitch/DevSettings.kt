// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * The three global settings this app controls. Reading them needs no permission; writing
 * needs WRITE_SECURE_SETTINGS.
 */
enum class DevSetting(val key: String, private val minSdk: Int = Build.VERSION_CODES.BASE) {
    DEVELOPER_OPTIONS(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED),
    USB_DEBUGGING(Settings.Global.ADB_ENABLED),

    /** Settings.Global.ADB_WIFI_ENABLED is @hide in the SDK, hence the literal. Android 11+. */
    WIRELESS_DEBUGGING("adb_wifi_enabled", Build.VERSION_CODES.R);

    val supported: Boolean
        get() = Build.VERSION.SDK_INT >= minSdk
}

data class DevState(
    val developerOptions: Boolean = false,
    val usbDebugging: Boolean = false,
    val wirelessDebugging: Boolean = false,
    val stayAwake: Boolean = false,
    val showTaps: Boolean = false,
) {
    val allEnabled: Boolean
        get() = developerOptions && usbDebugging && (!DevSetting.WIRELESS_DEBUGGING.supported || wirelessDebugging)

    val anyEnabled: Boolean
        get() = developerOptions || usbDebugging || wirelessDebugging
}

data class MasterControlResult(
    val succeeded: List<DevSetting>,
    val failed: Map<DevSetting, String>,
) {
    val isFullSuccess: Boolean get() = failed.isEmpty()
    val isPartialSuccess: Boolean get() = succeeded.isNotEmpty() && failed.isNotEmpty()
}

class DevSettings(context: Context) {
    private val appContext = context.applicationContext
    private val resolver get() = appContext.contentResolver

    val hasWritePermission: Boolean
        get() = appContext.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun isEnabled(setting: DevSetting): Boolean =
        setting.supported && Settings.Global.getInt(resolver, setting.key, 0) != 0

    val hasModifySystemSettings: Boolean
        get() = Settings.System.canWrite(appContext)

    fun read() = DevState(
        developerOptions = isEnabled(DevSetting.DEVELOPER_OPTIONS),
        usbDebugging = isEnabled(DevSetting.USB_DEBUGGING),
        wirelessDebugging = isEnabled(DevSetting.WIRELESS_DEBUGGING),
        stayAwake = Settings.Global.getInt(resolver, Settings.Global.STAY_ON_WHILE_PLUGGED_IN, 0) != 0,
        showTaps = runCatching { Settings.System.getInt(resolver, "show_touches", 0) != 0 }.getOrDefault(false),
    )

    fun setShowTaps(enabled: Boolean) {
        if (!hasModifySystemSettings) {
            throw SecurityException("WRITE_SETTINGS is not granted")
        }
        check(Settings.System.putInt(resolver, "show_touches", if (enabled) 1 else 0)) {
            "The settings provider rejected the write for show_touches"
        }
    }

    fun setStayAwake(enabled: Boolean) {
        check(
            Settings.Global.putInt(
                resolver,
                Settings.Global.STAY_ON_WHILE_PLUGGED_IN,
                if (enabled) 7 else 0,
            ),
        ) { "The settings provider rejected the write for ${Settings.Global.STAY_ON_WHILE_PLUGGED_IN}" }
    }

    /**
     * Writes [setting]. The system reacts on its own: AdbService observes adb_enabled and
     * adb_wifi_enabled and starts or stops the daemon, and the Settings app reads
     * development_settings_enabled to show or hide the Developer options screen.
     *
     * @throws SecurityException when WRITE_SECURE_SETTINGS has not been granted.
     * @throws IllegalStateException when the settings provider refuses the write.
     */
    fun set(setting: DevSetting, enabled: Boolean) {
        if (!setting.supported) return
        // Switching Developer options off in the Settings app also resets the debugging
        // switches beneath it. Turn them off BEFORE clearing development_settings_enabled
        // so ColorOS/Android shuts down adbd cleanly without leaving a stale state.
        if (setting == DevSetting.DEVELOPER_OPTIONS && !enabled) {
            if (DevSetting.WIRELESS_DEBUGGING.supported) write(DevSetting.WIRELESS_DEBUGGING, false)
            write(DevSetting.USB_DEBUGGING, false)
        }
        write(setting, enabled)
    }

    /**
     * Enables or disables all supported debugging settings in a safe sequence:
     * - Enable: Developer options -> USB debugging -> Wireless debugging
     * - Disable: Wireless debugging -> USB debugging -> Developer options
     *
     * Handles partial success honestly and never reports success for failed writes.
     */
    fun setMaster(enabled: Boolean): MasterControlResult {
        val sequence = if (enabled) {
            listOf(DevSetting.DEVELOPER_OPTIONS, DevSetting.USB_DEBUGGING, DevSetting.WIRELESS_DEBUGGING)
        } else {
            listOf(DevSetting.WIRELESS_DEBUGGING, DevSetting.USB_DEBUGGING, DevSetting.DEVELOPER_OPTIONS)
        }.filter { it.supported }

        val succeeded = mutableListOf<DevSetting>()
        val failed = linkedMapOf<DevSetting, String>()
        for (setting in sequence) {
            try {
                write(setting, enabled)
                succeeded.add(setting)
            } catch (e: Throwable) {
                failed[setting] = e.message ?: e.javaClass.simpleName
            }
        }
        return MasterControlResult(succeeded = succeeded, failed = failed)
    }

    private fun write(setting: DevSetting, enabled: Boolean) {
        check(Settings.Global.putInt(resolver, setting.key, if (enabled) 1 else 0)) {
            "The settings provider rejected the write for ${setting.key}"
        }
    }

    /** Emits the current state right away, then again whenever one of the settings changes. */
    fun observe(): Flow<DevState> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(read())
            }
        }
        DevSetting.entries.filter { it.supported }.forEach {
            resolver.registerContentObserver(Settings.Global.getUriFor(it.key), false, observer)
        }
        trySend(read())
        awaitClose { resolver.unregisterContentObserver(observer) }
    }
}
