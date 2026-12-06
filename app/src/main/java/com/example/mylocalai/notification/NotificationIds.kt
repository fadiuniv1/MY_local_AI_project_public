package com.example.mylocalai.notification

/**
 * Deterministic notification IDs. The in-app job watcher and the WorkManager
 * monitor both post a reply notification for the same completed request; a
 * stable ID makes the second post replace the first instead of duplicating it.
 * Requests without an id (plain synchronous chat) keep the old time-based ID.
 */
object NotificationIds {

    fun reply(requestId: String?, nowMs: Long): Int {
        val id = requestId?.trim().orEmpty()
        return if (id.isNotEmpty()) {
            "chat-reply:$id".hashCode()
        } else {
            (nowMs and 0x7fffffff).toInt()
        }
    }
}
