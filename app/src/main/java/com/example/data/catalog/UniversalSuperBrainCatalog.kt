package com.example.data.catalog

enum class SuperBrainCategory(
    val key: String,
    val title: String,
    val subtitle: String,
    val rangeLabel: String
) {
    AI_SUPER_BRAIN(
        key = "ai_super_brain",
        title = "AI Super Brain",
        subtitle = "Reasoning, vision, voice, memory & custom experts",
        rangeLabel = "1–20"
    ),
    EVERYDAY_TOOLS(
        key = "everyday_tools",
        title = "Everyday Smart Tools",
        subtitle = "Calculators, converters, QR, OCR, PDF suite & clipboard",
        rangeLabel = "21–40"
    ),
    PRODUCTIVITY_TIME(
        key = "productivity_time",
        title = "Productivity & Time",
        subtitle = "Daily planner, tasks, calendar, habits, Pomodoro & notes",
        rangeLabel = "41–60"
    ),
    BUSINESS_PRO(
        key = "business_pro",
        title = "Business & Professional AI",
        subtitle = "Startups, plans, invoices, proposals, sales & growth",
        rangeLabel = "61–80"
    ),
    CREATIVE_STUDIO(
        key = "creative_studio",
        title = "Creative AI Studio",
        subtitle = "Images, posters, logos, scripts, diagrams & stories",
        rangeLabel = "81–100"
    ),
    WRITING_COMM(
        key = "writing_comm",
        title = "Writing & Communication",
        subtitle = "Grammar, rewrite, CV builder, cover letters & translation",
        rangeLabel = "101–120"
    ),
    RESEARCH_KNOWLEDGE(
        key = "research_knowledge",
        title = "Research & Knowledge",
        subtitle = "Fact-checking, paper synthesis, citations, data & timelines",
        rangeLabel = "121–140"
    ),
    CAREER_GROWTH(
        key = "career_growth",
        title = "Career & Personal Dev",
        subtitle = "Career paths, interview simulator, coding tutor & skills",
        rangeLabel = "141–160"
    ),
    PERSONAL_LIFE(
        key = "personal_life",
        title = "Personal Life & Wellness",
        subtitle = "Budget, expenses, meals, travel, journal & home planner",
        rangeLabel = "161–180"
    ),
    LEARNING_EDU(
        key = "learning_edu",
        title = "Learning & Education",
        subtitle = "Universal tutor, flashcards, quizzes, exams & PDF library",
        rangeLabel = "181–200"
    ),
    PC_KEYBOARD_LAB(
        key = "pc_keyboard_lab",
        title = "PC Keyboard Learning Lab",
        subtitle = "104-key simulator, touch typing courses, speed tests & shortcuts",
        rangeLabel = "201–210"
    ),
    COMPUTER_SKILLS(
        key = "computer_skills",
        title = "Computer Skills Center",
        subtitle = "Windows, Word, Excel, PowerPoint, PDF workflow & cyber safety",
        rangeLabel = "211–220"
    )
}

enum class FeatureExecutionType {
    AI_BRAIN_MODE,
    TOOL_WORKSPACE,
    DEDICATED_ROUTE
}

data class UniversalFeatureSpec(
    val number: Int,
    val id: String,
    val category: SuperBrainCategory,
    val title: String,
    val description: String,
    val keywords: String,
    val executionType: FeatureExecutionType,
    val targetKey: String,
    val aiPersonaHint: String = "",
    val requiresCloudAi: Boolean = false
)

object UniversalSuperBrainCatalog {

