package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.agent.DeviceActionExecutor
import com.example.data.JobApplicationEntity
import com.example.data.MemoryItemEntity
import com.example.data.NoteEntity
import com.example.data.ReminderEntity
import com.example.data.RenAiDatabase
import com.example.data.WorkflowEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: RenAiDatabase
    private lateinit var executor: DeviceActionExecutor

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, RenAiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        executor = DeviceActionExecutor(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appNameMatchesRenAi() {
        assertEquals("REN AI", context.getString(R.string.app_name))
    }

    @Test
    fun validateSafeWebUrl_blocksUnsafeSchemesAndAcceptsValidUrls() {
        assertNull(executor.validateSafeWebUrl(""))
        assertNull(executor.validateSafeWebUrl("javascript:alert(1)"))
        assertNull(executor.validateSafeWebUrl("file:///etc/passwd"))
        assertNull(executor.validateSafeWebUrl("data:text/html,<h1>hi</h1>"))
        assertNull(executor.validateSafeWebUrl("intent://scan/#Intent;end"))
        assertNull(executor.validateSafeWebUrl("vbscript:msgbox(1)"))
        assertNull(executor.validateSafeWebUrl("about:blank"))
        assertNull(executor.validateSafeWebUrl("not-a-domain"))

        assertEquals("https://www.linkedin.com/jobs/", executor.validateSafeWebUrl("https://www.linkedin.com/jobs/"))
        assertEquals("http://example.com/path", executor.validateSafeWebUrl("http://example.com/path"))
        assertEquals("https://www.naukri.com", executor.validateSafeWebUrl("www.naukri.com"))
    }

    @Test
    fun buildJobSearchUrl_handlesTargetRegionsAndPortals() {
        val dubaiIndeed = executor.buildJobSearchUrl("Administration Manager", "Dubai", "indeed")
        assertTrue(dubaiIndeed.startsWith("https://ae.indeed.com/jobs?"))

        val uaeBayt = executor.buildJobSearchUrl("HR Admin", "United Arab Emirates", "bayt")
        assertEquals("https://www.bayt.com/en/uae/jobs/hr-admin-jobs/", uaeBayt)

        val indiaNaukri = executor.buildJobSearchUrl("Operations Manager", "All India", "naukri")
        assertTrue(indiaNaukri.startsWith("https://www.naukri.com/jobs-in-india?"))

        val keralaLinkedIn = executor.buildJobSearchUrl("MIS Reporting", "Kerala", "linkedin")
        assertTrue(keralaLinkedIn.contains("linkedin.com/jobs/search"))
        assertTrue(keralaLinkedIn.contains("location=Kerala"))

        val gulfNaukri = executor.buildJobSearchUrl("Procurement Officer", "Dubai", "naukrigulf")
        assertEquals("https://www.naukrigulf.com/procurement-officer-jobs-in-dubai", gulfNaukri)

        val gulfTalent = executor.buildJobSearchUrl("Vendor Management", "UAE", "gulftalent")
        assertEquals("https://www.gulftalent.com/jobs/title/vendor-management", gulfTalent)
    }

    @Test
    fun roomDatabase_crudAndDuplicateDetectionWork() = runBlocking {
        // Memory CRUD + clearAll
        val memId = db.memoryDao().insert(
            MemoryItemEntity(category = "PREFERENCE", label = "Style", value = "Concise Malayalam", isApproved = true)
        )
        assertEquals(1, db.memoryDao().getApprovedOnce().size)
        val insertedMem = db.memoryDao().observeAll().first().first()
        db.memoryDao().update(insertedMem.copy(value = "Natural Malayalam"))
        assertEquals("Natural Malayalam", db.memoryDao().observeAll().first().first().value)
        db.memoryDao().clearAll()
        assertTrue(db.memoryDao().observeAll().first().isEmpty())
        assertTrue(memId > 0L)

        // Reminders CRUD
        val remId = db.reminderDao().insert(
            ReminderEntity(title = "Call HR", notes = "Follow up", dueAtMillis = 1_700_000_000_000L, repeatRule = "DAILY")
        )
        val rem = db.reminderDao().observeAll().first().first()
        assertEquals("DAILY", rem.repeatRule)
        db.reminderDao().update(rem.copy(isCompleted = true))
        assertTrue(db.reminderDao().observeAll().first().first().isCompleted)
        db.reminderDao().delete(rem.copy(id = remId, isCompleted = true))
        assertTrue(db.reminderDao().observeAll().first().isEmpty())

        // Notes CRUD
        val noteId = db.noteDao().insert(NoteEntity(title = "Interview Prep", content = "Focus on MIS & ops"))
        val note = db.noteDao().observeAll().first().first()
        assertEquals(noteId, note.id)
        db.noteDao().delete(note)
        assertTrue(db.noteDao().observeAll().first().isEmpty())

        // Job Tracker duplicate detection (case-insensitive)
        db.jobDao().insert(
            JobApplicationEntity(
                role = "Operations Manager",
                company = "Gulf Logistics LLC",
                location = "Dubai",
                region = "Dubai",
                matchScore = 88
            )
        )
        val dup = db.jobDao().findDuplicate("operations manager", "gulf logistics llc", "dubai")
        assertNotNull(dup)
        assertEquals(88, dup!!.matchScore)

        // Workflow CRUD
        val wfId = db.workflowDao().insert(
            WorkflowEntity(
                name = "Morning Briefing",
                promptCommand = "Summarize today",
                triggerType = "DAILY_TIME",
                scheduleHour = 8,
                scheduleMinute = 0,
                isEnabled = false
            )
        )
        val wf = db.workflowDao().getById(wfId)
        assertNotNull(wf)
        db.workflowDao().update(wf!!.copy(isEnabled = true, scheduleHour = 7))
        val updatedWf = db.workflowDao().getById(wfId)
        assertTrue(updatedWf!!.isEnabled)
        assertEquals(7, updatedWf.scheduleHour)
    }
}
