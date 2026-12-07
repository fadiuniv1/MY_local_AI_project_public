package com.example.mylocalai.util

import com.example.mylocalai.model.AsyncChatJobStatus

/**
 * Builds the text a finished chat job should show in the transcript and in a
 * background notification. Kept pure so the worker and tests agree on the
 * exact terminal wording (and so failures surface the server's detail).
 */
object ChatJobTerminalResult {
    private val FAILURE_STATUSES = setOf("failed", "cancelled", "interrupted")

    fun isFailure(status: String?): Boolean = status?.lowercase() in FAILURE_STATUSES

    fun content(job: AsyncChatJobStatus): String {
        val status = job.status.lowercase()
        val response = job.response
        val answer = response?.message?.content?.takeIf(String::isNotBlank)
            ?: response?.assistant_text?.takeIf(String::isNotBlank)
        if (status !in FAILURE_STATUSES) {
            return AgentAnswerSanitizer.sanitize(answer.orEmpty()).ifBlank { "Job ${job.status}" }
        }
        val detail = job.error?.takeIf(String::isNotBlank)
            ?: response?.error?.takeIf(String::isNotBlank)
            ?: answer
            ?: "The request ended with status '${job.status}'."
        val subject = if (job.job_kind == "pure_chat") "chat request" else "agent job"
        val label = when (status) {
            "failed" -> "The $subject failed"
            "cancelled" -> "The $subject was cancelled"
            else -> "The $subject was interrupted"
        }
        return "[Error] $label: $detail"
    }
}
