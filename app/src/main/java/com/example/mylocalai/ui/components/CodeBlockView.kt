package com.example.mylocalai.ui.components

import com.example.mylocalai.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.util.RichTextParser
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylocalai.ui.theme.AppTokens
import com.example.mylocalai.ui.theme.CodeBlockHeader

private sealed class MessageSegment {
    data class TextSegment(val content: String) : MessageSegment()
    data class CodeSegment(val language: String, val code: String) : MessageSegment()
    data class TableSegment(val content: String) : MessageSegment()
}

@Composable
fun MarkdownCodeMessageView(
    rawText: String,
    onCopyCode: (String) -> Unit,
    onRunCode: (String) -> Unit = {},
    terminalTheme: String = "Dracula",
    modifier: Modifier = Modifier
) {
    val segments = parseMarkdownSegments(rawText)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (segment in segments) {
            when (segment) {
                is MessageSegment.TextSegment -> {
                    if (segment.content.isNotBlank()) {
                        val context = LocalContext.current
                        val baseColor = MaterialTheme.colorScheme.onSurface
                        val rich = remember(segment.content, baseColor) {
                            RichTextParser.parse(segment.content, baseColor = baseColor)
                        }
                        SelectionContainer {
                            ClickableText(
                                text = rich,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = baseColor,
                                    lineHeight = 22.sp,
                                ),
                                onClick = { offset ->
                                    rich.getStringAnnotations(RichTextParser.URL_TAG, offset, offset)
                                        .firstOrNull()?.let { annotation ->
                                            runCatching {
                                                context.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(annotation.item))
                                                )
                                            }
                                        }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                is MessageSegment.CodeSegment -> {
                    CodeBlockCard(
                        language = segment.language,
                        code = segment.code,
                        onCopyCode = onCopyCode,
                        onRunCode = onRunCode,
                        terminalTheme = terminalTheme
                    )
                }
                is MessageSegment.TableSegment -> {
                    TableBlockCard(
                        tableText = segment.content,
                        onCopyTable = onCopyCode
                    )
                }
            }
        }
    }
}

@Composable
fun CodeBlockCard(
    language: String,
    code: String,
    onCopyCode: (String) -> Unit,
    onRunCode: (String) -> Unit = {},
    terminalTheme: String = "Dracula"
) {
    val scrollState = rememberScrollState()
    val terminalBackground = when (terminalTheme) {
        "Catppuccin" -> AppTokens.SurfaceBase
        "Classic Matrix Green" -> AppTokens.BgDeep
        else -> AppTokens.SurfaceOverlay
    }
    val terminalHeader = when (terminalTheme) {
        "Catppuccin" -> AppTokens.SurfaceRaised
        "Classic Matrix Green" -> AppTokens.Accent.copy(alpha = 0.16f)
        else -> AppTokens.Border
    }
    val terminalForeground = when (terminalTheme) {
        "Catppuccin" -> AppTokens.AccentSoft.copy(alpha = 0.85f)
        "Classic Matrix Green" -> AppTokens.AccentSoft
        else -> AppTokens.TextBase
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = terminalBackground)
    ) {
        Column {
            // Header Row with Copy Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(terminalHeader)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.ifBlank { "code" }.lowercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = AppMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = terminalForeground
                )
                IconButton(
                    onClick = { onCopyCode(code) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy to Clipboard",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Monospaced Code Output with Horizontal Scrolling
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(12.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = code.trimEnd(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = AppMono,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        ),
                        color = terminalForeground
                    )
                }
            }
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onCopyCode(code) },
                    label = { Text("Copy Code") },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                AssistChip(
                    onClick = { onRunCode("Run command: ${code.trim()}") },
                    label = { Text(stringResource(R.string.code_run_pc)) },
                    leadingIcon = { Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                )
            }
        }
    }
}

@Composable
fun TableBlockCard(
    tableText: String,
    onCopyTable: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CodeBlockHeader)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = "Markdown Table",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = " table",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = AppMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = { onCopyTable(tableText) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Table",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Monospaced Horizontal Scroll View for Tables
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(12.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = tableText.trim(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = AppMono,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun parseMarkdownSegments(input: String): List<MessageSegment> {
    val segments = mutableListOf<MessageSegment>()
    val codeRegex = Regex("```([a-zA-Z0-9_+#-]*)\\n?([\\s\\S]*?)```")

    var lastIndex = 0
    val matches = codeRegex.findAll(input)

    for (match in matches) {
        val startIndex = match.range.first
        val endIndex = match.range.last + 1

        if (startIndex > lastIndex) {
            val textBefore = input.substring(lastIndex, startIndex)
            parseTextAndTables(textBefore, segments)
        }

        val language = match.groupValues.getOrNull(1)?.trim() ?: ""
        val code = match.groupValues.getOrNull(2) ?: ""
        segments.add(MessageSegment.CodeSegment(language = language, code = code))

        lastIndex = endIndex
    }

    if (lastIndex < input.length) {
        val remainingText = input.substring(lastIndex)
        parseTextAndTables(remainingText, segments)
    }

    if (segments.isEmpty() && input.isNotBlank()) {
        segments.add(MessageSegment.TextSegment(input))
    }

    return segments
}

private fun parseTextAndTables(text: String, segments: MutableList<MessageSegment>) {
    val lines = text.split("\n")
    val currentText = StringBuilder()
    val currentTable = StringBuilder()
    var inTable = false

    for (line in lines) {
        val isTableLine = line.trim().startsWith("|") && line.trim().endsWith("|")
        if (isTableLine) {
            if (!inTable) {
                if (currentText.isNotBlank()) {
                    segments.add(MessageSegment.TextSegment(currentText.toString()))
                    currentText.clear()
                }
                inTable = true
            }
            currentTable.append(line).append("\n")
        } else {
            if (inTable) {
                if (currentTable.isNotBlank()) {
                    segments.add(MessageSegment.TableSegment(currentTable.toString()))
                    currentTable.clear()
                }
                inTable = false
            }
            currentText.append(line).append("\n")
        }
    }

    if (inTable && currentTable.isNotBlank()) {
        segments.add(MessageSegment.TableSegment(currentTable.toString()))
    } else if (currentText.isNotBlank()) {
        segments.add(MessageSegment.TextSegment(currentText.toString()))
    }
}
