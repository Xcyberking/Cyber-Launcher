package com.cyberos.launcher.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cyberos.launcher.core.device.DeviceMetricsProvider
import com.cyberos.launcher.core.system.SystemActionsHelper
import com.cyberos.launcher.gestures.CyberAccessibilityService

private data class ControlTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val active: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun ControlCenterDialog(
    accentColor: Color,
    fontFamily: FontFamily,
    deviceMetricsProvider: DeviceMetricsProvider,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val metrics = remember { deviceMetricsProvider.readMetrics() }
    var torchOn by remember { mutableStateOf(deviceMetricsProvider.isTorchEnabled()) }

    val tiles = listOf(
        ControlTile("Wi-Fi", "Panel", Icons.Rounded.Wifi, true) { SystemActionsHelper.openWifiSettings(context) },
        ControlTile("Bluetooth", "Devices", Icons.Rounded.Bluetooth) { SystemActionsHelper.openBluetoothSettings(context) },
        ControlTile("Airplane", "Settings", Icons.Rounded.AirplanemodeActive) { SystemActionsHelper.openAirplaneSettings(context) },
        ControlTile(
            title = "Flashlight",
            subtitle = if (torchOn) "ON" else "OFF",
            icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
            active = torchOn
        ) {
            deviceMetricsProvider.toggleFlashlight()
                .onSuccess { torchOn = it }
                .onFailure { Toast.makeText(context, it.message ?: "Flashlight unavailable", Toast.LENGTH_SHORT).show() }
        },
        ControlTile("Brightness", "Display", Icons.Rounded.Brightness6) { SystemActionsHelper.openDisplaySettings(context) },
        ControlTile("Volume", "Audio", Icons.Rounded.VolumeUp) { SystemActionsHelper.openVolumePanel(context) },
        ControlTile("Battery", "${metrics.batteryLevel}%", Icons.Rounded.BatteryStd) { SystemActionsHelper.openBatterySettings(context) },
        ControlTile("Storage", DeviceMetricsProvider.formatBytes(metrics.storageUsedBytes), Icons.Rounded.Storage) { SystemActionsHelper.openStorageSettings(context) },
        ControlTile("Apps", "Manage", Icons.Rounded.Apps) { SystemActionsHelper.openAppSettings(context) },
        ControlTile("Device", "Android ${metrics.androidVersion}", Icons.Rounded.Info) { SystemActionsHelper.openDeviceInfo(context) },
        ControlTile("Lock", "Screen", Icons.Rounded.Lock) {
            val svc = CyberAccessibilityService.getInstance()
            if (svc == null || !svc.lockScreen()) {
                SystemActionsHelper.showPrivilegedActionNotice(context, "Screen lock")
            } else {
                onDismiss()
            }
        },
        ControlTile("Power Menu", "System", Icons.Rounded.PowerSettingsNew) {
            val svc = CyberAccessibilityService.getInstance()
            if (svc == null || !svc.openPowerMenu()) {
                SystemActionsHelper.showPrivilegedActionNotice(context, "Power menu")
            } else {
                onDismiss()
            }
        }
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xF50B111E)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "CONTROL CENTER",
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = "${metrics.manufacturer} ${metrics.model}  •  API ${metrics.sdkInt}",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp,
                            fontFamily = fontFamily
                        )
                    }
                    Row {
                        IconButton(onClick = {
                            onDismiss()
                            onOpenSettings()
                        }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().height(340.dp)
                ) {
                    items(tiles) { tile ->
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (tile.active) accentColor else Color(0xFF141D2E))
                                .clickable(onClick = tile.onClick)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (tile.active) 0.22f else 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(tile.icon, contentDescription = tile.title, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = tile.title,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tile.subtitle,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 10.sp,
                                fontFamily = fontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF111827))
                        .clickable {
                            val svc = CyberAccessibilityService.getInstance()
                            if (svc == null || !svc.openPowerMenu()) {
                                SystemActionsHelper.showPrivilegedActionNotice(context, "Restart / Power menu")
                            }
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Android restricts direct reboot to system apps. Tap for official Power Menu (via Accessibility).",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontFamily = fontFamily
                    )
                }
            }
        }
    }
}
