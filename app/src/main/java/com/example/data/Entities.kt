package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val mode: String = "ACTION",
    val toolName: String? = null,
    val toolStatus: String? = null,
    val planSteps: String? = null, // newline-separated steps
    val isError: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "memory_items")
data class MemoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // PROFILE, PREFERENCE, CAREER, ROUTINE, INSTRUCTION, APP
    val label: String,
    val value: String,
    val isApproved: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dueAtMillis: Long,
    val repeatRule: String = "NONE", // NONE, DAILY, WEEKLY
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "General",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val company: String,
    val location: String,
    val region: String, // Kerala, All India, Dubai, UAE
    val matchScore: Int = 0,
    val status: String = "SAVED", // SAVED, PREPARED, APPLIED, INTERVIEW
    val applyUrl: String = "",
    val experienceReq: String = "",
    val coverLetter: String = "",
    val recruiterMessage: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workflows")
data class WorkflowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val promptCommand: String,
    val triggerType: String, // DAILY_TIME, MANUAL, REMINDER, NOTIFICATION
    val scheduleHour: Int = 8,
    val scheduleMinute: Int = 0,
    val isEnabled: Boolean = false,
    val isPaused: Boolean = false,
    val lastRunAt: Long? = null,
    val lastStatus: String = "Ready"
)

@Entity(tableName = "task_history")
data class TaskHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val command: String,
    val toolName: String,
    val riskLevel: String, // LOW, MEDIUM, HIGH
    val status: String, // COMPLETED, FAILED, CANCELLED, AWAITING_APPROVAL, REJECTED
    val detail: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "content_drafts")
data class ContentDraftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contentType: String,
    val topic: String,
    val language: String,
    val outputText: String,
    val createdAt: Long = System.currentTimeMillis()
)
