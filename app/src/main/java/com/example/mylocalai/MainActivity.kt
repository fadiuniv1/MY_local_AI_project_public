package com.example.mylocalai

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import com.example.mylocalai.notification.NotificationTarget
import kotlinx.coroutines.flow.collect
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.core.view.WindowCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mylocalai.ui.ChatViewModel
import com.example.mylocalai.ui.components.BottomInputBar
import com.example.mylocalai.ui.components.defaultMacroShortcuts
import com.example.mylocalai.ui.components.ChatMessageItem
import com.example.mylocalai.ui.components.ChatQueueDialog
import com.example.mylocalai.ui.components.PlanDialog
import com.example.mylocalai.ui.components.PlanConfirmDialog
import com.example.mylocalai.ui.components.ReviewDialog
import com.example.mylocalai.ui.components.FileViewerDialog
import com.example.mylocalai.ui.components.ServerLogsDialog
import com.example.mylocalai.ui.components.SettingsDialog
import com.example.mylocalai.ui.components.SystemStatsDialog
import com.example.mylocalai.ui.components.TopAppBarComponent
import com.example.mylocalai.ui.components.WorkspaceEmptyState
import com.example.mylocalai.ui.components.RemoteFileExplorerDialog
import com.example.mylocalai.ui.components.BridgeToolsDialog
import com.example.mylocalai.ui.components.JobsDialog
import com.example.mylocalai.ui.components.BridgeAuditHistoryDialog
import com.example.mylocalai.ui.components.AgentNotesDialog
import com.example.mylocalai.ui.components.HealthDiagnosticsDialog
import com.example.mylocalai.model.DesktopRequest
import com.example.mylocalai.notification.AppVisibility
import com.example.mylocalai.ui.theme.MYLocalAITheme
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.mylocalai.R
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val appViewModel: ChatViewModel by lazy {
        ViewModelProvider(this)[ChatViewModel::class.java]
    }

    override fun attachBaseContext(newBase: android.content.Context?) {
        val base = newBase ?: return super.attachBaseContext(null)
        super.attachBaseContext(com.example.mylocalai.util.LocaleHelper.wrap(
            base, com.example.mylocalai.util.LocaleHelper.getLanguage(base)
        ))
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationTarget.setFrom(intent)
    }

    override fun onStart() {
        super.onStart()
        AppVisibility.isForeground = true
    }

    override fun onStop() {
        AppVisibility.isForeground = false
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        // Self-heal any stale connection badge without requiring a tap or navigation.
        appViewModel.onAppResumed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationTarget.setFrom(intent)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        enableEdgeToEdge()
        setContent {
            MYLocalAITheme {
                MainScreen()
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MainScreen(viewModel: ChatViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAboutDialog by remember { mutableStateOf<Boolean>(false) }

    var showCommandPalette by remember { mutableStateOf<Boolean>(false) }
    val haptics = LocalHapticFeedback.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var pendingCommand by remember { mutableStateOf<String?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showUbuntuMenu by remember { mutableStateOf(false) }

    fun dispatchNotificationTarget() {
        val (notificationSessionId, notificationTaskId, openJobs) = NotificationTarget.consume()
        if (!notificationSessionId.isNullOrBlank()) {
            viewModel.switchSession(notificationSessionId)
        } else if (!notificationTaskId.isNullOrBlank()) {
            // Tapping a task notification opens the chat that owns the task reply.
            viewModel.openTaskSession(notificationTaskId)
        }
        if (openJobs) viewModel.openJobs()
    }

    LaunchedEffect(Unit) {
        // Cold start: onCreate set the target before the collector existed.
        if (NotificationTarget.hasPending()) dispatchNotificationTarget()
        NotificationTarget.events.collect { dispatchNotificationTarget() }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingNotificationAction
        pendingNotificationAction = null
        if (!granted) Toast.makeText(context, context.getString(R.string.notif_off_notice), Toast.LENGTH_LONG).show()
        action?.invoke()
    }

    fun withCompletionNotifications(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pendingNotificationAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    fun submitPrompt(prompt: String) {
        if (prompt.trimStart().startsWith("Run command:", ignoreCase = true)) {
            pendingCommand = prompt
        } else {
            withCompletionNotifications {
                viewModel.updateInputText(prompt)
                viewModel.sendMessage()
            }
        }
    }

    val pairQrLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data ?: return@rememberLauncherForActivityResult
            val bridge = data.getStringExtra(com.example.mylocalai.ui.components.PairingScannerActivity.EXTRA_BRIDGE).orEmpty()
            val portal = data.getStringExtra(com.example.mylocalai.ui.components.PairingScannerActivity.EXTRA_PORTAL).orEmpty()
            val pure = data.getStringExtra(com.example.mylocalai.ui.components.PairingScannerActivity.EXTRA_PURE_CHAT).orEmpty()
            if (com.example.mylocalai.util.PairingQrParser.isAllowedUrl(bridge)) {
                viewModel.applyPairing(bridge, pure.ifBlank { bridge.replace(Regex(":\\d+$"), ":11434") }, portal)
            }
        }
    }
    val launchPairScanner = {
        pairQrLauncher.launch(Intent(context, com.example.mylocalai.ui.components.PairingScannerActivity::class.java).apply {
            putExtra(
                com.example.mylocalai.ui.components.PairingScannerActivity.EXTRA_INITIAL_BRIDGE,
                uiState.agentBaseUrl,
            )
        })
    }

    // System File Picker Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.uploadFile(it, context)
        }
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.addChatImage(it, context) } }
    val remoteUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.uploadToRemoteFolder(it, context) } }
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val current = viewModel.uiState.value.inputText
                viewModel.updateInputText(if (current.isBlank()) spoken else "$current $spoken")
            }
        }
    }
    val saveServerLogsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val logs = viewModel.uiState.value.serverLogs
        if (uri != null && logs != null) viewModel.saveServerLogs(uri, logs)
    }

    // Toast copy handler
    val handleCopyCode = { code: String ->
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Copied Content", code)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, context.getString(R.string.toast_copied), Toast.LENGTH_SHORT).show()
    }

    fun shareText(text: String) {
        if (text.isBlank()) return
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, context.getString(R.string.chip_share)))
        }.onFailure {
            Toast.makeText(context, context.getString(R.string.toast_no_share_app), Toast.LENGTH_SHORT).show()
        }
    }

    fun exportChat() {
        val stampFormat = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val zone = java.time.ZoneId.systemDefault()
        val text = uiState.messages.joinToString("\n\n") { msg ->
            val stamp = java.time.Instant.ofEpochMilli(msg.createdAt).atZone(zone).format(stampFormat)
            "[$stamp] ${msg.role.uppercase()}: ${msg.content}"
        }.ifBlank { "Empty chat" }
        shareText(text)
    }

    // Follow streaming output only while the reader is already near the bottom.
    // If they scroll up to inspect logs, new tokens must not yank them away.
    LaunchedEffect(
        uiState.messages.size,
        uiState.messages.lastOrNull()?.content?.length,
        uiState.messages.lastOrNull()?.thinking?.length,
        uiState.messages.lastOrNull()?.actionSummary?.length
    ) {
        if (uiState.messages.isNotEmpty()) {
            val visible = listState.layoutInfo.visibleItemsInfo
            val lastVisible = visible.lastOrNull()?.index ?: -1
            val nearBottom = lastVisible < 0 || lastVisible >= listState.layoutInfo.totalItemsCount - 2
            if (nearBottom) {
                listState.animateScrollToItem(uiState.messages.size - 1)
            }
        }
    }

    // Show error snackbar if error occurs
    val retryUploadLabel = stringResource(R.string.retry_upload)
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            val result = snackbarHostState.showSnackbar(msg, actionLabel = if (uiState.canRetryUpload) retryUploadLabel else null)
            if (result == androidx.compose.material3.SnackbarResult.ActionPerformed && uiState.canRetryUpload) viewModel.retryLastUpload()
            viewModel.clearErrorMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = com.example.mylocalai.ui.theme.AppTokens.BgDeep,
                drawerContentColor = com.example.mylocalai.ui.theme.AppTokens.TextBase,
                drawerShape = androidx.compose.foundation.shape.RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp),
            ) {
                com.example.mylocalai.ui.components.SessionDrawer(
                    sessions = uiState.sessions,
                    selectedSessionId = uiState.sessionId,
                    sessionTaskInfo = uiState.sessionTaskInfo,
                    searchQuery = uiState.sessionSearchQuery,
                    isConnected = uiState.isConnected,
                    onSearchChange = viewModel::updateSessionSearch,
                    onNewChat = {
                        viewModel.createNewSession()
                        coroutineScope.launch { drawerState.close() }
                    },
                    onOpenPc = {
                        showUbuntuMenu = true
                        coroutineScope.launch { drawerState.close() }
                    },
                    onSelectSession = { sessionId ->
                        viewModel.switchSession(sessionId)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onDeleteSession = { sessionId -> viewModel.deleteSession(sessionId) },
                    onRenameSession = { sessionId, title -> viewModel.renameSession(sessionId, title) },
                    onTogglePinSession = { sessionId -> viewModel.togglePinSession(sessionId) },
                )
            }
        }
    ) {
    Scaffold(
        contentWindowInsets = WindowInsets.systemBars,
        topBar = {
            TopAppBarComponent(
                isConnected = uiState.isConnected,
                isFetchingModels = uiState.isFetchingModels,
                currentTaskGoal = uiState.sessionTaskInfo[uiState.sessionId]?.goal,
                sessionTitle = uiState.sessions.firstOrNull { it.sessionId == uiState.sessionId }?.title,
                runningJobCount = uiState.runningJobCount,
                queuedJobCount = uiState.queuedJobCount,
                lastCommandCenterSyncAt = uiState.lastCommandCenterSyncAt,
                onNewChatClick = { viewModel.createNewSession() },
                onStatsClick = { viewModel.openSystemStats() },
                onLogsClick = { viewModel.openServerLogs() },
                onSettingsClick = { viewModel.openSettings() },
                onAboutClick = { showAboutDialog = true },
                onCommandPaletteClick = { showCommandPalette = true },
                onRetryConnection = { viewModel.refreshServerCapabilities() },
                onRefreshModels = { viewModel.refreshServerCapabilities() },
                onExportChat = { exportChat() },
                onNavigationClick = { coroutineScope.launch { drawerState.open() } },
                onClearConversationClick = { viewModel.requestClearCurrentConversation() },
                onClearAllChatsClick = { viewModel.requestClearAllChats() },
            )
        },
        bottomBar = {
            BottomInputBar(
                inputText = uiState.inputText,
                isStreaming = uiState.isStreaming,
                isUploading = uiState.isUploading,
                uploadProgress = uiState.uploadProgress,
                connectionMode = uiState.connectionMode,
                availableModels = uiState.availableModels,
                selectedModel = uiState.selectedModel,
                isFetchingModels = uiState.isFetchingModels,
                agentEngine = uiState.agentEngine,
                hermesAvailable = uiState.hermesAvailable,
                hermesModel = uiState.hermesModel,
                thinkEffort = uiState.thinkEffort,
                queuedCount = uiState.queuedCount,
                modelSizes = uiState.modelSizes,
                modelCatalog = uiState.modelCatalog,
                availableMemoryBytes = uiState.serverHealthMetrics?.availableMemoryBytes,
                isDetectingYolo = uiState.isDetectingYolo,
                onInputTextChange = { viewModel.updateInputText(it) },
                onSendClick = {
                    focusManager.clearFocus()
                    submitPrompt(uiState.inputText)
                },
                onStopClick = { viewModel.stopStreaming() },
                onMacroClick = { prompt ->
                    focusManager.clearFocus()
                    // Macros that run commands still require the same approval as typed commands.
                    if (prompt.trimStart().startsWith("Run command:", ignoreCase = true)) {
                        pendingCommand = prompt
                    } else {
                        submitPrompt(prompt)
                    }
                },
                onAttachFileClick = { filePickerLauncher.launch("*/*") },
                onAttachImageClick = { imagePickerLauncher.launch("image/*") },
                pendingImageCount = uiState.pendingChatImages.size,
                onClearImages = viewModel::clearChatImages,
                onDetectObjectsClick = { viewModel.detectAttachedImagesWithYolo() },
                onCommandPaletteClick = {
                    focusManager.clearFocus()
                    showCommandPalette = true
                },
                onPlanClick = {
                    focusManager.clearFocus()
                    viewModel.requestPlan(uiState.inputText)
                },
                onVoiceClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a command")
                    }
                    runCatching { speechLauncher.launch(intent) }
                        .onFailure { Toast.makeText(context, context.getString(R.string.toast_speech_unavailable), Toast.LENGTH_SHORT).show() }
                },
                onModeToggle = { viewModel.setConnectionMode(it) },
                onModelSelected = { viewModel.selectModel(it) },
                onAgentEngineSelected = { viewModel.selectAgentEngine(it) },
                onThinkEffortSelected = { viewModel.selectThinkEffort(it) },
                onQueueClick = { viewModel.openQueueDialog() },
                modifier = Modifier,
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isCheckingConnection || uiState.isAwaitingNetwork ||
                (!uiState.isConnected && uiState.isStreaming)) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(
                        text = stringResource(
                            when {
                                uiState.isCheckingConnection -> R.string.connection_checking
                                uiState.isAwaitingNetwork -> R.string.reconnect_banner
                                else -> R.string.connection_reconnecting
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.refreshServerCapabilities() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            if (uiState.isDownloadingRemoteFile ||
                uiState.fileDownloadMessage != null ||
                uiState.fileDownloadError != null
            ) {
                val isError = uiState.fileDownloadError != null
                Surface(
                    color = if (isError) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !uiState.isDownloadingRemoteFile) {
                            viewModel.clearFileDownloadStatus()
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        val statusIcon = when {
                            uiState.isDownloadingRemoteFile -> Icons.Default.ArrowDownward
                            isError -> Icons.Default.WarningAmber
                            else -> Icons.Default.CheckCircle
                        }
                        Icon(statusIcon, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                uiState.isDownloadingRemoteFile -> "Downloading ${uiState.downloadingFileName ?: "file"}…"
                                isError -> uiState.fileDownloadError.orEmpty()
                                else -> uiState.fileDownloadMessage.orEmpty()
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isError) MaterialTheme.colorScheme.onErrorContainer
                                    else MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            val health = uiState.serverHealthMetrics
            val lowMemory = health?.availableMemoryBytes?.let { it < 1_288_490_188L } == true
            val stuck = (health?.staleTaskHeartbeats ?: 0) > 0
            if (lowMemory || stuck) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                        .clickable { viewModel.openSystemStats() }
                ) {
                    val lowRamText = stringResource(R.string.low_ram)
                    val stuckText = stringResource(R.string.stuck_worker)
                    val detailsText = stringResource(R.string.health_warning, "")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = buildString {
                                if (lowMemory) append(lowRamText)
                                if (lowMemory && stuck) append(" · ")
                                if (stuck) append(stuckText)
                                append(detailsText)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            if (uiState.messages.isEmpty()) {
                WorkspaceEmptyState(
                    connectionMode = uiState.connectionMode,
                    isConnected = uiState.isConnected,
                    onSuggestionClick = { prompt ->
                        viewModel.updateInputText(prompt)
                    },
                    onOpenFilesClick = { viewModel.openRemoteFiles() },
                    onOpenStatsClick = { viewModel.openSystemStats() },
                    onOpenPaletteClick = { showCommandPalette = true },
                    onOpenSettingsClick = { viewModel.openSettings() },
                    onScanPairQr = launchPairScanner,
                    onContinueTask = { viewModel.continueLastTask() },
                    canContinueTask = uiState.sessionTaskInfo[uiState.sessionId]?.goal?.isNotBlank() == true
                )
            } else {
                // Collapse identical prompts that produced only a no-op reply into one bubble.
                val displayMessages = remember(uiState.messages) {
                    val out = mutableListOf<com.example.mylocalai.model.ChatMessage>()
                    var repeated = 0
                    var lastUserText = ""
                    for (message in uiState.messages) {
                        if (message.role == "user") {
                            if (message.content.trim() == lastUserText && lastUserText.isNotBlank()) {
                                repeated += 1
                                continue
                            }
                            repeated = 0
                            lastUserText = message.content.trim()
                            out.add(message)
                        } else {
                            val noop = message.content.contains("No PC changes were made", ignoreCase = true)
                            if (repeated > 0 && noop) {
                                val index = out.lastIndex
                                if (index >= 0 && out[index].role == "assistant") {
                                    out[index] = out[index].copy(
                                        content = out[index].content +
                                            "\n\n[Repeated $repeated more time(s) without changes]"
                                    )
                                }
                                repeated = 0
                                continue
                            }
                            out.add(message)
                        }
                    }
                    out
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(
                        items = displayMessages,
                        key = { _, message -> message.id }
                    ) { index, message ->
                        // Day divider whenever the calendar day changes.
                        if (index == 0 || com.example.mylocalai.ui.components.chatDayLabel(message.createdAt) !=
                            com.example.mylocalai.ui.components.chatDayLabel(displayMessages[index - 1].createdAt)
                        ) {
                            com.example.mylocalai.ui.components.ChatDateSeparator(epochMillis = message.createdAt)
                        }
                        ChatMessageItem(
                            message = message,
                            onCopyCode = handleCopyCode,
                            onRunCode = { submitPrompt(it) },
                            onResendPrompt = { viewModel.updateInputText(it) },
                            terminalTheme = uiState.terminalTheme,
                            modelName = uiState.selectedModel,
                            effectiveCtx = uiState.modelCatalog[uiState.selectedModel]?.effectiveCtx ?: 8192,
                            thinkOpen = uiState.thinkOpen,
                            onToggleThinking = { messageId ->
                                viewModel.toggleThinkingExpanded(messageId)
                            },
                            onToggleAction = { messageId ->
                                viewModel.toggleActionExpanded(messageId)
                            },
                            onFileClick = { filePath ->
                                viewModel.openFileViewer(filePath)
                            },
                            onOpenInBrowser = { filePath ->
                                viewModel.openFileOnPc(filePath)
                            },
                            onRetryClick = {
                                viewModel.retryLastMessage()
                            },
                            onRetryStrongClick = { messageId ->
                                viewModel.retryOnStrong(messageId)
                            },
                            onDeepRetryClick = {
                                viewModel.retryWithHighReasoning(message.id)
                            },
                            onDeleteClick = { messageId ->
                                viewModel.deleteChatMessage(messageId)
                            },
                            onReviewClick = {
                                viewModel.reviewSessionFiles()
                            },
                            onUndoWrite = { path, previous ->
                                viewModel.undoFileWrite(path, previous)
                            },
                            onDiagnoseClick = viewModel::askAgentToDiagnose,
                            onCopyClick = { handleCopyCode(it) },
                            onShareMessage = { shareText(it) },
                            onRegenerateClick = { viewModel.regenerateLastAssistant() },
                            onEditClick = { viewModel.updateInputText(it) }
                        )
                    }
                }
            }
            JumpToLatestFab(
                visible = uiState.messages.isNotEmpty() && listState.canScrollForward,
                onClick = {
                    coroutineScope.launch {
                        listState.animateScrollToItem((listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp),
            )
        }
        }
    }
    }

    if (uiState.showPlanDialog) {
        PlanDialog(
            plan = uiState.planPreview,
            onUsePlan = { viewModel.approvePlanAndSend() },
            onDismiss = { viewModel.closePlanDialog() }
        )
    }

    if (uiState.showPlanConfirmDialog) {
        PlanConfirmDialog(
            prompt = uiState.planConfirmPrompt,
            onSend = { viewModel.confirmPlanSend() },
            onEdit = { viewModel.editPlan() },
            onDismiss = { viewModel.cancelPlanConfirmation() }
        )
    }

    if (uiState.showReviewDialog) {
        ReviewDialog(
            findings = uiState.reviewFindings,
            onDismiss = { viewModel.closeReviewDialog() }
        )
    }

    // Settings Dialog
    if (showCommandPalette) {

        com.example.mylocalai.ui.components.CommandPalette(

            onDismiss = { showCommandPalette = false },

            onNewChat = { viewModel.createNewSession() },

            onClearQueue = { viewModel.clearQueue() },

            onRefreshModels = { viewModel.refreshServerCapabilities() },

            onExportChat = { exportChat() },            onOpenJobs = { viewModel.openJobs() },

            onOpenSettings = { viewModel.openSettings() },

            onOpenAbout = { showAboutDialog = true },

            onOpenFiles = { viewModel.openRemoteFiles() },

            onOpenStats = { viewModel.openSystemStats() },

            onOpenLogs = { viewModel.openServerLogs() },

            onOpenQueue = { viewModel.openQueueDialog() },

            onOpenBridgeTools = { viewModel.openBridgeTools() },

            onOpenAudit = { viewModel.openAuditHistory() },

            agentEngine = uiState.agentEngine,

            onAgentEngineSelected = { viewModel.selectAgentEngine(it) },

            onStopAgent = {
                uiState.lastChatJobId?.let { viewModel.cancelAgentChatJobById(it) }
                viewModel.stopStreaming()
            },

            onClearConversation = { viewModel.requestClearCurrentConversation() },

            onClearAllChats = { viewModel.requestClearAllChats() },

            onClearServerConversations = { viewModel.requestClearServerConversations() },

            onDeleteCurrentChat = { viewModel.deleteSession(uiState.sessionId) },

        )

    }



    if (showAboutDialog) {
        com.example.mylocalai.ui.components.AboutDialog(
            onDismiss = { showAboutDialog = false },
            agentBaseUrl = uiState.agentBaseUrl,
        )
    }

    if (uiState.showSettingsDialog) {
        SettingsDialog(
            currentMode = uiState.connectionMode,
            currentAgentUrl = uiState.agentBaseUrl,
            currentPureChatUrl = uiState.pureChatBaseUrl,
            currentCommandCenterUrl = uiState.commandCenterUrl,
            currentSystemPrompt = uiState.systemPrompt,
            currentModel = uiState.selectedModel,
            currentTerminalTheme = uiState.terminalTheme,
            availableModels = uiState.availableModels,
            forceLegacyChat = uiState.forceLegacyChat,
            onForceLegacyChatChange = { viewModel.setForceLegacyChat(it) },
            delegateLongWork = uiState.delegateLongWork,
            onDelegateLongWorkChange = { viewModel.setDelegateLongWork(it) },
            notifyReplies = uiState.notifyReplies,
            onNotifyRepliesChange = { viewModel.setNotificationPrefs(it, uiState.notifyDownloads, uiState.notifyTasks) },
            notifyDownloads = uiState.notifyDownloads,
            onNotifyDownloadsChange = { viewModel.setNotificationPrefs(uiState.notifyReplies, it, uiState.notifyTasks) },
            notifyTasks = uiState.notifyTasks,
            onNotifyTasksChange = { viewModel.setNotificationPrefs(uiState.notifyReplies, uiState.notifyDownloads, it) },
            allowedTools = uiState.allowedTools,
            onToolAllowedChange = { name, allowed -> viewModel.setToolAllowed(name, allowed) },
            language = uiState.language,
            onLanguageChange = { code ->
                viewModel.setLanguage(code)
                (context as? android.app.Activity)?.recreate()
            },
            onRefreshModels = { viewModel.refreshServerCapabilities() },
            onDismiss = { viewModel.closeSettings() },
            onOpenAbout = {
                viewModel.closeSettings()
                showAboutDialog = true
            },
            onCommandCenterUrlSave = { viewModel.saveCommandCenterUrl(it) },
            onScanPairQr = launchPairScanner,
            onSave = { mode, agentUrl, pureChatUrl, systemPrompt, model, terminalTheme ->
                viewModel.saveSettings(mode, agentUrl, pureChatUrl, systemPrompt, model, terminalTheme)
            }
        )
    }

    pendingCommand?.let { prompt ->
        AlertDialog(
            onDismissRequest = { pendingCommand = null },
            title = { Text(stringResource(R.string.dialog_approve_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.dialog_approve_text))
                    Text(
                        prompt.removePrefix("Run command:").trim(),
                        modifier = Modifier.padding(top = 10.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingCommand = null
                    val command = prompt.substringAfter("Run command:", "").trim()
                    withCompletionNotifications { viewModel.runDirectCommand(command) }
                }) { Text(stringResource(R.string.dialog_approve_run)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingCommand = null }) { Text(stringResource(R.string.dialog_cancel)) }
            }
        )
    }

    if (uiState.showBridgeToolsDialog) {
        BridgeToolsDialog(
            busy = uiState.bridgeToolsBusy || uiState.isStreaming || uiState.isStartingJob,
            result = uiState.bridgeToolsResult,
            onDirectCommand = { command ->
                focusManager.clearFocus()
                withCompletionNotifications { viewModel.runDirectCommand(command, timeoutSeconds = 600) }
            },
            onBackgroundCommand = { command ->
                focusManager.clearFocus()
                withCompletionNotifications { viewModel.startBackgroundCommand(command) }
            },
            onSearch = viewModel::searchWeb,
            onProcesses = viewModel::fetchProcesses,
            onService = viewModel::operateService,
            onPackage = { action, packageName ->
                val operation = { viewModel.operatePackage(action, packageName) }
                if (action in setOf("install", "remove", "update-index", "upgrade")) withCompletionNotifications(operation)
                else operation()
            },
            onSchedule = { action, schedule, value ->
                viewModel.operateSchedule(
                    if (action == "cancel") com.example.mylocalai.model.ScheduleRequest(action = action, unit = value)
                    else com.example.mylocalai.model.ScheduleRequest(action = action, schedule = schedule, command = value)
                )
            },
            onApps = viewModel::queryApps,
            onLaunchApp = viewModel::launchRemoteApp,
            onDesktop = viewModel::desktopAction,
            onDesktopDiagnostics = viewModel::fetchDesktopDiagnostics,
            onHealth = viewModel::openHealthDiagnostics,
            onLogs = viewModel::fetchBridgeLogs,
            onTags = viewModel::fetchModelTags,
            onOpenJobs = { withCompletionNotifications { viewModel.openJobs() } },
            onDismiss = viewModel::closeBridgeTools
        )
    }

    if (uiState.showJobsDialog) {
        JobsDialog(
            jobs = uiState.jobs,
            loading = uiState.jobsLoading,
            error = uiState.jobsError,
            onCancel = viewModel::cancelBackgroundJob,
            retryableCommand = uiState.retryableJobCommand,
            retrySecondsRemaining = uiState.jobRetrySecondsRemaining,
            retryDelaySeconds = uiState.jobRetryDelaySeconds,
            onRetryAfterDelay = viewModel::retryQueuedJobAfterDelay,
            onCancelRetry = viewModel::cancelQueuedJobRetry,
            onDismiss = viewModel::closeJobs
        )
    }

    if (uiState.showAuditHistoryDialog) {
        BridgeAuditHistoryDialog(
            entries = uiState.bridgeAuditEntries,
            onClear = viewModel::clearAuditHistory,
            onDismiss = viewModel::closeAuditHistory,
        )
    }

    if (uiState.showRemoteFilesDialog) {
        RemoteFileExplorerDialog(
            path = uiState.remoteFilesPath,
            entries = uiState.remoteFiles,
            isLoading = uiState.isLoadingRemoteFiles,
            error = uiState.remoteFilesError,
            truncated = uiState.remoteFilesTruncated,
            elevated = uiState.remoteFilesElevated,
            asRoot = uiState.remoteFilesAsRoot,
            onNavigateTo = { viewModel.refreshRemoteFiles(it) },
            onNavigateUp = { viewModel.navigateRemoteFilesUp() },
            onRefresh = { viewModel.refreshRemoteFiles() },
            onEntryClick = { viewModel.openRemoteFile(it) },
            onDownloadClick = { viewModel.downloadRemoteFileToPhone(it.path, asRoot = uiState.remoteFilesAsRoot) },
            onUploadClick = { remoteUploadLauncher.launch("*/*") },
            onCopyClick = { viewModel.transferRemoteFile(it.path, uiState.remoteFilesPath, "copy") },
            onMoveClick = { viewModel.transferRemoteFile(it.path, uiState.remoteFilesPath, "move") },
            onDeleteClick = { viewModel.deleteFile(it.path, asRoot = uiState.remoteFilesAsRoot) },
            onToggleRoot = { viewModel.setRemoteFilesAsRoot(it) },
            onDismiss = { viewModel.closeRemoteFiles() }
        )
    }

    if (uiState.showQueueDialog) {
        ChatQueueDialog(
            items = uiState.queuedPrompts,
            onMoveUp = { viewModel.moveQueuedPrompt(it, -1) },
            onMoveDown = { viewModel.moveQueuedPrompt(it, 1) },
            onCancel = { viewModel.cancelQueuedPrompt(it) },
            onDismiss = { viewModel.closeQueueDialog() },
            onClearQueue = { viewModel.clearQueue() },
        )
    }

    // System Stats Dialog
    if (uiState.showStatsDialog) {
        SystemStatsDialog(
            stats = uiState.systemStats,
            isLoading = uiState.isFetchingStats,
            serverMetrics = uiState.serverHealthMetrics,
            serverMetricsLoading = uiState.serverMetricsLoading,
            serverMetricsError = uiState.serverMetricsError,
            activeChatJobElapsedSeconds = uiState.activeChatJobElapsedSeconds,
            tasks = uiState.softwareTasks,
            onRefresh = { viewModel.fetchSystemStats(); viewModel.fetchServerMetrics() },
            onViewServerLogs = { viewModel.openServerLogs() },
            onDismiss = { viewModel.closeSystemStats() }
        )
    }

    // Server Logs Dialog
    if (uiState.showServerLogsDialog) {
        ServerLogsDialog(
            logs = uiState.serverLogs,
            isLoading = uiState.isFetchingLogs,
            error = uiState.serverLogsError,
            onRefresh = { viewModel.fetchServerLogs() },
            onCopyLogs = handleCopyCode,
            saveMessage = uiState.serverLogsSaveMessage,
            saveError = uiState.serverLogsSaveError,
            onSaveLogs = {
                val timestamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US).format(java.util.Date())
                saveServerLogsLauncher.launch("agent-bridge-logs-$timestamp.txt")
            },
            onDismiss = { viewModel.closeServerLogs() }
        )
    }

    // File Preview & Delete Dialog
    uiState.filePreviewState?.let { previewState ->
        FileViewerDialog(
            previewState = previewState,
            onDownloadClick = { path ->
                viewModel.downloadRemoteFileToPhone(path, asRoot = uiState.remoteFilesAsRoot)
            },
            onCopyContent = handleCopyCode,
            onDeleteFile = { filePath ->
                viewModel.deleteFile(filePath)
            },
            onRetryDownload = viewModel::retryFileDownload,
            onAskAboutImage = viewModel::askAboutScreenshot,
            onDismiss = { viewModel.closeFileViewer() }
        )
    }

    if (uiState.showAgentNotesDialog) {
        AgentNotesDialog(
            notes = uiState.agentNotes,
            loading = uiState.notesLoading,
            posting = uiState.notesPosting,
            error = uiState.notesError,
            draft = uiState.notesDraft,
            onDraftChange = viewModel::updateNotesDraft,
            onSync = viewModel::syncAgentNotes,
            onPost = viewModel::postAgentNote,
            onDismiss = viewModel::closeAgentNotes
        )
    }

    if (uiState.showHealthDialog) {
        HealthDiagnosticsDialog(
            loading = uiState.healthLoading,
            result = uiState.healthResult,
            error = uiState.healthError,
            stats = uiState.systemStats,
            selectedModel = uiState.selectedModel,
            agentBaseUrl = uiState.agentBaseUrl,
            commandCenterUrl = uiState.commandCenterUrl,
            lastCommandCenterSyncAt = uiState.lastCommandCenterSyncAt,
            availableModels = uiState.availableModels,
            runningJobCount = uiState.runningJobCount,
            queuedJobCount = uiState.queuedJobCount,
            lastRequestId = uiState.lastChatJobId,
            lastChatDebug = uiState.lastChatDebug,
            onPushToCommandCenter = { viewModel.pushCurrentChatToCommandCenter() },
            onPullFromCommandCenter = { viewModel.pullFromCommandCenter() },
            onRefresh = {
                viewModel.fetchHealth()
                viewModel.fetchSystemStats()
            },
            onDismiss = viewModel::closeHealthDiagnostics
        )
    }

    // Clear conversation confirmation dialog
    if (uiState.showClearConversationDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClearConversationDialog,
            title = { Text(stringResource(R.string.clear_conversation)) },
            text = { Text(stringResource(R.string.clear_conv_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissClearConversationDialog()
                    viewModel.clearCurrentConversation()
                }) { Text(stringResource(R.string.action_clear)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissClearConversationDialog) { Text("Cancel") }
            }
        )
    }

    // Clear all chats confirmation dialog
    if (uiState.showClearAllChatsDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClearAllChatsDialog,
            title = { Text(stringResource(R.string.clear_all_chats)) },
            text = { Text(stringResource(R.string.clear_all_message)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissClearAllChatsDialog()
                    viewModel.clearAllChats()
                }) { Text(stringResource(R.string.clear_all)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissClearAllChatsDialog) { Text("Cancel") }
            }
        )
    }

    // Clear server conversations confirmation dialog
    if (uiState.showClearServerConversationsDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClearServerConversationsDialog,
            title = { Text("Clear server conversations") },
            text = {
                Text(
                    "Delete all past conversations from the server (bridge history and Command Center chat store) and clear local chats on this device? Running jobs are not deleted."
                        + (uiState.clearServerPreview?.let { "\n\n$it" } ?: "")
                )
            },
            confirmButton = {
                TextButton(
                    enabled = uiState.clearServerPreview?.startsWith("Checking") != true,
                    onClick = {
                        viewModel.dismissClearServerConversationsDialog()
                        viewModel.clearAllServerConversations()
                    }
                ) { Text("Clear server") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissClearServerConversationsDialog) { Text("Cancel") }
            }
        )
    }

    // Clear chat error / retry dialog
    val clearError = uiState.clearChatError
    if (clearError != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissClearChatError,
            title = { Text(stringResource(R.string.clear_failed)) },
            text = { Text(clearError) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dismissClearChatError()
                    if (uiState.failedClearSessionIds.isNotEmpty()) {
                        viewModel.retryClearFailedChats()
                    } else {
                        viewModel.retryClearCurrentConversation()
                    }
                }) { Text(stringResource(R.string.retry)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissClearChatError) { Text(stringResource(R.string.dismiss)) }
            }
        )
    }

    if (showUbuntuMenu) {
        AlertDialog(
            onDismissRequest = { showUbuntuMenu = false },
            title = { Text(stringResource(R.string.ubuntu_pc_subtitle)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.openRemoteFiles()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.browse_whole_pc)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.openBridgeTools()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.drawer_bridge_tools)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        withCompletionNotifications { viewModel.openJobs() }
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.drawer_background_jobs)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.openAuditHistory()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.drawer_action_history)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.openAgentNotes()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.drawer_sync_notes)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.openSystemStats()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.drawer_system_stats)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.openServerLogs()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.drawer_server_logs)) }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Text(stringResource(R.string.drawer_quick_commands), style = MaterialTheme.typography.labelMedium)
                    defaultMacroShortcuts.forEach { macro ->
                        TextButton(onClick = {
                            showUbuntuMenu = false
                            submitPrompt(macro.prompt)
                        }, modifier = Modifier.fillMaxWidth()) { Text("${macro.icon} ${macro.label}") }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.requestClearCurrentConversation()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.clear_conversation)) }
                    TextButton(onClick = {
                        showUbuntuMenu = false
                        viewModel.requestClearAllChats()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.clear_all_chats)) }
                }
            },
            confirmButton = { TextButton(onClick = { showUbuntuMenu = false }) { Text("Close") } }
        )
    }
}

/**
 * Floating affordance shown when the reader has scrolled away from the newest
 * output. Kept in its own composable so the animation overload is resolved at
 * top level instead of picking up the enclosing ColumnScope receiver.
 */
@Composable
private fun JumpToLatestFab(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        SmallFloatingActionButton(
            onClick = onClick,
            containerColor = com.example.mylocalai.ui.theme.AppTokens.SurfaceOverlay,
            contentColor = com.example.mylocalai.ui.theme.AppTokens.Accent,
        ) {
            Icon(
                imageVector = Icons.Default.ArrowDownward,
                contentDescription = stringResource(R.string.jump_to_latest),
            )
        }
    }
}
