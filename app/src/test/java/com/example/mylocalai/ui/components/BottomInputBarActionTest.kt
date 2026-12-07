package com.example.mylocalai.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class BottomInputBarActionTest {

    @Test
    fun idleKeyboardSendUsesSendClick() {
        var sendCalls = 0
        var stopCalls = 0

        dispatchKeyboardSend(
            isStreaming = false,
            onSendClick = { sendCalls++ },
            onStopClick = { stopCalls++ },
        )

        assertEquals(1, sendCalls)
        assertEquals(0, stopCalls)
    }

    @Test
    fun streamingKeyboardSendUsesStopClick() {
        var sendCalls = 0
        var stopCalls = 0

        dispatchKeyboardSend(
            isStreaming = true,
            onSendClick = { sendCalls++ },
            onStopClick = { stopCalls++ },
        )

        assertEquals(0, sendCalls)
        assertEquals(1, stopCalls)
    }
}
