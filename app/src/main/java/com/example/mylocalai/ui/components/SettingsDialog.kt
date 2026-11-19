package com.example.mylocalai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mylocalai.model.ConnectionMode

@Composable
fun SettingsDialog(
    currentMode: ConnectionMode,
    currentAgentUrl: String,
    currentPureChatUrl: String,
    currentSystemPrompt: String,
    currentModel: String,
    currentTerminalTheme: String,
    onDismiss: () -> Unit,
    onSave: (mode: ConnectionMode, agentUrl: String, pureChatUrl: String, systemPrompt: String, model: String, terminalTheme: String) -> Unit
) {
    var mode by remember { mutableStateOf(currentMode) }
    var agentUrl by remember { mutableStateOf(currentAgentUrl) }
    var pureChatUrl by remember { mutableStateOf(currentPureChatUrl) }
    var systemPrompt by remember { mutableStateOf(currentSystemPrompt) }
    var model by remember { mutableStateOf(currentModel) }
    var terminalTheme by remember { mutableStateOf(currentTerminalTheme) }
    var modelMenuOpen by remember { mutableStateOf(false) }
    var themeMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Connection & Model Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {

                Text("Default model", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { modelMenuOpen = true }) { Text(model) }
                    DropdownMenu(expanded = modelMenuOpen, onDismissRequest = { modelMenuOpen = false }) {
                        listOf("qwen3.5:4b", "llama3.2:3b", "qwen2.5-coder:1.5b").forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { model = option; modelMenuOpen = false })
                        }
                    }
                }

                Text("Terminal color theme", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { themeMenuOpen = true }) { Text(terminalTheme) }
                    DropdownMenu(expanded = themeMenuOpen, onDismissRequest = { themeMenuOpen = false }) {
                        listOf("Dracula", "Catppuccin", "Classic Matrix Green").forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { terminalTheme = option; themeMenuOpen = false })
                        }
                    }
                }

                Text(
                    text = "Connection Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Mode Selection Options
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                ) {
                    // Agent Mode
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { mode = ConnectionMode.AGENT }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = mode == ConnectionMode.AGENT,
                            onClick = { mode = ConnectionMode.AGENT },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(
                                text = "Agent Mode (Ubuntu Tools)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "FastAPI Bridge on port 8081 (Executes file/shell tools)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Pure Chat Mode
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { mode = ConnectionMode.PURE_CHAT }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = mode == ConnectionMode.PURE_CHAT,
                            onClick = { mode = ConnectionMode.PURE_CHAT },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(
                                text = "Pure Chat Mode (Ollama Direct)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ollama Native endpoint on port 11434 (Standard text streaming)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = agentUrl,
                    onValueChange = { agentUrl = it },
                    label = { Text("Agent Base URL (Port 8081)") },
                    placeholder = { Text("http://tailscale-host:8081") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pureChatUrl,
                    onValueChange = { pureChatUrl = it },
                    label = { Text("Pure Chat Base URL (Port 11434)") },
                    placeholder = { Text("http://tailscale-host:11434") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = systemPrompt,
                    onValueChange = { systemPrompt = it },
                    label = { Text("System Prompt") },
                    placeholder = { Text("You are a concise, expert coding & creation assistant.") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(mode, agentUrl, pureChatUrl, systemPrompt, model, terminalTheme) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
