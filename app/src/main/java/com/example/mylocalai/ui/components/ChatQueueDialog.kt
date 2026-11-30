package com.example.mylocalai.ui.components

import com.example.mylocalai.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.model.QueuedPromptInfo

@Composable
fun ChatQueueDialog(
    items: List<QueuedPromptInfo>,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onCancel: (String) -> Unit,
    onDismiss: () -> Unit,
    onClearQueue: () -> Unit,
) {
    val context = LocalContext.current
    var confirmClear by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.queue_title, items.size)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (items.isEmpty()) {
                    Text(stringResource(R.string.queue_empty))
                }
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${index + 1}. ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (item.imageCount > 0) {
                                Text(
                                    text = stringResource(R.string.queue_attachments, item.imageCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        TextButton(
                            onClick = { onMoveUp(item.assistantId) },
                            enabled = index > 0,
                            modifier = Modifier.semantics {
                                contentDescription = context.getString(R.string.cd_move_up)
                            },
                        ) { Text("↑") }
                        TextButton(
                            onClick = { onMoveDown(item.assistantId) },
                            enabled = index < items.lastIndex,
                            modifier = Modifier.semantics {
                                contentDescription = context.getString(R.string.cd_move_down)
                            },
                        ) { Text("↓") }
                        TextButton(
                            onClick = { onCancel(item.assistantId) },
                            modifier = Modifier.semantics {
                                contentDescription = context.getString(R.string.cd_cancel_prompt)
                            },
                        ) { Text("✕") }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.queue_info),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { confirmClear = true }) { Text(stringResource(R.string.action_clear)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done)) }
            }
        },
    )
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.clear_queue_title)) },
            text = { Text(stringResource(R.string.clear_queue_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearQueue()
                    onDismiss()
                }) { Text(stringResource(R.string.action_clear)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.dialog_cancel)) }
            },
        )
    }
}
