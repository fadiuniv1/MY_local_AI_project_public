package com.example.mylocalai

import com.example.mylocalai.model.AgentEngine
import com.example.mylocalai.model.AgentsResponse
import com.example.mylocalai.model.ChatRequest
import com.example.mylocalai.model.PendingAgentChatRequest
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentEngineBackendTest {
    private val gson = Gson()

    @Test
    fun hermesEngineSerializesBackendAndBridgeOmitsIt() {
        val hermes = ChatRequest(session_id = "s", prompt = "p", backend = AgentEngine.HERMES.backend)
        val bridge = ChatRequest(session_id = "s", prompt = "p", backend = AgentEngine.BRIDGE.backend)
        assertTrue(gson.toJson(hermes).contains("\"backend\":\"hermes\""))
        assertFalse(gson.toJson(bridge).contains("backend"))
    }

    @Test
    fun engineSelectionRoundTripsAndDefaultsToHermes() {
        assertEquals(AgentEngine.HERMES, AgentEngine.fromName(AgentEngine.HERMES.name))
        assertEquals(AgentEngine.BRIDGE, AgentEngine.fromName(AgentEngine.BRIDGE.name))
        assertEquals(AgentEngine.HERMES, AgentEngine.fromName(null))
        assertEquals(AgentEngine.HERMES, AgentEngine.fromName("nonsense"))
        assertNull(AgentEngine.BRIDGE.backend)
        assertEquals("hermes", AgentEngine.HERMES.backend)
    }

    @Test
    fun agentsResponseParsesBridgePayload() {
        val parsed = gson.fromJson(
            """{"agents":[{"id":"hermes","name":"Hermes Agent","model":"gemma4-agent","available":true,"backend":"hermes","status":"ok"}]}""",
            AgentsResponse::class.java,
        )
        assertEquals(1, parsed.agents.size)
        assertEquals("hermes", parsed.agents[0].id)
        assertEquals("gemma4-agent", parsed.agents[0].model)
        assertTrue(parsed.agents[0].available)
    }

    @Test
    fun missingAgentsFieldParsesAsEmpty() {
        val parsed = gson.fromJson("{}", AgentsResponse::class.java)
        assertTrue(parsed.agents.isEmpty())
    }

    @Test
    fun pendingAgentChatRequestRoundTripsBackend() {
        val pending = PendingAgentChatRequest(
            idempotencyKey = "key-1",
            baseUrl = "http://bridge",
            request = ChatRequest(session_id = "s", prompt = "p", backend = "hermes"),
            userMessageId = "u1",
            requestFingerprint = "fp",
        )
        val restored = gson.fromJson(gson.toJson(pending), PendingAgentChatRequest::class.java)
        assertEquals("hermes", restored.request.backend)
        assertEquals("key-1", restored.idempotencyKey)
        assertEquals("u1", restored.userMessageId)
    }
}
