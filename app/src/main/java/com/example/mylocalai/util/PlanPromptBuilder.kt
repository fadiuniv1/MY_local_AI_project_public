package com.example.mylocalai.util

import com.example.mylocalai.model.PlanResponse

/** Builds the exact prompt sent when a user accepts a server-generated plan. */
object PlanPromptBuilder {
    private val APPROVALS = setOf(
        "go", "go ahead", "go for it", "do it", "proceed", "start", "continue",
        "yes", "ok", "okay", "run it", "approved", "approve",
    )

    fun build(plan: PlanResponse): String {
        val workspace = plan.workspace.trim()
        val body = plan.plan.trim()
        val location = if (workspace.isNotBlank()) " in $workspace" else " in the existing workspace"
        return "Follow this plan$location:\n$body"
    }

    /** A short approval after a plan is ready should execute the plan, not send the word alone. */
    fun approvalRequest(text: String, plan: PlanResponse?): String? {
        if (plan == null) return null
        val normalized = text.trim().lowercase().trimEnd('.', '!', '?', ',')
        return if (normalized in APPROVALS) build(plan) else null
    }
}
