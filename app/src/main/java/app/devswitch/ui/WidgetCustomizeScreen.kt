// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.devswitch.R
import app.devswitch.quick.SwitchesWidget

@Composable
fun WidgetCustomizeScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("devhub_widget", Context.MODE_PRIVATE) }

    var showDev by remember { mutableStateOf(prefs.getBoolean("show_DEVELOPER_OPTIONS", true)) }
    var showUsb by remember { mutableStateOf(prefs.getBoolean("show_USB_DEBUGGING", true)) }
    var showWifi by remember { mutableStateOf(prefs.getBoolean("show_WIRELESS_DEBUGGING", true)) }
    var showStayAwake by remember { mutableStateOf(prefs.getBoolean("show_STAY_AWAKE", false)) }
    var bgAlpha by remember { mutableFloatStateOf(prefs.getFloat("bg_alpha", 0.80f)) }
    var cornerRadius by remember { mutableFloatStateOf(prefs.getFloat("corner_radius", 20f)) }
    var showLabels by remember { mutableStateOf(prefs.getBoolean("show_labels", true)) }
    var isVertical by remember { mutableStateOf(prefs.getBoolean("is_vertical", false)) }

    fun applyChanges() {
        prefs.edit()
            .putBoolean("show_DEVELOPER_OPTIONS", showDev)
            .putBoolean("show_USB_DEBUGGING", showUsb)
            .putBoolean("show_WIRELESS_DEBUGGING", showWifi)
            .putBoolean("show_STAY_AWAKE", showStayAwake)
            .putFloat("bg_alpha", bgAlpha)
            .putFloat("corner_radius", cornerRadius)
            .putBoolean("show_labels", showLabels)
            .putBoolean("is_vertical", isVertical)
            .apply()
        SwitchesWidget.updateAll(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        // Two-tone header
        Surface(
            color = Color(0xFF15161A),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 44.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Widget Studio",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                TextButton(onClick = onClose) {
                    Text("Done", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Live Preview
            Text("Live Preview", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(0xFF22262B), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .background(
                            Color(0xFF0B0C0E).copy(alpha = bgAlpha),
                            RoundedCornerShape(cornerRadius.dp),
                        )
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showDev) PreviewCell("Developer", R.drawable.ic_tile_dev, true, Modifier.weight(1f), cornerRadius)
                    if (showUsb) PreviewCell("USB", R.drawable.ic_tile_usb, true, Modifier.weight(1f), cornerRadius)
                    if (showWifi) PreviewCell("Wireless", R.drawable.ic_tile_wifi, false, Modifier.weight(1f), cornerRadius)
                    if (showStayAwake) PreviewCell("Awake", R.drawable.ic_stay_awake, false, Modifier.weight(1f), cornerRadius)
                    if (!showDev && !showUsb && !showWifi && !showStayAwake) {
                        Text("Enable at least one button", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }

            // Transparency control
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Transparency", style = MaterialTheme.typography.titleMedium)
                        Text("${((1f - bgAlpha) * 100).toInt()}%", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = bgAlpha,
                        onValueChange = { bgAlpha = it; applyChanges() },
                        valueRange = 0.0f..1.0f,
                    )
                }
            }

            // Corner Radius control
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Corner Radius", style = MaterialTheme.typography.titleMedium)
                        Text("${cornerRadius.toInt()} dp", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = cornerRadius,
                        onValueChange = { cornerRadius = it; applyChanges() },
                        valueRange = 0f..32f,
                    )
                }
            }

            // Buttons picker
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Widget Options", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Labels")
                        Switch(checked = showLabels, onCheckedChange = { showLabels = it; applyChanges() })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Vertical Layout")
                        Switch(checked = isVertical, onCheckedChange = { isVertical = it; applyChanges() })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Developer")
                        Switch(checked = showDev, onCheckedChange = { showDev = it; applyChanges() })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("USB Debug")
                        Switch(checked = showUsb, onCheckedChange = { showUsb = it; applyChanges() })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Wi-Fi Debug")
                        Switch(checked = showWifi, onCheckedChange = { showWifi = it; applyChanges() })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Stay awake")
                        Switch(checked = showStayAwake, onCheckedChange = { showStayAwake = it; applyChanges() })
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { applyChanges(); onClose() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Save & Close")
            }
        }
    }
}

@Composable
private fun PreviewCell(
    label: String,
    iconRes: Int,
    active: Boolean,
    modifier: Modifier = Modifier,
    radius: Float,
) {
    val bg = if (active) MaterialTheme.colorScheme.primary else Color(0xFF1A1B1F)
    val fg = if (active) Color(0xFF0B0C0E) else Color.White
    Column(
        modifier = modifier
            .height(54.dp)
            .background(bg, RoundedCornerShape((radius - 4f).coerceAtLeast(4f).dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = fg,
            modifier = Modifier.size(18.dp),
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
    }
}
