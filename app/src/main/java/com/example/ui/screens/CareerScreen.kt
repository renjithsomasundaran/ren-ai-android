package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JobApplicationEntity
import com.example.ui.MainViewModel
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionTitle
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.SignalGreen

@Composable
fun CareerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val jobs by viewModel.jobApplications.collectAsStateWithLifecycle()
    val cvAnalysis by viewModel.cvAnalysisOutput.collectAsStateWithLifecycle()
    val isCvAnalyzing by viewModel.isCvAnalyzing.collectAsStateWithLifecycle()
    val coverLetter by viewModel.coverLetterOutput.collectAsStateWithLifecycle()
    val isGeneratingDoc by viewModel.isGeneratingJobDoc.collectAsStateWithLifecycle()

    val regions = listOf("Kerala", "All India", "Dubai", "United Arab Emirates")
    val roles = listOf(
        "Administration", "Office Management", "Operations Management",
        "HR Administration", "Payroll", "Inventory Management",
        "Warehouse Management", "Procurement", "Vendor Management",
        "MIS Reporting", "Sales Administration"
    )
    val portals = listOf("LinkedIn", "Naukri", "Indeed", "Bayt", "GulfTalent", "NaukriGulf")

    var selectedRegion by rememberSaveable { mutableStateOf("Dubai") }
    var selectedRole by rememberSaveable { mutableStateOf("Administration") }
    var companyInput by rememberSaveable { mutableStateOf("") }
    var locationInput by rememberSaveable { mutableStateOf("Dubai") }
    var applyUrlInput by rememberSaveable { mutableStateOf("") }
    var matchScoreInput by rememberSaveable { mutableStateOf("82") }
    var expReqInput by rememberSaveable { mutableStateOf("") }

    val cvPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.uploadAndAnalyzeCv(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionTitle(
                title = "Job Search Agent",
                subtitle = "CV analyzer, verified portal search, cover letters & tracker"
            )
        }

        // CV Upload & Gemini Analysis
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Main ATS CV", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = settings.cvFileName.ifBlank { "No CV uploaded yet (PDF / DOCX / TXT)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = {
                            cvPicker.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "text/plain"
                                )
                            )
                        },
                        modifier = Modifier.testTag("upload_cv_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("CV")
                    }
                }
                if (isCvAnalyzing) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("Analyzing CV with Gemini...", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (cvAnalysis.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = cvAnalysis,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Verified Job Portal Search
        item {
            GlassCard {
                Text("Search Verified Job Portals", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Opens official listings directly — never fabricates vacancies.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text("Region", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(regions) { region ->
                        FilterChip(
                            selected = selectedRegion == region,
                            onClick = {
                                selectedRegion = region
                                locationInput = region
                            },
                            label = { Text(region) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Priority Role", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(roles) { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(portals) { portal ->
                        FilledTonalButton(
                            onClick = {
                                val res = viewModel.executor.openJobPortalSearch(selectedRole, selectedRegion, portal)
                                viewModel.showMessage(res.summary)
                            },
                            modifier = Modifier.testTag("portal_${portal.lowercase()}")
                        ) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(portal)
                        }
                    }
                }
            }
        }

        // Personalized Cover Letter & Recruiter Message Generator
        item {
            GlassCard {
                Text("AI Application Drafter", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = companyInput,
                    onValueChange = { companyInput = it },
                    label = { Text("Company name (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = locationInput,
                        onValueChange = { locationInput = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = matchScoreInput,
                        onValueChange = { matchScoreInput = it.filter(Char::isDigit).take(3) },
                        label = { Text("Match %") },
                        singleLine = true,
                        modifier = Modifier.width(92.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = applyUrlInput,
                    onValueChange = { applyUrlInput = it },
                    label = { Text("Verified application URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = expReqInput,
                    onValueChange = { expReqInput = it },
                    label = { Text("Experience requirement (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Button(
                            onClick = {
                                viewModel.generateJobDocument("ATS Cover Letter", selectedRole, companyInput, locationInput)
                            },
                            enabled = !isGeneratingDoc,
                            modifier = Modifier.testTag("generate_cover_letter_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cover Letter")
                        }
                    }
                    item {
                        FilledTonalButton(
                            onClick = {
                                viewModel.generateJobDocument("Recruiter WhatsApp/Email Message", selectedRole, companyInput, locationInput)
                            },
                            enabled = !isGeneratingDoc
                        ) {
                            Text("Recruiter Note")
                        }
                    }
                    item {
                        FilledTonalButton(
                            onClick = {
                                viewModel.generateJobDocument("LinkedIn Referral Request", selectedRole, companyInput, locationInput)
                            },
                            enabled = !isGeneratingDoc
                        ) {
                            Text("Referral Msg")
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = {
                                viewModel.addJobToTracker(
                                    role = selectedRole,
                                    company = companyInput.ifBlank { "Pending Company" },
                                    location = locationInput.ifBlank { selectedRegion },
                                    region = selectedRegion,
                                    experienceReq = expReqInput,
                                    applyUrl = applyUrlInput,
                                    matchScore = matchScoreInput.toIntOrNull() ?: 0
                                )
                            },
                            modifier = Modifier.testTag("save_job_tracker_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Track Job")
                        }
                    }
                }

                if (isGeneratingDoc) {
                    Spacer(Modifier.height(8.dp))
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }

                if (coverLetter.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(coverLetter, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            Row {
                                IconButton(onClick = { viewModel.copyToClipboard("Job Draft", coverLetter) }) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy draft", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { viewModel.shareText("$selectedRole Draft", coverLetter) }) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share draft", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Application Tracker List
        item {
            SectionTitle(title = "Application Tracker (${jobs.size})", subtitle = "Includes duplicate detection · manual approval before submit")
        }

        if (jobs.isEmpty()) {
            item {
                EmptyHintCard(
                    icon = Icons.Rounded.WorkOutline,
                    title = "No tracked applications yet",
                    hint = "Search portals above and tap 'Track Job' to save real leads and cover letters here."
                )
            }
        } else {
            items(jobs, key = { it.id }) { job ->
                TrackedJobCard(
                    job = job,
                    onStatusChange = { next -> viewModel.updateJobStatus(job, next) },
                    onOpenLink = {
                        val res = if (job.applyUrl.isNotBlank()) {
                            viewModel.executor.openExternalUrl(job.applyUrl)
                        } else {
                            viewModel.executor.openJobPortalSearch(job.role, job.region, "linkedin")
                        }
                        viewModel.showMessage(res.summary)
                    },
                    onDelete = { viewModel.deleteJob(job) }
                )
            }
        }
    }
}

@Composable
private fun TrackedJobCard(
    job: JobApplicationEntity,
    onStatusChange: (String) -> Unit,
    onOpenLink: () -> Unit,
    onDelete: () -> Unit
) {
    val nextStatus = when (job.status) {
        "SAVED" -> "PREPARED"
        "PREPARED" -> "APPLIED"
        "APPLIED" -> "INTERVIEW"
        else -> "SAVED"
    }
    val statusColor = when (job.status) {
        "APPLIED", "INTERVIEW" -> SignalGreen
        "PREPARED" -> AmberAlert
        else -> MaterialTheme.colorScheme.primary
    }

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(job.role, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${job.company} · ${job.location} (${job.region})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (job.experienceReq.isNotBlank()) {
                    Text(
                        "Exp: ${job.experienceReq}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (job.matchScore > 0) {
                StatusPill(label = "${job.matchScore}%", color = SignalGreen)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = statusColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onStatusChange(nextStatus) }
            ) {
                Text(
                    text = "${job.status} →",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row {
                IconButton(onClick = onOpenLink) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = "Open job link", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete job", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
