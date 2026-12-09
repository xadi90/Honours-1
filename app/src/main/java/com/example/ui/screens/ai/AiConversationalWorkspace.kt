package com.example.ui.screens.ai

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.core.ParsedDocumentAttachment
import com.example.core.PdfUtils
import com.example.data.model.AiAssistantMode
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import com.example.data.model.AiModelCatalog
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.AiResponseStyle
import com.example.ui.components.AiChatMarkdownRenderer
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.SoftGlassBackdrop
import com.example.ui.components.SoftGlassSurface
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiConversationalWorkspace(
    conversations: List<AiConversation>,
    activeConversationId: String?,
    activeMessages: List<AiMessage>,
    streamingText: String,
    isStreaming: Boolean,
    chatError: String?,
    isOnline: Boolean,
    remoteConfig: AiRemoteConfig,
    aiQuotaState: AiQuotaState,
    selectedModelId: String,
    selectedResponseStyle: AiResponseStyle,
    aiMemoryEnabled: Boolean,
    aiMemoryNotes: String,
    customInstructions: String,
    attachedImages: List<Bitmap>,
    attachedDocuments: List<ParsedDocumentAttachment>,
    isParsingDocument: Boolean,
    initialPrompt: String = "",
    onBackClick: (() -> Unit)? = null,
    onSwitchToStructuredExam: (() -> Unit)? = null,
    onOpenBrainStudio: ((String) -> Unit)? = null,
    onSelectConversation: (String?) -> Unit,
    onRenameConversation: (String, String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onSelectResponseStyle: (AiResponseStyle) -> Unit,
    onToggleMemory: (Boolean) -> Unit,
    onSaveCustomInstructions: (String) -> Unit,
    onAttachImages: (List<Bitmap>) -> Unit,
    onClearImages: () -> Unit,
    onAttachDocumentUri: (Uri) -> Unit,
    onRemoveDocument: (String) -> Unit,
    onSendMessage: (prompt: String, mode: AiAssistantMode) -> Unit,
    onStopGeneration: () -> Unit,
    onEditAndResend: (message: AiMessage, newText: String, mode: AiAssistantMode) -> Unit,
    onOpenBuyLimit: () -> Unit,
    onDeleteMessage: (AiMessage) -> Unit = {},
    onRegenerateMessage: ((assistantMessage: AiMessage, userPrompt: String, mode: AiAssistantMode) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val (ttsReady, speakText) = rememberTtsSpeaker()

    var inputText by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    var selectedMode by remember { mutableStateOf(AiAssistantMode.GENERAL_ASSISTANT) }
    var showModelMenu by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showPreferencesSheet by remember { mutableStateOf(false) }
    var editingMessage by remember { mutableStateOf<AiMessage?>(null) }
    var editingText by remember { mutableStateOf("") }
    var cameraFileUri by remember { mutableStateOf<Uri?>(null) }

    val voiceController = rememberVoiceDictationController { spoken ->
        inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = PdfUtils.decodeScaledBitmap(context, uri)
                if (bmp != null) onAttachImages(attachedImages + bmp)
            }
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAttachDocumentUri(uri)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = cameraFileUri
        if (success && uri != null) {
            scope.launch {
                val bmp = PdfUtils.decodeScaledBitmap(context, uri)
                if (bmp != null) onAttachImages(attachedImages + bmp)
            }
        }
    }

    val launchCameraCapture = {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "ai_chat_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraFileUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCameraCapture()
        else Toast.makeText(context, "Camera permission needed to capture photos.", Toast.LENGTH_SHORT).show()
    }

    val availableModels = remember(remoteConfig) {
        AiModelCatalog.allAvailableModels(remoteConfig)
    }
    val activeModelSpec = remember(availableModels, selectedModelId) {
        availableModels.firstOrNull { it.id == selectedModelId } ?: availableModels.first()
    }

    LaunchedEffect(activeMessages.size, streamingText) {
        if (activeMessages.isNotEmpty()) {
            listState.animateScrollToItem(activeMessages.lastIndex)
        }
    }

    SoftGlassBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Soft Glass Top Bar with Model Selector + New Chat + History + Preferences
            SoftGlassSurface(
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                elevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (onBackClick != null) {
                                IconButton(
                                    onClick = onBackClick,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                            Box {
                                Surface(
                                    onClick = { if (remoteConfig.allowUserModelSwitch) showModelMenu = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                    modifier = Modifier.testTag("ai_model_selector_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Text(
                                                text = activeModelSpec.displayName,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${selectedMode.titleEn} • ${aiQuotaState.remainingCredits} left",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                        if (remoteConfig.allowUserModelSwitch) {
                                            Icon(
                                                Icons.Default.KeyboardArrowDown,
                                                contentDescription = "Choose AI model",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                DropdownMenu(
                                    expanded = showModelMenu,
                                    onDismissRequest = { showModelMenu = false }
                                ) {
                                    availableModels.forEach { model ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(model.displayName, fontWeight = FontWeight.SemiBold)
                                                        if (model.id == selectedModelId) {
                                                            Icon(
                                                                Icons.Default.Check,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = model.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (model.isBuiltInActive) {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        } else {
                                                            MaterialTheme.colorScheme.error
                                                        }
                                                    )
                                                }
                                            },
                                            enabled = model.isBuiltInActive,
                                            onClick = {
                                                onSelectModel(model.id)
                                                showModelMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (activeMessages.isNotEmpty()) {
                                Box {
                                    IconButton(
                                        onClick = { showExportMenu = true },
                                        modifier = Modifier.testTag("ai_export_chat_button")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Export conversation")
                                    }
                                    DropdownMenu(
                                        expanded = showExportMenu,
                                        onDismissRequest = { showExportMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Export as Markdown (.md)") },
                                            onClick = {
                                                showExportMenu = false
                                                val title = conversations.firstOrNull { it.id == activeConversationId }?.title
                                                    ?: "Solución AI Chat"
                                                val md = buildString {
                                                    appendLine("# $title")
                                                    appendLine()
                                                    activeMessages.forEach { m ->
                                                        appendLine(if (m.role == "user") "## User" else "## Solución AI")
                                                        appendLine(m.text)
                                                        appendLine()
                                                    }
                                                }
                                                runCatching {
                                                    val dir = File(context.cacheDir, "shared_chats").apply { mkdirs() }
                                                    val file = File(dir, "solucion_chat_${System.currentTimeMillis()}.md")
                                                    file.writeText(md, Charsets.UTF_8)
                                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/markdown"
                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                        putExtra(Intent.EXTRA_SUBJECT, title)
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "Export Chat Markdown"))
                                                }.onFailure {
                                                    val fallback = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, md)
                                                    }
                                                    context.startActivity(Intent.createChooser(fallback, "Share Chat"))
                                                }
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share as Plain Text (.txt)") },
                                            onClick = {
                                                showExportMenu = false
                                                val title = conversations.firstOrNull { it.id == activeConversationId }?.title
                                                    ?: "Solución AI Chat"
                                                val plain = activeMessages.joinToString("\n\n---\n\n") { m ->
                                                    val who = if (m.role == "user") "USER:" else "SOLUCIÓN AI:"
                                                    "$who\n${m.text}"
                                                }
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_SUBJECT, title)
                                                    putExtra(Intent.EXTRA_TEXT, plain)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share Chat Text"))
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onSelectConversation(null) },
                                modifier = Modifier.testTag("ai_new_chat_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "New chat")
                            }
                            IconButton(
                                onClick = { showHistorySheet = true },
                                modifier = Modifier.testTag("ai_history_button")
                            ) {
                                Icon(Icons.Default.History, contentDescription = "Chat history")
                            }
                            IconButton(
                                onClick = { showPreferencesSheet = true },
                                modifier = Modifier.testTag("ai_preferences_button")
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = "AI settings & memory")
                            }
                        }
                    }

                    // 10 Universal Assistant Mode Chips + Quick Studio / Exam Solver Switch
                    LazyRow(
                        contentPadding = PaddingValues(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(AiAssistantMode.entries) { mode ->
                            FilterChip(
                                selected = selectedMode == mode,
                                onClick = { selectedMode = mode },
                                label = { Text(mode.titleEn, maxLines = 1) },
                                modifier = Modifier.testTag("ai_mode_chip_${mode.id}")
                            )
                        }
                        if (onOpenBrainStudio != null) {
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = { onOpenBrainStudio("ai_image_gen") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(15.dp))
                                    },
                                    label = { Text("Image Studio") },
                                    modifier = Modifier.testTag("ai_open_image_studio_chip")
                                )
                            }
                        }
                        if (onSwitchToStructuredExam != null) {
                            item {
                                FilterChip(
                                    selected = false,
                                    onClick = onSwitchToStructuredExam,
                                    label = { Text("Exam Solver") },
                                    modifier = Modifier.testTag("ai_switch_exam_solver_chip")
                                )
                            }
                        }
                    }
                }
            }

            if (!isOnline) {
                ErrorStateCard(
                    message = "You are offline. Connect to the internet to stream new AI replies. Saved chats remain readable.",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            if (chatError != null) {
                ErrorStateCard(
                    message = chatError,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Main Conversational Stream
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (activeMessages.isEmpty() && !isStreaming) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SoftGlassSurface(
                                tinted = true,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "How can Solución help today?",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${selectedMode.titleEn} • ${selectedMode.titleBn}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Natural Gemini, ChatGPT & Claude-style conversation with clean headings, code blocks, comparison tables, image vision, and PDF/DOCX/XLSX/PPTX file reading.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "Try asking:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                selectedMode.samplePrompts.forEach { sample ->
                                    SoftGlassSurface(
                                        onClick = { inputText = sample },
                                        shape = RoundedCornerShape(14.dp),
                                        elevation = 1.dp
                                    ) {
                                        Text(
                                            text = sample,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(activeMessages.indices.toList(), key = { idx -> activeMessages[idx].id.ifBlank { "msg_$idx" } }) { idx ->
                    val msg = activeMessages[idx]
                    val isUser = msg.role == "user"
                    val isLastAssistant = !isUser && idx == activeMessages.lastIndex

                    if (isUser) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                                modifier = Modifier.widthIn(max = 320.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                            if (!isStreaming) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    TextButton(
                                        onClick = {
                                            editingMessage = msg
                                            editingText = msg.text
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit & resend", modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit", style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (msg.id.isNotBlank()) {
                                        TextButton(
                                            onClick = { onDeleteMessage(msg) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete message", modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SoftGlassSurface(
                                shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                                elevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    AiChatMarkdownRenderer(markdown = msg.text)
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("Solución AI Reply", msg.text))
                                        Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Copy reply",
                                        modifier = Modifier.size(17.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, msg.text)
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share AI Response"))
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = "Share reply",
                                        modifier = Modifier.size(17.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (ttsReady) {
                                    IconButton(onClick = { speakText(msg.text) }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Read reply aloud",
                                            modifier = Modifier.size(17.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                val prevUserMsg = activeMessages.take(idx).lastOrNull { it.role == "user" }
                                if (prevUserMsg != null && isOnline && !isStreaming) {
                                    IconButton(
                                        onClick = {
                                            if (onRegenerateMessage != null) {
                                                onRegenerateMessage(msg, prevUserMsg.text, selectedMode)
                                            } else {
                                                onSendMessage(prevUserMsg.text, selectedMode)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Refresh,
                                            contentDescription = "Regenerate reply",
                                            modifier = Modifier.size(17.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (!isStreaming && msg.id.isNotBlank()) {
                                    IconButton(onClick = { onDeleteMessage(msg) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete message",
                                            modifier = Modifier.size(17.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Contextual Follow-Up Chips on last response
                            if (isLastAssistant && !isStreaming && isOnline) {
                                val followUps = remember(msg.id) {
                                    listOf(
                                        "Summarize key takeaways",
                                        "Give real-world examples",
                                        "Translate to বাংলা"
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(followUps) { suggestion ->
                                        Surface(
                                            onClick = { onSendMessage(suggestion, selectedMode) },
                                            shape = RoundedCornerShape(999.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(
                                                text = suggestion,
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Streaming Assistant Bubble
                if (isStreaming) {
                    item(key = "streaming_bubble") {
                        SoftGlassSurface(
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                            tinted = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    Text(
                                        text = "${activeModelSpec.displayName} is responding...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (streamingText.isNotBlank()) {
                                    AiChatMarkdownRenderer(markdown = streamingText)
                                }
                            }
                        }
                    }
                }
            }

            // Inline Edit & Resend Panel
            AnimatedVisibility(visible = editingMessage != null) {
                editingMessage?.let { msgToEdit ->
                    SoftGlassSurface(
                        tinted = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Edit & Resend Message", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { editingMessage = null }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancel edit", modifier = Modifier.size(16.dp))
                                }
                            }
                            OutlinedTextField(
                                value = editingText,
                                onValueChange = { editingText = it },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val updated = editingText.trim()
                                    if (updated.isNotBlank()) {
                                        onEditAndResend(msgToEdit, updated, selectedMode)
                                        editingMessage = null
                                    }
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Save & Resend")
                            }
                        }
                    }
                }
            }

            // Attachment Previews (Images + Documents)
            AnimatedVisibility(visible = attachedImages.isNotEmpty() || attachedDocuments.isNotEmpty() || isParsingDocument) {
                SoftGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isParsingDocument) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("Reading attached file...", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (attachedDocuments.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(attachedDocuments, key = { it.fileName }) { doc ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Text(doc.summaryLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove ${doc.fileName}",
                                                modifier = Modifier
                                                    .size(15.dp)
                                                    .clickable { onRemoveDocument(doc.fileName) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (attachedImages.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(attachedImages) { bmp ->
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Attached image",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    }
                                }
                                TextButton(onClick = onClearImages) { Text("Clear") }
                            }
                        }
                    }
                }
            }

            // Bottom Soft Glass Composer Dock
            SoftGlassSurface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                elevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("ai_chat_attach_image_button")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = "Attach image")
                        }
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) launchCameraCapture()
                                else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.testTag("ai_chat_camera_button")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera capture")
                        }
                        IconButton(
                            onClick = {
                                documentPickerLauncher.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                        "text/*"
                                    )
                                )
                            },
                            modifier = Modifier.testTag("ai_chat_attach_file_button")
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = "Attach document (PDF, DOCX, XLSX, PPTX, TXT)")
                        }

                        if (aiQuotaState.remainingCredits <= 2L) {
                            MinimalBadgeChip(
                                text = "Top Up",
                                modifier = Modifier
                                    .clickable { onOpenBuyLimit() }
                                    .align(Alignment.CenterVertically)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Message Solución AI...") },
                            maxLines = 5,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_input")
                        )

                        IconButton(
                            onClick = { voiceController.startOrStop() },
                            modifier = Modifier.testTag("ai_chat_voice_button")
                        ) {
                            Icon(
                                imageVector = if (voiceController.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = if (voiceController.isListening) "Stop voice input" else "Voice dictation",
                                tint = if (voiceController.isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }

                        if (isStreaming) {
                            Button(
                                onClick = onStopGeneration,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ai_chat_stop_button")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop generating", tint = Color.White)
                            }
                        } else {
                            Button(
                                onClick = {
                                    val textToSend = inputText
                                    inputText = ""
                                    onSendMessage(textToSend, selectedMode)
                                },
                                enabled = (inputText.isNotBlank() || attachedImages.isNotEmpty() || attachedDocuments.isNotEmpty()) && isOnline,
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ai_chat_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                            }
                        }
                    }
                }
            }
        }
    }

    // Conversation History Sheet with Search + Rename + Delete
    if (showHistorySheet) {
        var historySearch by remember { mutableStateOf("") }
        var renamingId by remember { mutableStateOf<String?>(null) }
        var renameDraft by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Conversations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(
                        onClick = {
                            onSelectConversation(null)
                            showHistorySheet = false
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Chat")
                    }
                }

                OutlinedTextField(
                    value = historySearch,
                    onValueChange = { historySearch = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("Search chat history...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_history_search_input")
                )

                val filteredConvs = remember(conversations, historySearch) {
                    if (historySearch.isBlank()) conversations
                    else conversations.filter {
                        it.title.contains(historySearch, ignoreCase = true) ||
                            it.lastMessage.contains(historySearch, ignoreCase = true)
                    }
                }

                if (filteredConvs.isEmpty()) {
                    Text(
                        text = if (conversations.isEmpty()) "No saved conversations yet." else "No conversations match \"$historySearch\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredConvs, key = { it.id }) { conv ->
                            SoftGlassSurface(
                                onClick = {
                                    onSelectConversation(conv.id)
                                    showHistorySheet = false
                                },
                                tinted = conv.id == activeConversationId,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (renamingId == conv.id) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = renameDraft,
                                                onValueChange = { renameDraft = it },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    onRenameConversation(conv.id, renameDraft)
                                                    renamingId = null
                                                }
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = "Save title")
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = conv.title.ifBlank { "Untitled Chat" },
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (conv.lastMessage.isNotBlank()) {
                                                    Text(
                                                        text = conv.lastMessage,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        renamingId = conv.id
                                                        renameDraft = conv.title
                                                    }
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Rename conversation", modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteConversation(conv.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete conversation", modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Response Style, Memory & Custom Instructions Sheet
    if (showPreferencesSheet) {
        var draftInstructions by remember(customInstructions) { mutableStateOf(customInstructions) }

        ModalBottomSheet(onDismissRequest = { showPreferencesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("AI Behavior & Memory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Conversation Memory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (aiMemoryEnabled) "Remembers your profile & notes" else "Paused for this workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = aiMemoryEnabled, onCheckedChange = onToggleMemory)
                }

                Text("Response Style", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AiResponseStyle.entries.forEach { style ->
                        FilterChip(
                            selected = selectedResponseStyle == style,
                            onClick = { onSelectResponseStyle(style) },
                            label = { Text(style.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = draftInstructions,
                    onValueChange = { draftInstructions = it },
                    label = { Text("Custom Instructions (e.g., always include Kotlin examples)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onOpenBuyLimit) {
                        Text("AI Credits (${aiQuotaState.remainingCredits})")
                    }
                    Button(
                        onClick = {
                            onSaveCustomInstructions(draftInstructions)
                            showPreferencesSheet = false
                        }
                    ) {
                        Text("Save Settings")
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
