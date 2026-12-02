package com.example.mylocalai.ui.components

import androidx.annotation.StringRes
import com.example.mylocalai.R
import java.time.Instant
import java.time.ZoneId

/** Date buckets used by the session drawer, newest first. */
enum class SessionDayGroup(@StringRes val labelRes: Int) {
    TODAY(R.string.sessions_today),
    YESTERDAY(R.string.sessions_yesterday),
    EARLIER(R.string.sessions_earlier),
}

/**
 * Bucket a session by its local calendar day. Future timestamps (clock skew)
 * stay in Today rather than disappearing from the list.
 */
fun sessionDayGroup(
    lastUpdated: Long,
    now: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): SessionDayGroup {
    val updatedDate = Instant.ofEpochMilli(lastUpdated).atZone(zoneId).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zoneId).toLocalDate()
    return when {
        !updatedDate.isBefore(today) -> SessionDayGroup.TODAY
        updatedDate == today.minusDays(1) -> SessionDayGroup.YESTERDAY
        else -> SessionDayGroup.EARLIER
    }
}
