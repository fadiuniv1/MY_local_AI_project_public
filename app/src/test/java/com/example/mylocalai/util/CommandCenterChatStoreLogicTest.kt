package com.example.mylocalai.util

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandCenterChatStoreLogicTest {
    @Test
    fun hasInFlight_detectsPendingWatchQueue() {
        assertFalse(CommandCenterChatStoreLogic.hasInFlight(null, null, null))
        assertFalse(CommandCenterChatStoreLogic.hasInFlight(JSONObject(), JSONObject(), JSONArray()))
        assertTrue(CommandCenterChatStoreLogic.hasInFlight(JSONObject().put("request_id", "r1"), null, null))
        assertTrue(CommandCenterChatStoreLogic.hasInFlight(null, JSONObject().put("request_id", "r1"), null))
        assertTrue(CommandCenterChatStoreLogic.hasInFlight(null, null, JSONArray().put(JSONObject().put("text", "hi"))))
    }

    @Test
    fun tombstoneDeletionRule_allowsMissingTimestampOrNewerDelete() {
        assertTrue(CommandCenterChatStoreLogic.shouldDeleteLocalForTombstone(0L, 100L))
        assertTrue(CommandCenterChatStoreLogic.shouldDeleteLocalForTombstone(200L, 100L))
        assertTrue(CommandCenterChatStoreLogic.shouldDeleteLocalForTombstone(100L, 100L))
        assertFalse(CommandCenterChatStoreLogic.shouldDeleteLocalForTombstone(50L, 100L))
    }

    @Test
    fun shouldSkipRemoteDeleted_checksMap() {
        val deleted = JSONObject().put("chat-1", 123L)
        assertTrue(CommandCenterChatStoreLogic.shouldSkipRemoteDeleted(deleted, "chat-1"))
        assertFalse(CommandCenterChatStoreLogic.shouldSkipRemoteDeleted(deleted, "chat-2"))
        assertFalse(CommandCenterChatStoreLogic.shouldSkipRemoteDeleted(null, "chat-1"))
    }

    @Test
    fun buildPushChatObject_preservesExistingInFlightFields() {
        val existing = JSONObject()
            .put("pending", JSONObject().put("request_id", "req-1").put("started", 10L))
            .put("watch", JSONObject().put("request_id", "req-2"))
            .put("queue", JSONArray().put(JSONObject().put("text", "queued")))
        val messages = JSONArray().put(JSONObject().put("r", "u").put("t", "hi"))

        val out = CommandCenterChatStoreLogic.buildPushChatObject(
            sessionId = "s1",
            title = "Title",
            model = "qwen3.5:4b",
            messages = messages,
            existing = existing,
            updated = 999L,
        )

        assertEquals("s1", out.getString("id"))
        assertEquals("s1", out.getString("sessionId"))
        assertEquals("agent", out.getString("mode"))
        assertEquals("android", out.getString("source"))
        assertEquals("req-1", out.getJSONObject("pending").getString("request_id"))
        assertEquals("req-2", out.getJSONObject("watch").getString("request_id"))
        assertEquals(1, out.getJSONArray("queue").length())
        assertEquals(1, out.getJSONArray("messages").length())
        assertEquals(999L, out.getLong("updated"))
    }

    @Test
    fun thinkingRoundTripsThroughCommandCenterStoreMessage() {
        val msg = JSONObject().put("r", "a").put("t", "The answer")
        CommandCenterChatStoreLogic.putThinking(msg, "  step 1 then step 2  ")
        assertEquals("step 1 then step 2", msg.getString("th"))
        assertEquals("step 1 then step 2", CommandCenterChatStoreLogic.getThinking(msg))

        val noThinking = JSONObject().put("r", "a").put("t", "answer")
        CommandCenterChatStoreLogic.putThinking(noThinking, "   ")
        assertFalse(noThinking.has("th"))
        assertEquals("", CommandCenterChatStoreLogic.getThinking(noThinking))
    }

    @Test
    fun buildPushChatObject_keepsNullWhenNoInFlightFields() {
        val existing = JSONObject().put("title", "old")
        val out = CommandCenterChatStoreLogic.buildPushChatObject(
            sessionId = "s2",
            title = "T",
            model = "m",
            messages = JSONArray(),
            existing = existing,
            updated = 1L,
        )
        assertTrue(out.isNull("pending"))
        assertTrue(out.isNull("watch"))
        assertTrue(out.isNull("queue"))
    }
}
