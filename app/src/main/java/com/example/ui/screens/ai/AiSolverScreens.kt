package com.example.ui.screens.ai

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.model.AiAssistantMode
import com.example.data.model.AiConversation
import com.example.data.model.AiMessage
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.AiResponseStyle
import com.example.data.model.AiTutorMode
import com.example.data.model.AnswerLength
import com.example.data.model.StructuredAiAnswer
import com.example.data.model.Subject
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.HonoursTopBar
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.MinimalBadgeChip
import com.example.ui.components.MinimalSurfaceCard
import com.example.ui.components.ReportIssueDialog
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiQuestionSolverScreen(
    subjects: List<Subject>,
    savedAnswersState: UiState<List<StructuredAiAnswer>>,
    solveState: UiState<StructuredAiAnswer>,
    attachedImages: List<Bitmap>,
    remoteConfig: AiRemoteConfig,
    isOnline: Boolean,
    initialPrompt: String = "",
    onAttachImages: (List<Bitmap>) -> Unit,
    onClearImages: () -> Unit,
    onSolveQuestion: (
        question: String,
        yearLabel: String,
        subjectName: String,
        answerLength: AnswerLength,
        language: String
    ) -> Unit,
    onOpenAnswerDetails: (StructuredAiAnswer) -> Unit,
    onDeleteSavedAnswer: (String) -> Unit,
    onOpenAiChat: () -> Unit,
    onOpenImageUploadScreen: () -> Unit,
    aiQuotaState: AiQuotaState = AiQuotaState(),
    onOpenBuyLimit: () -> Unit = {},
    onOpenBrainStudio: (String) -> Unit = {},
    conversations: List<AiConversation> = emptyList(),
    activeConversationId: String? = null,
    activeMessages: List<AiMessage> = emptyList(),
    streamingChatText: String = "",
    isChatStreaming: Boolean = false,
    chatError: String? = null,
    selectedModelId: String = "gemini-4-hydrogen",
    selectedResponseStyle: AiResponseStyle = AiResponseStyle.BALANCED,
    aiMemoryEnabled: Boolean = true,
    aiMemoryNotes: String = "",
    customInstructions: String = "",
    attachedDocuments: List<ParsedDocumentAttachment> = emptyList(),
    isParsingDocument: Boolean = false,
    onSelectConversation: (String?) -> Unit = {},
    onRenameConversation: (String, String) -> Unit = { _, _ -> },
    onDeleteConversation: (String) -> Unit = {},
    onSelectModel: (String) -> Unit = {},
    onSelectResponseStyle: (AiResponseStyle) -> Unit = {},
    onToggleMemory: (Boolean) -> Unit = {},
    onSaveCustomInstructions: (String) -> Unit = {},
    onAttachDocumentUri: (Uri) -> Unit = {},
    onRemoveDocument: (String) -> Unit = {},
    onSendConversationalMessage: (prompt: String, mode: AiAssistantMode) -> Unit = { prompt, _ ->
        onOpenAiChat()
    },
    onStopGeneration: () -> Unit = {},
    onEditAndResend: (message: AiMessage, newText: String, mode: AiAssistantMode) -> Unit = { _, _, _ -> },
    onDeleteMessage: (AiMessage) -> Unit = {},
    onRegenerateMessage: ((assistantMessage: AiMessage, userPrompt: String, mode: AiAssistantMode) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showStructuredExamMode by remember { mutableStateOf(false) }

    if (!showStructuredExamMode) {
        AiConversationalWorkspace(
            conversations = conversations,
            activeConversationId = activeConversationId,
            activeMessages = activeMessages,
            streamingText = streamingChatText,
            isStreaming = isChatStreaming,
            chatError = chatError,
            isOnline = isOnline,
            remoteConfig = remoteConfig,
            aiQuotaState = aiQuotaState,
            selectedModelId = selectedModelId,
            selectedResponseStyle = selectedResponseStyle,
            aiMemoryEnabled = aiMemoryEnabled,
            aiMemoryNotes = aiMemoryNotes,
            customInstructions = customInstructions,
            attachedImages = attachedImages,
            attachedDocuments = attachedDocuments,
            isParsingDocument = isParsingDocument,
            initialPrompt = initialPrompt,
            onBackClick = null,
            onSwitchToStructuredExam = { showStructuredExamMode = true },
            onOpenBrainStudio = onOpenBrainStudio,
            onSelectConversation = onSelectConversation,
            onRenameConversation = onRenameConversation,
            onDeleteConversation = onDeleteConversation,
            onSelectModel = onSelectModel,
            onSelectResponseStyle = onSelectResponseStyle,
            onToggleMemory = onToggleMemory,
            onSaveCustomInstructions = onSaveCustomInstructions,
            onAttachImages = onAttachImages,
            onClearImages = onClearImages,
            onAttachDocumentUri = onAttachDocumentUri,
            onRemoveDocument = onRemoveDocument,
            onSendMessage = onSendConversationalMessage,
            onStopGeneration = onStopGeneration,
            onEditAndResend = onEditAndResend,
            onOpenBuyLimit = onOpenBuyLimit,
            onDeleteMessage = onDeleteMessage,
            onRegenerateMessage = onRegenerateMessage
        )
        return
    }

    var questionText by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    var selectedYear by remember { mutableIntStateOf(0) }
    var selectedLength by remember { mutableStateOf(AnswerLength.EXAM_READY) }
    var selectedLanguage by remember { mutableStateOf("en") }

    val voiceController = rememberVoiceDictationController { spoken ->
        questionText = if (questionText.isBlank()) spoken else "$questionText $spoken"
    }

    val generalSubjects = remember {
        listOf(
            "Universal / All Topics",
            "Technology & Coding",
            "Business & Strategy",
            "Writing & Communication",
            "Math & Science",
            "Career & Interviews",
            "General Knowledge",
            "বাংলা ও সাহিত্য",
            "Political Science"
        )
    }
    val yearSubjects = remember(subjects, selectedYear) {
        if (selectedYear == 0) emptyList()
        else subjects.filter { it.yearNumber == selectedYear.toLong() }
    }
    var selectedSubjectName by remember(selectedYear, yearSubjects) {
        mutableStateOf(
            if (selectedYear == 0) generalSubjects.first()
            else yearSubjects.firstOrNull()?.titleBn ?: "Universal / All Topics"
        )
    }

    var cameraFileUri by remember { mutableStateOf<Uri?>(null) }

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

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bitmaps = PdfUtils.extractPdfPagesAsBitmaps(context, uri, maxPages = 2)
                if (bitmaps.isNotEmpty()) {
                    onAttachImages(attachedImages + bitmaps)
                } else {
                    Toast.makeText(context, "Could not render pages from selected PDF.", Toast.LENGTH_SHORT).show()
                }
            }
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
        val file = File(dir, "q_capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraFileUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            Toast.makeText(context, "Camera permission is required to capture question photos.", Toast.LENGTH_SHORT).show()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Structured Exam Solver",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NU Honours Exam Essays • Vision • Saved Notes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showStructuredExamMode = false },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("open_ai_chat_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Chat")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val quickModes = listOf(
                    "universal_ai" to "Universal Brain",
                    "deep_thinking" to "Deep Thinking",
                    "ai_image_gen" to "Image Studio",
                    "coding_assistant" to "Coding Pro",
                    "business_plan_gen" to "Business AI"
                )
                items(quickModes) { (id, label) ->
                    Surface(
                        onClick = { onOpenBrainStudio(id) },
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        item {
            AiQuotaBannerCard(
                quota = aiQuotaState,
                onBuyLimitClick = onOpenBuyLimit
            )
        }

        if (!isOnline) {
            item {
                ErrorStateCard(
                    message = "Cloud AI requires an active internet connection. Your saved responses remain accessible offline below."
                )
            }
        }

        // Domain & Depth Selector
        item {
            MinimalSurfaceCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. Topic Scope & Domain", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedYear == 0,
                                onClick = { selectedYear = 0 },
                                label = { Text("Universal / All") }
                            )
                        }
                        items(AcademicSeedCatalog.honoursYears) { (yr, _) ->
                            FilterChip(
                                selected = selectedYear == yr,
                                onClick = { selectedYear = yr },
                                label = { Text("Honours Yr $yr") }
                            )
                        }
                    }

                    if (selectedYear == 0) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(generalSubjects) { topic ->
                                FilterChip(
                                    selected = selectedSubjectName == topic,
                                    onClick = { selectedSubjectName = topic },
                                    label = { Text(topic, maxLines = 1) }
                                )
                            }
                        }
                    } else if (yearSubjects.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(yearSubjects) { subj ->
                                FilterChip(
                                    selected = selectedSubjectName == subj.titleBn,
                                    onClick = { selectedSubjectName = subj.titleBn },
                                    label = { Text(subj.titleBn, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Text("2. Depth & Language", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AnswerLength.entries) { len ->
                            FilterChip(
                                selected = selectedLength == len,
                                onClick = { selectedLength = len },
                                label = { Text(len.labelBn) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedLanguage == "en",
                            onClick = { selectedLanguage = "en" },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = selectedLanguage == "bn",
                            onClick = { selectedLanguage = "bn" },
                            label = { Text("বাংলা") }
                        )
                    }
                }
            }
        }

        // Question Input & Multimodal Tools
        item {
            MinimalSurfaceCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("Ask any question or task (English or বাংলা)") },
                        placeholder = { Text("e.g., Draft a business proposal, debug Kotlin coroutines, analyze a PDF, or explain any concept...") },
                        trailingIcon = {
                            IconButton(
                                onClick = { voiceController.startOrStop() },
                                modifier = Modifier.testTag("ai_solver_voice_button")
                            ) {
                                Icon(
                                    imageVector = if (voiceController.isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                    contentDescription = if (voiceController.isListening) "Stop voice input" else "Voice dictation",
                                    tint = if (voiceController.isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_question_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("pick_question_image_button")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Image", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) launchCameraCapture()
                                else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("capture_question_photo_button")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Camera", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("pick_question_pdf_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF", maxLines = 1)
                        }
                    }

                    TextButton(
                        onClick = onOpenImageUploadScreen,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Open Full Question Image / PDF Studio →")
                    }

                    if (attachedImages.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Attached (${attachedImages.size} page/image)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = onClearImages) { Text("Clear") }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(attachedImages) { bmp ->
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Attached question preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val yearLabel = if (selectedYear == 0) {
                                "সাধারণ / সব বিষয় (General)"
                            } else {
                                AcademicSeedCatalog.honoursYears
                                    .firstOrNull { it.first == selectedYear }?.second ?: "অনার্স $selectedYear বর্ষ"
                            }
                            onSolveQuestion(
                                questionText,
                                yearLabel,
                                selectedSubjectName,
                                selectedLength,
                                selectedLanguage
                            )
                        },
                        enabled = solveState !is UiState.Loading && isOnline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("solve_question_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (solveState is UiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("উত্তর তৈরি হচ্ছে...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("উত্তর তৈরি করুন (Solve with AI)")
                        }
                    }
                }
            }
        }

        if (solveState is UiState.Error) {
            item {
                ErrorStateCard(message = solveState.message)
            }
        }

        // Saved AI Answers History
        item {
            Text(
                text = "Saved AI Answers",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        when (savedAnswersState) {
            is UiState.Loading -> item { LoadingStateBox("Loading saved answers...") }
            is UiState.Error -> item { ErrorStateCard(savedAnswersState.message) }
            is UiState.Success -> {
                val list = savedAnswersState.data
                if (list.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Default.AutoAwesome,
                            title = "এখনো কোনো উত্তর সংরক্ষিত নেই",
                            message = "উপরে সাধারণ জ্ঞান, বিজ্ঞান, গণিত, ইংরেজি বা অনার্সের যেকোনো প্রশ্ন করুন—সব উত্তর এখানে সেভ থাকবে।"
                        )
                    }
                } else {
                    items(list, key = { it.id }) { ans ->
                        Card(
                            onClick = { onOpenAnswerDetails(ans) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${ans.subjectName} • ${ans.answerLength}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = ans.prashno.ifBlank { ans.question },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteSavedAnswer(ans.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete saved answer")
                                }
                            }
                        }
                    }
                }
            }
            UiState.Idle -> {}
        }
    }
}

