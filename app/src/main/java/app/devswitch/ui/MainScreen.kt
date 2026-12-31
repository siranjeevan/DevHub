// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.devswitch.DevSetting
import app.devswitch.MainViewModel
import app.devswitch.R
import app.devswitch.UiState
import app.devswitch.WirelessViewModel
import app.devswitch.shizuku.ShizukuBridge
import app.devswitch.shizuku.ShizukuStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel(),
    wirelessViewModel: WirelessViewModel = viewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()

    // Coming back from a terminal, Shizuku or a root prompt is when the permission state changes.
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    // Nothing broadcasts "a permission was granted to you", and the grant usually happens while
    // this screen is open (adb from a computer, Shizuku, a root prompt). Poll it, cheaply, only
    // while it is missing and only while the screen is in the foreground.
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, ui.hasPermission) {
        if (ui.hasPermission) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(1_000)
                viewModel.refresh()
            }
        }
    }
    LaunchedEffect(ui.message) {
        val message = ui.message ?: return@LaunchedEffect
        snackbar.showSnackbar(message)
        viewModel.clearMessage()
    }

    var showInfo by remember { mutableStateOf(false) }
    var showWidgetDialog by remember { mutableStateOf(false) }
    var showSideMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val tabs = listOf(stringResource(R.string.tab_switches), stringResource(R.string.tab_wireless))
    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            androidx.compose.material3.Surface(
                color = androidx.compose.ui.graphics.Color(0xFF15161A),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 44.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = androidx.compose.ui.unit.TextUnit(36f, androidx.compose.ui.unit.TextUnitType.Sp),
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Surface(
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable {
                                context.open(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                            },
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            androidx.compose.material3.Icon(
                                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tile_dev),
                                contentDescription = "Open Developer options",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    androidx.compose.material3.Surface(
                        shape = androidx.compose.foundation.shape.CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { showSideMenu = !showSideMenu },
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.SpaceEvenly,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            androidx.compose.foundation.layout.Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.onSecondaryContainer, androidx.compose.foundation.shape.RoundedCornerShape(1.dp)),
                            )
                            androidx.compose.foundation.layout.Box(
                                Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(2.dp)
                                    .align(Alignment.End)
                                    .background(MaterialTheme.colorScheme.onSecondaryContainer, androidx.compose.foundation.shape.RoundedCornerShape(1.dp)),
                            )
                            androidx.compose.foundation.layout.Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(MaterialTheme.colorScheme.onSecondaryContainer, androidx.compose.foundation.shape.RoundedCornerShape(1.dp)),
                            )
                        }
                    }
                }
            }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        HorizontalPager(state = pagerState, modifier = Modifier.padding(padding)) { page ->
            when (page) {
                0 -> SwitchesTab(ui, viewModel)
                else -> WirelessTab(wirelessViewModel)
            }
        }
    }
    if (showSideMenu) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.45f))
                .clickable { showSideMenu = false },
        ) {
            androidx.compose.material3.Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
                color = androidx.compose.ui.graphics.Color(0xFF1E2428),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(96.dp)
                    .fillMaxHeight()
                    .clickable(enabled = false) {},
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 36.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SideMenuItem(R.drawable.ic_tile_master, "Switches", active = pagerState.currentPage == 0) {
                        scope.launch { pagerState.animateScrollToPage(0) }
                        showSideMenu = false
                    }
                    SideMenuItem(R.drawable.ic_tile_wifi, "Wireless", active = pagerState.currentPage == 1) {
                        scope.launch { pagerState.animateScrollToPage(1) }
                        showSideMenu = false
                    }
                    SideMenuItem(R.drawable.ic_tile_dev, "Dev Opts", active = false) {
                        context.open(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                        showSideMenu = false
                    }
                    SideMenuItem(R.drawable.ic_tile_wifi, "Wi-Fi", active = false) {
                        context.open(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
                        showSideMenu = false
                    }
                    SideMenuItem(R.drawable.ic_tile_usb, "Info", active = false) {
                        showInfo = true
                        showSideMenu = false
                    }
                    SideMenuItem(R.drawable.ic_layout_bounds, "Widget", active = false) {
                        showWidgetDialog = true
                        showSideMenu = false
                    }
                    SideMenuItem(R.drawable.ic_tile_master, "Refresh", active = false) {
                        viewModel.refresh()
                        showSideMenu = false
                    }
                    Text(
                        text = "QUICKDEV",
                        style = MaterialTheme.typography.labelSmall,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f),
                    )
                }
            }
        }
    }
    }
    if (!ui.hasPermission) {
        val command = MainViewModel.adbCommand(context.packageName)
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Quick Setup", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "1. Turn ON Developer options & USB debugging.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "2. On OPPO / ColorOS: turn ON \"Disable permission monitoring\".",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "3. Connect to your computer & run this once:",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        command,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        context.getSystemService(ClipboardManager::class.java)
                            .setPrimaryClip(ClipData.newPlainText("adb command", command))
                    },
                ) { Text("Copy command") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        context.open(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                    },
                ) { Text("Developer options") }
            },
        )
    }
    if (showWidgetDialog) {
        WidgetCustomizeScreen(onClose = { showWidgetDialog = false })
    }
    if (showInfo) {
        val permText = stringResource(
            if (ui.hasPermission) R.string.diagnostics_permission_granted else R.string.diagnostics_permission_missing,
        )
        val shizukuText = stringResource(
            when (ui.shizuku) {
                ShizukuStatus.NotInstalled -> R.string.diagnostics_shizuku_not_installed
                ShizukuStatus.NotRunning -> R.string.diagnostics_shizuku_not_running
                ShizukuStatus.PermissionNeeded -> R.string.diagnostics_shizuku_permission_needed
                ShizukuStatus.Ready -> R.string.diagnostics_shizuku_ready
            },
        )
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(stringResource(R.string.diagnostics_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} · Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(permText, style = MaterialTheme.typography.bodyMedium)
                    Text(shizukuText, style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.qs_instructions_body), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text("OK") }
            },
        )
    }
}

