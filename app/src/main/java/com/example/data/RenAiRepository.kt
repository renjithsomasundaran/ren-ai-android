package com.example.data

import kotlinx.coroutines.flow.Flow

class RenAiRepository(
    private val db: RenAiDatabase,
    val prefs: PreferencesRepository
) {
    val chatMessages: Flow<List<ChatMessageEntity>> = db.chatDao().observeAll()
    val memoryItems: Flow<List<MemoryItemEntity>> = db.memoryDao().observeAll()
    val reminders: Flow<List<ReminderEntity>> = db.reminderDao().observeAll()
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeAll()
    val jobApplications: Flow<List<JobApplicationEntity>> = db.jobDao().observeAll()
    val workflows: Flow<List<WorkflowEntity>> = db.workflowDao().observeAll()
    val taskHistory: Flow<List<TaskHistoryEntity>> = db.taskHistoryDao().observeAll()
    val contentDrafts: Flow<List<ContentDraftEntity>> = db.contentDraftDao().observeAll()
    val settings: Flow<UserSettings> = prefs.settings

    suspend fun addChat(message: ChatMessageEntity) = db.chatDao().insert(message)
    suspend fun getRecentChat(limit: Int = 10) = db.chatDao().getRecent(limit)
    suspend fun clearChat() = db.chatDao().clearAll()

    suspend fun getApprovedMemoryOnce() = db.memoryDao().getApprovedOnce()
    suspend fun saveMemory(item: MemoryItemEntity) = db.memoryDao().insert(item)
    suspend fun updateMemory(item: MemoryItemEntity) = db.memoryDao().update(item)
    suspend fun deleteMemory(item: MemoryItemEntity) = db.memoryDao().delete(item)
    suspend fun clearMemory() = db.memoryDao().clearAll()

    suspend fun addReminder(item: ReminderEntity) = db.reminderDao().insert(item)
    suspend fun updateReminder(item: ReminderEntity) = db.reminderDao().update(item)
    suspend fun deleteReminder(item: ReminderEntity) = db.reminderDao().delete(item)

    suspend fun addNote(item: NoteEntity) = db.noteDao().insert(item)
    suspend fun updateNote(item: NoteEntity) = db.noteDao().update(item)
    suspend fun deleteNote(item: NoteEntity) = db.noteDao().delete(item)

    suspend fun findDuplicateJob(role: String, company: String, location: String) =
        db.jobDao().findDuplicate(role, company, location)
    suspend fun addJob(item: JobApplicationEntity) = db.jobDao().insert(item)
    suspend fun updateJob(item: JobApplicationEntity) = db.jobDao().update(item)
    suspend fun deleteJob(item: JobApplicationEntity) = db.jobDao().delete(item)

    suspend fun addWorkflow(item: WorkflowEntity) = db.workflowDao().insert(item)
    suspend fun updateWorkflow(item: WorkflowEntity) = db.workflowDao().update(item)
    suspend fun deleteWorkflow(item: WorkflowEntity) = db.workflowDao().delete(item)
    suspend fun getWorkflow(id: Long) = db.workflowDao().getById(id)

    suspend fun logTask(entry: TaskHistoryEntity) = db.taskHistoryDao().insert(entry)
    suspend fun clearTaskHistory() = db.taskHistoryDao().clearAll()

    suspend fun saveDraft(draft: ContentDraftEntity) = db.contentDraftDao().insert(draft)
    suspend fun deleteDraft(draft: ContentDraftEntity) = db.contentDraftDao().delete(draft)
}
