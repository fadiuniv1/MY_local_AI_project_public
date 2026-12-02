package com.example.mylocalai

import com.example.mylocalai.ui.components.SessionDayGroup
import com.example.mylocalai.ui.components.sessionDayGroup
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class SessionGroupingTest {

    private val zone = ZoneId.of("UTC")
    private val now = LocalDateTime.of(2026, 12, 2, 15, 0)
        .atZone(zone)
        .toInstant()
        .toEpochMilli()

    private fun at(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun groupsByLocalCalendarDay() {
        assertEquals(SessionDayGroup.TODAY, sessionDayGroup(now, now, zone))
        assertEquals(
            SessionDayGroup.YESTERDAY,
            sessionDayGroup(at(LocalDate.of(2026, 12, 1)), now, zone),
        )
        assertEquals(
            SessionDayGroup.EARLIER,
            sessionDayGroup(at(LocalDate.of(2026, 11, 24)), now, zone),
        )
    }

    @Test
    fun futureClockSkewStaysInToday() {
        assertEquals(
            SessionDayGroup.TODAY,
            sessionDayGroup(at(LocalDate.of(2026, 12, 3)), now, zone),
        )
    }

    @Test
    fun midnightBoundaryUsesCalendarDaysNotHours() {
        val justAfterMidnight = at(LocalDate.of(2026, 12, 2), hour = 0)
        val lateYesterday = at(LocalDate.of(2026, 12, 1), hour = 23)
        assertEquals(SessionDayGroup.TODAY, sessionDayGroup(justAfterMidnight, now, zone))
        assertEquals(SessionDayGroup.YESTERDAY, sessionDayGroup(lateYesterday, now, zone))
    }
}
