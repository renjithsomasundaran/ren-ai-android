package com.example.agent

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.ContextCompat
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class DeviceActionExecutor(private val context: Context) {

    private val audioManager: AudioManager? = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val cameraManager: CameraManager? = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    @Volatile
    private var torchEnabled = false
    private var activeTorchCameraId: String? = null
    private var torchCallbackRegistered = false
    private var onTorchStateChanged: ((Boolean) -> Unit)? = null

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (activeTorchCameraId == null || cameraId == activeTorchCameraId) {
                torchEnabled = enabled
                onTorchStateChanged?.invoke(enabled)
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == activeTorchCameraId) {
                torchEnabled = false
                onTorchStateChanged?.invoke(false)
            }
        }
    }

    private val knownPackages = mapOf(
        "whatsapp business" to "com.whatsapp.w4b",
        "whatsapp" to "com.whatsapp",
        "youtube" to "com.google.android.youtube",
        "chrome" to "com.android.chrome",
        "gmail" to "com.google.android.gm",
        "email" to "com.google.android.gm",
        "google maps" to "com.google.android.apps.maps",
        "maps" to "com.google.android.apps.maps",
        "linkedin" to "com.linkedin.android",
        "instagram" to "com.instagram.android",
        "calendar" to "com.google.android.calendar",
        "clock" to "com.google.android.deskclock",
        "calculator" to "com.google.android.calculator"
    )

    fun registerTorchObserver(listener: (Boolean) -> Unit) {
        onTorchStateChanged = listener
        val cm = cameraManager ?: return
        if (!torchCallbackRegistered) {
            try {
                cm.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
                torchCallbackRegistered = true
            } catch (_: Exception) {
            }
        }
    }

    fun unregisterTorchObserver() {
        onTorchStateChanged = null
        if (torchCallbackRegistered) {
            try {
                cameraManager?.unregisterTorchCallback(torchCallback)
            } catch (_: Exception) {
            }
            torchCallbackRegistered = false
        }
    }

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun readDeviceSnapshot(): DeviceSnapshot {
        val batteryIntent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Battery"
        }
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val hasFlash = try {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        } catch (_: Exception) {
            false
        }
        val am = audioManager
        return DeviceSnapshot(
            batteryPercent = pct,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            chargingSource = source,
            flashlightOn = torchEnabled,
            hasFlash = hasFlash,
            mediaVolume = runCatching { am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0 }.getOrDefault(0),
            maxMediaVolume = runCatching { am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 1 }.getOrDefault(1),
            ringVolume = runCatching { am?.getStreamVolume(AudioManager.STREAM_RING) ?: 0 }.getOrDefault(0),
            maxRingVolume = runCatching { am?.getStreamMaxVolume(AudioManager.STREAM_RING)?.coerceAtLeast(1) ?: 1 }.getOrDefault(1),
            alarmVolume = runCatching { am?.getStreamVolume(AudioManager.STREAM_ALARM) ?: 0 }.getOrDefault(0),
            maxAlarmVolume = runCatching { am?.getStreamMaxVolume(AudioManager.STREAM_ALARM)?.coerceAtLeast(1) ?: 1 }.getOrDefault(1)
        )
    }

    fun getInstalledLauncherApps(): List<InstalledAppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        return try {
            pm.queryIntentActivities(intent, 0)
                .map { ri ->
                    InstalledAppInfo(
                        label = ri.loadLabel(pm).toString(),
                        packageName = ri.activityInfo.packageName
                    )
                }
                .filter { it.packageName != context.packageName }
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun startSafe(intent: Intent): Boolean {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openApp(appNameOrPackage: String): AgentExecutionResult {
        val query = appNameOrPackage.trim()
        if (query.isEmpty()) return AgentExecutionResult(false, "Please specify which app to open.")
        val lower = query.lowercase()
        if (lower.contains("camera")) return openCamera()
        if (lower.contains("gallery") || lower.contains("photos")) return openGallery()
        if (lower.contains("dialer") || lower == "phone") return openDialer("")
        if (lower.contains("settings")) return openDeviceSettings("main")

        // Check longer aliases first ("whatsapp business" before "whatsapp")
        val knownPkg = knownPackages.entries.firstOrNull { lower.contains(it.key) }?.value ?: query
        context.packageManager.getLaunchIntentForPackage(knownPkg)?.let { launchIntent ->
            return if (startSafe(launchIntent)) {
                AgentExecutionResult(true, "Opened $query", knownPkg)
            } else {
                AgentExecutionResult(false, "Could not launch $query")
            }
        }

        val match = getInstalledLauncherApps().firstOrNull {
            it.label.lowercase().contains(lower) || it.packageName.lowercase().contains(lower)
        }
        if (match != null) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(match.packageName)
            if (launchIntent != null && startSafe(launchIntent)) {
                return AgentExecutionResult(true, "Opened ${match.label}", match.packageName)
            }
        }

        return AgentExecutionResult(
            success = false,
            summary = "App '$query' is not installed or unavailable.",
            detail = "You can pick from the installed apps grid in Device Control."
        )
    }

    fun openCamera(): AgentExecutionResult {
        val ok = startSafe(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
        return if (ok) AgentExecutionResult(true, "Opened Camera")
        else AgentExecutionResult(false, "No camera app found on this device.")
    }

    fun openGallery(): AgentExecutionResult {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            type = "image/*"
        }
        val ok = startSafe(intent) || startSafe(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI))
        return if (ok) AgentExecutionResult(true, "Opened Gallery")
        else AgentExecutionResult(false, "Could not open Gallery app.")
    }

    fun openAppSettings(target: String = ""): AgentExecutionResult {
        val pkg = if (target.isBlank() || target.lowercase().contains("ren")) {
            context.packageName
        } else {
            knownPackages.entries.firstOrNull { target.lowercase().contains(it.key) }?.value ?: context.packageName
        }
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", pkg, null)
        }
        return if (startSafe(intent)) AgentExecutionResult(true, "Opened App Settings", pkg)
        else AgentExecutionResult(false, "Could not open App Settings.")
    }

    fun openDeviceSettings(setting: String): AgentExecutionResult {
        val lower = setting.lowercase()
        val intent = when (lower) {
            "wifi", "wi-fi" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_WIFI)
            } else Intent(Settings.ACTION_WIFI_SETTINGS)
            "bluetooth", "bt" -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            "network", "mobile", "data" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            } else Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS)
            "sound", "volume" -> Intent(Settings.ACTION_SOUND_SETTINGS)
            "display", "brightness" -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            "battery" -> Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            "battery_optimization" -> Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            "notifications", "notification_listener" -> Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            "apps" -> Intent(Settings.ACTION_APPLICATION_SETTINGS)
            else -> Intent(Settings.ACTION_SETTINGS)
        }
        val ok = startSafe(intent) || startSafe(Intent(Settings.ACTION_SETTINGS))
        return if (ok) AgentExecutionResult(true, "Opened ${setting.replace("_", " ").replaceFirstChar { it.uppercase() }} settings")
        else AgentExecutionResult(false, "Could not open device settings.")
    }

    fun openDialer(phoneNumber: String): AgentExecutionResult {
        val clean = phoneNumber.replace(Regex("[^+0-9*#]"), "")
        val intent = Intent(Intent.ACTION_DIAL).apply {
            if (clean.isNotEmpty()) data = Uri.parse("tel:$clean")
        }
        return if (startSafe(intent)) {
            AgentExecutionResult(true, if (clean.isNotEmpty()) "Dialer ready for $clean" else "Opened phone dialer")
        } else {
            AgentExecutionResult(false, "No dialer app available.")
        }
    }

    fun prepareMessage(channel: String, recipient: String, message: String): AgentExecutionResult {
        return if (channel.lowercase().contains("whatsapp")) {
            val encodedMsg = URLEncoder.encode(message, StandardCharsets.UTF_8.name())
            val digits = recipient.replace(Regex("[^0-9]"), "")
            val url = if (digits.length >= 8) {
                "https://wa.me/$digits?text=$encodedMsg"
            } else {
                "https://api.whatsapp.com/send?text=$encodedMsg"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            if (startSafe(intent)) {
                AgentExecutionResult(true, "WhatsApp draft opened for review", message)
            } else {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    setPackage("com.whatsapp")
                }
                if (startSafe(share)) AgentExecutionResult(true, "WhatsApp share draft opened", message)
                else AgentExecutionResult(false, "WhatsApp is not installed. Use SMS or copy the draft.")
            }
        } else {
            val smsUri = Uri.parse("smsto:${Uri.encode(recipient)}")
            val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                putExtra("sms_body", message)
            }
            if (startSafe(intent)) AgentExecutionResult(true, "SMS draft prepared for review", message)
            else AgentExecutionResult(false, "No SMS app available on this device.")
        }
    }

    fun draftEmail(to: String, subject: String, body: String): AgentExecutionResult {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(to.trim())}")
            putExtra(Intent.EXTRA_EMAIL, if (to.isNotBlank()) arrayOf(to.trim()) else emptyArray())
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(intent, "Open email draft")
        return if (startSafe(chooser)) AgentExecutionResult(true, "Email draft ready for review", subject)
        else AgentExecutionResult(false, "No email app available on this device.")
    }

    fun setAlarm(hour: Int, minute: Int, label: String): AgentExecutionResult {
        val safeHour = hour.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, safeHour)
            putExtra(AlarmClock.EXTRA_MINUTES, safeMin)
            putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "REN AI Alarm" })
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        }
        return if (startSafe(intent)) {
            val formatted = "%02d:%02d".format(safeHour, safeMin)
            AgentExecutionResult(true, "Alarm intent opened for $formatted", label)
        } else {
            AgentExecutionResult(false, "No clock app supports alarm intents on this device.")
        }
    }

    fun setTimer(seconds: Int, label: String): AgentExecutionResult {
        val safeSec = seconds.coerceIn(1, 86400)
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, safeSec)
            putExtra(AlarmClock.EXTRA_MESSAGE, label.ifBlank { "REN AI Timer" })
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        }
        return if (startSafe(intent)) AgentExecutionResult(true, "Timer intent opened (${safeSec}s)", label)
        else AgentExecutionResult(false, "No clock app supports timers on this device.")
    }

    fun createCalendarEvent(title: String, description: String, location: String, startAtMillis: Long): AgentExecutionResult {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title.ifBlank { "REN AI Event" })
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startAtMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, startAtMillis + 60L * 60L * 1000L)
        }
        return if (startSafe(intent)) AgentExecutionResult(true, "Calendar draft opened for confirmation", title)
        else AgentExecutionResult(false, "No calendar app available on this device.")
    }

    fun setFlashlight(enabled: Boolean): AgentExecutionResult {
        val cm = cameraManager
            ?: return AgentExecutionResult(false, "Camera service unavailable on this device.")
        return try {
            val cameraId = activeTorchCameraId ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }?.also { activeTorchCameraId = it }
                ?: return AgentExecutionResult(false, "No camera flashlight detected on this device.")
            cm.setTorchMode(cameraId, enabled)
            torchEnabled = enabled
            AgentExecutionResult(true, if (enabled) "Flashlight turned ON" else "Flashlight turned OFF")
        } catch (e: Exception) {
            AgentExecutionResult(false, "Flashlight unavailable: ${e.localizedMessage ?: "hardware restriction"}")
        }
    }

    fun adjustVolume(stream: String, percent: Int): AgentExecutionResult {
        val am = audioManager
            ?: return AgentExecutionResult(false, "Audio service unavailable on this device.")
        val streamType = when (stream.lowercase()) {
            "ring", "ringer" -> AudioManager.STREAM_RING
            "alarm" -> AudioManager.STREAM_ALARM
            else -> AudioManager.STREAM_MUSIC
        }
        val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
        return try {
            am.setStreamVolume(streamType, target, AudioManager.FLAG_SHOW_UI)
            AgentExecutionResult(true, "${stream.replaceFirstChar { it.uppercase() }} volume set to ${percent.coerceIn(0, 100)}%")
        } catch (_: SecurityException) {
            AgentExecutionResult(false, "Volume change blocked by Do Not Disturb policy. Open Sound settings to adjust.")
        }
    }

    fun searchWeb(query: String): AgentExecutionResult {
        val clean = query.trim()
        if (clean.isEmpty()) return AgentExecutionResult(false, "Search query is empty.")
        val encoded = URLEncoder.encode(clean, StandardCharsets.UTF_8.name())
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded"))
        return if (startSafe(intent)) AgentExecutionResult(true, "Opened web search for '$clean'")
        else AgentExecutionResult(false, "No browser app found.")
    }

    fun openJobPortalSearch(role: String, region: String, portal: String = "linkedin"): AgentExecutionResult {
        val url = buildJobSearchUrl(role, region, portal)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        return if (startSafe(intent)) AgentExecutionResult(true, "Opened ${portal.replaceFirstChar { it.uppercase() }} job search for '$role' in $region", url)
        else AgentExecutionResult(false, "Could not open browser for job search.")
    }

    private fun toSlug(input: String, fallback: String): String {
        return input.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { fallback }
    }

    fun buildJobSearchUrl(role: String, region: String, portal: String): String {
        val cleanRole = role.trim().ifBlank { "Administration Manager" }
        val normalizedRegion = when (region.trim().lowercase()) {
            "all india" -> "India"
            "united arab emirates" -> "UAE"
            "" -> "Kerala"
            else -> region.trim()
        }
        val q = URLEncoder.encode(cleanRole, StandardCharsets.UTF_8.name())
        val loc = URLEncoder.encode(normalizedRegion, StandardCharsets.UTF_8.name())
        val roleSlug = toSlug(cleanRole, "administration")
        val regionSlug = toSlug(normalizedRegion, "india")
        return when (portal.lowercase()) {
            "naukri" -> "https://www.naukri.com/jobs-in-$regionSlug?k=$q"
            "indeed" -> if (regionSlug in listOf("dubai", "uae")) {
                "https://ae.indeed.com/jobs?q=$q&l=$loc"
            } else {
                "https://in.indeed.com/jobs?q=$q&l=$loc"
            }
            "bayt" -> "https://www.bayt.com/en/$regionSlug/jobs/$roleSlug-jobs/"
            "gulftalent" -> "https://www.gulftalent.com/jobs/title/$roleSlug"
            "naukrigulf" -> "https://www.naukrigulf.com/$roleSlug-jobs-in-$regionSlug"
            else -> "https://www.linkedin.com/jobs/search/?keywords=$q&location=$loc"
        }
    }

    fun shareText(title: String, text: String): AgentExecutionResult {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share via")
        return if (startSafe(chooser)) AgentExecutionResult(true, "Share sheet opened")
        else AgentExecutionResult(false, "Unable to open share sheet.")
    }

    fun validateSafeWebUrl(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        val lower = trimmed.lowercase()
        val blockedSchemes = listOf("javascript:", "data:", "file:", "content:", "intent:", "vbscript:", "about:")
        if (blockedSchemes.any { lower.startsWith(it) }) return null
        val candidate = if (lower.startsWith("https://") || lower.startsWith("http://")) trimmed else "https://$trimmed"
        val uri = try {
            Uri.parse(candidate)
        } catch (_: Exception) {
            return null
        }
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "https" && scheme != "http") return null
        val host = uri.host?.trim() ?: return null
        if (host.isEmpty() || !host.contains('.')) return null
        return candidate
    }

    fun openExternalUrl(url: String): AgentExecutionResult {
        val safeUrl = validateSafeWebUrl(url)
            ?: return AgentExecutionResult(false, "Blocked unsafe or invalid URL.")
        return if (startSafe(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))) {
            AgentExecutionResult(true, "Opened link", safeUrl)
        } else {
            AgentExecutionResult(false, "Could not open URL.")
        }
    }

    fun searchContacts(query: String): List<ContactInfo> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return emptyList()
        }
        val results = mutableListOf<ContactInfo>()
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
        val args = arrayOf("%${query.trim()}%")
        context.contentResolver.query(
            uri,
            projection,
            selection,
            args,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
        )?.use { cursor ->
            val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while (cursor.moveToNext() && results.size < 25) {
                results.add(ContactInfo(cursor.getString(nameIdx) ?: "Unknown", cursor.getString(numIdx) ?: ""))
            }
        }
        return results.distinctBy { "${it.name}|${it.phoneNumber}" }
    }
}
