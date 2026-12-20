package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionTitle
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TealPulse
import com.example.ui.theme.AmberAlert

enum class HubDestination(val title: String) {
    MENU("Hub"),
    AUTOMATION("Automation"),
    PRODUCTIVITY("Productivity & Calendar"),
    FILES("Files & Vision"),
    MEMORY("AI Memory"),
    HISTORY("Task History"),
    SETTINGS("Settings")
}

@Composable
fun HubScreen(
    viewModel: MainViewModel,
    onRequestBiometricSettings: (onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val workflows by viewModel.workflows.collectAsStateWithLifecycle()
    val memories by viewModel.memoryItems.collectAsStateWithLifecycle()
    val history by viewModel.taskHistory.collectAsStateWithLifecycle()

    var current by rememberSaveable { mutableStateOf(HubDestination.MENU) }
    var quickWebQuery by rememberSaveable { mutableStateOf("") }

    if (current != HubDestination.MENU) {
        BackHandler { current = HubDestination.MENU }
        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { current = HubDestination.MENU },
                    modifier = Modifier.testTag("hub_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Hub")
                }
                Text(
                    text = current.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            when (current) {
                HubDestination.AUTOMATION -> AutomationScreen(viewModel, Modifier.weight(1f))
                HubDestination.PRODUCTIVITY -> ProductivityScreen(viewModel, Modifier.weight(1f))
                HubDestination.FILES -> FilesScreen(viewModel, Modifier.weight(1f))
                HubDestination.MEMORY -> MemoryScreen(viewModel, Modifier.weight(1f))
                HubDestination.HISTORY -> HistoryScreen(viewModel, Modifier.weight(1f))
                HubDestination.SETTINGS -> SettingsScreen(viewModel, Modifier.weight(1f))
                HubDestination.MENU -> {}
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(
                title = "Command Hub",
                subtitle = "${settings.ownerName} · Local-first private intelligence"
            )
        }

        // Quick Web Search bar
        item {
            GlassCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = ElectricBlue)
                    OutlinedTextField(
                        value = quickWebQuery,
                        onValueChange = { quickWebQuery = it },
                        placeholder = { Text("Quick web search...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (quickWebQuery.isNotBlank()) {
                                val res = viewModel.executor.searchWeb(quickWebQuery)
                                viewModel.showMessage(res.summary)
                                quickWebQuery = ""
                            }
                        }
                    ) {
                        Text("Go")
                    }
                }
            }
        }

        item {
            val activeWf = workflows.count { it.isEnabled && !it.isPaused }
            HubTile(
                icon = Icons.Rounded.AutoMode,
                title = "Automation Builder",
                subtitle = "$activeWf active · ${workflows.size} total WorkManager workflows",
                accent = CyberPurple,
                onClick = { current = HubDestination.AUTOMATION },
                tag = "hub_automation"
            )
        }

        item {
            val pendingRem = reminders.count { !it.isCompleted }
            HubTile(
                icon = Icons.Rounded.CalendarMonth,
                title = "Productivity & Calendar",
                subtitle = "$pendingRem pending reminders · notes, daily briefing & calendar",
                accent = ElectricBlue,
                onClick = { current = HubDestination.PRODUCTIVITY },
                tag = "hub_productivity"
            )
        }

        item {
            HubTile(
                icon = Icons.Rounded.FolderOpen,
                title = "Files & Vision Analysis",
                subtitle = "Analyze PDF, DOCX, TXT, screenshots & photos with Gemini",
                accent = TealPulse,
                onClick = { current = HubDestination.FILES },
                tag = "hub_files"
            )
        }

        item {
            HubTile(
                icon = Icons.Rounded.Memory,
                title = "Personal AI Memory",
                subtitle = "${memories.size} on-device items · view, edit, approve & export",
                accent = SignalGreen,
                onClick = { current = HubDestination.MEMORY },
                tag = "hub_memory"
            )
        }

        item {
            HubTile(
                icon = Icons.Rounded.History,
                title = "Task History & Audit Log",
                subtitle = "${history.size} recorded actions · risk levels & statuses",
                accent = AmberAlert,
                onClick = { current = HubDestination.HISTORY },
                tag = "hub_history"
            )
        }

        item {
            HubTile(
                icon = Icons.Rounded.MailOutline,
                title = "Email Draft Launcher",
                subtitle = "Compose & review drafts in Gmail (OAuth inbox sync optional)",
                accent = ElectricBlue,
                onClick = {
                    val res = viewModel.executor.draftEmail("", "", "")
                    viewModel.showMessage(res.summary)
                },
                tag = "hub_email"
            )
        }

        item {
            HubTile(
                icon = Icons.Rounded.Settings,
                title = "Settings & Security",
                subtitle = "Language (${settings.primaryLanguage}), theme, mode, biometric & API limits",
                accent = CyberPurple,
                onClick = {
                    if (settings.biometricLockEnabled) {
                        onRequestBiometricSettings { current = HubDestination.SETTINGS }
                    } else {
                        current = HubDestination.SETTINGS
                    }
                },
                tag = "hub_settings"
            )
        }
    }
}

@Composable
private fun HubTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
