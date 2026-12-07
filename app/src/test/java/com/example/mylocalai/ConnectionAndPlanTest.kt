package com.example.mylocalai

import com.example.mylocalai.model.PlanResponse
import com.example.mylocalai.util.ConnectionHealthTracker
import com.example.mylocalai.util.NetworkClassifier
import com.example.mylocalai.util.PlanPromptBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectionAndPlanTest {

    @Test
    fun singleProbeFailureDoesNotFlipConnection() {
        val tracker = ConnectionHealthTracker()
        assertFalse(tracker.record(false))
        assertTrue(tracker.isReachable)
        assertTrue(tracker.record(false))
        assertFalse(tracker.isReachable)
        assertTrue("recovery must be immediate", tracker.record(true))
        assertTrue(tracker.isReachable)
        assertFalse("no state change while online", tracker.record(true))
    }

    @Test
    fun failuresResetAfterSuccess() {
        val tracker = ConnectionHealthTracker()
        assertFalse("first failure is debounced", tracker.record(false))
        assertTrue("second failure flips state", tracker.record(false))
        assertTrue("recovery is immediate", tracker.record(true))
        assertFalse("counter reset after recovery", tracker.record(false))
        assertTrue(tracker.isReachable)
    }

    @Test
    fun vpnTransportIsUsableWithoutInternetValidation() {
        assertTrue(NetworkClassifier.isUsable(true, false, true))
        assertTrue(NetworkClassifier.isUsable(true, true, false))
        assertFalse(NetworkClassifier.isUsable(false, true, false))
    }

    @Test
    fun planPromptIncludesWorkspaceAndBody() {
        val prompt = PlanPromptBuilder.build(
            PlanResponse(plan = "1. Edit index.html\n2. Verify", workspace = "/home/snow/site")
        )
        assertEquals("Follow this plan in /home/snow/site:\n1. Edit index.html\n2. Verify", prompt)
    }

    @Test
    fun planPromptFallsBackToExistingWorkspace() {
        val prompt = PlanPromptBuilder.build(PlanResponse(plan = "Add a footer"))
        assertEquals("Follow this plan in the existing workspace:\nAdd a footer", prompt)
    }

    @Test
    fun shortApprovalSendsThePlanInsteadOfTheWord() {
        val plan = PlanResponse(plan = "1. Edit index.html", workspace = "/home/snow/site")
        assertEquals(
            "Follow this plan in /home/snow/site:\n1. Edit index.html",
            PlanPromptBuilder.approvalRequest("Go!", plan),
        )
        assertEquals(
            "Follow this plan in /home/snow/site:\n1. Edit index.html",
            PlanPromptBuilder.approvalRequest("do it", plan),
        )
    }

    @Test
    fun nonApprovalTextIsNotReplaced() {
        val plan = PlanResponse(plan = "1. Edit index.html")
        assertEquals(null, PlanPromptBuilder.approvalRequest("please explain the plan", plan))
        assertEquals(null, PlanPromptBuilder.approvalRequest("go", null))
    }
}
