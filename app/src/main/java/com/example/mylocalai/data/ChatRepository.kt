package com.example.mylocalai.data

import android.content.Context
import com.example.mylocalai.data.local.LocalChatRepository
import com.example.mylocalai.model.ChatMessage
import com.example.mylocalai.model.ChatRequest
import com.example.mylocalai.model.AgentsResponse
import com.example.mylocalai.model.ConnectionMode
import com.example.mylocalai.model.AsyncChatJobCreated
import com.example.mylocalai.model.AsyncChatJobStatus
import com.example.mylocalai.model.AsyncChatJobEventsPage
import com.example.mylocalai.model.AsyncChatJobEvent
import com.example.mylocalai.model.AsyncPlanJobStatus
import com.example.mylocalai.model.StreamChunk
import com.example.mylocalai.model.SystemStats
import com.example.mylocalai.model.RemoteFileEntry
import com.example.mylocalai.model.RemoteFileListing
import com.example.mylocalai.model.FileTransferRequest
import com.example.mylocalai.model.RemoteFileDownload
import com.example.mylocalai.model.ServerHealthMetrics
import com.example.mylocalai.model.CommandRequest
import com.example.mylocalai.model.CommandResponse
import com.example.mylocalai.model.JobDto
import com.example.mylocalai.model.SearchResponse
import com.example.mylocalai.model.ServiceRequest
import com.example.mylocalai.model.PackageRequest
import com.example.mylocalai.model.ScheduleRequest
import com.example.mylocalai.model.AppLaunchRequest
import com.example.mylocalai.model.DesktopRequest
import com.example.mylocalai.model.AgentNotesResponse
import com.example.mylocalai.model.AgentNoteRequest
import com.example.mylocalai.model.SoftwareTaskRequest
import com.example.mylocalai.model.SoftwareTaskResumeRequest
import com.example.mylocalai.model.SessionResetResponse
import com.example.mylocalai.data.remote.RetrofitClient
import com.example.mylocalai.data.remote.BridgeToolResultFormatter
import com.example.mylocalai.data.remote.HealthParser
import com.example.mylocalai.data.remote.JobResponseParser
import com.example.mylocalai.data.remote.ServerLogsParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.Job
import kotlin.coroutines.coroutineContext
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody
import okhttp3.MediaType
import okio.BufferedSink
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.io.InputStreamReader
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

class ChatRepository(context: Context) {
    private val localHistory = LocalChatRepository(context)

    fun getAllSessionsFlow() = localHistory.getAllSessionsFlow()
    fun searchSessionsFlow(query: String) = localHistory.searchSessionsFlow(query)
    suspend fun getAllSessions() = localHistory.getAllSessions()
    suspend fun getSessionState(baseUrl: String, sessionId: String) =
        service(baseUrl).getSessionState(sessionId)
    suspend fun createPlan(baseUrl: String, request: com.example.mylocalai.model.PlanRequest) =
        service(baseUrl).createPlan(request)
    suspend fun createPlanJob(baseUrl: String, request: com.example.mylocalai.model.PlanRequest, idempotencyKey: String) =
        service(baseUrl).createPlanJob(idempotencyKey, request)
    suspend fun getPlanJob(baseUrl: String, requestId: String): AsyncPlanJobStatus =
        service(baseUrl).getPlanJob(requestId)
    suspend fun reviewFiles(baseUrl: String, request: com.example.mylocalai.model.ReviewRequest) =
        service(baseUrl).reviewFiles(request)
    suspend fun writeRemoteFile(baseUrl: String, request: com.example.mylocalai.model.FileWriteRequest) =
        service(baseUrl).writeRemoteFile(request).use { it.string() }
    suspend fun getSession(sessionId: String) = localHistory.getSession(sessionId)
    suspend fun getMessageById(messageId: String) = localHistory.getMessageById(messageId)
    suspend fun getMessageByDelegatedTaskId(taskId: String) = localHistory.getMessageByDelegatedTaskId(taskId)
    suspend fun getSessionIdByDelegatedTaskId(taskId: String) = localHistory.getSessionIdByDelegatedTaskId(taskId)
    fun getMessagesFlow(sessionId: String) = localHistory.getMessagesFlow(sessionId)
    suspend fun createSession(sessionId: String, title: String = "New chat") = localHistory.createSession(sessionId, title)
    suspend fun renameSession(sessionId: String, title: String) = localHistory.renameSession(sessionId, title)
    suspend fun pinSession(sessionId: String, pinned: Boolean) = localHistory.pinSession(sessionId, pinned)
    suspend fun saveMessage(sessionId: String, message: ChatMessage) = localHistory.saveMessage(sessionId, message)
    suspend fun upsertSessionPreservingTimestamp(sessionId: String, title: String, updatedAt: Long) =
        localHistory.upsertSessionPreservingTimestamp(sessionId, title, updatedAt)
    suspend fun mergeRemoteMessagesPreservingTimestamps(sessionId: String, messages: List<ChatMessage>) =
        localHistory.mergeRemoteMessagesPreservingTimestamps(sessionId, messages)
    suspend fun deleteSession(sessionId: String) = localHistory.deleteSession(sessionId)
    suspend fun deleteMessage(messageId: String) = localHistory.deleteMessage(messageId)
    suspend fun clearMessagesForSession(sessionId: String) = localHistory.clearMessagesForSession(sessionId)
    suspend fun clearMessagesForSessions(sessionIds: List<String>) = localHistory.clearMessagesForSessions(sessionIds)
    suspend fun resetServerSession(baseUrl: String, sessionId: String): SessionResetResponse =
        service(baseUrl).resetSession(sessionId)

