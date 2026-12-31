package com.example.mylocalai.util

import org.json.JSONArray
import org.json.JSONObject

object CommandCenterChatStoreLogic {
    fun hasInFlight(pending: JSONObject?, watch: JSONObject?, queue: JSONArray?): Boolean {
        return (pending != null && pending.length() > 0) ||
            (watch != null && watch.length() > 0) ||
            (queue != null && queue.length() > 0)
    }

    fun shouldDeleteLocalForTombstone(tombstoneTs: Long, localLastUpdated: Long): Boolean {
        return tombstoneTs == 0L || tombstoneTs >= localLastUpdated
    }

    fun shouldSkipRemoteDeleted(deleted: JSONObject?, sessionId: String): Boolean {
        return deleted != null && deleted.has(sessionId)
    }

    /** Command Center stores reasoning in the `th` field on assistant messages. */
    fun putThinking(message: JSONObject, thinking: String) {
        val clean = thinking.trim()
        if (clean.isNotBlank()) message.put("th", clean)
    }

    fun getThinking(message: JSONObject): String = message.optString("th", "").trim()

    fun buildPushChatObject(
        sessionId: String,
        title: String,
        model: String,
        messages: JSONArray,
        existing: JSONObject,
        updated: Long,
    ): JSONObject {
        return JSONObject().apply {
            put("id", sessionId)
            put("sessionId", sessionId)
            put("title", title)
            put("model", model)
            put("mode", "agent")
            put("messages", messages)
            // Preserve existing pending/watch/queue from command center if present (do not overwrite active jobs).
            put("pending", existing.opt("pending"))
            put("watch", existing.opt("watch"))
            put("queue", existing.opt("queue"))
            put("updated", updated)
            put("source", "android")
        }
    }
}
