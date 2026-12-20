package com.example.agent

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object NotificationBuffer {
    // Word-boundary regex prevents false positives on "opinion", "shopping", "spine", etc.
    private val sensitiveRegex = Regex(
        "\\b(?:otp|one[- ]time password|verification code|passcode|password|pin|mpin|cvv|upi|bank|debited|credited|card ending|secret|auth code|security code|netbanking)\\b",
        RegexOption.IGNORE_CASE
    )

    private val _items = MutableStateFlow<List<SafeNotificationSummary>>(emptyList())
    val items: StateFlow<List<SafeNotificationSummary>> = _items.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
    }

    fun refreshConnectionState(context: Context) {
        val enabled = try {
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        } catch (_: Exception) {
            false
        }
        _isConnected.value = enabled
    }

    fun isSensitive(text: String): Boolean = sensitiveRegex.containsMatchIn(text)

    fun addIfSafe(appName: String, title: String, text: String, postedAt: Long, extraText: String = "") {
        val combined = "$title $text $extraText"
        if (isSensitive(combined)) {
            return // Privacy safeguard: drop OTP, banking, password, and security notifications
        }
        if (title.isBlank() && text.isBlank()) return
        val entry = SafeNotificationSummary(
            appName = appName.take(40),
            title = title.take(80),
            textPreview = text.ifBlank { extraText }.take(160),
            postedAt = postedAt
        )
        _items.value = (listOf(entry) + _items.value)
            .distinctBy { "${it.appName}|${it.title}|${it.textPreview}" }
            .take(25)
    }

    fun clear() {
        _items.value = emptyList()
    }
}

class RenNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationBuffer.setConnected(true)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationBuffer.setConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notif = sbn ?: return
        if (notif.packageName == packageName) return
        val extras = notif.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val appLabel = try {
            val ai = packageManager.getApplicationInfo(notif.packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        } catch (_: Exception) {
            notif.packageName.substringAfterLast('.')
        }
        NotificationBuffer.addIfSafe(appLabel, title, text, notif.postTime, "$bigText $subText")
    }
}