@Composable
fun QuestionImageUploadScreen(
    attachedImages: List<Bitmap>,
    solveState: UiState<StructuredAiAnswer>,
    isOnline: Boolean,
    onBackClick: () -> Unit,
    onAttachImages: (List<Bitmap>) -> Unit,
    onClearImages: () -> Unit,
    onSolveMultimodal: (notes: String, yearLabel: String, subjectName: String, answerLength: AnswerLength) -> Unit,
    aiQuotaState: AiQuotaState = AiQuotaState(),
    onOpenBuyLimit: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var extraPrompt by remember { mutableStateOf("") }
    var selectedYear by remember { mutableIntStateOf(0) }
    var selectedSubject by remember { mutableStateOf("সাধারণ ও যেকোনো বিষয়") }
    var selectedLength by remember { mutableStateOf(AnswerLength.EXAM_READY) }
    var cameraFileUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                PdfUtils.decodeScaledBitmap(context, uri)?.let { onAttachImages(attachedImages + it) }
            }
        }
    }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val pages = PdfUtils.extractPdfPagesAsBitmaps(context, uri, 2)
                if (pages.isNotEmpty()) onAttachImages(attachedImages + pages)
            }
        }
    }
    val takePic = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val u = cameraFileUri
        if (ok && u != null) {
            scope.launch {
                PdfUtils.decodeScaledBitmap(context, u)?.let { onAttachImages(attachedImages + it) }
            }
        }
    }
    val launchCamera = {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "upload_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        cameraFileUri = uri
        takePic.launch(uri)
    }
    val camPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) launchCamera()
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        HonoursTopBar(
            title = "Question Image & PDF Studio",
            subtitle = "Multimodal Question Recognition",
            onBackClick = onBackClick
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AiQuotaBannerCard(
                quota = aiQuotaState,
                onBuyLimitClick = onOpenBuyLimit
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Gallery")
                }
                Button(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            launchCamera()
                        } else {
                            camPerm.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera")
                }
                OutlinedButton(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF")
                }
            }

            if (attachedImages.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.CameraAlt,
                    title = "No question image or PDF selected",
                    message = "Upload a photo of a question paper or select a PDF document to extract and solve questions with Gemini Vision."
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(attachedImages) { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Question image preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 200.dp, height = 240.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
                TextButton(onClick = onClearImages) { Text("Remove All Attachments") }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedYear == 0,
                        onClick = { selectedYear = 0 },
                        label = { Text("সাধারণ / সব বিষয়") }
                    )
                }
                items(AcademicSeedCatalog.honoursYears) { (yr, _) ->
                    FilterChip(
                        selected = selectedYear == yr,
                        onClick = { selectedYear = yr },
                        label = { Text("Year $yr") }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    listOf(
                        "সাধারণ ও যেকোনো বিষয়",
                        "বাংলা",
                        "ইংরেজি",
                        "গণিত ও বিজ্ঞান",
                        "অর্থনীতি ও বাণিজ্য",
                        "রাষ্ট্রবিজ্ঞান"
                    )
                ) { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj) }
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AnswerLength.entries) { len ->
                    FilterChip(
                        selected = selectedLength == len,
                        onClick = { selectedLength = len },
                        label = { Text(len.labelBn) }
                    )
                }
            }

            OutlinedTextField(
                value = extraPrompt,
                onValueChange = { extraPrompt = it },
                label = { Text("Optional instruction (e.g., 'Solve Question 3(b) in Bengali')") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            if (solveState is UiState.Error) {
                ErrorStateCard(solveState.message)
            }

            Button(
                onClick = {
                    val yrLabel = if (selectedYear == 0) {
                        "সাধারণ / সব বিষয় (General)"
                    } else {
                        AcademicSeedCatalog.honoursYears.firstOrNull { it.first == selectedYear }?.second
                            ?: "অনার্স $selectedYear বর্ষ"
                    }
                    onSolveMultimodal(extraPrompt, yrLabel, selectedSubject, selectedLength)
                },
                enabled = attachedImages.isNotEmpty() && solveState !is UiState.Loading && isOnline,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (solveState is UiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyzing & Solving...")
                } else {
                    Text("Solve Attached Question")
                }
            }
        }
    }
}

