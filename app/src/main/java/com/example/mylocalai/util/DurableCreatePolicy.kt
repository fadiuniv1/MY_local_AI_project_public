package com.example.mylocalai.util

/** How the app should recover when a durable job create call fails. */
enum class DurableCreateAction {
    /** Re-send with the same Idempotency-Key; the bridge returns the existing job. */
    RETRY_SAME_KEY,

    /** The bridge does not expose the durable route; use the legacy path. */
    FALLBACK_TO_LEGACY,

    /** The request was rejected; show the error and do not start a second run. */
    FAIL,
}

/**
 * Classifies durable-job create failures.
 *
 * A retry is safe because the bridge stores the Idempotency-Key and returns the
 * same job instead of starting a second generation. Falling back to a direct
 * stream after an ambiguous failure is not safe: the original job may already
 * be running on the PC, and two generations would compete for the same model.
 */
object DurableCreatePolicy {
    fun forHttpStatus(code: Int): DurableCreateAction = when (code) {
        404, 405, 501 -> DurableCreateAction.FALLBACK_TO_LEGACY
        408, 425, 500, 502, 503, 504 -> DurableCreateAction.RETRY_SAME_KEY
        else -> DurableCreateAction.FAIL
    }

    /** Timeouts, connection drops and unreadable responses are ambiguous. */
    fun forTransportFailure(): DurableCreateAction = DurableCreateAction.RETRY_SAME_KEY

    /**
     * True when the app should try the durable route. Unknown routes (help
     * discovery still running or failed) are attempted; a definitive 404 then
     * falls back. A known route list without the route skips the wasted call.
     */
    fun shouldAttemptDurable(routes: Set<String>?, route: String): Boolean =
        routes == null || route in routes

    /** True when the failed POST may already have been accepted on the PC. */
    fun mayHaveCreatedJob(code: Int?): Boolean =
        code == null || code == 408 || code >= 500
}
