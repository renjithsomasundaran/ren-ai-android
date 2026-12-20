package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agent.AgentStatus
import com.example.data.ChatMessageEntity
import com.example.ui.MainViewModel
import com.example.ui.components.AiVoiceOrb
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceWaveform
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.NotoSansMalayalamFontFamily
import com.example.ui.theme.SignalGreen
import com.example.ui.theme.TealPulse

@Composable
fun AssistantScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val status by viewModel.agentStatus.collectAsStateWithLifecycle()
    val isListening by viewModel.voiceManager.isListening.collectAsStateWithLifecycle()
    val rmsLevel by viewModel.voiceManager.rmsLevel.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.voiceManager.partialTranscript.collectAsStateWithLifecycle()
    val voiceError by viewModel.voiceManager.voiceError.collectAsStateWithLifecycle()
    val attachedDoc by viewModel.attachedDoc.collectAsStateWithLifecycle()
    val attachedImageName by viewModel.attachedImageName.collectAsStateWithLifecycle()

    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleVoiceListening()
        } else {
            viewModel.showMessage("Microphone permission is needed for voice commands.")
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.attachImage(uri)
    }

    val docPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.attachDocument(uri)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    LaunchedEffect(voiceError) {
        voiceError?.let {
            viewModel.showMessage(it)
            viewModel.voiceManager.clearError()
        }
    }

    val quickChips = listOf(
        "നാളെ രാവിലെ 7 മണിക്ക് അലാറം വെക്കൂ",
        "ഫ്ലാഷ്‌ലൈറ്റ് ഓൺ ചെയ്യൂ",
        "Open WhatsApp",
        "Battery status",
        "Search Admin jobs in Dubai",
        "ഇന്നത്തെ ഡെയ്ലി പ്ലാൻ തരൂ"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Orb Card
            item(key = "hero_orb") {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier.widthIn(max = 560.dp),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val statusText = when (status) {
                                AgentStatus.Idle -> "Ready · Tap orb to speak (${settings.primaryLanguage})"
                                AgentStatus.Listening -> if (partialTranscript.isNotBlank()) "\"$partialTranscript\"" else "Listening..."
                                is AgentStatus.Thinking -> (status as AgentStatus.Thinking).label
                                is AgentStatus.Planning -> (status as AgentStatus.Planning).label
                                is AgentStatus.Executing -> "Executing ${(status as AgentStatus.Executing).toolName}..."
                                is AgentStatus.AwaitingApproval -> "Waiting approval: ${(status as AgentStatus.AwaitingApproval).toolName}"
                                is AgentStatus.Completed -> "Done · ${(status as AgentStatus.Completed).summary}"
                                is AgentStatus.Failed -> (status as AgentStatus.Failed).message
                            }
                            val statusColor = when (status) {
                                AgentStatus.Listening -> TealPulse
                                is AgentStatus.Thinking, is AgentStatus.Planning -> CyberPurple
                                is AgentStatus.Executing -> ElectricBlue
                                is AgentStatus.AwaitingApproval -> AmberAlert
                                is AgentStatus.Completed -> SignalGreen
                                is AgentStatus.Failed -> EmergencyRed
                                AgentStatus.Idle -> ElectricBlue
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) viewModel.toggleVoiceListening()
                                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                    .testTag("voice_orb_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                AiVoiceOrb(status = status, rmsLevel = rmsLevel, size = 156.dp)
                            }

                            VoiceWaveform(
                                active = isListening || status is AgentStatus.Thinking || status is AgentStatus.Executing,
                                rmsLevel = if (isListening) rmsLevel else 0.55f,
                                color = statusColor
                            )
                            Spacer(Modifier.height(6.dp))
                            StatusPill(label = statusText, color = statusColor)
                        }
                    }
                }
            }

            // Quick Action Chips
            item(key = "quick_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(quickChips) { prompt ->
                        AssistChip(
                            onClick = { viewModel.sendUserCommand(prompt) },
                            label = {
                                Text(
                                    text = prompt,
                                    fontFamily = NotoSansMalayalamFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("quick_chip")
                        )
                    }
                }
            }

            // Conversation stream
            items(messages, key = { it.id }) { msg ->
                ChatBubble(
                    message = msg,
                    onSpeak = {
                        viewModel.voiceManager.speak(msg.content, settings.primaryLanguage, settings.voiceRate)
                    },
                    onCopy = { viewModel.copyToClipboard("REN AI", msg.content) }
                )
            }
        }

        // Attachment preview chips
        if (attachedDoc != null || attachedImageName != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                attachedDoc?.let {
                    StatusPill(label = "Doc: ${it.fileName.take(20)}", color = ElectricBlue)
                }
                attachedImageName?.let {
                    StatusPill(label = "Image: ${it.take(18)}", color = CyberPurple)
                }
                IconButton(onClick = { viewModel.clearAttachments() }) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Remove attachment",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom Command Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("attach_image_button")
                ) {
                    Icon(
                        Icons.Rounded.Image,
                        contentDescription = "Attach image for Gemini analysis",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        docPicker.launch(arrayOf("text/plain", "application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                    },
                    modifier = Modifier.testTag("attach_doc_button")
                ) {
                    Icon(
                        Icons.Rounded.AttachFile,
                        contentDescription = "Attach document",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = "Ask or command (മലയാളം / English)...",
                            fontFamily = NotoSansMalayalamFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("command_input")
                )

                Spacer(Modifier.width(4.dp))

                if (inputText.isNotBlank()) {
                    IconButton(
                        onClick = {
                            val cmd = inputText
                            inputText = ""
                            viewModel.sendUserCommand(cmd)
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(ElectricBlue, CyberPurple))
                            )
                            .testTag("send_command_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send command",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) viewModel.toggleVoiceListening()
                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isListening) EmergencyRed else MaterialTheme.colorScheme.primaryContainer
                            )
                            .testTag("mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isListening) "Stop voice input" else "Start voice command",
                            tint = if (isListening) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessageEntity,
    onSpeak: () -> Unit,
    onCopy: () -> Unit
) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 330.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = when {
                isUser -> MaterialTheme.colorScheme.primaryContainer
                message.isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
            },
            border = if (!isUser) {
                BorderStroke(
                    1.dp,
                    if (message.isError) EmergencyRed.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            } else null
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!isUser && (!message.toolName.isNullOrBlank() || !message.toolStatus.isNullOrBlank())) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val ok = message.toolStatus == "COMPLETED" || message.toolStatus == "READY"
                        Icon(
                            imageVector = if (message.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (message.isError) EmergencyRed else if (ok) SignalGreen else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = listOfNotNull(message.toolName, message.toolStatus).joinToString(" · "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = message.content,
                    fontFamily = NotoSansMalayalamFontFamily,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when {
                        isUser -> MaterialTheme.colorScheme.onPrimaryContainer
                        message.isError -> MaterialTheme.colorScheme.onErrorContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )

                if (!isUser && !message.planSteps.isNullOrBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "Execution Plan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        message.planSteps.lines().filter { it.isNotBlank() }.forEachIndexed { idx, step ->
                            Text(
                                "${idx + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (!isUser) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onSpeak) {
                            Icon(
                                Icons.Rounded.VolumeUp,
                                contentDescription = "Read message aloud",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onCopy) {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = "Copy response",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
