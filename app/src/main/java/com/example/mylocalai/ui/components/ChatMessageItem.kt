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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import com.example.mylocalai.R
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylocalai.model.ChatMessage
import com.example.mylocalai.model.ToolResultDto
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens
import com.example.mylocalai.util.ChatThinking

/** Extract distinct absolute PC file paths from agent prose, for inline preview chips. */
internal fun extractMentionedFilePaths(text: String): List<String> {
    return Regex("(~?/[A-Za-z0-9_./-]+\\.(?:html|yaml|json|csv|java|cpp|log|txt|kt|py|sh|md|css|js|ts|xml|yml|h))(?![A-Za-z0-9])")
        .findAll(text)
        .map { it.value.trimEnd('.', ',', ')', ']', '"', '\'') }
        .distinct()
        .take(8)
        .toList()
}

@Composable
private fun WorkingPill(modelName: String?, elapsedSeconds: Long, queued: Boolean) {
    val modelShort = modelName?.takeIf { it.isNotBlank() }?.removePrefix("hf.co/mradermacher/")?.removeSuffix(":latest")?.take(40)
    val label = listOfNotNull(modelShort, if (elapsedSeconds > 0) "${elapsedSeconds}s" else null)
        .joinToString(" · ")
        .ifBlank { if (queued) "Waiting…" else "Working…" }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = AppTokens.SurfaceOverlay,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = "● $label",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
            color = AppTokens.Info,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatMessageItem(
    message: ChatMessage,
    onCopyCode: (String) -> Unit,
    onRunCode: (String) -> Unit = {},
    onResendPrompt: (String) -> Unit = {},
    terminalTheme: String = "Dracula",
    modelName: String? = null,
    effectiveCtx: Int = 8192,
    thinkOpen: Boolean = false,
    onToggleThinking: (String) -> Unit,
    onToggleAction: (String) -> Unit,
    onFileClick: (String) -> Unit = {},
    onOpenInBrowser: (String) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onRetryStrongClick: (String) -> Unit = {},
    onDeepRetryClick: () -> Unit = {},
    onDeleteClick: (String) -> Unit = {},
    onReviewClick: (String) -> Unit = {},
    onUndoWrite: (String, String) -> Unit = { _, _ -> },
    onDiagnoseClick: (String) -> Unit = {},
    onCopyClick: (String) -> Unit = {},
    onShareMessage: (String) -> Unit = {},
    onRegenerateClick: () -> Unit = {},
    onEditClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    // Only real job/HTTP failures set this flag — ordinary prose containing "error"
    // must not turn into a retry/diagnose prompt.
    val hasError = message.isJobFailure
    var tickNow by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(message.isStreaming) {
        while (message.isStreaming) {
            tickNow = System.currentTimeMillis()
            delay(1000)
        }
    }
    val liveElapsedSeconds = ((tickNow - message.createdAt) / 1000).coerceAtLeast(0)

    // Absolute PC paths mentioned in the final answer become tappable preview chips.
    val mentionedFiles = remember(message.content) { extractMentionedFilePaths(message.content) }
    // Also derive chips from real tool results, so files show even if the answer omits paths.
    val toolFiles = remember(message.toolResults) {
        message.toolResults.mapNotNull { result ->
            val obj = result.data?.takeIf { it.isJsonObject }?.asJsonObject
            obj?.get("path")?.takeIf { it.isJsonPrimitive }?.asString
                ?: obj?.get("saved_path")?.takeIf { it.isJsonPrimitive }?.asString
                ?: result.download_url
        }.filter { it.startsWith("/") }.distinct().take(8)
    }
    val chipFiles = (mentionedFiles + toolFiles).distinct().take(8)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .padding(
                start = if (isUser) 48.dp else 12.dp,
                end = if (isUser) 12.dp else 12.dp,
                top = 6.dp,
                bottom = 6.dp,
            ),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!isUser) {
            AssistantRail(message, Modifier.fillMaxHeight())
            Spacer(Modifier.width(10.dp))
        }
        Surface(
            shape = if (isUser) {
                RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp)
            } else {
                RoundedCornerShape(0.dp)
            },
            color = if (isUser) AppTokens.UserBubble else Color.Transparent,
            tonalElevation = 0.dp,
            border = null,
            modifier = if (isUser) {
                Modifier
                    .widthIn(max = 340.dp)
                    .pointerInput(isUser, message.content) {
                        detectTapGestures(onDoubleTap = { onResendPrompt(message.content) })
                    }
            } else {
                Modifier.weight(1f)
            },
        ) {
            Column(modifier = Modifier.padding(if (isUser) 12.dp else 0.dp)) {
                if (!isUser) {
                    AssistantMeta(message, effectiveCtx)
                    Spacer(Modifier.size(6.dp))
                }

                // 1. Dedicated Agent Terminal & Execution Logs View (Above text reply)
                if (!isUser && message.actionSummary.isNotBlank()) {
                    ChatDebugChips(actionSummaryText = message.actionSummary)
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
                        isExpanded = message.isThinkingExpanded || thinkOpen,
                        isLive = ChatThinking.isLive(message),
                        onToggle = { onToggleThinking(message.id) }
                    )
                }

                // 3. Main Message Content
                if (isUser) {
                    var showFullUserMessage by rememberSaveable("${message.id}-full-user") { mutableStateOf(false) }
                    val fold = remember(message.content) { ChatThinking.shouldFoldUserMessage(message.content) }
                    val displayedUserText = if (fold && !showFullUserMessage) {
                        ChatThinking.userMessagePreview(message.content) + "…"
                    } else {
                        message.content
                    }
                    SelectionContainer {
                        Text(
                            text = displayedUserText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                    if (fold) {
                        Text(
                            text = if (showFullUserMessage) "Show less" else
                                stringResource(R.string.show_full_message, message.content.length),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showFullUserMessage = !showFullUserMessage }
                                .padding(horizontal = 2.dp, vertical = 8.dp),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(
                            onClick = { onCopyClick(message.content) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text(stringResource(R.string.chip_copy), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f)) }
                        TextButton(
                            onClick = { onEditClick(message.content) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text(stringResource(R.string.chip_edit), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f)) }
                        TextButton(
                            onClick = { onDeleteClick(message.id) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text(stringResource(R.string.chip_delete), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.6f)) }
                    }
                } else {
                    if (message.content.isNotBlank()) {
                        MarkdownCodeMessageView(
                            rawText = message.content,
                            onCopyCode = onCopyCode,
                            onRunCode = onRunCode,
                            terminalTheme = terminalTheme
                        )

                        if (!message.isStreaming && !hasError) {
                            Spacer(modifier = Modifier.size(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AssistChip(modifier = Modifier.heightIn(min = 48.dp), onClick = { onCopyClick(message.content) }, label = { Text(stringResource(R.string.chip_copy)) })
                                AssistChip(modifier = Modifier.heightIn(min = 48.dp), onClick = { onShareMessage(message.content) }, label = { Text(stringResource(R.string.chip_share)) })
                                AssistChip(modifier = Modifier.heightIn(min = 48.dp), onClick = { onReviewClick(message.id) }, label = { Text(stringResource(R.string.chip_review)) })
                                AssistChip(modifier = Modifier.heightIn(min = 48.dp), onClick = onRegenerateClick, label = { Text(stringResource(R.string.chip_regenerate)) })
                            }
                        }

                        // 4. Retry Chip on Error
                        if ((hasError || message.content.contains("No PC changes were made", ignoreCase = true)) && !message.isStreaming) {
                            val isTimeout = message.content.contains("[Request Timed Out]", ignoreCase = true)
                            Spacer(modifier = Modifier.size(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AssistChip(
                                    onClick = { onRetryStrongClick(message.id) },
                                    label = { Text(stringResource(R.string.chip_retry_cloud), style = MaterialTheme.typography.labelMedium) },
                                    leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                )
                                AssistChip(
                                    onClick = onDeepRetryClick,
                                    modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 48.dp),
                                    label = { Text("Deep retry", style = MaterialTheme.typography.labelMedium) },
                                    leadingIcon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                )
                                AssistChip(
                                    onClick = onRetryClick,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    label = {
                                        Text(
                                            text = if (isTimeout) "Restore Prompt (Caution)" else "Edit & Retry",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isTimeout) Icons.Default.WarningAmber else Icons.Default.EditNote,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        labelColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    border = null
                                )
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
                                color = AppTokens.Info,
                            )
                            Text(
                                text = stringResource(R.string.working_agent),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = AppTokens.Info,
                            )
                            Spacer(Modifier.width(8.dp))
                            WorkingPill(
                                modelName = modelName ?: message.modelUsed,
                                elapsedSeconds = maxOf(liveElapsedSeconds, message.elapsedSeconds ?: 0L),
                                queued = false,
                            )
                        }
                    } else if (message.content.isBlank() && !message.isStreaming) {
                        Column {
                            Text(
                                "This response was interrupted before it was saved.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AssistChip(onClick = onRetryClick, label = { Text("Restore last prompt") })
                                AssistChip(
                                    onClick = { onRetryStrongClick(message.id) },
                                    label = { Text(stringResource(R.string.chip_retry_cloud)) },
                                    leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                )
                                AssistChip(
                                    onClick = onDeepRetryClick,
                                    modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 48.dp),
                                    label = { Text("Deep retry", style = MaterialTheme.typography.labelMedium) },
                                    leadingIcon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                )
                            }
                        }
                    }
                    // Queued prompts wait their turn; the placeholder shows its position.
                    if (!message.isStreaming && message.queuePosition != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = AppTokens.Warning,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.chip_queued, message.queuePosition),
                                style = MaterialTheme.typography.bodySmall,
                                color = AppTokens.Warning,
                            )
                        }
                    }
                    // Single authoritative job progress — rendered even while the content is empty.
                    if (message.isStreaming && message.jobStatus != null) {
                        WorkingPill(
                            modelName = modelName ?: message.modelUsed,
                            elapsedSeconds = maxOf(liveElapsedSeconds, message.elapsedSeconds ?: 0L),
                            queued = message.jobStatus.equals("queued", true),
                        )
                        Text(
                            text = buildString {
                                append(if (message.jobStatus.equals("queued", true)) stringResource(R.string.waiting_status) else stringResource(R.string.working_status))
                                message.elapsedSeconds?.let { append(" · ").append(it).append("s") }
                                val event = message.latestEvent?.trim()
                                if (!event.isNullOrBlank() && !event.startsWith("Working", ignoreCase = true)) {
                                    append("\n").append(event)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AppTokens.Info,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }

                // File chips for paths in the final answer: tap to preview, icon to copy path.
                if (!isUser && !message.isStreaming && chipFiles.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        for (path in chipFiles) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.clickable { onFileClick(path) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = path.substringAfterLast('/'),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 4.dp)
                                    )
                                    IconButton(
                                        onClick = { onCopyClick(path) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy file path",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    if (path.endsWith(".html", true) || path.endsWith(".htm", true)) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = " Open",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { onOpenInBrowser(path) }
                                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!isUser && message.toolResults.isNotEmpty()) {
                    val toolList = message.toolResults
                    if (toolList.size <= 2) {
                        toolList.forEachIndexed { index, result ->
                            ToolResultCard(
                                result = result,
                                key = "${message.id}-$index",
                                onFileClick = onFileClick,
                                onOpenInBrowser = onOpenInBrowser,
                                onUndoWrite = onUndoWrite,
                            )
                        }
                    } else {
                        var toolsExpanded by rememberSaveable("${message.id}-tools-expanded") { mutableStateOf(false) }
                        val distinctNames = remember(toolList) {
                            toolList.map { it.tool.ifBlank { "tool" } }.distinct().take(3).joinToString(", ")
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AppTokens.SurfaceRaised,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .heightIn(min = 48.dp)
                                .clickable { toolsExpanded = !toolsExpanded }
                                .semantics(mergeDescendants = true) {
                                    role = Role.Button
                                    stateDescription = if (toolsExpanded) "Expanded" else "Collapsed"
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Terminal,
                                    contentDescription = null,
                                    tint = AppTokens.Accent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${toolList.size} tool calls ($distinctNames${if (toolList.map { it.tool }.distinct().size > 3) ", …" else ""})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = AppMono),
                                    color = AppTokens.TextBase,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = if (toolsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (toolsExpanded) "Collapse tools" else "Expand tools",
                                    tint = AppTokens.TextMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        AnimatedVisibility(visible = toolsExpanded) {
                            Column {
                                toolList.forEachIndexed { index, result ->
                                    ToolResultCard(
                                        result = result,
                                        key = "${message.id}-$index",
                                        onFileClick = onFileClick,
                                        onOpenInBrowser = onOpenInBrowser,
                                        onUndoWrite = onUndoWrite,
                                    )
                                }
                            }
                        }
                    }
                }

                MessageTimestamp(message = message, isUser = isUser)
            }
        }
    }
}

/** Subtle per-message time; tap toggles relative ("5m ago") and absolute ("10:42") forms. */
@Composable
private fun MessageTimestamp(message: ChatMessage, isUser: Boolean) {
    if (message.isStreaming) return
    var showRelative by rememberSaveable(message.id) { mutableStateOf(true) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(showRelative) {
        while (showRelative) {
            delay(60_000L)
            now = System.currentTimeMillis()
        }
    }
    Text(
        text = if (showRelative) relativeTimeText(message.createdAt, now) else absoluteTimeText(message.createdAt),
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
        color = if (isUser) Color.White.copy(alpha = 0.65f) else AppTokens.TextFaint,
        modifier = Modifier
            .padding(top = 6.dp)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { showRelative = !showRelative }
            .padding(horizontal = 2.dp, vertical = 2.dp),
    )
}

@Composable
private fun relativeTimeText(epochMillis: Long, now: Long): String {
    val diff = (now - epochMillis).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> stringResource(R.string.time_now)
        diff < 3_600_000L -> stringResource(R.string.time_minutes, (diff / 60_000L).toInt())
        diff < 86_400_000L -> stringResource(R.string.time_hours, (diff / 3_600_000L).toInt())
        else -> stringResource(R.string.time_days, (diff / 86_400_000L).toInt())
    }
}

private fun absoluteTimeText(epochMillis: Long): String {
    val zone = ZoneId.systemDefault()
    val dateTime = Instant.ofEpochMilli(epochMillis).atZone(zone)
    val today = LocalDate.now(zone)
    val clock = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    return when {
        dateTime.toLocalDate() == today -> clock
        dateTime.year == today.year -> dateTime.format(DateTimeFormatter.ofPattern("MMM d")) + ", $clock"
        else -> dateTime.format(DateTimeFormatter.ofPattern("MMM d yyyy")) + ", $clock"
    }
}

/** Day label used by the date separators in the transcript. */
internal fun chatDayLabel(epochMillis: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    return when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> if (date.year == today.year) date.format(DateTimeFormatter.ofPattern("EEEE, MMM d"))
        else date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
    }
}

/** Centered day divider shown when the calendar day changes in the transcript. */
@Composable
fun ChatDateSeparator(epochMillis: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(AppTokens.BorderSubtle))
        Text(
            text = chatDayLabel(epochMillis).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
            color = AppTokens.TextFaint,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        Box(Modifier.weight(1f).height(1.dp).background(AppTokens.BorderSubtle))
    }
}

/** "45s", "12m 5s", "1h 3m" instead of a raw second count. */
private fun formatDuration(seconds: Long): String = when {
    seconds < 60 -> "${seconds}s"
    seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
    else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
}

@Composable
private fun AssistantRail(message: ChatMessage, modifier: Modifier = Modifier) {
    val accent = when {
        message.isJobFailure -> AppTokens.Danger
        message.isStreaming -> AppTokens.Info
        else -> AppTokens.Accent
    }
    Column(
        modifier = modifier.width(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text("◆", color = accent, fontSize = 8.sp)
        }
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(1.dp)
                .weight(1f)
                .background(AppTokens.BorderSubtle),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantMeta(message: ChatMessage, effectiveCtx: Int = 8192) {
    val metaStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono)
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.assistant_label).uppercase(),
            style = metaStyle,
            color = AppTokens.TextFaint,
        )
        if (message.isStreaming) {
            CircularProgressIndicator(
                modifier = Modifier.size(9.dp),
                strokeWidth = 1.2.dp,
                color = AppTokens.Info,
            )
        }
        message.elapsedSeconds?.let { seconds ->
            Text(
                text = "took " + formatDuration(seconds),
                style = metaStyle,
                color = AppTokens.TextFaint,
            )
        }
        message.modelUsed?.takeIf { it.isNotBlank() }?.let { model ->
            Text(
                text = com.example.mylocalai.util.ChatModelSelection.shortName(model),
                style = metaStyle,
                color = AppTokens.TextFaint,
                maxLines = 1,
            )
        }
        if (message.toolResults.isNotEmpty()) {
            Text(
                text = "${message.toolResults.size} ${if (message.toolResults.size == 1) "tool" else "tools"}",
                style = metaStyle,
                color = AppTokens.TextFaint,
            )
        }
        message.tokenCount?.takeIf { it > 0 }?.let { tokens ->
            val ctx = effectiveCtx.takeIf { it > 0 } ?: 8192
            Text(
                text = if (tokens <= ctx) stringResource(R.string.context_used, tokens, ctx)
                else "$tokens tok",
                style = metaStyle,
                color = if (tokens > ctx * 0.85) AppTokens.Warning else AppTokens.TextFaint,
            )
        }
        message.jobStatus?.takeIf { it.isNotBlank() }?.let { status ->
            Text(
                text = status.uppercase(),
                style = metaStyle,
                color = AppTokens.Warning.copy(alpha = 0.9f),
            )
        }
        if (message.queuePosition != null) {
            Text(
                text = "#${message.queuePosition}",
                style = metaStyle,
                color = AppTokens.Warning,
            )
        }
    }
}

