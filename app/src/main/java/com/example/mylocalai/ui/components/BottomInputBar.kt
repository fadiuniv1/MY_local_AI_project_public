package com.example.mylocalai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.R
import com.example.mylocalai.model.AgentEngine
import com.example.mylocalai.model.ConnectionMode
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

data class MacroShortcut(
    val icon: ImageVector,
    val label: String,
    val prompt: String,
)

val defaultMacroShortcuts = listOf(
    MacroShortcut(Icons.Default.Refresh, "Restart Ollama", "Run command: sudo systemctl restart ollama"),
    MacroShortcut(Icons.Default.Storage, "Prune Docker", "Run command: docker system prune -f"),
    MacroShortcut(Icons.Default.BarChart, "Check Disk", "Run command: df -h /"),
    MacroShortcut(Icons.Default.CleaningServices, "Clear Temp Files", "Run command: rm -rf ~/agent-bridge/tmp/*"),
    MacroShortcut(Icons.Default.Bolt, "Restart Agent Bridge", "Run command: sudo systemctl restart agent-bridge.service"),
)

fun dispatchKeyboardSend(
    isStreaming: Boolean,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
) {
    if (isStreaming) onStopClick() else onSendClick()
}

@Composable
fun BottomInputBar(
    inputText: String,
    isStreaming: Boolean,
    isUploading: Boolean = false,
    uploadProgress: Float? = null,
    connectionMode: ConnectionMode = ConnectionMode.AGENT,
    availableModels: List<String> = emptyList(),
    modelSizes: Map<String, Long> = emptyMap(),
    modelCatalog: Map<String, com.example.mylocalai.model.ModelCatalogInfo> = emptyMap(),
    availableMemoryBytes: Long? = null,
    isDetectingYolo: Boolean = false,
    selectedModel: String = "",
    isFetchingModels: Boolean = false,
    agentEngine: AgentEngine = AgentEngine.HERMES,
    hermesAvailable: Boolean = false,
    hermesModel: String = "",
    thinkEffort: String = "low",
    queuedCount: Int = 0,
    onInputTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
    onMacroClick: (String) -> Unit,
    onAttachFileClick: () -> Unit,
    onAttachImageClick: () -> Unit = {},
    pendingImageCount: Int = 0,
    onClearImages: () -> Unit = {},
    onDetectObjectsClick: () -> Unit = {},
    onVoiceClick: () -> Unit = {},
    onCommandPaletteClick: () -> Unit = {},
    onPlanClick: () -> Unit = {},
    onModeToggle: (ConnectionMode) -> Unit = {},
    onModelSelected: (String) -> Unit = {},
    onAgentEngineSelected: (AgentEngine) -> Unit = {},
    onThinkEffortSelected: (String) -> Unit = {},
    onQueueClick: () -> Unit = {},
    macros: List<MacroShortcut> = defaultMacroShortcuts,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var modelMenuOpen by remember { mutableStateOf(false) }
    var engineMenuOpen by remember { mutableStateOf(false) }
    var thinkMenuOpen by remember { mutableStateOf(false) }
    val isAgent = connectionMode == ConnectionMode.AGENT

    Surface(
        color = AppTokens.BgDeep,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = AppTokens.BorderSubtle)
            uploadProgress?.let { progress ->
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = AppTokens.Accent,
                    trackColor = AppTokens.SurfaceRaised,
                )
            }

            if (pendingImageCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.images_attached, pendingImageCount),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = AppMono),
                        color = AppTokens.Accent,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = if (isDetectingYolo) stringResource(R.string.detecting_yolo) else stringResource(R.string.detect_yolo),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(enabled = !isDetectingYolo && !isStreaming, onClick = onDetectObjectsClick)
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        color = if (isDetectingYolo || isStreaming) AppTokens.TextFaint else AppTokens.Accent,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Text(
                        stringResource(R.string.remove_image),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onClearImages)
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        color = AppTokens.Danger,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            if (!isStreaming && !isUploading && macros.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.macro_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.TextFaint,
                    )
                    Spacer(Modifier.width(8.dp))
                    macros.forEach { macro ->
                        MacroChip(macro = macro, onClick = { onMacroClick(macro.prompt) })
                        Spacer(Modifier.width(6.dp))
                    }
                }
            }

            val selectedCtx = modelCatalog[selectedModel]?.effectiveCtx?.takeIf { it > 0 }
            if (selectedCtx != null) {
                Text(
                    text = stringResource(R.string.context_window, selectedCtx),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = AppTokens.TextFaint,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                )
            }

            Surface(
                color = AppTokens.SurfaceBase,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AppTokens.BorderStrong.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputTextChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.input_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppTokens.TextFaint,
                            )
                        },
                        maxLines = 6,
                        minLines = 1,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = AppTokens.Accent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = { dispatchKeyboardSend(isStreaming, onSendClick, onStopClick) },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                    )

                    HorizontalDivider(color = AppTokens.BorderSubtle.copy(alpha = 0.7f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ComposerIcon(
                            icon = Icons.Default.AttachFile,
                            contentDescription = stringResource(R.string.cd_attach),
                            enabled = !isUploading && !isStreaming,
                            onClick = onAttachFileClick,
                            loading = isUploading,
                        )
                        ComposerIcon(
                            icon = Icons.Default.Image,
                            contentDescription = stringResource(R.string.attach_image),
                            enabled = !isUploading && !isStreaming,
                            onClick = onAttachImageClick,
                        )
                        ComposerIcon(
                            icon = Icons.Default.Mic,
                            contentDescription = stringResource(R.string.dictate),
                            enabled = !isStreaming && !isUploading,
                            onClick = onVoiceClick,
                        )
                        ComposerIcon(
                            icon = Icons.Default.Tune,
                            contentDescription = stringResource(R.string.plan_button),
                            enabled = inputText.isNotBlank() && !isStreaming,
                            onClick = onPlanClick,
                        )
                        ComposerIcon(
                            icon = Icons.Default.Terminal,
                            contentDescription = stringResource(R.string.palette_title),
                            onClick = onCommandPaletteClick,
                        )

                        Spacer(Modifier.weight(1f))

                        if (isStreaming) {
                            IconButton(
                                onClick = onStopClick,
                                modifier = Modifier.size(48.dp),
                                colors = IconButtonDefaults.iconButtonColors(containerColor = AppTokens.Danger),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = stringResource(R.string.cd_stop),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onSendClick,
                                enabled = inputText.isNotBlank() || pendingImageCount > 0,
                                modifier = Modifier.size(48.dp),
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = AppTokens.Accent,
                                    disabledContainerColor = AppTokens.SurfaceRaised,
                                    disabledContentColor = AppTokens.TextFaint,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = stringResource(R.string.cd_send),
                                    tint = if (inputText.isNotBlank() || pendingImageCount > 0) AppTokens.BgDeep else AppTokens.TextFaint,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {

                        if (queuedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AppTokens.Warning.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AppTokens.Warning.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { onQueueClick() },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$queuedCount",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                        color = AppTokens.Warning,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                        }

                        val selectedSizeGib = modelSizes[selectedModel]?.let { it / 1073741824.0 }
                        val freeGib = availableMemoryBytes?.let { it / 1073741824.0 }
                        if (selectedSizeGib != null && freeGib != null && selectedSizeGib >= 4.5 && freeGib < 1.2) {
                            Text(
                                text = stringResource(
                                    R.string.low_ram_model,
                                    selectedModel.substringBefore(":"),
                                    String.format("%.1f", selectedSizeGib),
                                    String.format("%.1f", freeGib),
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                color = AppTokens.Warning,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { modelMenuOpen = true },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = selectedModel.ifBlank { "Select model" }
                                            .let { com.example.mylocalai.util.ChatModelSelection.shortName(it) },
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                        color = if (selectedModel.isBlank()) AppTokens.Warning else AppTokens.TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 160.dp),
                                    )
                                    if (isFetchingModels) {
                                        Spacer(Modifier.width(4.dp))
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(10.dp),
                                            strokeWidth = 1.2.dp,
                                            color = AppTokens.Accent,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = AppTokens.TextFaint,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = modelMenuOpen,
                                onDismissRequest = { modelMenuOpen = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Model (${availableModels.size})", style = MaterialTheme.typography.labelSmall, color = AppTokens.TextFaint) },
                                    onClick = {},
                                    enabled = false,
                                )
                                if (availableModels.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No models loaded — open Settings and tap Refresh", style = MaterialTheme.typography.bodySmall) },
                                        onClick = { modelMenuOpen = false },
                                        enabled = false,
                                    )
                                }
                                for (model in availableModels) {
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = model,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = AppMono),
                                                    fontWeight = if (model == selectedModel) FontWeight.SemiBold else FontWeight.Normal,
                                                )
                                                val info = modelCatalog[model]
                                                val sizeBytes = info?.sizeBytes ?: modelSizes[model]
                                                if (sizeBytes != null && sizeBytes > 0) {
                                                    val sizeGib = sizeBytes / 1073741824.0
                                                    val freeGib = availableMemoryBytes?.let { it / 1073741824.0 }
                                                    val fit = when {
                                                        freeGib == null -> ""
                                                        sizeGib + 1.0 <= freeGib -> stringResource(R.string.model_fit_fits)
                                                        sizeGib <= freeGib -> stringResource(R.string.model_fit_tight)
                                                        else -> stringResource(R.string.model_fit_no_fit)
                                                    }
                                                    val ctx = info?.effectiveCtx?.takeIf { it > 0 }?.let { "${it / 1024}k ctx" }
                                                    val caps = info?.capabilities?.filter { it in setOf("tools", "thinking", "vision") }
                                                        ?.joinToString("+").orEmpty()
                                                    Text(
                                                        text = listOfNotNull(
                                                            String.format("%.1f GB", sizeGib),
                                                            ctx,
                                                            caps.ifBlank { null },
                                                            fit.ifBlank { null },
                                                        ).joinToString(" · "),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = AppTokens.TextMuted,
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            onModelSelected(model)
                                            modelMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(2.dp))

                        if (isAgent) {
                            Box {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (agentEngine == AgentEngine.HERMES && hermesAvailable) {
                                        AppTokens.Accent.copy(alpha = 0.14f)
                                    } else {
                                        AppTokens.SurfaceRaised
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (agentEngine == AgentEngine.HERMES && hermesAvailable) {
                                            AppTokens.Accent.copy(alpha = 0.25f)
                                        } else {
                                            AppTokens.BorderSubtle
                                        },
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable { engineMenuOpen = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (agentEngine == AgentEngine.HERMES) "Hermes" else "Bridge",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                            color = when {
                                                agentEngine == AgentEngine.HERMES && !hermesAvailable -> AppTokens.Warning
                                                agentEngine == AgentEngine.HERMES -> AppTokens.Accent
                                                else -> AppTokens.TextMuted
                                            },
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = AppTokens.TextFaint,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                DropdownMenu(expanded = engineMenuOpen, onDismissRequest = { engineMenuOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Engine (not the model)", style = MaterialTheme.typography.labelSmall, color = AppTokens.TextFaint) },
                                        onClick = {},
                                        enabled = false,
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = "Hermes Agent",
                                                    fontWeight = if (agentEngine == AgentEngine.HERMES) FontWeight.SemiBold else FontWeight.Normal,
                                                )
                                                Text(
                                                    text = hermesModel.ifBlank { "agent" } + if (hermesAvailable) " · available" else " · unavailable",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = AppTokens.TextMuted,
                                                )
                                            }
                                        },
                                        onClick = {
                                            onAgentEngineSelected(AgentEngine.HERMES)
                                            engineMenuOpen = false
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = "Bridge / Ollama",
                                                    fontWeight = if (agentEngine == AgentEngine.BRIDGE) FontWeight.SemiBold else FontWeight.Normal,
                                                )
                                                Text(
                                                    text = "Uses selected model + tools",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = AppTokens.TextMuted,
                                                )
                                            }
                                        },
                                        onClick = {
                                            onAgentEngineSelected(AgentEngine.BRIDGE)
                                            engineMenuOpen = false
                                        },
                                    )
                                }
                            }
                            Spacer(Modifier.width(2.dp))
                            Box {
                                val effortLabelRes = when (thinkEffort) {
                                    "auto" -> R.string.think_auto
                                    "low" -> R.string.think_low
                                    "medium" -> R.string.think_medium
                                    "high" -> R.string.think_high
                                    "off" -> R.string.think_off
                                    else -> R.string.think_effort_title
                                }
                                val effortCd = stringResource(
                                    R.string.cd_think_effort,
                                    stringResource(effortLabelRes),
                                )
                                val effortState = stringResource(effortLabelRes)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (thinkEffort == "high") AppTokens.Mauve.copy(alpha = 0.16f) else AppTokens.SurfaceRaised,
                                    border = BorderStroke(
                                        1.dp,
                                        if (thinkEffort == "high") AppTokens.Mauve.copy(alpha = 0.3f) else AppTokens.BorderSubtle,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .semantics {
                                            role = Role.Button
                                            contentDescription = effortCd
                                            stateDescription = effortState
                                        }
                                        .clickable { thinkMenuOpen = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "THINK:" + thinkEffort.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                            color = if (thinkEffort == "high") AppTokens.Mauve else AppTokens.TextMuted,
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = AppTokens.TextFaint,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                DropdownMenu(expanded = thinkMenuOpen, onDismissRequest = { thinkMenuOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.think_effort_title), style = MaterialTheme.typography.labelSmall, color = AppTokens.TextFaint) },
                                        onClick = {},
                                        enabled = false,
                                    )
                                    listOf("auto" to R.string.think_auto, "low" to R.string.think_low,
                                        "medium" to R.string.think_medium, "high" to R.string.think_high,
                                        "off" to R.string.think_off).forEach { (value, label) ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(label), fontWeight = if (thinkEffort == value) FontWeight.SemiBold else FontWeight.Normal) },
                                            onClick = {
                                                onThinkEffortSelected(value)
                                                thinkMenuOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isAgent) AppTokens.Accent.copy(alpha = 0.14f) else AppTokens.SurfaceRaised,
                            border = BorderStroke(
                                1.dp,
                                if (isAgent) AppTokens.Accent.copy(alpha = 0.25f) else AppTokens.BorderSubtle,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable {
                                    onModeToggle(if (isAgent) ConnectionMode.PURE_CHAT else ConnectionMode.AGENT)
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isAgent) Icons.Default.Bolt else Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    tint = if (isAgent) AppTokens.Accent else AppTokens.TextMuted,
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isAgent) stringResource(R.string.agent_mode_short)
                                    else stringResource(R.string.pure_chat_short),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                                    color = if (isAgent) AppTokens.Accent else AppTokens.TextMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.composer_hint),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                    color = AppTokens.TextFaint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (inputText.isNotEmpty()) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.composer_chars, inputText.length),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.TextFaint,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroChip(macro: MacroShortcut, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = AppTokens.SurfaceRaised,
        border = BorderStroke(1.dp, AppTokens.BorderSubtle),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = macro.icon,
                contentDescription = null,
                tint = AppTokens.AccentSoft,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = macro.label,
                style = MaterialTheme.typography.labelSmall,
                color = AppTokens.TextBase,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ComposerIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = Modifier.size(44.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 1.5.dp,
                color = AppTokens.Accent,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) AppTokens.TextMuted else AppTokens.TextDisabled,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