    val allFeatures: List<UniversalFeatureSpec> = listOf(
        // ============================================================
        // CATEGORY 1: AI SUPER BRAIN (1–20)
        // ============================================================
        UniversalFeatureSpec(1, "universal_ai", SuperBrainCategory.AI_SUPER_BRAIN, "Universal AI Assistant", "Fast, accurate assistance across any everyday or complex topic", "ai chat assistant universal helper", FeatureExecutionType.AI_BRAIN_MODE, "universal_ai", "Act as Solución Universal AI Assistant: clear, helpful, structured.", true),
        UniversalFeatureSpec(2, "advanced_conversation", SuperBrainCategory.AI_SUPER_BRAIN, "Advanced AI Conversation", "Multi-turn intelligent chat with streaming and follow-ups", "conversation chat streaming", FeatureExecutionType.DEDICATED_ROUTE, "ai_chat", requiresCloudAi = true),
        UniversalFeatureSpec(3, "multi_personality_experts", SuperBrainCategory.AI_SUPER_BRAIN, "Multi-Personality AI Experts", "Switch between Strategist, Engineer, Doctor-info, Legal-info & Designer", "experts persona advisor mentor", FeatureExecutionType.AI_BRAIN_MODE, "multi_personality_experts", "Adopt the requested domain expert persona and provide specialist insight.", true),
        UniversalFeatureSpec(4, "deep_thinking", SuperBrainCategory.AI_SUPER_BRAIN, "Deep Thinking Mode", "Slow, thorough first-principles analysis before answering", "deep think analysis thorough", FeatureExecutionType.AI_BRAIN_MODE, "deep_thinking", "Think deeply step-by-step from first principles, examine edge cases, and present a rigorous analysis.", true),
        UniversalFeatureSpec(5, "advanced_reasoning", SuperBrainCategory.AI_SUPER_BRAIN, "Advanced Reasoning Mode", "Structured logical deduction, tradeoffs, and verification", "logic deduction reasoning", FeatureExecutionType.AI_BRAIN_MODE, "advanced_reasoning", "Break down premises, test assumptions, verify logic chains, and state clear conclusions.", true),
        UniversalFeatureSpec(6, "step_by_step_solver", SuperBrainCategory.AI_SUPER_BRAIN, "Step-by-Step Problem Solver", "Clear sequential breakdown of math, logic, work, or technical issues", "step solver breakdown", FeatureExecutionType.AI_BRAIN_MODE, "step_by_step_solver", "Solve the problem step-by-step with numbered stages and clear intermediate reasoning.", true),
        UniversalFeatureSpec(7, "ai_decision_assistant", SuperBrainCategory.AI_SUPER_BRAIN, "AI Decision Assistant", "Weighted pros/cons matrix, risks, and recommendation", "decision pros cons choice", FeatureExecutionType.AI_BRAIN_MODE, "ai_decision_assistant", "Build a weighted decision matrix, risks, opportunity cost, and actionable recommendation.", true),
        UniversalFeatureSpec(8, "multiple_answer_compare", SuperBrainCategory.AI_SUPER_BRAIN, "Multiple Answer Comparison", "Generate Conservative, Balanced, and Bold approaches side-by-side", "compare answers options alternatives", FeatureExecutionType.AI_BRAIN_MODE, "multiple_answer_compare", "Provide 3 distinct approaches (Practical, Balanced, Ambitious) and compare their tradeoffs.", true),
        UniversalFeatureSpec(9, "context_aware_chat", SuperBrainCategory.AI_SUPER_BRAIN, "Context-Aware Conversation", "Retains active workspace context across follow-up prompts", "context memory chat", FeatureExecutionType.DEDICATED_ROUTE, "ai_chat", requiresCloudAi = true),
        UniversalFeatureSpec(10, "personal_ai_memory", SuperBrainCategory.AI_SUPER_BRAIN, "Personal AI Memory", "Save and toggle personal preferences & bio facts AI remembers", "memory profile preferences control", FeatureExecutionType.TOOL_WORKSPACE, "personal_ai_memory"),
        UniversalFeatureSpec(11, "explain_anything", SuperBrainCategory.AI_SUPER_BRAIN, "Explain Anything", "Clear explanation of any concept at your preferred depth", "explain concept topic", FeatureExecutionType.AI_BRAIN_MODE, "explain_anything", "Explain the concept clearly with intuition, core mechanics, and a real-world example.", true),
        UniversalFeatureSpec(12, "expert_explanation", SuperBrainCategory.AI_SUPER_BRAIN, "Expert Explanation Mode", "Graduate-level precision with technical terminology and nuances", "expert technical deep explanation", FeatureExecutionType.AI_BRAIN_MODE, "expert_explanation", "Provide an expert-level explanation using precise domain terminology and nuance.", true),
        UniversalFeatureSpec(13, "simple_explanation", SuperBrainCategory.AI_SUPER_BRAIN, "Simple Explanation Mode", "Jargon-free everyday analogies anyone can grasp quickly", "eli5 simple easy analogy", FeatureExecutionType.AI_BRAIN_MODE, "simple_explanation", "Explain in simple everyday language with relatable analogies and zero jargon.", true),
        UniversalFeatureSpec(14, "answer_verification", SuperBrainCategory.AI_SUPER_BRAIN, "Answer Verification & Confidence", "Flags certainty levels, assumptions, and claims to verify", "verify uncertainty fact check confidence", FeatureExecutionType.AI_BRAIN_MODE, "answer_verification", "Explicitly label Verified Facts vs Estimates/Assumptions and highlight anything requiring external verification.", true),
        UniversalFeatureSpec(15, "multilingual_ai", SuperBrainCategory.AI_SUPER_BRAIN, "Multilingual AI Assistant", "Seamless assistance across English, বাংলা, Arabic, Spanish & more", "multilingual language bangla english", FeatureExecutionType.AI_BRAIN_MODE, "multilingual_ai", "Respond fluently in the user's requested language with natural idiomatic phrasing.", true),
        UniversalFeatureSpec(16, "ai_voice_conversation", SuperBrainCategory.AI_SUPER_BRAIN, "AI Voice Conversation", "Speak your prompt hands-free and listen via Text-to-Speech", "voice talk microphone tts speech", FeatureExecutionType.TOOL_WORKSPACE, "voice_ai_studio", requiresCloudAi = true),
        UniversalFeatureSpec(17, "image_understanding", SuperBrainCategory.AI_SUPER_BRAIN, "Image Understanding AI", "Upload photos, charts, receipts, or whiteboards for instant AI analysis", "vision image photo ocr analyze", FeatureExecutionType.DEDICATED_ROUTE, "question_image_upload", requiresCloudAi = true),
        UniversalFeatureSpec(18, "document_understanding", SuperBrainCategory.AI_SUPER_BRAIN, "Document Understanding AI", "Analyze pasted text, PDFs, reports, and contracts with AI", "document pdf contract analyze", FeatureExecutionType.AI_BRAIN_MODE, "document_understanding", "Extract key findings, action items, risks, and a structured executive summary from the supplied text.", true),
        UniversalFeatureSpec(19, "smart_conversation_history", SuperBrainCategory.AI_SUPER_BRAIN, "Smart Conversation History", "Search, revisit, export, or manage past AI threads", "history threads archive", FeatureExecutionType.DEDICATED_ROUTE, "ai_chat", requiresCloudAi = true),
        UniversalFeatureSpec(20, "custom_ai_assistant", SuperBrainCategory.AI_SUPER_BRAIN, "Custom AI Assistant Creator", "Build, save, and chat with your own specialized AI agents", "custom agent bot creator persona", FeatureExecutionType.TOOL_WORKSPACE, "custom_agent_builder", requiresCloudAi = true),

        // ============================================================
        // CATEGORY 2: EVERYDAY SMART TOOLS (21–40)
        // ============================================================
        UniversalFeatureSpec(21, "advanced_calculator", SuperBrainCategory.EVERYDAY_TOOLS, "Advanced Calculator", "Full expression calculator with brackets, %, VAT, and discounts", "calculator arithmetic brackets", FeatureExecutionType.TOOL_WORKSPACE, "scientific_expr"),
        UniversalFeatureSpec(22, "scientific_calculator", SuperBrainCategory.EVERYDAY_TOOLS, "Scientific Calculator", "Trigonometry, logs, roots, powers, factorial & constants", "scientific sin cos log sqrt", FeatureExecutionType.TOOL_WORKSPACE, "scientific_calc_pro"),
        UniversalFeatureSpec(23, "universal_unit_converter", SuperBrainCategory.EVERYDAY_TOOLS, "Universal Unit Converter", "Length, weight, area, temperature, volume, speed & digital data", "unit converter length weight temp", FeatureExecutionType.TOOL_WORKSPACE, "universal_units"),
        UniversalFeatureSpec(24, "currency_converter", SuperBrainCategory.EVERYDAY_TOOLS, "Currency Converter", "Live exchange rates across USD, EUR, GBP, BDT, SAR & 30+ currencies", "currency forex exchange rate", FeatureExecutionType.TOOL_WORKSPACE, "live_currency"),
        UniversalFeatureSpec(25, "percentage_calculator", SuperBrainCategory.EVERYDAY_TOOLS, "Percentage Calculator", "Percent of value, % change, markup, and margin calculations", "percentage discount change", FeatureExecutionType.TOOL_WORKSPACE, "percent_change"),
        UniversalFeatureSpec(26, "age_calculator", SuperBrainCategory.EVERYDAY_TOOLS, "Age Calculator", "Exact age in years, months, days, and next birthday countdown", "age birthday years days", FeatureExecutionType.TOOL_WORKSPACE, "age_calc"),
        UniversalFeatureSpec(27, "date_calculator", SuperBrainCategory.EVERYDAY_TOOLS, "Date Calculator", "Days/weeks between dates plus add/subtract business days", "date duration days between", FeatureExecutionType.TOOL_WORKSPACE, "date_duration"),
        UniversalFeatureSpec(28, "time_zone_converter", SuperBrainCategory.EVERYDAY_TOOLS, "Time Zone Converter", "Compare local time across global cities and UTC offsets", "timezone world clock utc", FeatureExecutionType.TOOL_WORKSPACE, "world_clock"),
        UniversalFeatureSpec(29, "qr_code_generator", SuperBrainCategory.EVERYDAY_TOOLS, "QR Code Generator", "Generate crisp scannable QR codes for URLs, Wi-Fi, or text", "qr code generate bitmap", FeatureExecutionType.TOOL_WORKSPACE, "qr_generator"),
        UniversalFeatureSpec(30, "qr_code_scanner", SuperBrainCategory.EVERYDAY_TOOLS, "QR Code Scanner", "Scan QR codes from camera or photo library safely", "qr scanner camera decode", FeatureExecutionType.TOOL_WORKSPACE, "qr_scanner"),
        UniversalFeatureSpec(31, "document_scanner", SuperBrainCategory.EVERYDAY_TOOLS, "Document Scanner", "Capture clean high-contrast document pages and export PDF", "scanner document capture pdf", FeatureExecutionType.TOOL_WORKSPACE, "doc_scanner"),
        UniversalFeatureSpec(32, "image_to_text_ocr", SuperBrainCategory.EVERYDAY_TOOLS, "Image-to-Text OCR", "Extract editable text from images using Vision AI", "ocr image text extract", FeatureExecutionType.DEDICATED_ROUTE, "question_image_upload", requiresCloudAi = true),
        UniversalFeatureSpec(33, "text_to_speech", SuperBrainCategory.EVERYDAY_TOOLS, "Text-to-Speech", "Read articles, notes, or answers aloud with speed control", "tts speak voice audio read", FeatureExecutionType.TOOL_WORKSPACE, "tts_reader"),
        UniversalFeatureSpec(34, "speech_to_text", SuperBrainCategory.EVERYDAY_TOOLS, "Speech-to-Text", "Dictate ideas cleanly into editable text via device mic", "stt dictate speech voice", FeatureExecutionType.TOOL_WORKSPACE, "stt_dictate"),
        UniversalFeatureSpec(35, "pdf_reader", SuperBrainCategory.EVERYDAY_TOOLS, "PDF Reader", "Fast native PDF viewer with page tracking and offline support", "pdf viewer read library", FeatureExecutionType.DEDICATED_ROUTE, "pdf_library"),
        UniversalFeatureSpec(36, "pdf_merger", SuperBrainCategory.EVERYDAY_TOOLS, "PDF Merger", "Combine multiple PDF documents into a single clean PDF", "pdf merge combine pages", FeatureExecutionType.TOOL_WORKSPACE, "pdf_merger"),
        UniversalFeatureSpec(37, "pdf_splitter", SuperBrainCategory.EVERYDAY_TOOLS, "PDF Splitter", "Extract custom page ranges from any selected PDF", "pdf split extract pages", FeatureExecutionType.TOOL_WORKSPACE, "pdf_splitter"),
        UniversalFeatureSpec(38, "pdf_compressor", SuperBrainCategory.EVERYDAY_TOOLS, "PDF Compressor", "Re-render heavy PDFs into lightweight shareable sizes", "pdf compress shrink size", FeatureExecutionType.TOOL_WORKSPACE, "pdf_compressor"),
        UniversalFeatureSpec(39, "file_converter", SuperBrainCategory.EVERYDAY_TOOLS, "File Converter", "Convert Text/Markdown to PDF, CSV to JSON, and image formats", "file convert text pdf json csv", FeatureExecutionType.TOOL_WORKSPACE, "file_converter"),
        UniversalFeatureSpec(40, "smart_clipboard", SuperBrainCategory.EVERYDAY_TOOLS, "Smart Clipboard Manager", "Pin, clean, transform, and reuse recent copied snippets", "clipboard snippets copy paste", FeatureExecutionType.TOOL_WORKSPACE, "smart_clipboard"),

        // ============================================================
        // CATEGORY 3: PRODUCTIVITY & TIME MANAGEMENT (41–60)
        // ============================================================
        UniversalFeatureSpec(41, "ai_daily_planner", SuperBrainCategory.PRODUCTIVITY_TIME, "AI Daily Planner", "Generate realistic time-blocked daily schedules from your goals", "planner schedule timeblock", FeatureExecutionType.AI_BRAIN_MODE, "ai_daily_planner", "Build a realistic, high-leverage time-blocked schedule with breaks and priority buffers.", true),
        UniversalFeatureSpec(42, "smart_todo_manager", SuperBrainCategory.PRODUCTIVITY_TIME, "Smart To-Do Manager", "Create, check off, and organize persistent tasks", "todo task checklist", FeatureExecutionType.TOOL_WORKSPACE, "study_task_planner"),
        UniversalFeatureSpec(43, "task_prioritization", SuperBrainCategory.PRODUCTIVITY_TIME, "Intelligent Task Prioritization", "Score tasks via Eisenhower Matrix (Urgent vs Important)", "eisenhower priority matrix", FeatureExecutionType.AI_BRAIN_MODE, "task_prioritization", "Sort the user's tasks into the Eisenhower Matrix (Do Now, Schedule, Delegate, Drop) with rationale.", true),
        UniversalFeatureSpec(44, "personal_calendar", SuperBrainCategory.PRODUCTIVITY_TIME, "Personal Calendar", "Clean month view, upcoming events, and agenda planner", "calendar events month schedule", FeatureExecutionType.TOOL_WORKSPACE, "personal_calendar"),
        UniversalFeatureSpec(45, "smart_reminders", SuperBrainCategory.PRODUCTIVITY_TIME, "Smart Reminders", "Schedule task & focus reminders cleanly", "reminders alert tasks", FeatureExecutionType.TOOL_WORKSPACE, "study_task_planner"),
        UniversalFeatureSpec(46, "recurring_tasks", SuperBrainCategory.PRODUCTIVITY_TIME, "Recurring Tasks", "Daily, weekly, and monthly repeating checklists", "recurring daily weekly routine", FeatureExecutionType.TOOL_WORKSPACE, "habit_tracker"),
        UniversalFeatureSpec(47, "goal_management", SuperBrainCategory.PRODUCTIVITY_TIME, "Goal Management", "Track OKRs and milestone progress across personal goals", "goals okr milestones", FeatureExecutionType.TOOL_WORKSPACE, "goal_tracker"),
        UniversalFeatureSpec(48, "habit_tracker", SuperBrainCategory.PRODUCTIVITY_TIME, "Habit Tracker", "Build daily streaks with completion history", "habit streak daily", FeatureExecutionType.TOOL_WORKSPACE, "habit_tracker"),
        UniversalFeatureSpec(49, "pomodoro_timer", SuperBrainCategory.PRODUCTIVITY_TIME, "Pomodoro Timer", "Focused 25/45 min work intervals with logged minutes", "pomodoro focus timer", FeatureExecutionType.TOOL_WORKSPACE, "pomodoro_timer"),
        UniversalFeatureSpec(50, "focus_mode", SuperBrainCategory.PRODUCTIVITY_TIME, "Focus Mode", "Distraction-free single-task deep work session timer", "deep work focus distraction free", FeatureExecutionType.TOOL_WORKSPACE, "pomodoro_timer"),
        UniversalFeatureSpec(51, "time_tracking", SuperBrainCategory.PRODUCTIVITY_TIME, "Time Tracking", "Log session durations across projects and focus work", "time log hours duration", FeatureExecutionType.TOOL_WORKSPACE, "time_tracker"),
        UniversalFeatureSpec(52, "daily_productivity_analytics", SuperBrainCategory.PRODUCTIVITY_TIME, "Daily Productivity Analytics", "Today's focus minutes, tasks finished & habit completion score", "analytics daily stats score", FeatureExecutionType.TOOL_WORKSPACE, "productivity_analytics"),
        UniversalFeatureSpec(53, "weekly_productivity_reports", SuperBrainCategory.PRODUCTIVITY_TIME, "Weekly Productivity Reports", "7-day consistency trends and focus distribution summary", "weekly report summary", FeatureExecutionType.TOOL_WORKSPACE, "productivity_analytics"),
        UniversalFeatureSpec(54, "monthly_reports", SuperBrainCategory.PRODUCTIVITY_TIME, "Monthly Reports", "Monthly output, expense, and goal review export", "monthly report review", FeatureExecutionType.TOOL_WORKSPACE, "productivity_analytics"),
        UniversalFeatureSpec(55, "smart_notes", SuperBrainCategory.PRODUCTIVITY_TIME, "Smart Notes", "Clean tagged notes with instant search and persistence", "notes notepad tags markdown", FeatureExecutionType.TOOL_WORKSPACE, "quick_notes_pad"),
        UniversalFeatureSpec(56, "voice_notes", SuperBrainCategory.PRODUCTIVITY_TIME, "Voice Notes", "Record spoken memos directly into saved notes via mic", "voice memo transcribe note", FeatureExecutionType.TOOL_WORKSPACE, "stt_dictate"),
        UniversalFeatureSpec(57, "ai_meeting_summarizer", SuperBrainCategory.PRODUCTIVITY_TIME, "AI Meeting Summarizer", "Turn raw transcripts into decisions, owners & next steps", "meeting notes action items summary", FeatureExecutionType.AI_BRAIN_MODE, "ai_meeting_summarizer", "Summarize the meeting transcript into: Decisions Made, Action Items (Owner + Due), and Open Questions.", true),
        UniversalFeatureSpec(58, "project_management", SuperBrainCategory.PRODUCTIVITY_TIME, "Project Management", "Break projects into milestones, owners, and timelines", "project kanban milestone", FeatureExecutionType.TOOL_WORKSPACE, "project_planner"),
        UniversalFeatureSpec(59, "workflow_builder", SuperBrainCategory.PRODUCTIVITY_TIME, "Workflow Builder", "Design repeatable multi-step AI + checklist automations", "workflow automation template", FeatureExecutionType.TOOL_WORKSPACE, "workflow_builder"),
        UniversalFeatureSpec(60, "personal_routine_manager", SuperBrainCategory.PRODUCTIVITY_TIME, "Personal Routine Manager", "Structure morning, workday, and evening habits cleanly", "routine morning evening schedule", FeatureExecutionType.TOOL_WORKSPACE, "habit_tracker"),

        // ============================================================
        // CATEGORY 4: BUSINESS & PROFESSIONAL AI (61–80)
        // ============================================================
        UniversalFeatureSpec(61, "business_idea_gen", SuperBrainCategory.BUSINESS_PRO, "Business Idea Generator", "Generate validated startup & side-business concepts for your budget", "startup idea business entrepreneur", FeatureExecutionType.AI_BRAIN_MODE, "business_idea_gen", "Generate 5 realistic business ideas matched to user skills/budget with target audience, monetization, and MVP step 1.", true),
        UniversalFeatureSpec(62, "business_plan_gen", SuperBrainCategory.BUSINESS_PRO, "Business Plan Generator", "Structured executive summary, market, ops & 12-month financial roadmap", "business plan executive summary", FeatureExecutionType.AI_BRAIN_MODE, "business_plan_gen", "Draft a crisp investor-ready Business Plan covering Value Prop, Market, GTM, Operations, and Unit Economics.", true),
        UniversalFeatureSpec(63, "startup_assistant", SuperBrainCategory.BUSINESS_PRO, "Startup Assistant", "Validate MVP scope, pricing tiers, and launch checklists", "mvp startup launch", FeatureExecutionType.AI_BRAIN_MODE, "startup_assistant", "Advise as a pragmatic Y Combinator-style startup partner focusing on MVP validation and retention.", true),
        UniversalFeatureSpec(64, "marketing_strategy", SuperBrainCategory.BUSINESS_PRO, "Marketing Strategy Generator", "Full-funnel acquisition channels, hooks, and budget allocation", "marketing funnel growth strategy", FeatureExecutionType.AI_BRAIN_MODE, "marketing_strategy", "Create a practical go-to-market strategy with positioning, channels, messaging pillars, and KPIs.", true),
        UniversalFeatureSpec(65, "business_name_gen", SuperBrainCategory.BUSINESS_PRO, "Business Name Generator", "Distinctive brand names with positioning & domain ideas", "brand name business naming", FeatureExecutionType.AI_BRAIN_MODE, "business_name_gen", "Generate 12 memorable, trademark-friendly business names grouped by Modern, Minimal, and Descriptive styles.", true),
        UniversalFeatureSpec(66, "brand_identity_assistant", SuperBrainCategory.BUSINESS_PRO, "Brand Identity Assistant", "Define tone of voice, tagline, palette & messaging pillars", "brand voice identity guidelines", FeatureExecutionType.AI_BRAIN_MODE, "brand_identity_assistant", "Craft brand positioning, voice attributes, primary tagline options, and target audience persona.", true),
        UniversalFeatureSpec(67, "customer_support_reply", SuperBrainCategory.BUSINESS_PRO, "Customer Support Response", "Empathetic, policy-aligned replies for tricky client messages", "support reply client ticket", FeatureExecutionType.AI_BRAIN_MODE, "customer_support_reply", "Write calm, empathetic, solution-oriented customer support responses (Short & Detailed variants).", true),
        UniversalFeatureSpec(68, "professional_email", SuperBrainCategory.BUSINESS_PRO, "Professional Email Writer", "Clear executive emails for outreach, follow-up, and negotiation", "email outreach follow up formal", FeatureExecutionType.AI_BRAIN_MODE, "professional_email", "Write a crisp, persuasive professional email with subject line options and clear CTA.", true),
        UniversalFeatureSpec(69, "invoice_generator", SuperBrainCategory.BUSINESS_PRO, "Invoice Generator", "Create clean itemized business invoices & export printable PDF", "invoice billing pdf client", FeatureExecutionType.TOOL_WORKSPACE, "invoice_builder"),
        UniversalFeatureSpec(70, "business_proposal", SuperBrainCategory.BUSINESS_PRO, "Business Proposal Creator", "Tailored client proposals with scope, timeline & pricing", "proposal client pitch contract", FeatureExecutionType.AI_BRAIN_MODE, "business_proposal", "Draft a clean B2B proposal: Problem, Proposed Solution, Deliverables, Timeline, Investment, and Terms.", true),
        UniversalFeatureSpec(71, "financial_planning", SuperBrainCategory.BUSINESS_PRO, "Financial Planning Assistant", "Cashflow projections, burn rate, and break-even analysis", "financial cashflow burn roi", FeatureExecutionType.TOOL_WORKSPACE, "roi_breakeven"),
        UniversalFeatureSpec(72, "business_data_analysis", SuperBrainCategory.BUSINESS_PRO, "Business Data Analysis", "Analyze metrics, cohorts, margins, and anomalies from pasted figures", "data metrics kpi analysis", FeatureExecutionType.AI_BRAIN_MODE, "business_data_analysis", "Interpret business numbers to uncover trends, bottlenecks, margin drivers, and next recommendations.", true),
        UniversalFeatureSpec(73, "sales_strategy", SuperBrainCategory.BUSINESS_PRO, "Sales Strategy Assistant", "Discovery call scripts, objection handling & cold outreach sequences", "sales objection cold outreach", FeatureExecutionType.AI_BRAIN_MODE, "sales_strategy", "Provide consultative sales messaging, top objection responses, and a 3-step follow-up sequence.", true),
        UniversalFeatureSpec(74, "social_marketing_planner", SuperBrainCategory.BUSINESS_PRO, "Social Media Marketing Planner", "7-day content calendar across LinkedIn, Instagram & YouTube", "social media calendar marketing", FeatureExecutionType.AI_BRAIN_MODE, "social_marketing_planner", "Build a structured 7-day multi-platform content plan with hooks, formats, and CTAs.", true),
        UniversalFeatureSpec(75, "competitor_research", SuperBrainCategory.BUSINESS_PRO, "Competitor Research Assistant", "SWOT matrix, positioning gaps & differentiation angles", "competitor swot market gap", FeatureExecutionType.AI_BRAIN_MODE, "competitor_research", "Conduct a structured SWOT and differentiation gap analysis cleanly.", true),
        UniversalFeatureSpec(76, "freelancing_assistant", SuperBrainCategory.BUSINESS_PRO, "Freelancing Assistant", "Winning Upwork/Fiverr proposals, pricing & client onboarding", "freelance gig proposal rate", FeatureExecutionType.AI_BRAIN_MODE, "freelancing_assistant", "Help craft high-converting freelance bids, scope boundaries, and hourly/fixed pricing.", true),
        UniversalFeatureSpec(77, "client_communication", SuperBrainCategory.BUSINESS_PRO, "Client Communication Assistant", "Status updates, scope-creep pushback & milestone approvals", "client status update communication", FeatureExecutionType.AI_BRAIN_MODE, "client_communication", "Draft polite, firm client communications covering updates, delays, or scope adjustments.", true),
        UniversalFeatureSpec(78, "project_proposal", SuperBrainCategory.BUSINESS_PRO, "Project Proposal Generator", "Technical or consulting project brief with milestones & risks", "project proposal sowe scope", FeatureExecutionType.AI_BRAIN_MODE, "project_proposal", "Generate a structured project Statement of Work (Objectives, Scope, Milestones, Risks).", true),
        UniversalFeatureSpec(79, "professional_doc_creator", SuperBrainCategory.BUSINESS_PRO, "Professional Document Creator", "SOPs, company policies, memos, and press releases -> PDF", "sop policy memo pdf document", FeatureExecutionType.TOOL_WORKSPACE, "pro_doc_builder"),
        UniversalFeatureSpec(80, "business_growth_advisor", SuperBrainCategory.BUSINESS_PRO, "Business Growth Advisor", "Retention loops, pricing experiments, and expansion levers", "growth scaling retention pricing", FeatureExecutionType.AI_BRAIN_MODE, "business_growth_advisor", "Identify high-ROI growth experiments across acquisition, activation, pricing, and retention.", true),

        // ============================================================
        // CATEGORY 5: CREATIVE AI STUDIO (81–100)
        // ============================================================
        UniversalFeatureSpec(81, "ai_image_gen", SuperBrainCategory.CREATIVE_STUDIO, "AI Image Generator", "Describe scenes or product visuals and generate clean prompt specs & art", "image generate art visual", FeatureExecutionType.AI_BRAIN_MODE, "ai_image_gen", "Generate rich visual art direction & image output cleanly.", true),
        UniversalFeatureSpec(82, "ai_image_editor", SuperBrainCategory.CREATIVE_STUDIO, "AI Image Editor", "Upload a photo for retouch guidance, enhancement & crop", "edit photo enhance filter", FeatureExecutionType.TOOL_WORKSPACE, "image_studio_editor"),
        UniversalFeatureSpec(83, "background_remover", SuperBrainCategory.CREATIVE_STUDIO, "Background Remover", "Inspect photos and create clean cutout/transparent edge prep", "background remove cutout transparent", FeatureExecutionType.TOOL_WORKSPACE, "image_studio_editor"),
        UniversalFeatureSpec(84, "ai_poster_designer", SuperBrainCategory.CREATIVE_STUDIO, "AI Poster Designer", "Design clean typographic posters & export high-res PNG/PDF", "poster flyer layout design", FeatureExecutionType.TOOL_WORKSPACE, "poster_studio"),
        UniversalFeatureSpec(85, "logo_design_assistant", SuperBrainCategory.CREATIVE_STUDIO, "Logo Design Assistant", "Brand symbol concepts, SVG paths, typography & color tokens", "logo brand mark svg design", FeatureExecutionType.AI_BRAIN_MODE, "logo_design_assistant", "Create 3 distinct minimalist logo concepts with geometric symbolism, typography pairing, and hex codes.", true),
        UniversalFeatureSpec(86, "social_post_creator", SuperBrainCategory.CREATIVE_STUDIO, "Social Media Post Creator", "Platform-tailored posts, hooks, carousels & hashtags", "instagram linkedin carousel post", FeatureExecutionType.AI_BRAIN_MODE, "social_post_creator", "Write engaging, fluff-free social media posts tailored for LinkedIn, X, and Instagram.", true),
        UniversalFeatureSpec(87, "thumbnail_creator", SuperBrainCategory.CREATIVE_STUDIO, "Thumbnail Creator", "High-CTR thumbnail layouts, headline hooks & contrast specs", "youtube thumbnail ctr hook", FeatureExecutionType.AI_BRAIN_MODE, "thumbnail_creator", "Design 3 high-CTR video thumbnail concepts (3-word visual hook, focal subject, color contrast).", true),
        UniversalFeatureSpec(88, "infographic_gen", SuperBrainCategory.CREATIVE_STUDIO, "Infographic Generator", "Structure dense data into clear visual blocks & hierarchy", "infographic data visual layout", FeatureExecutionType.AI_BRAIN_MODE, "infographic_gen", "Convert complex facts into a structured infographic blueprint (Title, Stat Callouts, Flow, Footer).", true),
        UniversalFeatureSpec(89, "presentation_designer", SuperBrainCategory.CREATIVE_STUDIO, "Presentation Designer", "Slide-by-slide pitch deck outline, headlines & speaker notes", "slides pitch deck powerpoint", FeatureExecutionType.AI_BRAIN_MODE, "presentation_designer", "Generate a clean 8–10 slide presentation outline with slide title, max 3 bullets per slide, visual cue, and speaker notes.", true),
        UniversalFeatureSpec(90, "diagram_generator", SuperBrainCategory.CREATIVE_STUDIO, "Diagram Generator", "Generate system architecture, ER, and sequence diagrams (Mermaid)", "diagram architecture mermaid sequence", FeatureExecutionType.AI_BRAIN_MODE, "diagram_generator", "Produce clean Mermaid.js diagram code plus an explanation of components and data flow.", true),
        UniversalFeatureSpec(91, "flowchart_generator", SuperBrainCategory.CREATIVE_STUDIO, "Flowchart Generator", "Convert processes into clear decision flowcharts", "flowchart process steps mermaid", FeatureExecutionType.AI_BRAIN_MODE, "flowchart_generator", "Build a clear decision-tree / process flowchart using clean Mermaid flowchart syntax and step descriptions.", true),
        UniversalFeatureSpec(92, "mind_map_creator", SuperBrainCategory.CREATIVE_STUDIO, "Mind Map Creator", "Visual hierarchical mind map branches for any concept", "mind map brainstorm branches", FeatureExecutionType.TOOL_WORKSPACE, "mind_map_canvas"),
        UniversalFeatureSpec(93, "video_script_gen", SuperBrainCategory.CREATIVE_STUDIO, "Video Script Generator", "Hook-Body-CTA scripts for Reels, Shorts, and YouTube", "video script youtube reels", FeatureExecutionType.AI_BRAIN_MODE, "video_script_gen", "Write a tightly paced video script with 3-second hook, visual cues, voiceover, and CTA.", true),
        UniversalFeatureSpec(94, "storyboard_creator", SuperBrainCategory.CREATIVE_STUDIO, "Storyboard Creator", "Scene-by-scene shot list, framing, audio & pacing", "storyboard shot list film", FeatureExecutionType.AI_BRAIN_MODE, "storyboard_creator", "Break the concept into numbered storyboard frames (Camera Shot, Action, Audio/Dialogue, Duration).", true),
        UniversalFeatureSpec(95, "advertisement_creator", SuperBrainCategory.CREATIVE_STUDIO, "Advertisement Creator", "AIDA/PAS ad copy for Meta, Google, and print campaigns", "ad copy meta google campaign", FeatureExecutionType.AI_BRAIN_MODE, "advertisement_creator", "Write high-converting ad variations using AIDA and PAS frameworks with headlines and primary text.", true),
        UniversalFeatureSpec(96, "creative_writing", SuperBrainCategory.CREATIVE_STUDIO, "Creative Writing Assistant", "Polish narrative voice, pacing, dialogue & sensory detail", "fiction creative writing editing", FeatureExecutionType.AI_BRAIN_MODE, "creative_writing", "Co-write or critique creative prose with vivid imagery, strong pacing, and authentic dialogue.", true),
        UniversalFeatureSpec(97, "story_generator", SuperBrainCategory.CREATIVE_STUDIO, "Story Generator", "Original short stories with compelling arcs and characters", "story fiction plot character", FeatureExecutionType.AI_BRAIN_MODE, "story_generator", "Craft an original narrative story with clear setting, conflict, character arc, and resolution.", true),
        UniversalFeatureSpec(98, "poetry_generator", SuperBrainCategory.CREATIVE_STUDIO, "Poetry Generator", "Compose lyrical verse, sonnets, or Bengali/English poetry", "poem poetry verse sonnet", FeatureExecutionType.AI_BRAIN_MODE, "poetry_generator", "Compose expressive, rhythmically balanced poetry matching the user's requested mood and form.", true),
        UniversalFeatureSpec(99, "content_idea_gen", SuperBrainCategory.CREATIVE_STUDIO, "Content Idea Generator", "Endless evergreen & trend angles tailored to your niche", "content ideas topics hooks", FeatureExecutionType.AI_BRAIN_MODE, "content_idea_gen", "Generate 15 high-engagement content ideas grouped by Educational, Contrarian, Case Study, and How-To.", true),
        UniversalFeatureSpec(100, "brand_content_studio", SuperBrainCategory.CREATIVE_STUDIO, "Brand Content Studio", "Maintain consistent brand voice across all campaign assets", "brand studio campaign copy", FeatureExecutionType.AI_BRAIN_MODE, "brand_content_studio", "Create a unified brand campaign kit (Tagline, Hero Copy, Social Caption, Email Announcement).", true),

        // ============================================================
        // CATEGORY 6: WRITING & COMMUNICATION (101–120)
        // ============================================================
        UniversalFeatureSpec(101, "ai_writing_assistant", SuperBrainCategory.WRITING_COMM, "AI Writing Assistant", "Draft, edit, and structure any document with clarity", "write draft document assistant", FeatureExecutionType.AI_BRAIN_MODE, "ai_writing_assistant", "Help plan, draft, and polish clear, compelling writing tailored to the reader.", true),
        UniversalFeatureSpec(102, "grammar_checker", SuperBrainCategory.WRITING_COMM, "Grammar Checker", "Catch grammar, punctuation, and agreement issues with explanations", "grammar syntax proofread", FeatureExecutionType.AI_BRAIN_MODE, "grammar_checker", "Return the corrected text followed by a concise bulleted list explaining each grammar fix.", true),
        UniversalFeatureSpec(103, "spell_checker", SuperBrainCategory.WRITING_COMM, "Spell Checker", "Fix typos cleanly across English and Bengali text", "spelling typos proofread", FeatureExecutionType.AI_BRAIN_MODE, "spell_checker", "Correct every spelling and typographical error while preserving original meaning and tone.", true),
        UniversalFeatureSpec(104, "text_rewriter", SuperBrainCategory.WRITING_COMM, "Text Rewriter", "Paraphrase paragraphs for clarity, originality & flow", "paraphrase rewrite polish", FeatureExecutionType.AI_BRAIN_MODE, "text_rewriter", "Rewrite the text for maximum clarity and flow, offering 2 clean variations.", true),
        UniversalFeatureSpec(105, "text_summarizer", SuperBrainCategory.WRITING_COMM, "Text Summarizer", "Distill long articles into executive bullets & TL;DR", "summarize tldr key takeaways", FeatureExecutionType.AI_BRAIN_MODE, "text_summarizer", "Summarize the input into a 1-sentence TL;DR plus 3–5 crisp key takeaways.", true),
        UniversalFeatureSpec(106, "text_expander", SuperBrainCategory.WRITING_COMM, "Text Expander", "Turn brief bullet notes into well-structured prose", "expand elaborate draft", FeatureExecutionType.AI_BRAIN_MODE, "text_expander", "Expand the brief notes into coherent, well-paced paragraphs without fluff.", true),
        UniversalFeatureSpec(107, "tone_changer", SuperBrainCategory.WRITING_COMM, "Tone Changer", "Shift writing to Executive, Friendly, Academic, or Concise", "tone formal casual persuasive", FeatureExecutionType.AI_BRAIN_MODE, "tone_changer", "Rewrite the supplied message in the requested tone while keeping the facts unchanged.", true),
        UniversalFeatureSpec(108, "pro_letter_writer", SuperBrainCategory.WRITING_COMM, "Professional Letter Writer", "Formal applications, recommendation, HR & bank letters", "letter formal application hr", FeatureExecutionType.TOOL_WORKSPACE, "bd_letter_templates"),
        UniversalFeatureSpec(109, "cv_builder", SuperBrainCategory.WRITING_COMM, "CV Builder", "Create clean, ATS-friendly resumes and export PDF", "cv resume biodata pdf", FeatureExecutionType.TOOL_WORKSPACE, "cv_resume_builder"),
        UniversalFeatureSpec(110, "resume_optimizer", SuperBrainCategory.WRITING_COMM, "Resume Optimizer", "Improve impact metrics, action verbs & ATS keyword match", "ats resume bullet optimize", FeatureExecutionType.AI_BRAIN_MODE, "resume_optimizer", "Critique the resume bullets and rewrite them with strong action verbs and measurable impact.", true),
        UniversalFeatureSpec(111, "cover_letter_gen", SuperBrainCategory.WRITING_COMM, "Cover Letter Generator", "Tailor persuasive cover letters to specific job descriptions", "cover letter job apply", FeatureExecutionType.AI_BRAIN_MODE, "cover_letter_gen", "Write a concise, tailored 3-paragraph cover letter linking user experience to the role requirements.", true),
        UniversalFeatureSpec(112, "speech_writer", SuperBrainCategory.WRITING_COMM, "Speech Writer", "Keynotes, toasts, presentations & public speaking drafts", "speech keynote presentation", FeatureExecutionType.AI_BRAIN_MODE, "speech_writer", "Craft a memorable spoken-word speech with strong opening, narrative rhythm, and closing.", true),
        UniversalFeatureSpec(113, "essay_writer", SuperBrainCategory.WRITING_COMM, "Essay Writer", "Well-argued essays with thesis, evidence & counterpoints", "essay thesis argument", FeatureExecutionType.AI_BRAIN_MODE, "essay_writer", "Write a structured analytical essay with thesis statement, topic sentences, evidence, and synthesis.", true),
        UniversalFeatureSpec(114, "article_writer", SuperBrainCategory.WRITING_COMM, "Article Writer", "Long-form editorial articles with clear subheadings & depth", "article editorial journalism", FeatureExecutionType.AI_BRAIN_MODE, "article_writer", "Write a publication-grade article with compelling headline, scannable subheadings, and depth.", true),
        UniversalFeatureSpec(115, "blog_writer", SuperBrainCategory.WRITING_COMM, "Blog Writer", "Reader-friendly, SEO-structured blog posts with examples", "blog post seo reader", FeatureExecutionType.AI_BRAIN_MODE, "blog_writer", "Draft a clean, practical blog post with helpful examples, clear headings, and takeaway summary.", true),
        UniversalFeatureSpec(116, "translation_assistant", SuperBrainCategory.WRITING_COMM, "Translation Assistant", "Context-accurate translation preserving nuance across languages", "translate bangla english spanish", FeatureExecutionType.AI_BRAIN_MODE, "translation_assistant", "Provide an accurate, natural translation plus brief notes on any idioms or formal equivalents.", true),
        UniversalFeatureSpec(117, "vocabulary_assistant", SuperBrainCategory.WRITING_COMM, "Vocabulary Assistant", "Word nuances, synonyms, collocations & practical usage", "vocabulary synonyms idioms", FeatureExecutionType.TOOL_WORKSPACE, "vocab_daily"),
        UniversalFeatureSpec(118, "language_practice_partner", SuperBrainCategory.WRITING_COMM, "Language Practice Partner", "Interactive conversational practice with gentle corrections", "language practice conversation", FeatureExecutionType.AI_BRAIN_MODE, "language_practice_partner", "Act as a supportive language partner: reply naturally in the target language and gently fix mistakes.", true),
        UniversalFeatureSpec(119, "pronunciation_assistant", SuperBrainCategory.WRITING_COMM, "Pronunciation Assistant", "Phonetic IPA breakdown, syllable stress & spoken TTS audio", "pronunciation ipa audio speak", FeatureExecutionType.TOOL_WORKSPACE, "tts_reader"),
        UniversalFeatureSpec(120, "communication_coach", SuperBrainCategory.WRITING_COMM, "Professional Communication Coach", "Master difficult conversations, feedback & executive presence", "communication coaching feedback", FeatureExecutionType.AI_BRAIN_MODE, "communication_coach", "Coach the user on clear, diplomatic, confident phrasing for high-stakes workplace communication.", true),

        // ============================================================
        // CATEGORY 7: RESEARCH & KNOWLEDGE (121–140)
        // ============================================================
        UniversalFeatureSpec(121, "ai_research_assistant", SuperBrainCategory.RESEARCH_KNOWLEDGE, "AI Research Assistant", "Synthesize topics, key literature themes & research questions", "research synthesis literature", FeatureExecutionType.AI_BRAIN_MODE, "ai_research_assistant", "Provide a structured research overview distinguishing established consensus from open debates.", true),
        UniversalFeatureSpec(122, "web_research_assistant", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Web Research Assistant", "Explore live news, world facts & structured briefing packs", "web news briefing current affairs", FeatureExecutionType.DEDICATED_ROUTE, "news_and_gk"),
        UniversalFeatureSpec(123, "fact_checking", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Fact-Checking Assistant", "Evaluate claims, inspect logic & list what needs source verification", "fact check verify claim", FeatureExecutionType.AI_BRAIN_MODE, "fact_checking", "Break the claim into verifiable sub-claims, assess plausibility, and flag primary sources to double-check.", true),
        UniversalFeatureSpec(124, "paper_summarizer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Research Paper Summarizer", "Extract Hypothesis, Methodology, Findings & Limitations", "paper abstract methodology findings", FeatureExecutionType.AI_BRAIN_MODE, "paper_summarizer", "Summarize the paper cleanly under: Objective, Methodology, Key Findings, and Limitations.", true),
        UniversalFeatureSpec(125, "document_analyzer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Document Analyzer", "Deep structural breakdown of policies, agreements & briefs", "analyze document contract", FeatureExecutionType.AI_BRAIN_MODE, "document_analyzer", "Analyze the document for key clauses, obligations, risks, and action points.", true),
        UniversalFeatureSpec(126, "research_topic_gen", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Research Topic Generator", "Novel, feasible research questions & thesis hypotheses", "thesis topic research gap", FeatureExecutionType.AI_BRAIN_MODE, "research_topic_gen", "Propose 6 focused research questions with scope, suggested methodology, and potential impact.", true),
        UniversalFeatureSpec(127, "citation_manager", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Citation Manager", "Format and organize APA, MLA & Chicago references", "citation apa mla chicago", FeatureExecutionType.TOOL_WORKSPACE, "citation_gen"),
        UniversalFeatureSpec(128, "bibliography_gen", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Bibliography Generator", "Build clean multi-source bibliographies ready to copy", "bibliography works cited references", FeatureExecutionType.TOOL_WORKSPACE, "citation_gen"),
        UniversalFeatureSpec(129, "data_interpretation", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Data Interpretation Assistant", "Explain tables, survey outputs, and correlation vs causation", "data table interpret insights", FeatureExecutionType.AI_BRAIN_MODE, "data_interpretation", "Interpret the dataset or table accurately, highlight anomalies, and warn against correlation fallacies.", true),
        UniversalFeatureSpec(130, "statistical_helper", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Statistical Analysis Helper", "Mean, median, variance, standard deviation & range analyzer", "statistics mean median std dev", FeatureExecutionType.TOOL_WORKSPACE, "stats_analyzer"),
        UniversalFeatureSpec(131, "knowledge_explorer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Knowledge Explorer", "Explore interconnected ideas across disciplines", "knowledge encyclopedia explore", FeatureExecutionType.AI_BRAIN_MODE, "knowledge_explorer", "Present a cross-disciplinary overview connecting history, science, economics, and modern applications.", true),
        UniversalFeatureSpec(132, "historical_timeline", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Historical Timeline Generator", "Chronological milestones and turning points for any era", "history timeline chronology events", FeatureExecutionType.AI_BRAIN_MODE, "historical_timeline", "Generate a clean chronological timeline with dates, turning points, and historical impact.", true),
        UniversalFeatureSpec(133, "science_explorer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Science Explorer", "Periodic elements, physics laws & natural phenomena", "science physics chemistry biology", FeatureExecutionType.TOOL_WORKSPACE, "periodic_table"),
        UniversalFeatureSpec(134, "technology_explorer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Technology Explorer", "Understand AI, cloud, cybersecurity & modern systems architecture", "tech architecture cloud ai", FeatureExecutionType.AI_BRAIN_MODE, "technology_explorer", "Explain the technology's architecture, real use cases, tradeoffs, and future trajectory.", true),
        UniversalFeatureSpec(135, "concept_comparison", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Concept Comparison", "Side-by-side matrix comparing two ideas, tools, or theories", "compare versus difference matrix", FeatureExecutionType.AI_BRAIN_MODE, "concept_comparison", "Compare both subjects across Definition, Strengths, Weaknesses, Best Use Cases, and Verdict.", true),
        UniversalFeatureSpec(136, "knowledge_graph", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Knowledge Graph Creator", "Map relationships between entities, causes, and subtopics", "graph concept map nodes", FeatureExecutionType.AI_BRAIN_MODE, "knowledge_graph", "Map key entities and directed relationships in structured outline + Mermaid graph format.", true),
        UniversalFeatureSpec(137, "personal_knowledge_lib", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Personal Knowledge Library", "Access saved documents, bookmarks, PDFs & offline notes", "knowledge library bookmarks saved", FeatureExecutionType.DEDICATED_ROUTE, "pdf_library"),
        UniversalFeatureSpec(138, "book_summarizer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Smart Book Summarizer", "Distill non-fiction or academic books into core frameworks", "book summary chapter takeaways", FeatureExecutionType.AI_BRAIN_MODE, "book_summarizer", "Summarize the book's Big Idea, 5 Core Frameworks, Actionable Takeaways, and Who Should Read It.", true),
        UniversalFeatureSpec(139, "information_organizer", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Information Organizer", "Turn messy brain-dumps into clean structured taxonomies", "organize structure outline tags", FeatureExecutionType.AI_BRAIN_MODE, "information_organizer", "Reorganize unstructured notes into clean hierarchical headings, tags, and action items.", true),
        UniversalFeatureSpec(140, "research_report_gen", SuperBrainCategory.RESEARCH_KNOWLEDGE, "Research Report Generator", "Compile structured reports and export formatted PDFs", "research report export pdf", FeatureExecutionType.TOOL_WORKSPACE, "pro_doc_builder"),

        // ============================================================
        // CATEGORY 8: CAREER & PERSONAL DEVELOPMENT (141–160)
        // ============================================================
        UniversalFeatureSpec(141, "career_guidance", SuperBrainCategory.CAREER_GROWTH, "Career Guidance", "Tailored career direction based on strengths, market & goals", "career advice mentor direction", FeatureExecutionType.AI_BRAIN_MODE, "career_guidance", "Provide grounded, realistic career guidance considering skills, market demand, and 6-month steps.", true),
        UniversalFeatureSpec(142, "career_path_explorer", SuperBrainCategory.CAREER_GROWTH, "Career Path Explorer", "Explore roles, growth ladders & daily realities across industries", "career roadmap roles ladder", FeatureExecutionType.AI_BRAIN_MODE, "career_path_explorer", "Map career progression levels, required competencies, and realistic transition paths.", true),
        UniversalFeatureSpec(143, "skill_gap_analyzer", SuperBrainCategory.CAREER_GROWTH, "Skill Gap Analyzer", "Compare your current skills against target role requirements", "skill gap roadmap readiness", FeatureExecutionType.AI_BRAIN_MODE, "skill_gap_analyzer", "Identify Missing Core Skills, Quick Wins, and a 90-day Bridge Plan between current state and target role.", true),
        UniversalFeatureSpec(144, "dev_plan_gen", SuperBrainCategory.CAREER_GROWTH, "Personalized Development Plans", "30-60-90 day professional skill growth plan", "development 30 60 90 day plan", FeatureExecutionType.AI_BRAIN_MODE, "dev_plan_gen", "Create a structured 30-60-90 day personal development plan with weekly milestones.", true),
        UniversalFeatureSpec(145, "job_prep_assistant", SuperBrainCategory.CAREER_GROWTH, "Job Preparation Assistant", "Browse live job circulars, eligibility & exam prep tools", "jobs circulars preparation career", FeatureExecutionType.DEDICATED_ROUTE, "job_circulars"),
        UniversalFeatureSpec(146, "interview_simulator", SuperBrainCategory.CAREER_GROWTH, "Interview Simulator", "Mock technical & behavioral interviews tailored to your role", "interview mock practice behavioral", FeatureExecutionType.AI_BRAIN_MODE, "interview_simulator", "Conduct an interactive mock interview: ask one realistic question at a time or evaluate user answers.", true),
        UniversalFeatureSpec(147, "interview_feedback", SuperBrainCategory.CAREER_GROWTH, "Interview Feedback", "STAR-method scoring and sharper framing for your answers", "interview feedback star method", FeatureExecutionType.AI_BRAIN_MODE, "interview_feedback", "Score the interview answer on Clarity, STAR Structure, Impact, and provide a stronger rewrite.", true),
        UniversalFeatureSpec(148, "portfolio_builder", SuperBrainCategory.CAREER_GROWTH, "Portfolio Builder", "Structure case studies, project summaries & personal bio", "portfolio case study projects", FeatureExecutionType.AI_BRAIN_MODE, "portfolio_builder", "Turn project bullets into an impactful case study (Problem, Process, Solution, Measurable Outcome).", true),
        UniversalFeatureSpec(149, "freelancing_career", SuperBrainCategory.CAREER_GROWTH, "Freelancing Career Guide", "Niche positioning, remittance/FX planning & client retention", "freelancer remittance usd career", FeatureExecutionType.TOOL_WORKSPACE, "freelancer_bdt"),
        UniversalFeatureSpec(150, "leadership_dev", SuperBrainCategory.CAREER_GROWTH, "Leadership Development", "Delegation, 1-on-1 frameworks & conflict resolution", "leadership management delegation", FeatureExecutionType.AI_BRAIN_MODE, "leadership_dev", "Offer practical management and leadership frameworks for teams, 1:1s, and difficult decisions.", true),
        UniversalFeatureSpec(151, "comm_skills_trainer", SuperBrainCategory.CAREER_GROWTH, "Communication Skills Trainer", "Sharpen concise speaking, active listening & persuasion", "speaking storytelling assertiveness", FeatureExecutionType.AI_BRAIN_MODE, "comm_skills_trainer", "Provide actionable drills and phrasing upgrades to elevate clarity and persuasion.", true),
        UniversalFeatureSpec(152, "coding_tutor", SuperBrainCategory.CAREER_GROWTH, "Coding Tutor", "Learn Kotlin, Python, JS, SQL & DSA from clear explanations", "coding python kotlin javascript", FeatureExecutionType.AI_BRAIN_MODE, "coding_tutor", "Teach programming concepts clearly with clean, idiomatic examples and practice exercises.", true),
        UniversalFeatureSpec(153, "programming_solver", SuperBrainCategory.CAREER_GROWTH, "Programming Problem Solver", "Debug errors, optimize time complexity & solve algorithms", "debug algorithm complexity bug", FeatureExecutionType.AI_BRAIN_MODE, "programming_solver", "Diagnose bugs, analyze Big-O complexity, and provide clean tested code fixes.", true),
        UniversalFeatureSpec(154, "code_explainer", SuperBrainCategory.CAREER_GROWTH, "Code Explainer", "Line-by-line walkthrough plus JSON/Base64/Binary dev helpers", "code explain developer json", FeatureExecutionType.TOOL_WORKSPACE, "dev_toolkit"),
        UniversalFeatureSpec(155, "tech_docs_assistant", SuperBrainCategory.CAREER_GROWTH, "Technical Documentation", "Generate crisp READMEs, API specs & architecture RFCs", "readme api docs rfc", FeatureExecutionType.AI_BRAIN_MODE, "tech_docs_assistant", "Write clean developer documentation (Overview, Setup, API Reference, Examples).", true),
        UniversalFeatureSpec(156, "skill_tracker", SuperBrainCategory.CAREER_GROWTH, "Professional Skill Tracker", "Log practice hours and track skill mastery milestones", "skill progress hours tracker", FeatureExecutionType.TOOL_WORKSPACE, "goal_tracker"),
        UniversalFeatureSpec(157, "job_desc_analyzer", SuperBrainCategory.CAREER_GROWTH, "Job Description Analyzer", "Decode key skills, red flags & interview focus from any JD", "jd analyzer keywords job", FeatureExecutionType.AI_BRAIN_MODE, "job_desc_analyzer", "Extract Core Requirements, Nice-to-Haves, Hidden Priorities, and Likely Interview Topics from the JD.", true),
        UniversalFeatureSpec(158, "salary_research", SuperBrainCategory.CAREER_GROWTH, "Salary Research Assistant", "Evaluate offers, take-home tax & negotiation scripts", "salary offer negotiation tax", FeatureExecutionType.AI_BRAIN_MODE, "salary_research", "Help evaluate compensation packages, negotiation scripts, and counter-offer framing.", true),
        UniversalFeatureSpec(159, "personal_branding", SuperBrainCategory.CAREER_GROWTH, "Personal Branding Assistant", "Optimize LinkedIn headlines, About bios & thought leadership", "linkedin bio personal brand", FeatureExecutionType.AI_BRAIN_MODE, "personal_branding", "Craft compelling LinkedIn headlines, concise About sections, and positioning themes.", true),
        UniversalFeatureSpec(160, "personal_growth_companion", SuperBrainCategory.CAREER_GROWTH, "Personal Growth Companion", "Reflective prompts for discipline, mindset & quarterly reviews", "mindset growth reflection", FeatureExecutionType.AI_BRAIN_MODE, "personal_growth_companion", "Act as a grounded personal growth partner helping turn aspirations into weekly systems.", true),

        // ============================================================
        // CATEGORY 9: PERSONAL LIFE & WELLNESS (161–180)
        // ============================================================
        UniversalFeatureSpec(161, "personal_budget", SuperBrainCategory.PERSONAL_LIFE, "Personal Budget Planner", "Allocate income cleanly using 50-30-20 & custom rules", "budget planner 50 30 20 salary", FeatureExecutionType.TOOL_WORKSPACE, "budget_50_30_20"),
        UniversalFeatureSpec(162, "expense_tracker", SuperBrainCategory.PERSONAL_LIFE, "Expense Tracker", "Log daily income & expenses with category summaries", "expense income ledger tracker", FeatureExecutionType.TOOL_WORKSPACE, "expense_ledger"),
        UniversalFeatureSpec(163, "savings_goal_manager", SuperBrainCategory.PERSONAL_LIFE, "Savings Goal Manager", "Plan emergency funds, DPS & target savings timelines", "savings target goal emergency fund", FeatureExecutionType.TOOL_WORKSPACE, "savings_goals"),
        UniversalFeatureSpec(164, "shopping_list", SuperBrainCategory.PERSONAL_LIFE, "Shopping List", "Clean interactive grocery and shopping checklist with prices", "shopping grocery checklist", FeatureExecutionType.TOOL_WORKSPACE, "shopping_list"),
        UniversalFeatureSpec(165, "meal_planner", SuperBrainCategory.PERSONAL_LIFE, "Meal Planner", "Plan balanced weekly meals and calorie/macro targets", "meal plan weekly nutrition", FeatureExecutionType.TOOL_WORKSPACE, "meal_planner"),
        UniversalFeatureSpec(166, "recipe_assistant", SuperBrainCategory.PERSONAL_LIFE, "Recipe Assistant", "Generate tasty recipes from ingredients you already have", "recipe cook ingredients kitchen", FeatureExecutionType.AI_BRAIN_MODE, "recipe_assistant", "Suggest practical step-by-step recipes using the available ingredients with prep time and tips.", true),
        UniversalFeatureSpec(167, "travel_planner", SuperBrainCategory.PERSONAL_LIFE, "Travel Planner", "Build day-by-day itineraries, packing lists & transit tips", "travel itinerary packing trip", FeatureExecutionType.AI_BRAIN_MODE, "travel_planner", "Build a realistic day-by-day travel itinerary with transit notes, packing checklist, and local tips.", true),
        UniversalFeatureSpec(168, "trip_budget_calc", SuperBrainCategory.PERSONAL_LIFE, "Trip Budget Calculator", "Estimate fuel, transport, stay, food & group per-person split", "trip cost fuel split travel", FeatureExecutionType.TOOL_WORKSPACE, "fuel_trip_cost"),
        UniversalFeatureSpec(169, "personal_journal", SuperBrainCategory.PERSONAL_LIFE, "Personal Journal", "Private searchable daily entries saved on your device", "journal diary private thoughts", FeatureExecutionType.TOOL_WORKSPACE, "personal_journal"),
        UniversalFeatureSpec(170, "gratitude_journal", SuperBrainCategory.PERSONAL_LIFE, "Gratitude Journal", "Daily 3-gratitude reflection log to build calm perspective", "gratitude mindfulness journal", FeatureExecutionType.TOOL_WORKSPACE, "gratitude_journal"),
        UniversalFeatureSpec(171, "daily_reflection", SuperBrainCategory.PERSONAL_LIFE, "Daily Reflection Assistant", "Guided evening check-in & mental clarity coaching", "reflection evening review mindfulness", FeatureExecutionType.AI_BRAIN_MODE, "daily_reflection", "Guide a calm, structured 3-minute daily reflection (Wins, Lessons, One Focus Tomorrow).", true),
        UniversalFeatureSpec(172, "decision_comparison", SuperBrainCategory.PERSONAL_LIFE, "Decision Comparison Tool", "Score life or purchase options objectively with custom weights", "compare options decision score", FeatureExecutionType.TOOL_WORKSPACE, "decision_matrix"),
        UniversalFeatureSpec(173, "personal_goal_tracker", SuperBrainCategory.PERSONAL_LIFE, "Personal Goal Tracker", "Visual progress bars for fitness, reading & savings goals", "goals milestone tracker", FeatureExecutionType.TOOL_WORKSPACE, "goal_tracker"),
        UniversalFeatureSpec(174, "daily_routine_assistant", SuperBrainCategory.PERSONAL_LIFE, "Daily Routine Assistant", "BMI, hydration, prayer/wellness & sleep cycle calculators", "health bmi water sleep wellness", FeatureExecutionType.TOOL_WORKSPACE, "health_wellness_hub"),
        UniversalFeatureSpec(175, "reading_tracker", SuperBrainCategory.PERSONAL_LIFE, "Reading Tracker", "Calculate finish dates and track books in progress", "reading pages books tracker", FeatureExecutionType.TOOL_WORKSPACE, "reading_speed_est"),
        UniversalFeatureSpec(176, "personal_bookmarks", SuperBrainCategory.PERSONAL_LIFE, "Personal Bookmarks", "Central hub for saved AI answers, PDFs & study items", "bookmarks saved collection", FeatureExecutionType.DEDICATED_ROUTE, "bookmarks"),
        UniversalFeatureSpec(177, "smart_shopping_assistant", SuperBrainCategory.PERSONAL_LIFE, "Smart Shopping Assistant", "Compare unit prices, discounts & VAT before buying", "discount vat price compare", FeatureExecutionType.TOOL_WORKSPACE, "discount_calc"),
        UniversalFeatureSpec(178, "home_organization", SuperBrainCategory.PERSONAL_LIFE, "Home Organization Planner", "Room-by-room cleaning, maintenance & declutter checklists", "home chores cleaning checklist", FeatureExecutionType.TOOL_WORKSPACE, "home_planner"),
        UniversalFeatureSpec(179, "event_planner", SuperBrainCategory.PERSONAL_LIFE, "Event Planner", "Plan events with guest budget, run-of-show & task checklist", "event party wedding checklist", FeatureExecutionType.AI_BRAIN_MODE, "event_planner", "Build a complete event execution plan: Timeline, Checklist, Budget Breakdown, and Contingency Tips.", true),
        UniversalFeatureSpec(180, "life_organizer", SuperBrainCategory.PERSONAL_LIFE, "Personal Life Organizer", "Unified hub connecting tasks, calendar, budget & community chat", "life dashboard organizer", FeatureExecutionType.DEDICATED_ROUTE, "daily_super_tools"),

        // ============================================================
        // CATEGORY 10: LEARNING & EDUCATION (181–200) — Supporting Category
        // ============================================================
        UniversalFeatureSpec(181, "universal_learning_hub", SuperBrainCategory.LEARNING_EDU, "Universal Learning Hub", "Explore structured courses, syllabi & exam results across subjects", "learning hub courses syllabus", FeatureExecutionType.DEDICATED_ROUTE, "exam_results"),
        UniversalFeatureSpec(182, "ai_subject_tutor", SuperBrainCategory.LEARNING_EDU, "AI Subject Tutor", "Interactive explanations for any school, college, or university topic", "tutor learn subject study ai", FeatureExecutionType.DEDICATED_ROUTE, "ai_chat", requiresCloudAi = true),
        UniversalFeatureSpec(183, "personalized_learning_plans", SuperBrainCategory.LEARNING_EDU, "Personalized Learning Plans", "Custom multi-week study & mastery roadmaps for any subject", "learning roadmap syllabus plan", FeatureExecutionType.AI_BRAIN_MODE, "personalized_learning_plans", "Design a realistic week-by-week learning plan with resources, milestones, and practice checkpoints.", true),
        UniversalFeatureSpec(184, "interactive_lessons", SuperBrainCategory.LEARNING_EDU, "Interactive Lessons", "Bite-sized conceptual lessons with comprehension checks", "lessons interactive guide", FeatureExecutionType.AI_BRAIN_MODE, "interactive_lessons", "Teach as an interactive tutor: deliver a concise concept lesson then ask 1 check-for-understanding question.", true),
        UniversalFeatureSpec(185, "smart_flashcards", SuperBrainCategory.LEARNING_EDU, "Smart Flashcards", "Create and flip active-recall flashcards on any topic", "flashcards active recall memory", FeatureExecutionType.TOOL_WORKSPACE, "quick_flashcards"),
        UniversalFeatureSpec(186, "practice_quiz_gen", SuperBrainCategory.LEARNING_EDU, "Practice Quiz Generator", "Generate timed MCQ quizzes with instant answer explanations", "quiz mcq practice", FeatureExecutionType.DEDICATED_ROUTE, "mcq_practice"),
        UniversalFeatureSpec(187, "mock_examination", SuperBrainCategory.LEARNING_EDU, "Mock Examination", "Full simulated timed exams with score history", "model test mock exam", FeatureExecutionType.DEDICATED_ROUTE, "model_test"),
        UniversalFeatureSpec(188, "question_bank", SuperBrainCategory.LEARNING_EDU, "Question Bank", "Browse previous-year exam questions & key suggestions", "question bank previous suggestions", FeatureExecutionType.DEDICATED_ROUTE, "previous_questions"),
        UniversalFeatureSpec(189, "ai_answer_evaluation", SuperBrainCategory.LEARNING_EDU, "AI Answer Evaluation", "Paste your practice answer for rubric grading & feedback", "grade evaluate feedback essay", FeatureExecutionType.AI_BRAIN_MODE, "ai_answer_evaluation", "Evaluate the student's written answer constructively: Strength, Missing Points, Score Estimate, and Model Upgrade.", true),
        UniversalFeatureSpec(190, "study_schedule_gen", SuperBrainCategory.LEARNING_EDU, "Study Schedule Generator", "Weekly study hours & exam countdown planner", "study hours exam countdown", FeatureExecutionType.TOOL_WORKSPACE, "study_hour_planner"),
        UniversalFeatureSpec(191, "educational_pdf_lib", SuperBrainCategory.LEARNING_EDU, "Educational PDF Library", "Browse and download full textbooks & study PDFs offline", "pdf library books download", FeatureExecutionType.DEDICATED_ROUTE, "pdf_library"),
        UniversalFeatureSpec(192, "topic_explanations", SuperBrainCategory.LEARNING_EDU, "Topic-Based Explanations", "Structured chapter summaries and exam-ready notes", "topics chapters summaries", FeatureExecutionType.DEDICATED_ROUTE, "political_science"),
        UniversalFeatureSpec(193, "learning_progress", SuperBrainCategory.LEARNING_EDU, "Learning Progress Tracker", "Track attendance %, test scores & completed books", "progress attendance scores", FeatureExecutionType.TOOL_WORKSPACE, "class_attendance"),
        UniversalFeatureSpec(194, "revision_planner", SuperBrainCategory.LEARNING_EDU, "Revision Planner", "Scientific 1-3-7-21 day spaced repetition dates", "revision spaced repetition", FeatureExecutionType.TOOL_WORKSPACE, "spaced_revision"),
        UniversalFeatureSpec(195, "mind_map_learning", SuperBrainCategory.LEARNING_EDU, "Mind Map Learning", "Turn dense chapters into visual recall branches", "mind map visual study", FeatureExecutionType.TOOL_WORKSPACE, "mind_map_canvas"),
        UniversalFeatureSpec(196, "math_problem_solver", SuperBrainCategory.LEARNING_EDU, "Mathematics Problem Solver", "Quadratic equations, GCD/LCM, percentages & step-by-step algebra", "math algebra equation solver", FeatureExecutionType.TOOL_WORKSPACE, "quadratic_solver"),
        UniversalFeatureSpec(197, "science_learning", SuperBrainCategory.LEARNING_EDU, "Science Learning Assistant", "Periodic table, formulas & concept breakdowns", "science chemistry physics biology", FeatureExecutionType.TOOL_WORKSPACE, "periodic_table"),
        UniversalFeatureSpec(198, "language_learning", SuperBrainCategory.LEARNING_EDU, "Language Learning Assistant", "Grammar drills, vocabulary flashcards & translation practice", "english bangla language learn", FeatureExecutionType.TOOL_WORKSPACE, "vocab_daily"),
        UniversalFeatureSpec(199, "history_geography", SuperBrainCategory.LEARNING_EDU, "History & Geography Explorer", "Interactive timelines, world time zones & GK explorer", "history geography world gk", FeatureExecutionType.AI_BRAIN_MODE, "history_geography", "Provide rich, verified historical context and geographical significance cleanly.", true),
        UniversalFeatureSpec(200, "personal_learning_companion", SuperBrainCategory.LEARNING_EDU, "Personal Learning Companion", "NU CGPA/GPA calculators, campus club & study group chat", "cgpa gpa companion study", FeatureExecutionType.TOOL_WORKSPACE, "nu_cgpa"),

        // ============================================================
        // CATEGORY 11: PC KEYBOARD LEARNING LAB (201–210)
        // ============================================================
        UniversalFeatureSpec(201, "pc_keyboard_simulator", SuperBrainCategory.PC_KEYBOARD_LAB, "Interactive PC Keyboard Simulator", "Practice on a real Compact or 104-key desktop keyboard on your phone", "pc keyboard simulator 104 key typing", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(202, "touch_typing_courses", SuperBrainCategory.PC_KEYBOARD_LAB, "Guided Touch Typing Courses", "Step-by-step Home Row, Top Row, Bottom Row & full-sentence mastery", "touch typing lessons home row", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(203, "typing_speed_test_30s", SuperBrainCategory.PC_KEYBOARD_LAB, "Timed Typing Speed Test", "Measure real WPM, CPM & accuracy across 15s to 5-minute tests", "wpm cpm typing speed test", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(204, "shortcut_trainer_lab", SuperBrainCategory.PC_KEYBOARD_LAB, "PC Shortcut Key Trainer", "Interactive Ctrl+C/V/Z, Alt+Tab, Win+D, Word & Excel drills", "keyboard shortcuts ctrl alt win", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(205, "typing_arcade_games", SuperBrainCategory.PC_KEYBOARD_LAB, "8 Interactive Typing Games", "Falling Words, Word Race, Accuracy & Error-Free Streak games", "typing games falling words speed", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(206, "typing_weak_keys_heatmap", SuperBrainCategory.PC_KEYBOARD_LAB, "Weak Keys & Speed Analytics", "Spot high-error keys and track daily typing progress streaks", "analytics weak keys heatmap wpm", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(207, "avro_bengali_typing_guide", SuperBrainCategory.PC_KEYBOARD_LAB, "Avro Phonetic Bangla Guide", "Master Bengali PC phonetic rules (k->ক, kh->খ, o->অ) rapidly", "avro bangla phonetic keyboard", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(208, "mobile_to_pc_transition", SuperBrainCategory.PC_KEYBOARD_LAB, "Mobile-to-PC Transition Lab", "Finger placement zones & physical desk posture guide without a PC", "mobile to pc transition finger zones", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(209, "numpad_data_entry_drill", SuperBrainCategory.PC_KEYBOARD_LAB, "Numeric Keypad Drill", "Practice rapid accounting and spreadsheet number entry on 104-key numpad", "numpad data entry spreadsheet numbers", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),
        UniversalFeatureSpec(210, "coding_syntax_typing", SuperBrainCategory.PC_KEYBOARD_LAB, "Programming Symbols Typing", "Drill brackets, braces, arrows, and symbols cleanly for coding", "coding symbols brackets typing", FeatureExecutionType.DEDICATED_ROUTE, "pc_keyboard_lab"),

        // ============================================================
        // CATEGORY 12: COMPUTER SKILLS CENTER (211–220)
        // ============================================================
        UniversalFeatureSpec(211, "computer_basics_mod", SuperBrainCategory.COMPUTER_SKILLS, "Computer Basics & Hardware", "Understand CPU, RAM, SSD storage, peripherals & safe power handling", "computer basics hardware ram cpu ssd", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(212, "windows_os_mastery", SuperBrainCategory.COMPUTER_SKILLS, "Windows OS Mastery", "Desktop shortcuts, Start menu search, snapping windows & settings", "windows operating system desktop", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(213, "ms_word_essentials", SuperBrainCategory.COMPUTER_SKILLS, "MS Word & Document Styling", "Margins, headings, styles, tables, page numbers & PDF export", "ms word document formatting styles", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(214, "excel_formulas_lab", SuperBrainCategory.COMPUTER_SKILLS, "Excel Basics & Formulas", "SUM, AVERAGE, IF, VLOOKUP, Freeze Panes & chart creation", "excel spreadsheet formulas vlookup", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(215, "powerpoint_design_lab", SuperBrainCategory.COMPUTER_SKILLS, "PowerPoint Slide Craft", "Minimal slide layouts, Slide Master, transitions & presenter view", "powerpoint slides presentation design", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(216, "pdf_workflow_pro", SuperBrainCategory.COMPUTER_SKILLS, "PDF Workflow Mastery", "Create, merge, split, compress, and convert documents reliably", "pdf workflow convert merge split", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(217, "file_folder_management", SuperBrainCategory.COMPUTER_SKILLS, "File & Folder Organization", "Clean naming conventions, ZIP archives, cloud backup & search", "files folders zip backup organization", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(218, "system_troubleshooting_lab", SuperBrainCategory.COMPUTER_SKILLS, "Troubleshooting & Maintenance", "Fix frozen apps via Task Manager, Wi-Fi resets & storage cleanup", "troubleshooting task manager fix pc", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(219, "cyber_safety_antivirus", SuperBrainCategory.COMPUTER_SKILLS, "Cyber Safety & Antivirus", "Spot phishing links, manage passwords & enable 2FA security", "cybersecurity phishing antivirus 2fa", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills"),
        UniversalFeatureSpec(220, "office_productivity_workflow", SuperBrainCategory.COMPUTER_SKILLS, "Modern Office Productivity", "Email etiquette, cloud drive sharing, video calls & backup routines", "office productivity remote work cloud", FeatureExecutionType.DEDICATED_ROUTE, "computer_skills")
    )

    fun searchFeatures(query: String, category: SuperBrainCategory? = null): List<UniversalFeatureSpec> {
        val base = if (category == null) allFeatures else allFeatures.filter { it.category == category }
        val q = query.trim().lowercase()
        if (q.isBlank()) return base
        return base.filter { f ->
            f.title.lowercase().contains(q) ||
                f.description.lowercase().contains(q) ||
                f.keywords.lowercase().contains(q) ||
                f.number.toString() == q ||
                f.category.title.lowercase().contains(q)
        }
    }

    fun findByIdOrTarget(idOrTarget: String): UniversalFeatureSpec? =
        allFeatures.firstOrNull { it.id == idOrTarget || it.targetKey == idOrTarget }
}
