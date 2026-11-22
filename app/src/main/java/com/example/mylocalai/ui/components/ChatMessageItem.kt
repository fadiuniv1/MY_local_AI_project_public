package com.example.mylocalai.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylocalai.model.ChatMessage
import com.example.mylocalai.model.ToolResultDto
import com.example.mylocalai.ui.theme.AssistantBubbleColor
import com.example.mylocalai.ui.theme.UserBubbleColor

@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onCopyCode: (String) -> Unit,
    onRunCode: (String) -> Unit = {},
    onResendPrompt: (String) -> Unit = {},
    terminalTheme: String = "Dracula",
    onToggleThinking: (String) -> Unit,
    onToggleAction: (String) -> Unit,
    onFileClick: (String) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onDiagnoseClick: (String) -> Unit = {},
    onCopyClick: (String) -> Unit = {},
    onRegenerateClick: () -> Unit = {},
    onEditClick: (String) -> Unit = {},
    onOpenTask: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    // Only real job/HTTP failures set this flag — ordinary prose containing "error"
    // must not turn into a retry/diagnose prompt.
    val hasError = message.isJobFailure

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 12.dp),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            shape = if (isUser) {
                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
            } else {
                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
            },
            color = if (isUser) UserBubbleColor else AssistantBubbleColor,
            tonalElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 340.dp)
                .pointerInput(isUser, message.content) {
                    if (isUser) detectTapGestures(onDoubleTap = { onResendPrompt(message.content) })
                }
        ) {
            Column(modifier = Modifier.padding(12.dp)) {

                // 1. Dedicated Agent Terminal & Execution Logs View (Above text reply)
                if (!isUser && message.actionSummary.isNotBlank()) {
                    AgentTerminalBlock(
                        actionSummaryText = message.actionSummary,
                        isExpanded = message.isActionExpanded,
                        onToggle = { onToggleAction(message.id) },
                        onCopyLogs = onCopyCode,
                        onFileClick = onFileClick
                    )
                }

                // 2. Collapsible Thinking Block (if present)
                if (!isUser && message.thinking.isNotBlank()) {
                    ThinkingBlock(
                        thinkingText = message.thinking,
                        isExpanded = message.isThinkingExpanded,
                        onToggle = { onToggleThinking(message.id) }
                    )
                }

                // 3. Main Message Content
                if (isUser) {
                    SelectionContainer {
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                    TextButton(
                        onClick = { onEditClick(message.content) },
                        modifier = Modifier.padding(top = 2.dp)
                    ) { Text("Edit", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f)) }
                } else {
                    if (message.content.isNotBlank()) {
                        MarkdownCodeMessageView(
                            rawText = message.content,
                            onCopyCode = onCopyCode,
                            onRunCode = onRunCode,
                            terminalTheme = terminalTheme
                        )

                        if (message.isStreaming && message.jobStatus != null) {
                            Text(
                                text = buildString {
                                    append(if (message.jobStatus.equals("queued", true)) "Waiting…" else "Working…")
                                    message.elapsedSeconds?.let { append(" · ").append(it).append("s") }
                                    message.latestEvent?.takeIf(String::isNotBlank)?.let { append("\n").append(it) }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF89DCEB),
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }

                        if (!message.isStreaming && !hasError) {
                            Spacer(modifier = Modifier.size(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(onClick = { onCopyClick(message.content) }, label = { Text("⧉ Copy") })
                                AssistChip(onClick = onRegenerateClick, label = { Text("↻ Regenerate") })
                            }
                        }

                        // 4. Retry Chip on Error
                        if (hasError && !message.isStreaming) {
                            val isTimeout = message.content.contains("[Request Timed Out]", ignoreCase = true)
                            Spacer(modifier = Modifier.size(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = onRetryClick,
                                    label = {
                                        Text(
                                            text = if (isTimeout) "⚠️ Restore Prompt (Caution)" else "🔄 Edit & Retry",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        labelColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    border = null
                                )
                                val isNetworkFailure = message.content.contains("[Connection Error]", ignoreCase = true) ||
                                    message.content.contains("Could not reach the workstation", ignoreCase = true) ||
                                    message.content.contains("timed out", ignoreCase = true)
                                if (!isNetworkFailure && !isTimeout) {
                                    AssistChip(
                                        onClick = { onDiagnoseClick(message.id) },
                                        label = { Text("🩺 Ask AI to Diagnose") },
                                        border = null
                                    )
                                }
                            }
                        }
                    } else if (message.isStreaming && message.thinking.isBlank() && message.actionSummary.isBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF39C5BB)
                            )
                            Text(
                                text = "Agent is executing tools on PC...",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = Color(0xFF89DCEB)
                            )
                        }
                    } else if (message.content.isBlank() && !message.isStreaming) {
                        Column {
                            Text(
                                "This response was interrupted before it was saved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AssistChip(onClick = onRetryClick, label = { Text("Restore last prompt") })
                        }
                    }
                }

                if (!isUser && message.delegatedTaskId != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTask(message.delegatedTaskId.orEmpty()) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("⚙ Working on PC", style = MaterialTheme.typography.labelMedium)
                            Text(
                                message.delegatedSummary ?: message.delegatedTaskId.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("View details", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.size(6.dp))
                }

                if (!isUser && message.toolResults.isNotEmpty()) {
                    message.toolResults.forEachIndexed { index, result ->
                        ToolResultCard(result = result, key = "${message.id}-$index", onFileClick = onFileClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolResultCard(result: ToolResultDto, key: String, onFileClick: (String) -> Unit) {
    var expanded by remember(key) { mutableStateOf(false) }
    val resultText = buildString {
        result.output?.takeIf(String::isNotBlank)?.let { append(it) }
        result.stdout?.takeIf(String::isNotBlank)?.let { if (isNotEmpty()) append('\n'); append("stdout:\n").append(it) }
        result.stderr?.takeIf(String::isNotBlank)?.let { if (isNotEmpty()) append('\n'); append("stderr:\n").append(it) }
        result.error?.takeIf(String::isNotBlank)?.let { if (isNotEmpty()) append('\n'); append("Error: ").append(it) }
        result.data?.takeIf { !it.isJsonNull }?.let { if (isNotEmpty()) append('\n'); append(it.toString()) }
    }.ifBlank { "No output" }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("🔧 ${result.tool}", fontWeight = FontWeight.Bold)
                val status = when {
                    result.timed_out == true -> "Timed out"
                    result.exit_code != null -> "exit ${result.exit_code}"
                    else -> if (expanded) "Hide" else "Details"
                }
                Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (expanded) {
                result.arguments?.takeIf { it.size() > 0 }?.let {
                    Text("Arguments: ${it}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp))
                }
                result.exit_code?.let { Text("Exit code: $it", color = if (it == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium) }
                if (result.timed_out == true) Text("Command timed out", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                SelectionContainer {
                    Text(
                        resultText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                val fileTarget = remember(result.data, result.download_url) {
                    val obj = result.data?.takeIf { it.isJsonObject }?.asJsonObject
                    result.download_url
                        ?: obj?.get("path")?.takeIf { it.isJsonPrimitive }?.asString
                        ?: obj?.get("saved_path")?.takeIf { it.isJsonPrimitive }?.asString
                        ?: obj?.get("file_path")?.takeIf { it.isJsonPrimitive }?.asString
                        ?: obj?.get("download_url")?.takeIf { it.isJsonPrimitive }?.asString
                }
                fileTarget?.let { target ->
                    val path = if (target.startsWith("http", true) || target.contains("path=")) runCatching {
                        android.net.Uri.parse(target).getQueryParameter("path")
                    }.getOrNull().orEmpty() else target
                    if (path.isNotBlank()) AssistChip(onClick = { onFileClick(path) }, label = { Text("Open file") })
                }
            }
        }
    }
}

@Composable
fun AgentTerminalBlock(
    actionSummaryText: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onCopyLogs: (String) -> Unit,
    onFileClick: (String) -> Unit = {}
) {
    val scrollState = rememberScrollState()

    // Simple file path regex extraction for previewing files mentioned in tool execution logs
    val detectedFilesList: List<String> = remember(actionSummaryText) {
        val regex = Regex("([a-zA-Z0-9_-]+\\.(py|json|txt|kt|java|sh|md|cpp|h|html|css|js|ts|csv))")
        regex.findAll(actionSummaryText).map { it.value }.distinct().toList()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0D1117))
            .padding(8.dp)
    ) {
        // Dark Mode Terminal Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = "Agent Terminal",
                    tint = Color(0xFF7EE787),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$ ubuntu-agent ~",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF7EE787)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onCopyLogs(actionSummaryText) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Terminal Logs",
                        tint = Color(0xFF8B949E),
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse Terminal" else "Expand Terminal",
                    tint = Color(0xFF8B949E),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(top = 8.dp)
                ) {
                    SelectionContainer {
                        Text(
                            text = actionSummaryText.trim(),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = Color(0xFFA6E3A1)
                        )
                    }
                }

                // Clickable file chips for detected output files
                if (detectedFilesList.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        for (file in detectedFilesList) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF21262D),
                                modifier = Modifier.clickable { onFileClick(file) }
                            ) {
                                Text(
                                    text = "📄 $file",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = Color(0xFF58A6FF),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThinkingBlock(
    thinkingText: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF14141F))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "Thinking Process",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Thinking Process",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            SelectionContainer {
                Text(
                    text = thinkingText.trim(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = Color(0xFFA6ADC8),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
