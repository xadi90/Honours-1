package com.example.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.example.core.diagnoseAppCheckFailure
import com.example.data.model.AiAssistantMode
import com.example.data.model.AiMessage
import com.example.data.model.AiRemoteConfig
import com.example.data.model.AiResponseStyle
import com.example.data.model.AiTutorMode
import com.example.data.model.AnswerLength
import com.example.data.model.GeneratedMcqItem
import com.example.data.model.StructuredAiAnswer
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import java.util.concurrent.TimeUnit
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.ByteArrayOutputStream

interface AiProvider {
    val providerId: String
    fun supportsModel(modelId: String, remoteConfig: AiRemoteConfig): Boolean
}

class AiRepository {

    companion object {
        private const val TAG = "AiRepository"
        private const val DEFAULT_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_LITE_MODEL = "gemini-3.5-flash-lite"
        private const val TIMEOUT_MS = 60_000L
        private const val RETRY_DELAY_MS = 900L
        private const val SWITCH_DELAY_MS = 250L
        private const val MAX_INLINE_IMAGE_BYTES = 18 * 1024 * 1024 // Stay safely under 20MB limit

        internal fun thinkingLevelForModel(modelId: String): ThinkingLevel {
            return if (modelId.trim().equals(FALLBACK_LITE_MODEL, ignoreCase = true)) {
                ThinkingLevel.MINIMAL
            } else {
                ThinkingLevel.LOW
            }
        }

        internal fun buildCandidateModels(configuredModel: String): List<String> {
            val primary = configuredModel.trim().ifBlank { DEFAULT_MODEL }
            return listOf(primary, FALLBACK_LITE_MODEL, "gemini-3.8-flash").distinct()
        }

        internal fun isTransientCapacityError(error: Throwable): Boolean {
            val combined = generateSequence(error) { it.cause }
                .joinToString(" | ") { "${it.javaClass.simpleName}: ${it.localizedMessage.orEmpty()}" }
                .lowercase()
            if (combined.contains("app check")) return false
            return combined.contains("high demand") ||
                combined.contains("spikes in demand") ||
                combined.contains("overloaded") ||
                combined.contains("503") ||
                combined.contains("429") ||
                combined.contains("unavailable") ||
                combined.contains("resource_exhausted") ||
                combined.contains("rate limit") ||
                combined.contains("temporarily") ||
                combined.contains("try again later") ||
                combined.contains("serverexception") ||
                combined.contains("serviceunavailable")
        }

        internal fun formatFriendlyAiError(error: Throwable): String {
            val msg = error.localizedMessage.orEmpty()
            return if (isTransientCapacityError(error)) {
                "এই মুহূর্তে AI মডেলে অতিরিক্ত চাপ রয়েছে (High demand)। স্বয়ংক্রিয়ভাবে বিকল্প মডেল চেষ্টা করা হয়েছে—অনুগ্রহ করে কয়েক সেকেন্ড পর আবার চেষ্টা করুন।"
            } else {
                msg.ifBlank { "AI response generation failed. Please try again." }
            }
        }
    }

    private val structuredAnswerSchema = Schema.obj(
        properties = mapOf(
            "prashno" to Schema.string("Restated clear question in the target language"),
            "bhumika" to Schema.string("Direct opening / introduction (মূল ধারণা / ভূমিকা)"),
            "mulAlochona" to Schema.string("Main clear explanation or step-by-step solution (মূল আলোচনা / সমাধান)"),
            "importantPoints" to Schema.array(
                items = Schema.string(),
                description = "Key bullet points or steps (গুরুত্বপূর্ণ পয়েন্ট)"
            ),
            "examples" to Schema.string("Relevant examples, formulas, evidence, or real-world illustrations (প্রয়োজনীয় উদাহরণ)"),
            "uposhonghar" to Schema.string("Summary or conclusion (সারসংক্ষেপ / উপসংহার)"),
            "sourceNote" to Schema.string("Clarify verified concepts or academic/general facts vs AI explanation")
        )
    )

