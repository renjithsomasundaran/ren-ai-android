package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.agent.AgentStatus
import com.example.ui.components.ApprovalDialog
import com.example.ui.components.RenTopHeader
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.DeviceControlScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.ElectricBlue

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    AGENT("Agent", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    CONTROL("Control", Icons.Rounded.Tune, Icons.Outlined.Tune),
    JOBS("Jobs", Icons.Rounded.Work, Icons.Outlined.WorkOutline),
    STUDIO("Studio", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    HUB("Hub", Icons.Rounded.GridView, Icons.Outlined.GridView)
}

@Composable
fun RenAiApp(
    viewModel: MainViewModel,
    onRequestBiometricSettings: (onSuccess: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val status by viewModel.agentStatus.collectAsStateWithLifecycle()
    val pendingApproval by viewModel.pendingApproval.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val isStudioBusy by viewModel.isStudioGenerating.collectAsStateWithLifecycle()
    val isCvBusy by viewModel.isCvAnalyzing.collectAsStateWithLifecycle()
    val isFileBusy by viewModel.isFileAnalyzing.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.AGENT) }
    val snackbarHostState = remember { SnackbarHostState() }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            try {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } catch (_: Exception) {
                viewModel.showMessage("Notification permission can be enabled later in Android Settings.")
            }
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val isBusy = status is AgentStatus.Listening ||
        status is AgentStatus.Thinking ||
        status is AgentStatus.Planning ||
        status is AgentStatus.Executing ||
        isStudioBusy || isCvBusy || isFileBusy

    val istTime by produceState(initialValue = viewModel.currentIstTimeLabel()) {
        while (true) {
            delay(60_000L)
            value = viewModel.currentIstTimeLabel()
        }
    }
    val bgBase = MaterialTheme.colorScheme.background
    val glowPrimary = ElectricBlue.copy(alpha = if (settings.darkTheme) 0.14f else 0.08f)
    val glowSecondary = CyberPurple.copy(alpha = if (settings.darkTheme) 0.14f else 0.06f)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBase)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowPrimary, Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.12f),
                        radius = size.width * 0.8f
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.12f),
                    radius = size.width * 0.8f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowSecondary, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.width * 0.75f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.72f),
                    radius = size.width * 0.75f
                )
            }
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 4.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    RenTopHeader(
                        assistantName = settings.assistantName,
                        modeLabel = settings.agentMode,
                        istTime = istTime,
                        status = status,
                        isBusy = isBusy,
                        onStopClick = { viewModel.emergencyStop() }
                    )

                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tabTransition",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            AppTab.AGENT -> AssistantScreen(viewModel)
                            AppTab.CONTROL -> DeviceControlScreen(viewModel)
                            AppTab.JOBS -> CareerScreen(viewModel)
                            AppTab.STUDIO -> StudioScreen(viewModel)
                            AppTab.HUB -> HubScreen(
                                viewModel = viewModel,
                                onRequestBiometricSettings = onRequestBiometricSettings
                            )
                        }
                    }
                }
            }
        }
    }

    pendingApproval?.let { approval ->
        ApprovalDialog(
            approval = approval,
            onApprove = { viewModel.approvePendingAction() },
            onReject = { viewModel.rejectPendingAction() }
        )
    }
}
