package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.WorkflowEntity
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.SignalGreen

@Composable
fun AutomationScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val workflows by viewModel.workflows.collectAsStateWithLifecycle()

    var newName by rememberSaveable { mutableStateOf("") }
    var newCommand by rememberSaveable { mutableStateOf("") }
    var trigger by rememberSaveable { mutableStateOf("DAILY_TIME") }
    var hour by rememberSaveable { mutableStateOf("8") }
    var minute by rememberSaveable { mutableStateOf("00") }
    var editingWf by remember { mutableStateOf<WorkflowEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = AmberAlert.copy(alpha = 0.4f)) {
                Text("Background Execution Notice", style = MaterialTheme.typography.titleSmall, color = AmberAlert)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Android Doze mode and OEM battery optimization may delay WorkManager schedules. Sensitive actions never execute silently without your explicit approval.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { viewModel.executor.openDeviceSettings("battery_optimization") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.BatterySaver, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Battery Optimization Settings")
                }
            }
        }

        item {
            GlassCard {
                Text("Create Workflow", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Workflow name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newCommand,
                    onValueChange = { newCommand = it },
                    label = { Text("Command prompt") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("DAILY_TIME", "MANUAL", "REMINDER").forEach { t ->
                        FilterChip(
                            selected = trigger == t,
                            onClick = { trigger = t },
                            label = { Text(t.replace("_", " ")) }
                        )
                    }
                }
                if (trigger == "DAILY_TIME") {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hour,
                            onValueChange = { hour = it.filter(Char::isDigit).take(2) },
                            label = { Text("Hour (IST)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minute,
                            onValueChange = { minute = it.filter(Char::isDigit).take(2) },
                            label = { Text("Minute") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        viewModel.addWorkflow(
                            name = newName,
                            command = newCommand,
                            triggerType = trigger,
                            hour = hour.toIntOrNull() ?: 8,
                            minute = minute.toIntOrNull() ?: 0
                        )
                        newName = ""
                        newCommand = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Workflow")
                }
            }
        }

        item {
            SectionTitle(title = "Your Workflows (${workflows.size})")
        }

        items(workflows, key = { it.id }) { wf ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(wf.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (wf.triggerType == "DAILY_TIME") "Daily %02d:%02d IST".format(wf.scheduleHour, wf.scheduleMinute)
                            else wf.triggerType,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Switch(
                        checked = wf.isEnabled,
                        onCheckedChange = { viewModel.toggleWorkflowEnabled(wf, it) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(wf.promptCommand, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                StatusPill(
                    label = wf.lastStatus,
                    color = if (wf.isEnabled && !wf.isPaused) SignalGreen else AmberAlert
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(onClick = { viewModel.runWorkflowNow(wf) }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("Run")
                    }
                    FilledTonalButton(onClick = { viewModel.pauseWorkflow(wf) }) {
                        Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(if (wf.isPaused) "Resume" else "Pause")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { editingWf = wf }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit workflow", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { viewModel.deleteWorkflow(wf) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workflow", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    editingWf?.let { wf ->
        var editName by remember(wf.id) { mutableStateOf(wf.name) }
        var editCmd by remember(wf.id) { mutableStateOf(wf.promptCommand) }
        var editTrigger by remember(wf.id) { mutableStateOf(wf.triggerType) }
        var editHour by remember(wf.id) { mutableStateOf(wf.scheduleHour.toString()) }
        var editMin by remember(wf.id) { mutableStateOf("%02d".format(wf.scheduleMinute)) }

        AlertDialog(
            onDismissRequest = { editingWf = null },
            title = { Text("Edit Workflow") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editCmd,
                        onValueChange = { editCmd = it },
                        label = { Text("Command prompt") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAILY_TIME", "MANUAL").forEach { t ->
                            FilterChip(
                                selected = editTrigger == t,
                                onClick = { editTrigger = t },
                                label = { Text(t.replace("_", " ")) }
                            )
                        }
                    }
                    if (editTrigger == "DAILY_TIME") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editHour,
                                onValueChange = { editHour = it.filter(Char::isDigit).take(2) },
                                label = { Text("Hour") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = editMin,
                                onValueChange = { editMin = it.filter(Char::isDigit).take(2) },
                                label = { Text("Min") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateWorkflowDetails(
                        wf = wf,
                        name = editName,
                        command = editCmd,
                        triggerType = editTrigger,
                        hour = editHour.toIntOrNull() ?: 8,
                        minute = editMin.toIntOrNull() ?: 0
                    )
                    editingWf = null
                }) { Text("Save") }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingWf = null }) { Text("Cancel") }
            }
        )
    }
}