    private val mcqArraySchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string("MCQ question stem"),
                        "options" to Schema.array(Schema.string(), "4 answer options"),
                        "correctIndex" to Schema.integer("Zero-based index (0..3) of the correct option"),
                        "explanation" to Schema.string("Brief accurate explanation")
                    )
                )
            )
        )
    )

    private val defaultChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = DEFAULT_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingLevelForModel(DEFAULT_MODEL)
                }
            },
            systemInstruction = content {
                text(buildSystemInstruction(null))
            }
        )
    }

    private fun createStructuredAnswerModel(modelId: String, remoteConfig: AiRemoteConfig): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelId,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = structuredAnswerSchema
                temperature = 0.35f
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingLevelForModel(modelId)
                }
            },
            systemInstruction = content {
                text(buildSystemInstruction(remoteConfig.systemInstructions))
            }
        )
    }

    private fun createTutorModel(modelId: String, remoteConfig: AiRemoteConfig): GenerativeModel {
        return if (modelId == DEFAULT_MODEL && remoteConfig.systemInstructions.isBlank()) {
            defaultChatModel
        } else {
            Firebase.ai.generativeModel(
                modelName = modelId,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = thinkingLevelForModel(modelId)
                    }
                },
                systemInstruction = content {
                    text(buildSystemInstruction(remoteConfig.systemInstructions))
                }
            )
        }
    }

    private fun createMcqModel(modelId: String, remoteConfig: AiRemoteConfig): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelId,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mcqArraySchema
                temperature = 0.4f
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = thinkingLevelForModel(modelId)
                }
            },
            systemInstruction = content {
                text(buildSystemInstruction(remoteConfig.systemInstructions))
            }
        )
    }

    private suspend fun <T> executeWithModelFallback(
        configuredModel: String,
        block: suspend (modelId: String) -> T
    ): T {
        val candidates = buildCandidateModels(configuredModel)
        // Order: try each candidate once quickly, then one delayed retry on the lite fallback if all hit transient demand
        val attempts = candidates + listOf(FALLBACK_LITE_MODEL)
        var lastError: Throwable? = null
        return withTimeout(TIMEOUT_MS) {
            for ((index, modelId) in attempts.withIndex()) {
                try {
                    return@withTimeout block(modelId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "Model '$modelId' failed on attempt ${index + 1}/${attempts.size}: ${e.localizedMessage}")
                    val canRecover = isTransientCapacityError(e) && index < attempts.lastIndex
                    if (!canRecover) {
                        throw e
                    }
                    val waitMs = if (index >= candidates.lastIndex) RETRY_DELAY_MS else SWITCH_DELAY_MS
                    kotlinx.coroutines.delay(waitMs)
                }
            }
            throw (lastError ?: IllegalStateException("AI request failed."))
        }
    }

    private fun buildSystemInstruction(adminExtraInstructions: String?): String = buildString {
        appendLine("You are the official Solución (Learn • Solve • Excel) AI Brain & Academic Tutor for students and general users in Bangladesh.")
        appendLine("CAPABILITIES:")
        appendLine("- Answer BOTH academic questions across ALL National University (NU) Honours departments (Political Science, History, Economics, Sociology, Social Work, Islamic History, Philosophy, Bangla, English, Accounting, Management, Finance, Marketing, Mathematics, Physics, Chemistry, Botany, Zoology) AND general everyday, General Knowledge (GK), BCS/Job preparation, science, math, coding, grammar, translation, and life-skill questions.")
        appendLine("- Do NOT restrict or force answers into Political Science unless the user actually asks a Political Science question. Always match the exact subject and intent of the user's question.")
        appendLine("ACCURACY RULES:")
        appendLine("1. Give clear, accurate, direct answers tailored to the user's topic (academic exam format when academic, practical & clear when general).")
        appendLine("2. NEVER invent or fabricate official NU course codes, marks distributions, dates, or statistics if uncertain—state clearly when something should be verified against official documents.")
        appendLine("3. Distinguish verified facts/concepts from AI-generated explanations.")
        appendLine("4. Generate original, plagiarism-free explanations rather than reproducing copyrighted textbooks verbatim.")
        appendLine("5. Support fluent, natural Bengali (বাংলা) and English.")
        if (!adminExtraInstructions.isNullOrBlank()) {
            appendLine()
            appendLine("ADMIN ACADEMIC INSTRUCTIONS:")
            appendLine(adminExtraInstructions)
        }
    }

    private fun isGeneralScope(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isBlank() ||
            trimmed.contains("সাধারণ", ignoreCase = true) ||
            trimmed.contains("General", ignoreCase = true) ||
            trimmed.contains("সব বিষয়", ignoreCase = true)
    }

    suspend fun solveQuestionStructured(
        questionText: String,
        bitmaps: List<Bitmap>,
        yearLabel: String,
        subjectName: String,
        answerLength: AnswerLength,
        language: String,
        verifiedContext: String,
        remoteConfig: AiRemoteConfig
    ): Result<StructuredAiAnswer> {
        return try {
            val safeBitmaps = downscaleBitmapsUnderLimit(bitmaps)
            val targetLangDesc = if (language == "en") "Clear Academic / Standard English" else "Fluent Bengali (বাংলা)"
            val generalMode = isGeneralScope(yearLabel) && isGeneralScope(subjectName)

            val promptText = buildString {
                appendLine("Question Context:")
                if (generalMode) {
                    appendLine("- Scope: General / All Topics (answer directly according to the true subject of the question, whether general knowledge, science, math, language, tech, or any academic field)")
                } else {
                    appendLine("- Academic Context: National University (NU) Honours / Selected Topic")
                    if (yearLabel.isNotBlank()) appendLine("- Level / Year: $yearLabel")
                    if (subjectName.isNotBlank()) appendLine("- Subject / Category: $subjectName")
                }
                appendLine("- Requested Answer Length: ${answerLength.labelBn} (${answerLength.labelEn}) — ${answerLength.guidance}")
                appendLine("- Response Language: $targetLangDesc")
                if (verifiedContext.isNotBlank()) {
                    appendLine("- Verified App Material Reference:")
                    appendLine(verifiedContext.take(2500))
                }
                appendLine()
                appendLine("User Question:")
                appendLine(questionText.ifBlank { "Please read and solve the question shown in the attached image(s)." })
            }

            val rawJson = executeWithModelFallback(remoteConfig.modelName) { modelId ->
                val model = createStructuredAnswerModel(modelId, remoteConfig)
                val buffer = StringBuilder()
                model.generateContentStream(
                    content {
                        text(promptText)
                        safeBitmaps.forEach { bmp -> image(bmp) }
                    }
                ).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty response."))
            }

            val json = JSONObject(rawJson)
            val pointsJson = json.optJSONArray("importantPoints")
            val points = if (pointsJson != null) {
                (0 until pointsJson.length()).mapNotNull { idx ->
                    pointsJson.optString(idx).takeIf { it.isNotBlank() }
                }
            } else {
                emptyList()
            }

            val structured = StructuredAiAnswer(
                question = questionText.ifBlank { json.optString("prashno") },
                answerLength = answerLength.labelBn,
                yearLabel = yearLabel,
                subjectName = subjectName,
                language = language,
                prashno = json.optString("prashno", questionText).ifBlank { questionText },
                bhumika = json.optString("bhumika"),
                mulAlochona = json.optString("mulAlochona"),
                importantPoints = points,
                examples = json.optString("examples"),
                uposhonghar = json.optString("uposhonghar"),
                sourceNote = json.optString(
                    "sourceNote",
                    "AI-generated explanation. Cross-check critical academic or official details when needed."
                ),
                hasImageInput = safeBitmaps.isNotEmpty()
            )
            Result.success(structured)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI question solver timed out", e)
            Result.failure(Exception("সময়সীমা শেষ হয়েছে (60 সেকেন্ড)। অনুগ্রহ করে আবার চেষ্টা করুন।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI question solver failed", e)
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("App Check", ignoreCase = true)) {
                val diag = diagnoseAppCheckFailure()
                Result.failure(Exception("$msg\n[$diag]", e))
            } else {
                Result.failure(Exception(formatFriendlyAiError(e), e))
            }
        }
    }

    fun streamTutorResponse(
        userPrompt: String,
        history: List<AiMessage>,
        mode: AiTutorMode,
        yearLabel: String,
        subjectName: String,
        remoteConfig: AiRemoteConfig
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(12).map { msg ->
            content(if (msg.role == "model") "model" else "user") {
                text(msg.text)
            }
        }
        val scopeLabel = if (isGeneralScope(subjectName) && isGeneralScope(yearLabel)) {
            "General & All Subjects"
        } else {
            listOf(yearLabel, subjectName).filter { it.isNotBlank() }.joinToString(" | ")
        }
        val contextualPrompt = buildString {
            appendLine("[Mode: ${mode.labelEn} (${mode.labelBn}) | Scope: $scopeLabel]")
            appendLine(mode.promptPrefix)
            appendLine()
            append(userPrompt)
        }

        val candidates = buildCandidateModels(remoteConfig.modelName)
        val attempts = candidates + listOf(FALLBACK_LITE_MODEL)
        val accumulated = StringBuilder()

        withTimeout(TIMEOUT_MS) {
            var succeeded = false
            var lastError: Throwable? = null
            for ((index, modelId) in attempts.withIndex()) {
                try {
                    val model = createTutorModel(modelId, remoteConfig)
                    val chat = model.startChat(history = chatHistory)
                    chat.sendMessageStream(contextualPrompt).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulated.append(chunkText)
                            emit(accumulated.toString())
                        }
                    }
                    if (accumulated.isBlank()) {
                        throw IllegalStateException("AI tutor returned an empty response.")
                    }
                    succeeded = true
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    Log.w(TAG, "Tutor stream model '$modelId' failed on attempt ${index + 1}/${attempts.size}: ${e.localizedMessage}")
                    val canFallback = accumulated.isEmpty() && isTransientCapacityError(e) && index < attempts.lastIndex
                    if (!canFallback) {
                        throw e
                    }
                    val waitMs = if (index >= candidates.lastIndex) RETRY_DELAY_MS else SWITCH_DELAY_MS
                    kotlinx.coroutines.delay(waitMs)
                }
            }
            if (!succeeded) {
                throw (lastError ?: IllegalStateException("AI tutor returned an empty response."))
            }
        }
    }.catch { error ->
        if (error is CancellationException && error !is TimeoutCancellationException) {
            throw error
        }
        Log.e(TAG, "Tutor stream failed", error)
        throw if (error is TimeoutCancellationException) {
            Exception("সময়সীমা শেষ হয়েছে (60 সেকেন্ড)। অনুগ্রহ করে আবার চেষ্টা করুন।", error)
        } else if ((error.localizedMessage ?: "").contains("App Check", ignoreCase = true)) {
            val diag = diagnoseAppCheckFailure()
            Exception("${error.localizedMessage}\n[$diag]", error)
        } else {
            Exception(formatFriendlyAiError(error), error)
        }
    }

    fun streamUniversalBrainResponse(
        userPrompt: String,
        modeTitle: String,
        modeDirective: String,
        personalityName: String,
        responseDepth: String,
        memoryContext: String,
        bitmaps: List<Bitmap>,
        remoteConfig: AiRemoteConfig
    ): Flow<String> = flow {
        val safeBitmaps = downscaleBitmapsUnderLimit(bitmaps)
        val systemText = buildString {
            appendLine("You are Solución — Universal AI Super Brain (One App. Unlimited Intelligence.).")
            appendLine("Active Capability: $modeTitle")
            if (modeDirective.isNotBlank()) appendLine("Capability Guidance: $modeDirective")
            if (personalityName.isNotBlank()) appendLine("Expert Perspective: $personalityName")
            appendLine("Response Depth: $responseDepth")
            if (memoryContext.isNotBlank()) {
                appendLine("User Personal AI Memory Context:")
                appendLine(memoryContext.take(1500))
            }
            appendLine("Rules: Be accurate, structured, practical, and clear. Never invent citations or fake statistics.")
            if (remoteConfig.systemInstructions.isNotBlank()) {
                appendLine("Admin Instructions: ${remoteConfig.systemInstructions}")
            }
        }
        val primary = Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content { text(systemText) }
        )
        val fallback = Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content { text(systemText) }
        )
        val inputContent = content {
            text(userPrompt.ifBlank { "Please analyze the attached visual content thoroughly." })
            safeBitmaps.forEach { image(it) }
        }

        val accumulated = StringBuilder()
        var succeeded = false
        var primaryError: Throwable? = null
        try {
            withTimeout(25_000L) {
                primary.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                succeeded = true
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            primaryError = e
            Log.w(TAG, "Primary gemini-4-hydrogen timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val transient = e is RequestTimeoutException || e is QuotaExceededException || isTransientCapacityError(e)
            if (!transient || accumulated.isNotBlank()) throw e
            primaryError = e
            Log.w(TAG, "Primary gemini-4-hydrogen transient error; failing over", e)
        }

        if (!succeeded) {
            withTimeout(35_000L) {
                fallback.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw (primaryError ?: IllegalStateException("AI returned an empty response."))
            }
        }
    }.catch { error ->
        if (error is CancellationException && error !is TimeoutCancellationException) throw error
        Log.e(TAG, "Universal Brain stream failed", error)
        throw if (error is TimeoutCancellationException) {
            Exception("AI request timed out. Please try again.", error)
        } else if ((error.localizedMessage ?: "").contains("App Check", ignoreCase = true)) {
            val diag = diagnoseAppCheckFailure()
            Exception("${error.localizedMessage}\n[$diag]", error)
        } else {
            Exception(formatFriendlyAiError(error), error)
        }
    }

    private val gatewayHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(55, TimeUnit.SECONDS)
            .build()
    }

    fun streamConversationalChatResponse(
        userPrompt: String,
        history: List<AiMessage>,
        assistantMode: AiAssistantMode,
        responseStyle: AiResponseStyle,
        preferredModelId: String,
        customInstructions: String,
        memoryContext: String,
        documentContext: String,
        bitmaps: List<Bitmap>,
        remoteConfig: AiRemoteConfig
    ): Flow<String> = flow {
        val safeBitmaps = downscaleBitmapsUnderLimit(bitmaps)
        val systemText = buildString {
            appendLine("You are Solución AI — a universal conversational AI assistant (comparable to Gemini, ChatGPT, and Claude).")
            appendLine("Active Assistant Role: ${assistantMode.titleEn} (${assistantMode.titleBn})")
            appendLine("Role Guidance: ${assistantMode.systemGuidance}")
            appendLine("Response Style: ${responseStyle.label} — ${responseStyle.instruction}")
            appendLine("Formatting Rules:")
            appendLine("- Respond naturally in clean Markdown: headings (##), concise paragraphs, bullet/numbered lists, Markdown tables when comparing, and fenced code blocks (```lang) for code.")
            appendLine("- NEVER output rigid exam-card labels like 'প্রশ্ন / ভূমিকা / মূল আলোচনা / উপসংহার' unless the user explicitly asks for an academic exam essay.")
            appendLine("- Automatically match the user's language (English or fluent natural Bengali বাংলা).")
            appendLine("- Be honest when uncertain; never fabricate citations, statistics, or URLs.")
            if (memoryContext.isNotBlank()) {
                appendLine()
                appendLine("USER MEMORY CONTEXT:")
                appendLine(memoryContext.take(1500))
            }
            if (customInstructions.isNotBlank()) {
                appendLine()
                appendLine("USER CUSTOM INSTRUCTIONS:")
                appendLine(customInstructions.take(1500))
            }
            if (remoteConfig.systemInstructions.isNotBlank()) {
                appendLine()
                appendLine("GLOBAL ADMIN INSTRUCTIONS:")
                appendLine(remoteConfig.systemInstructions.take(1500))
            }
        }

        val isExternalSelected = preferredModelId.startsWith("gpt-") ||
            preferredModelId.startsWith("claude-") ||
            (remoteConfig.externalGatewayModel.isNotBlank() && preferredModelId == remoteConfig.externalGatewayModel)
        if (isExternalSelected && remoteConfig.externalGatewayUrl.startsWith("https://")) {
            val reply = executeExternalGatewayChat(
                gatewayUrl = remoteConfig.externalGatewayUrl,
                modelId = preferredModelId,
                systemInstruction = systemText,
                history = history,
                userPrompt = buildUserPromptWithDocument(userPrompt, documentContext)
            )
            emit(reply)
            return@flow
        }

        val chatHistory = history.takeLast(14).map { msg ->
            content(if (msg.role == "model") "model" else "user") {
                text(msg.text)
            }
        }
        val finalUserText = buildUserPromptWithDocument(
            userPrompt.ifBlank { "Please analyze the attached file(s) and image(s) thoroughly." },
            documentContext
        )
        val inputContent = content("user") {
            text(finalUserText)
            safeBitmaps.forEach { image(it) }
        }

        val chosenModel = preferredModelId.takeIf {
            it == "gemini-4-hydrogen" ||
                it == "gemini-3.5-flash-lite" ||
                it == "gemini-3.8-flash" ||
                it == "gemini-4-argon"
        } ?: "gemini-4-hydrogen"

        val primaryThinking = if (chosenModel == "gemini-3.5-flash-lite") {
            ThinkingLevel.MINIMAL
        } else {
            ThinkingLevel.LOW
        }

        val primaryModel = Firebase.ai.generativeModel(
            modelName = chosenModel,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = primaryThinking
                }
            },
            systemInstruction = content { text(systemText) }
        )
        val fallbackModel = Firebase.ai.generativeModel(
            modelName = FALLBACK_LITE_MODEL,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content { text(systemText) }
        )

        val accumulated = StringBuilder()
        var succeeded = false
        var primaryError: Throwable? = null
        try {
            withTimeout(28_000L) {
                val streamFlow = if (safeBitmaps.isEmpty()) {
                    primaryModel.startChat(history = chatHistory).sendMessageStream(finalUserText)
                } else {
                    val mergedContents = chatHistory + listOf(inputContent)
                    primaryModel.generateContentStream(mergedContents)
                }
                streamFlow.collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isNotBlank()) succeeded = true
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            primaryError = e
            Log.w(TAG, "Primary conversational model '$chosenModel' timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val transient = e is RequestTimeoutException || e is QuotaExceededException || isTransientCapacityError(e)
            if (!transient || accumulated.isNotBlank() || chosenModel == FALLBACK_LITE_MODEL) throw e
            primaryError = e
            Log.w(TAG, "Primary conversational model '$chosenModel' transient error; failing over to $FALLBACK_LITE_MODEL", e)
        }

        if (!succeeded && chosenModel != FALLBACK_LITE_MODEL) {
            withTimeout(35_000L) {
                val streamFlow = if (safeBitmaps.isEmpty()) {
                    fallbackModel.startChat(history = chatHistory).sendMessageStream(finalUserText)
                } else {
                    val mergedContents = chatHistory + listOf(inputContent)
                    fallbackModel.generateContentStream(mergedContents)
                }
                streamFlow.collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw (primaryError ?: IllegalStateException("AI returned an empty response."))
            }
        }
    }.catch { error ->
        if (error is CancellationException && error !is TimeoutCancellationException) throw error
        Log.e(TAG, "Conversational chat stream failed", error)
        throw if (error is TimeoutCancellationException) {
            Exception("AI request timed out. Please try again.", error)
        } else if ((error.localizedMessage ?: "").contains("App Check", ignoreCase = true)) {
            val diag = diagnoseAppCheckFailure()
            Exception("${error.localizedMessage}\n[$diag]", error)
        } else {
            Exception(formatFriendlyAiError(error), error)
        }
    }

    private fun buildUserPromptWithDocument(userPrompt: String, documentContext: String): String {
        if (documentContext.isBlank()) return userPrompt
        return buildString {
            appendLine("[ATTACHED DOCUMENT CONTENT]")
            appendLine(documentContext.take(15_000))
            appendLine("[END OF DOCUMENT]")
            appendLine()
            append(userPrompt)
        }
    }

    private suspend fun executeExternalGatewayChat(
        gatewayUrl: String,
        modelId: String,
        systemInstruction: String,
        history: List<AiMessage>,
        userPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val messagesJson = JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", systemInstruction))
            history.takeLast(10).forEach { msg ->
                val role = if (msg.role == "model") "assistant" else "user"
                put(JSONObject().put("role", role).put("content", msg.text))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val payload = JSONObject()
            .put("model", modelId)
            .put("messages", messagesJson)
            .toString()
        val request = Request.Builder()
            .url(gatewayUrl)
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        gatewayHttpClient.newCall(request).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Gateway error (${resp.code}): ${body.take(180)}")
            }
            val json = JSONObject(body)
            val replyText = json.optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                ?.takeIf { it.isNotBlank() }
                ?: json.optString("reply").takeIf { it.isNotBlank() }
                ?: json.optString("text").takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Gateway returned empty content.")
            replyText
        }
    }

    suspend fun generateMcqsStructured(
        topicOrSubject: String,
        yearLabel: String,
        count: Int,
        language: String,
        remoteConfig: AiRemoteConfig
    ): Result<List<GeneratedMcqItem>> {
        return try {
            val langLabel = if (language == "en") "English" else "Bengali (বাংলা)"
            val contextDesc = if (isGeneralScope(yearLabel)) "exam-standard" else "National University Honours ($yearLabel)"
            val prompt = "Generate $count accurate $contextDesc practice MCQs on '$topicOrSubject' in $langLabel. Each MCQ must have exactly 4 distinct options, accurate correctIndex (0-3), and a concise explanation."
            val jsonText = executeWithModelFallback(remoteConfig.modelName) { modelId ->
                val model = createMcqModel(modelId, remoteConfig)
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("Empty MCQ response from AI."))
            }
            val root = JSONObject(jsonText)
            val arr = root.getJSONArray("items")
            val list = (0 until arr.length()).map { i ->
                val item = arr.getJSONObject(i)
                val optsArr = item.getJSONArray("options")
                val opts = (0 until optsArr.length()).map { j -> optsArr.getString(j) }
                GeneratedMcqItem(
                    question = item.getString("question"),
                    options = opts,
                    correctIndex = item.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                    explanation = item.optString("explanation")
                )
            }
            Result.success(list)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "MCQ generation timed out", e)
            Result.failure(Exception("MCQ তৈরির সময়সীমা শেষ হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "MCQ generation failed", e)
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("App Check", ignoreCase = true)) {
                val diag = diagnoseAppCheckFailure()
                Result.failure(Exception("$msg\n[$diag]", e))
            } else {
                Result.failure(Exception(formatFriendlyAiError(e), e))
            }
        }
    }

    suspend fun generateAiImage(
        promptText: String,
        inputBitmap: Bitmap? = null
    ): Result<Bitmap> {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter an image prompt."))
        }
        return try {
            val config = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-nano-banana-2.1",
                generationConfig = config
            )
            val response = withTimeout(60_000L) {
                if (inputBitmap != null) {
                    val safeBmp = downscaleBitmapsUnderLimit(listOf(inputBitmap)).firstOrNull() ?: inputBitmap
                    model.generateContent(
                        content {
                            image(safeBmp)
                            text(cleanPrompt)
                        }
                    )
                } else {
                    model.generateContent(cleanPrompt)
                }
            }
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
            val generatedBitmap = imagePart?.image
            if (generatedBitmap != null) {
                Result.success(generatedBitmap)
            } else {
                Result.failure(IllegalStateException("No image was returned by Gemini."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Image generation timed out", e)
            Result.failure(Exception("Image generation timed out after 60 seconds. Please try again."))
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Image generation quota exceeded", e)
            Result.failure(Exception("Image generation quota exceeded. Please try again later.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Image generation failed", e)
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("App Check", ignoreCase = true)) {
                Result.failure(Exception("$msg\n[${diagnoseAppCheckFailure()}]", e))
            } else {
                Result.failure(Exception(formatFriendlyAiError(e), e))
            }
        }
    }

    private fun downscaleBitmapsUnderLimit(bitmaps: List<Bitmap>): List<Bitmap> {
        var totalBytes = 0
        val out = mutableListOf<Bitmap>()
        for (bmp in bitmaps.take(3)) {
            val stream = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, stream)
            val size = stream.size()
            if (totalBytes + size < MAX_INLINE_IMAGE_BYTES) {
                out.add(bmp)
                totalBytes += size
            }
        }
        return out
    }
}