@Composable
private fun ToolResultCard(
    result: ToolResultDto,
    key: String,
    onFileClick: (String) -> Unit,
    onOpenInBrowser: (String) -> Unit = {},
    onUndoWrite: (String, String) -> Unit = { _, _ -> },
) {
    var expanded by remember(key) { mutableStateOf(false) }
    var diffExpanded by remember(key) { mutableStateOf(false) }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = AppTokens.AccentSoft, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(result.tool, fontWeight = FontWeight.Bold)
                }
                val status = when {
                    result.timed_out == true -> "Timed out"
                    result.exit_code != null -> "exit ${result.exit_code}"
                    else -> if (expanded) "Hide" else "Details"
                }
                Text(status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            // Inline unified diff for write_file overwrites (collapsible, color-coded).
            result.diff?.takeIf(String::isNotBlank)?.let { diffText ->
                Text(
                    text = if (diffExpanded) "Diff ▴ Hide" else "Diff ▾ Show",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp).clickable { diffExpanded = !diffExpanded }
                )
                if (diffExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                            .padding(6.dp)
                    ) {
                        diffText.lineSequence().forEach { line ->
                            val lineColor = when {
                                line.startsWith("+") && !line.startsWith("+++") -> AppTokens.AccentText
                                line.startsWith("-") && !line.startsWith("---") -> AppTokens.Danger
                                line.startsWith("@@") -> AppTokens.Warning
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = AppMono, fontSize = 11.sp
                                ),
                                color = lineColor
                            )
                        }
                    }
                }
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
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppMono),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                val previousContent = remember(result.data) {
                    (result.data?.takeIf { it.isJsonObject }?.asJsonObject?.get("previous_content")
                            as? com.google.gson.JsonPrimitive)?.asString?.takeIf(String::isNotBlank)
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
                    if (previousContent != null && path.isNotBlank()) {
                        AssistChip(
                            onClick = { onUndoWrite(path, previousContent) },
                            label = { Text("↶ Undo") }
                        )
                    }
                    if (path.isNotBlank()) {
                        AssistChip(onClick = { onFileClick(path) }, label = { Text("Open file") })
                        if (path.endsWith(".html", true) || path.endsWith(".htm", true)) {
                            AssistChip(
                                onClick = { onOpenInBrowser(path) },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open in browser")
                                    }
                                }
                            )
                        }
                    }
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

    // Prefer absolute paths (usable by the file viewer); fall back to bare filenames.
    val detectedFilesList: List<String> = remember(actionSummaryText) {
        val absolute = Regex("(/[A-Za-z0-9_./-]+\\.(?:html|json|java|cpp|txt|kt|py|sh|md|css|js|ts|csv|h))(?![A-Za-z0-9])")
            .findAll(actionSummaryText).map { it.value }.distinct().toList()
        absolute.ifEmpty {
            Regex("([a-zA-Z0-9_-]+\\.(?:html|json|java|cpp|txt|kt|py|sh|md|css|js|ts|csv|h))(?![A-Za-z0-9])")
                .findAll(actionSummaryText).map { it.value }.distinct().toList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(AppTokens.BgDeep)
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
                    tint = AppTokens.AccentText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$ ubuntu-agent ~",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AppMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AppTokens.AccentText
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onCopyLogs(actionSummaryText) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Terminal Logs",
                        tint = AppTokens.TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse Terminal" else "Expand Terminal",
                    tint = AppTokens.TextMuted,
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
                                fontFamily = AppMono,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            ),
                            color = AppTokens.AccentSoft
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
                                color = AppTokens.SurfaceRaised,
                                modifier = Modifier.clickable { onFileClick(file) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        tint = AppTokens.AccentText,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = file.substringAfterLast('/'),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                        color = AppTokens.AccentText,
                                    )
                                }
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
    onToggle: () -> Unit,
    isLive: Boolean = false,
) {
    val clean = remember(thinkingText) { thinkingText.trim() }
    val thinkingCd = stringResource(R.string.cd_thinking)
    val thinkingState = stringResource(
        if (isExpanded) R.string.state_expanded else R.string.state_collapsed,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AppTokens.SurfaceBase)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = thinkingCd
                    stateDescription = thinkingState
                }
                .clickable { onToggle() }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = stringResource(R.string.cd_thinking),
                    tint = AppTokens.Mauve,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = ChatThinking.label(isLive),
                    style = MaterialTheme.typography.labelMedium,
                    color = AppTokens.TextBase,
                    maxLines = 1,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = ChatThinking.meta(clean.length, isLive),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = if (isLive) AppTokens.Info else AppTokens.TextFaint,
                    maxLines = 1,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = AppTokens.TextMuted,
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
                    text = clean,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = AppMono,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = AppTokens.TextMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatDebugChips(actionSummaryText: String) {
    val lines = actionSummaryText.lineSequence().map { it.trim() }
    val model = lines.firstOrNull { it.startsWith("Model used:") }?.removePrefix("Model used:")?.trim()
    val route = lines.firstOrNull { it.startsWith("Route:") }?.removePrefix("Route:")?.trim()
    val grounded = lines.firstOrNull { it.startsWith("Grounded by tool:") }?.removePrefix("Grounded by tool:")?.trim()?.toBooleanStrictOrNull()
    val steps: List<String> = remember(actionSummaryText) {
        actionSummaryText.lines().map { it.trim() }
            .filter { ChatThinking.stepKind(it) != null }
            .takeLast(4)
    }
    if (model == null && route == null && grounded == null && steps.isEmpty()) return
    FlowRow(
        modifier = Modifier.padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        steps.forEach { step ->
            val isVerified = ChatThinking.stepKind(step) == "verified"
            Surface(shape = RoundedCornerShape(999.dp), color = (
                if (isVerified) AppTokens.Success else AppTokens.Warning).copy(alpha = 0.14f)) {
                Text(
                    text = step.take(110),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = if (isVerified) AppTokens.Success else AppTokens.Warning,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (grounded == true) {
            Surface(shape = RoundedCornerShape(999.dp), color = AppTokens.Success.copy(alpha = 0.14f)) {
                Text(stringResource(R.string.verified_by_tool), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono), color = AppTokens.Success)
            }
        }
        val meta = listOfNotNull(route, model).joinToString(" · ").takeIf { it.isNotBlank() }
        meta?.let {
            Surface(shape = RoundedCornerShape(999.dp), color = AppTokens.SurfaceOverlay) {
                Text(it, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono), color = AppTokens.TextMuted)
            }
        }
    }
}
