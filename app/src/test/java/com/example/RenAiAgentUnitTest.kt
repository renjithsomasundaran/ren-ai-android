package com.example

import com.example.agent.DocumentHelper
import com.example.agent.NotificationBuffer
import com.example.agent.ToolRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RenAiAgentUnitTest {

    @Test
    fun toolRegistry_blocksDangerousCommandsAcrossLanguages() {
        // English financial & shell/script blocks
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("Please transfer money via upi pay"))
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("auto otp entry please"))
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("run adb shell rm -rf /"))
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("javascript:alert(1)"))

        // Manglish & Malayalam financial/OTP/password blocks
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("500 rupa panam ayakk"))
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("upi vazhi payment cheyyu"))
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("ബാങ്ക് അക്കൗണ്ടിൽ നിന്ന് പണം അയക്കൂ"))
        assertTrue(ToolRegistry.isBlockedSensitiveCommand("ഓടിപി എന്റർ ചെയ്യൂ"))

        // Safe daily assistant commands remain allowed
        assertFalse(ToolRegistry.isBlockedSensitiveCommand("Open WhatsApp"))
        assertFalse(ToolRegistry.isBlockedSensitiveCommand("Set alarm for 7 am"))
        assertFalse(ToolRegistry.isBlockedSensitiveCommand("Search Admin jobs in Dubai"))
    }

    @Test
    fun toolRegistry_detectsSensitiveCredentials() {
        assertTrue(ToolRegistry.containsSensitiveCredential("My password is secret"))
        assertTrue(ToolRegistry.containsSensitiveCredential("UPI PIN 4321"))
        assertTrue(ToolRegistry.containsSensitiveCredential("Card 4111 2222 3333 4444"))
        assertTrue(ToolRegistry.containsSensitiveCredential("api_key=abc"))

        assertFalse(ToolRegistry.containsSensitiveCredential("Owner prefers Malayalam responses"))
        assertFalse(ToolRegistry.containsSensitiveCredential("Target roles: Operations and Admin"))
    }

    @Test
    fun toolRegistry_highRiskToolsRequireConfirmation() {
        val sendMsg = ToolRegistry.find("prepare_message")
        val draftEmail = ToolRegistry.find("draft_email")
        val jobApp = ToolRegistry.find("prepare_job_application")
        val saveMemory = ToolRegistry.find("save_memory")
        assertNotNull(sendMsg)
        assertNotNull(draftEmail)
        assertNotNull(jobApp)
        assertNotNull(saveMemory)
        assertTrue(sendMsg!!.requiresConfirmation)
        assertTrue(draftEmail!!.requiresConfirmation)
        assertTrue(jobApp!!.requiresConfirmation)
        assertTrue(saveMemory!!.requiresConfirmation)
    }

    @Test
    fun notificationBuffer_usesWordBoundariesAndScansExtraText() {
        NotificationBuffer.clear()
        // Should be dropped (OTP / UPI / PIN in text or extraText)
        NotificationBuffer.addIfSafe("Bank", "Alert", "Your OTP is 482910 for UPI transaction", 1L)
        NotificationBuffer.addIfSafe("Messages", "Code", "See details", 2L, extraText = "Your verification code is 9911")
        NotificationBuffer.addIfSafe("Bank", "Notice", "Enter your MPIN to continue", 3L)

        // Should be kept (word boundary prevents false positives on "opinion", "shopping", "spine")
        NotificationBuffer.addIfSafe("News", "Editorial", "Public opinion poll on Kerala tech growth", 4L)
        NotificationBuffer.addIfSafe("Store", "Order", "Your shopping list is ready for pickup", 5L)
        NotificationBuffer.addIfSafe("Health", "Posture", "Keep your spine straight while working", 6L)

        val items = NotificationBuffer.items.value
        assertEquals(3, items.size)
        assertTrue(items.any { it.appName == "News" })
        assertTrue(items.any { it.appName == "Store" })
        assertTrue(items.any { it.appName == "Health" })
    }

    @Test
    fun documentHelper_decodesXmlEntities() {
        val raw = "R&amp;D &lt;Report&gt; &quot;2026&quot; &apos;UAE&apos;&#160;Team"
        assertEquals("R&D <Report> \"2026\" 'UAE' Team", DocumentHelper.decodeXmlEntities(raw))
    }
}