@Composable
fun AiChatScreen(
    conversations: List<AiConversation>,
    activeMessages: List<AiMessage>,
    streamingText: String,
    isStreaming: Boolean,
    chatError: String?,
    isOnline: Boolean,
    initialPrompt: String = "",
    onBackClick: () -> Unit,
    onSelectConversation: (String?) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onSendMessage: (prompt: String, mode: AiTutorMode, yearLabel: String, yearNumber: Long, subjectName: String) -> Unit,
    aiQuotaState: AiQuotaState = AiQuotaState(),
    onOpenBuyLimit: () -> Unit = {},
    activeConversationId: String? = null,
    remoteConfig: AiRemoteConfig = AiRemoteConfig(),
    selectedModelId: String = "gemini-4-hydrogen",
    selectedResponseStyle: AiResponseStyle = AiResponseStyle.BALANCED,
    aiMemoryEnabled: Boolean = true,
    aiMemoryNotes: String = "",
    customInstructions: String = "",
    attachedImages: List<Bitmap> = emptyList(),
    attachedDocuments: List<ParsedDocumentAttachment> = emptyList(),
    isParsingDocument: Boolean = false,
    onRenameConversation: (String, String) -> Unit = { _, _ -> },
    onSelectModel: (String) -> Unit = {},
    onSelectResponseStyle: (AiResponseStyle) -> Unit = {},
    onToggleMemory: (Boolean) -> Unit = {},
    onSaveCustomInstructions: (String) -> Unit = {},
    onAttachImages: (List<Bitmap>) -> Unit = {},
    onClearImages: () -> Unit = {},
    onAttachDocumentUri: (Uri) -> Unit = {},
    onRemoveDocument: (String) -> Unit = {},
    onSendConversationalMessage: ((prompt: String, mode: AiAssistantMode) -> Unit)? = null,
    onStopGeneration: () -> Unit = {},
    onEditAndResend: (message: AiMessage, newText: String, mode: AiAssistantMode) -> Unit = { _, _, _ -> },
    onDeleteMessage: (AiMessage) -> Unit = {},
    onRegenerateMessage: ((assistantMessage: AiMessage, userPrompt: String, mode: AiAssistantMode) -> Unit)? = null
) {
    AiConversationalWorkspace(
        conversations = conversations,
        activeConversationId = activeConversationId,
        activeMessages = activeMessages,
        streamingText = streamingText,
        isStreaming = isStreaming,
        chatError = chatError,
        isOnline = isOnline,
        remoteConfig = remoteConfig,
        aiQuotaState = aiQuotaState,
        selectedModelId = selectedModelId,
        selectedResponseStyle = selectedResponseStyle,
        aiMemoryEnabled = aiMemoryEnabled,
        aiMemoryNotes = aiMemoryNotes,
        customInstructions = customInstructions,
        attachedImages = attachedImages,
        attachedDocuments = attachedDocuments,
        isParsingDocument = isParsingDocument,
        initialPrompt = initialPrompt,
        onBackClick = onBackClick,
        onSwitchToStructuredExam = null,
        onOpenBrainStudio = null,
        onSelectConversation = onSelectConversation,
        onRenameConversation = onRenameConversation,
        onDeleteConversation = onDeleteConversation,
        onSelectModel = onSelectModel,
        onSelectResponseStyle = onSelectResponseStyle,
        onToggleMemory = onToggleMemory,
        onSaveCustomInstructions = onSaveCustomInstructions,
        onAttachImages = onAttachImages,
        onClearImages = onClearImages,
        onAttachDocumentUri = onAttachDocumentUri,
        onRemoveDocument = onRemoveDocument,
        onSendMessage = { prompt, mode ->
            if (onSendConversationalMessage != null) {
                onSendConversationalMessage(prompt, mode)
            } else {
                onSendMessage(prompt, AiTutorMode.CHAT, "General", 0L, mode.titleEn)
            }
        },
        onStopGeneration = onStopGeneration,
        onEditAndResend = onEditAndResend,
        onOpenBuyLimit = onOpenBuyLimit,
        onDeleteMessage = onDeleteMessage,
        onRegenerateMessage = onRegenerateMessage
    )
}

