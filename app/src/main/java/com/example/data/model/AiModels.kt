package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AnswerLength(val labelBn: String, val labelEn: String, val guidance: String) {
    SHORT("সংক্ষিপ্ত উত্তর", "Short Answer", "Concise 2-4 mark exam-ready answer (120-180 words)."),
    MEDIUM("মাঝারি উত্তর", "Medium Answer", "Balanced 4-6 mark answer with clear headings (250-400 words)."),
    DETAILED("বিস্তারিত উত্তর", "Detailed Answer", "Comprehensive Honours-level analytical answer (600+ words)."),
    EXAM_READY("পরীক্ষার উপযোগী উত্তর", "Exam-Ready Answer", "Structured for NU 10-mark broad exam format with intro, numbered points, scholar references, examples, and conclusion.")
}

enum class AiTutorMode(val labelBn: String, val labelEn: String, val promptPrefix: String) {
    CHAT("সাধারণ আলোচনা", "Interactive Chat", "Act as an expert National University Political Science & Honours tutor."),
    CONCEPT("ধারণা ব্যাখ্যা", "Explain Concept", "Explain this academic concept clearly with definitions and examples."),
    SUMMARY("অধ্যায় সারসংক্ষেপ", "Chapter Summary", "Provide a structured, concise chapter summary with key takeaways."),
    QUESTION_GEN("প্রশ্ন তৈরি", "Generate Questions", "Generate likely NU Honours Part-A, Part-B, and Part-C exam questions."),
    MCQ_GEN("MCQ তৈরি", "Generate MCQs", "Generate 5 practice MCQs with 4 options, correct answer, and explanation."),
    EVALUATE("উত্তর মূল্যায়ন", "Evaluate Answer", "Evaluate the student's written answer on accuracy, structure, and NU exam readiness, and suggest improvements."),
    STUDY_PLAN("পড়ার পরিকল্পনা", "Study Plan", "Create a practical study & exam revision plan tailored to the student's year and subject.")
}

