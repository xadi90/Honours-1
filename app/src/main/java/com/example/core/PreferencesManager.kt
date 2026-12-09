package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AttendanceCourse
import com.example.data.model.ExpenseEntry
import com.example.data.model.ExpenseType
import com.example.data.model.JobCategoryFilter
import com.example.data.model.JobCircularItem
import com.example.data.model.QuickNoteItem
import com.example.data.model.StudyPlannerTask
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "honours_solution_prefs")

data class AdminLockoutState(
    val failedAttempts: Int = 0,
    val lockoutUntilMs: Long = 0L
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_PREF = stringPreferencesKey("language_pref")
        val SEARCH_HISTORY = stringSetPreferencesKey("search_history")
        val RECENT_PDF_IDS = stringPreferencesKey("recent_pdf_ids")
        val RECENT_SUBJECT_IDS = stringPreferencesKey("recent_subject_ids")
        val ADMIN_FAILED_ATTEMPTS = intPreferencesKey("admin_failed_attempts")
        val ADMIN_LOCKOUT_UNTIL_MS = longPreferencesKey("admin_lockout_until_ms")
        val ADMIN_UNLOCKED_UNTIL_MS = longPreferencesKey("admin_unlocked_until_ms")
        val VERIFIED_OTP_UID = stringPreferencesKey("verified_otp_uid")
        val FAVORITE_FOOTBALL_MATCHES = stringSetPreferencesKey("favorite_football_matches")
        val SAVED_JOB_CIRCULARS_JSON = stringPreferencesKey("saved_job_circulars_json")
        val STUDY_TASKS_JSON = stringPreferencesKey("study_tasks_json")
        val ATTENDANCE_COURSES_JSON = stringPreferencesKey("attendance_courses_json")
        val TOTAL_FOCUS_MINUTES = intPreferencesKey("total_focus_minutes")
        val PREFERRED_DISTRICT_ID = stringPreferencesKey("preferred_district_id")
        val EXPENSE_ENTRIES_JSON = stringPreferencesKey("expense_entries_json")
        val QUICK_NOTES_JSON = stringPreferencesKey("quick_notes_json")
        val FAVORITE_SUPER_TOOLS = stringSetPreferencesKey("favorite_super_tools")
        val RECENT_SUPER_TOOLS = stringPreferencesKey("recent_super_tools")
        val AI_MEMORY_ENABLED = booleanPreferencesKey("ai_memory_enabled")
        val AI_MEMORY_NOTES = stringPreferencesKey("ai_memory_notes")
        val CUSTOM_AI_AGENTS_JSON = stringPreferencesKey("custom_ai_agents_json")
        val RECENT_UNIVERSAL_FEATURES = stringPreferencesKey("recent_universal_features")
        val FAVORITE_UNIVERSAL_FEATURES = stringSetPreferencesKey("favorite_universal_features")
        val UNIVERSAL_WORKSPACE_STORE_JSON = stringPreferencesKey("universal_workspace_store_json")
        val SELECTED_AI_MODEL_ID = stringPreferencesKey("selected_ai_model_id")
        val AI_RESPONSE_STYLE = stringPreferencesKey("ai_response_style")
        val AI_CUSTOM_INSTRUCTIONS = stringPreferencesKey("ai_custom_instructions")
        val AI_MUTED_MEMORY_CONVS = stringSetPreferencesKey("ai_muted_memory_convs")
        val KEYBOARD_PROGRESS_JSON = stringPreferencesKey("keyboard_progress_json")
        val COMPLETED_COMPUTER_SKILLS = stringSetPreferencesKey("completed_computer_skills")
        val NOTIF_STUDY_REMINDERS = booleanPreferencesKey("notif_study_reminders")
        val NOTIF_JOB_ALERTS = booleanPreferencesKey("notif_job_alerts")
        val NOTIF_APP_UPDATES = booleanPreferencesKey("notif_app_updates")
        val CLOUD_LEARNING_SYNC_ENABLED = booleanPreferencesKey("cloud_learning_sync_enabled")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val themeMode: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        AppThemeMode.fromKey(prefs[Keys.THEME_MODE])
    }

    val languagePref: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE_PREF] ?: "bn_en"
    }

    val searchHistory: Flow<List<String>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.SEARCH_HISTORY] ?: emptySet()).toList().sorted()
    }

    val recentPdfIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECENT_PDF_IDS]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val recentSubjectIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECENT_SUBJECT_IDS]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val verifiedOtpUid: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.VERIFIED_OTP_UID]
    }

    val favoriteFootballMatches: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_FOOTBALL_MATCHES] ?: emptySet()
    }

    val preferredDistrictId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.PREFERRED_DISTRICT_ID]?.takeIf { it.isNotBlank() } ?: "dhaka"
    }

    val totalFocusMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.TOTAL_FOCUS_MINUTES] ?: 0
    }

    val savedJobCirculars: Flow<List<JobCircularItem>> = context.dataStore.data.map { prefs ->
        parseSavedJobsJson(prefs[Keys.SAVED_JOB_CIRCULARS_JSON])
    }

    val studyTasks: Flow<List<StudyPlannerTask>> = context.dataStore.data.map { prefs ->
        parseStudyTasksJson(prefs[Keys.STUDY_TASKS_JSON])
    }

    val attendanceCourses: Flow<List<AttendanceCourse>> = context.dataStore.data.map { prefs ->
        parseAttendanceJson(prefs[Keys.ATTENDANCE_COURSES_JSON])
    }

    val expenseEntries: Flow<List<ExpenseEntry>> = context.dataStore.data.map { prefs ->
        parseExpensesJson(prefs[Keys.EXPENSE_ENTRIES_JSON])
    }

    val quickNotes: Flow<List<QuickNoteItem>> = context.dataStore.data.map { prefs ->
        parseQuickNotesJson(prefs[Keys.QUICK_NOTES_JSON])
    }

    val favoriteSuperToolIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_SUPER_TOOLS] ?: emptySet()
    }

    val recentSuperToolIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECENT_SUPER_TOOLS]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val aiMemoryEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AI_MEMORY_ENABLED] ?: true
    }

    val aiMemoryNotes: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.AI_MEMORY_NOTES] ?: ""
    }

    val customAiAgentsJson: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.CUSTOM_AI_AGENTS_JSON] ?: ""
    }

    val recentUniversalFeatureIds: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.RECENT_UNIVERSAL_FEATURES]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val favoriteUniversalFeatureIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_UNIVERSAL_FEATURES] ?: emptySet()
    }

    val universalWorkspaceStore: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.UNIVERSAL_WORKSPACE_STORE_JSON] ?: return@map emptyMap()
        runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val it = obj.keys()
                while (it.hasNext()) {
                    val k = it.next()
                    put(k, obj.optString(k))
                }
            }
        }.getOrDefault(emptyMap())
    }

    val selectedAiModelId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SELECTED_AI_MODEL_ID]?.takeIf { it.isNotBlank() } ?: "gemini-4-hydrogen"
    }

    val aiResponseStyle: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.AI_RESPONSE_STYLE]?.takeIf { it.isNotBlank() } ?: "balanced"
    }

    val aiCustomInstructions: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.AI_CUSTOM_INSTRUCTIONS] ?: ""
    }

    val mutedMemoryConversationIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.AI_MUTED_MEMORY_CONVS] ?: emptySet()
    }

    val keyboardProgressJson: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.KEYBOARD_PROGRESS_JSON] ?: ""
    }

    val completedComputerSkills: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.COMPLETED_COMPUTER_SKILLS] ?: emptySet()
    }

    val notifStudyReminders: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIF_STUDY_REMINDERS] ?: true
    }

    val notifJobAlerts: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIF_JOB_ALERTS] ?: true
    }

    val notifAppUpdates: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIF_APP_UPDATES] ?: true
    }

    val cloudLearningSyncEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.CLOUD_LEARNING_SYNC_ENABLED] ?: true
    }

    val adminLockoutState: Flow<AdminLockoutState> = context.dataStore.data.map { prefs ->
        AdminLockoutState(
            failedAttempts = prefs[Keys.ADMIN_FAILED_ATTEMPTS] ?: 0,
            lockoutUntilMs = prefs[Keys.ADMIN_LOCKOUT_UNTIL_MS] ?: 0L
        )
    }

    fun getPdfReadingProgress(pdfId: String): Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[intPreferencesKey("pdf_page_$pdfId")] ?: 0
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setVerifiedOtpUid(uid: String?) {
        context.dataStore.edit { prefs ->
            if (uid.isNullOrBlank()) {
                prefs.remove(Keys.VERIFIED_OTP_UID)
            } else {
                prefs[Keys.VERIFIED_OTP_UID] = uid
            }
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setLanguagePref(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_PREF] = lang }
    }

    suspend fun setPreferredDistrictId(districtId: String) {
        context.dataStore.edit { it[Keys.PREFERRED_DISTRICT_ID] = districtId }
    }

    suspend fun addFocusMinutes(minutes: Int) {
        if (minutes <= 0) return
        context.dataStore.edit { prefs ->
            prefs[Keys.TOTAL_FOCUS_MINUTES] = (prefs[Keys.TOTAL_FOCUS_MINUTES] ?: 0) + minutes
        }
    }

    suspend fun toggleSaveJobCircular(item: JobCircularItem) {
        context.dataStore.edit { prefs ->
            val current = parseSavedJobsJson(prefs[Keys.SAVED_JOB_CIRCULARS_JSON]).toMutableList()
            val idx = current.indexOfFirst { it.id == item.id || it.url == item.url }
            if (idx >= 0) {
                current.removeAt(idx)
            } else {
                current.add(0, item)
                if (current.size > 60) {
                    current.removeAt(current.lastIndex)
                }
            }
            prefs[Keys.SAVED_JOB_CIRCULARS_JSON] = serializeSavedJobsJson(current)
        }
    }

    suspend fun addStudyTask(title: String, subject: String) {
        val clean = title.trim()
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = parseStudyTasksJson(prefs[Keys.STUDY_TASKS_JSON]).toMutableList()
            val newTask = StudyPlannerTask(
                id = "task_${System.currentTimeMillis()}",
                title = clean.take(120),
                subject = subject.trim().take(60),
                isCompleted = false
            )
            current.add(0, newTask)
            prefs[Keys.STUDY_TASKS_JSON] = serializeStudyTasksJson(current.take(80))
        }
    }

    suspend fun toggleStudyTask(taskId: String) {
        context.dataStore.edit { prefs ->
            val current = parseStudyTasksJson(prefs[Keys.STUDY_TASKS_JSON]).map {
                if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
            }
            prefs[Keys.STUDY_TASKS_JSON] = serializeStudyTasksJson(current)
        }
    }

    suspend fun deleteStudyTask(taskId: String) {
        context.dataStore.edit { prefs ->
            val current = parseStudyTasksJson(prefs[Keys.STUDY_TASKS_JSON]).filterNot { it.id == taskId }
            prefs[Keys.STUDY_TASKS_JSON] = serializeStudyTasksJson(current)
        }
    }

    suspend fun addAttendanceCourse(courseName: String) {
        val clean = courseName.trim()
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = parseAttendanceJson(prefs[Keys.ATTENDANCE_COURSES_JSON]).toMutableList()
            current.add(
                0,
                AttendanceCourse(
                    id = "att_${System.currentTimeMillis()}",
                    courseName = clean.take(80),
                    attended = 0,
                    totalClasses = 0
                )
            )
            prefs[Keys.ATTENDANCE_COURSES_JSON] = serializeAttendanceJson(current.take(30))
        }
    }

    suspend fun recordAttendance(courseId: String, present: Boolean) {
        context.dataStore.edit { prefs ->
            val current = parseAttendanceJson(prefs[Keys.ATTENDANCE_COURSES_JSON]).map { course ->
                if (course.id == courseId) {
                    course.copy(
                        attended = course.attended + if (present) 1 else 0,
                        totalClasses = course.totalClasses + 1
                    )
                } else {
                    course
                }
            }
            prefs[Keys.ATTENDANCE_COURSES_JSON] = serializeAttendanceJson(current)
        }
    }

    suspend fun deleteAttendanceCourse(courseId: String) {
        context.dataStore.edit { prefs ->
            val current = parseAttendanceJson(prefs[Keys.ATTENDANCE_COURSES_JSON]).filterNot { it.id == courseId }
            prefs[Keys.ATTENDANCE_COURSES_JSON] = serializeAttendanceJson(current)
        }
    }

    suspend fun addExpenseEntry(title: String, category: String, amount: Double, type: ExpenseType) {
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank() || amount <= 0.0) return
        context.dataStore.edit { prefs ->
            val current = parseExpensesJson(prefs[Keys.EXPENSE_ENTRIES_JSON]).toMutableList()
            current.add(
                0,
                ExpenseEntry(
                    id = "exp_${System.currentTimeMillis()}",
                    title = cleanTitle.take(100),
                    category = category.trim().ifBlank { "সাধারণ" }.take(40),
                    amount = amount,
                    type = type,
                    createdAtMs = System.currentTimeMillis()
                )
            )
            prefs[Keys.EXPENSE_ENTRIES_JSON] = serializeExpensesJson(current.take(200))
        }
    }

    suspend fun deleteExpenseEntry(entryId: String) {
        context.dataStore.edit { prefs ->
            val current = parseExpensesJson(prefs[Keys.EXPENSE_ENTRIES_JSON]).filterNot { it.id == entryId }
            prefs[Keys.EXPENSE_ENTRIES_JSON] = serializeExpensesJson(current)
        }
    }

    suspend fun addQuickNote(title: String, body: String, tag: String) {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isBlank() && cleanBody.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = parseQuickNotesJson(prefs[Keys.QUICK_NOTES_JSON]).toMutableList()
            current.add(
                0,
                QuickNoteItem(
                    id = "note_${System.currentTimeMillis()}",
                    title = cleanTitle.ifBlank { "দ্রুত নোট" }.take(120),
                    body = cleanBody.take(4000),
                    tag = tag.trim().ifBlank { "সাধারণ" }.take(30),
                    updatedAtMs = System.currentTimeMillis()
                )
            )
            prefs[Keys.QUICK_NOTES_JSON] = serializeQuickNotesJson(current.take(100))
        }
    }

    suspend fun deleteQuickNote(noteId: String) {
        context.dataStore.edit { prefs ->
            val current = parseQuickNotesJson(prefs[Keys.QUICK_NOTES_JSON]).filterNot { it.id == noteId }
            prefs[Keys.QUICK_NOTES_JSON] = serializeQuickNotesJson(current)
        }
    }

    suspend fun addSearchHistory(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.SEARCH_HISTORY] ?: emptySet()).toMutableSet()
            current.add(trimmed)
            if (current.size > 15) {
                current.remove(current.first())
            }
            prefs[Keys.SEARCH_HISTORY] = current
        }
    }

    suspend fun clearSearchHistory() {
        context.dataStore.edit { it.remove(Keys.SEARCH_HISTORY) }
    }

    suspend fun recordRecentPdf(pdfId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_PDF_IDS]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: mutableListOf()
            current.remove(pdfId)
            current.add(0, pdfId)
            prefs[Keys.RECENT_PDF_IDS] = current.take(10).joinToString(",")
        }
    }

    suspend fun recordRecentSubject(subjectId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SUBJECT_IDS]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: mutableListOf()
            current.remove(subjectId)
            current.add(0, subjectId)
            prefs[Keys.RECENT_SUBJECT_IDS] = current.take(8).joinToString(",")
        }
    }

    suspend fun savePdfReadingProgress(pdfId: String, pageIndex: Int) {
        context.dataStore.edit { it[intPreferencesKey("pdf_page_$pdfId")] = pageIndex }
    }

    suspend fun recordAdminFailedAttempt(maxAttempts: Int = 5, lockoutDurationMs: Long = 5 * 60_000L) {
        context.dataStore.edit { prefs ->
            val nextAttempts = (prefs[Keys.ADMIN_FAILED_ATTEMPTS] ?: 0) + 1
            prefs[Keys.ADMIN_FAILED_ATTEMPTS] = nextAttempts
            if (nextAttempts >= maxAttempts) {
                prefs[Keys.ADMIN_LOCKOUT_UNTIL_MS] = System.currentTimeMillis() + lockoutDurationMs
            }
        }
    }

    suspend fun resetAdminFailedAttempts() {
        context.dataStore.edit { prefs ->
            prefs[Keys.ADMIN_FAILED_ATTEMPTS] = 0
            prefs[Keys.ADMIN_LOCKOUT_UNTIL_MS] = 0L
        }
    }

    suspend fun toggleFavoriteFootballMatch(matchId: String) {
        val cleanId = matchId.trim()
        if (cleanId.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_FOOTBALL_MATCHES] ?: emptySet()).toMutableSet()
            if (current.contains(cleanId)) {
                current.remove(cleanId)
            } else {
                if (current.size >= 100) {
                    current.remove(current.first())
                }
                current.add(cleanId)
            }
            prefs[Keys.FAVORITE_FOOTBALL_MATCHES] = current
        }
    }

    suspend fun toggleFavoriteSuperTool(toolId: String) {
        val cleanId = toolId.trim()
        if (cleanId.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_SUPER_TOOLS] ?: emptySet()).toMutableSet()
            if (current.contains(cleanId)) {
                current.remove(cleanId)
            } else {
                current.add(cleanId)
            }
            prefs[Keys.FAVORITE_SUPER_TOOLS] = current
        }
    }

    suspend fun recordRecentSuperTool(toolId: String) {
        val cleanId = toolId.trim()
        if (cleanId.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SUPER_TOOLS]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: mutableListOf()
            current.remove(cleanId)
            current.add(0, cleanId)
            prefs[Keys.RECENT_SUPER_TOOLS] = current.take(12).joinToString(",")
        }
    }

    suspend fun setAiMemoryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AI_MEMORY_ENABLED] = enabled }
    }

    suspend fun setAiMemoryNotes(notes: String) {
        context.dataStore.edit { it[Keys.AI_MEMORY_NOTES] = notes.take(3000) }
    }

    suspend fun saveCustomAiAgentsJson(json: String) {
        context.dataStore.edit { it[Keys.CUSTOM_AI_AGENTS_JSON] = json.take(16000) }
    }

    suspend fun recordRecentUniversalFeature(featureId: String) {
        val cleanId = featureId.trim()
        if (cleanId.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_UNIVERSAL_FEATURES]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: mutableListOf()
            current.remove(cleanId)
            current.add(0, cleanId)
            prefs[Keys.RECENT_UNIVERSAL_FEATURES] = current.take(12).joinToString(",")
        }
    }

    suspend fun toggleFavoriteUniversalFeature(featureId: String) {
        val cleanId = featureId.trim()
        if (cleanId.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_UNIVERSAL_FEATURES] ?: emptySet()).toMutableSet()
            if (current.contains(cleanId)) {
                current.remove(cleanId)
            } else {
                current.add(cleanId)
            }
            prefs[Keys.FAVORITE_UNIVERSAL_FEATURES] = current
        }
    }

    suspend fun saveUniversalWorkspaceJson(workspaceKey: String, valueJson: String) {
        val cleanKey = workspaceKey.trim()
        if (cleanKey.isBlank()) return
        context.dataStore.edit { prefs ->
            val obj = runCatching {
                val existing = prefs[Keys.UNIVERSAL_WORKSPACE_STORE_JSON]
                if (existing.isNullOrBlank()) JSONObject() else JSONObject(existing)
            }.getOrDefault(JSONObject())
            obj.put(cleanKey, valueJson.take(32000))
            prefs[Keys.UNIVERSAL_WORKSPACE_STORE_JSON] = obj.toString()
        }
    }

    suspend fun setSelectedAiModelId(modelId: String) {
        context.dataStore.edit { it[Keys.SELECTED_AI_MODEL_ID] = modelId.trim().ifBlank { "gemini-4-hydrogen" } }
    }

    suspend fun setAiResponseStyle(styleId: String) {
        context.dataStore.edit { it[Keys.AI_RESPONSE_STYLE] = styleId.trim().ifBlank { "balanced" } }
    }

    suspend fun setAiCustomInstructions(instructions: String) {
        context.dataStore.edit { it[Keys.AI_CUSTOM_INSTRUCTIONS] = instructions.take(2000) }
    }

    suspend fun toggleConversationMemoryMuted(conversationId: String, enabled: Boolean) {
        val cleanId = conversationId.trim()
        if (cleanId.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.AI_MUTED_MEMORY_CONVS] ?: emptySet()).toMutableSet()
            if (enabled) current.remove(cleanId) else current.add(cleanId)
            prefs[Keys.AI_MUTED_MEMORY_CONVS] = current
        }
    }

    suspend fun saveKeyboardProgressJson(json: String) {
        context.dataStore.edit { it[Keys.KEYBOARD_PROGRESS_JSON] = json.take(32000) }
    }

    suspend fun toggleComputerSkillCompleted(skillId: String, completed: Boolean? = null) {
        val clean = skillId.trim()
        if (clean.isBlank()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.COMPLETED_COMPUTER_SKILLS] ?: emptySet()).toMutableSet()
            val shouldAdd = completed ?: !current.contains(clean)
            if (shouldAdd) current.add(clean) else current.remove(clean)
            prefs[Keys.COMPLETED_COMPUTER_SKILLS] = current
        }
    }

    suspend fun mergeCompletedComputerSkills(extraSkillIds: Collection<String>) {
        if (extraSkillIds.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.COMPLETED_COMPUTER_SKILLS] ?: emptySet()).toMutableSet()
            extraSkillIds.map { it.trim() }.filter { it.isNotBlank() }.forEach { current.add(it) }
            prefs[Keys.COMPLETED_COMPUTER_SKILLS] = current
        }
    }

    suspend fun setNotifStudyReminders(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_STUDY_REMINDERS] = enabled }
    }

    suspend fun setNotifJobAlerts(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_JOB_ALERTS] = enabled }
    }

    suspend fun setNotifAppUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIF_APP_UPDATES] = enabled }
    }

    suspend fun setCloudLearningSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLOUD_LEARNING_SYNC_ENABLED] = enabled }
    }

    suspend fun clearAllLocalWorkspaceData() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SEARCH_HISTORY)
            prefs.remove(Keys.RECENT_PDF_IDS)
            prefs.remove(Keys.RECENT_SUBJECT_IDS)
            prefs.remove(Keys.RECENT_SUPER_TOOLS)
            prefs.remove(Keys.RECENT_UNIVERSAL_FEATURES)
            prefs.remove(Keys.AI_MEMORY_NOTES)
            prefs.remove(Keys.CUSTOM_AI_AGENTS_JSON)
            prefs.remove(Keys.UNIVERSAL_WORKSPACE_STORE_JSON)
            prefs.remove(Keys.STUDY_TASKS_JSON)
            prefs.remove(Keys.EXPENSE_ENTRIES_JSON)
            prefs.remove(Keys.QUICK_NOTES_JSON)
            prefs.remove(Keys.ATTENDANCE_COURSES_JSON)
            prefs.remove(Keys.TOTAL_FOCUS_MINUTES)
        }
    }

    suspend fun clearUserSessionData() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SEARCH_HISTORY)
            prefs.remove(Keys.RECENT_PDF_IDS)
            prefs.remove(Keys.RECENT_SUBJECT_IDS)
            prefs.remove(Keys.VERIFIED_OTP_UID)
        }
    }

    private fun parseSavedJobsJson(raw: String?): List<JobCircularItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val catName = obj.optString("category", JobCategoryFilter.ALL.name)
                    val category = JobCategoryFilter.entries.firstOrNull { it.name == catName }
                        ?: JobCategoryFilter.ALL
                    add(
                        JobCircularItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            sourceName = obj.optString("sourceName"),
                            category = category,
                            url = obj.optString("url"),
                            summary = obj.optString("summary"),
                            imageUrl = obj.optString("imageUrl"),
                            publishedLabel = obj.optString("publishedLabel"),
                            publishedEpochMs = obj.optLong("publishedEpochMs", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeSavedJobsJson(items: List<JobCircularItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("sourceName", item.sourceName)
                    put("category", item.category.name)
                    put("url", item.url)
                    put("summary", item.summary)
                    put("imageUrl", item.imageUrl)
                    put("publishedLabel", item.publishedLabel)
                    put("publishedEpochMs", item.publishedEpochMs)
                }
            )
        }
        return arr.toString()
    }

    private fun parseStudyTasksJson(raw: String?): List<StudyPlannerTask> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        StudyPlannerTask(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            subject = obj.optString("subject"),
                            isCompleted = obj.optBoolean("isCompleted", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeStudyTasksJson(tasks: List<StudyPlannerTask>): String {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("subject", t.subject)
                    put("isCompleted", t.isCompleted)
                }
            )
        }
        return arr.toString()
    }

    private fun parseAttendanceJson(raw: String?): List<AttendanceCourse> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        AttendanceCourse(
                            id = obj.optString("id"),
                            courseName = obj.optString("courseName"),
                            attended = obj.optInt("attended", 0),
                            totalClasses = obj.optInt("totalClasses", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeAttendanceJson(courses: List<AttendanceCourse>): String {
        val arr = JSONArray()
        courses.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("courseName", c.courseName)
                    put("attended", c.attended)
                    put("totalClasses", c.totalClasses)
                }
            )
        }
        return arr.toString()
    }

    private fun parseExpensesJson(raw: String?): List<ExpenseEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val typeName = obj.optString("type", ExpenseType.EXPENSE.name)
                    val type = ExpenseType.entries.firstOrNull { it.name == typeName } ?: ExpenseType.EXPENSE
                    add(
                        ExpenseEntry(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            category = obj.optString("category", "সাধারণ"),
                            amount = obj.optDouble("amount", 0.0),
                            type = type,
                            createdAtMs = obj.optLong("createdAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeExpensesJson(items: List<ExpenseEntry>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("category", item.category)
                    put("amount", item.amount)
                    put("type", item.type.name)
                    put("createdAtMs", item.createdAtMs)
                }
            )
        }
        return arr.toString()
    }

    private fun parseQuickNotesJson(raw: String?): List<QuickNoteItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        QuickNoteItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            body = obj.optString("body"),
                            tag = obj.optString("tag", "সাধারণ"),
                            updatedAtMs = obj.optLong("updatedAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeQuickNotesJson(notes: List<QuickNoteItem>): String {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("tag", n.tag)
                    put("updatedAtMs", n.updatedAtMs)
                }
            )
        }
        return arr.toString()
    }
}

