package com.example.agent

sealed interface AgentStatus {
    data object Idle : AgentStatus
    data object Listening : AgentStatus
    data class Thinking(val label: String = "Thinking...") : AgentStatus
    data class Planning(val label: String = "Planning steps...") : AgentStatus
    data class Executing(val toolName: String) : AgentStatus
    data class AwaitingApproval(val toolName: String) : AgentStatus
    data class Completed(val summary: String) : AgentStatus
    data class Failed(val message: String) : AgentStatus
}

enum class RiskLevel(val label: String) {
    LOW("Low Risk"),
    MEDIUM("Medium Risk"),
    HIGH("Confirmation Required")
}

enum class AgentMode(val label: String, val shortDesc: String) {
    ASSISTANT("Assistant", "Answers & prepares content only"),
    ACTION("Action", "Executes authorized mobile actions"),
    AUTOMATION("Automation", "Runs approved scheduled workflows")
}

data class ToolDefinition(
    val name: String,
    val displayName: String,
    val description: String,
    val requiredPermission: String? = null,
    val riskLevel: RiskLevel,
    val requiresConfirmation: Boolean,
    val parameterKeys: List<String>
)

data class PlannedAgentResponse(
    val intent: String,
    val replyText: String,
    val planSteps: List<String>,
    val toolName: String?,
    val arguments: Map<String, String>,
    val needsClarification: Boolean,
    val riskNote: String?
)

data class PendingApproval(
    val id: String,
    val userCommand: String,
    val tool: ToolDefinition,
    val arguments: Map<String, String>,
    val planSteps: List<String>,
    val assistantPreview: String,
    val riskNote: String?
)

data class AgentExecutionResult(
    val success: Boolean,
    val summary: String,
    val detail: String = ""
)

data class DeviceSnapshot(
    val batteryPercent: Int = -1,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 0f,
    val chargingSource: String = "Battery",
    val flashlightOn: Boolean = false,
    val hasFlash: Boolean = false,
    val mediaVolume: Int = 0,
    val maxMediaVolume: Int = 15,
    val ringVolume: Int = 0,
    val maxRingVolume: Int = 7,
    val alarmVolume: Int = 0,
    val maxAlarmVolume: Int = 7
)

data class InstalledAppInfo(
    val label: String,
    val packageName: String
)

data class ContactInfo(
    val name: String,
    val phoneNumber: String
)

data class SafeNotificationSummary(
    val appName: String,
    val title: String,
    val textPreview: String,
    val postedAt: Long
)
