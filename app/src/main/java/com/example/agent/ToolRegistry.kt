package com.example.agent

import android.Manifest

object ToolRegistry {
    val allTools: List<ToolDefinition> = listOf(
        ToolDefinition(
            name = "open_app",
            displayName = "Open App",
            description = "Launch an installed Android app by name or package (WhatsApp, YouTube, Chrome, Gmail, Maps, LinkedIn, Instagram, Camera, Gallery, etc.).",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("appName")
        ),
        ToolDefinition(
            name = "open_app_settings",
            displayName = "App Settings",
            description = "Open system settings page for an app or REN AI settings.",
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = false,
            parameterKeys = listOf("target")
        ),
        ToolDefinition(
            name = "open_device_settings",
            displayName = "Device Settings",
            description = "Open Wi-Fi, Bluetooth, Mobile Network, Display, Sound, or Notification settings.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("setting") // wifi, bluetooth, network, sound, notifications, battery
        ),
        ToolDefinition(
            name = "search_contacts",
            displayName = "Search Contacts",
            description = "Search local device contacts by name (requires READ_CONTACTS permission).",
            requiredPermission = Manifest.permission.READ_CONTACTS,
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = false,
            parameterKeys = listOf("query")
        ),
        ToolDefinition(
            name = "open_dialer",
            displayName = "Open Dialer",
            description = "Open phone dialer prefilled with a phone number (does not place call without user tap).",
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = true,
            parameterKeys = listOf("phoneNumber", "contactName")
        ),
        ToolDefinition(
            name = "prepare_message",
            displayName = "Prepare Message",
            description = "Prepare an SMS or WhatsApp message draft and open the messaging app for user review before sending.",
            riskLevel = RiskLevel.HIGH,
            requiresConfirmation = true,
            parameterKeys = listOf("channel", "recipient", "message") // channel: whatsapp | sms
        ),
        ToolDefinition(
            name = "draft_email",
            displayName = "Draft Email",
            description = "Prepare an email draft in Gmail/email client for explicit user review before sending.",
            riskLevel = RiskLevel.HIGH,
            requiresConfirmation = true,
            parameterKeys = listOf("to", "subject", "body")
        ),
        ToolDefinition(
            name = "set_alarm",
            displayName = "Set Alarm",
            description = "Set an alarm on the device clock app.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("hour", "minute", "label")
        ),
        ToolDefinition(
            name = "set_timer",
            displayName = "Set Timer",
            description = "Start a countdown timer in the device clock app.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("seconds", "label")
        ),
        ToolDefinition(
            name = "create_reminder",
            displayName = "Create Reminder",
            description = "Save a local reminder in REN AI Room database and schedule notification if enabled.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("title", "notes", "minutesFromNow")
        ),
        ToolDefinition(
            name = "create_note",
            displayName = "Create Note",
            description = "Save a local note inside REN AI.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("title", "content", "category")
        ),
        ToolDefinition(
            name = "create_calendar_event",
            displayName = "Calendar Event",
            description = "Open Calendar prefilled with a new event draft for user confirmation.",
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = true,
            parameterKeys = listOf("title", "description", "location", "minutesFromNow")
        ),
        ToolDefinition(
            name = "control_flashlight",
            displayName = "Flashlight",
            description = "Turn device flashlight torch ON or OFF.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("enabled") // true | false
        ),
        ToolDefinition(
            name = "adjust_volume",
            displayName = "Adjust Volume",
            description = "Adjust media, ring, or alarm volume percentage (0-100).",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("stream", "percent") // stream: media | ring | alarm
        ),
        ToolDefinition(
            name = "get_battery_info",
            displayName = "Battery Info",
            description = "Read current battery level, charging state, and temperature.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = emptyList()
        ),
        ToolDefinition(
            name = "summarize_notifications",
            displayName = "Summarize Notifications",
            description = "Summarize recent authorized non-sensitive notifications (OTP/banking filtered out).",
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = false,
            parameterKeys = emptyList()
        ),
        ToolDefinition(
            name = "search_web",
            displayName = "Search Web",
            description = "Open Google Search in browser for the requested query.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("query")
        ),
        ToolDefinition(
            name = "search_jobs",
            displayName = "Search Jobs",
            description = "Open verified job portals (LinkedIn, Naukri, Indeed, Bayt, GulfTalent) filtered by role and region.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = listOf("role", "region", "portal")
        ),
        ToolDefinition(
            name = "prepare_job_application",
            displayName = "Save Job Lead",
            description = "Add a job role to the local application tracker for cover letter drafting and review (never auto-submits).",
            riskLevel = RiskLevel.HIGH,
            requiresConfirmation = true,
            parameterKeys = listOf("role", "company", "location", "region", "applyUrl")
        ),
        ToolDefinition(
            name = "save_memory",
            displayName = "Save Memory",
            description = "Save a user-approved preference, routine, or instruction into local on-device memory.",
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = true,
            parameterKeys = listOf("category", "label", "value")
        ),
        ToolDefinition(
            name = "execute_approved_workflow",
            displayName = "Run Workflow",
            description = "Trigger an existing approved automation workflow template by name.",
            riskLevel = RiskLevel.MEDIUM,
            requiresConfirmation = true,
            parameterKeys = listOf("workflowName")
        ),
        ToolDefinition(
            name = "open_camera",
            displayName = "Open Camera",
            description = "Launch the device camera app.",
            riskLevel = RiskLevel.LOW,
            requiresConfirmation = false,
            parameterKeys = emptyList()
        )
    )

    private val byName = allTools.associateBy { it.name }

    fun find(name: String?): ToolDefinition? = if (name.isNullOrBlank()) null else byName[name.trim().lowercase()]

    fun toolCatalogPrompt(): String = buildString {
        appendLine("AVAILABLE TOOLS (return toolName='none' if no device action is required):")
        allTools.forEach { tool ->
            appendLine("- ${tool.name} (${tool.parameterKeys.joinToString(", ")}): ${tool.description}")
        }
    }

    fun isBlockedSensitiveCommand(text: String): Boolean {
        val lower = text.lowercase()
        val blockedPatterns = listOf(
            "transfer money", "send money", "pay via upi", "upi pay", "gpay send", "phonepe send",
            "paytm send", "bank transfer", "neft transfer", "imps transfer", "rtgs transfer",
            "enter password", "type password", "auto fill password", "read otp", "auto otp",
            "bypass lock", "bypass security", "hack ", "rm -rf", "adb shell", "su -c",
            "chmod ", "curl ", "wget ", "eval(", "javascript:",
            // Manglish / Malayalam financial transfer & credential entry blocks
            "panam ayakk", "paisa ayakk", "upi vazhi", "otp type", "password type",
            "പണം അയക്ക", "പൈസ അയക്ക", "യുപിഐ പെയ്മെന്റ്", "ഓടിപി എന്റർ", "പാസ്‌വേഡ് ടൈപ്പ്"
        )
        return blockedPatterns.any { it in lower }
    }

    private val credentialPattern = Regex(
        "\\b(?:password|passcode|otp|cvv|mpin|atm pin|upi pin|secret key|api[_ -]?key|bearer )\\b|\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b",
        RegexOption.IGNORE_CASE
    )

    fun containsSensitiveCredential(text: String): Boolean = credentialPattern.containsMatchIn(text)
}
