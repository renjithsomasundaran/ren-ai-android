package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.NetworkCell
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusPill
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TealPulse

@Composable
fun DeviceControlScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snapshot by viewModel.deviceSnapshot.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val contacts by viewModel.contactResults.collectAsStateWithLifecycle()
    val notifications by viewModel.safeNotifications.collectAsStateWithLifecycle()
    val listenerConnected by viewModel.isNotificationListenerConnected.collectAsStateWithLifecycle()

    var contactQuery by rememberSaveable { mutableStateOf("") }
    var contactsSearched by rememberSaveable { mutableStateOf(false) }
    var appFilter by rememberSaveable { mutableStateOf("") }
    var alarmHour by rememberSaveable { mutableStateOf("7") }
    var alarmMin by rememberSaveable { mutableStateOf("00") }

    LaunchedEffect(Unit) {
        viewModel.refreshNotificationListenerState()
        viewModel.refreshDeviceSnapshot()
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.searchContacts(contactQuery)
        else viewModel.showMessage("Contacts permission denied.")
    }

    val filteredApps = installedApps.filter {
        appFilter.isBlank() || it.label.contains(appFilter, ignoreCase = true)
    }.take(24)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(
                title = "Mobile Control",
                subtitle = "Real Android APIs, settings intents & installed app launcher"
            )
        }

        // Battery & Flashlight Telemetry
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = if (snapshot.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Battery status",
                            tint = if (snapshot.batteryPercent > 20) SignalGreen else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(
                                text = if (snapshot.batteryPercent >= 0) "${snapshot.batteryPercent}% Battery" else "Battery N/A",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${if (snapshot.isCharging) "Charging · ${snapshot.chargingSource}" else "Discharging"} · ${snapshot.batteryTempC}°C",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.refreshDeviceSnapshot() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh battery telemetry")
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (snapshot.batteryPercent.coerceIn(0, 100)) / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (snapshot.batteryPercent > 20) SignalGreen else MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { viewModel.toggleFlashlight() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("flashlight_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (snapshot.flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (snapshot.flashlightOn) "Flash ON" else "Flash OFF")
                    }
                    FilledTonalButton(
                        onClick = {
                            val res = viewModel.executor.openCamera()
                            if (!res.success) viewModel.showMessage(res.summary)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                }
            }
        }

        // Quick Settings Launchers
        item {
            GlassCard {
                Text("System Controls & Settings", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickSettingTile(Icons.Rounded.Wifi, "Wi-Fi", Modifier.weight(1f)) {
                        val res = viewModel.executor.openDeviceSettings("wifi")
                        if (!res.success) viewModel.showMessage(res.summary)
                    }
                    QuickSettingTile(Icons.Rounded.Bluetooth, "Bluetooth", Modifier.weight(1f)) {
                        val res = viewModel.executor.openDeviceSettings("bluetooth")
                        if (!res.success) viewModel.showMessage(res.summary)
                    }
                    QuickSettingTile(Icons.Rounded.NetworkCell, "Mobile", Modifier.weight(1f)) {
                        val res = viewModel.executor.openDeviceSettings("network")
                        if (!res.success) viewModel.showMessage(res.summary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickSettingTile(Icons.Rounded.PhotoLibrary, "Gallery", Modifier.weight(1f)) {
                        val res = viewModel.executor.openGallery()
                        if (!res.success) viewModel.showMessage(res.summary)
                    }
                    QuickSettingTile(Icons.Rounded.Phone, "Dialer", Modifier.weight(1f)) {
                        val res = viewModel.executor.openDialer("")
                        if (!res.success) viewModel.showMessage(res.summary)
                    }
                    QuickSettingTile(Icons.Rounded.Settings, "App Info", Modifier.weight(1f)) {
                        val res = viewModel.executor.openAppSettings()
                        if (!res.success) viewModel.showMessage(res.summary)
                    }
                }
            }
        }

        // Volume Sliders
        item {
            GlassCard {
                Text("Volume Levels", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                VolumeSliderRow(
                    label = "Media",
                    value = snapshot.mediaVolume.toFloat() / snapshot.maxMediaVolume,
                    onChangeFinished = { pct -> viewModel.setVolume("media", pct) }
                )
                VolumeSliderRow(
                    label = "Ring",
                    value = snapshot.ringVolume.toFloat() / snapshot.maxRingVolume,
                    onChangeFinished = { pct -> viewModel.setVolume("ring", pct) }
                )
                VolumeSliderRow(
                    label = "Alarm",
                    value = snapshot.alarmVolume.toFloat() / snapshot.maxAlarmVolume,
                    onChangeFinished = { pct -> viewModel.setVolume("alarm", pct) }
                )
            }
        }

        // Quick Alarm & Timer
        item {
            GlassCard {
                Text("Alarm & Timer", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = alarmHour,
                        onValueChange = { if (it.length <= 2) alarmHour = it.filter(Char::isDigit) },
                        label = { Text("Hour") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = alarmMin,
                        onValueChange = { if (it.length <= 2) alarmMin = it.filter(Char::isDigit) },
                        label = { Text("Min") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val res = viewModel.executor.setAlarm(
                                alarmHour.toIntOrNull() ?: 7,
                                alarmMin.toIntOrNull() ?: 0,
                                "REN AI Alarm"
                            )
                            viewModel.showMessage(res.summary)
                        },
                        modifier = Modifier.testTag("set_alarm_button")
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Set")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60 to "1m", 300 to "5m", 600 to "10m", 1500 to "25m").forEach { (sec, lbl) ->
                        FilledTonalButton(
                            onClick = {
                                val res = viewModel.executor.setTimer(sec, "REN AI $lbl Timer")
                                viewModel.showMessage(res.summary)
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(lbl, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Contacts Search
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Contacts Search", style = MaterialTheme.typography.titleMedium)
                    Icon(Icons.Rounded.Contacts, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = contactQuery,
                        onValueChange = { contactQuery = it },
                        placeholder = { Text("Search name...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.READ_CONTACTS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                contactsSearched = true
                                viewModel.searchContacts(contactQuery)
                            } else contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                        },
                        modifier = Modifier.testTag("search_contacts_button")
                    ) {
                        Text("Find")
                    }
                }
                if (contactsSearched && contacts.isEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "No matching contacts found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (contacts.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    contacts.take(5).forEach { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.executor.openDialer(c.phoneNumber) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(c.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(c.phoneNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(label = "Dial", color = TealPulse)
                        }
                    }
                }
            }
        }

        // Authorized Notification Summary
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Notifications", style = MaterialTheme.typography.titleMedium)
                    }
                    StatusPill(
                        label = if (listenerConnected) "Authorized" else "Off",
                        color = if (listenerConnected) SignalGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "OTP, password, UPI & banking notifications are automatically skipped for privacy.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = { viewModel.executor.openDeviceSettings("notifications") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (listenerConnected) "Manage Notification Access" else "Enable Notification Access")
                }
                if (notifications.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    notifications.take(4).forEach { n ->
                        Text(
                            "• ${n.appName}: ${n.title} — ${n.textPreview}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Installed Apps Launcher
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Installed Apps (${installedApps.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = { viewModel.refreshInstalledApps() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh installed apps")
                    }
                }
                OutlinedTextField(
                    value = appFilter,
                    onValueChange = { appFilter = it },
                    placeholder = { Text("Filter apps...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                if (filteredApps.isEmpty()) {
                    Text(
                        "No matching launcher apps found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.clickable {
                                    viewModel.launchApp(app.label, app.packageName)
                                }
                            ) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSettingTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onChangeFinished: (Int) -> Unit
) {
    var local by rememberSaveable(value) { mutableStateOf(value.coerceIn(0f, 1f)) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(46.dp)
        )
        Slider(
            value = local,
            onValueChange = { local = it },
            onValueChangeFinished = { onChangeFinished((local * 100).toInt()) },
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${(local * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(34.dp)
        )
    }
}
