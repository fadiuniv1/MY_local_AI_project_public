package com.example.mylocalai

import com.example.mylocalai.util.TemplateTokens
import org.junit.Assert.assertEquals
import org.junit.Test

class TemplateTokensTest {

    @Test
    fun removesChatTemplateControlTokens() {
        assertEquals("Hello there.", TemplateTokens.strip("Hello there.<|im_end|>"))
        assertEquals("A B", TemplateTokens.strip("<|im_start|>A B<|endoftext|>"))
        assertEquals("done", TemplateTokens.strip("done<|eot_id|><|end_of_turn|>"))
    }

    @Test
    fun keepsOrdinaryTextUnchanged() {
        assertEquals("Use a < b and c > d.", TemplateTokens.strip("Use a < b and c > d."))
        assertEquals("", TemplateTokens.strip(""))
    }
}