    private fun service(baseUrl: String) = RetrofitClient.createApiService(baseUrl)

    suspend fun requestAgentChat(baseUrl: String, request: ChatRequest, idempotencyKey: String) = service(baseUrl).chat(idempotencyKey, request)
    suspend fun createAgentChatJob(baseUrl: String, request: ChatRequest, idempotencyKey: String): AsyncChatJobCreated =
        service(baseUrl).createAgentChatJob(idempotencyKey, request)
    suspend fun createPureChatJob(baseUrl: String, request: ChatRequest, idempotencyKey: String): AsyncChatJobCreated =
        service(baseUrl).createPureChatJob(idempotencyKey, request)
    suspend fun getAgentChatJob(baseUrl: String, requestId: String): AsyncChatJobStatus =
        service(baseUrl).getAgentChatJob(requestId)
    suspend fun getAgentChatJobEvents(baseUrl: String, requestId: String, afterId: Long): AsyncChatJobEventsPage =
        service(baseUrl).getAgentChatJobEvents(requestId, afterId)
    suspend fun streamAgentChatJobEvents(
        baseUrl: String,
        requestId: String,
        afterId: Long = 0,
        onEvent: (AsyncChatJobEvent) -> Unit,
        onTerminalStatus: (String) -> Unit,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = Request.Builder()
            .url("$cleanUrl/api/chat/jobs/$requestId/events/stream?after_id=$afterId")
            .get()
            .build()
        val call = sseClient.newCall(request)
        coroutineContext[Job]?.invokeOnCompletion { call.cancel() }
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) return@use
                val body = response.body ?: return@use
                val source = body.source()
                var eventType = ""
                var terminalSeen = false
                val dataLines = mutableListOf<String>()

                fun dispatch() {
                    val data = dataLines.joinToString("\n").trim()
                    dataLines.clear()
                    if (data.isBlank()) return
                    if (eventType == "status") {
                        // The job is finished: stop the stream.
                        terminalSeen = true
                        val status = runCatching {
                            JSONObject(data).optString("status").takeIf { it.isNotBlank() }
                        }.getOrNull()
                        onTerminalStatus(status ?: "running")
                        return
                    }
                    val parsed = runCatching { JSONObject(data) }.getOrNull()
                    val event = parsed?.let { json ->
                        AsyncChatJobEvent(
                            event_id = json.optLong("event_id", 0),
                            event_type = json.optString("event_type", eventType).ifBlank { eventType },
                            message = json.optString("message", ""),
                            created_at = json.optString("created_at", ""),
                        )
                    }
                    if (event != null) onEvent(event)
                }

