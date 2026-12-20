package com.example

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.RenAiDatabase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupDiagnosticTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchMainActivity_composeAndNavigateAllTabsAndHub() {
        composeRule.waitForIdle()
        // Force Room open + SeedCallback execution
        runBlocking {
            val db = RenAiDatabase.getInstance(composeRule.activity.applicationContext)
            val mem = db.memoryDao().observeAll().first()
            assertNotNull(mem)
            delay(300)
        }
        composeRule.waitForIdle()

        // Navigate across every primary tab to verify startup and navigation stability
        listOf("nav_control", "nav_jobs", "nav_studio", "nav_hub").forEach { tag ->
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
        }

        // Scroll Hub LazyColumn and verify every Hub sub-screen opens & returns cleanly
        listOf(
            "hub_automation",
            "hub_productivity",
            "hub_files",
            "hub_memory",
            "hub_history",
            "hub_settings"
        ).forEach { tag ->
            composeRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag(tag))
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(tag).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("hub_back_button").performClick()
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithTag("nav_agent").performClick()
        composeRule.waitForIdle()
    }
}