@Keep
@IgnoreExtraProperties
data class StructuredAiAnswer(
    @DocumentId val id: String = "",
    val userId: String = "",
    val question: String = "",
    val answerLength: String = AnswerLength.EXAM_READY.labelBn,
    val yearLabel: String = "অনার্স ১ম বর্ষ",
    val subjectName: String = "রাষ্ট্রবিজ্ঞান",
    val language: String = "bn",
    val prashno: String = "",
    val bhumika: String = "",
    val mulAlochona: String = "",
    val importantPoints: List<String> = emptyList(),
    val examples: String = "",
    val uposhonghar: String = "",
    val sourceNote: String = "AI-generated academic explanation (verify with official NU syllabus & textbooks).",
    val hasImageInput: Boolean = false,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiConversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val mode: String = AiTutorMode.CHAT.name,
    val subjectName: String = "",
    val yearNumber: Long = 1L,
    val lastMessage: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user", // user | model
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class GeneratedMcqItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class AiAssistantMode(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val systemGuidance: String,
    val samplePrompts: List<String>
) {
    GENERAL_ASSISTANT(
        id = "general_assistant",
        titleEn = "General Assistant",
        titleBn = "সাধারণ সহকারী",
        systemGuidance = "Act as a natural, world-class conversational AI assistant (like Gemini, ChatGPT, and Claude). Give direct, clear, helpful, well-formatted Markdown answers tailored to the user's question in their language.",
        samplePrompts = listOf(
            "Explain quantum computing in simple words",
            "একটি প্রোডাক্টিভ সকালের রুটিন বানিয়ে দাও",
            "Compare SQL vs NoSQL databases in a table"
        )
    ),
    DEEP_REASONING(
        id = "deep_reasoning",
        titleEn = "Deep Reasoning",
        titleBn = "গভীর বিশ্লেষণ",
        systemGuidance = "Think step by step, analyze trade-offs, verify logic carefully, check edge cases, and present a rigorous, structured conclusion using clean Markdown sections.",
        samplePrompts = listOf(
            "Analyze pros and cons of launching a SaaS startup in Bangladesh",
            "Solve this logic & math problem step by step"
        )
    ),
    RESEARCH_ASSISTANT(
        id = "research_assistant",
        titleEn = "Research Assistant",
        titleBn = "গবেষণা সহায়ক",
        systemGuidance = "Provide thorough, neutral, well-organized research synthesis with key findings, comparison tables, methodology insights, and clear caveats about facts that need primary source verification.",
        samplePrompts = listOf(
            "Summarize key trends in renewable energy storage",
            "Research checklist for an undergraduate thesis"
        )
    ),
    PROFESSIONAL_WRITER(
        id = "professional_writer",
        titleEn = "Professional Writer",
        titleBn = "প্রফেশনাল রাইটার",
        systemGuidance = "Write polished, natural, persuasive emails, CVs, essays, reports, articles, and proposals with impeccable tone and clarity in English or Bengali.",
        samplePrompts = listOf(
            "Write a formal job application email for a software role",
            "বাংলায় একটি অফিসিয়াল আবেদনপত্র লিখে দাও"
        )
    ),
    CODING_EXPERT(
        id = "coding_expert",
        titleEn = "Coding Expert",
        titleBn = "কোডিং এক্সপার্ট",
        systemGuidance = "Act as a senior software architect. Provide clean, production-grade code in fenced Markdown blocks, explain complexity, debug errors, and suggest best practices.",
        samplePrompts = listOf(
            "Write a clean Kotlin Coroutine retry helper",
            "Explain REST vs GraphQL with code examples"
        )
    ),
    BUSINESS_CONSULTANT(
        id = "business_consultant",
        titleEn = "Business Consultant",
        titleBn = "বিজনেস কনসালট্যান্ট",
        systemGuidance = "Provide actionable business strategy, SWOT analysis, unit economics, pricing models, marketing funnels, and growth roadmaps.",
        samplePrompts = listOf(
            "Create a 90-day launch plan for an online store",
            "Build a lean business model canvas"
        )
    ),
    CREATIVE_ASSISTANT(
        id = "creative_assistant",
        titleEn = "Creative Assistant",
        titleBn = "ক্রিয়েটিভ অ্যাসিস্ট্যান্ট",
        systemGuidance = "Brainstorm original ideas, scripts, hooks, storytelling angles, UI concepts, slogans, and creative directions.",
        samplePrompts = listOf(
            "Give 10 catchy YouTube video hooks on AI productivity",
            "Write a short inspiring story in Bengali"
        )
    ),
    DOCUMENT_ANALYST(
        id = "document_analyst",
        titleEn = "Document Analyst",
        titleBn = "ডকুমেন্ট বিশ্লেষক",
        systemGuidance = "Analyze uploaded PDFs, DOCX, XLSX, PPTX, TXT, or images thoroughly. Extract key facts, action items, tables, and answer questions strictly based on the provided content.",
        samplePrompts = listOf(
            "Summarize this document in 5 bullet points",
            "Extract all key numbers, dates, and action items"
        )
    ),
    LEARNING_ASSISTANT(
        id = "learning_assistant",
        titleEn = "Learning Assistant",
        titleBn = "শিক্ষা ও টিউটর",
        systemGuidance = "Teach concepts intuitively like a great tutor using analogies, step-by-step breakdowns, practice questions, and exam tips (including NU Honours when asked).",
        samplePrompts = listOf(
            "Teach me touch typing & computer fundamentals fast",
            "Explain Macroeconomics GDP vs GNP with examples"
        )
    ),
    PRODUCTIVITY_ASSISTANT(
        id = "productivity_assistant",
        titleEn = "Personal Productivity",
        titleBn = "প্রোডাক্টিভিটি কোচ",
        systemGuidance = "Design realistic schedules, SOPs, habit plans, priority matrices, meeting summaries, and checklists optimized for busy people.",
        samplePrompts = listOf(
            "Turn my messy notes into a prioritized action plan",
            "Design a weekly time-blocking template"
        )
    ),
    TRANSLATION_ASSISTANT(
        id = "translation_assistant",
        titleEn = "Translation",
        titleBn = "অনুবাদ সহায়ক",
        systemGuidance = "Translate naturally and accurately between Bengali (বাংলা), English, Arabic, Hindi, and other requested languages, preserving meaning, tone, idioms, and formatting.",
        samplePrompts = listOf(
            "Translate this text into fluent, natural বাংলা",
            "Translate this Bengali paragraph into polished formal English"
        )
    )
}

enum class AiResponseStyle(val id: String, val label: String, val instruction: String) {
    BALANCED("balanced", "Balanced", "Use clear Markdown headings, concise paragraphs, and helpful bullets."),
    CONCISE("concise", "Concise", "Be brief, direct, and punchy — avoid fluff."),
    DETAILED("detailed", "Detailed", "Provide deep, thorough explanations with examples and comparisons."),
    STEP_BY_STEP("steps", "Step-by-Step", "Break the answer down into clear numbered steps.")
}

enum class AiProviderType(val id: String, val displayName: String) {
    GEMINI("gemini", "Google Gemini (Firebase AI Logic)"),
    OPENAI_COMPAT("openai", "OpenAI-Compatible Gateway"),
    ANTHROPIC_COMPAT("anthropic", "Anthropic-Compatible Gateway")
}

data class AiModelSpec(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val provider: AiProviderType,
    val supportsImages: Boolean = true,
    val isBuiltInActive: Boolean = true
)

object AiModelCatalog {
    val geminiModels = listOf(
        AiModelSpec(
            id = "gemini-4-hydrogen",
            displayName = "Gemini 4 Hydrogen",
            subtitle = "Flagship reasoning & everyday intelligence",
            provider = AiProviderType.GEMINI,
            supportsImages = true,
            isBuiltInActive = true
        ),
        AiModelSpec(
            id = "gemini-3.5-flash-lite",
            displayName = "Gemini 3.5 Flash-Lite",
            subtitle = "Ultra-fast responses & lightweight chats",
            provider = AiProviderType.GEMINI,
            supportsImages = true,
            isBuiltInActive = true
        ),
        AiModelSpec(
            id = "gemini-3.8-flash",
            displayName = "Gemini 3.8 Flash",
            subtitle = "Balanced speed, coding & structured output",
            provider = AiProviderType.GEMINI,
            supportsImages = true,
            isBuiltInActive = true
        ),
        AiModelSpec(
            id = "gemini-4-argon",
            displayName = "Gemini 4 Argon",
            subtitle = "Deep analysis, complex architecture & strategy",
            provider = AiProviderType.GEMINI,
            supportsImages = true,
            isBuiltInActive = true
        )
    )

    fun externalProviderSlots(remoteConfig: AiRemoteConfig): List<AiModelSpec> {
        val gatewayConfigured = remoteConfig.externalGatewayUrl.isNotBlank() &&
            remoteConfig.externalGatewayUrl.startsWith("https://")
        if (!gatewayConfigured) return emptyList()
        return listOf(
            AiModelSpec(
                id = remoteConfig.externalGatewayModel.ifBlank { "gpt-4o-mini" },
                displayName = remoteConfig.externalGatewayLabel.ifBlank { "Admin Custom AI Gateway" },
                subtitle = "Admin HTTPS Gateway Ready",
                provider = AiProviderType.OPENAI_COMPAT,
                supportsImages = false,
                isBuiltInActive = true
            )
        )
    }

    fun allAvailableModels(remoteConfig: AiRemoteConfig): List<AiModelSpec> =
        geminiModels + externalProviderSlots(remoteConfig)
}

@Keep
@IgnoreExtraProperties
data class AiRemoteConfig(
    val modelName: String = "gemini-3.8-flash",
    val systemInstructions: String = "",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "",
    val allowUserModelSwitch: Boolean = true,
    val externalGatewayUrl: String = "",
    val externalGatewayLabel: String = "",
    val externalGatewayModel: String = ""
)
