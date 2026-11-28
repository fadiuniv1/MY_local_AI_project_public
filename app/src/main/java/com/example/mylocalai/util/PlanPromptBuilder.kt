package com.example.mylocalai.util

import com.example.mylocalai.model.PlanResponse

/** Builds the exact prompt sent when a user accepts a server-generated plan. */
object PlanPromptBuilder {
    fun build(plan: PlanResponse): String {
        val workspace = plan.workspace.trim()
        val body = plan.plan.trim()
        val location = if (workspace.isNotBlank()) " in $workspace" else " in the existing workspace"
        return "Follow this plan$location:\n$body"
    }
}
