package com.example.mylocalai.ui.components
import com.example.mylocalai.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.mylocalai.ui.theme.AppMono
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.model.SystemStats

@Composable
fun HealthDiagnosticsDialog(
    loading: Boolean,
    result: String?,
    error: String?,
    stats: SystemStats?,
    selectedModel: String,
    agentBaseUrl: String,
    commandCenterUrl: String = "",
    lastCommandCenterSyncAt: Long? = null,
    availableModels: List<String>,
    runningJobCount: Int = 0,
    queuedJobCount: Int = 0,
    lastRequestId: String? = null,
    lastChatDebug: String? = null,
    onPushToCommandCenter: () -> Unit = {},
    onPullFromCommandCenter: () -> Unit = {},
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.health_title)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (loading) CircularProgressIndicator()
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Ubuntu memory", style = MaterialTheme.typography.titleSmall)
                Text(
                    stats?.let { metric ->
                        when {
                            metric.ramUsed != "N/A" && metric.ramTotal != "N/A" -> "${metric.ramUsed} / ${metric.ramTotal}${if (metric.ramPercent != "N/A") " (${metric.ramPercent})" else ""}"
                            metric.ramUsed != "N/A" -> metric.ramUsed
                            else -> "Memory metrics unavailable"
                        }
                    } ?: "Loading memory metrics…",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Ollama settings", style = MaterialTheme.typography.titleSmall)
                Text("Selected model: $selectedModel", style = MaterialTheme.typography.bodyMedium)
                Text("Agent Bridge: $agentBaseUrl", style = MaterialTheme.typography.bodySmall)
                if (commandCenterUrl.isNotBlank()) {
                    val syncLabel = lastCommandCenterSyncAt?.let {
                        val sec = ((System.currentTimeMillis() - it) / 1000L).coerceAtLeast(0L)
                        if (sec < 60) " · synced ${sec}s ago" else " · synced ${sec / 60}m ago"
                    } ?: ""
                    Text("Command Center: $commandCenterUrl$syncLabel", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Installed models (${availableModels.size}): ${availableModels.takeIf { it.isNotEmpty() }?.take(8)?.joinToString() ?: "Not discovered"}${if (availableModels.size > 8) " …" else ""}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text("Chat jobs (server): running=$runningJobCount queued=$queuedJobCount", style = MaterialTheme.typography.bodySmall)
                lastRequestId?.takeIf { it.isNotBlank() }?.let {
                    Text(stringResource(R.string.health_last_request_id), style = MaterialTheme.typography.titleSmall)
                    Text(it, style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppMono))
                }
                lastChatDebug?.takeIf { it.isNotBlank() }?.let {
                    Text("Last chat debug", style = MaterialTheme.typography.titleSmall)
                    Text(it, style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppMono))
                }
                Text("Bridge health", style = MaterialTheme.typography.titleSmall)
                result?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppMono), maxLines = 80, overflow = TextOverflow.Clip)
                }
                if (!loading && result == null && error == null) Text(stringResource(R.string.health_no_response))
            }
        },
        confirmButton = { TextButton(onClick = onRefresh, enabled = !loading) { Text(stringResource(R.string.refresh)) } },
        dismissButton = {
            Column {
                if (commandCenterUrl.isNotBlank()) {
                    TextButton(onClick = onPushToCommandCenter) { Text("Push chat to Command Center") }
                    TextButton(onClick = onPullFromCommandCenter) { Text("Pull chats from Command Center") }
                }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
            }
        },
    )
}
