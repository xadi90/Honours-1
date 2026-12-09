package com.example.ui.navigation

object AppRoutes {
    // Bottom Navigation Tabs
    const val HOME = "home"
    const val AI_SOLVER = "ai_solver"
    const val EXPLORE = "explore"
    const val PDF_LIBRARY = "pdf_library"
    const val BOOKMARKS = "bookmarks"
    const val PROFILE = "profile"

    // Academic & Political Science Screens
    const val POLITICAL_SCIENCE = "political_science"
    const val HONOURS_YEAR = "honours_year/{year}"
    fun honoursYear(year: Int) = "honours_year/$year"

    const val SUBJECT_DETAILS = "subject_details/{subjectId}"
    fun subjectDetails(subjectId: String) = "subject_details/$subjectId"

    const val CHAPTER_DETAILS = "chapter_details/{subjectId}/{chapterId}"
    fun chapterDetails(subjectId: String, chapterId: String) = "chapter_details/$subjectId/$chapterId"

    // AI Screens
    const val AI_CHAT = "ai_chat"
    const val QUESTION_IMAGE_UPLOAD = "question_image_upload"
    const val ANSWER_DETAILS = "answer_details"
    const val AI_BRAIN_STUDIO = "ai_brain_studio?featureId={featureId}"
    fun aiBrainStudio(featureId: String = "universal_ai") = "ai_brain_studio?featureId=$featureId"
    const val UNIVERSAL_TOOL_WORKSPACE = "universal_tool_workspace/{featureId}"
    fun universalToolWorkspace(featureId: String) = "universal_tool_workspace/$featureId"
    const val PRIVACY_CENTER = "privacy_center"

    // PDF Library, Full Book Reader & Exam Results
    const val DEPARTMENT_PDFS = "department_pdfs/{departmentId}?year={year}"
    fun departmentPdfs(departmentId: String, year: Int = 1) = "department_pdfs/$departmentId?year=$year"

    const val FULL_BOOK_READER = "full_book_reader/{pdfId}"
    fun fullBookReader(pdfId: String) = "full_book_reader/$pdfId"

    const val PDF_READER = "pdf_reader/{pdfId}"
    fun pdfReader(pdfId: String) = "pdf_reader/$pdfId"

    const val DOWNLOAD_MANAGER = "download_manager"

    // Exam Preparation, Results & Search
    const val EXAM_RESULTS = "exam_results"
    const val GLOBAL_SEARCH = "global_search"
    const val PREVIOUS_QUESTIONS = "previous_questions"
    const val SUGGESTIONS = "suggestions"
    const val MCQ_PRACTICE = "mcq_practice"
    const val MODEL_TEST = "model_test"

    // Profile, Settings, Info, Student Chat, Sports, Career, News & Daily Tools
    const val SUJAT_ALI_COLLEGE = "sujat_ali_college"
    const val CAMPUS_BOOK = "campus_book"
    const val FOOTBALL_CENTER = "football_center"
    const val JOB_CIRCULARS = "job_circulars"
    const val NEWS_AND_GK = "news_and_gk"
    const val PC_KEYBOARD_LAB = "pc_keyboard_lab"
    const val COMPUTER_SKILLS = "computer_skills"
    const val DAILY_SUPER_TOOLS = "daily_super_tools?tab={tab}"
    fun dailySuperTools(tab: Int = 0) = "daily_super_tools?tab=$tab"
    const val SUPER_HUB = "super_hub?category={category}&toolId={toolId}"
    fun superHub(category: String = "all", toolId: String = "") =
        "super_hub?category=$category&toolId=$toolId"
    const val USER_CHAT_LIST = "user_chat_list"
    const val USER_CHAT_ROOM = "user_chat_room/{chatId}"
    fun userChatRoom(chatId: String) = "user_chat_room/$chatId"
    const val SMS_PLATFORM_HUB = "sms_platform_hub?tab={tab}"
    fun smsPlatformHub(tab: String = "SEND_SMS") = "sms_platform_hub?tab=$tab"
    const val SETTINGS = "settings"
    const val ABOUT_DEVELOPER = "about_developer"

    // Admin Content Management
    const val ADMIN_PASSWORD = "admin_password"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_PDF_UPLOAD = "admin_pdf_upload"
    const val ADMIN_CONTENT_EDITOR = "admin_content_editor"
    const val ADMIN_ANNOUNCEMENTS = "admin_announcements"
    const val ADMIN_REPORTS = "admin_reports"
    const val ADMIN_LIMIT_MANAGEMENT = "admin_limit_management"
    const val ADMIN_COLLEGE_EDITOR = "admin_college_editor"
    const val ADMIN_SMS_MANAGEMENT = "admin_sms_management"
}