                while (isActive && !terminalSeen && !source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    when {
                        line.isEmpty() -> dispatch()
                        line.startsWith("event:") -> eventType = line.removePrefix("event:").trim()
                        line.startsWith("data:") -> dataLines.add(line.removePrefix("data:").trim())
                    }
                }
                if (!terminalSeen) dispatch()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            call.cancel()
        }
    }
    suspend fun clearQueue(baseUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = baseUrl.trim().removeSuffix("/")
            val request = Request.Builder()
                .url("$cleanUrl/api/queue/clear?confirm=true")
                .post("{}".toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Queue clear failed: ${response.code}")
                Unit
            }
        }
    }

    suspend fun cancelAgentChatJob(baseUrl: String, requestId: String): String =
        service(baseUrl).cancelAgentChatJob(requestId).use { it.string() }
    suspend fun runCommand(baseUrl: String, request: CommandRequest): CommandResponse = service(baseUrl).runCommand(request)
    suspend fun startJob(baseUrl: String, request: CommandRequest): JobDto =
        service(baseUrl).startJob(request).job ?: throw java.io.IOException("The bridge did not return a job record.")
    suspend fun getJobs(baseUrl: String): List<JobDto> = service(baseUrl).getJobs(50).jobs
    suspend fun getJob(baseUrl: String, jobId: String): JobDto =
        service(baseUrl).getJob(jobId).use { body ->
            JobResponseParser.parse(body.string()) ?: throw java.io.IOException("The bridge returned an invalid job status response.")
        }
    suspend fun cancelJob(baseUrl: String, jobId: String): String = service(baseUrl).cancelJob(jobId).use { it.string() }
    suspend fun searchWeb(baseUrl: String, query: String): SearchResponse = service(baseUrl).search(query, 5)
    suspend fun getProcesses(baseUrl: String): String = service(baseUrl).getProcesses().use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun serviceAction(baseUrl: String, request: ServiceRequest): String = service(baseUrl).serviceAction(request).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun packageAction(baseUrl: String, request: PackageRequest): String = service(baseUrl).packageAction(request).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun scheduleAction(baseUrl: String, request: ScheduleRequest): String = service(baseUrl).scheduleAction(request).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun getApps(baseUrl: String, query: String): String = service(baseUrl).getApps(query).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun launchApp(baseUrl: String, request: AppLaunchRequest): String = service(baseUrl).launchApp(request).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun desktopAction(baseUrl: String, request: DesktopRequest): String = service(baseUrl).desktopAction(request).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun desktopDiagnostics(baseUrl: String): String = service(baseUrl).desktopDiagnostics().use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun getHealthRaw(baseUrl: String): String = service(baseUrl).getHealth().use { it.string() }
    suspend fun getHealth(baseUrl: String): String = HealthParser.extractHealthText(getHealthRaw(baseUrl))

    suspend fun fetchHealth(baseUrl: String): ServerHealthMetrics = withContext(Dispatchers.IO) {
        val raw = getHealthRaw(baseUrl)
        val json = org.json.JSONObject(raw)
        val jobs = json.optJSONObject("jobs") ?: throw Exception("No jobs in health response")
        val chatJobs = json.optJSONObject("chat_jobs") ?: throw Exception("No chat_jobs in health response")
        val system = json.optJSONObject("system") ?: throw Exception("No system in health response")
        val memory = json.optJSONObject("memory") ?: throw Exception("No memory in health response")
        val workers = json.optJSONObject("workers") ?: throw Exception("No workers in health response")
        ServerHealthMetrics(
            availableMemoryBytes = memory.optLong("available_bytes"),
            diskFreeBytes = system.optLong("disk_free_bytes"),
            diskFreePercent = system.optDouble("disk_free_percent", 0.0).toFloat(),
            chatJobsPending = chatJobs.optInt("running", 0),
            staleTaskHeartbeats = workers.optInt("stale_task_heartbeats", 0),
            chatJobsRunning = chatJobs.optInt("running", 0),
            chatJobsQueued = chatJobs.optInt("queued", 0),
        )
    }

    suspend fun fetchCommandCenterChatStore(commandCenterUrl: String): Result<org.json.JSONObject> = withContext(Dispatchers.IO) {
        val cleanUrl = commandCenterUrl.trim().removeSuffix("/")
        val request = runCatching { Request.Builder().url("$cleanUrl/api/chat-store").get().build() }
            .getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}"))
                Result.success(org.json.JSONObject(body.ifBlank { "{}" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pushCommandCenterChatStore(commandCenterUrl: String, store: org.json.JSONObject): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = commandCenterUrl.trim().removeSuffix("/")
        val body = store.toString().toRequestBody("application/json".toMediaType())
        val request = runCatching { Request.Builder().url("$cleanUrl/api/chat-store").post(body).build() }
            .getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}"))
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyPairingCode(baseUrl: String, code: String): Result<com.example.mylocalai.util.PairingInfo> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        if (!com.example.mylocalai.util.PairingQrParser.isAllowedUrl(cleanUrl)) {
            return@withContext Result.failure(IllegalArgumentException("Bridge URL is not a private or Tailscale address"))
        }
        val body = org.json.JSONObject().put("code", code.trim().uppercase()).toString()
            .toRequestBody("application/json".toMediaType())
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/pair/verify").post(body).apply {
                com.example.mylocalai.data.remote.RetrofitClient.tokenFor(cleanUrl)?.let { header("X-Bridge-Token", it) }
            }.build()
        }.getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: ${text.take(160)}"))
                }
                val info = com.example.mylocalai.util.PairingQrParser.parseVerifyResponse(text, code)
                if (info == null) Result.failure(Exception("Invalid pairing response"))
                else Result.success(info)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearCommandCenterChatStore(commandCenterUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = commandCenterUrl.trim().removeSuffix("/")
        val body = """{"confirm":true}""".toRequestBody("application/json".toMediaType())
        val request = runCatching { Request.Builder().url("$cleanUrl/api/chat-store/clear").post(body).build() }
            .getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}: ${text.take(200)}"))
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearServerConversations(baseUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching { Request.Builder().url("$cleanUrl/api/conversations/clear?confirm=true").post("".toRequestBody(null)).build() }
            .getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}: ${text.take(200)}"))
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun previewClearServerConversations(baseUrl: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching { Request.Builder().url("$cleanUrl/api/conversations/clear?dry_run=true").post("".toRequestBody(null)).build() }
            .getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}: ${text.take(200)}"))
                val obj = org.json.JSONObject(text.ifBlank { "{}" })
                val msg = "Bridge will delete ${obj.optInt("messages_deleted")} messages, ${obj.optInt("chat_requests_deleted")} requests, ${obj.optInt("chat_request_events_deleted")} events, ${obj.optInt("session_state_deleted")} session states, ${obj.optInt("session_turns_deleted")} turns, ${obj.optInt("session_summaries_deleted")} summaries (${obj.optInt("active_requests_preserved")} active preserved)."
                Result.success(msg)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun detectObjectsYolo(baseUrl: String, imagesBase64: List<String>): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val payload = org.json.JSONObject().apply {
            put("images", org.json.JSONArray().apply { imagesBase64.forEach { put(it) } })
            put("confidence", 0.35)
            put("max_detections", 20)
        }
        val body = payload.toString().toRequestBody("application/json".toMediaType())
        val request = runCatching { Request.Builder().url("$cleanUrl/api/vision/detect").post(body).build() }
            .getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}: ${text.take(300)}"))
                val obj = org.json.JSONObject(text.ifBlank { "{}" })
                val lines = mutableListOf<String>()
                val results = obj.optJSONArray("results") ?: org.json.JSONArray()
                for (i in 0 until results.length()) {
                    val r = results.optJSONObject(i) ?: continue
                    val dets = r.optJSONArray("detections") ?: org.json.JSONArray()
                    if (dets.length() == 0) {
                        lines += "Image ${i + 1}: no confident COCO objects detected."
                    } else {
                        val parts = mutableListOf<String>()
                        for (j in 0 until dets.length()) {
                            val d = dets.optJSONObject(j) ?: continue
                            val label = d.optString("label", "?")
                            val conf = (d.optDouble("confidence", 0.0) * 100.0).toInt()
                            parts += "$label ${conf}%"
                        }
                        lines += "Image ${i + 1}: ${parts.joinToString(", ")}"
                    }
                }
                if (lines.isEmpty()) lines += "No detection result."
                Result.success(lines.joinToString("\n"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun getLogs(baseUrl: String, lines: Int = 200): String = service(baseUrl).getLogs(lines.coerceIn(1, 200)).use { ServerLogsParser.extractLogText(it.string()) }
    suspend fun getTags(baseUrl: String, refresh: Boolean = false): String = service(baseUrl).getTags(refresh).use { BridgeToolResultFormatter.format(it.string()) }
    suspend fun getBridgeHelp(baseUrl: String): String = service(baseUrl).getBridgeHelp().use { it.string() }
    suspend fun getAgentNotes(baseUrl: String, afterId: Long): AgentNotesResponse = service(baseUrl).getAgentNotes(limit = 50, afterId = afterId)
    suspend fun postAgentNote(baseUrl: String, request: AgentNoteRequest): String = service(baseUrl).postAgentNote(request).use { it.string() }
    suspend fun createSoftwareTask(baseUrl: String, key: String, request: SoftwareTaskRequest): String =
        service(baseUrl).createSoftwareTask(key, request).use { it.string() }
    suspend fun getSoftwareTask(baseUrl: String, taskId: String, statusUrl: String? = null): String =
        (if (statusUrl.isNullOrBlank()) service(baseUrl).getSoftwareTask(taskId) else service(baseUrl).getSoftwareTaskAt(statusUrl)).use { it.string() }
    suspend fun getSoftwareTaskEvents(baseUrl: String, taskId: String, afterId: Long, eventsUrl: String? = null): String =
        (if (eventsUrl.isNullOrBlank()) service(baseUrl).getSoftwareTaskEvents(taskId, afterId) else service(baseUrl).getSoftwareTaskEventsAt(eventsUrl, afterId)).use { it.string() }
    suspend fun resumeSoftwareTask(baseUrl: String, taskId: String, request: SoftwareTaskResumeRequest): String =
        service(baseUrl).resumeSoftwareTask(taskId, request).use { it.string() }
    suspend fun cancelSoftwareTask(baseUrl: String, taskId: String): String =
        service(baseUrl).cancelSoftwareTask(taskId).use { it.string() }
    suspend fun getSoftwareTaskDiff(baseUrl: String, taskId: String, diffUrl: String? = null): String =
        (if (diffUrl.isNullOrBlank()) service(baseUrl).getSoftwareTaskDiff(taskId) else service(baseUrl).getSoftwareTaskDiffAt(diffUrl)).use { it.string() }
    suspend fun deleteSoftwareTaskWorktree(baseUrl: String, taskId: String): String =
        service(baseUrl).deleteSoftwareTaskWorktree(taskId, confirm = true).use { it.string() }

    suspend fun listRemoteFiles(baseUrl: String, path: String, asRoot: Boolean = false): Result<RemoteFileListing> = withContext(Dispatchers.IO) {
        runCatching {
            // The bridge exposes GET /api/files for whole-filesystem browsing.
            val raw = service(baseUrl).listFiles(path, limit = 500, asRoot = asRoot).use { it.string() }
            val root = runCatching { JSONObject(raw) }.getOrNull()
                ?: throw java.io.IOException("The server returned an invalid directory listing.")
            val detail = listOf("detail", "message", "error").firstNotNullOfOrNull { key ->
                root.optString(key).takeIf { it.isNotBlank() && it != "null" }
            }
            if (!detail.isNullOrBlank()) throw java.io.IOException(detail)
            val array = root.optJSONArray("entries") ?: org.json.JSONArray()
            val entries = buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val name = item.optString("name").takeIf(String::isNotBlank) ?: continue
                    val entryPath = item.optString("path").takeIf(String::isNotBlank)
                        ?: "$path/$name".replace("//", "/")
                    val kind = item.optString("kind")
                    val isDirectory = kind.equals("dir", true) || item.optBoolean("is_dir") ||
                        kind.equals("directory", true)
                    add(
                        RemoteFileEntry(
                            name = name,
                            path = entryPath,
                            isDirectory = isDirectory,
                            isSymlink = item.optBoolean("is_symlink"),
                            size = item.optLong("size", -1).takeIf { it >= 0 },
                            modified = item.optString("modified").takeIf(String::isNotBlank),
                        )
                    )
                }
            }
            RemoteFileListing(
                entries = entries,
                truncated = root.optBoolean("truncated"),
                elevated = root.optBoolean("elevated"),
            )
        }
    }

    suspend fun transferRemoteFile(
        baseUrl: String,
        source: String,
        destination: String,
        operation: String,
        asRoot: Boolean = false,
        confirm: Boolean = true,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            service(baseUrl).transferFile(
                FileTransferRequest(source, destination, operation, asRoot, confirm)
            ).use { it.string() }
        }
    }

    private fun responseDetail(raw: String): String {
        if (raw.isBlank()) return "The server returned no additional detail."
        val json = runCatching { JSONObject(raw) }.getOrNull() ?: return raw
        return listOf("detail", "message", "error").firstNotNullOfOrNull { key ->
            json.optString(key).takeIf { it.isNotBlank() && it != "null" }
        } ?: raw
    }

    fun streamSse(baseUrl: String, request: ChatRequest): Flow<StreamChunk> = callbackFlow {
        val service = RetrofitClient.createApiService(baseUrl)
        val call = service.streamChat(request)
        val readerJob = launch(Dispatchers.IO) {
            try {   
                val response = call.execute()
                if (response.code() == 404) {
                    response.raw().close()
                    val fallback = service.chat(request)
                    trySend(StreamChunk(content = fallback.assistant_text ?: fallback.message?.content.orEmpty(), isDone = true))
                    close()
                    return@launch
                }
                if (!response.isSuccessful) {
                    val errorText = response.errorBody()?.string().orEmpty()
                    response.raw().close()
                    throw java.io.IOException("Chat stream failed (${response.code()}): $errorText")
                }

                response.body()?.use { body ->
                    val source = body.source()
                    var eventData = StringBuilder()
                    var streamDone = false

                    fun emitEvent() {
                        val payload = eventData.toString().trim()
                        eventData = StringBuilder()
                        if (payload.isBlank()) return
                        if (payload == "[DONE]") {
                            streamDone = true
                            trySend(StreamChunk(isDone = true))
                            return
                        }

                        val parsed = runCatching { JSONObject(payload) }.getOrNull()
                        if (parsed == null) {
                            trySend(StreamChunk(content = payload))
                            return
                        }
                        val choices = parsed.optJSONArray("choices")
                        val delta = choices?.optJSONObject(0)?.optJSONObject("delta")
                        val message = parsed.optJSONObject("message")
                        val content = when {
                            delta != null -> delta.optString("content", "")
                            message != null -> message.optString("content", "")
                            parsed.has("token") -> parsed.optString("token", "")
                            parsed.has("content") -> parsed.optString("content", "")
                            parsed.has("response") -> parsed.optString("response", "")
                            else -> ""
                        }
                        val eventType = parsed.optString("type", parsed.optString("event", ""))
                        val eventData = parsed.optString("data", "")
                        val stdout = parsed.optString("stdout", "")
                            .ifBlank { eventData.takeIf { eventType.equals("stdout", true) }.orEmpty() }
                            .takeIf(String::isNotBlank)
                        val stderr = parsed.optString("stderr", "")
                            .ifBlank { eventData.takeIf { eventType.equals("stderr", true) }.orEmpty() }
                            .takeIf(String::isNotBlank)
                        val exitCode = when {
                            parsed.has("exit_code") -> parsed.optInt("exit_code")
                            parsed.has("returncode") -> parsed.optInt("returncode")
                            else -> null
                        }
                        val output = buildString {
                            if (stdout != null) append("stdout:\n").append(stdout)
                            if (stderr != null) {
                                if (isNotEmpty()) append('\n')
                                append("stderr:\n").append(stderr)
                            }
                            if (exitCode != null) {
                                if (isNotEmpty()) append('\n')
                                append("exit_code: ").append(exitCode)
                            }
                        }
                        streamDone = parsed.optBoolean("done", false)
                        trySend(
                            StreamChunk(
                                content = content,
                                actionSummary = output,
                                isDone = streamDone
                            )
                        )
                    }

                    while (!source.exhausted() && !streamDone && isActive) {
                        val line = source.readUtf8Line() ?: break
                        when {
                            line.isEmpty() -> emitEvent()
                            line.startsWith("data:") -> {
                                if (eventData.isNotEmpty()) eventData.append('\n')
                                eventData.append(line.removePrefix("data:").trimStart())
                            }
                        }
                    }
                    emitEvent()
                }
                trySend(StreamChunk(isDone = true))
                close()
            } catch (error: Exception) {
                if (isActive) close(error)
            }
        }
        awaitClose {
            call.cancel()
            readerJob.cancel()
        }
    }

    // 20-minute timeouts (1200 seconds) for heavy multi-step agent tool loops.
    // Keep idle sockets shorter than the bridge's 5s keep-alive: otherwise the
    // first request after a pause reuses a socket uvicorn already closed and
    // fails with "unexpected end of stream" (requests are intentionally not
    // retried so timed-out commands are never replayed).
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(1200, TimeUnit.SECONDS)
        .readTimeout(1200, TimeUnit.SECONDS)
        .writeTimeout(1200, TimeUnit.SECONDS)
        .connectionPool(ConnectionPool(5, 4, TimeUnit.SECONDS))
        .retryOnConnectionFailure(false)
        .build()

    // SSE needs fast failure detection so the app can reconnect with backoff.
    private val sseClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    suspend fun getAgents(baseUrl: String): AgentsResponse = service(baseUrl).getAgents()

    suspend fun fetchModels(baseUrl: String, refresh: Boolean = false): Result<List<String>> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        // Invalid URLs throw from Request.Builder; return a normal failure so
        // the periodic probe can never crash the app.
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/tags?refresh=$refresh").get().build()
        }.getOrElse { return@withContext Result.failure(it) }

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }

                val bodyString = response.body?.string()
                    ?: return@withContext Result.failure(Exception("Empty response body"))

                val json = JSONObject(bodyString)
                val modelsArray = json.optJSONArray("models") ?: JSONArray()
                val modelNames = mutableListOf<String>()

                for (i in 0 until modelsArray.length()) {
                    val modelObj = modelsArray.optJSONObject(i)
                    val name = if (modelObj != null) {
                        modelObj.optString("name", "").ifBlank { modelObj.optString("model", "") }
                    } else {
                        modelsArray.optString(i, "")
                    }
                    if (name.isNotBlank() && name !in modelNames) {
                        modelNames.add(name)
                    }
                }

                if (modelNames.isEmpty()) {
                    Result.success(PreferencesRepository.DEFAULT_MODEL_CHAIN)
                } else {
                    Result.success(modelNames)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchModelSizes(baseUrl: String, refresh: Boolean = false): Result<Map<String, Long>> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/tags?refresh=$refresh").get().build()
        }.getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }
                val bodyString = response.body?.string()
                    ?: return@withContext Result.failure(Exception("Empty response body"))
                val modelsArray = JSONObject(bodyString).optJSONArray("models") ?: JSONArray()
                val sizes = mutableMapOf<String, Long>()
                for (i in 0 until modelsArray.length()) {
                    val modelObj = modelsArray.optJSONObject(i) ?: continue
                    val name = modelObj.optString("name", "").ifBlank { modelObj.optString("model", "") }
                    val size = modelObj.optLong("size", 0L)
                    if (name.isNotBlank() && size > 0) sizes[name] = size
                }
                Result.success(sizes)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchModelCatalog(baseUrl: String, refresh: Boolean = false): Result<Map<String, com.example.mylocalai.model.ModelCatalogInfo>> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/tags?refresh=$refresh").get().build()
        }.getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }
                val bodyString = response.body?.string()
                    ?: return@withContext Result.failure(Exception("Empty response body"))
                val modelsArray = JSONObject(bodyString).optJSONArray("models") ?: JSONArray()
                val catalog = mutableMapOf<String, com.example.mylocalai.model.ModelCatalogInfo>()
                for (i in 0 until modelsArray.length()) {
                    val obj = modelsArray.optJSONObject(i) ?: continue
                    val name = obj.optString("name", "").ifBlank { obj.optString("model", "") }
                    if (name.isBlank()) continue
                    val capsArray = obj.optJSONArray("capabilities")
                    val caps = mutableSetOf<String>()
                    if (capsArray != null) for (c in 0 until capsArray.length()) caps += capsArray.optString(c, "")
                    catalog[name] = com.example.mylocalai.model.ModelCatalogInfo(
                        sizeBytes = obj.optLong("size", obj.optLong("size_bytes", 0L)),
                        effectiveCtx = obj.optInt("effective_ctx", 0),
                        capabilities = caps.filter { it.isNotBlank() }.toSet(),
                    )
                }
                Result.success(catalog)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun probeBaseUrl(baseUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/tags").get().build()
        }.getOrElse { return@withContext Result.failure(it) }
        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("HTTP Error: ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadFile(
        baseUrl: String,
        fileName: String,
        fileBytes: ByteArray,
        mimeType: String,
        destination: String = "workspace",
        asRoot: Boolean = false,
        confirm: Boolean = false,
        onProgress: (sentBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val mediaType = (if (mimeType.isNotBlank()) mimeType else "application/octet-stream").toMediaTypeOrNull()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                fileName,
                ProgressRequestBody(fileBytes, mediaType, onProgress)
            )
            .addFormDataPart("destination", destination)
            .build()

        val request = Request.Builder()
            .url("$cleanUrl/api/upload?destination=${URLEncoder.encode(destination, "UTF-8")}&as_root=$asRoot&confirm=$confirm")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    val detail = responseDetail(errBody)
                    val prefix = if (response.code == 413) "Upload size limit (HTTP 413)" else "Upload Error ${response.code}"
                    return@withContext Result.failure(Exception("$prefix: $detail"))
                }
                val respBody = response.body?.string() ?: "File uploaded successfully"
                Result.success(respBody)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchSystemStats(baseUrl: String): Result<SystemStats> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/health").get().build()
        }.getOrElse { return@withContext Result.failure(it) }

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }
                val bodyString = response.body?.string()
                    ?: return@withContext Result.failure(Exception("Empty stats response"))

                val json = JSONObject(bodyString)
                val memory = json.optJSONObject("memory")
                val system = json.optJSONObject("system")
                val totalBytes = memory?.optLong("total_bytes", 0L)?.takeIf { it > 0 }
                val availableBytes = memory?.optLong("available_bytes", 0L)?.takeIf { it > 0 }
                val usedBytes = if (totalBytes != null && availableBytes != null) (totalBytes - availableBytes).coerceAtLeast(0L) else null
                val ramPercent = if (totalBytes != null && usedBytes != null && totalBytes > 0) {
                    String.format(Locale.US, "%.1f%%", usedBytes.toDouble() / totalBytes.toDouble() * 100.0)
                } else "N/A"
                val diskTotal = system?.optLong("disk_root_total_bytes", 0L)?.takeIf { it > 0 }
                    ?: json.optLong("disk_total_bytes", 0L).takeIf { it > 0 }
                val diskFree = system?.optLong("disk_root_free_bytes", 0L)?.takeIf { it > 0 }
                    ?: json.optLong("disk_free_bytes", 0L).takeIf { it > 0 }
                val diskUsed = if (diskTotal != null && diskFree != null) (diskTotal - diskFree).coerceAtLeast(0L) else null
                val diskPercent = if (diskTotal != null && diskUsed != null && diskTotal > 0) {
                    String.format(Locale.US, "%.1f%%", diskUsed.toDouble() / diskTotal.toDouble() * 100.0)
                } else "N/A"
                val uptimeSeconds = json.optDouble("uptime_seconds", -1.0).takeIf { it >= 0 }
                val loadAvg = system?.optJSONArray("load_average")?.optDouble(0, Double.NaN)
                    ?.takeIf { !it.isNaN() }
                val cpuCount = system?.optInt("cpu_count", 0)?.takeIf { it > 0 } ?: 1
                val cpuUsage = if (loadAvg != null) String.format(Locale.US, "%.0f%% (1m load)", (loadAvg / cpuCount) * 100.0) else "N/A"
                val stats = SystemStats(
                    cpuUsage = cpuUsage,
                    uptime = uptimeSeconds?.let { formatUptimeSeconds(it.toLong()) } ?: "N/A",
                    ramUsed = usedBytes?.let(::formatBytesHuman) ?: "N/A",
                    ramTotal = totalBytes?.let(::formatBytesHuman) ?: "N/A",
                    ramPercent = ramPercent,
                    diskUsed = diskUsed?.let(::formatBytesHuman) ?: "N/A",
                    diskTotal = diskTotal?.let(::formatBytesHuman) ?: "N/A",
                    diskPercent = diskPercent
                )
                Result.success(stats)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun formatBytesHuman(bytes: Long): String = when {
        bytes >= 1024L * 1024 * 1024 -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024 * 1024))
        bytes >= 1024L * 1024 -> String.format(Locale.US, "%.0f MB", bytes / (1024.0 * 1024))
        bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }

    private fun formatUptimeSeconds(seconds: Long): String {
        val d = seconds / 86400
        val h = (seconds % 86400) / 3600
        val m = (seconds % 3600) / 60
        return when {
            d > 0 -> "${d}d ${h}h ${m}m"
            h > 0 -> "${h}h ${m}m"
            else -> "${m}m"
        }
    }

    suspend fun fetchServerLogs(baseUrl: String, lines: Int = 200): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val request = runCatching {
            Request.Builder().url("$cleanUrl/api/logs?lines=$lines").get().build()
        }.getOrElse { return@withContext Result.failure(it) }

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    return@withContext Result.failure(Exception("Logs Error ${response.code}: $errBody"))
                }
                val logs = response.body?.string()
                Result.success(ServerLogsParser.extractLogText(logs))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadFile(
        baseUrl: String,
        filePath: String,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): Result<RemoteFileDownload> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val encodedPath = URLEncoder.encode(filePath, "UTF-8")
        val request = Request.Builder()
            .url("$cleanUrl/api/download?path=$encodedPath")
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    return@withContext Result.failure(Exception("Download Error ${response.code}: $errBody"))
                }
                val body = response.body ?: return@withContext Result.failure(Exception("The download response was empty."))
                val contentLength = body.contentLength()
                if (contentLength > MAX_PREVIEW_BYTES) {
                    return@withContext Result.failure(IllegalArgumentException("This file is too large to preview (${contentLength} bytes)."))
                }
                val bytes = body.byteStream().use { input ->
                    val output = ByteArrayOutputStream(minOf(contentLength.coerceAtLeast(0L), MAX_PREVIEW_BYTES).toInt())
                    val chunk = ByteArray(8 * 1024)
                    var totalBytes = 0L
                    while (true) {
                        val read = input.read(chunk)
                        if (read < 0) break
                        totalBytes += read
                        onProgress(totalBytes, contentLength)
                        if (totalBytes > MAX_PREVIEW_BYTES) {
                            throw IllegalArgumentException("This file is too large to preview (limit is 8 MiB).")
                        }
                        output.write(chunk, 0, read)
                    }
                    output.toByteArray()
                }
                val extension = filePath.substringAfterLast('.', "").lowercase()
                val declaredType = body.contentType()?.let { contentType ->
                    "${contentType.type}/${contentType.subtype}"
                }.orEmpty()
                val mimeType = declaredType.takeIf { it != "application/octet-stream" }
                    ?: extensionMimeType(extension)
                val imageBytes = bytes.takeIf { mimeType.startsWith("image/") && mimeType != "image/svg+xml" }
                val textFile = mimeType.startsWith("text/") || mimeType in TEXT_MIME_TYPES
                val looksBinary = bytes.any { it == 0.toByte() }
                val content = if (textFile && !looksBinary) String(bytes, Charsets.UTF_8) else ""
                Result.success(RemoteFileDownload(content, mimeType, imageBytes, bytes.size))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadFileToOutput(
        baseUrl: String,
        filePath: String,
        asRoot: Boolean = false,
        maxBytes: Long = MAX_DOWNLOAD_BYTES,
        onProgress: (receivedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
        output: OutputStream,
    ): Result<Long> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val encodedPath = URLEncoder.encode(filePath, "UTF-8")
        val confirm = if (asRoot) "true" else "false"
        val request = Request.Builder()
            .url("$cleanUrl/api/download?path=$encodedPath&as_root=$asRoot&confirm=$confirm")
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    return@withContext Result.failure(Exception("Download Error ${response.code}: $errBody"))
                }
                val body = response.body ?: return@withContext Result.failure(Exception("The download response was empty."))
                val contentLength = body.contentLength()
                if (contentLength > maxBytes) {
                    return@withContext Result.failure(IllegalArgumentException("This file is too large to save (${contentLength} bytes). Limit is $maxBytes bytes."))
                }
                body.byteStream().use { input ->
                    val chunk = ByteArray(16 * 1024)
                    var totalBytes = 0L
                    while (true) {
                        val read = input.read(chunk)
                        if (read < 0) break
                        totalBytes += read
                        if (totalBytes > maxBytes) {
                            throw IllegalArgumentException("This file is too large to save ($totalBytes+ bytes). Limit is $maxBytes bytes.")
                        }
                        output.write(chunk, 0, read)
                        onProgress(totalBytes, contentLength)
                    }
                    output.flush()
                    Result.success(totalBytes)
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extensionMimeType(extension: String): String = when (extension) {
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "svg" -> "image/svg+xml"
        "json" -> "application/json"
        "xml" -> "application/xml"
        "pdf" -> "application/pdf"
        "txt", "log", "md", "sh", "py", "kt", "java", "yaml", "yml", "toml", "csv", "conf", "ini", "cfg", "service", "html", "css", "js", "ts", "sql" -> "text/plain"
        else -> "application/octet-stream"
    }

    private companion object {
        const val MAX_PREVIEW_BYTES = 8 * 1024 * 1024L
        const val MAX_DOWNLOAD_BYTES = 256L * 1024L * 1024L
        val TEXT_MIME_TYPES = setOf("application/json", "application/xml", "image/svg+xml")
    }

    private class ProgressRequestBody(
        private val bytes: ByteArray,
        private val mediaType: MediaType?,
        private val onProgress: (Long, Long) -> Unit,
    ) : RequestBody() {
        override fun contentType(): MediaType? = mediaType
        override fun contentLength(): Long = bytes.size.toLong()
        override fun writeTo(sink: BufferedSink) {
            var offset = 0
            val chunkSize = 8 * 1024
            while (offset < bytes.size) {
                val count = minOf(chunkSize, bytes.size - offset)
                sink.write(bytes, offset, count)
                offset += count
                onProgress(offset.toLong(), bytes.size.toLong())
            }
        }
    }

    suspend fun deleteFile(baseUrl: String, filePath: String, asRoot: Boolean = false): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val encodedPath = URLEncoder.encode(filePath, "UTF-8")
        val request = Request.Builder()
            .url("$cleanUrl/api/file?path=$encodedPath&as_root=$asRoot")
            .delete()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    return@withContext Result.failure(Exception("Delete Error ${response.code}: $errBody"))
                }
                val resultMsg = response.body?.string() ?: "File deleted successfully"
                Result.success(resultMsg)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun streamChat(
        baseUrl: String,
        model: String,
        systemPrompt: String,
        history: List<ChatMessage>,
        mode: ConnectionMode
    ): Flow<StreamChunk> = flow {
        val cleanUrl = baseUrl.trim().removeSuffix("/")
        val messagesJsonArray = JSONArray()

        if (systemPrompt.isNotBlank()) {
            val systemObj = JSONObject().apply {
                put("role", "system")
                put("content", systemPrompt)
            }
            messagesJsonArray.put(systemObj)
        }

        for (msg in history) {
            val msgObj = JSONObject().apply {
                put("role", msg.role)
                put("content", msg.content)
            }
            messagesJsonArray.put(msgObj)
        }

        val requestPayload = JSONObject().apply {
            put("model", model)
            put("messages", messagesJsonArray)
            put("stream", true)
            if (mode == ConnectionMode.AGENT) {
                put("mode", "agent")
            }
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = requestPayload.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url("$cleanUrl/api/chat")
            .post(requestBody)
            .build()

        val call = client.newCall(request)

        try {
            val response = call.execute()
            if (!response.isSuccessful) {
                val errBody = response.body?.string() ?: ""
                emit(StreamChunk(content = "\n[Error ${response.code}: $errBody]", isDone = true))
                response.close()
                return@flow
            }

            val body = response.body
            if (body == null) {
                emit(StreamChunk(content = "\n[Error: Empty response body]", isDone = true))
                return@flow
            }

            val inputStream = body.byteStream()
            val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))

            var line: String? = reader.readLine()
            while (line != null) {
                if (line.isNotBlank()) {
                    val json = runCatching { JSONObject(line) }.getOrNull()
                    if (json == null) {
                        emit(StreamChunk(content = line))
                    } else {
                        val message = json.optJSONObject("message")
                        val content = when {
                            message?.has("content") == true -> message.optString("content", "")
                            json.has("response") -> json.optString("response", "")
                            else -> ""
                        }
                        val thinking = message?.optString("thinking", "").orEmpty()
                        val toolCalls = message?.optJSONArray("tool_calls")
                        val actions = buildList {
                            if (toolCalls != null) for (index in 0 until toolCalls.length()) {
                                val toolCall = toolCalls.optJSONObject(index) ?: continue
                                val function = toolCall.optJSONObject("function")
                                val name = function?.optString("name").orEmpty()
                                if (name.isNotBlank()) add("Tool: $name")
                            }
                        }
                        val done = json.optBoolean("done", false)
                        if (content.isNotEmpty() || thinking.isNotEmpty() || actions.isNotEmpty() || done) {
                            emit(
                                StreamChunk(
                                    content = content,
                                    thinking = thinking,
                                    actionSummary = actions.joinToString("\n"),
                                    isDone = done
                                )
                            )
                        }
                        if (done) break
                    }
                }
                line = reader.readLine()
            }
            reader.close()
            body.close()
        } catch (e: Exception) {
            emit(StreamChunk(content = "\n[Connection Error] ${e.localizedMessage ?: e.javaClass.simpleName}", isDone = true))
        } finally {
            call.cancel()
        }
    }.flowOn(Dispatchers.IO)
}
