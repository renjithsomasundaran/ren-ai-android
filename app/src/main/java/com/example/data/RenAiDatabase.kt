package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ChatMessageEntity::class,
        MemoryItemEntity::class,
        ReminderEntity::class,
        NoteEntity::class,
        JobApplicationEntity::class,
        WorkflowEntity::class,
        TaskHistoryEntity::class,
        ContentDraftEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RenAiDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun memoryDao(): MemoryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun noteDao(): NoteDao
    abstract fun jobDao(): JobDao
    abstract fun workflowDao(): WorkflowDao
    abstract fun taskHistoryDao(): TaskHistoryDao
    abstract fun contentDraftDao(): ContentDraftDao

    companion object {
        @Volatile
        private var INSTANCE: RenAiDatabase? = null

        fun getInstance(context: Context): RenAiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RenAiDatabase::class.java,
                    "ren_ai_local.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val database = INSTANCE ?: getInstance(context)
                    // Seed owner profile & language preferences (strictly local, user-editable)
                val initialMemory = listOf(
                    MemoryItemEntity(
                        category = "PROFILE",
                        label = "Owner Name",
                        value = "Set your name in Settings"
                    ),
                    MemoryItemEntity(
                        category = "PREFERENCE",
                        label = "Primary Language",
                        value = "Malayalam (understands English & mixed)"
                    ),
                    MemoryItemEntity(
                        category = "PREFERENCE",
                        label = "Timezone",
                        value = "Asia/Kolkata (IST)"
                    ),
                    MemoryItemEntity(
                        category = "CAREER",
                        label = "Target Regions",
                        value = "Kerala, All India, Dubai, United Arab Emirates"
                    ),
                    MemoryItemEntity(
                        category = "CAREER",
                        label = "Target Roles",
                        value = "Administration, Office Management, Operations, HR Admin, Payroll, Inventory, Warehouse, Procurement, Vendor Mgmt, MIS Reporting, Sales Admin"
                    ),
                    MemoryItemEntity(
                        category = "INSTRUCTION",
                        label = "Security Rule",
                        value = "Always ask confirmation before sending messages, emails, job applications, or modifying sensitive settings."
                    )
                )
                initialMemory.forEach { database.memoryDao().insert(it) }

                // Seed editable automation workflow templates (disabled by default until user approves)
                val starterWorkflows = listOf(
                    WorkflowEntity(
                        name = "Morning Daily Briefing",
                        promptCommand = "Prepare my morning daily briefing in Malayalam covering today's reminders, pending job applications, and focus priorities.",
                        triggerType = "DAILY_TIME",
                        scheduleHour = 8,
                        scheduleMinute = 0,
                        isEnabled = false,
                        lastStatus = "Paused template — enable to schedule"
                    ),
                    WorkflowEntity(
                        name = "Daily Job Search Check",
                        promptCommand = "Prepare morning job search queries and checklist for Administration, Operations, and HR Admin roles in Kerala, India, and UAE.",
                        triggerType = "DAILY_TIME",
                        scheduleHour = 9,
                        scheduleMinute = 0,
                        isEnabled = false,
                        lastStatus = "Paused template — enable to schedule"
                    ),
                    WorkflowEntity(
                        name = "Pending Applications Reminder",
                        promptCommand = "Remind me to follow up on saved and prepared job applications in my tracker.",
                        triggerType = "DAILY_TIME",
                        scheduleHour = 18,
                        scheduleMinute = 30,
                        isEnabled = false,
                        lastStatus = "Paused template — enable to schedule"
                    ),
                    WorkflowEntity(
                        name = "Malayalam YouTube Script Draft",
                        promptCommand = "Prepare a Malayalam YouTube script outline with title ideas and hashtags for my selected topic.",
                        triggerType = "MANUAL",
                        scheduleHour = 10,
                        scheduleMinute = 0,
                        isEnabled = false,
                        lastStatus = "Manual trigger ready"
                    )
                )
                starterWorkflows.forEach { database.workflowDao().insert(it) }

                // Welcome message introducing REN AI in natural Malayalam + English
                    database.chatDao().insert(
                        ChatMessageEntity(
                            role = "assistant",
                            content = "നമസ്കാരം! ഞാൻ REN AI — നിങ്ങളുടെ പേഴ്സണൽ മൊബൈൽ ഏജന്റ്.\n\nമലയാളത്തിലോ ഇംഗ്ലീഷിലോ വോയിസായോ ടെക്സ്റ്റായോ നിർദ്ദേശങ്ങൾ നൽകാം. ആപ്പുകൾ തുറക്കുക, അലാറം/റിമൈൻഡർ സെറ്റ് ചെയ്യുക, ഫ്ലാഷ്‌ലൈറ്റ്, മെസേജ് ഡ്രാഫ്റ്റ്, ജോബ് സെർച്ച്, കണ്ടന്റ് സൃഷ്ടി എന്നിവ ഞാൻ സഹായിക്കാം.",
                            mode = "ACTION",
                            toolStatus = "READY"
                        )
                    )
                } catch (_: Exception) {
                    // Fail safely on first-run seed errors; app continues with empty local state.
                }
            }
        }
    }
}
