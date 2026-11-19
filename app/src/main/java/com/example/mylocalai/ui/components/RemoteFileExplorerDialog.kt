package com.example.mylocalai.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mylocalai.model.RemoteFileEntry

@Composable
fun RemoteFileExplorerDialog(
    path: String,
    entries: List<RemoteFileEntry>,
    isLoading: Boolean,
    error: String?,
    onNavigateUp: () -> Unit,
    onRefresh: () -> Unit,
    onEntryClick: (RemoteFileEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Remote workspace") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(path, style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onNavigateUp) { Text("Up") }
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                }
                when {
                    isLoading -> CircularProgressIndicator()
                    error != null -> Text(error, color = MaterialTheme.colorScheme.error)
                    entries.isEmpty() -> Text("This directory is empty.")
                    else -> LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                        items(entries, key = { it.path }) { entry ->
                            TextButton(onClick = { onEntryClick(entry) }, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "${if (entry.isDirectory) "📁" else "📄"}  ${entry.name}",
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
