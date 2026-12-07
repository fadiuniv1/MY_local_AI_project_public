package com.example.mylocalai

import com.example.mylocalai.util.DurableCreateAction
import com.example.mylocalai.util.DurableCreatePolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DurableCreatePolicyTest {

    @Test
    fun missingRouteFallsBackToLegacy() {
        assertEquals(DurableCreateAction.FALLBACK_TO_LEGACY, DurableCreatePolicy.forHttpStatus(404))
        assertEquals(DurableCreateAction.FALLBACK_TO_LEGACY, DurableCreatePolicy.forHttpStatus(405))
        assertEquals(DurableCreateAction.FALLBACK_TO_LEGACY, DurableCreatePolicy.forHttpStatus(501))
    }

    @Test
    fun transientServerFailuresRetryWithTheSameKey() {
        listOf(408, 425, 500, 502, 503, 504).forEach { code ->
            assertEquals(
                "HTTP $code must retry the same idempotency key",
                DurableCreateAction.RETRY_SAME_KEY,
                DurableCreatePolicy.forHttpStatus(code),
            )
        }
        assertEquals(DurableCreateAction.RETRY_SAME_KEY, DurableCreatePolicy.forTransportFailure())
    }

    @Test
    fun rejectedRequestsDoNotStartAnotherRun() {
        listOf(400, 401, 403, 409, 422, 429).forEach { code ->
            assertEquals(
                "HTTP $code must fail without a fallback",
                DurableCreateAction.FAIL,
                DurableCreatePolicy.forHttpStatus(code),
            )
        }
    }

    @Test
    fun ambiguousFailuresMayHaveCreatedTheJob() {
        assertTrue(DurableCreatePolicy.mayHaveCreatedJob(null))
        assertTrue(DurableCreatePolicy.mayHaveCreatedJob(408))
        assertTrue(DurableCreatePolicy.mayHaveCreatedJob(500))
        assertTrue(DurableCreatePolicy.mayHaveCreatedJob(504))
        assertFalse(DurableCreatePolicy.mayHaveCreatedJob(400))
        assertFalse(DurableCreatePolicy.mayHaveCreatedJob(409))
        assertFalse(DurableCreatePolicy.mayHaveCreatedJob(429))
    }

    @Test
    fun durableRoutesAreAttemptedUntilDiscoveryProvesOtherwise() {
        val route = "POST /api/plan/jobs"
        assertTrue(DurableCreatePolicy.shouldAttemptDurable(null, route))
        assertTrue(DurableCreatePolicy.shouldAttemptDurable(setOf(route), route))
        assertFalse(DurableCreatePolicy.shouldAttemptDurable(setOf("POST /api/chat/jobs"), route))
    }
}
