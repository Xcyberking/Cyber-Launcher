package com.cyberos.launcher.home

import android.content.Intent
import android.net.Uri
import android.provider.CallLog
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.cyberos.launcher.gestures.CyberNotificationListenerService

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
    initialTab: Int = 0, // 0=Controls, 1=Notifications, 2=Call Center
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val activeNotifications by CyberNotificationListenerService.notifications.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            shape = RoundedCornerShape(30.dp),
            color = Color(0xF50A0E17)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(30.dp))
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (selectedTab) {
                            1 -> "NOTIFICATIONS"
                            2 -> "CALL CENTER"
                            else -> "CONTROL CENTER"
                        },
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                        letterSpacing = 1.6.sp
                    )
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

                // Segmented 3-Tab Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF131B2A))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HubTabButton("Controls", selectedTab == 0, accentColor, fontFamily, Modifier.weight(1f)) { selectedTab = 0 }
                    HubTabButton(
                        if (activeNotifications.isNotEmpty()) "Alerts (${activeNotifications.size})" else "Alerts",
                        selectedTab == 1,
                        accentColor,
                        fontFamily,
                        Modifier.weight(1f)
                    ) { selectedTab = 1 }
                    HubTabButton("Call", selectedTab == 2, accentColor, fontFamily, Modifier.weight(1f)) { selectedTab = 2 }
                }

                Spacer(Modifier.height(14.dp))

                when (selectedTab) {
                    0 -> ControlsTabContent(accentColor, fontFamily, deviceMetricsProvider, onDismiss)
                    1 -> NotificationsTabContent(accentColor, fontFamily, activeNotifications, onDismiss)
                    2 -> CallCenterTabContent(accentColor, fontFamily)
                }
            }
        }
    }
}

@Composable
private fun HubTabButton(
    label: String,
    selected: Boolean,
    accent: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            maxLines = 1
        )
    }
}

@Composable
private fun ControlsTabContent(
    accentColor: Color,
    fontFamily: FontFamily,
    deviceMetricsProvider: DeviceMetricsProvider,
    onDismiss: () -> Unit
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
        ControlTile("Keyboard", "Input", Icons.Rounded.Keyboard) {
            runCatching {
                context.startActivity(Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        },
        ControlTile("Apps", "Manage", Icons.Rounded.Apps) { SystemActionsHelper.openAppSettings(context) },
        ControlTile("Lock", "Screen", Icons.Rounded.Lock) {
            val svc = CyberAccessibilityService.getInstance()
            if (svc == null || !svc.lockScreen()) {
                SystemActionsHelper.showPrivilegedActionNotice(context, "Screen lock")
            } else onDismiss()
        },
        ControlTile("Power", "Menu", Icons.Rounded.PowerSettingsNew) {
            val svc = CyberAccessibilityService.getInstance()
            if (svc == null || !svc.openPowerMenu()) {
                SystemActionsHelper.showPrivilegedActionNotice(context, "Power menu")
            } else onDismiss()
        }
    )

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
                Text(tile.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(tile.subtitle, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontFamily = fontFamily, maxLines = 1)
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
            text = "Device: ${metrics.manufacturer} ${metrics.model} • Tap for official Power Menu.",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontFamily = fontFamily
        )
    }
}

@Composable
private fun NotificationsTabContent(
    accentColor: Color,
    fontFamily: FontFamily,
    items: List<com.cyberos.launcher.core.model.ActiveNotificationItem>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val enabled = remember { CyberNotificationListenerService.isEnabled(context) }

    Column(modifier = Modifier.fillMaxWidth().height(390.dp)) {
        if (!enabled) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Notifications, null, tint = accentColor, modifier = Modifier.size(40.dp))
                Text(
                    "Enable Notification Access",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = fontFamily
                )
                Text(
                    "Allows live red notification badges on app icons and displays active notifications right inside CYBER OS.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontFamily = fontFamily
                )
                Button(
                    onClick = { SystemActionsHelper.openNotificationSettings(context) },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) { Text("Grant Notification Access") }
            }
        } else if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("All caught up — no active notifications", color = Color(0xFF94A3B8), fontFamily = fontFamily)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${items.size} active", color = Color(0xFFCBD5E1), fontSize = 12.sp, fontFamily = fontFamily)
                TextButton(onClick = { CyberNotificationListenerService.getInstance()?.dismissAllNotifications() }) {
                    Icon(Icons.Rounded.DeleteSweep, null, tint = accentColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear All", color = accentColor)
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(items, key = { it.key }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF141D2E))
                            .clickable {
                                runCatching {
                                    context.packageManager.getLaunchIntentForPackage(item.packageName)?.let {
                                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(it)
                                    }
                                }
                                onDismiss()
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.appName.uppercase(), color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                            Text(item.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (item.text.isNotBlank()) {
                                Text(item.text, color = Color(0xFFCBD5E1), fontSize = 12.sp, fontFamily = fontFamily, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        IconButton(
                            onClick = { CyberNotificationListenerService.getInstance()?.dismissNotification(item.key) },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallCenterTabContent(accentColor: Color, fontFamily: FontFamily) {
    val context = LocalContext.current
    var number by remember { mutableStateOf("") }
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Number display bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF141D2E))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = number.ifBlank { "Enter phone number" },
                color = if (number.isBlank()) Color(0xFF64748B) else Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                maxLines = 1
            )
            if (number.isNotEmpty()) {
                IconButton(onClick = { number = number.dropLast(1) }) {
                    Icon(Icons.Rounded.Backspace, contentDescription = "Delete", tint = Color.White)
                }
            }
        }

        // Dialpad Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(214.dp)
        ) {
            items(keys) { digit ->
                Box(
                    modifier = Modifier
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF162033))
                        .clickable { number += digit },
                    contentAlignment = Alignment.Center
                ) {
                    Text(digit, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily)
                }
            }
        }

        // Action row: Recents | Dial | Contacts
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, CallLog.Calls.CONTENT_URI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure { SystemActionsHelper.openDialer(context) }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.History, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Recents", fontSize = 11.sp)
            }
            Button(
                onClick = {
                    val intent = if (number.isNotBlank()) {
                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(number)}"))
                    } else {
                        Intent(Intent.ACTION_DIAL)
                    }
                    runCatching {
                        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure {
                        Toast.makeText(context, "Dialer unavailable", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                modifier = Modifier.weight(1.2f)
            ) {
                Icon(Icons.Rounded.Call, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Dial")
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }.onFailure {
                        Toast.makeText(context, "Contacts unavailable", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Contacts, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Contacts", fontSize = 11.sp)
            }
        }
    }
}
