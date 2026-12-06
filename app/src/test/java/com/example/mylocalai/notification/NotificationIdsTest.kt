package com.example.mylocalai.notification

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class NotificationIdsTest {

    @Test
    fun sameRequest_producesStableIdRegardlessOfTime() {
        assertEquals(
            NotificationIds.reply("req-123", 1_000L),
            NotificationIds.reply("req-123", 9_999_999L),
        )
    }

    @Test
    fun differentRequests_produceDifferentIds() {
        assertNotEquals(
            NotificationIds.reply("req-123", 1_000L),
            NotificationIds.reply("req-456", 1_000L),
        )
    }

    @Test
    fun missingRequest_fallsBackToTimeBasedId() {
        assertEquals(1_234, NotificationIds.reply(null, 1_234L))
        assertEquals(1_234, NotificationIds.reply("   ", 1_234L))
    }
}
