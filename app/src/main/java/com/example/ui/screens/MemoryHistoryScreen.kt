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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MemoryItemEntity
import com.example.ui.MainViewModel
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SignalGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun MemoryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val items by viewModel.memoryItems.collectAsStateWithLifecycle()
    val categories = listOf("PROFILE", "PREFERENCE", "CAREER", "ROUTINE", "INSTRUCTION", "APP")
    var category by rememberSaveable { mutableStateOf("PREFERENCE") }
    var label by rememberSaveable { mutableStateOf("") }
    var value by rememberSaveable { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<MemoryItemEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("On-Device Personal Memory", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Stored locally in Room. Passwords, OTPs & card details are blocked.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(onClick = { viewModel.shareText("REN AI Memory Export", viewModel.exportMemoryText()) }) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export")
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Value") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.addMemory(category, label, value)
                        label = ""
                        value = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_memory_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save Memory")
                }
            }
        }

        items(items, key = { it.id }) { mem ->
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(label = mem.category, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(mem.label, style = MaterialTheme.typography.titleSmall)
                        Text(mem.value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = mem.isApproved, onCheckedChange = { viewModel.toggleMemoryApproved(mem) })
                        IconButton(onClick = { editingItem = mem }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit memory item", modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { viewModel.deleteMemory(mem) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete memory item", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { target ->
        var editCat by remember(target.id) { mutableStateOf(target.category) }
        var editLabel by remember(target.id) { mutableStateOf(target.label) }
        var editValue by remember(target.id) { mutableStateOf(target.value) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Edit Memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = editCat == cat,
                                onClick = { editCat = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = editLabel,
                        onValueChange = { editLabel = it },
                        label = { Text("Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editValue,
                        onValueChange = { editValue = it },
                        label = { Text("Value") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateMemoryItem(target, editCat, editLabel, editValue)
                    editingItem = null
                }) { Text("Save") }
            },
            dismissButton = {
                OutlinedButton(onClick = { editingItem = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun HistoryScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.taskHistory.collectAsStateWithLifecycle()
    val fmt = remember {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${logs.size} Activity Entries", style = MaterialTheme.typography.titleMedium)
                if (logs.isNotEmpty()) {
                    OutlinedButton(onClick = { viewModel.clearTaskHistory() }) {
                        Text("Clear")
                    }
                }
            }
        }
        if (logs.isEmpty()) {
            item {
                EmptyHintCard(
                    icon = Icons.Rounded.History,
                    title = "No tasks logged yet",
                    hint = "Every action, approval, cancellation, and error is transparently logged here."
                )
            }
        } else {
            items(logs, key = { it.id }) { log ->
                val color = when (log.status) {
                    "COMPLETED" -> SignalGreen
                    "FAILED", "REJECTED" -> EmergencyRed
                    "AWAITING_APPROVAL" -> AmberAlert
                    else -> MaterialTheme.colorScheme.primary
                }
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = log.status, color = color)
                        Text(
                            fmt.format(Date(log.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(log.command, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${log.toolName} · Risk: ${log.riskLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (log.detail.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(log.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
