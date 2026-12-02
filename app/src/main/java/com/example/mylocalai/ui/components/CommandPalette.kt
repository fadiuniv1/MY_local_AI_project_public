package com.example.mylocalai.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mylocalai.R

data class CommandAction(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val onSelect: () -> Unit,
)

@Composable
fun CommandPalette(
    onDismiss: () -> Unit,
    onNewChat: () -> Unit,
    onClearQueue: () -> Unit,
    onRefreshModels: () -> Unit,
    onExportChat: () -> Unit,
    onOpenJobs: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val actions = listOf(
        CommandAction("new_chat", stringResource(R.string.cd_new_chat), Icons.Default.AddComment, { onDismiss(); onNewChat() }),
        CommandAction("clear_queue", stringResource(R.string.action_clear), Icons.Default.DeleteSweep, { onDismiss(); onClearQueue() }),
        CommandAction("refresh_models", stringResource(R.string.refresh_models), Icons.Default.Refresh, { onDismiss(); onRefreshModels() }),
        CommandAction("export_chat", stringResource(R.string.export_chat), Icons.Default.FileDownload, { onDismiss(); onExportChat() }),
        CommandAction("jobs", "Background jobs", Icons.Default.Terminal, { onDismiss(); onOpenJobs() }),
        CommandAction("tasks", "Software tasks", Icons.Default.Work, { onDismiss(); onOpenTasks() }),
        CommandAction("settings", stringResource(R.string.nav_settings), Icons.Default.Settings, { onDismiss(); onOpenSettings() }),
        CommandAction("about", stringResource(R.string.about_title), Icons.Default.Info, { onDismiss(); onOpenAbout() }),
    )
    val filtered = remember(query, actions) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) actions else actions.filter { it.title.lowercase().contains(q) || it.id.contains(q) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.search_hint), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    singleLine = true, placeholder = { Text(stringResource(R.string.search_hint)) },
                )
                filtered.forEach { action ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { action.onSelect() }.padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(action.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.size(10.dp))
                        Text(action.title, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_done)) } },
    )
}
