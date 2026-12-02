package com.example.mylocalai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylocalai.R
import com.example.mylocalai.model.ConnectionMode
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

/**
 * Dense OpenCode-style titlebar: brand mark, live status, session breadcrumb,
 * command palette / new-chat actions and a single overflow. A compact control
 * strip underneath carries mode + model so they stay reachable everywhere.
 */
@Composable
fun TopAppBarComponent(
    isConnected: Boolean,
    connectionMode: ConnectionMode,
    availableModels: List<String>,
    selectedModel: String,
    isFetchingModels: Boolean = false,
    queuedCount: Int = 0,
    onQueueClick: () -> Unit = {},
    currentTaskGoal: String? = null,
    sessionTitle: String? = null,
    onModeToggle: (ConnectionMode) -> Unit,
    onModelSelected: (String) -> Unit,
    onNewChatClick: () -> Unit,
    onStatsClick: () -> Unit,
    onLogsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit = {},
    onCommandPaletteClick: () -> Unit = {},
    onClearConversationClick: () -> Unit = {},
    onClearAllChatsClick: () -> Unit = {},
    onRetryConnection: () -> Unit,
    onRefreshModels: () -> Unit = {},
    onExportChat: () -> Unit = {},
    onNavigationClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var modelMenuOpen by remember { mutableStateOf(false) }
    var overflowOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTokens.BgDeep),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onNavigationClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.cd_sessions),
                    tint = AppTokens.TextMuted,
                )
            }

            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppTokens.Accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("◆", color = AppTokens.Accent, fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isConnected) { onRetryConnection() },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AppTokens.TextBase,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusPill(isConnected)
                }
                if (!currentTaskGoal.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.continuing, currentTaskGoal.orEmpty()),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.Accent.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (!sessionTitle.isNullOrBlank()) {
                    Text(
                        text = sessionTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.TextFaint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else if (!isConnected) {
                    Text(
                        text = stringResource(R.string.nav_offline),
                        style = MaterialTheme.typography.labelSmall,
                        color = AppTokens.Danger,
                        maxLines = 1,
                    )
                }
            }

            IconButton(onClick = onCommandPaletteClick) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_hint),
                    tint = AppTokens.TextMuted,
                )
            }
            IconButton(onClick = onNewChatClick) {
                Icon(
                    imageVector = Icons.Default.AddComment,
                    contentDescription = stringResource(R.string.cd_new_chat),
                    tint = AppTokens.TextMuted,
                )
            }
            Box {
                IconButton(onClick = { overflowOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.more_actions),
                        tint = AppTokens.TextMuted,
                    )
                }
                DropdownMenu(
                    expanded = overflowOpen,
                    onDismissRequest = { overflowOpen = false },
                ) {
                    MenuRow(Icons.Default.Search, stringResource(R.string.search_hint)) {
                        overflowOpen = false
                        onCommandPaletteClick()
                    }
                    MenuRow(Icons.Default.BarChart, stringResource(R.string.drawer_system_stats)) {
                        overflowOpen = false
                        onStatsClick()
                    }
                    MenuRow(Icons.Default.Article, stringResource(R.string.drawer_server_logs)) {
                        overflowOpen = false
                        onLogsClick()
                    }
                    MenuRow(Icons.Default.Info, stringResource(R.string.about_title)) {
                        overflowOpen = false
                        onAboutClick()
                    }
                    HorizontalDivider(color = AppTokens.BorderSubtle)
                    MenuRow(
                        Icons.Default.Refresh,
                        if (isFetchingModels) stringResource(R.string.refreshing_models) else stringResource(R.string.refresh_models),
                        enabled = !isFetchingModels,
                    ) {
                        overflowOpen = false
                        onRefreshModels()
                    }
                    MenuRow(Icons.Default.Share, stringResource(R.string.export_chat)) {
                        overflowOpen = false
                        onExportChat()
                    }
                    MenuRow(Icons.Default.Article, stringResource(R.string.nav_settings)) {
                        overflowOpen = false
                        onSettingsClick()
                    }
                    HorizontalDivider(color = AppTokens.BorderSubtle)
                    MenuRow(Icons.Default.DeleteSweep, stringResource(R.string.action_clear)) {
                        overflowOpen = false
                        onClearConversationClick()
                    }
                    MenuRow(Icons.Default.DeleteForever, stringResource(R.string.clear_all_chats)) {
                        overflowOpen = false
                        onClearAllChatsClick()
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isAgent = connectionMode == ConnectionMode.AGENT
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = if (isAgent) AppTokens.Accent.copy(alpha = 0.14f) else AppTokens.SurfaceRaised,
                border = androidx.compose.foundation.BorderStroke(1.dp, AppTokens.BorderSubtle),
                modifier = Modifier.clickable {
                    onModeToggle(if (isAgent) ConnectionMode.PURE_CHAT else ConnectionMode.AGENT)
                },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isAgent) Icons.Default.Bolt else Icons.Default.Chat,
                        contentDescription = null,
                        tint = if (isAgent) AppTokens.Accent else AppTokens.TextMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = (if (isAgent) stringResource(R.string.agent_mode) else stringResource(R.string.pure_chat)).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = if (isAgent) AppTokens.Accent else AppTokens.TextMuted,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            if (queuedCount > 0) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = AppTokens.Warning.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AppTokens.Warning.copy(alpha = 0.25f)),
                    modifier = Modifier.clickable { onQueueClick() },
                ) {
                    Text(
                        text = "⏳ $queuedCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.Warning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }

            Box {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = AppTokens.SurfaceRaised,
                    border = androidx.compose.foundation.BorderStroke(1.dp, AppTokens.BorderSubtle),
                    modifier = Modifier.clickable { modelMenuOpen = true },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = AppTokens.TextFaint,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = selectedModel.ifBlank { stringResource(R.string.cd_model) },
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                            color = AppTokens.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 150.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        if (isFetchingModels) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.5.dp,
                                color = AppTokens.Accent,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = stringResource(R.string.cd_model),
                                tint = AppTokens.TextFaint,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
                DropdownMenu(
                    expanded = modelMenuOpen,
                    onDismissRequest = { modelMenuOpen = false },
                ) {
                    for (model in availableModels) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = model,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
                                    fontWeight = if (model == selectedModel) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            onClick = {
                                onModelSelected(model)
                                modelMenuOpen = false
                            },
                        )
                    }
                    if (availableModels.isNotEmpty()) {
                        HorizontalDivider(color = AppTokens.BorderSubtle)
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (isFetchingModels) stringResource(R.string.refreshing_models) else stringResource(R.string.refresh_models),
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = AppTokens.Accent)
                        },
                        enabled = !isFetchingModels,
                        onClick = {
                            onRefreshModels()
                            modelMenuOpen = false
                        },
                    )
                }
            }
        }

        HorizontalDivider(color = AppTokens.BorderSubtle)
    }
}

@Composable
private fun StatusPill(isConnected: Boolean) {
    val color = if (isConnected) AppTokens.Success else AppTokens.Danger
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = color.copy(alpha = 0.12f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(if (isConnected) R.string.status_online else R.string.status_offline),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = color,
            )
        }
    }
}

@Composable
private fun MenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) AppTokens.Accent else AppTokens.TextFaint,
                modifier = Modifier.size(18.dp),
            )
        },
        enabled = enabled,
        onClick = onClick,
    )
}
