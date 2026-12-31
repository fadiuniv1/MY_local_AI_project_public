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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.QrCode2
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylocalai.R
import com.example.mylocalai.model.ConnectionMode
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

/**
 * OpenCode-inspired empty workspace: calm hero, prompt affordance, quick
 * actions and suggested prompts. Flat - no nested cards.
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
    onScanPairQr: () -> Unit = {},
    onContinueTask: () -> Unit = {},
    canContinueTask: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isConnected) AppTokens.Success else AppTokens.Danger),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.empty_workspace_ready).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = AppTokens.TextFaint,
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp),
                fontWeight = FontWeight.SemiBold,
                color = AppTokens.TextBase,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val statusIcon = when {
                    !isConnected -> Icons.Default.CloudOff
                    connectionMode == ConnectionMode.AGENT -> Icons.Default.Bolt
                    else -> Icons.AutoMirrored.Filled.Chat
                }
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = if (isConnected) AppTokens.AccentSoft else AppTokens.Danger,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(8.dp))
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
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppMono),
                    color = if (isConnected) AppTokens.TextMuted else AppTokens.Danger,
                    modifier = Modifier.weight(1f),
                )
            }

            if (!isConnected) {
                val pairCd = stringResource(R.string.empty_pair_cd)
                Spacer(Modifier.height(16.dp))
                Surface(
                    color = AppTokens.Accent.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AppTokens.Accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics {
                            role = Role.Button
                            contentDescription = pairCd
                        }
                        .clickable { onScanPairQr() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.QrCode2,
                            contentDescription = null,
                            tint = AppTokens.Accent,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.empty_pair_title),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppTokens.TextBase,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(R.string.empty_pair_sub),
                                style = MaterialTheme.typography.labelSmall,
                                color = AppTokens.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = AppTokens.Accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Surface(
                onClick = onOpenPaletteClick,
                color = AppTokens.SurfaceBase,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AppTokens.BorderStrong.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "❯",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
                        color = AppTokens.Accent,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.empty_workspace_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTokens.TextFaint,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        color = AppTokens.SurfaceRaised,
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(1.dp, AppTokens.BorderSubtle),
                    ) {
                        Text(
                            text = "⌘K",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                            color = AppTokens.TextMuted,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.quick_actions).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmptyActionTile(Icons.Default.FolderOpen, stringResource(R.string.empty_browse), onOpenFilesClick, Modifier.weight(1f))
                EmptyActionTile(Icons.Default.BarChart, stringResource(R.string.empty_health), onOpenStatsClick, Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmptyActionTile(Icons.Default.Terminal, stringResource(R.string.empty_command_palette), onOpenPaletteClick, Modifier.weight(1f))
                EmptyActionTile(Icons.Default.Settings, stringResource(R.string.nav_settings), onOpenSettingsClick, Modifier.weight(1f))
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.empty_try_prompt).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
            )
            Spacer(Modifier.height(8.dp))
            PromptRow(stringResource(R.string.empty_suggest_services), "Check the PC services and tell me anything that is offline.", onSuggestionClick)
            PromptRow(stringResource(R.string.empty_suggest_stats), "Summarize current system load, memory, disk, uptime and temperatures.", onSuggestionClick)
            PromptRow(stringResource(R.string.empty_suggest_models), "List the loaded Ollama model and say which model is best for tool work.", onSuggestionClick)
            PromptRow(stringResource(R.string.empty_suggest_cleanup), "Find the largest files in my home folder and suggest what to clean up.", onSuggestionClick)
            if (canContinueTask) {
                PromptRow(stringResource(R.string.empty_continue), "", onClick = { onContinueTask() })
            }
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
        color = AppTokens.SurfaceBase,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, AppTokens.BorderSubtle),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.Button
                contentDescription = title
            }
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = AppTokens.TextMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = AppTokens.TextBase,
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
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick(prompt) }
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = AppTokens.TextMuted,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = AppTokens.TextFaint,
            modifier = Modifier.size(14.dp),
        )
    }
}
