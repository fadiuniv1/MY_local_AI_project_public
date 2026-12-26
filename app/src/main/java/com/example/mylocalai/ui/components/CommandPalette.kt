package com.example.mylocalai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.R
import com.example.mylocalai.model.AgentEngine
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

private data class CommandAction(
    val id: String,
    val title: String,
    val group: String,
    val icon: ImageVector,
    val onSelect: () -> Unit,
)

/**
 * OpenCode-style command palette, surfaced as a bottom sheet on touch devices.
 * Actions are grouped, searchable, keyboard-navigable and rendered with the same
 * dense row rhythm as the rest of the workspace.
 */
@Composable
fun CommandPalette(
    onDismiss: () -> Unit,
    onNewChat: () -> Unit,
    onClearQueue: () -> Unit,
    onRefreshModels: () -> Unit,
    onExportChat: () -> Unit,
    onOpenJobs: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenFiles: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenLogs: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    onOpenBridgeTools: () -> Unit = {},
    onOpenAudit: () -> Unit = {},
    agentEngine: AgentEngine = AgentEngine.HERMES,
    onAgentEngineSelected: (AgentEngine) -> Unit = {},
    onStopAgent: () -> Unit = {},
    onClearConversation: () -> Unit = {},
    onClearAllChats: () -> Unit = {},
    onClearServerConversations: () -> Unit = {},
    onDeleteCurrentChat: () -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var selectedIndex by remember { mutableStateOf(0) }
    var confirmDeleteChat by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val navigate = stringResource(R.string.palette_group_navigate)
    val workspace = stringResource(R.string.palette_group_workspace)
    val session = stringResource(R.string.palette_group_session)
    val system = stringResource(R.string.palette_group_system)

    val actions = listOf(
        CommandAction("new_chat", stringResource(R.string.cd_new_chat), navigate, Icons.Default.AddComment) {
            onDismiss(); onNewChat()
        },
        CommandAction("files", stringResource(R.string.empty_browse), navigate, Icons.Default.FolderOpen) {
            onDismiss(); onOpenFiles()
        },
        CommandAction("stats", stringResource(R.string.drawer_system_stats), navigate, Icons.Default.BarChart) {
            onDismiss(); onOpenStats()
        },
        CommandAction("logs", stringResource(R.string.drawer_server_logs), navigate, Icons.AutoMirrored.Filled.Article) {
            onDismiss(); onOpenLogs()
        },
        CommandAction("settings", stringResource(R.string.nav_settings), navigate, Icons.Default.Settings) {
            onDismiss(); onOpenSettings()
        },
        CommandAction("about", stringResource(R.string.about_title), navigate, Icons.Default.Info) {
            onDismiss(); onOpenAbout()
        },
        CommandAction("jobs", stringResource(R.string.drawer_background_jobs), workspace, Icons.Default.Terminal) {
            onDismiss(); onOpenJobs()
        },
        CommandAction("tools", stringResource(R.string.drawer_bridge_tools), workspace, Icons.Default.Build) {
            onDismiss(); onOpenBridgeTools()
        },
        CommandAction("audit", stringResource(R.string.drawer_action_history), workspace, Icons.Default.History) {
            onDismiss(); onOpenAudit()
        },
        CommandAction("queue", stringResource(R.string.palette_queue), session, Icons.AutoMirrored.Filled.List) {
            onDismiss(); onOpenQueue()
        },
        CommandAction("clear_queue", stringResource(R.string.action_clear), session, Icons.Default.DeleteSweep) {
            onDismiss(); onClearQueue()
        },
        CommandAction("export_chat", stringResource(R.string.export_chat), session, Icons.Default.FileDownload) {
            onDismiss(); onExportChat()
        },
        CommandAction("engine", "Agent engine: " + if (agentEngine == AgentEngine.HERMES) "Hermes" else "Bridge Fast", session, Icons.Default.Bolt) {
            onDismiss(); onAgentEngineSelected(if (agentEngine == AgentEngine.HERMES) AgentEngine.BRIDGE else AgentEngine.HERMES)
        },
        CommandAction("stop_agent", "Stop agent", session, Icons.Default.Stop) {
            onDismiss(); onStopAgent()
        },
        CommandAction("clear_conversation", "Clear this conversation", session, Icons.Default.DeleteSweep) {
            onDismiss(); onClearConversation()
        },
        CommandAction("delete_chat", "Delete this chat", session, Icons.Default.Delete) {
            confirmDeleteChat = true
        },
        CommandAction("clear_all_chats", "Clear all chats", session, Icons.Default.DeleteForever) {
            onDismiss(); onClearAllChats()
        },
        CommandAction("clear_server_conversations", "Clear server conversations", session, Icons.Default.DeleteForever) {
            onDismiss(); onClearServerConversations()
        },
        CommandAction("refresh_models", stringResource(R.string.refresh_models), system, Icons.Default.Refresh) {
            onDismiss(); onRefreshModels()
        },
    )

    if (confirmDeleteChat) {
        AlertDialog(
            onDismissRequest = { confirmDeleteChat = false },
            title = { Text(stringResource(R.string.session_delete_title)) },
            text = { Text(stringResource(R.string.session_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDeleteChat = false
                    onDismiss()
                    onDeleteCurrentChat()
                }) { Text(stringResource(R.string.session_delete_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteChat = false }) { Text(stringResource(R.string.dialog_cancel)) }
            },
        )
    }

    val filtered = remember(query, actions) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) actions
        else actions.filter {
            it.title.lowercase().contains(q) || it.id.contains(q) || it.group.lowercase().contains(q)
        }
    }

    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
    LaunchedEffect(filtered.size) {
        selectedIndex = selectedIndex.coerceIn(0, (filtered.size - 1).coerceAtLeast(0))
    }

    fun runSelected() {
        filtered.getOrNull(selectedIndex)?.onSelect()
    }

    AppBottomSheet(onDismiss = onDismiss, fillHeight = true) {
        SheetHeader(
            title = stringResource(R.string.palette_title),
            subtitle = stringResource(R.string.palette_hint),
            icon = Icons.Default.Search,
            onClose = onDismiss,
        )
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                selectedIndex = 0
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.palette_search),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTokens.TextFaint,
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = AppTokens.TextFaint, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    androidx.compose.material3.IconButton(onClick = {
                        query = ""
                        selectedIndex = 0
                        runCatching { focusRequester.requestFocus() }
                    }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.settings_clear_search),
                            tint = AppTokens.TextFaint,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AppTokens.SurfaceRaised,
                unfocusedContainerColor = AppTokens.SurfaceRaised,
                focusedBorderColor = AppTokens.Accent.copy(alpha = 0.6f),
                unfocusedBorderColor = AppTokens.BorderSubtle,
                cursorColor = AppTokens.Accent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionDown -> {
                            if (filtered.isNotEmpty()) {
                                selectedIndex = (selectedIndex + 1).coerceAtMost(filtered.lastIndex)
                            }
                            true
                        }
                        Key.DirectionUp -> {
                            if (filtered.isNotEmpty()) {
                                selectedIndex = (selectedIndex - 1).coerceAtLeast(0)
                            }
                            true
                        }
                        Key.Enter -> {
                            runSelected()
                            true
                        }
                        Key.Escape -> {
                            onDismiss()
                            true
                        }
                        else -> false
                    }
                },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.palette_keyboard_hint),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.palette_results, filtered.size),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
                maxLines = 1,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 2.dp),
        ) {
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.palette_no_results),
                        style = MaterialTheme.typography.bodySmall,
                        color = AppTokens.TextFaint,
                    )
                }
            } else {
                var lastGroup = ""
                var flatIndex = 0
                filtered.forEach { action ->
                    if (action.group != lastGroup) {
                        lastGroup = action.group
                        SectionLabel(action.group)
                    }
                    val selected = flatIndex == selectedIndex
                    Surface(
                        onClick = action.onSelect,
                        color = if (selected) AppTokens.Accent.copy(alpha = 0.10f) else Color.Transparent,
                        shape = RoundedCornerShape(9.dp),
                        border = if (selected) {
                            androidx.compose.foundation.BorderStroke(1.dp, AppTokens.Accent.copy(alpha = 0.28f))
                        } else null,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) AppTokens.Accent.copy(alpha = 0.12f) else AppTokens.SurfaceRaised),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = AppTokens.Accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppTokens.TextBase,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = action.id,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                color = if (selected) AppTokens.Accent.copy(alpha = 0.8f) else AppTokens.TextFaint,
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(Modifier.size(2.dp))
                    flatIndex += 1
                }
            }
        }
    }
}
