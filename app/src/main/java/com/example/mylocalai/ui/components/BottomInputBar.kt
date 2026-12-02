package com.example.mylocalai.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mylocalai.R
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

data class MacroShortcut(
    val icon: String,
    val label: String,
    val prompt: String
)

val defaultMacroShortcuts = listOf(
    MacroShortcut("🔄", "Restart Ollama", "Run command: sudo systemctl restart ollama"),
    MacroShortcut("🐳", "Prune Docker", "Run command: docker system prune -f"),
    MacroShortcut("📊", "Check Disk", "Run command: df -h /"),
    MacroShortcut("🧹", "Clear Temp Files", "Run command: rm -rf ~/agent-bridge/tmp/*"),
    MacroShortcut("⚡", "Restart Agent Bridge", "Run command: sudo systemctl restart agent-bridge.service")
)

@Composable
fun BottomInputBar(
    inputText: String,
    isStreaming: Boolean,
    isUploading: Boolean = false,
    uploadProgress: Float? = null,
    onInputTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
    onMacroClick: (String) -> Unit,
    onAttachFileClick: () -> Unit,
    onAttachImageClick: () -> Unit = {},
    pendingImageCount: Int = 0,
    onClearImages: () -> Unit = {},
    onVoiceClick: () -> Unit = {},
    onCommandPaletteClick: () -> Unit = {},
    onPlanClick: () -> Unit = {},
    macros: List<MacroShortcut> = defaultMacroShortcuts,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Surface(
        color = AppTokens.BgDeep,
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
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
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.images_attached, pendingImageCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = AppTokens.Accent
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        stringResource(R.string.remove_image),
                        modifier = Modifier.clickable(onClick = onClearImages),
                        color = AppTokens.Danger,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            // One-tap macros (confirmed before any command runs).
            if (!isStreaming && !isUploading && macros.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onPlanClick, enabled = inputText.isNotBlank() && !isStreaming) {
                        Text("📋 " + stringResource(R.string.plan_button))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.macro_label).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = AppMono),
                        color = AppTokens.TextFaint
                    )
                    Spacer(Modifier.width(6.dp))
                    macros.forEach { macro ->
                        AssistChip(
                            onClick = { onMacroClick(macro.prompt) },
                            label = {
                                Text(
                                    "${macro.icon} ${macro.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                }
            }

            // Raised composer pane.
            Surface(
                color = AppTokens.SurfaceBase,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AppTokens.BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onAttachFileClick,
                        enabled = !isUploading && !isStreaming,
                        modifier = Modifier.size(36.dp),
                    ) {
                        if (isUploading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = AppTokens.Accent
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = stringResource(R.string.cd_attach),
                                tint = AppTokens.TextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = onAttachImageClick,
                        enabled = !isUploading && !isStreaming,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = stringResource(R.string.attach_image),
                            tint = AppTokens.TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    IconButton(
                        onClick = onVoiceClick,
                        enabled = !isStreaming && !isUploading,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = stringResource(R.string.dictate),
                            tint = AppTokens.TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    IconButton(
                        onClick = onCommandPaletteClick,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Default.Terminal,
                            contentDescription = stringResource(R.string.palette_title),
                            tint = AppTokens.TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputTextChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.input_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppTokens.TextFaint
                            )
                        },
                        maxLines = 5,
                        minLines = 1,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = AppTokens.Accent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSendClick() }),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(4.dp))

                    if (isStreaming) {
                        IconButton(
                            onClick = onStopClick,
                            modifier = Modifier.size(38.dp),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = AppTokens.Danger
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = stringResource(R.string.cd_stop),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onSendClick,
                            enabled = inputText.isNotBlank(),
                            modifier = Modifier.size(38.dp),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = AppTokens.Accent,
                                disabledContainerColor = AppTokens.SurfaceRaised
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.cd_send),
                                tint = if (inputText.isNotBlank()) AppTokens.BgDeep else AppTokens.TextFaint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 6.dp),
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
