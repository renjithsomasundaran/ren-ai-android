package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.NotoSansMalayalamFontFamily

@Composable
fun StudioScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val output by viewModel.studioOutput.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isStudioGenerating.collectAsStateWithLifecycle()
    val imageName by viewModel.studioImageName.collectAsStateWithLifecycle()
    val drafts by viewModel.contentDrafts.collectAsStateWithLifecycle()

    val contentTypes = listOf(
        "Malayalam YouTube Script",
        "Instagram Caption",
        "Video Titles & Hooks",
        "Trending Hashtags",
        "Gemini Image Prompt",
        "AI Video Prompt",
        "Ad Concept",
        "LinkedIn Post",
        "Professional Email"
    )
    val languages = listOf("Malayalam", "English", "Mixed")

    var selectedType by rememberSaveable { mutableStateOf(contentTypes.first()) }
    var selectedLang by rememberSaveable { mutableStateOf("Malayalam") }
    var topic by rememberSaveable { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.attachStudioImage(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(
                title = "Content Creator",
                subtitle = "Malayalam scripts, captions, prompts, emails & LinkedIn posts"
            )
        }

        item {
            GlassCard {
                Text("Format", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(contentTypes) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Language", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    languages.forEach { lang ->
                        FilterChip(
                            selected = selectedLang == lang,
                            onClick = { selectedLang = lang },
                            label = { Text(lang) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic / brief (മലയാളം / English)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_topic_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Attach")
                    }
                    Button(
                        onClick = { viewModel.generateStudioContent(selectedType, topic, selectedLang) },
                        enabled = !isGenerating,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_generate_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (isGenerating) "Creating..." else "Generate")
                    }
                }
                if (imageName != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(label = "Image: ${imageName!!.take(22)}", color = CyberPurple)
                        IconButton(onClick = { viewModel.clearStudioImage() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove studio image", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        if (output.isNotBlank()) {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = selectedType, color = MaterialTheme.colorScheme.primary)
                        Row {
                            IconButton(onClick = { viewModel.copyToClipboard(selectedType, output) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy content", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.saveStudioDraft(selectedType, topic, selectedLang) }) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save draft", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.shareText(selectedType, output) }) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share content", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = output,
                            fontFamily = NotoSansMalayalamFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        if (drafts.isNotEmpty()) {
            item {
                SectionTitle(title = "Saved Drafts (${drafts.size})")
            }
            items(drafts, key = { it.id }) { draft ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(draft.contentType, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(draft.topic, style = MaterialTheme.typography.titleSmall)
                        }
                        Row {
                            IconButton(onClick = { viewModel.copyToClipboard(draft.topic, draft.outputText) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy draft", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { viewModel.deleteDraft(draft) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete draft", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        draft.outputText,
                        fontFamily = NotoSansMalayalamFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 4
                    )
                }
            }
        }
    }
}
