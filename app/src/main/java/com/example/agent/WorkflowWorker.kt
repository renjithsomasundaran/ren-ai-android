package com.example.agent

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.MainActivity
import com.example.R
import com.example.data.RenAiDatabase
import com.example.data.TaskHistoryEntity
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_REMINDERS = "ren_ai_reminders"
    const val CHANNEL_WORKFLOWS = "ren_ai_workflows"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                context.getString(R.string.channel_reminders_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_reminders_desc)
            }
            val workflowChannel = NotificationChannel(
                CHANNEL_WORKFLOWS,
                context.getString(R.string.channel_workflows_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_workflows_desc)
            }
            nm.createNotificationChannel(reminderChannel)
            nm.createNotificationChannel(workflowChannel)
        }
    }

    fun showNotification(context: Context, id: Int, channelId: String, title: String, text: String) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_ren_ai)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(id, notif)
    }
}

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val title = inputData.getString("title") ?: "REN AI Reminder"
        val notes = inputData.getString("notes").orEmpty()
        val id = inputData.getLong("reminderId", System.currentTimeMillis()).toInt()
        NotificationHelper.showNotification(
            context = applicationContext,
            id = id,
            channelId = NotificationHelper.CHANNEL_REMINDERS,
            title = title,
            text = notes.ifBlank { "Scheduled reminder from REN AI" }
        )
        return Result.success()
    }
}

class WorkflowWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val workflowId = inputData.getLong("workflowId", -1L)
        val db = RenAiDatabase.getInstance(applicationContext)
        val wf = if (workflowId > 0) db.workflowDao().getById(workflowId) else null
        if (wf != null && (!wf.isEnabled || wf.isPaused)) {
            return Result.success()
        }
        val title = wf?.name ?: inputData.getString("name") ?: "REN AI Workflow"
        val body = wf?.promptCommand ?: "Scheduled automation ready to review inside REN AI."
        NotificationHelper.showNotification(
            context = applicationContext,
            id = (workflowId.takeIf { it > 0 } ?: 1001L).toInt(),
            channelId = NotificationHelper.CHANNEL_WORKFLOWS,
            title = title,
            text = "$body (Tap to open REN AI)"
        )
        if (wf != null) {
            db.workflowDao().update(
                wf.copy(
                    lastRunAt = System.currentTimeMillis(),
                    lastStatus = "Triggered notification on schedule"
                )
            )
            db.taskHistoryDao().insert(
                TaskHistoryEntity(
                    command = wf.name,
                    toolName = "execute_approved_workflow",
                    riskLevel = "LOW",
                    status = "COMPLETED",
                    detail = "WorkManager scheduled trigger fired"
                )
            )
        }
        return Result.success()
    }
}

object WorkflowScheduler {
    fun scheduleDailyWorkflow(context: Context, workflowId: Long, name: String, hour: Int, minute: Int) {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val now = Calendar.getInstance(tz)
        val target = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val initialDelayMs = (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
        val req = PeriodicWorkRequestBuilder<WorkflowWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("workflowId" to workflowId, "name" to name))
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ren_workflow_$workflowId",
            ExistingPeriodicWorkPolicy.UPDATE,
            req
        )
    }

    fun cancelWorkflow(context: Context, workflowId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("ren_workflow_$workflowId")
    }

    fun scheduleReminder(
        context: Context,
        reminderId: Long,
        title: String,
        notes: String,
        dueAtMillis: Long,
        repeatRule: String = "NONE"
    ) {
        val delayMs = (dueAtMillis - System.currentTimeMillis()).coerceAtLeast(5_000L)
        val data = workDataOf(
            "reminderId" to reminderId,
            "title" to title,
            "notes" to notes
        )
        when (repeatRule.uppercase()) {
            "DAILY" -> {
                val req = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .build()
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    "ren_reminder_$reminderId",
                    ExistingPeriodicWorkPolicy.UPDATE,
                    req
                )
            }
            "WEEKLY" -> {
                val req = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .build()
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    "ren_reminder_$reminderId",
                    ExistingPeriodicWorkPolicy.UPDATE,
                    req
                )
            }
            else -> {
                val req = OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "ren_reminder_$reminderId",
                    ExistingWorkPolicy.REPLACE,
                    req
                )
            }
        }
    }

    fun cancelReminder(context: Context, reminderId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("ren_reminder_$reminderId")
    }
}
