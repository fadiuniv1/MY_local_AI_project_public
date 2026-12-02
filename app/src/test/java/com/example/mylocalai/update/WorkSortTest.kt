package com.example.mylocalai.update

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkSortTest {

    data class Item(val id: String, val status: String, val displayId: String?)

    @Test fun seqNumberParsesTrailingDigits() {
        assertEquals(123L, WorkSort.seqNumber("J-000123"))
        assertEquals(45L, WorkSort.seqNumber("T-000045"))
        assertEquals(Long.MAX_VALUE, WorkSort.seqNumber(null))
        assertEquals(Long.MAX_VALUE, WorkSort.seqNumber(""))
        assertEquals(Long.MAX_VALUE, WorkSort.seqNumber("no-digits"))
    }

    @Test fun activeFirstThenSequence() {
        val items = listOf(
            Item("a", "completed", "J-000003"),
            Item("b", "running", "J-000002"),
            Item("c", "queued", "J-000001"),
            Item("d", "failed", "J-000004"),
        )
        val sorted = WorkSort.sortJobs(items, { it.status }, { it.displayId })
        // queued(0) running(1) failed(4) completed(6), seq tie-break
        assertEquals(listOf("c", "b", "d", "a"), sorted.map { it.id })
    }

    @Test fun pureSequenceWhenNotActiveFirst() {
        val items = listOf(
            Item("a", "completed", "J-000003"),
            Item("b", "running", "J-000001"),
            Item("c", "queued", "J-000002"),
        )
        val sorted = WorkSort.sortJobs(items, { it.status }, { it.displayId }, activeFirst = false)
        assertEquals(listOf("b", "c", "a"), sorted.map { it.id })
    }
}
