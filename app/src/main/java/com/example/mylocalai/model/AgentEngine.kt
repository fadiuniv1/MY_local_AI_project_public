package com.example.mylocalai.model

/**
 * Agent engine selected for new Agent-mode chats.
 *
 * [backend] is the optional `backend` value sent to the Bridge; null keeps the
 * existing Ollama path so old bridges keep working unchanged.
 */
enum class AgentEngine(val backend: String?) {
    HERMES("hermes"),
    BRIDGE(null);

    companion object {
        fun fromName(name: String?): AgentEngine =
            entries.firstOrNull { it.name == name } ?: HERMES
    }
}
