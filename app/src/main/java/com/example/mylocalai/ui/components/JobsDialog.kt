package com.example.mylocalai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.mylocalai.model.JobDto

@Composable
fun JobsDialog(
    jobs: List<JobDto>,
    loading: Boolean,
    error: String?,
    onCancel: (String) -> Unit,
    retryableCommand: String? = null,
    retrySecondsRemaining: Int? = null,
    retryDelaySeconds: Int = 10,
    onRetryAfterDelay: () -> Unit = {},
    onCancelRetry: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Background jobs") },
        text = {
            Column {
                Text("Jobs are monitored over HTTP. A server restart can interrupt a running job.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (loading && jobs.isEmpty()) CircularProgressIndicator()
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (retryableCommand != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("The server rejected this job because its queue is at capacity.", style = MaterialTheme.typography.bodySmall)
                            Text(retryableCommand, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, maxLines = 2)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = onRetryAfterDelay,
                                    enabled = retrySecondsRemaining == null,
                                    label = { Text(retrySecondsRemaining?.let { "Retrying in ${it}s" } ?: "Retry in ${retryDelaySeconds}s") }
                                )
                                if (retrySecondsRemaining != null) AssistChip(onClick = onCancelRetry, label = { Text("Cancel retry") })
                            }
                        }
                    }
                }
                if (!loading && error == null && jobs.isEmpty()) Text("No recent jobs.")
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(jobs, key = { it.job_id }) { job ->
                        val active = job.status.lowercase() in setOf("queued", "running")
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${job.status.uppercase()} · ${job.job_id}", style = MaterialTheme.typography.labelLarge)
                                Text(job.command, style = MaterialTheme.typography.bodySmall)
                                if (job.exit_code != null) Text("Exit code: ${job.exit_code}", style = MaterialTheme.typography.labelSmall)
                                if (job.stdout.isNotBlank()) Text("stdout:\n${job.stdout.takeLast(2_500)}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                                if (job.stderr.isNotBlank()) Text("stderr:\n${job.stderr.takeLast(2_500)}", fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                job.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                                if (active) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        AssistChip(onClick = { onCancel(job.job_id) }, label = { Text("Cancel job") })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
