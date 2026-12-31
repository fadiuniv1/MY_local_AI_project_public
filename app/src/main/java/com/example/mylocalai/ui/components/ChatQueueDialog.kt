package com.example.mylocalai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.R
import com.example.mylocalai.model.QueuedPromptInfo
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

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

    AppBottomSheet(onDismiss = onDismiss, fillHeight = true) {
        SheetHeader(
            title = stringResource(R.string.queue_title, items.size),
            subtitle = stringResource(R.string.queue_info),
            icon = Icons.AutoMirrored.Filled.List,
            onClose = onDismiss,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            if (items.isEmpty()) {
                Text(
                    text = stringResource(R.string.queue_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTokens.TextFaint,
                )
            }
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${(index + 1).toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AppMono),
                        color = AppTokens.Accent,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = AppTokens.TextBase,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.imageCount > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = null,
                                    tint = AppTokens.AccentSoft,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.queue_attachments, item.imageCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AppTokens.AccentText,
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { onMoveUp(item.assistantId) },
                        enabled = index > 0,
                        modifier = Modifier.size(48.dp).semantics {
                            contentDescription = context.getString(R.string.cd_move_up)
                        },
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, tint = AppTokens.TextBase)
                    }
                    IconButton(
                        onClick = { onMoveDown(item.assistantId) },
                        enabled = index < items.lastIndex,
                        modifier = Modifier.size(48.dp).semantics {
                            contentDescription = context.getString(R.string.cd_move_down)
                        },
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = AppTokens.TextBase)
                    }
                    IconButton(
                        onClick = { onCancel(item.assistantId) },
                        modifier = Modifier.size(48.dp).semantics {
                            contentDescription = context.getString(R.string.cd_cancel_prompt)
                        },
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = AppTokens.Danger)
                    }
                }
            }
        }
        HorizontalDivider(color = AppTokens.BorderSubtle)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = { confirmClear = true }) {
                Text(stringResource(R.string.action_clear), color = AppTokens.Danger, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_done), fontWeight = FontWeight.SemiBold)
            }
        }
    }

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
