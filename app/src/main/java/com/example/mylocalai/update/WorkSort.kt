package com.example.mylocalai.update

/**
 * Sorting for jobs and tasks so active work surfaces first, then ordered by
 * sequential display id. Pure and testable.
 */
object WorkSort {

    /** Status ranking: things needing attention first, then active, then done. */
    private val STATUS_RANK = mapOf(
        "queued" to 0,
        "running" to 1,
        "paused" to 2,
        "interrupted" to 3,
        "failed" to 4,
        "cancelled" to 5,
        "timed_out" to 5,
        "completed" to 6,
        "unknown" to 7,
    )

    /** Numeric part of a display id like "J-000123" / "T-000045"; non-numeric sorts last. */
    fun seqNumber(displayId: String?): Long {
        if (displayId.isNullOrBlank()) return Long.MAX_VALUE
        val digits = displayId.takeLastWhile { it.isDigit() }
        return digits.toLongOrNull() ?: Long.MAX_VALUE
    }

    fun statusRank(status: String?): Int = STATUS_RANK[status?.lowercase().orEmpty()] ?: 7

    fun <T> sortJobs(
        items: List<T>,
        statusOf: (T) -> String?,
        displayIdOf: (T) -> String?,
        activeFirst: Boolean = true,
    ): List<T> {
        val comparator = compareBy<T>({ if (activeFirst) statusRank(statusOf(it)) else 0 }, { seqNumber(displayIdOf(it)) })
        return items.sortedWith(comparator)
    }

    fun <T> sortTasks(
        items: List<T>,
        statusOf: (T) -> String?,
        displayIdOf: (T) -> String?,
        activeFirst: Boolean = true,
    ): List<T> = sortJobs(items, statusOf, displayIdOf, activeFirst)
}