@Composable
private fun SwitchesTab(ui: UiState, viewModel: MainViewModel, modifier: Modifier = Modifier) {
    // Turning something off can cut a computer's connection, so it asks first; turning on never does.
    var pendingOff by remember { mutableStateOf<DevSetting?>(null) }
    var pendingMasterOff by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!ui.hasPermission) SetupCard(ui, viewModel)

        val wirelessSupported = DevSetting.WIRELESS_DEBUGGING.supported
        val context = androidx.compose.ui.platform.LocalContext.current

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    context.open(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                androidx.compose.material3.Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(38.dp),
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        androidx.compose.material3.Icon(
                            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_tile_dev),
                            contentDescription = "Developer Options",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Developer Options",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    )
                    Text(
                        text = "Tap to open system settings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "›",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlTileCard(
                title = "Developer",
                subtitle = "System menu",
                iconRes = R.drawable.ic_tile_dev,
                status = if (ui.state.developerOptions) "ON" else "OFF",
                checked = ui.state.developerOptions,
                enabled = ui.hasPermission,
                onCheckedChange = { on -> if (on) viewModel.toggle(DevSetting.DEVELOPER_OPTIONS, true) else pendingOff = DevSetting.DEVELOPER_OPTIONS },
                qsVisible = ui.tileDevVisible,
                onQsVisibleChange = { on -> viewModel.setTileVisible(app.devswitch.tiles.DeveloperOptionsTile::class.java, on) },
                modifier = Modifier.weight(1f),
            )
            ControlTileCard(
                title = "USB Debug",
                subtitle = "ADB over USB",
                iconRes = R.drawable.ic_tile_usb,
                status = if (ui.state.usbDebugging) "ON" else "OFF",
                checked = ui.state.usbDebugging,
                enabled = ui.hasPermission,
                onCheckedChange = { on -> if (on) viewModel.toggle(DevSetting.USB_DEBUGGING, true) else pendingOff = DevSetting.USB_DEBUGGING },
                qsVisible = ui.tileUsbVisible,
                onQsVisibleChange = { on -> viewModel.setTileVisible(app.devswitch.tiles.UsbDebuggingTile::class.java, on) },
                modifier = Modifier.weight(1f),
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlTileCard(
                title = "Wi-Fi Debug",
                subtitle = "ADB over Wi-Fi",
                iconRes = R.drawable.ic_tile_wifi,
                status = if (ui.state.wirelessDebugging) "ON" else "OFF",
                checked = ui.state.wirelessDebugging,
                enabled = ui.hasPermission && wirelessSupported,
                onCheckedChange = { on -> if (on) viewModel.toggle(DevSetting.WIRELESS_DEBUGGING, true) else pendingOff = DevSetting.WIRELESS_DEBUGGING },
                qsVisible = ui.tileWifiVisible,
                onQsVisibleChange = { on -> viewModel.setTileVisible(app.devswitch.tiles.WirelessDebuggingTile::class.java, on) },
                modifier = Modifier.weight(1f),
            )
            ControlTileCard(
                title = "Stay awake",
                subtitle = "While charging",
                iconRes = R.drawable.ic_stay_awake,
                status = if (ui.state.stayAwake) "ON" else "OFF",
                checked = ui.state.stayAwake,
                enabled = ui.hasPermission,
                onCheckedChange = { on -> viewModel.toggleStayAwake(on) },
                qsVisible = ui.tileStayAwakeVisible,
                onQsVisibleChange = { on -> viewModel.setTileVisible(app.devswitch.tiles.StayAwakeTile::class.java, on) },
                modifier = Modifier.weight(1f),
            )
        }
    }
    if (pendingMasterOff) {
        AlertDialog(
            onDismissRequest = { pendingMasterOff = false },
            title = { Text(stringResource(R.string.confirm_off_title, stringResource(R.string.master_control))) },
            text = { Text(stringResource(R.string.confirm_off_master)) },
            confirmButton = {
                TextButton(onClick = { viewModel.toggleMaster(false); pendingMasterOff = false }) {
                    Text(stringResource(R.string.confirm_turn_off))
                }
            },
            dismissButton = { TextButton(onClick = { pendingMasterOff = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    pendingOff?.let { setting ->
        val name = stringResource(
            when (setting) {
                DevSetting.DEVELOPER_OPTIONS -> R.string.developer_options
                DevSetting.USB_DEBUGGING -> R.string.usb_debugging
                DevSetting.WIRELESS_DEBUGGING -> R.string.wireless_debugging
            },
        )
        val body = stringResource(
            when (setting) {
                DevSetting.DEVELOPER_OPTIONS -> R.string.confirm_off_developer
                DevSetting.USB_DEBUGGING -> R.string.confirm_off_usb
                DevSetting.WIRELESS_DEBUGGING -> R.string.confirm_off_wireless
            },
        )
        AlertDialog(
            onDismissRequest = { pendingOff = null },
            title = { Text(stringResource(R.string.confirm_off_title, name)) },
            text = { Text(body) },
            confirmButton = {
                TextButton(onClick = { viewModel.toggle(setting, false); pendingOff = null }) {
                    Text(stringResource(R.string.confirm_turn_off))
                }
            },
            dismissButton = { TextButton(onClick = { pendingOff = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun ReadyCard() {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.ready_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(stringResource(R.string.ready_body), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SetupCard(ui: UiState, viewModel: MainViewModel) {
    val context = LocalContext.current
    val command = MainViewModel.adbCommand(context.packageName)

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.setup_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.setup_body), style = MaterialTheme.typography.bodyMedium)

            Text(
                "OPPO / ColorOS: First turn ON \"Disable permission monitoring\" at the bottom of Developer options, then run the ADB command below.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            OutlinedButton(
                onClick = { context.open(Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) },
            ) { Text("Open Developer options") }

            Text(stringResource(R.string.setup_adb_step), style = MaterialTheme.typography.labelLarge)
            Text(command, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(
                onClick = {
                    context.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("adb command", command))
                },
            ) { Text(stringResource(R.string.copy_command)) }

            Text(stringResource(R.string.setup_shizuku_step), style = MaterialTheme.typography.labelLarge)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    enabled = !ui.busy,
                    onClick = {
                        when (ui.shizuku) {
                            ShizukuStatus.NotInstalled ->
                                context.open(Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/")))
                            ShizukuStatus.NotRunning ->
                                context.open(context.packageManager.getLaunchIntentForPackage(ShizukuBridge.SHIZUKU_PACKAGE))
                            ShizukuStatus.PermissionNeeded -> viewModel.requestShizukuPermission()
                            ShizukuStatus.Ready -> viewModel.grantWithShizuku()
                        }
                    },
                ) {
                    Text(
                        stringResource(
                            when (ui.shizuku) {
                                ShizukuStatus.NotInstalled -> R.string.shizuku_get
                                ShizukuStatus.NotRunning -> R.string.shizuku_start
                                ShizukuStatus.PermissionNeeded -> R.string.shizuku_allow
                                ShizukuStatus.Ready -> R.string.shizuku_grant
                            },
                        ),
                    )
                }
                OutlinedButton(enabled = !ui.busy, onClick = viewModel::grantWithRoot) {
                    Text(stringResource(R.string.root_grant))
                }
                if (ui.busy) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }
    }
}

@Composable
private fun ToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(16.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        }
    }
}

@Composable
private fun DiagnosticsCard(ui: UiState) {
    val shizukuText = stringResource(
        when (ui.shizuku) {
            ShizukuStatus.NotInstalled -> R.string.diagnostics_shizuku_not_installed
            ShizukuStatus.NotRunning -> R.string.diagnostics_shizuku_not_running
            ShizukuStatus.PermissionNeeded -> R.string.diagnostics_shizuku_permission_needed
            ShizukuStatus.Ready -> R.string.diagnostics_shizuku_ready
        },
    )
    Card {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.diagnostics_title), style = MaterialTheme.typography.titleMedium)
            Text(
                "${Build.MANUFACTURER} ${Build.MODEL} • Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(
                    if (ui.hasPermission) R.string.diagnostics_permission_granted else R.string.diagnostics_permission_missing,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                shizukuText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuickSettingsCard() {
    Card {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.qs_instructions_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.qs_instructions_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ControlTileCard(
    title: String,
    subtitle: String,
    iconRes: Int,
    status: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    qsVisible: Boolean? = null,
    onQsVisibleChange: ((Boolean) -> Unit)? = null,
) {
    Card(
        modifier = modifier.height(186.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f),
        ),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF14161A).copy(alpha = 0.88f),
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        androidx.compose.material3.Icon(
                            painter = androidx.compose.ui.res.painterResource(iconRes),
                            contentDescription = title,
                            tint = if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    enabled = enabled,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (qsVisible != null && onQsVisibleChange != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "QS Tile",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Switch(
                        checked = qsVisible,
                        onCheckedChange = onQsVisibleChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun SideMenuItem(
    iconRes: Int,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (active) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color(0xFFE0E6E8)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        androidx.compose.material3.Icon(
            painter = androidx.compose.ui.res.painterResource(iconRes),
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
        )
    }
}

private fun Context.open(intent: Intent?) {
    if (intent == null) return
    runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
