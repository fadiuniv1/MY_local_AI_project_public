package com.example.mylocalai

import com.example.mylocalai.ui.components.chatDayLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ChatTimestampTest {
    private val zone = ZoneId.systemDefault()

    private fun millisAt(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun todayIsLabelledToday() {
        assertEquals("Today", chatDayLabel(millisAt(LocalDate.now(zone))))
    }

    @Test
    fun yesterdayIsLabelledYesterday() {
        assertEquals("Yesterday", chatDayLabel(millisAt(LocalDate.now(zone).minusDays(1))))
    }

    @Test
    fun olderDayUsesDateLabel() {
        val label = chatDayLabel(millisAt(LocalDate.now(zone).minusDays(10)))
        assertNotEquals("Today", label)
        assertNotEquals("Yesterday", label)
    }
}
