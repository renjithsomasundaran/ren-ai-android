package com.example.ui.screens

import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.agent.AgentMode
import com.example.ui.MainViewModel
import com.google.firebase.FirebaseApp
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SignalGreen

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var assistantName by rememberSaveable(settings.assistantName) { mutableStateOf(settings.assistantName) }
    var ownerName by rememberSaveable(settings.ownerName) { mutableStateOf(settings.ownerName) }
    var voiceRateDraft by rememberSaveable(settings.voiceRate) { mutableFloatStateOf(settings.voiceRate) }
    var showClearMemoryDialog by remember { mutableStateOf(false) }

    val biometricSupported = remember(context) {
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }
    val firebaseInitialized = remember(context) {
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Operating Mode
        item {
            GlassCard {
                Text("Operating Mode", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AgentMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.agentMode == mode.name,
                            onClick = { viewModel.updateSettings { it.copy(agentMode = mode.name) } },
                            label = { Text(mode.label) }
                        )
                    }
                }
                val currentDesc = AgentMode.entries.firstOrNull { it.name == settings.agentMode }?.shortDesc.orEmpty()
                Text(currentDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Identity & Personalization (batched Save avoids excessive DataStore disk writes)
        item {
            GlassCard {
                Text("Assistant Identity", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = assistantName,
                    onValueChange = { assistantName = it },
                    label = { Text("Assistant Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Owner Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.updateSettings { s ->
                            s.copy(
                                assistantName = assistantName.trim().ifBlank { "REN AI" },
                                ownerName = ownerName.trim().ifBlank { "Owner" }
                            )
                        }
                        viewModel.showMessage("Identity saved")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Name & Profile")
                }
                Spacer(Modifier.height(8.dp))
                Text("Default Language", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Malayalam", "English", "Mixed").forEach { lang ->
                        FilterChip(
                            selected = settings.primaryLanguage == lang,
                            onClick = { viewModel.updateSettings { it.copy(primaryLanguage = lang) } },
                            label = { Text(lang) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Personality", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Helpful & Concise", "Executive", "Friendly").forEach { p ->
                        FilterChip(
                            selected = settings.personality == p,
                            onClick = { viewModel.updateSettings { it.copy(personality = p) } },
                            label = { Text(p) }
                        )
                    }
                }
            }
        }

        // Voice & Theme
        item {
            GlassCard {
                Text("Voice & Appearance", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Spoken replies (TTS)", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.voiceOutputEnabled,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(voiceOutputEnabled = enabled) } }
                    )
                }
                Text("Voice speed: ${"%.1f".format(voiceRateDraft)}x", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = voiceRateDraft,
                    onValueChange = { r -> voiceRateDraft = r },
                    onValueChangeFinished = {
                        val clamped = voiceRateDraft.coerceIn(0.7f, 1.4f)
                        viewModel.updateSettings { it.copy(voiceRate = clamped) }
                    },
                    valueRange = 0.7f..1.4f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Navy Theme", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.darkTheme,
                        onCheckedChange = { dark -> viewModel.updateSettings { it.copy(darkTheme = dark) } }
                    )
                }
            }
        }

        // Security
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Security", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        label = if (biometricSupported) "Hardware Ready" else "Unavailable",
                        color = if (biometricSupported) SignalGreen else AmberAlert
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric lock for Settings", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (biometricSupported) "Requires fingerprint or device PIN/pattern."
                            else "Set up a screen lock or fingerprint in Android Settings to enable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.biometricLockEnabled && biometricSupported,
                        enabled = biometricSupported,
                        onCheckedChange = { locked -> viewModel.updateSettings { it.copy(biometricLockEnabled = locked) } }
                    )
                }
            }
        }

        // Usage & Cost Dashboard
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily AI Usage Limit", style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        label = "${settings.apiCallsToday} / ${settings.dailyApiLimit}",
                        color = if (settings.apiCallsToday < settings.dailyApiLimit) ElectricBlue else MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (settings.apiCallsToday.toFloat() / settings.dailyApiLimit.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(50, 100, 200).forEach { limit ->
                        FilterChip(
                            selected = settings.dailyApiLimit == limit,
                            onClick = { viewModel.updateSettings { it.copy(dailyApiLimit = limit) } },
                            label = { Text("$limit/day") }
                        )
                    }
                    OutlinedButton(onClick = { viewModel.resetApiCount() }) {
                        Text("Reset")
                    }
                }
            }
        }

        // Honest Integration Status
        item {
            GlassCard {
                Text("Integration Status", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                IntegrationRow(
                    "Firebase AI Logic + App Check",
                    if (firebaseInitialized) "Initialized" else "Not configured",
                    if (firebaseInitialized) SignalGreen else AmberAlert
                )
                IntegrationRow("Local Room DB & DataStore", "Active", SignalGreen)
                IntegrationRow("Voice (SpeechRecognizer + TTS)", "Active", SignalGreen)
                IntegrationRow("WorkManager Scheduling", "Active", SignalGreen)
                IntegrationRow("Cloud Firestore & Google Sign-In", "Optional (off)", CyberPurple)
                IntegrationRow("Gmail / Calendar / Drive OAuth", "Intents active", CyberPurple)
                IntegrationRow("MediaProjection Screen Capture", "Photo Picker active", CyberPurple)
                IntegrationRow("Gemini Image/Video Gen", "Prompts ready (Blaze needed)", CyberPurple)
                Spacer(Modifier.height(6.dp))
                Text(
                    "REN AI v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.clearChat() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear Conversation History")
                }
                OutlinedButton(
                    onClick = { showClearMemoryDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear All Local Memory", color = EmergencyRed)
                }
            }
        }
    }

    if (showClearMemoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearMemoryDialog = false },
            title = { Text("Clear Local Memory?") },
            text = { Text("This deletes all saved profile preferences, instructions, and routines stored on this device. This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllMemory()
                        showClearMemoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) { Text("Delete All") }
            },
            dismissButton = {
                OutlinedButton(onClick = { showClearMemoryDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun IntegrationRow(name: String, status: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        StatusPill(label = status, color = color)
    }
}
