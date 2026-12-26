package com.example.mylocalai.data.local

import android.content.Context
import com.example.mylocalai.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import com.example.mylocalai.model.ToolResultDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalChatRepository(context: Context) {
    private val dao = ChatDatabase.getInstance(context).chatDao()
    private val gson = Gson()
    private val toolResultsType = object : TypeToken<List<ToolResultDto>>() {}.type

    fun getAllSessionsFlow(): Flow<List<ChatSessionEntity>> = dao.getAllSessionsFlow()
    fun searchSessionsFlow(query: String): Flow<List<ChatSessionSummary>> = dao.searchSessionsFlow(query.trim())
    suspend fun getAllSessions(): List<ChatSessionEntity> = dao.getAllSessions()
    suspend fun getSession(sessionId: String): ChatSessionEntity? = dao.getSession(sessionId)
    suspend fun getMessageById(messageId: String): ChatMessage? = dao.getMessageById(messageId)?.toModel()
    suspend fun getMessageByDelegatedTaskId(taskId: String): ChatMessage? = dao.getMessageByDelegatedTaskId(taskId)?.toModel()
    suspend fun getSessionIdByDelegatedTaskId(taskId: String): String? = dao.getSessionIdByDelegatedTaskId(taskId)

    fun getMessagesFlow(sessionId: String): Flow<List<ChatMessage>> = dao.getMessagesFlow(sessionId).map { rows ->
        rows.map { it.toModel() }
    }

    suspend fun createSession(sessionId: String, title: String = "New chat") {
        dao.insertSession(ChatSessionEntity(sessionId, title, System.currentTimeMillis()))
    }

    suspend fun renameSession(sessionId: String, title: String) {
        val clean = title.trim().ifBlank { "New chat" }
        dao.renameSession(sessionId, clean)
    }

    suspend fun pinSession(sessionId: String, pinned: Boolean) {
        dao.setPinned(sessionId, pinned)
    }

    suspend fun saveMessage(sessionId: String, message: ChatMessage) {
        val createdAt = maxOf(System.currentTimeMillis(), (dao.getLatestMessageTimestamp(sessionId) ?: 0L) + 1L)
        dao.upsertMessage(
            ChatMessageEntity(
                id = message.id.ifBlank { UUID.randomUUID().toString() },
                sessionId = sessionId,
                role = message.role,
                content = message.content,
                thinking = message.thinking,
                actionSummary = message.actionSummary,
                toolResultsJson = gson.toJson(message.toolResults),
                createdAt = createdAt,
                jobStatus = message.jobStatus,
                elapsedSeconds = message.elapsedSeconds,
                modelUsed = message.modelUsed,
                tokenCount = message.tokenCount,
                verifiedByTool = message.verifiedByTool,
                isJobFailure = message.isJobFailure,
                latestEvent = message.latestEvent,
                delegatedTaskId = message.delegatedTaskId,
                delegatedSummary = message.delegatedSummary
            )
        )
        dao.touchSession(sessionId, System.currentTimeMillis())
    }

    suspend fun upsertSessionPreservingTimestamp(sessionId: String, title: String, updatedAt: Long) {
        val existing = dao.getSession(sessionId)
        if (existing == null) {
            dao.insertSession(ChatSessionEntity(sessionId, title.ifBlank { "New chat" }, updatedAt))
        } else if (updatedAt > existing.lastUpdated) {
            dao.updateSessionTitleAndTimestamp(sessionId, title.ifBlank { existing.title }, updatedAt)
        }
    }

    suspend fun mergeRemoteMessagesPreservingTimestamps(sessionId: String, messages: List<ChatMessage>) {
        if (messages.isEmpty()) return
        val existingTimestamps = dao.getMessageTimestampsForSession(sessionId).toHashSet()
        for (msg in messages) {
            val ts = msg.createdAt
            if (ts in existingTimestamps) continue
            existingTimestamps.add(ts)
            dao.insertMessageIgnore(
                ChatMessageEntity(
                    id = msg.id.ifBlank { UUID.randomUUID().toString() },
                    sessionId = sessionId,
                    role = msg.role,
                    content = msg.content,
                    thinking = msg.thinking,
                    actionSummary = msg.actionSummary,
                    toolResultsJson = gson.toJson(msg.toolResults),
                    createdAt = ts,
                    jobStatus = msg.jobStatus,
                    elapsedSeconds = msg.elapsedSeconds,
                    modelUsed = msg.modelUsed,
                    tokenCount = msg.tokenCount,
                    verifiedByTool = msg.verifiedByTool,
                    isJobFailure = msg.isJobFailure,
                    latestEvent = msg.latestEvent,
                    delegatedTaskId = msg.delegatedTaskId,
                    delegatedSummary = msg.delegatedSummary
                )
            )
        }
    }

    suspend fun deleteMessage(messageId: String) = dao.deleteMessage(messageId)

    suspend fun clearMessagesForSession(sessionId: String) {
        dao.clearMessagesForSession(sessionId)
        dao.touchSession(sessionId, System.currentTimeMillis())
    }

    suspend fun clearMessagesForSessions(sessionIds: List<String>) {
        dao.clearMessagesForSessions(sessionIds)
        val now = System.currentTimeMillis()
        sessionIds.forEach { dao.touchSession(it, now) }
    }

    suspend fun deleteSession(sessionId: String) = dao.deleteSession(sessionId)
    suspend fun deleteAllSessions() = dao.deleteAllSessions()

    private fun ChatMessageEntity.toModel(): ChatMessage = ChatMessage(
        id = id,
        role = role,
        content = content,
        thinking = thinking,
        actionSummary = actionSummary,
        toolResults = runCatching { gson.fromJson<List<ToolResultDto>>(toolResultsJson, toolResultsType) }.getOrNull().orEmpty(),
        isStreaming = false,
        jobStatus = jobStatus,
        elapsedSeconds = elapsedSeconds,
        modelUsed = modelUsed,
        tokenCount = tokenCount,
        verifiedByTool = verifiedByTool,
        isJobFailure = isJobFailure,
        latestEvent = latestEvent,
        delegatedTaskId = delegatedTaskId,
        delegatedSummary = delegatedSummary,
        createdAt = createdAt,
    )
}
