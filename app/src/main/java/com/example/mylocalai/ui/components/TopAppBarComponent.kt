package com.example.mylocalai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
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
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

/**
 * Single-row OpenCode-style titlebar: navigation, workspace identity, live
 * status and primary actions. Mode/model controls live in the composer dock so
 * the top bar stays calm and dense.
 */
@Composable
fun TopAppBarComponent(
    isConnected: Boolean,
    isFetchingModels: Boolean = false,
    currentTaskGoal: String? = null,
    sessionTitle: String? = null,
    runningJobCount: Int = 0,
    queuedJobCount: Int = 0,
    lastCommandCenterSyncAt: Long? = null,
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
    modifier: Modifier = Modifier,
) {
    var overflowOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTokens.BgDeep)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(start = 2.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onNavigationClick, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = stringResource(R.string.cd_sessions),
                    tint = AppTokens.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(AppTokens.Accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("◆", color = AppTokens.Accent, fontSize = 10.sp)
            }
            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isConnected) { onRetryConnection() },
                verticalArrangement = Arrangement.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = sessionTitle?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AppTokens.TextBase,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusPill(isConnected)
                    val syncAt = lastCommandCenterSyncAt
                    if (syncAt != null && System.currentTimeMillis() - syncAt < 300_000L) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = AppTokens.Success.copy(alpha = 0.12f),
                        ) {
                            Text(
                                text = "● CC",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                color = AppTokens.Success,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                val jobCounts = if (runningJobCount > 0 || queuedJobCount > 0) {
                    " · R:$runningJobCount Q:$queuedJobCount"
                } else ""
                val subtitle = when {
                    !currentTaskGoal.isNullOrBlank() -> stringResource(R.string.continuing, currentTaskGoal.orEmpty()) + jobCounts
                    !sessionTitle.isNullOrBlank() -> stringResource(R.string.app_name) + jobCounts
                    !isConnected -> stringResource(R.string.nav_offline) + jobCounts
                    runningJobCount > 0 || queuedJobCount > 0 -> jobCounts.trimStart(' ', '·')
                    else -> null
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = when {
                            !currentTaskGoal.isNullOrBlank() -> AppTokens.Accent.copy(alpha = 0.85f)
                            !isConnected -> AppTokens.Danger
                            else -> AppTokens.TextFaint
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            IconButton(onClick = onCommandPaletteClick, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search_hint),
                    tint = AppTokens.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onNewChatClick, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Default.AddComment,
                    contentDescription = stringResource(R.string.cd_new_chat),
                    tint = AppTokens.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
            Box {
                IconButton(onClick = { overflowOpen = true }, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.more_actions),
                        tint = AppTokens.TextMuted,
                        modifier = Modifier.size(20.dp),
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
                    MenuRow(Icons.AutoMirrored.Filled.Article, stringResource(R.string.drawer_server_logs)) {
                        overflowOpen = false
                        onLogsClick()
                    }
                    MenuRow(Icons.Default.Settings, stringResource(R.string.nav_settings)) {
                        overflowOpen = false
                        onSettingsClick()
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
                    HorizontalDivider(color = AppTokens.BorderSubtle)
                    MenuRow(Icons.Default.DeleteSweep, stringResource(R.string.clear_conversation)) {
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

        HorizontalDivider(color = AppTokens.BorderSubtle)
    }
}

@Composable
private fun StatusPill(isConnected: Boolean) {
    val color = if (isConnected) AppTokens.Success else AppTokens.Danger
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.12f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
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
