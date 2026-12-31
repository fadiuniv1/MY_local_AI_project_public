package com.example.mylocalai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.BuildConfig
import com.example.mylocalai.R
import com.example.mylocalai.model.ConnectionMode
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens
import com.example.mylocalai.util.BaseUrl

private enum class SettingsTab(val labelRes: Int, val icon: ImageVector) {
    GENERAL(R.string.settings_tab_general, Icons.Default.Settings),
    APPEARANCE(R.string.settings_tab_appearance, Icons.Default.Palette),
    NOTIFICATIONS(R.string.settings_tab_notifications, Icons.Default.Notifications),
    ADVANCED(R.string.settings_tab_advanced, Icons.Default.Build),
    ABOUT(R.string.settings_tab_about, Icons.Default.Info),
}

/**
 * OpenCode-inspired settings surface: a tabbed, searchable bottom sheet built
 * from dense labelled rows instead of a single long alert dialog. All existing
 * settings behaviour is preserved (save-on-apply, live toggles).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    currentMode: ConnectionMode,
    currentAgentUrl: String,
    currentPureChatUrl: String,
    currentCommandCenterUrl: String = "",
    currentSystemPrompt: String,
    currentModel: String,
    currentTerminalTheme: String,
    availableModels: List<String> = emptyList(),
    forceLegacyChat: Boolean = false,
    onForceLegacyChatChange: (Boolean) -> Unit = {},
    delegateLongWork: Boolean = false,
    onDelegateLongWorkChange: (Boolean) -> Unit = {},
    notifyReplies: Boolean = true,
    onNotifyRepliesChange: (Boolean) -> Unit = {},
    notifyDownloads: Boolean = true,
    onNotifyDownloadsChange: (Boolean) -> Unit = {},
    notifyTasks: Boolean = true,
    onNotifyTasksChange: (Boolean) -> Unit = {},
    allowedTools: Set<String> = emptySet(),
    onToolAllowedChange: (String, Boolean) -> Unit = { _, _ -> },
    language: String = "system",
    onLanguageChange: (String) -> Unit = {},
    onRefreshModels: () -> Unit = {},
    onDismiss: () -> Unit,
    onOpenAbout: () -> Unit = {},
    onCommandCenterUrlSave: (String) -> Unit = {},
    onScanPairQr: () -> Unit = {},
    onSave: (mode: ConnectionMode, agentUrl: String, pureChatUrl: String, systemPrompt: String, model: String, terminalTheme: String) -> Unit
) {
    var mode by remember { mutableStateOf(currentMode) }
    var agentUrl by remember { mutableStateOf(currentAgentUrl) }
    var pureChatUrl by remember { mutableStateOf(currentPureChatUrl) }
    var commandCenterUrl by remember { mutableStateOf(currentCommandCenterUrl) }
    var systemPrompt by remember { mutableStateOf(currentSystemPrompt) }
    var model by remember { mutableStateOf(currentModel) }
    var terminalTheme by remember { mutableStateOf(currentTerminalTheme) }
    var activeTab by remember { mutableStateOf(SettingsTab.GENERAL) }
    var query by remember { mutableStateOf("") }
    var urlError by remember { mutableStateOf<String?>(null) }

    val displayModels = remember(availableModels, model) {
        val list = mutableListOf<String>()
        if (availableModels.isNotEmpty()) list.addAll(availableModels)
        else list.addAll(listOf("qwen3.5:4b", "hf.co/mradermacher/Qwen3.5-4B-EmperoAI-Qwen3.8-Distill-Heretic-Abliterated-GGUF:Q4_K_M", "huihui-qwen3.5-4b-abliterated:latest", "llama3.2:3b", "qwen2.5-coder:1.5b", "qwen2.5-coder:32b"))
        if (model.isNotBlank() && model !in list) list.add(0, model)
        list.distinct()
    }

    val search = query.trim()
    fun show(tab: SettingsTab, vararg keywords: String): Boolean =
        if (search.isBlank()) {
            activeTab == tab
        } else {
            keywords.any { it.contains(search, ignoreCase = true) }
        }

    val searchIndex = listOf(
        stringResource(R.string.settings_section_mode),
        stringResource(R.string.settings_section_connection),
        stringResource(R.string.settings_section_prompt),
        stringResource(R.string.settings_section_model),
        stringResource(R.string.settings_section_language),
        stringResource(R.string.settings_notifications),
        stringResource(R.string.settings_tab_advanced),
        stringResource(R.string.settings_section_tools),
        stringResource(R.string.settings_section_diagnostics),
        stringResource(R.string.settings_section_about),
        "agent", "chat", "mode", "url", "endpoint", "prompt", "model",
        "terminal", "language", "notification", "delegate", "tool",
        "debug", "legacy", "about", "version", "update",
    )
    val hasSearchResults = search.isBlank() || searchIndex.any { it.contains(search, ignoreCase = true) }

    AppBottomSheet(onDismiss = onDismiss, fillHeight = true) {
        SheetHeader(
            title = stringResource(R.string.connection_model_settings),
            subtitle = "MY local AI · fadiuniv1",
            icon = Icons.Default.Settings,
            onClose = onDismiss,
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    text = stringResource(R.string.settings_search),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppTokens.TextFaint,
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = AppTokens.TextFaint, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = stringResource(R.string.settings_clear_search),
                            tint = AppTokens.TextFaint,
                            modifier = Modifier.size(18.dp),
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        )

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SettingsTab.values().forEach { tab ->
                FilterChip(
                    selected = activeTab == tab && search.isBlank(),
                    onClick = {
                        activeTab = tab
                        query = ""
                    },
                    label = { Text(stringResource(tab.labelRes), style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = AppTokens.SurfaceRaised,
                        labelColor = AppTokens.TextMuted,
                        selectedContainerColor = AppTokens.Accent.copy(alpha = 0.14f),
                        selectedLabelColor = AppTokens.Accent,
                        selectedLeadingIconColor = AppTokens.Accent,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = activeTab == tab && search.isBlank(),
                        borderColor = AppTokens.BorderSubtle,
                        selectedBorderColor = AppTokens.Accent.copy(alpha = 0.45f),
                    ),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            if (search.isNotBlank() && !hasSearchResults) {
                Text(
                    text = stringResource(R.string.settings_no_results, query),
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTokens.TextFaint,
                )
            }

            // MODE
            SettingsSection(
                title = stringResource(R.string.settings_section_mode),
                visible = show(
                    SettingsTab.GENERAL,
                    stringResource(R.string.settings_section_mode),
                    stringResource(R.string.agent_mode_full),
                    stringResource(R.string.pure_chat_full),
                    "agent", "chat", "mode",
                ),
            ) {
                ModeOption(
                    title = stringResource(R.string.agent_mode_full),
                    description = stringResource(R.string.agent_mode_sub),
                    selected = mode == ConnectionMode.AGENT,
                    onClick = { mode = ConnectionMode.AGENT },
                )
                ModeOption(
                    title = stringResource(R.string.pure_chat_full),
                    description = "Ollama native endpoint on port 11434 (standard text streaming)",
                    selected = mode == ConnectionMode.PURE_CHAT,
                    onClick = { mode = ConnectionMode.PURE_CHAT },
                )
            }

            // CONNECTION
            SettingsSection(
                title = stringResource(R.string.settings_section_connection),
                visible = show(
                    SettingsTab.GENERAL,
                    stringResource(R.string.settings_section_connection),
                    "url", "endpoint", "port", "8081", "11434", "server",
                ),
            ) {
                SettingsTextField(
                    value = agentUrl,
                    onValueChange = { agentUrl = it; urlError = null },
                    label = "Agent base URL · 8081",
                    placeholder = "http://<tailscale-ip>:8081",
                )
                SettingsTextField(
                    value = pureChatUrl,
                    onValueChange = { pureChatUrl = it; urlError = null },
                    label = "Pure chat base URL · 11434",
                    placeholder = "http://<tailscale-ip>:11434",
                )
                SettingsTextField(
                    value = commandCenterUrl,
                    onValueChange = { commandCenterUrl = it; urlError = null },
                    label = "Command Center URL · 8888",
                    placeholder = "http://<tailscale-ip>:8888",
                )
                urlError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(
                    onClick = onScanPairQr,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppTokens.SurfaceRaised,
                        contentColor = AppTokens.Accent,
                    ),
                ) {
                    Text(stringResource(R.string.settings_scan_pair_qr), fontWeight = FontWeight.SemiBold)
                }
            }

            // SYSTEM PROMPT
            SettingsSection(
                title = stringResource(R.string.settings_section_prompt),
                visible = show(
                    SettingsTab.GENERAL,
                    stringResource(R.string.settings_section_prompt),
                    "prompt", "system",
                ),
            ) {
                OutlinedTextField(
                    value = systemPrompt,
                    onValueChange = { systemPrompt = it },
                    placeholder = {
                        Text("You are a concise, expert coding & creation assistant.")
                    },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(10.dp),
                    colors = settingsFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // MODEL & APPEARANCE
            SettingsSection(
                title = stringResource(R.string.settings_section_model),
                visible = show(
                    SettingsTab.APPEARANCE,
                    stringResource(R.string.settings_section_model),
                    stringResource(R.string.default_model),
                    "model", "terminal", "theme", "appearance",
                ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.default_model),
                        style = MaterialTheme.typography.labelMedium,
                        color = AppTokens.TextMuted,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onRefreshModels) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.refresh_models),
                            tint = AppTokens.Accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                SettingsDropdown(
                    value = model.ifBlank { stringResource(R.string.cd_model) },
                    options = displayModels,
                    onSelect = { model = it },
                )
                Text(
                    text = stringResource(R.string.settings_model_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = AppTokens.TextFaint,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Terminal color theme",
                    style = MaterialTheme.typography.labelMedium,
                    color = AppTokens.TextMuted,
                )
                SettingsDropdown(
                    value = terminalTheme,
                    options = listOf("Dracula", "Catppuccin", "Classic Matrix Green"),
                    leadingIcon = Icons.Default.ColorLens,
                    onSelect = { terminalTheme = it },
                )
            }

            // LANGUAGE
            SettingsSection(
                title = stringResource(R.string.settings_section_language),
                visible = show(
                    SettingsTab.APPEARANCE,
                    stringResource(R.string.settings_section_language),
                    "language", "english", "hebrew", "arabic", "rtl",
                ),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        "system" to R.string.lang_system,
                        "en" to R.string.lang_en,
                        "he" to R.string.lang_he,
                        "ar" to R.string.lang_ar,
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = code == language,
                            onClick = { onLanguageChange(code) },
                            label = { Text(stringResource(label)) },
                            shape = RoundedCornerShape(8.dp),
                        )
                    }
                }
            }

            // NOTIFICATIONS
            SettingsSection(
                title = stringResource(R.string.settings_notifications),
                visible = show(
                    SettingsTab.NOTIFICATIONS,
                    stringResource(R.string.settings_notifications),
                    stringResource(R.string.notify_replies),
                    stringResource(R.string.notify_downloads),
                    stringResource(R.string.notify_tasks),
                    "notification", "alert",
                ),
            ) {
                SettingSwitchRow(
                    title = stringResource(R.string.notify_replies),
                    description = "Notify when an agent reply completes",
                    checked = notifyReplies,
                    onCheckedChange = onNotifyRepliesChange,
                )
                SettingSwitchRow(
                    title = stringResource(R.string.notify_downloads),
                    description = "Notify when a remote download finishes",
                    checked = notifyDownloads,
                    onCheckedChange = onNotifyDownloadsChange,
                )
                SettingSwitchRow(
                    title = stringResource(R.string.notify_tasks),
                    description = "Notify when a software task changes state",
                    checked = notifyTasks,
                    onCheckedChange = onNotifyTasksChange,
                )
            }

            // ADVANCED — delegation
            SettingsSection(
                title = stringResource(R.string.settings_tab_advanced),
                visible = show(
                    SettingsTab.ADVANCED,
                    stringResource(R.string.settings_tab_advanced),
                    "delegate", "background", "durable", "task",
                ),
            ) {
                SettingSwitchRow(
                    title = "Delegate long work (experimental)",
                    description = "Background tasks are unreliable on this host. Keep off to work inline in chat.",
                    checked = delegateLongWork,
                    onCheckedChange = onDelegateLongWorkChange,
                )
            }

            // ADVANCED — tools
            SettingsSection(
                title = stringResource(R.string.settings_section_tools),
                visible = show(
                    SettingsTab.ADVANCED,
                    stringResource(R.string.settings_section_tools),
                    "tool", "permission", "read", "write", "command",
                ),
            ) {
                val toolNames = listOf(
                    "read_file", "list_files", "write_file", "run_command", "transfer_file",
                    "web_search", "research", "fetch_url", "get_system_status", "network_diagnostics",
                )
                toolNames.forEach { name ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = AppMono),
                            color = AppTokens.TextMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = name in allowedTools,
                            onCheckedChange = { onToolAllowedChange(name, it) },
                            colors = appSwitchColors(),
                        )
                    }
                }
            }

            // ADVANCED — diagnostics
            SettingsSection(
                title = stringResource(R.string.settings_section_diagnostics),
                visible = show(
                    SettingsTab.ADVANCED,
                    stringResource(R.string.settings_section_diagnostics),
                    "debug", "legacy", "cloud", "diagnostic",
                ),
            ) {
                SettingSwitchRow(
                    title = stringResource(R.string.settings_debug_legacy),
                    description = "Bypass the agent loop and use the synchronous /api/chat endpoint.",
                    checked = forceLegacyChat,
                    onCheckedChange = onForceLegacyChatChange,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.settings_cloud),
                    style = MaterialTheme.typography.labelMedium,
                    color = AppTokens.TextMuted,
                )
                Text(
                    text = "If the bridge is configured with CLOUD_BASE_URL and an API key, cloud:fast and " +
                        "cloud:strong appear in the model list. No key means fully local Ollama only.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppTokens.TextFaint,
                )
            }

            // ABOUT
            if (show(
                    SettingsTab.ABOUT,
                    stringResource(R.string.settings_section_about),
                    "about", "version", "update", "github", "license",
                )
            ) {
                SectionLabel(stringResource(R.string.settings_section_about))
                Surface(
                    color = AppTokens.SurfaceRaised,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppTokens.BorderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .padding(end = 0.dp),
                            ) {
                                Text("◆", color = AppTokens.Accent)
                            }
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = AppTokens.TextBase,
                            )
                        }
                        Text(
                            text = stringResource(R.string.about_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = AppTokens.TextMuted,
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} · ${BuildConfig.VERSION_CODE}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                            color = AppTokens.TextFaint,
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onOpenAbout,
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppTokens.Accent,
                                contentColor = AppTokens.BgDeep,
                            ),
                        ) {
                            Text(
                                text = stringResource(R.string.settings_open_about),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        HorizontalDivider(color = AppTokens.BorderSubtle)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                color = AppTokens.TextFaint,
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
            Spacer(Modifier.width(4.dp))
            Button(
                onClick = {
                    val normalizedAgentUrl = BaseUrl.normalize(agentUrl)
                    val normalizedPureChatUrl = BaseUrl.normalize(pureChatUrl)
                    val normalizedCommandCenterUrl = BaseUrl.normalize(commandCenterUrl)
                    if (normalizedAgentUrl == null || normalizedPureChatUrl == null) {
                        urlError = "Enter a valid http:// or https:// URL, for example http://100.64.0.1:8081."
                        activeTab = SettingsTab.GENERAL
                        query = ""
                    } else {
                        urlError = null
                        if (normalizedCommandCenterUrl != null) onCommandCenterUrlSave(normalizedCommandCenterUrl)
                        onSave(mode, normalizedAgentUrl, normalizedPureChatUrl, systemPrompt, model, terminalTheme)
                    }
                },
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppTokens.Accent,
                    contentColor = AppTokens.BgDeep,
                ),
            ) {
                Text(stringResource(R.string.settings_save), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    visible: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    SectionLabel(title)
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun ModeOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) AppTokens.Accent.copy(alpha = 0.08f) else AppTokens.SurfaceRaised,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            if (selected) AppTokens.Accent.copy(alpha = 0.4f) else AppTokens.BorderSubtle,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = AppTokens.Accent,
                    unselectedColor = AppTokens.TextFaint,
                ),
            )
            Column(modifier = Modifier.padding(start = 4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = AppTokens.TextBase,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTokens.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = AppTokens.TextBase,
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = AppTokens.TextFaint,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = appSwitchColors(),
        )
    }
}

@Composable
private fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = settingsFieldColors(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SettingsDropdown(
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    leadingIcon: ImageVector? = null,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        Surface(
            onClick = { open = true },
            color = AppTokens.SurfaceRaised,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AppTokens.BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = AppTokens.Accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
                    color = AppTokens.Accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = AppTokens.TextFaint,
                )
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
                            fontWeight = if (option == value) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                    onClick = {
                        onSelect(option)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AppTokens.SurfaceRaised,
    unfocusedContainerColor = AppTokens.SurfaceRaised,
    focusedBorderColor = AppTokens.Accent.copy(alpha = 0.6f),
    unfocusedBorderColor = AppTokens.BorderSubtle,
    cursorColor = AppTokens.Accent,
    focusedTextColor = AppTokens.TextBase,
    unfocusedTextColor = AppTokens.TextBase,
)

@Composable
private fun appSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = AppTokens.BgDeep,
    checkedTrackColor = AppTokens.Accent,
    uncheckedThumbColor = AppTokens.TextFaint,
    uncheckedTrackColor = AppTokens.SurfaceOverlay,
    uncheckedBorderColor = AppTokens.BorderSubtle,
)