@Composable
fun AnswerDetailsScreen(
    answer: StructuredAiAnswer?,
    onBackClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onExportPdf: suspend () -> Result<File>,
    onFollowUpClick: (String) -> Unit,
    onSubmitReport: (targetId: String, reason: String, details: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showReportDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        HonoursTopBar(
            title = "Answer Details",
            subtitle = answer?.let { "${it.subjectName} • ${it.answerLength}" },
            onBackClick = onBackClick,
            actions = {
                if (answer != null) {
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("answer_bookmark_button")) {
                        Icon(
                            imageVector = if (answer.bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark answer"
                        )
                    }
                    IconButton(onClick = { showReportDialog = true }, modifier = Modifier.testTag("answer_report_button")) {
                        Icon(Icons.Default.Flag, contentDescription = "Report answer")
                    }
                }
            }
        )

        if (answer == null) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateView(icon = Icons.Default.AutoAwesome, title = "No answer loaded", message = "Generate or select a saved answer first.")
            }
            return
        }

        val fullPlainText = remember(answer) {
            buildString {
                appendLine("প্রশ্ন: ${answer.prashno}")
                appendLine("\nভূমিকা:\n${answer.bhumika}")
                appendLine("\nমূল আলোচনা:\n${answer.mulAlochona}")
                if (answer.importantPoints.isNotEmpty()) {
                    appendLine("\nগুরুত্বপূর্ণ পয়েন্ট:")
                    answer.importantPoints.forEachIndexed { idx, p -> appendLine("${idx + 1}. $p") }
                }
                if (answer.examples.isNotBlank()) {
                    appendLine("\nপ্রয়োজনীয় উদাহরণ:\n${answer.examples}")
                }
                appendLine("\nউপসংহার:\n${answer.uposhonghar}")
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnswerSectionCard(title = "প্রশ্ন (Question)", body = answer.prashno, highlight = true)
            }
            item {
                AnswerSectionCard(title = "ভূমিকা (Introduction)", body = answer.bhumika)
            }
            item {
                AnswerSectionCard(title = "মূল আলোচনা (Main Discussion)", body = answer.mulAlochona)
            }
            if (answer.importantPoints.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("গুরুত্বপূর্ণ পয়েন্ট (Key Points)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            answer.importantPoints.forEachIndexed { idx, pt ->
                                Text("${idx + 1}. $pt", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
            if (answer.examples.isNotBlank()) {
                item {
                    AnswerSectionCard(title = "প্রয়োজনীয় উদাহরণ (Examples)", body = answer.examples)
                }
            }
            item {
                AnswerSectionCard(title = "উপসংহার (Conclusion)", body = answer.uposhonghar)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = answer.sourceNote,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Actions: Copy, Share, Export PDF, Follow-up
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Honours Answer", fullPlainText))
                            Toast.makeText(context, "Answer copied!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy")
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, answer.prashno)
                                    putExtra(Intent.EXTRA_TEXT, fullPlainText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Answer"))
                            }.onFailure {
                                Toast.makeText(context, "No app available to share.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                onExportPdf().onSuccess { file ->
                                    runCatching {
                                        val shareUri = PdfUtils.getShareUri(context, file)
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/pdf"
                                            putExtra(Intent.EXTRA_STREAM, shareUri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Export Answer PDF"))
                                    }.onFailure {
                                        Toast.makeText(context, "Saved PDF, but no share app found.", Toast.LENGTH_SHORT).show()
                                    }
                                }.onFailure { err ->
                                    Toast.makeText(context, err.localizedMessage ?: "Export failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("export_answer_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export PDF")
                    }
                    OutlinedButton(
                        onClick = { onFollowUpClick("Follow-up on: ${answer.prashno}\n\n") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Follow Up")
                    }
                }
            }
        }
    }

    if (showReportDialog && answer != null) {
        ReportIssueDialog(
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                onSubmitReport(answer.id.ifBlank { answer.prashno.take(60) }, reason, details)
                showReportDialog = false
            }
        )
    }
}

@Composable
private fun AnswerSectionCard(title: String, body: String, highlight: Boolean = false) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body.ifBlank { "—" },
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
