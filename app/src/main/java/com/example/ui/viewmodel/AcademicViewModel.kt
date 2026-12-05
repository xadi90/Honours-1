package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.PdfDownloadState
import com.example.core.PdfUtils
import com.example.core.PreferencesManager
import com.example.core.toUserFriendlyFirestoreMessage
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.catalog.NuFullBookContentBuilder
import com.example.data.model.CatalogMetaConfig
import com.example.data.model.Chapter
import com.example.data.model.Department
import com.example.data.model.ModelTest
import com.example.data.model.ModelTestResult
import com.example.data.model.PdfResource
import com.example.data.model.StudyQuestion
import com.example.data.model.Subject
import com.example.data.model.UiState
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.mergeCatalogItems
import com.example.data.repository.observeCatalogMeta
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class AcademicViewModel(
    private val firestoreRepo: FirestoreRepository,
    private val prefs: PreferencesManager,
    private val appContext: Context
) : ViewModel() {

    companion object {
        private const val TAG = "AcademicViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    private val catalogMetaFlow: Flow<CatalogMetaConfig> = firestoreRepo.observeCatalogMeta()
        .catch { err ->
            val firestoreErr = generateSequence(err) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreErr == null && err is CancellationException) throw err
            emit(CatalogMetaConfig())
        }

    val departments: StateFlow<UiState<List<Department>>> = combine(
        firestoreRepo.observePublishedDepartments(),
        catalogMetaFlow
    ) { live, meta ->
        mergeCatalogItems(live, AcademicSeedCatalog.defaultDepartments, meta, includeDrafts = false) { it.id }
            .sortedBy { it.sortOrder }
    }
        .asUiState("Failed to load departments")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val subjects: StateFlow<UiState<List<Subject>>> = combine(
        firestoreRepo.observePublishedSubjects(),
        catalogMetaFlow
    ) { live, meta ->
        mergeCatalogItems(live, AcademicSeedCatalog.starterSubjects, meta, includeDrafts = false) { it.id }
            .sortedWith(compareBy({ it.yearNumber }, { it.courseCode }))
    }
        .asUiState("Failed to load subjects")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val chapters: StateFlow<UiState<List<Chapter>>> = combine(
        firestoreRepo.observePublishedChapters(),
        catalogMetaFlow
    ) { live, meta ->
        mergeCatalogItems(live, AcademicSeedCatalog.starterChapters, meta, includeDrafts = false) { it.id }
            .sortedBy { it.chapterNumber }
    }
        .asUiState("Failed to load chapters")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val pdfs: StateFlow<UiState<List<PdfResource>>> = combine(
        firestoreRepo.observePublishedPdfs(),
        catalogMetaFlow
    ) { live, meta ->
        mergeCatalogItems(live, AcademicSeedCatalog.starterPdfs, meta, includeDrafts = false) { it.id }
    }
        .asUiState("Failed to load PDF library")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val questions: StateFlow<UiState<List<StudyQuestion>>> = combine(
        firestoreRepo.observePublishedQuestions(),
        catalogMetaFlow
    ) { live, meta ->
        mergeCatalogItems(live, AcademicSeedCatalog.starterQuestions, meta, includeDrafts = false) { it.id }
    }
        .asUiState("Failed to load questions")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val modelTests: StateFlow<UiState<List<ModelTest>>> = firestoreRepo.observePublishedModelTests()
        .map { list -> list.ifEmpty { AcademicSeedCatalog.starterModelTests } }
        .asUiState("Failed to load model tests")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private val _downloadStates = MutableStateFlow<Map<String, PdfDownloadState>>(emptyMap())
    val downloadStates: StateFlow<Map<String, PdfDownloadState>> = _downloadStates.asStateFlow()

    private val downloadJobs = mutableMapOf<String, Job>()

    private val _offlineRefreshTick = MutableStateFlow(0)
    val offlineRefreshTick: StateFlow<Int> = _offlineRefreshTick.asStateFlow()

    fun isPdfDownloaded(pdf: PdfResource): Boolean {
        val file = PdfUtils.getOfflinePdfFile(appContext, pdf.id, pdf.localFileName)
        return file.exists() && file.length() > 0L
    }

    suspend fun ensureLocalPdfReady(pdf: PdfResource): Result<File> {
        val destFile = PdfUtils.getOfflinePdfFile(appContext, pdf.id, pdf.localFileName)
        if (destFile.exists() && destFile.length() > 0L) {
            if (pdf.pdfUrl.isNotBlank() || PdfUtils.getPdfPageCount(destFile) >= 3) {
                return Result.success(destFile)
            }
        }
        // If remote URL exists, download it
        if (pdf.pdfUrl.startsWith("https://")) {
            var finalResult: Result<File> = Result.failure(IllegalStateException("Download did not complete"))
            PdfUtils.downloadPdfWithProgress(pdf.pdfUrl, destFile).collect { state ->
                _downloadStates.update { it + (pdf.id to state) }
                if (state is PdfDownloadState.Completed) {
                    _offlineRefreshTick.update { it + 1 }
                    finalResult = Result.success(state.file)
                } else if (state is PdfDownloadState.Failed) {
                    finalResult = Result.failure(IllegalStateException(state.message))
                }
            }
            return finalResult
        }
        // Starter or full-book resource without remote pdfUrl -> materialize full multi-chapter textbook PDF
        val chapters = NuFullBookContentBuilder.buildFullBookChapters(pdf)
        val fullTextbookBody = NuFullBookContentBuilder.toFullTextbookPdfString(pdf, chapters)
        val generated = PdfUtils.createStudyGuidePdf(
            context = appContext,
            fileName = destFile.name,
            title = pdf.title,
            subtitle = "${pdf.departmentName} • Year ${pdf.yearNumber} • Code ${pdf.courseCode.ifBlank { "NU" }}",
            body = fullTextbookBody
        )
        _offlineRefreshTick.update { it + 1 }
        return Result.success(generated)
    }

    fun startPdfDownload(pdf: PdfResource) {
        if (downloadJobs[pdf.id]?.isActive == true) return
        val job = viewModelScope.launch {
            _downloadStates.update { it + (pdf.id to PdfDownloadState.Downloading(0, 0L, pdf.fileSizeBytes)) }
            val result = ensureLocalPdfReady(pdf)
            result.onSuccess { file ->
                _downloadStates.update { it + (pdf.id to PdfDownloadState.Completed(file)) }
            }.onFailure { err ->
                _downloadStates.update { it + (pdf.id to PdfDownloadState.Failed(err.localizedMessage ?: "Download failed")) }
            }
        }
        downloadJobs[pdf.id] = job
    }

    fun downloadAllYearBooksOffline(books: List<PdfResource>) {
        books.forEach { book ->
            if (!isPdfDownloaded(book)) {
                startPdfDownload(book)
            }
        }
    }

    fun cancelPdfDownload(pdfId: String) {
        downloadJobs[pdfId]?.cancel()
        downloadJobs.remove(pdfId)
        _downloadStates.update { it - pdfId }
    }

    fun deleteOfflinePdf(pdf: PdfResource) {
        val file = PdfUtils.getOfflinePdfFile(appContext, pdf.id, pdf.localFileName)
        if (file.exists()) file.delete()
        _downloadStates.update { it - pdf.id }
        _offlineRefreshTick.update { it + 1 }
    }

    suspend fun getSavedPageProgress(pdfId: String): Int {
        return prefs.getPdfReadingProgress(pdfId).first()
    }

    fun savePageProgress(pdfId: String, pageIndex: Int) {
        viewModelScope.launch {
            prefs.savePdfReadingProgress(pdfId, pageIndex)
        }
    }

    fun recordModelTestResult(result: ModelTestResult) {
        viewModelScope.launch {
            firestoreRepo.saveModelTestResult(result)
        }
    }

    private fun <T> Flow<T>.asUiState(fallbackError: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Stream error ($fallbackError)", root)
                emit(UiState.Error(root.toUserFriendlyFirestoreMessage(fallbackError)))
            }
}
