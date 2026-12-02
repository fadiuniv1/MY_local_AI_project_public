package com.example.mylocalai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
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
 * Empty workspace landing surface. It keeps the same dense, terminal-adjacent
 * rhythm as the rest of the app while making the first useful action obvious:
 * ask the agent, open a workspace tool, or jump straight into the palette.
 */
@Composable
fun WorkspaceEmptyState(
    connectionMode: ConnectionMode,
    isConnected: Boolean,
    onSuggestionClick: (String) -> Unit,
    onOpenFilesClick: () -> Unit,
    onOpenStatsClick: () -> Unit,
    onOpenPaletteClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onContinueTask: () -> Unit = {},
    canContinueTask: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
        ) {
            Surface(
                color = AppTokens.SurfaceBase,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AppTokens.BorderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.empty_workspace_ready).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                            color = AppTokens.TextFaint,
                        )
                        Spacer(Modifier.weight(1f))
                        EmptyStatusPill(isConnected)
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(AppTokens.Accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("◆", color = AppTokens.Accent, fontSize = 16.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTokens.TextBase,
                            )
                            Text(
                                text = if (isConnected) {
                                    if (connectionMode == ConnectionMode.AGENT) {
                                        stringResource(R.string.status_agent_active)
                                    } else {
                                        stringResource(R.string.status_chat_active)
                                    }
                                } else {
                                    stringResource(R.string.status_offline_detail)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                color = if (isConnected) AppTokens.Success else AppTokens.Danger,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = stringResource(R.string.empty_workspace_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTokens.TextMuted,
                    )

                    Spacer(Modifier.height(14.dp))

                    Surface(
                        onClick = onOpenPaletteClick,
                        color = AppTokens.BgDeep,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AppTokens.BorderSubtle),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "❯",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
                                color = AppTokens.Accent,
                            )
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = stringResource(R.string.empty_prompt_placeholder),
                                style = MaterialTheme.typography.bodySmall,
                                color = AppTokens.TextFaint,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                color = AppTokens.SurfaceRaised,
                                shape = RoundedCornerShape(5.dp),
                            ) {
                                Text(
                                    text = "⌘K",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                    color = AppTokens.TextMuted,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.quick_actions).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.TextFaint,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EmptyActionTile(
                            icon = Icons.Default.FolderOpen,
                            title = stringResource(R.string.empty_browse),
                            onClick = onOpenFilesClick,
                            modifier = Modifier.weight(1f),
                        )
                        EmptyActionTile(
                            icon = Icons.Default.BarChart,
                            title = stringResource(R.string.empty_health),
                            onClick = onOpenStatsClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EmptyActionTile(
                            icon = Icons.Default.Terminal,
                            title = stringResource(R.string.empty_command_palette),
                            onClick = onOpenPaletteClick,
                            modifier = Modifier.weight(1f),
                        )
                        EmptyActionTile(
                            icon = Icons.Default.Settings,
                            title = stringResource(R.string.nav_settings),
                            onClick = onOpenSettingsClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
            ) {
                Text(
                    text = stringResource(R.string.empty_try_prompt).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = AppTokens.TextFaint,
                )
                Spacer(Modifier.height(6.dp))
                PromptRow(
                    label = stringResource(R.string.empty_browse),
                    prompt = "What can you tell me about this Ubuntu PC?",
                    onClick = onSuggestionClick,
                )
                PromptRow(
                    label = stringResource(R.string.empty_build_site),
                    prompt = "Create a small website with HTML and CSS in a folder on the Desktop",
                    onClick = onSuggestionClick,
                )
                PromptRow(
                    label = stringResource(R.string.empty_logs),
                    prompt = "Show the last 30 lines of the agent-bridge journal",
                    onClick = onSuggestionClick,
                )
                PromptRow(
                    label = stringResource(R.string.empty_explain_file),
                    prompt = "Explain a file in ~/agent-bridge",
                    onClick = onSuggestionClick,
                )
                if (canContinueTask) {
                    PromptRow(
                        label = stringResource(R.string.empty_continue),
                        prompt = "",
                        onClick = { onContinueTask() },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStatusPill(isConnected: Boolean) {
    val color = if (isConnected) AppTokens.Success else AppTokens.Danger
    Surface(color = color.copy(alpha = 0.12f), shape = RoundedCornerShape(5.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(if (isConnected) R.string.status_online else R.string.status_offline),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = color,
            )
        }
    }
}

@Composable
private fun EmptyActionTile(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = AppTokens.SurfaceRaised,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, AppTokens.BorderSubtle),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppTokens.Accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = AppTokens.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PromptRow(
    label: String,
    prompt: String,
    onClick: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .clickable { onClick(prompt) }
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "›",
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
            color = AppTokens.TextFaint,
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = AppTokens.TextMuted,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Default.ArrowForward,
            contentDescription = null,
            tint = AppTokens.TextFaint,
            modifier = Modifier.size(14.dp),
        )
    }
}
