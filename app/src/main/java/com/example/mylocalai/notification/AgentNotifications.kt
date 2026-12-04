package com.example.mylocalai.notification
import com.example.mylocalai.R

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.mylocalai.MainActivity

object AppVisibility {
    @Volatile
    var isForeground: Boolean = false
}

/** Set from MainActivity.onCreate before Compose/ViewModel init, so a notification tap wins the session race. */
object NotificationTarget {
    @Volatile var sessionId: String? = null
    @Volatile var taskId: String? = null
    @Volatile var openJobs = false
    private val _events = kotlinx.coroutines.flow.MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    val events: kotlinx.coroutines.flow.SharedFlow<Unit> = _events
    @Volatile private var pending = false

    fun hasPending(): Boolean = pending

    fun setFrom(intent: android.content.Intent) {
        // Each intent may carry only one kind of target. Do not clear a target
        // still waiting to be delivered from another recent notification.
        intent.getStringExtra("notification_session_id")?.takeIf { it.isNotBlank() }?.let { sessionId = it }
        intent.getStringExtra("software_task_id")?.takeIf { it.isNotBlank() }?.let { taskId = it }
        if (intent.hasExtra("completed_job_id")) openJobs = true
        if (sessionId != null || taskId != null || openJobs) {
            pending = true
            _events.tryEmit(Unit)
        }
    }

    fun consume(): Triple<String?, String?, Boolean> {
        val result = Triple(sessionId, taskId, openJobs)
        sessionId = null
        taskId = null
        openJobs = false
        pending = false
        return result
    }
}

object AgentNotifications {
    private const val CHANNEL_ID = "agent_replies"
    private const val TASK_CHANNEL_ID = "software_task_progress"
    private const val DOWNLOAD_CHANNEL_ID = "file_downloads"

    /** Called once from Application.onCreate — never create channels per notification. */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Agent replies", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Alerts when a remote AI response arrives while the app is in the background"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(TASK_CHANNEL_ID, "Software task progress", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Progress updates for persistent Agent Bridge software tasks"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(DOWNLOAD_CHANNEL_ID, "File downloads", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Alerts when a PC file finishes downloading to the phone"
            }
        )
    }

    fun notifyDownload(context: Context, fileName: String, success: Boolean, detail: String) {
        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notificationId = ("download:$fileName").hashCode()
            val notification = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
                .setSmallIcon(if (success) android.R.drawable.stat_sys_download_done else android.R.drawable.stat_notify_error)
                .setContentTitle(if (success) "Download complete" else "Download failed")
                .setContentText(if (success) detail.take(120).ifBlank { "$fileName saved" } else "$fileName: ${detail.take(120)}")
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            manager.notify(notificationId, notification)
        } catch (error: SecurityException) {
            Log.w("AgentNotifications", "Notification permission is unavailable (${error.javaClass.simpleName})")
        } catch (error: Exception) {
            Log.w("AgentNotifications", "Could not post download notification (${error.javaClass.simpleName})")
        }
    }

    fun notifyReply(
        context: Context,
        sessionId: String,
        prompt: String,
        answer: String,
        requestId: String? = null,
        baseUrl: String? = null,
    ) {
        try {
            val notificationId = (System.currentTimeMillis() and 0x7fffffff).toInt()
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("notification_session_id", sessionId)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle(context.getString(R.string.notif_reply_title))
                .setContentText(answer.trim().replace('\n', ' ').take(150).ifBlank { context.getString(R.string.notif_reply_fallback) })
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "Request: ${prompt.trim().take(180)}\n\n${answer.trim().take(1200)}"
                    )
                )
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            if (!requestId.isNullOrBlank() && !baseUrl.isNullOrBlank()) {
                val stopIntent = Intent(context, ChatJobActionReceiver::class.java).apply {
                    putExtra("chat_job_id", requestId)
                    putExtra("chat_job_base_url", baseUrl)
                }
                val stopPending = PendingIntent.getBroadcast(
                    context,
                    notificationId,
                    stopIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                builder.addAction(android.R.drawable.ic_delete, "Stop", stopPending)
            }
            val notification = builder.build()
            manager.notify(notificationId, notification)
        } catch (error: SecurityException) {
            Log.w("AgentNotifications", "Notification permission is unavailable (${error.javaClass.simpleName})")
        } catch (error: Exception) {
            Log.w("AgentNotifications", "Could not post reply notification (${error.javaClass.simpleName})")
        }
    }

    private val lastTaskNotice = mutableMapOf<String, Pair<String, Long>>()

    fun notifySoftwareTaskProgress(
        context: Context,
        taskId: String,
        objective: String,
        status: String,
        phase: String,
        stepsDone: Int?,
        stepsTotal: Int?,
    ) {
        try {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("software_task_id", taskId)
            }
            val requestCode = taskId.hashCode()
            val pendingIntent = PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val progress = if (stepsDone != null || stepsTotal != null) " · ${stepsDone ?: 0}/${stepsTotal ?: "?"} steps" else ""
            val terminal = status.lowercase() in setOf("completed", "failed", "cancelled", "paused", "needs_input", "interrupted")
            val signature = status.lowercase() + "|" + phase
            val previous = lastTaskNotice[taskId]
            val now = System.currentTimeMillis()
            if (!terminal && previous != null && previous.first == signature && now - previous.second < 5 * 60_000L) {
                return
            }
            lastTaskNotice[taskId] = signature to now
            val notification = NotificationCompat.Builder(context, TASK_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(if (terminal) context.getString(R.string.notif_task_title, status.lowercase())
                    else context.getString(R.string.notif_task_progress, status.lowercase()))
                .setContentText(listOf(objective.take(80), phase.takeIf(String::isNotBlank), progress.removePrefix(" · ").takeIf(String::isNotBlank)).filterNotNull().joinToString(" · "))
                .setStyle(NotificationCompat.BigTextStyle().bigText("$objective\nStatus: $status\nPhase: ${phase.ifBlank { "—" }}$progress\nTask ID: $taskId"))
                .setContentIntent(pendingIntent)
                .setAutoCancel(terminal)
                .setOngoing(!terminal)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
            manager.notify(requestCode, notification)
        } catch (error: SecurityException) {
            Log.w("AgentNotifications", "Notification permission is unavailable (${error.javaClass.simpleName})")
        } catch (error: Exception) {
            Log.w("AgentNotifications", "Could not post software task progress (${error.javaClass.simpleName})")
        }
    }
}
