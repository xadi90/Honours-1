package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.DocumentParserUtils
import com.example.core.ParsedDocumentAttachment
import com.example.core.PdfUtils
import com.example.core.toUserFriendlyFirestoreMessage
import com.example.data.model.AiAssistantMode
import com.example.data.model.AiConversation
import com.example.data.model.AiLimitConfig
import com.example.data.model.AiMessage
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.AiResponseStyle
import com.example.data.model.AiTutorMode
import com.example.data.model.AnswerLength
import com.example.data.model.GeneratedMcqItem
import com.example.data.model.StructuredAiAnswer
import com.example.data.model.UiState
import com.example.data.repository.AiRepository
import com.example.data.repository.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class AiViewModel(
    private val aiRepo: AiRepository,
    private val firestoreRepo: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    companion object {
        private const val TAG = "AiViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    val savedAnswers: StateFlow<UiState<List<StructuredAiAnswer>>> =
        firestoreRepo.observeSavedAiAnswers(currentUserId)
            .map<List<StructuredAiAnswer>, UiState<List<StructuredAiAnswer>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error((firestoreError ?: error).toUserFriendlyFirestoreMessage("Failed to load saved AI answers")))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val conversations: StateFlow<List<AiConversation>> =
        firestoreRepo.observeConversations(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error loading conversations", firestoreError ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<AiMessage>> = _activeConversationId
        .flatMapLatest { convId ->
            if (convId.isNullOrBlank()) flowOf(emptyList())
            else firestoreRepo.observeConversationMessages(currentUserId, convId)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _solveState = MutableStateFlow<UiState<StructuredAiAnswer>>(UiState.Idle)
    val solveState: StateFlow<UiState<StructuredAiAnswer>> = _solveState.asStateFlow()

    private val _selectedAnswer = MutableStateFlow<StructuredAiAnswer?>(null)
    val selectedAnswer: StateFlow<StructuredAiAnswer?> = _selectedAnswer.asStateFlow()

    private val _attachedImages = MutableStateFlow<List<Bitmap>>(emptyList())
    val attachedImages: StateFlow<List<Bitmap>> = _attachedImages.asStateFlow()

    private val _attachedDocuments = MutableStateFlow<List<ParsedDocumentAttachment>>(emptyList())
    val attachedDocuments: StateFlow<List<ParsedDocumentAttachment>> = _attachedDocuments.asStateFlow()

    private val _isParsingDocument = MutableStateFlow(false)
    val isParsingDocument: StateFlow<Boolean> = _isParsingDocument.asStateFlow()

    private val _streamingChatText = MutableStateFlow("")
    val streamingChatText: StateFlow<String> = _streamingChatText.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private var activeChatJob: Job? = null
    private var activeBrainJob: Job? = null

    private val _generatedMcqs = MutableStateFlow<UiState<List<GeneratedMcqItem>>>(UiState.Idle)
    val generatedMcqs: StateFlow<UiState<List<GeneratedMcqItem>>> = _generatedMcqs.asStateFlow()

    private val _universalBrainState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val universalBrainState: StateFlow<UiState<String>> = _universalBrainState.asStateFlow()

    private val _universalBrainStreamingText = MutableStateFlow("")
    val universalBrainStreamingText: StateFlow<String> = _universalBrainStreamingText.asStateFlow()

    private val _aiImageGenState = MutableStateFlow<UiState<Bitmap>>(UiState.Idle)
    val aiImageGenState: StateFlow<UiState<Bitmap>> = _aiImageGenState.asStateFlow()

    val aiQuotaState: StateFlow<AiQuotaState> = combine(
        firestoreRepo.observeUserProfile(currentUserId)
            .catch { err ->
                val firestoreErr = generateSequence(err) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && err is CancellationException) throw err
                emit(null)
            },
        firestoreRepo.observeAiLimitConfig()
            .catch { err ->
                val firestoreErr = generateSequence(err) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreErr == null && err is CancellationException) throw err
                emit(AiLimitConfig())
            }
    ) { profile, config ->
        AiQuotaState(
            freeLimit = config.freeLimit,
            purchasedCredits = profile?.purchasedAiCredits ?: 0L,
            usedCount = profile?.aiUsageCount ?: 0L
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AiQuotaState())

    private val _showBuyLimitPrompt = MutableStateFlow(false)
    val showBuyLimitPrompt: StateFlow<Boolean> = _showBuyLimitPrompt.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun requestOpenBuyLimit() {
        _showBuyLimitPrompt.value = true
    }

    fun dismissBuyLimitPrompt() {
        _showBuyLimitPrompt.value = false
    }

    fun attachBitmap(bitmap: Bitmap) {
        _attachedImages.value = (_attachedImages.value + bitmap).take(3)
    }

    fun setAttachedBitmaps(bitmaps: List<Bitmap>) {
        _attachedImages.value = bitmaps.take(3)
    }

    fun clearAttachedImages() {
        _attachedImages.value = emptyList()
    }

    fun attachDocumentUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isParsingDocument.value = true
            val res = DocumentParserUtils.parseDocumentUri(context, uri)
            res.onSuccess { doc ->
                _attachedDocuments.value = (_attachedDocuments.value + doc).take(3)
                if (doc.pageBitmaps.isNotEmpty()) {
                    _attachedImages.value = (_attachedImages.value + doc.pageBitmaps).take(3)
                }
                _statusBanner.value = "Attached: ${doc.summaryLabel}"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to read document"
            }
            _isParsingDocument.value = false
        }
    }

    fun removeAttachedDocument(fileName: String) {
        _attachedDocuments.value = _attachedDocuments.value.filterNot { it.fileName == fileName }
    }

    fun clearAttachedDocuments() {
        _attachedDocuments.value = emptyList()
    }

    fun selectAnswer(answer: StructuredAiAnswer) {
        _selectedAnswer.value = answer
    }

    fun solveQuestion(
        questionText: String,
        yearLabel: String,
        subjectName: String,
        answerLength: AnswerLength,
        language: String,
        verifiedContext: String,
        remoteConfig: AiRemoteConfig,
        onSolved: (StructuredAiAnswer) -> Unit = {}
    ) {
        if (remoteConfig.maintenanceMode) {
            _solveState.value = UiState.Error(
                remoteConfig.maintenanceMessage.ifBlank { "AI service is currently under scheduled maintenance." }
            )
            return
        }
        val bitmaps = _attachedImages.value
        if (questionText.isBlank() && bitmaps.isEmpty()) {
            _solveState.value = UiState.Error("Please type a question or attach an image/PDF.")
            return
        }
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _solveState.value = UiState.Error("আপনার ফ্রী ${quota.freeLimit}টি AI লিমিট শেষ হয়ে গেছে। আরও সমাধান পেতে নতুন লিমিট কিনুন।")
            _showBuyLimitPrompt.value = true
            return
        }

        viewModelScope.launch {
            _solveState.value = UiState.Loading
            val result = aiRepo.solveQuestionStructured(
                questionText = questionText,
                bitmaps = bitmaps,
                yearLabel = yearLabel,
                subjectName = subjectName,
                answerLength = answerLength,
                language = language,
                verifiedContext = verifiedContext,
                remoteConfig = remoteConfig
            )
            result.onSuccess { generated ->
                val consumeRes = firestoreRepo.consumeAiCredit(currentUserId)
                if (consumeRes.isFailure) {
                    val errMsg = consumeRes.exceptionOrNull()?.localizedMessage.orEmpty()
                    if (errMsg.contains("লিমিট শেষ", ignoreCase = true) || errMsg.contains("PERMISSION_DENIED", ignoreCase = true)) {
                        _solveState.value = UiState.Error("আপনার AI লিমিট শেষ হয়ে গেছে। নতুন লিমিট কিনুন।")
                        _showBuyLimitPrompt.value = true
                        return@onSuccess
                    }
                }
                val saveRes = firestoreRepo.saveAiAnswer(generated)
                val persisted = saveRes.getOrNull()?.let { docId -> generated.copy(id = docId) } ?: generated
                _selectedAnswer.value = persisted
                _solveState.value = UiState.Success(persisted)
                onSolved(persisted)
            }.onFailure { err ->
                _solveState.value = UiState.Error(err.localizedMessage ?: "Failed to generate answer.")
            }
        }
    }

    fun toggleBookmarkOnSelectedAnswer() {
        val current = _selectedAnswer.value ?: return
        val nextVal = !current.bookmarked
        viewModelScope.launch {
            if (current.id.isNotBlank()) {
                firestoreRepo.toggleAnswerBookmark(currentUserId, current.id, nextVal)
                    .onSuccess {
                        _selectedAnswer.value = current.copy(bookmarked = nextVal)
                        _statusBanner.value = if (nextVal) "Answer bookmarked." else "Bookmark removed."
                    }
                    .onFailure {
                        _statusBanner.value = it.toUserFriendlyFirestoreMessage("Unable to update bookmark.")
                    }
            } else {
                firestoreRepo.saveAiAnswer(current.copy(bookmarked = nextVal))
                    .onSuccess { id ->
                        _selectedAnswer.value = current.copy(id = id, bookmarked = nextVal)
                        _statusBanner.value = "Answer saved & bookmarked."
                    }
            }
        }
    }

    fun deleteSavedAnswer(answerId: String) {
        viewModelScope.launch {
            firestoreRepo.deleteSavedAiAnswer(currentUserId, answerId)
                .onSuccess { _statusBanner.value = "Saved answer deleted." }
                .onFailure { _statusBanner.value = it.toUserFriendlyFirestoreMessage("Unable to delete answer.") }
        }
    }

    suspend fun exportSelectedAnswerPdf(context: Context): Result<File> {
        val answer = _selectedAnswer.value
            ?: return Result.failure(IllegalStateException("No answer selected"))
        return try {
            val file = PdfUtils.exportAnswerToPdf(context, answer)
            Result.success(file)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Universal ChatGPT / Claude / Gemini Conversational Streaming ---
    fun selectConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
        _chatError.value = null
    }

    fun stopChatGeneration() {
        val partial = _streamingChatText.value.trim()
        val convId = _activeConversationId.value
        activeChatJob?.cancel()
        activeChatJob = null
        _isChatStreaming.value = false
        _streamingChatText.value = ""
        if (partial.isNotBlank() && !convId.isNullOrBlank()) {
            viewModelScope.launch {
                firestoreRepo.appendConversationMessage(convId, "model", "$partial\n\n*(Stopped)*")
            }
        }
    }

    fun sendConversationalMessage(
        promptText: String,
        assistantMode: AiAssistantMode,
        responseStyle: AiResponseStyle,
        preferredModelId: String,
        customInstructions: String,
        memoryContext: String,
        remoteConfig: AiRemoteConfig
    ) {
        val cleanPrompt = promptText.trim()
        val bitmaps = _attachedImages.value
        val docs = _attachedDocuments.value
        if ((cleanPrompt.isBlank() && bitmaps.isEmpty() && docs.isEmpty()) || _isChatStreaming.value) return
        if (remoteConfig.maintenanceMode) {
            _chatError.value = remoteConfig.maintenanceMessage.ifBlank { "AI service is currently under maintenance." }
            return
        }
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _chatError.value = "আপনার ফ্রী ${quota.freeLimit}টি AI লিমিট শেষ হয়ে গেছে। নতুন লিমিট কিনুন।"
            _showBuyLimitPrompt.value = true
            return
        }

        val docContext = docs.joinToString("\n\n") { d ->
            "### File: ${d.fileName}\n${d.extractedText}"
        }
        val displayUserText = buildString {
            if (docs.isNotEmpty()) {
                appendLine(docs.joinToString(" • ") { "📎 ${it.fileName}" })
            }
            append(cleanPrompt.ifBlank { "Analyze attached files/images." })
        }.trim()

        activeChatJob?.cancel()
        activeChatJob = viewModelScope.launch {
            _chatError.value = null
            _isChatStreaming.value = true
            _streamingChatText.value = ""
            _attachedImages.value = emptyList()
            _attachedDocuments.value = emptyList()

            try {
                val convId = _activeConversationId.value ?: run {
                    val created = firestoreRepo.createConversation(
                        title = displayUserText.take(65),
                        mode = assistantMode.name,
                        subjectName = assistantMode.titleEn,
                        yearNumber = 0L
                    ).getOrThrow()
                    _activeConversationId.value = created
                    created
                }

                val priorHistory = activeMessages.value
                firestoreRepo.appendConversationMessage(convId, "user", displayUserText)

                var finalReply = ""
                aiRepo.streamConversationalChatResponse(
                    userPrompt = cleanPrompt,
                    history = priorHistory,
                    assistantMode = assistantMode,
                    responseStyle = responseStyle,
                    preferredModelId = preferredModelId,
                    customInstructions = customInstructions,
                    memoryContext = memoryContext,
                    documentContext = docContext,
                    bitmaps = bitmaps,
                    remoteConfig = remoteConfig
                ).collect { accumulated ->
                    finalReply = accumulated
                    _streamingChatText.value = accumulated
                }

                if (finalReply.isNotBlank()) {
                    firestoreRepo.appendConversationMessage(convId, "model", finalReply)
                    firestoreRepo.consumeAiCredit(currentUserId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Conversational chat failed", e)
                _chatError.value = e.localizedMessage ?: "AI response failed. Check internet connection."
            } finally {
                _streamingChatText.value = ""
                _isChatStreaming.value = false
            }
        }
    }

    fun deleteConversationMessage(message: AiMessage) {
        val convId = _activeConversationId.value ?: return
        if (message.id.isBlank()) return
        viewModelScope.launch {
            firestoreRepo.deleteConversationMessage(currentUserId, convId, message.id)
                .onSuccess { _statusBanner.value = "Message deleted." }
                .onFailure { _statusBanner.value = it.toUserFriendlyFirestoreMessage("Failed to delete message.") }
        }
    }

    fun buildConversationMarkdown(title: String, messages: List<AiMessage>): String = buildString {
        appendLine("# ${title.ifBlank { "Solución AI Conversation" }}")
        appendLine()
        messages.forEach { msg ->
            val speaker = if (msg.role == "user") "## User" else "## Solución AI"
            appendLine(speaker)
            appendLine(msg.text)
            appendLine()
        }
    }

    fun exportConversationFile(context: Context, title: String, messages: List<AiMessage>, extension: String = "md"): Result<File> {
        return try {
            val exportDir = File(context.cacheDir, "shared_chats").apply { mkdirs() }
            val safeName = title.lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "solucion_ai_chat" }
                .take(40)
            val file = File(exportDir, "${safeName}_${System.currentTimeMillis()}.$extension")
            val contentText = if (extension == "txt") {
                messages.joinToString("\n\n---\n\n") { msg ->
                    val roleLabel = if (msg.role == "user") "USER:" else "SOLUCIÓN AI:"
                    "$roleLabel\n${msg.text}"
                }
            } else {
                buildConversationMarkdown(title, messages)
            }
            file.writeText(contentText, Charsets.UTF_8)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun regenerateAssistantReply(
        assistantMessage: AiMessage,
        userPromptText: String,
        assistantMode: AiAssistantMode,
        responseStyle: AiResponseStyle,
        preferredModelId: String,
        customInstructions: String,
        memoryContext: String,
        remoteConfig: AiRemoteConfig
    ) {
        val convId = _activeConversationId.value ?: return
        val cleanPrompt = userPromptText.trim()
        if (cleanPrompt.isBlank() || _isChatStreaming.value) return
        if (remoteConfig.maintenanceMode) {
            _chatError.value = remoteConfig.maintenanceMessage.ifBlank { "AI service is currently under maintenance." }
            return
        }
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _chatError.value = "আপনার ফ্রী ${quota.freeLimit}টি AI লিমিট শেষ হয়ে গেছে। নতুন লিমিট কিনুন।"
            _showBuyLimitPrompt.value = true
            return
        }

        val messages = activeMessages.value
        val targetIndex = messages.indexOfFirst { it.id == assistantMessage.id }
        val priorHistory = if (targetIndex > 0) {
            val preceding = messages.take(targetIndex)
            val lastUserIdx = preceding.indexOfLast { it.role == "user" }
            if (lastUserIdx >= 0) preceding.take(lastUserIdx) else preceding
        } else {
            emptyList()
        }

        activeChatJob?.cancel()
        activeChatJob = viewModelScope.launch {
            _chatError.value = null
            _isChatStreaming.value = true
            _streamingChatText.value = ""
            try {
                if (assistantMessage.id.isNotBlank()) {
                    firestoreRepo.deleteConversationMessage(currentUserId, convId, assistantMessage.id)
                }
                var finalReply = ""
                aiRepo.streamConversationalChatResponse(
                    userPrompt = cleanPrompt,
                    history = priorHistory,
                    assistantMode = assistantMode,
                    responseStyle = responseStyle,
                    preferredModelId = preferredModelId,
                    customInstructions = customInstructions,
                    memoryContext = memoryContext,
                    documentContext = "",
                    bitmaps = emptyList(),
                    remoteConfig = remoteConfig
                ).collect { accumulated ->
                    finalReply = accumulated
                    _streamingChatText.value = accumulated
                }
                if (finalReply.isNotBlank()) {
                    firestoreRepo.appendConversationMessage(convId, "model", finalReply)
                    firestoreRepo.consumeAiCredit(currentUserId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Regenerate failed", e)
                _chatError.value = e.localizedMessage ?: "AI response failed. Check internet connection."
            } finally {
                _streamingChatText.value = ""
                _isChatStreaming.value = false
            }
        }
    }

    fun editAndResendMessage(
        message: AiMessage,
        newPromptText: String,
        assistantMode: AiAssistantMode,
        responseStyle: AiResponseStyle,
        preferredModelId: String,
        customInstructions: String,
        memoryContext: String,
        remoteConfig: AiRemoteConfig
    ) {
        val convId = _activeConversationId.value ?: return
        val messages = activeMessages.value
        val idx = messages.indexOfFirst { it.id == message.id }
        viewModelScope.launch {
            if (idx >= 0) {
                messages.drop(idx).forEach { msg ->
                    if (msg.id.isNotBlank()) {
                        firestoreRepo.deleteConversationMessage(currentUserId, convId, msg.id)
                    }
                }
            }
            sendConversationalMessage(
                promptText = newPromptText,
                assistantMode = assistantMode,
                responseStyle = responseStyle,
                preferredModelId = preferredModelId,
                customInstructions = customInstructions,
                memoryContext = memoryContext,
                remoteConfig = remoteConfig
            )
        }
    }

    fun sendTutorMessage(
        promptText: String,
        mode: AiTutorMode,
        yearLabel: String,
        yearNumber: Long,
        subjectName: String,
        remoteConfig: AiRemoteConfig
    ) {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isBlank() || _isChatStreaming.value) return
        if (remoteConfig.maintenanceMode) {
            _chatError.value = remoteConfig.maintenanceMessage.ifBlank { "AI Tutor is under maintenance." }
            return
        }
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _chatError.value = "আপনার ফ্রী ${quota.freeLimit}টি AI লিমিট শেষ হয়ে গেছে। নতুন লিমিট কিনুন।"
            _showBuyLimitPrompt.value = true
            return
        }

        activeChatJob?.cancel()
        activeChatJob = viewModelScope.launch {
            _chatError.value = null
            _isChatStreaming.value = true
            _streamingChatText.value = ""

            try {
                val convId = _activeConversationId.value ?: run {
                    val created = firestoreRepo.createConversation(
                        title = cleanPrompt.take(55),
                        mode = mode.name,
                        subjectName = subjectName,
                        yearNumber = yearNumber
                    ).getOrThrow()
                    _activeConversationId.value = created
                    created
                }

                val priorHistory = activeMessages.value
                firestoreRepo.appendConversationMessage(convId, "user", cleanPrompt)

                var finalReply = ""
                aiRepo.streamTutorResponse(
                    userPrompt = cleanPrompt,
                    history = priorHistory,
                    mode = mode,
                    yearLabel = yearLabel,
                    subjectName = subjectName,
                    remoteConfig = remoteConfig
                ).collect { accumulated ->
                    finalReply = accumulated
                    _streamingChatText.value = accumulated
                }

                if (finalReply.isNotBlank()) {
                    firestoreRepo.appendConversationMessage(convId, "model", finalReply)
                    firestoreRepo.consumeAiCredit(currentUserId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor chat failed", e)
                _chatError.value = e.localizedMessage ?: "AI response failed. Check internet connection."
            } finally {
                _streamingChatText.value = ""
                _isChatStreaming.value = false
            }
        }
    }

    fun renameConversation(conversationId: String, newTitle: String) {
        viewModelScope.launch {
            firestoreRepo.renameConversation(currentUserId, conversationId, newTitle)
                .onSuccess { _statusBanner.value = "Chat renamed." }
                .onFailure { _statusBanner.value = it.toUserFriendlyFirestoreMessage("Failed to rename chat.") }
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            if (_activeConversationId.value == conversationId) {
                _activeConversationId.value = null
            }
            firestoreRepo.deleteConversation(currentUserId, conversationId)
                .onSuccess { _statusBanner.value = "Conversation deleted." }
                .onFailure { _statusBanner.value = it.toUserFriendlyFirestoreMessage("Failed to delete conversation.") }
        }
    }

    fun generateMcqs(
        topicOrSubject: String,
        yearLabel: String,
        count: Int = 5,
        language: String = "bn",
        remoteConfig: AiRemoteConfig
    ) {
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _generatedMcqs.value = UiState.Error("আপনার ফ্রী ${quota.freeLimit}টি AI লিমিট শেষ হয়ে গেছে। আরও MCQ তৈরি করতে নতুন লিমিট কিনুন।")
            _showBuyLimitPrompt.value = true
            return
        }
        viewModelScope.launch {
            _generatedMcqs.value = UiState.Loading
            val res = aiRepo.generateMcqsStructured(topicOrSubject, yearLabel, count, language, remoteConfig)
            res.onSuccess { items ->
                firestoreRepo.consumeAiCredit(currentUserId)
                _generatedMcqs.value = UiState.Success(items)
            }.onFailure { err ->
                _generatedMcqs.value = UiState.Error(err.localizedMessage ?: "Failed to generate MCQs.")
            }
        }
    }

    fun clearUniversalBrainState() {
        _universalBrainState.value = UiState.Idle
        _universalBrainStreamingText.value = ""
    }

    fun runUniversalBrainPrompt(
        userPrompt: String,
        modeTitle: String,
        modeDirective: String,
        personalityName: String,
        responseDepth: String,
        memoryContext: String,
        bitmaps: List<Bitmap>,
        remoteConfig: AiRemoteConfig
    ) {
        val cleanPrompt = userPrompt.trim()
        if (cleanPrompt.isBlank() && bitmaps.isEmpty()) {
            _universalBrainState.value = UiState.Error("Please enter a prompt or attach an image.")
            return
        }
        if (remoteConfig.maintenanceMode) {
            _universalBrainState.value = UiState.Error(
                remoteConfig.maintenanceMessage.ifBlank { "AI service is currently under maintenance." }
            )
            return
        }
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _universalBrainState.value = UiState.Error("Your free AI quota (${quota.freeLimit}) has been used. Please top up credits.")
            _showBuyLimitPrompt.value = true
            return
        }

        viewModelScope.launch {
            _universalBrainState.value = UiState.Loading
            _universalBrainStreamingText.value = ""
            try {
                var finalReply = ""
                aiRepo.streamUniversalBrainResponse(
                    userPrompt = cleanPrompt,
                    modeTitle = modeTitle,
                    modeDirective = modeDirective,
                    personalityName = personalityName,
                    responseDepth = responseDepth,
                    memoryContext = memoryContext,
                    bitmaps = bitmaps,
                    remoteConfig = remoteConfig
                ).collect { accumulated ->
                    finalReply = accumulated
                    _universalBrainStreamingText.value = accumulated
                }
                if (finalReply.isNotBlank()) {
                    firestoreRepo.consumeAiCredit(currentUserId)
                    _universalBrainState.value = UiState.Success(finalReply)
                } else {
                    _universalBrainState.value = UiState.Error("AI returned an empty response.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Universal Brain execution failed", e)
                _universalBrainState.value = UiState.Error(
                    e.localizedMessage ?: "Failed to run AI Brain capability."
                )
            }
        }
    }

    fun clearAiImageGenState() {
        _aiImageGenState.value = UiState.Idle
    }

    fun generateAiImage(
        prompt: String,
        inputBitmap: Bitmap? = null,
        remoteConfig: AiRemoteConfig
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) {
            _aiImageGenState.value = UiState.Error("Please describe the image you want to generate.")
            return
        }
        if (remoteConfig.maintenanceMode) {
            _aiImageGenState.value = UiState.Error(
                remoteConfig.maintenanceMessage.ifBlank { "AI service is currently under maintenance." }
            )
            return
        }
        val quota = aiQuotaState.value
        if (quota.remainingCredits <= 0L) {
            _aiImageGenState.value = UiState.Error("Your free AI quota (${quota.freeLimit}) has been used. Please top up credits.")
            _showBuyLimitPrompt.value = true
            return
        }
        viewModelScope.launch {
            _aiImageGenState.value = UiState.Loading
            val res = aiRepo.generateAiImage(cleanPrompt, inputBitmap)
            res.onSuccess { bmp ->
                firestoreRepo.consumeAiCredit(currentUserId)
                _aiImageGenState.value = UiState.Success(bmp)
            }.onFailure { err ->
                _aiImageGenState.value = UiState.Error(err.localizedMessage ?: "Image generation failed.")
            }
        }
    }
}
