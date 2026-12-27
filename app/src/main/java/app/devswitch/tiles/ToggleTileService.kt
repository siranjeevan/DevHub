// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch.tiles

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import app.devswitch.DevSetting
import app.devswitch.DevSettings
import app.devswitch.MainActivity
import app.devswitch.R

/** One Quick Settings tile per setting; the concrete subclasses only pick the setting. */
abstract class ToggleTileService(private val setting: DevSetting) : TileService() {
    private val settings by lazy { DevSettings(this) }
    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = render()
    }

    override fun onStartListening() {
        if (setting.supported) {
            contentResolver.registerContentObserver(Settings.Global.getUriFor(setting.key), false, observer)
        }
        render()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        if (!setting.supported) return
        if (!settings.hasWritePermission) {
            openApp()
            return
        }
        // Opening a debugging channel from the lock screen would be a hole; insist on unlock.
        if (isLocked) unlockAndRun { flip() } else flip()
    }

    private fun flip() {
        runCatching { settings.set(setting, !settings.isEnabled(setting)) }
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        val enabled = settings.isEnabled(setting)
        tile.state = when {
            !setting.supported -> Tile.STATE_UNAVAILABLE
            enabled -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                !setting.supported -> getString(R.string.tile_unsupported)
                !settings.hasWritePermission -> getString(R.string.tile_needs_setup)
                else -> null
            }
        }
        tile.updateTile()
    }

    // Lint flags the Intent overload even though it only runs below Android 14, where the
    // PendingIntent overload does not exist yet.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}

class DeveloperOptionsTile : ToggleTileService(DevSetting.DEVELOPER_OPTIONS)

class UsbDebuggingTile : ToggleTileService(DevSetting.USB_DEBUGGING)

class WirelessDebuggingTile : ToggleTileService(DevSetting.WIRELESS_DEBUGGING)

/** Quick Settings tile for controlling Developer options, USB debugging, and Wireless debugging together. */
class MasterControlTile : TileService() {
    private val settings by lazy { DevSettings(this) }
    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) = render()
    }

    override fun onStartListening() {
        DevSetting.entries.filter { it.supported }.forEach {
            contentResolver.registerContentObserver(Settings.Global.getUriFor(it.key), false, observer)
        }
        render()
    }

    override fun onStopListening() {
        contentResolver.unregisterContentObserver(observer)
    }

    override fun onClick() {
        if (!settings.hasWritePermission) {
            openApp()
            return
        }
        if (isLocked) unlockAndRun { flip() } else flip()
    }

    private fun flip() {
        val current = settings.read()
        runCatching { settings.setMaster(!current.allEnabled) }
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        val state = settings.read()
        tile.state = when {
            state.allEnabled -> Tile.STATE_ACTIVE
            else -> Tile.STATE_INACTIVE
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = when {
                !settings.hasWritePermission -> getString(R.string.tile_needs_setup)
                state.anyEnabled && !state.allEnabled -> getString(R.string.tile_partial)
                else -> null
            }
        }
        tile.updateTile()
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityAndCollapse(
                PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}

/** Optional Quick Settings tile for Stay awake (hidden by default until enabled in app). */
class StayAwakeTile : TileService() {
    private val settings by lazy { DevSettings(this) }

    override fun onStartListening() {
        render()
    }

    override fun onClick() {
        if (!settings.hasWritePermission) return
        val enabled = settings.read().stayAwake
        runCatching { settings.setStayAwake(!enabled) }
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        tile.state = if (settings.read().stayAwake) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (!settings.hasWritePermission) getString(R.string.tile_needs_setup) else null
        }
        tile.updateTile()
    }
}

/** Optional Quick Settings tile for Show taps (hidden by default until enabled in app). */
class ShowTapsTile : TileService() {
    private val settings by lazy { DevSettings(this) }

    override fun onStartListening() {
        render()
    }

    override fun onClick() {
        if (!settings.hasModifySystemSettings) return
        val enabled = settings.read().showTaps
        runCatching { settings.setShowTaps(!enabled) }
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        tile.state = if (settings.read().showTaps) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (!settings.hasModifySystemSettings) getString(R.string.tile_needs_setup) else null
        }
        tile.updateTile()
    }
}

/** Optional Quick Settings tile for Layout bounds (hidden by default until enabled in app). */
class LayoutBoundsTile : TileService() {
    private var active = false

    override fun onStartListening() {
        render()
    }

    override fun onClick() {
        active = !active
        val shizuku = app.devswitch.shizuku.ShizukuBridge(this)
        if (shizuku.status() == app.devswitch.shizuku.ShizukuStatus.Ready) {
            Thread {
                runCatching {
                    kotlinx.coroutines.runBlocking {
                        shizuku.runAsShell(listOf("setprop", "debug.layout", if (active) "true" else "false"))
                    }
                }
            }.start()
        }
        render()
    }

    private fun render() {
        val tile = qsTile ?: return
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) tile.subtitle = null
        tile.updateTile()
    }
}
