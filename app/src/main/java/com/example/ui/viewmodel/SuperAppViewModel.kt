package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.KeyboardLabEngine
import com.example.core.KeyboardLabProgress
import com.example.core.PreferencesManager
import com.example.data.catalog.SuperAppCatalog
import com.example.data.model.AiResponseStyle
import com.example.data.model.AttendanceCourse
import com.example.data.model.CurrencyRatesData
import com.example.data.model.DistrictLocation
import com.example.data.model.ExpenseEntry
import com.example.data.model.ExpenseType
import com.example.data.model.JobCircularItem
import com.example.data.model.NewsArticleItem
import com.example.data.model.OnThisDayEventItem
import com.example.data.model.PrayerTimingsData
import com.example.data.model.QuickNoteItem
import com.example.data.model.StudyPlannerTask
import com.example.data.model.UiState
import com.example.data.model.WeatherForecastData
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.SuperAppRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SuperAppViewModel(
    private val repo: SuperAppRepository,
    private val prefs: PreferencesManager,
    private val firestoreRepo: FirestoreRepository? = null,
    private val currentUserId: String = ""
) : ViewModel() {

    private val _liveJobs = MutableStateFlow<UiState<List<JobCircularItem>>>(UiState.Loading)
    val liveJobs: StateFlow<UiState<List<JobCircularItem>>> = _liveJobs.asStateFlow()

    private val _liveNews = MutableStateFlow<UiState<List<NewsArticleItem>>>(UiState.Loading)
    val liveNews: StateFlow<UiState<List<NewsArticleItem>>> = _liveNews.asStateFlow()

    private val _onThisDay = MutableStateFlow<UiState<List<OnThisDayEventItem>>>(UiState.Loading)
    val onThisDay: StateFlow<UiState<List<OnThisDayEventItem>>> = _onThisDay.asStateFlow()

    private val _weather = MutableStateFlow<UiState<WeatherForecastData>>(UiState.Loading)
    val weather: StateFlow<UiState<WeatherForecastData>> = _weather.asStateFlow()

    private val _prayerTimings = MutableStateFlow<UiState<PrayerTimingsData>>(UiState.Loading)
    val prayerTimings: StateFlow<UiState<PrayerTimingsData>> = _prayerTimings.asStateFlow()

    private val _currencyRates = MutableStateFlow<UiState<CurrencyRatesData>>(UiState.Loading)
    val currencyRates: StateFlow<UiState<CurrencyRatesData>> = _currencyRates.asStateFlow()

    val savedJobs: StateFlow<List<JobCircularItem>> = prefs.savedJobCirculars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val studyTasks: StateFlow<List<StudyPlannerTask>> = prefs.studyTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val attendanceCourses: StateFlow<List<AttendanceCourse>> = prefs.attendanceCourses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val totalFocusMinutes: StateFlow<Int> = prefs.totalFocusMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val preferredDistrictId: StateFlow<String> = prefs.preferredDistrictId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "dhaka")

    val expenseEntries: StateFlow<List<ExpenseEntry>> = prefs.expenseEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val quickNotes: StateFlow<List<QuickNoteItem>> = prefs.quickNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favoriteSuperToolIds: StateFlow<Set<String>> = prefs.favoriteSuperToolIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val recentSuperToolIds: StateFlow<List<String>> = prefs.recentSuperToolIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val aiMemoryEnabled: StateFlow<Boolean> = prefs.aiMemoryEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val aiMemoryNotes: StateFlow<String> = prefs.aiMemoryNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    val customAiAgentsJson: StateFlow<String> = prefs.customAiAgentsJson
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    val favoriteUniversalFeatureIds: StateFlow<Set<String>> = prefs.favoriteUniversalFeatureIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val recentUniversalFeatureIds: StateFlow<List<String>> = prefs.recentUniversalFeatureIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val universalWorkspaceStore: StateFlow<Map<String, String>> = prefs.universalWorkspaceStore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val selectedAiModelId: StateFlow<String> = prefs.selectedAiModelId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "gemini-4-hydrogen")

    val aiResponseStyle: StateFlow<AiResponseStyle> = prefs.aiResponseStyle
        .map { id -> AiResponseStyle.entries.firstOrNull { it.id == id } ?: AiResponseStyle.BALANCED }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AiResponseStyle.BALANCED)

    val aiCustomInstructions: StateFlow<String> = prefs.aiCustomInstructions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    val mutedMemoryConversationIds: StateFlow<Set<String>> = prefs.mutedMemoryConversationIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val keyboardProgress: StateFlow<KeyboardLabProgress> = prefs.keyboardProgressJson
        .map { raw -> KeyboardLabEngine.parseProgress(raw) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), KeyboardLabProgress())

    val completedComputerSkills: StateFlow<Set<String>> = prefs.completedComputerSkills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val notifStudyReminders: StateFlow<Boolean> = prefs.notifStudyReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val notifJobAlerts: StateFlow<Boolean> = prefs.notifJobAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val notifAppUpdates: StateFlow<Boolean> = prefs.notifAppUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val cloudLearningSyncEnabled: StateFlow<Boolean> = prefs.cloudLearningSyncEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    private val _cloudSyncStatus = MutableStateFlow("")
    val cloudSyncStatus: StateFlow<String> = _cloudSyncStatus.asStateFlow()

    init {
        if (firestoreRepo != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                val syncOn = runCatching { prefs.cloudLearningSyncEnabled.first() }.getOrDefault(true)
                if (syncOn) {
                    syncLearningProgressNow(silent = true)
                }
            }
        }
    }

    fun refreshJobCirculars() {
        viewModelScope.launch {
            _liveJobs.value = UiState.Loading
            repo.fetchLiveJobCirculars()
                .onSuccess { _liveJobs.value = UiState.Success(it) }
                .onFailure { _liveJobs.value = UiState.Error(it.message ?: "সার্কুলার লোড ব্যর্থ হয়েছে") }
        }
    }

    fun refreshNewsAndGk() {
        viewModelScope.launch {
            _liveNews.value = UiState.Loading
            _onThisDay.value = UiState.Loading
            val newsDef = async { repo.fetchLiveNews() }
            val wikiDef = async { repo.fetchOnThisDay() }
            newsDef.await()
                .onSuccess { _liveNews.value = UiState.Success(it) }
                .onFailure { _liveNews.value = UiState.Error(it.message ?: "সংবাদ লোড ব্যর্থ হয়েছে") }
            wikiDef.await()
                .onSuccess { _onThisDay.value = UiState.Success(it) }
                .onFailure { _onThisDay.value = UiState.Error(it.message ?: "ইতিহাস তথ্য পাওয়া যায়নি") }
        }
    }

    fun refreshDailyUtilities(districtId: String) {
        val district: DistrictLocation = SuperAppCatalog.bangladeshDistricts
            .firstOrNull { it.id == districtId }
            ?: SuperAppCatalog.bangladeshDistricts.first()

        viewModelScope.launch {
            _weather.value = UiState.Loading
            _prayerTimings.value = UiState.Loading
            _currencyRates.value = UiState.Loading

            val wDef = async { repo.fetchWeather(district) }
            val pDef = async { repo.fetchPrayerTimings(district) }
            val cDef = async { repo.fetchCurrencyRates() }

            wDef.await()
                .onSuccess { _weather.value = UiState.Success(it) }
                .onFailure { _weather.value = UiState.Error(it.message ?: "আবহাওয়া লোড হয়নি") }
            pDef.await()
                .onSuccess { _prayerTimings.value = UiState.Success(it) }
                .onFailure { _prayerTimings.value = UiState.Error(it.message ?: "নামাজের সময় লোড হয়নি") }
            cDef.await()
                .onSuccess { _currencyRates.value = UiState.Success(it) }
                .onFailure { _currencyRates.value = UiState.Error(it.message ?: "মুদ্রা হার পাওয়া যায়নি") }
        }
    }

    fun selectDistrict(districtId: String) {
        viewModelScope.launch {
            prefs.setPreferredDistrictId(districtId)
            refreshDailyUtilities(districtId)
        }
    }

    fun toggleSaveJob(item: JobCircularItem) {
        viewModelScope.launch { prefs.toggleSaveJobCircular(item) }
    }

    fun addStudyTask(title: String, subject: String) {
        viewModelScope.launch { prefs.addStudyTask(title, subject) }
    }

    fun toggleStudyTask(taskId: String) {
        viewModelScope.launch { prefs.toggleStudyTask(taskId) }
    }

    fun deleteStudyTask(taskId: String) {
        viewModelScope.launch { prefs.deleteStudyTask(taskId) }
    }

    fun recordFocusMinutes(minutes: Int) {
        viewModelScope.launch { prefs.addFocusMinutes(minutes) }
    }

    fun addAttendanceCourse(courseName: String) {
        viewModelScope.launch { prefs.addAttendanceCourse(courseName) }
    }

    fun recordAttendance(courseId: String, present: Boolean) {
        viewModelScope.launch { prefs.recordAttendance(courseId, present) }
    }

    fun deleteAttendanceCourse(courseId: String) {
        viewModelScope.launch { prefs.deleteAttendanceCourse(courseId) }
    }

    fun addExpenseEntry(title: String, category: String, amount: Double, type: ExpenseType) {
        viewModelScope.launch { prefs.addExpenseEntry(title, category, amount, type) }
    }

    fun deleteExpenseEntry(entryId: String) {
        viewModelScope.launch { prefs.deleteExpenseEntry(entryId) }
    }

    fun addQuickNote(title: String, body: String, tag: String) {
        viewModelScope.launch { prefs.addQuickNote(title, body, tag) }
    }

    fun deleteQuickNote(noteId: String) {
        viewModelScope.launch { prefs.deleteQuickNote(noteId) }
    }

    fun toggleFavoriteSuperTool(toolId: String) {
        viewModelScope.launch { prefs.toggleFavoriteSuperTool(toolId) }
    }

    fun recordRecentSuperTool(toolId: String) {
        viewModelScope.launch { prefs.recordRecentSuperTool(toolId) }
    }

    fun setAiMemoryEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setAiMemoryEnabled(enabled) }
    }

    fun setAiMemoryNotes(notes: String) {
        viewModelScope.launch { prefs.setAiMemoryNotes(notes) }
    }

    fun saveCustomAiAgentsJson(json: String) {
        viewModelScope.launch { prefs.saveCustomAiAgentsJson(json) }
    }

    fun toggleFavoriteUniversalFeature(featureId: String) {
        viewModelScope.launch { prefs.toggleFavoriteUniversalFeature(featureId) }
    }

    fun recordRecentUniversalFeature(featureId: String) {
        viewModelScope.launch { prefs.recordRecentUniversalFeature(featureId) }
    }

    fun saveUniversalWorkspaceJson(workspaceKey: String, valueJson: String) {
        viewModelScope.launch { prefs.saveUniversalWorkspaceJson(workspaceKey, valueJson) }
    }

    fun setSelectedAiModelId(modelId: String) {
        viewModelScope.launch { prefs.setSelectedAiModelId(modelId) }
    }

    fun setAiResponseStyle(style: AiResponseStyle) {
        viewModelScope.launch { prefs.setAiResponseStyle(style.id) }
    }

    fun setAiCustomInstructions(instructions: String) {
        viewModelScope.launch { prefs.setAiCustomInstructions(instructions) }
    }

    fun toggleConversationMemoryMuted(conversationId: String, enabled: Boolean) {
        viewModelScope.launch { prefs.toggleConversationMemoryMuted(conversationId, enabled) }
    }

    fun saveKeyboardProgress(progress: KeyboardLabProgress) {
        viewModelScope.launch {
            prefs.saveKeyboardProgressJson(KeyboardLabEngine.serializeProgress(progress))
            if (cloudLearningSyncEnabled.value && firestoreRepo != null && currentUserId.isNotBlank()) {
                firestoreRepo.saveLearningProgressSummary(currentUserId, progress, completedComputerSkills.value)
            }
        }
    }

    fun toggleComputerSkillCompleted(skillId: String) {
        viewModelScope.launch {
            prefs.toggleComputerSkillCompleted(skillId)
            val updatedSkills = prefs.completedComputerSkills.first()
            if (cloudLearningSyncEnabled.value && firestoreRepo != null && currentUserId.isNotBlank()) {
                firestoreRepo.saveLearningProgressSummary(currentUserId, keyboardProgress.value, updatedSkills)
            }
        }
    }

    fun setNotifStudyReminders(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotifStudyReminders(enabled) }
    }

    fun setNotifJobAlerts(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotifJobAlerts(enabled) }
    }

    fun setNotifAppUpdates(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotifAppUpdates(enabled) }
    }

    fun setCloudLearningSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setCloudLearningSyncEnabled(enabled)
            if (enabled) syncLearningProgressNow(silent = true)
        }
    }

    fun syncLearningProgressNow(silent: Boolean = false) {
        val repoRef = firestoreRepo ?: return
        if (currentUserId.isBlank()) return
        viewModelScope.launch {
            if (!silent) _cloudSyncStatus.value = "Syncing..."
            val remote = repoRef.loadLearningProgressSummary(currentUserId).getOrNull()
            val localProg = KeyboardLabEngine.parseProgress(prefs.keyboardProgressJson.first())
            val localSkills = prefs.completedComputerSkills.first()

            val mergedSkills = localSkills + (remote?.completedSkillIds ?: emptyList())
            if (mergedSkills.size > localSkills.size) {
                prefs.mergeCompletedComputerSkills(mergedSkills)
            }
            val mergedProg = if (remote != null) {
                localProg.copy(
                    bestWpm = maxOf(localProg.bestWpm, remote.bestWpm),
                    avgAccuracy = maxOf(localProg.avgAccuracy, remote.avgAccuracy),
                    totalSessions = maxOf(localProg.totalSessions, remote.totalTypingSessions),
                    totalWordsTyped = maxOf(localProg.totalWordsTyped, remote.totalWordsTyped),
                    streakDays = maxOf(localProg.streakDays, remote.streakDays)
                )
            } else {
                localProg
            }
            if (mergedProg != localProg) {
                prefs.saveKeyboardProgressJson(KeyboardLabEngine.serializeProgress(mergedProg))
            }
            repoRef.saveLearningProgressSummary(currentUserId, mergedProg, mergedSkills)
                .onSuccess {
                    _cloudSyncStatus.value = if (silent) "" else "Synced to your private cloud account"
                }
                .onFailure { err ->
                    if (!silent) {
                        _cloudSyncStatus.value = err.localizedMessage ?: "Cloud sync unavailable offline"
                    }
                }
        }
    }

    fun clearAllLocalWorkspaceData() {
        viewModelScope.launch { prefs.clearAllLocalWorkspaceData() }
    }

    fun buildLocalBackupJson(): String {
        val root = org.json.JSONObject()
        root.put("app", "Solución")
        root.put("exportedAtMs", System.currentTimeMillis())
        root.put("totalFocusMinutes", totalFocusMinutes.value)
        root.put("aiMemoryEnabled", aiMemoryEnabled.value)
        root.put("aiMemoryNotes", aiMemoryNotes.value)
        root.put("tasksCount", studyTasks.value.size)
        root.put("notesCount", quickNotes.value.size)
        root.put("expensesCount", expenseEntries.value.size)
        val ws = org.json.JSONObject()
        universalWorkspaceStore.value.forEach { (k, v) -> ws.put(k, v) }
        root.put("workspaces", ws)
        return root.toString(2)
    }
}

