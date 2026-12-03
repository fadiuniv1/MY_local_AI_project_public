package com.example.mylocalai.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylocalai.R
import com.example.mylocalai.data.local.ChatSessionSummary
import com.example.mylocalai.model.SessionTaskInfo
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

/**
 * OpenCode-inspired sidebar: brand header, primary new-chat action, a quiet
 * PC entry point, search, then a dense recent-session list with avatar rail.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SessionDrawer(
    sessions: List<ChatSessionSummary>,
    selectedSessionId: String,
    sessionTaskInfo: Map<String, SessionTaskInfo>,
    searchQuery: String,
    isConnected: Boolean,
    onSearchChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onOpenPc: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onRenameSession: (String, String) -> Unit = { _, _ -> },
    onTogglePinSession: (String) -> Unit = {},
) {
    var renamingSession by remember { mutableStateOf<ChatSessionSummary?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var pendingDeleteSession by remember { mutableStateOf<ChatSessionSummary?>(null) }
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(AppTokens.BgDeep),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppTokens.Accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("◆", color = AppTokens.Accent, fontSize = 15.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AppTokens.TextBase,
                )
                Text(
                    text = stringResource(R.string.drawer_workspace_subtitle),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = AppTokens.TextFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Surface(
            onClick = onNewChat,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            shape = RoundedCornerShape(10.dp),
            color = AppTokens.SurfaceBase,
            border = androidx.compose.foundation.BorderStroke(1.dp, AppTokens.BorderSubtle),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AppTokens.TextBase, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.nav_new_chat),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = AppTokens.TextBase,
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Surface(
            onClick = onOpenPc,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color.Transparent,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Computer, contentDescription = null, tint = AppTokens.TextMuted, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    stringResource(R.string.session_pc_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTokens.TextMuted,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.search_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTokens.TextFaint,
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = AppTokens.TextFaint, modifier = Modifier.size(18.dp))
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AppTokens.SurfaceBase,
                unfocusedContainerColor = AppTokens.SurfaceBase,
                focusedBorderColor = AppTokens.Accent.copy(alpha = 0.6f),
                unfocusedBorderColor = AppTokens.BorderSubtle,
                cursorColor = AppTokens.Accent,
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.sessions_title).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.sessions_count, sessions.size),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
            )
        }

        if (sessions.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.drawer_recent_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTokens.TextFaint,
                )
            }
        } else {
            val groupedSessions = SessionDayGroup.entries.map { group ->
                group to sessions.filter { sessionDayGroup(it.lastUpdated) == group }
            }.filter { it.second.isNotEmpty() }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                groupedSessions.forEach { (group, groupSessions) ->
                    item(key = "session-group-${group.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(group.labelRes).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                color = AppTokens.TextFaint,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = groupSessions.size.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                color = AppTokens.TextFaint,
                            )
                        }
                    }
                    items(items = groupSessions, key = { it.sessionId }) { session ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == SwipeToDismissBoxValue.EndToStart) {
                                    pendingDeleteSession = session
                                    false
                                } else {
                                    false
                                }
                            }
                        )
                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AppTokens.Danger.copy(alpha = 0.16f))
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = stringResource(R.string.chip_delete),
                                            color = AppTokens.Danger,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = null,
                                            tint = AppTokens.Danger,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                        ) {
                            SessionRow(
                                session = session,
                                info = sessionTaskInfo[session.sessionId],
                                selected = session.sessionId == selectedSessionId,
                                onClick = { onSelectSession(session.sessionId) },
                                onRename = { renamingSession = session; renameDraft = session.title },
                                onTogglePin = { onTogglePinSession(session.sessionId) },
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isConnected) AppTokens.Success else AppTokens.Danger),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = stringResource(if (isConnected) R.string.status_online else R.string.status_offline),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextMuted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "v${com.example.mylocalai.BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
            )
        }
    }

    pendingDeleteSession?.let { session ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSession = null },
            title = { Text(stringResource(R.string.session_delete_title)) },
            text = { Text(stringResource(R.string.session_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteSession(session.sessionId)
                    pendingDeleteSession = null
                }) { Text(stringResource(R.string.session_delete_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSession = null }) { Text(stringResource(R.string.dialog_cancel)) }
            },
        )
    }

    renamingSession?.let { session ->
        AlertDialog(
            onDismissRequest = { renamingSession = null },
            title = { Text(stringResource(R.string.session_rename_title)) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.session_rename_label)) },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameSession(session.sessionId, renameDraft)
                    renamingSession = null
                }) { Text(stringResource(R.string.session_rename_save)) }
            },
            dismissButton = {
                TextButton(onClick = { renamingSession = null }) { Text(stringResource(R.string.dialog_cancel)) }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SessionRow(
    session: ChatSessionSummary,
    info: SessionTaskInfo?,
    selected: Boolean,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onTogglePin: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Surface(
            color = if (selected) AppTokens.Accent.copy(alpha = 0.08f) else Color.Transparent,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = { menuOpen = true }),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (selected) AppTokens.Accent else AppTokens.BorderStrong.copy(alpha = 0.6f)),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (session.isPinned) {
                            Text(
                                text = "PIN ",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono, fontSize = 9.sp),
                                color = AppTokens.Accent,
                            )
                        }
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) AppTokens.TextBase else AppTokens.TextMuted,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = relativeTime(session.lastUpdated),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                            color = AppTokens.TextFaint,
                        )
                    }
                    if (!info?.goal.isNullOrBlank()) {
                        Text(
                            text = info?.goal.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AppTokens.Accent.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (session.preview.isBlank()) {
                            stringResource(R.string.no_messages)
                        } else {
                            session.preview.replace('\n', ' ')
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AppTokens.TextFaint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.session_rename_action)) },
                onClick = { menuOpen = false; onRename() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(if (session.isPinned) R.string.session_unpin_action else R.string.session_pin_action)) },
                onClick = { menuOpen = false; onTogglePin() },
            )
        }
    }
}

@Composable
private fun relativeTime(epochMillis: Long): String {
    val diff = (System.currentTimeMillis() - epochMillis).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> stringResource(R.string.time_now)
        diff < 3_600_000L -> stringResource(R.string.time_minutes, (diff / 60_000L).toInt())
        diff < 86_400_000L -> stringResource(R.string.time_hours, (diff / 3_600_000L).toInt())
        else -> stringResource(R.string.time_days, (diff / 86_400_000L).toInt())
    }
}
