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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionTitle
import com.example.ui.theme.NotoSansMalayalamFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ProductivityScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val isBriefing by viewModel.isGeneratingBriefing.collectAsStateWithLifecycle()
    val briefingLivePreview by viewModel.briefingLivePreview.collectAsStateWithLifecycle()
    val displayedBriefing = briefingLivePreview.ifBlank { settings.lastBriefing }

    var remTitle by rememberSaveable { mutableStateOf("") }
    var remMins by rememberSaveable { mutableStateOf("60") }
    var remRepeat by rememberSaveable { mutableStateOf("NONE") }
    var noteTitle by rememberSaveable { mutableStateOf("") }
    var noteBody by rememberSaveable { mutableStateOf("") }

    val fmt = remember {
        SimpleDateFormat("dd MMM · hh:mm a", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Briefing
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily AI Briefing", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = { viewModel.generateDailyBriefing() },
                        enabled = !isBriefing
                    ) {
                        if (isBriefing) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Generate")
                    }
                }
                if (displayedBriefing.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        displayedBriefing,
                        fontFamily = NotoSansMalayalamFontFamily,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(8.dp))
                FilledTonalButton(
                    onClick = {
                        val res = viewModel.executor.createCalendarEvent(
                            title = remTitle.ifBlank { "Daily Planning" },
                            description = noteBody,
                            location = "",
                            startAtMillis = System.currentTimeMillis() + 3600_000L
                        )
                        viewModel.showMessage(res.summary)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Event to Google/System Calendar")
                }
            }
        }

        // Reminders
        item {
            GlassCard {
                Text("Add Reminder", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = remTitle,
                    onValueChange = { remTitle = it },
                    label = { Text("Reminder title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("15" to "15m", "60" to "1h", "180" to "3h", "1440" to "1d").forEach { (m, label) ->
                        androidx.compose.material3.FilterChip(
                            selected = remMins == m,
                            onClick = { remMins = m },
                            label = { Text(label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NONE" to "Once", "DAILY" to "Daily", "WEEKLY" to "Weekly").forEach { (r, label) ->
                        androidx.compose.material3.FilterChip(
                            selected = remRepeat == r,
                            onClick = { remRepeat = r },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = remMins,
                        onValueChange = { remMins = it.filter(Char::isDigit).take(5) },
                        label = { Text("Minutes from now") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            viewModel.addReminder(remTitle, "", remMins.toLongOrNull() ?: 60L, remRepeat)
                            remTitle = ""
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("Save")
                    }
                }
            }
        }

        if (reminders.isNotEmpty()) {
            item { SectionTitle(title = "Reminders (${reminders.size})") }
            items(reminders, key = { it.id }) { rem ->
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = rem.isCompleted, onCheckedChange = { viewModel.toggleReminder(rem) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rem.title,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (rem.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = fmt.format(Date(rem.dueAtMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.deleteReminder(rem) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete reminder")
                        }
                    }
                }
            }
        }

        // Notes
        item {
            GlassCard {
                Text("Quick Note (Offline)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = noteBody,
                    onValueChange = { noteBody = it },
                    label = { Text("Note content") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.addNote(noteTitle, noteBody, "General")
                        noteTitle = ""
                        noteBody = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Note")
                }
            }
        }

        if (notes.isNotEmpty()) {
            item { SectionTitle(title = "Notes (${notes.size})") }
            items(notes, key = { it.id }) { note ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(note.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.deleteNote(note) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note")
                        }
                    }
                    Text(note.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
