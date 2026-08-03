package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcCyan
import com.example.ui.theme.ArcGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.viewmodel.JarvisViewModel

data class AppLaunchItem(val name: String, val icon: ImageVector, val target: String)

@Composable
fun SystemControlScreen(viewModel: JarvisViewModel) {
    val isUrduMode by viewModel.isUrduMode.collectAsState()
    val battery by viewModel.batteryStatus.collectAsState()
    val network by viewModel.networkStatus.collectAsState()
    val memory by viewModel.memoryTelemetry.collectAsState()
    val device by viewModel.deviceTelemetry.collectAsState()
    val isFlashlightOn by viewModel.isFlashlightOn.collectAsState()
    val volume by viewModel.mediaVolume.collectAsState()
    val maxVolume = viewModel.maxMediaVolume

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isUrduMode) "ہارڈویئر اور سسٹم ڈائیگنوسٹکس" else "SYSTEM CONTROL & TELEMETRY",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ArcCyan
                    )
                    Text(
                        text = "JARVIS Hardware Matrix",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = ArcGold
                    )
                }

                IconButton(
                    onClick = { viewModel.refreshTelemetry() },
                    modifier = Modifier.testTag("refresh_telemetry_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Telemetry",
                        tint = ArcCyan
                    )
                }
            }
        }

        // Quick Hardware Switches Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isUrduMode) "ہارڈویئر سوئیچز" else "HARDWARE TOGGLES",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Flashlight Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Flashlight",
                                tint = if (isFlashlightOn) ArcGold else Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isUrduMode) "ٹارچ (Flashlight)" else "Torch / Flashlight",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isFlashlightOn) "STATUS: ACTIVE" else "STATUS: OFF",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = if (isFlashlightOn) StatusGreen else Color.Gray
                                )
                            }
                        }

                        Switch(
                            checked = isFlashlightOn,
                            onCheckedChange = { viewModel.toggleFlashlight() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ArcGold,
                                checkedTrackColor = DarkSurfaceVariant,
                                uncheckedBorderColor = DarkCardBorder
                            ),
                            modifier = Modifier.testTag("flashlight_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Volume Slider Row
                    Text(
                        text = if (isUrduMode) "میڈیا والیوم ($volume / $maxVolume)" else "Media Volume ($volume / $maxVolume)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = ArcCyan
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(onClick = { viewModel.setMediaVolume(0) }) {
                            Icon(Icons.Default.VolumeMute, contentDescription = "Mute", tint = ArcCyan)
                        }
                        Slider(
                            value = volume.toFloat(),
                            onValueChange = { viewModel.setMediaVolume(it.toInt()) },
                            valueRange = 0f..maxVolume.toFloat(),
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = ArcCyan,
                                activeTrackColor = ArcCyan,
                                inactiveTrackColor = DarkSurfaceVariant
                            )
                        )
                        IconButton(onClick = { viewModel.setMediaVolume(maxVolume) }) {
                            Icon(Icons.Default.VolumeUp, contentDescription = "Max Vol", tint = ArcCyan)
                        }
                    }
                }
            }
        }

        // Battery Telemetry Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = "Battery",
                                tint = StatusGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isUrduMode) "بیٹری مانیٹر" else "BATTERY TELEMETRY",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusGreen
                            )
                        }
                        Text(
                            text = "${battery.level}%",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = StatusGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { battery.level / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (battery.level < 20) StatusRed else StatusGreen,
                        trackColor = DarkSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Status: ${if (battery.isCharging) "Charging" else "Discharging"}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                        Text("Source: ${battery.chargePlug}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Temp: ${battery.temperature}°C", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                        Text("Voltage: ${battery.voltage} mV", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                    }
                }
            }
        }

        // RAM & Storage Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = "RAM", tint = ArcCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrduMode) "میموری اور سٹوریج" else "RAM & STORAGE MATRIX",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("RAM Usage: ${memory.usedRamPercent}% (${memory.freeRamMb} MB Free)", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                    LinearProgressIndicator(
                        progress = { memory.usedRamPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = ArcCyan,
                        trackColor = DarkSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Storage Free: ${memory.freeStorageGb} GB / ${memory.totalStorageGb} GB", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                    LinearProgressIndicator(
                        progress = { memory.usedStoragePercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = ArcGold,
                        trackColor = DarkSurfaceVariant
                    )
                }
            }
        }

        // Device Specs & Network Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Wifi, contentDescription = "Network", tint = ArcGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrduMode) "ڈیوائس معلومات و نیٹ ورک" else "DEVICE & NETWORK SPECS",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcGold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Model: ${device.model} (${device.manufacturer})", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                    Text("OS: ${device.osVersion}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                    Text("System Uptime: ${device.uptimeFormatted}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.LightGray)
                    Text("Network State: ${network.type}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = StatusGreen)
                }
            }
        }

        // Quick App Launcher Grid Header
        item {
            Text(
                text = if (isUrduMode) "ایپ کوئیک لانچر" else "JARVIS APP LAUNCHER",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = ArcCyan,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Apps Grid
        item {
            val apps = listOf(
                AppLaunchItem("Camera", Icons.Default.CameraAlt, "camera"),
                AppLaunchItem("Settings", Icons.Default.Settings, "settings"),
                AppLaunchItem("Browser", Icons.Default.Language, "chrome"),
                AppLaunchItem("Maps", Icons.Default.Map, "maps"),
                AppLaunchItem("YouTube", Icons.Default.VideoLibrary, "youtube"),
                AppLaunchItem("Phone", Icons.Default.Phone, "dial")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                apps.take(3).forEach { app ->
                    AppLaunchCard(app = app, modifier = Modifier.weight(1f)) {
                        viewModel.openApp(app.target)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                apps.drop(3).forEach { app ->
                    AppLaunchCard(app = app, modifier = Modifier.weight(1f)) {
                        viewModel.openApp(app.target)
                    }
                }
            }
        }
    }
}

@Composable
fun AppLaunchCard(app: AppLaunchItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = DarkSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(app.icon, contentDescription = app.name, tint = ArcCyan, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(app.name, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
        }
    }
}
