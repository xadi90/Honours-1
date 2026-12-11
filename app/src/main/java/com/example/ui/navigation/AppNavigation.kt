package com.example.ui.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.CollegeImage
import com.example.ui.theme.SolucionGlassBorderBottomLight
import com.example.ui.theme.SolucionGlassBorderTopDark
import com.example.ui.theme.SolucionGlassSurfaceDark
import com.example.ui.theme.SolucionGlassSurfaceLight
import com.example.ui.theme.SolucionGlassTintDark
import com.example.ui.theme.SolucionGlassTintLight
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.AppBrandingCache
import com.example.core.NetworkMonitor
import com.example.core.PreferencesManager
import com.example.core.UpdateChecker
import com.example.core.ensureFirebaseReady
import com.example.core.signOut
import com.example.ui.screens.keyboard.ComputerSkillsCenterScreen
import com.example.ui.screens.keyboard.PcKeyboardLabScreen
import com.example.ui.screens.superhub.HundredFeaturesHubScreen
import com.example.ui.screens.superhub.UniversalToolWorkspaceScreen
import com.example.data.catalog.AcademicSeedCatalog
import com.example.data.catalog.FeatureExecutionType
import com.example.data.catalog.UniversalFeatureSpec
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.data.model.AnswerLength
import com.example.data.model.AuthPolicyConfig
import com.example.data.model.SmsHubTab
import com.example.data.model.UiState
import com.example.data.repository.AiRepository
import com.example.data.repository.FirestoreCampusBookRepository
import com.example.data.repository.FirestoreChatRepository
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.FootballRepository
import com.example.data.repository.LiveSportsRepository
import com.example.data.repository.SmsPlatformRepository
import com.example.data.repository.SuperAppRepository
import com.example.data.repository.observeAuthPolicy
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.screens.admin.AdminAiLimitScreen
import com.example.ui.screens.admin.AdminAnnouncementScreen
import com.example.ui.screens.admin.AdminCollegeEditorScreen
import com.example.ui.screens.admin.AdminContentEditorScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminPasswordScreen
import com.example.ui.screens.admin.AdminPdfUploadScreen
import com.example.ui.screens.admin.AdminReportScreen
import com.example.ui.screens.admin.AdminSmsManagementScreen
import com.example.ui.screens.ai.AiChatScreen
import com.example.ui.screens.ai.AiLimitPurchaseSheet
import com.example.ui.screens.ai.AiQuestionSolverScreen
import com.example.ui.screens.ai.AnswerDetailsScreen
import com.example.ui.screens.ai.QuestionImageUploadScreen
import com.example.ui.screens.ai.SolucionAiBrainStudioScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.auth.EmailOtpVerificationScreen
import com.example.ui.screens.auth.FirebaseConfigErrorScreen
import com.example.ui.screens.auth.OnboardingScreen
import com.example.ui.screens.auth.SplashScreen
import com.example.ui.screens.chat.UserChatListScreen
import com.example.ui.screens.chat.UserChatRoomScreen
import com.example.ui.screens.college.SujatAliCollegeScreen
import com.example.ui.screens.exams.ExamResultsScreen
import com.example.ui.screens.exams.McqPracticeScreen
import com.example.ui.screens.exams.ModelTestScreen
import com.example.ui.screens.exams.PreviousQuestionScreen
import com.example.ui.screens.exams.SuggestionScreen
import com.example.ui.screens.explore.ExploreScreen
import com.example.ui.screens.football.FootballCenterScreen
import com.example.ui.screens.home.GlobalSearchScreen
import com.example.ui.screens.home.HomeDashboardScreen
import com.example.ui.screens.library.AllDepartmentsPdfLibraryScreen
import com.example.ui.screens.library.DepartmentPdfScreen
import com.example.ui.screens.library.DownloadManagerScreen
import com.example.ui.screens.library.FullBookReaderScreen
import com.example.ui.screens.library.PdfReaderScreen
import com.example.ui.screens.political.ChapterDetailsScreen
import com.example.ui.screens.political.HonoursYearScreen
import com.example.ui.screens.political.PoliticalScienceDepartmentScreen
import com.example.ui.screens.political.SubjectDetailsScreen
import com.example.ui.screens.profile.AboutDeveloperScreen
import com.example.ui.screens.profile.BookmarkScreen
import com.example.ui.screens.profile.PrivacyCenterScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.SettingsScreen
import com.example.ui.screens.sms.SmsPlatformHubShell
import com.example.ui.screens.social.CampusBookScreen
import com.example.ui.screens.career.JobCircularsScreen
import com.example.ui.screens.tools.DailySuperToolsScreen
import com.example.ui.screens.tools.NewsAndCurrentAffairsScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.HonoursSolutionTheme
import com.example.ui.viewmodel.AcademicViewModel
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.AiViewModel
import com.example.ui.viewmodel.CampusBookViewModel
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.FootballViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SmsPlatformViewModel
import com.example.ui.viewmodel.SuperAppViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    trySend(currentUser)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun HonoursSolutionApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val prefs = remember(appContext) { PreferencesManager(appContext) }
    val scope = rememberCoroutineScope()

    var firebaseCheckTick by remember { mutableStateOf(0) }
    val firebaseReady = remember(appContext, firebaseCheckTick) { ensureFirebaseReady(appContext) }

    val themeMode by prefs.themeMode.collectAsStateWithLifecycle(initialValue = AppThemeMode.SYSTEM)
    val onboardingDone by prefs.onboardingCompleted.collectAsStateWithLifecycle(initialValue = true)
    val verifiedOtpUid by prefs.verifiedOtpUid.collectAsStateWithLifecycle(initialValue = null)
    val currentUserFlow = remember(firebaseReady) {
        if (firebaseReady) Firebase.auth.authStateFlow() else kotlinx.coroutines.flow.flowOf(null)
    }
    val initialAuthUser = remember(firebaseReady) {
        if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
    }
    val currentUser by currentUserFlow.collectAsStateWithLifecycle(initialValue = initialAuthUser)

    val authRepo = remember(appContext, firebaseReady) {
        if (firebaseReady) runCatching { FirestoreRepository(appContext) }.getOrNull() else null
    }
    val authPolicyFlow = remember(authRepo, currentUser?.uid) {
        if (authRepo != null && currentUser != null) {
            authRepo.observeAuthPolicy()
        } else {
            kotlinx.coroutines.flow.flowOf(AuthPolicyConfig(requireEmailOtp = false))
        }
    }
    val authPolicy by authPolicyFlow.collectAsStateWithLifecycle(initialValue = AuthPolicyConfig(requireEmailOtp = false))
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    var splashFinished by remember { mutableStateOf(false) }

    HonoursSolutionTheme(themeMode = themeMode) {
        when {
            !splashFinished -> {
                SplashScreen(onFinished = { splashFinished = true })
            }
            !firebaseReady -> {
                FirebaseConfigErrorScreen(onRetry = { firebaseCheckTick++ })
            }
            !onboardingDone -> {
                OnboardingScreen(
                    onComplete = {
                        scope.launch { prefs.setOnboardingCompleted(true) }
                    }
                )
            }
            currentUser == null -> {
                AuthScreen(onAuthSuccess = {})
            }
            else -> {
                currentUser?.let { activeUser ->
                    val needsEmailOtp = authPolicy.requireEmailOtp && verifiedOtpUid != activeUser.uid
                    if (needsEmailOtp) {
                        val adminEmails = setOf("xadiahmed7@gmail.com", "xadiahmed23@gmail.com")
                        val candidateEmails = buildList {
                            activeUser.email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }?.let { add(it) }
                            activeUser.providerData.forEach { info ->
                                info.email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }?.let { add(it) }
                            }
                        }
                        val isAdminEmail = candidateEmails.any { it in adminEmails }
                        key("otp_${activeUser.uid}") {
                            EmailOtpVerificationScreen(
                                email = candidateEmails.firstOrNull().orEmpty(),
                                isBootstrappedAdmin = isAdminEmail,
                                authPolicy = authPolicy,
                                onVerified = {
                                    scope.launch { prefs.setVerifiedOtpUid(activeUser.uid) }
                                },
                                onSignOut = {
                                    scope.launch { prefs.clearUserSessionData() }
                                    signOut(credentialManager, scope)
                                }
                            )
                        }
                    } else {
                        key(activeUser.uid) {
                            MainAuthenticatedShell(
                                currentUserId = activeUser.uid,
                                prefs = prefs
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainAuthenticatedShell(
    currentUserId: String,
    prefs: PreferencesManager
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val firestoreRepo = remember(appContext) { FirestoreRepository(appContext) }
    val chatRepo = remember(appContext) { FirestoreChatRepository(appContext) }
    val campusRepo = remember(appContext) { FirestoreCampusBookRepository(appContext) }
    val aiRepo = remember { AiRepository() }
    val networkMonitor = remember(appContext) { NetworkMonitor(appContext) }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(firestoreRepo, prefs, networkMonitor, currentUserId) as T
            }
        }
    )

    val academicViewModel: AcademicViewModel = viewModel(
        key = "academic_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AcademicViewModel(firestoreRepo, prefs, appContext) as T
            }
        }
    )

    val aiViewModel: AiViewModel = viewModel(
        key = "ai_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AiViewModel(aiRepo, firestoreRepo, currentUserId) as T
            }
        }
    )

    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AdminViewModel(firestoreRepo, prefs, appContext) as T
            }
        }
    )

    val chatViewModel: ChatViewModel = viewModel(
        key = "chat_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChatViewModel(chatRepo, currentUserId) as T
            }
        }
    )

    val campusBookViewModel: CampusBookViewModel = viewModel(
        key = "campus_book_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CampusBookViewModel(firestoreRepo, campusRepo, currentUserId) as T
            }
        }
    )

    val superAppRepo = remember { SuperAppRepository() }
    val superAppViewModel: SuperAppViewModel = viewModel(
        key = "super_app_tools_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SuperAppViewModel(superAppRepo, prefs, firestoreRepo, currentUserId) as T
            }
        }
    )

    val smsRepo = remember(appContext) { SmsPlatformRepository(appContext) }
    val smsViewModel: SmsPlatformViewModel = viewModel(
        key = "sms_$currentUserId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SmsPlatformViewModel(smsRepo, currentUserId) as T
            }
        }
    )

    // Collect Live StateFlows
    val isOnline by mainViewModel.isOnline.collectAsStateWithLifecycle()
    val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
    val languagePref by mainViewModel.languagePref.collectAsStateWithLifecycle()
    val searchHistory by mainViewModel.searchHistory.collectAsStateWithLifecycle()
    val recentPdfIds by mainViewModel.recentPdfIds.collectAsStateWithLifecycle()
    val recentSubjectIds by mainViewModel.recentSubjectIds.collectAsStateWithLifecycle()
    val userProfileState by mainViewModel.userProfile.collectAsStateWithLifecycle()
    val bookmarksState by mainViewModel.bookmarks.collectAsStateWithLifecycle()
    val testResultsState by mainViewModel.testResults.collectAsStateWithLifecycle()
    val announcements by mainViewModel.announcements.collectAsStateWithLifecycle()
    val aiRemoteConfig by mainViewModel.aiRemoteConfig.collectAsStateWithLifecycle()
    val developerProfile by mainViewModel.developerProfile.collectAsStateWithLifecycle()
    val appBranding by mainViewModel.appBranding.collectAsStateWithLifecycle()
    val aiLimitConfig by mainViewModel.aiLimitConfig.collectAsStateWithLifecycle()
    val myPurchaseRequests by mainViewModel.myPurchaseRequests.collectAsStateWithLifecycle()
    val collegeProfile by mainViewModel.collegeProfile.collectAsStateWithLifecycle()
    val collegeSections by mainViewModel.collegeSections.collectAsStateWithLifecycle()
    val collegePosts by mainViewModel.collegePosts.collectAsStateWithLifecycle()
    val activePostComments by mainViewModel.activePostComments.collectAsStateWithLifecycle()
    val isSubmittingCollegePost by mainViewModel.isSubmittingCollegePost.collectAsStateWithLifecycle()
    val isBackendAdmin by mainViewModel.isAdmin.collectAsStateWithLifecycle()
    val isCollegeModerator by mainViewModel.isCollegeModerator.collectAsStateWithLifecycle()
    val canCustomizeCollege = isBackendAdmin || isCollegeModerator
    val updateState by mainViewModel.updateState.collectAsStateWithLifecycle()
    val updatePromptInfo by mainViewModel.updatePromptInfo.collectAsStateWithLifecycle()
    val mainActionMsg by mainViewModel.actionMessage.collectAsStateWithLifecycle()

    val departmentsState by academicViewModel.departments.collectAsStateWithLifecycle()
    val subjectsState by academicViewModel.subjects.collectAsStateWithLifecycle()
    val chaptersState by academicViewModel.chapters.collectAsStateWithLifecycle()
    val pdfsState by academicViewModel.pdfs.collectAsStateWithLifecycle()
    val questionsState by academicViewModel.questions.collectAsStateWithLifecycle()
    val modelTestsState by academicViewModel.modelTests.collectAsStateWithLifecycle()
    val downloadStates by academicViewModel.downloadStates.collectAsStateWithLifecycle()
    val offlineRefreshTick by academicViewModel.offlineRefreshTick.collectAsStateWithLifecycle()

    val savedAnswersState by aiViewModel.savedAnswers.collectAsStateWithLifecycle()
    val solveState by aiViewModel.solveState.collectAsStateWithLifecycle()
    val selectedAnswer by aiViewModel.selectedAnswer.collectAsStateWithLifecycle()
    val attachedImages by aiViewModel.attachedImages.collectAsStateWithLifecycle()
    val attachedDocuments by aiViewModel.attachedDocuments.collectAsStateWithLifecycle()
    val isParsingDocument by aiViewModel.isParsingDocument.collectAsStateWithLifecycle()
    val conversations by aiViewModel.conversations.collectAsStateWithLifecycle()
    val activeConversationId by aiViewModel.activeConversationId.collectAsStateWithLifecycle()
    val activeMessages by aiViewModel.activeMessages.collectAsStateWithLifecycle()
    val streamingChatText by aiViewModel.streamingChatText.collectAsStateWithLifecycle()
    val isChatStreaming by aiViewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by aiViewModel.chatError.collectAsStateWithLifecycle()
    val generatedMcqsState by aiViewModel.generatedMcqs.collectAsStateWithLifecycle()
    val aiQuotaState by aiViewModel.aiQuotaState.collectAsStateWithLifecycle()
    val showBuyLimitPrompt by aiViewModel.showBuyLimitPrompt.collectAsStateWithLifecycle()
    val aiStatusBanner by aiViewModel.statusBanner.collectAsStateWithLifecycle()
    val universalBrainState by aiViewModel.universalBrainState.collectAsStateWithLifecycle()
    val universalBrainStreamingText by aiViewModel.universalBrainStreamingText.collectAsStateWithLifecycle()
    val aiImageGenState by aiViewModel.aiImageGenState.collectAsStateWithLifecycle()

    val aiMemoryEnabled by superAppViewModel.aiMemoryEnabled.collectAsStateWithLifecycle()
    val aiMemoryNotes by superAppViewModel.aiMemoryNotes.collectAsStateWithLifecycle()
    val selectedAiModelId by superAppViewModel.selectedAiModelId.collectAsStateWithLifecycle()
    val aiResponseStyle by superAppViewModel.aiResponseStyle.collectAsStateWithLifecycle()
    val aiCustomInstructions by superAppViewModel.aiCustomInstructions.collectAsStateWithLifecycle()
    val mutedMemoryConvIds by superAppViewModel.mutedMemoryConversationIds.collectAsStateWithLifecycle()
    val keyboardProgress by superAppViewModel.keyboardProgress.collectAsStateWithLifecycle()
    val completedComputerSkills by superAppViewModel.completedComputerSkills.collectAsStateWithLifecycle()
    val notifStudyReminders by superAppViewModel.notifStudyReminders.collectAsStateWithLifecycle()
    val notifJobAlerts by superAppViewModel.notifJobAlerts.collectAsStateWithLifecycle()
    val notifAppUpdates by superAppViewModel.notifAppUpdates.collectAsStateWithLifecycle()
    val cloudLearningSyncEnabled by superAppViewModel.cloudLearningSyncEnabled.collectAsStateWithLifecycle()
    val cloudSyncStatus by superAppViewModel.cloudSyncStatus.collectAsStateWithLifecycle()
    val favoriteUniversalIds by superAppViewModel.favoriteUniversalFeatureIds.collectAsStateWithLifecycle()
    val recentUniversalIds by superAppViewModel.recentUniversalFeatureIds.collectAsStateWithLifecycle()

    val lockoutState by adminViewModel.lockoutState.collectAsStateWithLifecycle()
    val isAdminAuthorized by adminViewModel.isAdminAuthorized.collectAsStateWithLifecycle()
    val isAdminAccount by adminViewModel.isBackendAdminAccount.collectAsStateWithLifecycle()
    val hasPinConfigured by adminViewModel.hasPinConfigured.collectAsStateWithLifecycle()
    val adminAuthError by adminViewModel.authError.collectAsStateWithLifecycle()
    val isAdminVerifying by adminViewModel.isVerifying.collectAsStateWithLifecycle()
    val adminToast by adminViewModel.adminToast.collectAsStateWithLifecycle()

    val userProfile = (userProfileState as? UiState.Success)?.data
    val chatDirectoryUsers by chatViewModel.directoryUsers.collectAsStateWithLifecycle()
    val myChats by chatViewModel.myChats.collectAsStateWithLifecycle()
    val publicGroups by chatViewModel.publicGroups.collectAsStateWithLifecycle()
    val totalUnreadChatCount by chatViewModel.totalUnreadCount.collectAsStateWithLifecycle()
    val activeChatThread by chatViewModel.activeThread.collectAsStateWithLifecycle()
    val activeChatMessages by chatViewModel.activeMessages.collectAsStateWithLifecycle()
    val chatReplyingTo by chatViewModel.replyingTo.collectAsStateWithLifecycle()
    val chatPendingImage by chatViewModel.pendingImageDataUri.collectAsStateWithLifecycle()
    val isProcessingChatImage by chatViewModel.isProcessingImage.collectAsStateWithLifecycle()
    val isSendingChatMessage by chatViewModel.isSending.collectAsStateWithLifecycle()
    val isOpeningChat by chatViewModel.isOpeningChat.collectAsStateWithLifecycle()
    val chatToast by chatViewModel.chatToast.collectAsStateWithLifecycle()
    val myChatBlock by chatViewModel.myChatBlock.collectAsStateWithLifecycle()

    val campusStories by campusBookViewModel.stories.collectAsStateWithLifecycle()
    val campusFriendships by campusBookViewModel.friendships.collectAsStateWithLifecycle()
    val campusNotifications by campusBookViewModel.notifications.collectAsStateWithLifecycle()
    val unreadCampusNotifCount by campusBookViewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val isSubmittingCampusStory by campusBookViewModel.isSubmittingStory.collectAsStateWithLifecycle()
    val isSubmittingCampusPost by campusBookViewModel.isSubmittingPost.collectAsStateWithLifecycle()
    val campusToast by campusBookViewModel.campusToast.collectAsStateWithLifecycle()

    val departments = (departmentsState as? UiState.Success)?.data ?: AcademicSeedCatalog.defaultDepartments
    val subjects = (subjectsState as? UiState.Success)?.data ?: AcademicSeedCatalog.starterSubjects
    val chapters = (chaptersState as? UiState.Success)?.data ?: AcademicSeedCatalog.starterChapters
    val pdfs = (pdfsState as? UiState.Success)?.data ?: AcademicSeedCatalog.starterPdfs
    val questions = (questionsState as? UiState.Success)?.data ?: AcademicSeedCatalog.starterQuestions
    val modelTests = (modelTestsState as? UiState.Success)?.data ?: AcademicSeedCatalog.starterModelTests
    val bookmarks = (bookmarksState as? UiState.Success)?.data ?: emptyList()
    val savedAnswers = (savedAnswersState as? UiState.Success)?.data ?: emptyList()
    val testResults = (testResultsState as? UiState.Success)?.data ?: emptyList()

    var pendingAiPrompt by remember { mutableStateOf("") }
    var exploreInitialCategory by remember { mutableStateOf("all") }
    var showExitDialog by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(userProfile?.displayName, userProfile?.selectedDepartmentName, userProfile?.selectedYear, userProfile?.photoUrl) {
        chatViewModel.syncMyProfile(userProfile)
    }

    LaunchedEffect(appBranding) {
        AppBrandingCache.save(context, appBranding)
    }

    DisposableEffect(lifecycleOwner, currentUserId) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> chatViewModel.setOnlineStatus(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> chatViewModel.setOnlineStatus(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            chatViewModel.setOnlineStatus(false)
        }
    }

    LaunchedEffect(mainActionMsg) {
        mainActionMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearActionMessage()
        }
    }
    LaunchedEffect(aiStatusBanner) {
        aiStatusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            aiViewModel.clearStatusBanner()
        }
    }
    LaunchedEffect(adminToast) {
        adminToast?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            adminViewModel.clearAdminToast()
        }
    }
    LaunchedEffect(chatToast) {
        chatToast?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            chatViewModel.clearChatToast()
        }
    }
    LaunchedEffect(campusToast) {
        campusToast?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            campusBookViewModel.clearToast()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomTabs = remember {
        listOf(
            BottomNavTab(AppRoutes.HOME, "Home", Icons.Default.Home, "nav_home"),
            BottomNavTab(AppRoutes.AI_SOLVER, "AI", Icons.Default.AutoAwesome, "nav_ai_solver"),
            BottomNavTab(AppRoutes.EXPLORE, "Explore", Icons.Default.Explore, "nav_explore"),
            BottomNavTab(AppRoutes.CAMPUS_BOOK, "Solución", Icons.Default.Public, "nav_solucion_social"),
            BottomNavTab(AppRoutes.PROFILE, "Profile", Icons.Default.Person, "nav_profile")
        )
    }

    val isTopLevelRoute = currentRoute in bottomTabs.map { it.route }

    if (currentRoute == AppRoutes.HOME) {
        BackHandler(enabled = true) {
            if (drawerState.isOpen) {
                scope.launch { drawerState.close() }
            } else {
                showExitDialog = true
            }
        }
    }

    if (showExitDialog) {
        val exitTitleName = appBranding.appName.ifBlank { "Solución" }
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Close $exitTitleName?") },
            text = { Text("Are you sure you want to exit the app?") },
            confirmButton = {
                TextButton(onClick = { (context as? Activity)?.finish() }) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Stay")
                }
            }
        )
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(AppRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateToAiSolverWithPrompt(prompt: String) {
        pendingAiPrompt = prompt
        navigateTopTab(AppRoutes.AI_SOLVER)
    }

    fun dispatchUniversalFeature(spec: UniversalFeatureSpec) {
        superAppViewModel.recordRecentUniversalFeature(spec.id)
        when (spec.executionType) {
            FeatureExecutionType.AI_BRAIN_MODE -> {
                navController.navigate(AppRoutes.aiBrainStudio(spec.id))
            }
            FeatureExecutionType.TOOL_WORKSPACE -> {
                navController.navigate(AppRoutes.universalToolWorkspace(spec.id))
            }
            FeatureExecutionType.DEDICATED_ROUTE -> {
                when (spec.targetKey) {
                    "ai_chat" -> navController.navigate(AppRoutes.AI_CHAT)
                    "question_image_upload" -> navController.navigate(AppRoutes.QUESTION_IMAGE_UPLOAD)
                    "pdf_library" -> navController.navigate(AppRoutes.PDF_LIBRARY) { launchSingleTop = true }
                    "news_and_gk" -> navController.navigate(AppRoutes.NEWS_AND_GK)
                    "job_circulars" -> navController.navigate(AppRoutes.JOB_CIRCULARS)
                    "bookmarks" -> navController.navigate(AppRoutes.BOOKMARKS)
                    "daily_super_tools" -> navController.navigate(AppRoutes.dailySuperTools(0))
                    "exam_results" -> navController.navigate(AppRoutes.EXAM_RESULTS)
                    "mcq_practice" -> navController.navigate(AppRoutes.MCQ_PRACTICE)
                    "model_test" -> navController.navigate(AppRoutes.MODEL_TEST)
                    "previous_questions" -> navController.navigate(AppRoutes.PREVIOUS_QUESTIONS)
                    "political_science" -> navController.navigate(AppRoutes.POLITICAL_SCIENCE)
                    "pc_keyboard_lab" -> navController.navigate(AppRoutes.PC_KEYBOARD_LAB)
                    "computer_skills" -> navController.navigate(AppRoutes.COMPUTER_SKILLS)
                    else -> navController.navigate(AppRoutes.aiBrainStudio(spec.id))
                }
            }
        }
    }

    fun navigateToAdminGate() {
        if (isAdminAuthorized) {
            navController.navigate(AppRoutes.ADMIN_DASHBOARD)
        } else {
            navController.navigate(AppRoutes.ADMIN_PASSWORD)
        }
    }

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.4f
    val glassChromeColor = if (isDarkTheme) SolucionGlassSurfaceDark else SolucionGlassSurfaceLight
    val glassDrawerColor = if (isDarkTheme) SolucionGlassTintDark.copy(alpha = 0.94f) else SolucionGlassTintLight.copy(alpha = 0.94f)
    val glassBorderColor = if (isDarkTheme) SolucionGlassBorderTopDark else SolucionGlassBorderBottomLight

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevelRoute,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = glassDrawerColor
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        com.example.core.AppBrandLogoImage(
                            branding = appBranding,
                            contentDescription = appBranding.appName.ifBlank { "Solución" },
                            cornerRadius = 12.dp,
                            modifier = Modifier.size(46.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = appBranding.appName.ifBlank { "Solución" },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = appBranding.appTagline.ifBlank { "One App. Unlimited Intelligence." },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = glassBorderColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "FLAGSHIP STUDIOS & AI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )

                    NavigationDrawerItem(
                        label = { Text("Home") },
                        selected = currentRoute == AppRoutes.HOME,
                        onClick = { scope.launch { drawerState.close() }; navigateTopTab(AppRoutes.HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Explore 220+ Capabilities") },
                        selected = currentRoute == AppRoutes.EXPLORE,
                        onClick = { scope.launch { drawerState.close() }; exploreInitialCategory = "all"; navigateTopTab(AppRoutes.EXPLORE) },
                        icon = { Icon(Icons.Default.Explore, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("PC Keyboard Learning Lab") },
                        selected = currentRoute == AppRoutes.PC_KEYBOARD_LAB,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.PC_KEYBOARD_LAB) },
                        icon = { Icon(Icons.Default.Keyboard, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("drawer_keyboard_lab_item")
                    )
                    NavigationDrawerItem(
                        label = { Text("Computer Skills Center") },
                        selected = currentRoute == AppRoutes.COMPUTER_SKILLS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.COMPUTER_SKILLS) },
                        icon = { Icon(Icons.Default.Computer, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("drawer_computer_skills_item")
                    )
                    NavigationDrawerItem(
                        label = { Text("Solución AI Brain Studio") },
                        selected = currentRoute?.startsWith("ai_brain_studio") == true,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.aiBrainStudio("universal_ai")) },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("AI Chat & Streaming") },
                        selected = currentRoute == AppRoutes.AI_CHAT,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.AI_CHAT) },
                        icon = { Icon(Icons.Default.Chat, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("100+ Smart Utility Hub") },
                        selected = currentRoute?.startsWith("super_hub") == true,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.superHub()) },
                        icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("drawer_super_hub_item")
                    )
                    NavigationDrawerItem(
                        label = { Text("Daily Planner & Tools") },
                        selected = currentRoute?.startsWith("daily_super_tools") == true,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.dailySuperTools(0)) },
                        icon = { Icon(Icons.Default.WbSunny, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    NavigationDrawerItem(
                        label = { Text("Job Circulars & Career Hub") },
                        selected = currentRoute == AppRoutes.JOB_CIRCULARS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.JOB_CIRCULARS) },
                        icon = { Icon(Icons.Default.Work, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Football Live Score Center") },
                        selected = currentRoute == AppRoutes.FOOTBALL_CENTER,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.FOOTBALL_CENTER) },
                        icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("News & Current Affairs") },
                        selected = currentRoute == AppRoutes.NEWS_AND_GK,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.NEWS_AND_GK) },
                        icon = { Icon(Icons.Default.Newspaper, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Solución Social") },
                        selected = currentRoute == AppRoutes.CAMPUS_BOOK,
                        onClick = { scope.launch { drawerState.close() }; navigateTopTab(AppRoutes.CAMPUS_BOOK) },
                        icon = { Icon(Icons.Default.Public, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Direct Messages & Groups") },
                        selected = currentRoute == AppRoutes.USER_CHAT_LIST || currentRoute == AppRoutes.USER_CHAT_ROOM,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.USER_CHAT_LIST) },
                        icon = { Icon(Icons.Default.Forum, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("SMS & Plans Hub") },
                        selected = currentRoute?.startsWith("sms_platform_hub") == true,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.smsPlatformHub()) },
                        icon = { Icon(Icons.Default.MarkEmailRead, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp).testTag("drawer_sms_platform_item")
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    NavigationDrawerItem(
                        label = { Text("Library & Offline Books") },
                        selected = currentRoute == AppRoutes.PDF_LIBRARY,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.PDF_LIBRARY) { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Bookmarks & Saved Notes") },
                        selected = currentRoute == AppRoutes.BOOKMARKS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.BOOKMARKS) },
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Exam Results & CGPA") },
                        selected = currentRoute == AppRoutes.EXAM_RESULTS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.EXAM_RESULTS) },
                        icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Political Science (1st–4th Yr)") },
                        selected = currentRoute == AppRoutes.POLITICAL_SCIENCE,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.POLITICAL_SCIENCE) },
                        icon = { Icon(Icons.Default.School, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Sujat Ali Honours College") },
                        selected = currentRoute == AppRoutes.SUJAT_ALI_COLLEGE,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.SUJAT_ALI_COLLEGE) },
                        icon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Question Bank") },
                        selected = currentRoute == AppRoutes.PREVIOUS_QUESTIONS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.PREVIOUS_QUESTIONS) },
                        icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Exam Suggestions") },
                        selected = currentRoute == AppRoutes.SUGGESTIONS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.SUGGESTIONS) },
                        icon = { Icon(Icons.Default.Lightbulb, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("MCQ Practice") },
                        selected = currentRoute == AppRoutes.MCQ_PRACTICE,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.MCQ_PRACTICE) },
                        icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Model Test") },
                        selected = currentRoute == AppRoutes.MODEL_TEST,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.MODEL_TEST) },
                        icon = { Icon(Icons.Default.Timer, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Download Manager") },
                        selected = currentRoute == AppRoutes.DOWNLOAD_MANAGER,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.DOWNLOAD_MANAGER) },
                        icon = { Icon(Icons.Default.Download, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    NavigationDrawerItem(
                        label = { Text("Admin Panel") },
                        selected = currentRoute?.startsWith("admin") == true,
                        onClick = { scope.launch { drawerState.close() }; navigateToAdminGate() },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Settings & Updates") },
                        selected = currentRoute == AppRoutes.SETTINGS,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.SETTINGS) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Privacy & Data Center") },
                        selected = currentRoute == AppRoutes.PRIVACY_CENTER,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.PRIVACY_CENTER) },
                        icon = { Icon(Icons.Default.Shield, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text("Developer & App Info") },
                        selected = currentRoute == AppRoutes.ABOUT_DEVELOPER,
                        onClick = { scope.launch { drawerState.close() }; navController.navigate(AppRoutes.ABOUT_DEVELOPER) },
                        icon = { Icon(Icons.Default.Info, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            containerColor = Color.Transparent,
            bottomBar = {
                if (isTopLevelRoute) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 0.85.dp, color = glassBorderColor)
                        NavigationBar(
                            containerColor = glassChromeColor,
                            tonalElevation = 0.dp
                        ) {
                            bottomTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentRoute == tab.route,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        if (tab.route == AppRoutes.CAMPUS_BOOK && unreadCampusNotifCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(
                                                            text = if (unreadCampusNotifCount > 99) "99+" else "$unreadCampusNotifCount"
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(tab.icon, contentDescription = tab.label)
                                            }
                                        } else {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.24f else 0.14f)
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    OfflineStatusBanner(isOnline = isOnline)
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.HOME) {
                        HomeDashboardScreen(
                            profile = userProfile,
                            subjects = subjects,
                            pdfs = pdfs,
                            announcements = announcements,
                            recentPdfIds = recentPdfIds,
                            recentSubjectIds = recentSubjectIds,
                            bookmarksCount = bookmarks.size + savedAnswers.count { it.bookmarked },
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onSearchClick = { navController.navigate(AppRoutes.GLOBAL_SEARCH) },
                            onAiSolverClick = { navigateTopTab(AppRoutes.AI_SOLVER) },
                            onPoliticalScienceClick = { navController.navigate(AppRoutes.POLITICAL_SCIENCE) },
                            onYearClick = { yr -> navController.navigate(AppRoutes.honoursYear(yr)) },
                            onPdfLibraryClick = { navController.navigate(AppRoutes.PDF_LIBRARY) { launchSingleTop = true } },
                            onPreviousQuestionsClick = { navController.navigate(AppRoutes.PREVIOUS_QUESTIONS) },
                            onSuggestionsClick = { navController.navigate(AppRoutes.SUGGESTIONS) },
                            onMcqPracticeClick = { navController.navigate(AppRoutes.MCQ_PRACTICE) },
                            onModelTestClick = { navController.navigate(AppRoutes.MODEL_TEST) },
                            onBookmarksClick = { navigateTopTab(AppRoutes.BOOKMARKS) },
                            onDownloadsClick = { navController.navigate(AppRoutes.DOWNLOAD_MANAGER) },
                            onSubjectClick = { subjId -> navController.navigate(AppRoutes.subjectDetails(subjId)) },
                            onPdfClick = { pdfId ->
                                val clicked = pdfs.firstOrNull { it.id == pdfId }
                                val isStarterBook = clicked?.id?.startsWith("book_") == true || clicked?.id?.startsWith("pdf_") == true
                                if (isStarterBook && clicked?.category == "Book PDFs") {
                                    navController.navigate(AppRoutes.fullBookReader(pdfId))
                                } else {
                                    navController.navigate(AppRoutes.pdfReader(pdfId))
                                }
                            },
                            onAboutDeveloperClick = { navController.navigate(AppRoutes.ABOUT_DEVELOPER) },
                            developerProfile = developerProfile,
                            aiRemoteConfig = aiRemoteConfig,
                            isOnline = isOnline,
                            collegeTitleBn = collegeProfile.collegeNameBn,
                            collegeSubtitleEn = collegeProfile.collegeNameEn,
                            onCollegePortalClick = { navController.navigate(AppRoutes.SUJAT_ALI_COLLEGE) },
                            unreadChatCount = totalUnreadChatCount,
                            onUserChatClick = { navController.navigate(AppRoutes.USER_CHAT_LIST) },
                            campusUnreadCount = unreadCampusNotifCount,
                            onCampusBookClick = { navigateTopTab(AppRoutes.CAMPUS_BOOK) },
                            onFootballCenterClick = { navController.navigate(AppRoutes.FOOTBALL_CENTER) },
                            onExamResultsClick = { navController.navigate(AppRoutes.EXAM_RESULTS) },
                            onJobCircularsClick = { navController.navigate(AppRoutes.JOB_CIRCULARS) },
                            onNewsAndGkClick = { navController.navigate(AppRoutes.NEWS_AND_GK) },
                            onDailyToolsClick = { tab -> navController.navigate(AppRoutes.dailySuperTools(tab)) },
                            onSuperHubClick = { cat, id -> navController.navigate(AppRoutes.superHub(cat, id)) },
                            appBranding = appBranding,
                            onExploreClick = { catKey ->
                                exploreInitialCategory = catKey.ifBlank { "all" }
                                navigateTopTab(AppRoutes.EXPLORE)
                            },
                            onFeatureClick = { spec -> dispatchUniversalFeature(spec) },
                            recentFeatureIds = recentUniversalIds,
                            onKeyboardLabClick = { navController.navigate(AppRoutes.PC_KEYBOARD_LAB) },
                            onComputerSkillsClick = { navController.navigate(AppRoutes.COMPUTER_SKILLS) },
                            onSmsPlatformClick = { navController.navigate(AppRoutes.smsPlatformHub()) }
                        )
                    }

                    composable(AppRoutes.EXPLORE) {
                        ExploreScreen(
                            favoriteIds = favoriteUniversalIds,
                            recentIds = recentUniversalIds,
                            onFeatureClick = { spec -> dispatchUniversalFeature(spec) },
                            onToggleFavorite = { id -> superAppViewModel.toggleFavoriteUniversalFeature(id) },
                            onOpenSuperHub = { navController.navigate(AppRoutes.superHub()) },
                            onOpenFootballCenter = { navController.navigate(AppRoutes.FOOTBALL_CENTER) },
                            onOpenJobCirculars = { navController.navigate(AppRoutes.JOB_CIRCULARS) },
                            onOpenNewsAndGk = { navController.navigate(AppRoutes.NEWS_AND_GK) },
                            onOpenSmsPlatform = { navController.navigate(AppRoutes.smsPlatformHub()) },
                            initialCategoryKey = exploreInitialCategory
                        )
                    }

                    composable(
                        route = AppRoutes.AI_BRAIN_STUDIO,
                        arguments = listOf(navArgument("featureId") { type = NavType.StringType; defaultValue = "universal_ai" })
                    ) { backStackEntry ->
                        val featureId = backStackEntry.arguments?.getString("featureId") ?: "universal_ai"
                        SolucionAiBrainStudioScreen(
                            featureId = featureId,
                            universalBrainState = universalBrainState,
                            streamingText = universalBrainStreamingText,
                            attachedImages = attachedImages,
                            aiQuotaState = aiQuotaState,
                            remoteConfig = aiRemoteConfig,
                            isOnline = isOnline,
                            aiMemoryEnabled = aiMemoryEnabled,
                            aiMemoryNotes = aiMemoryNotes,
                            isFavorite = favoriteUniversalIds.contains(featureId),
                            onToggleFavorite = { superAppViewModel.toggleFavoriteUniversalFeature(it) },
                            onToggleMemory = { superAppViewModel.setAiMemoryEnabled(it) },
                            onAttachImages = { aiViewModel.setAttachedBitmaps(it) },
                            onClearImages = { aiViewModel.clearAttachedImages() },
                            onRunPrompt = { prompt, modeTitle, directive, persona, depth, memCtx ->
                                aiViewModel.runUniversalBrainPrompt(
                                    userPrompt = prompt,
                                    modeTitle = modeTitle,
                                    modeDirective = directive,
                                    personalityName = persona,
                                    responseDepth = depth,
                                    memoryContext = memCtx,
                                    bitmaps = attachedImages,
                                    remoteConfig = aiRemoteConfig
                                )
                            },
                            onClearOutput = { aiViewModel.clearUniversalBrainState() },
                            onOpenBuyLimit = { aiViewModel.requestOpenBuyLimit() },
                            onBackClick = {
                                aiViewModel.clearUniversalBrainState()
                                aiViewModel.clearAiImageGenState()
                                navController.popBackStack()
                            },
                            aiImageGenState = aiImageGenState,
                            onGenerateImage = { prompt, bmp ->
                                aiViewModel.generateAiImage(prompt, bmp, aiRemoteConfig)
                            },
                            onClearGeneratedImage = { aiViewModel.clearAiImageGenState() }
                        )
                    }

                    composable(
                        route = AppRoutes.UNIVERSAL_TOOL_WORKSPACE,
                        arguments = listOf(navArgument("featureId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val featureId = backStackEntry.arguments?.getString("featureId") ?: "scientific_calculator"
                        UniversalToolWorkspaceScreen(
                            featureId = featureId,
                            viewModel = superAppViewModel,
                            isFavorite = favoriteUniversalIds.contains(featureId),
                            onToggleFavorite = { superAppViewModel.toggleFavoriteUniversalFeature(it) },
                            onLaunchAiWithAgent = { agentTitle ->
                                pendingAiPrompt = "Custom AI Agent ($agentTitle): "
                                navController.navigate(AppRoutes.aiBrainStudio("universal_ai"))
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.GLOBAL_SEARCH) {
                        GlobalSearchScreen(
                            departments = departments,
                            subjects = subjects,
                            chapters = chapters,
                            pdfs = pdfs,
                            questions = questions,
                            searchHistory = searchHistory,
                            onBackClick = { navController.popBackStack() },
                            onRecordSearch = { mainViewModel.addSearchQuery(it) },
                            onClearHistory = { mainViewModel.clearSearchHistory() },
                            onDepartmentClick = { deptId -> navController.navigate(AppRoutes.departmentPdfs(deptId)) },
                            onSubjectClick = { subjId -> navController.navigate(AppRoutes.subjectDetails(subjId)) },
                            onChapterClick = { sId, cId -> navController.navigate(AppRoutes.chapterDetails(sId, cId)) },
                            onPdfClick = { pdfId ->
                                val clicked = pdfs.firstOrNull { it.id == pdfId }
                                val isStarterBook = clicked?.id?.startsWith("book_") == true || clicked?.id?.startsWith("pdf_") == true
                                if (isStarterBook && clicked?.category == "Book PDFs") {
                                    navController.navigate(AppRoutes.fullBookReader(pdfId))
                                } else {
                                    navController.navigate(AppRoutes.pdfReader(pdfId))
                                }
                            },
                            onAskAiClick = { q -> navigateToAiSolverWithPrompt(q) },
                            appName = appBranding.appName.ifBlank { "Solución" },
                            onFeatureClick = { spec -> dispatchUniversalFeature(spec) }
                        )
                    }

                    composable(AppRoutes.POLITICAL_SCIENCE) {
                        PoliticalScienceDepartmentScreen(
                            subjects = subjects,
                            onBackClick = { navController.popBackStack() },
                            onYearClick = { yr -> navController.navigate(AppRoutes.honoursYear(yr)) },
                            onAskAiClick = { navigateTopTab(AppRoutes.AI_SOLVER) },
                            onPdfLibraryClick = { navController.navigate(AppRoutes.departmentPdfs("political_science")) }
                        )
                    }

                    composable(
                        route = AppRoutes.HONOURS_YEAR,
                        arguments = listOf(navArgument("year") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val year = backStackEntry.arguments?.getInt("year") ?: 1
                        HonoursYearScreen(
                            yearNumber = year,
                            subjects = subjects,
                            pdfs = pdfs,
                            questions = questions,
                            onBackClick = { navController.popBackStack() },
                            onSubjectClick = { subjId -> navController.navigate(AppRoutes.subjectDetails(subjId)) },
                            onPdfClick = { pdfId -> navController.navigate(AppRoutes.pdfReader(pdfId)) },
                            onPreviousQuestionsClick = { navController.navigate(AppRoutes.PREVIOUS_QUESTIONS) },
                            onSuggestionsClick = { navController.navigate(AppRoutes.SUGGESTIONS) },
                            onMcqClick = { navController.navigate(AppRoutes.MCQ_PRACTICE) },
                            onAskAiClick = { navigateToAiSolverWithPrompt("Political Science Honours Year $year question: ") }
                        )
                    }

                    composable(
                        route = AppRoutes.SUBJECT_DETAILS,
                        arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                        val subject = subjects.firstOrNull { it.id == subjectId }
                        SubjectDetailsScreen(
                            subject = subject,
                            chapters = chapters,
                            pdfs = pdfs,
                            onBackClick = { navController.popBackStack() },
                            onRecordRecent = { mainViewModel.recordRecentSubject(it) },
                            onChapterClick = { sId, cId -> navController.navigate(AppRoutes.chapterDetails(sId, cId)) },
                            onPdfClick = { pdfId -> navController.navigate(AppRoutes.pdfReader(pdfId)) },
                            onAskAiForSubject = { subj ->
                                navigateToAiSolverWithPrompt("Subject: ${subj.titleBn} (${subj.courseCode}) — ")
                            },
                            onStartMcqClick = { navController.navigate(AppRoutes.MCQ_PRACTICE) }
                        )
                    }

                    composable(
                        route = AppRoutes.CHAPTER_DETAILS,
                        arguments = listOf(
                            navArgument("subjectId") { type = NavType.StringType },
                            navArgument("chapterId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
                        val chapterId = backStackEntry.arguments?.getString("chapterId") ?: ""
                        val subject = subjects.firstOrNull { it.id == subjectId }
                        val chapter = chapters.firstOrNull { it.id == chapterId }
                        val isBookmarked = bookmarks.any { it.itemType == "chapter" && it.targetId == chapterId }

                        ChapterDetailsScreen(
                            subject = subject,
                            chapter = chapter,
                            isBookmarked = isBookmarked,
                            onBackClick = { navController.popBackStack() },
                            onToggleBookmark = { ch ->
                                mainViewModel.toggleBookmark(
                                    itemType = "chapter",
                                    targetId = ch.id,
                                    title = ch.titleBn,
                                    subtitle = subject?.titleBn ?: "Political Science"
                                )
                            },
                            onExplainWithAi = { ch ->
                                navigateToAiSolverWithPrompt("Explain chapter '${ch.titleBn}' (${subject?.titleBn.orEmpty()}) for NU Honours exam.")
                            },
                            onSubmitReport = { targetId, reason, details ->
                                mainViewModel.submitReport("chapter", targetId, reason, details)
                            }
                        )
                    }

                    composable(AppRoutes.AI_SOLVER) {
                        val effectiveConvMemoryEnabled = aiMemoryEnabled && !mutedMemoryConvIds.contains(activeConversationId ?: "")
                        val memorySnapshot = if (effectiveConvMemoryEnabled) {
                            listOfNotNull(
                                userProfile?.displayName?.takeIf { it.isNotBlank() }?.let { "User: $it" },
                                aiMemoryNotes.takeIf { it.isNotBlank() }
                            ).joinToString(" | ")
                        } else ""

                        AiQuestionSolverScreen(
                            subjects = subjects,
                            savedAnswersState = savedAnswersState,
                            solveState = solveState,
                            attachedImages = attachedImages,
                            remoteConfig = aiRemoteConfig,
                            isOnline = isOnline,
                            initialPrompt = pendingAiPrompt,
                            onAttachImages = { aiViewModel.setAttachedBitmaps(it) },
                            onClearImages = { aiViewModel.clearAttachedImages() },
                            onSolveQuestion = { q, yrLabel, subjName, len, lang ->
                                val contextSnippet = buildString {
                                    subjects.firstOrNull { it.titleBn == subjName }?.let { s ->
                                        append("Course: ${s.titleBn} (${s.courseCode}). ${s.syllabusNote}")
                                    }
                                }
                                aiViewModel.solveQuestion(
                                    questionText = q,
                                    yearLabel = yrLabel,
                                    subjectName = subjName,
                                    answerLength = len,
                                    language = lang,
                                    verifiedContext = contextSnippet,
                                    remoteConfig = aiRemoteConfig,
                                    onSolved = { navController.navigate(AppRoutes.ANSWER_DETAILS) }
                                )
                            },
                            onOpenAnswerDetails = { ans ->
                                aiViewModel.selectAnswer(ans)
                                navController.navigate(AppRoutes.ANSWER_DETAILS)
                            },
                            onDeleteSavedAnswer = { aiViewModel.deleteSavedAnswer(it) },
                            onOpenAiChat = { navController.navigate(AppRoutes.AI_CHAT) },
                            onOpenImageUploadScreen = { navController.navigate(AppRoutes.QUESTION_IMAGE_UPLOAD) },
                            aiQuotaState = aiQuotaState,
                            onOpenBuyLimit = { aiViewModel.requestOpenBuyLimit() },
                            onOpenBrainStudio = { modeId -> navController.navigate(AppRoutes.aiBrainStudio(modeId)) },
                            conversations = conversations,
                            activeConversationId = activeConversationId,
                            activeMessages = activeMessages,
                            streamingChatText = streamingChatText,
                            isChatStreaming = isChatStreaming,
                            chatError = chatError,
                            selectedModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                            selectedResponseStyle = aiResponseStyle,
                            aiMemoryEnabled = effectiveConvMemoryEnabled,
                            aiMemoryNotes = aiMemoryNotes,
                            customInstructions = aiCustomInstructions,
                            attachedDocuments = attachedDocuments,
                            isParsingDocument = isParsingDocument,
                            onSelectConversation = { aiViewModel.selectConversation(it) },
                            onRenameConversation = { convId, title -> aiViewModel.renameConversation(convId, title) },
                            onDeleteConversation = { aiViewModel.deleteConversation(it) },
                            onSelectModel = { superAppViewModel.setSelectedAiModelId(it) },
                            onSelectResponseStyle = { superAppViewModel.setAiResponseStyle(it) },
                            onToggleMemory = { enabled ->
                                val convId = activeConversationId
                                if (!convId.isNullOrBlank()) {
                                    superAppViewModel.toggleConversationMemoryMuted(convId, enabled)
                                } else {
                                    superAppViewModel.setAiMemoryEnabled(enabled)
                                }
                            },
                            onSaveCustomInstructions = { superAppViewModel.setAiCustomInstructions(it) },
                            onAttachDocumentUri = { uri -> aiViewModel.attachDocumentUri(context, uri) },
                            onRemoveDocument = { fileName -> aiViewModel.removeAttachedDocument(fileName) },
                            onSendConversationalMessage = { prompt, mode ->
                                pendingAiPrompt = ""
                                aiViewModel.sendConversationalMessage(
                                    promptText = prompt,
                                    assistantMode = mode,
                                    responseStyle = aiResponseStyle,
                                    preferredModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                                    customInstructions = aiCustomInstructions,
                                    memoryContext = memorySnapshot,
                                    remoteConfig = aiRemoteConfig
                                )
                            },
                            onStopGeneration = { aiViewModel.stopChatGeneration() },
                            onEditAndResend = { msg, newText, mode ->
                                aiViewModel.editAndResendMessage(
                                    message = msg,
                                    newPromptText = newText,
                                    assistantMode = mode,
                                    responseStyle = aiResponseStyle,
                                    preferredModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                                    customInstructions = aiCustomInstructions,
                                    memoryContext = memorySnapshot,
                                    remoteConfig = aiRemoteConfig
                                )
                            },
                            onDeleteMessage = { msg -> aiViewModel.deleteConversationMessage(msg) },
                            onRegenerateMessage = { assistantMsg, userPrompt, mode ->
                                aiViewModel.regenerateAssistantReply(
                                    assistantMessage = assistantMsg,
                                    userPromptText = userPrompt,
                                    assistantMode = mode,
                                    responseStyle = aiResponseStyle,
                                    preferredModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                                    customInstructions = aiCustomInstructions,
                                    memoryContext = memorySnapshot,
                                    remoteConfig = aiRemoteConfig
                                )
                            }
                        )
                    }

                    composable(AppRoutes.QUESTION_IMAGE_UPLOAD) {
                        QuestionImageUploadScreen(
                            attachedImages = attachedImages,
                            solveState = solveState,
                            isOnline = isOnline,
                            onBackClick = { navController.popBackStack() },
                            onAttachImages = { aiViewModel.setAttachedBitmaps(it) },
                            onClearImages = { aiViewModel.clearAttachedImages() },
                            onSolveMultimodal = { notes, yrLabel, subjName, len ->
                                aiViewModel.solveQuestion(
                                    questionText = notes,
                                    yearLabel = yrLabel,
                                    subjectName = subjName,
                                    answerLength = len,
                                    language = "bn",
                                    verifiedContext = "",
                                    remoteConfig = aiRemoteConfig,
                                    onSolved = { navController.navigate(AppRoutes.ANSWER_DETAILS) }
                                )
                            },
                            aiQuotaState = aiQuotaState,
                            onOpenBuyLimit = { aiViewModel.requestOpenBuyLimit() }
                        )
                    }

                    composable(AppRoutes.AI_CHAT) {
                        val effectiveConvMemoryEnabled = aiMemoryEnabled && !mutedMemoryConvIds.contains(activeConversationId ?: "")
                        val memorySnapshot = if (effectiveConvMemoryEnabled) {
                            listOfNotNull(
                                userProfile?.displayName?.takeIf { it.isNotBlank() }?.let { "User: $it" },
                                aiMemoryNotes.takeIf { it.isNotBlank() }
                            ).joinToString(" | ")
                        } else ""

                        AiChatScreen(
                            conversations = conversations,
                            activeMessages = activeMessages,
                            streamingText = streamingChatText,
                            isStreaming = isChatStreaming,
                            chatError = chatError,
                            isOnline = isOnline,
                            initialPrompt = pendingAiPrompt,
                            onBackClick = { navController.popBackStack() },
                            onSelectConversation = { aiViewModel.selectConversation(it) },
                            onDeleteConversation = { aiViewModel.deleteConversation(it) },
                            onSendMessage = { prompt, mode, yrLabel, yrNum, subjName ->
                                pendingAiPrompt = ""
                                aiViewModel.sendTutorMessage(
                                    promptText = prompt,
                                    mode = mode,
                                    yearLabel = yrLabel,
                                    yearNumber = yrNum,
                                    subjectName = subjName,
                                    remoteConfig = aiRemoteConfig
                                )
                            },
                            aiQuotaState = aiQuotaState,
                            onOpenBuyLimit = { aiViewModel.requestOpenBuyLimit() },
                            activeConversationId = activeConversationId,
                            remoteConfig = aiRemoteConfig,
                            selectedModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                            selectedResponseStyle = aiResponseStyle,
                            aiMemoryEnabled = effectiveConvMemoryEnabled,
                            aiMemoryNotes = aiMemoryNotes,
                            customInstructions = aiCustomInstructions,
                            attachedImages = attachedImages,
                            attachedDocuments = attachedDocuments,
                            isParsingDocument = isParsingDocument,
                            onRenameConversation = { convId, title -> aiViewModel.renameConversation(convId, title) },
                            onSelectModel = { superAppViewModel.setSelectedAiModelId(it) },
                            onSelectResponseStyle = { superAppViewModel.setAiResponseStyle(it) },
                            onToggleMemory = { enabled ->
                                val convId = activeConversationId
                                if (!convId.isNullOrBlank()) {
                                    superAppViewModel.toggleConversationMemoryMuted(convId, enabled)
                                } else {
                                    superAppViewModel.setAiMemoryEnabled(enabled)
                                }
                            },
                            onSaveCustomInstructions = { superAppViewModel.setAiCustomInstructions(it) },
                            onAttachImages = { aiViewModel.setAttachedBitmaps(it) },
                            onClearImages = { aiViewModel.clearAttachedImages() },
                            onAttachDocumentUri = { uri -> aiViewModel.attachDocumentUri(context, uri) },
                            onRemoveDocument = { fileName -> aiViewModel.removeAttachedDocument(fileName) },
                            onSendConversationalMessage = { prompt, mode ->
                                pendingAiPrompt = ""
                                aiViewModel.sendConversationalMessage(
                                    promptText = prompt,
                                    assistantMode = mode,
                                    responseStyle = aiResponseStyle,
                                    preferredModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                                    customInstructions = aiCustomInstructions,
                                    memoryContext = memorySnapshot,
                                    remoteConfig = aiRemoteConfig
                                )
                            },
                            onStopGeneration = { aiViewModel.stopChatGeneration() },
                            onEditAndResend = { msg, newText, mode ->
                                aiViewModel.editAndResendMessage(
                                    message = msg,
                                    newPromptText = newText,
                                    assistantMode = mode,
                                    responseStyle = aiResponseStyle,
                                    preferredModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                                    customInstructions = aiCustomInstructions,
                                    memoryContext = memorySnapshot,
                                    remoteConfig = aiRemoteConfig
                                )
                            },
                            onDeleteMessage = { msg -> aiViewModel.deleteConversationMessage(msg) },
                            onRegenerateMessage = { assistantMsg, userPrompt, mode ->
                                aiViewModel.regenerateAssistantReply(
                                    assistantMessage = assistantMsg,
                                    userPromptText = userPrompt,
                                    assistantMode = mode,
                                    responseStyle = aiResponseStyle,
                                    preferredModelId = if (aiRemoteConfig.allowUserModelSwitch) selectedAiModelId else aiRemoteConfig.modelName,
                                    customInstructions = aiCustomInstructions,
                                    memoryContext = memorySnapshot,
                                    remoteConfig = aiRemoteConfig
                                )
                            }
                        )
                    }

                    composable(AppRoutes.ANSWER_DETAILS) {
                        AnswerDetailsScreen(
                            answer = selectedAnswer,
                            onBackClick = { navController.popBackStack() },
                            onToggleBookmark = { aiViewModel.toggleBookmarkOnSelectedAnswer() },
                            onExportPdf = { aiViewModel.exportSelectedAnswerPdf(context) },
                            onFollowUpClick = { followUp ->
                                pendingAiPrompt = "Follow up on: $followUp"
                                navController.navigate(AppRoutes.AI_CHAT)
                            },
                            onSubmitReport = { targetId, reason, details ->
                                mainViewModel.submitReport("ai_answer", targetId, reason, details)
                            }
                        )
                    }

                    composable(AppRoutes.PDF_LIBRARY) {
                        AllDepartmentsPdfLibraryScreen(
                            departments = departments,
                            pdfs = pdfs,
                            onBackClick = { navController.popBackStack() },
                            onDepartmentYearClick = { deptId, yr ->
                                navController.navigate(AppRoutes.departmentPdfs(deptId, yr))
                            },
                            onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOAD_MANAGER) },
                            onOpenPdfReader = { pdfId -> navController.navigate(AppRoutes.pdfReader(pdfId)) },
                            onOpenFullBook = { pdfId ->
                                val clicked = pdfs.firstOrNull { it.id == pdfId }
                                val isStarterBook = clicked?.id?.startsWith("book_") == true || clicked?.id?.startsWith("pdf_") == true
                                if (isStarterBook) {
                                    navController.navigate(AppRoutes.fullBookReader(pdfId))
                                } else {
                                    navController.navigate(AppRoutes.pdfReader(pdfId))
                                }
                            },
                            onOpenExamResults = { navController.navigate(AppRoutes.EXAM_RESULTS) },
                            bookmarks = bookmarks,
                            savedAnswers = savedAnswers,
                            onOpenSavedAnswer = { ans ->
                                aiViewModel.selectAnswer(ans)
                                navController.navigate(AppRoutes.ANSWER_DETAILS)
                            },
                            onRemoveBookmark = { mainViewModel.removeBookmarkById(it) },
                            onDeleteSavedAnswer = { aiViewModel.deleteSavedAnswer(it) },
                            isDownloadedCheck = { academicViewModel.isPdfDownloaded(it) },
                            offlineRefreshTick = offlineRefreshTick,
                            onDeleteOfflinePdf = { academicViewModel.deleteOfflinePdf(it) }
                        )
                    }

                    composable(
                        route = AppRoutes.DEPARTMENT_PDFS,
                        arguments = listOf(
                            navArgument("departmentId") { type = NavType.StringType },
                            navArgument("year") { type = NavType.IntType; defaultValue = 1 }
                        )
                    ) { backStackEntry ->
                        val deptId = backStackEntry.arguments?.getString("departmentId") ?: ""
                        val yearArg = backStackEntry.arguments?.getInt("year") ?: 1
                        val dept = departments.firstOrNull { it.id == deptId }
                        DepartmentPdfScreen(
                            department = dept,
                            initialYear = yearArg,
                            pdfs = pdfs,
                            downloadStates = downloadStates,
                            isDownloadedCheck = { academicViewModel.isPdfDownloaded(it) },
                            offlineRefreshTick = offlineRefreshTick,
                            onBackClick = { navController.popBackStack() },
                            onOpenPdfReader = { pdfId -> navController.navigate(AppRoutes.pdfReader(pdfId)) },
                            onDownloadPdf = { academicViewModel.startPdfDownload(it) },
                            onCancelDownload = { academicViewModel.cancelPdfDownload(it) },
                            onOpenFullBook = { pdfId -> navController.navigate(AppRoutes.fullBookReader(pdfId)) }
                        )
                    }

                    composable(
                        route = AppRoutes.FULL_BOOK_READER,
                        arguments = listOf(navArgument("pdfId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val pdfId = backStackEntry.arguments?.getString("pdfId") ?: ""
                        val pdf = pdfs.firstOrNull { it.id == pdfId }
                        val isBookmarked = bookmarks.any { it.targetId == pdfId && (it.itemType == "pdf" || it.itemType == "pdf_page") }
                        FullBookReaderScreen(
                            pdf = pdf,
                            isBookmarked = isBookmarked,
                            getInitialChapter = { key -> academicViewModel.getSavedPageProgress(key) },
                            onSaveChapterProgress = { key, idx -> academicViewModel.savePageProgress(key, idx) },
                            onRecordRecentPdf = { mainViewModel.recordRecentPdf(it) },
                            onToggleBookmark = { res, chapterNum ->
                                mainViewModel.toggleBookmark(
                                    itemType = "pdf_page",
                                    targetId = res.id,
                                    title = res.title,
                                    subtitle = "${res.departmentName} • অধ্যায় $chapterNum",
                                    pageNumber = chapterNum.toLong()
                                )
                            },
                            onOpenPdfReader = { id -> navController.navigate(AppRoutes.pdfReader(id)) },
                            onAskAi = { prompt -> navigateToAiSolverWithPrompt(prompt) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.EXAM_RESULTS) {
                        ExamResultsScreen(
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = AppRoutes.PDF_READER,
                        arguments = listOf(navArgument("pdfId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val pdfId = backStackEntry.arguments?.getString("pdfId") ?: ""
                        val pdf = pdfs.firstOrNull { it.id == pdfId }
                        val isBookmarked = bookmarks.any { it.targetId == pdfId && (it.itemType == "pdf" || it.itemType == "pdf_page") }
                        val isCachedOffline = remember(pdf?.id, offlineRefreshTick, downloadStates) {
                            pdf?.let { academicViewModel.isPdfDownloaded(it) } == true
                        }
                        PdfReaderScreen(
                            pdf = pdf,
                            isBookmarked = isBookmarked,
                            ensureLocalPdf = { academicViewModel.ensureLocalPdfReady(it) },
                            getInitialPage = { academicViewModel.getSavedPageProgress(it) },
                            onSavePageProgress = { id, page -> academicViewModel.savePageProgress(id, page) },
                            onRecordRecentPdf = { mainViewModel.recordRecentPdf(it) },
                            onTogglePageBookmark = { res, pageNum ->
                                mainViewModel.toggleBookmark(
                                    itemType = "pdf_page",
                                    targetId = res.id,
                                    title = res.title,
                                    subtitle = res.departmentName,
                                    pageNumber = pageNum.toLong()
                                )
                            },
                            onBackClick = { navController.popBackStack() },
                            downloadState = downloadStates[pdfId],
                            isOfflineCached = isCachedOffline,
                            onAskAiAboutPage = { book, pageNum, pageBitmap ->
                                if (pageBitmap != null) {
                                    aiViewModel.setAttachedBitmaps(listOf(pageBitmap))
                                }
                                val prompt = buildString {
                                    append("বই: ${book.title}")
                                    if (book.titleEn.isNotBlank()) append(" (${book.titleEn})")
                                    if (book.courseCode.isNotBlank()) append(" • বিষয় কোড: ${book.courseCode}")
                                    append(" • পৃষ্ঠা নং: $pageNum\n")
                                    append("সংযুক্ত পৃষ্ঠাটির বিষয়বস্তু, মূল পয়েন্ট এবং জাতীয় বিশ্ববিদ্যালয়ের পরীক্ষায় আসার মতো প্রশ্নোত্তর সহজ বাংলায় বুঝিয়ে দাও।")
                                }
                                navigateToAiSolverWithPrompt(prompt)
                            }
                        )
                    }

                    composable(AppRoutes.DOWNLOAD_MANAGER) {
                        DownloadManagerScreen(
                            pdfs = pdfs,
                            downloadStates = downloadStates,
                            isDownloadedCheck = { academicViewModel.isPdfDownloaded(it) },
                            offlineRefreshTick = offlineRefreshTick,
                            onBackClick = { navController.popBackStack() },
                            onOpenPdf = { pdfId -> navController.navigate(AppRoutes.pdfReader(pdfId)) },
                            onRetryDownload = { academicViewModel.startPdfDownload(it) },
                            onCancelDownload = { academicViewModel.cancelPdfDownload(it) },
                            onDeleteOfflinePdf = { academicViewModel.deleteOfflinePdf(it) }
                        )
                    }

                    composable(AppRoutes.PREVIOUS_QUESTIONS) {
                        PreviousQuestionScreen(
                            questions = questions,
                            onBack = { navController.popBackStack() },
                            onSolveWithAi = { prompt -> navigateToAiSolverWithPrompt(prompt) },
                            onSubmitReport = { type, id, reason, details ->
                                mainViewModel.submitReport(type, id, reason, details)
                            }
                        )
                    }

                    composable(AppRoutes.SUGGESTIONS) {
                        SuggestionScreen(
                            questions = questions,
                            bookmarks = bookmarks,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { item ->
                                mainViewModel.toggleBookmark(
                                    itemType = "suggestion",
                                    targetId = item.id,
                                    title = item.prompt,
                                    subtitle = item.subjectName
                                )
                            },
                            onSolveWithAi = { prompt -> navigateToAiSolverWithPrompt(prompt) }
                        )
                    }

                    composable(AppRoutes.MCQ_PRACTICE) {
                        McqPracticeScreen(
                            questions = questions,
                            generatedMcqsState = generatedMcqsState,
                            remoteConfig = aiRemoteConfig,
                            onBack = { navController.popBackStack() },
                            onGenerateAiMcqs = { topic, yrLabel, count, lang, cfg ->
                                aiViewModel.generateMcqs(topic, yrLabel, count, lang, cfg)
                            },
                            aiQuotaState = aiQuotaState,
                            onOpenBuyLimit = { aiViewModel.requestOpenBuyLimit() }
                        )
                    }

                    composable(AppRoutes.MODEL_TEST) {
                        ModelTestScreen(
                            modelTests = modelTests,
                            questions = questions,
                            testHistory = testResults,
                            onBack = { navController.popBackStack() },
                            onSaveResult = { academicViewModel.recordModelTestResult(it) }
                        )
                    }

                    composable(AppRoutes.BOOKMARKS) {
                        BookmarkScreen(
                            bookmarks = bookmarks,
                            savedAnswers = savedAnswers,
                            onOpenSavedAnswer = { ans ->
                                aiViewModel.selectAnswer(ans)
                                navController.navigate(AppRoutes.ANSWER_DETAILS)
                            },
                            onOpenPdf = { pdfId -> navController.navigate(AppRoutes.pdfReader(pdfId)) },
                            onRemoveBookmark = { mainViewModel.removeBookmarkById(it) },
                            onDeleteSavedAnswer = { aiViewModel.deleteSavedAnswer(it) }
                        )
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            profile = userProfile,
                            departments = departments,
                            bookmarksCount = bookmarks.size,
                            savedAnswersCount = savedAnswers.size,
                            testResults = testResults,
                            isBackendAdmin = isBackendAdmin,
                            onSavePreferences = { name, dId, dName, yr, lang ->
                                mainViewModel.saveProfilePreferences(name, dId, dName, yr, lang)
                            },
                            onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOAD_MANAGER) },
                            onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                            onOpenAdminPanel = { navigateToAdminGate() },
                            onOpenAboutDeveloper = { navController.navigate(AppRoutes.ABOUT_DEVELOPER) },
                            onSignOut = {
                                scope.launch { prefs.clearUserSessionData() }
                                signOut(credentialManager, scope)
                            },
                            developerProfile = developerProfile,
                            aiQuotaState = aiQuotaState,
                            onOpenBuyLimit = { aiViewModel.requestOpenBuyLimit() },
                            appBranding = appBranding,
                            onOpenPrivacyCenter = { navController.navigate(AppRoutes.PRIVACY_CENTER) },
                            keyboardProgress = keyboardProgress,
                            completedSkillsCount = completedComputerSkills.size,
                            conversationsCount = conversations.size,
                            cloudSyncEnabled = cloudLearningSyncEnabled,
                            cloudSyncStatus = cloudSyncStatus,
                            onSyncLearningNow = { superAppViewModel.syncLearningProgressNow() },
                            onOpenAiChats = { navigateTopTab(AppRoutes.AI_SOLVER) },
                            onOpenKeyboardLab = { navController.navigate(AppRoutes.PC_KEYBOARD_LAB) },
                            onOpenComputerSkills = { navController.navigate(AppRoutes.COMPUTER_SKILLS) }
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            themeMode = themeMode,
                            languagePref = languagePref,
                            updateState = updateState,
                            onBack = { navController.popBackStack() },
                            onThemeModeChange = { mainViewModel.setThemeMode(it) },
                            onLanguageChange = { mainViewModel.setLanguagePref(it) },
                            onCheckUpdates = { mainViewModel.checkForAppUpdates() },
                            onOpenPrivacyCenter = { navController.navigate(AppRoutes.PRIVACY_CENTER) },
                            notifStudyReminders = notifStudyReminders,
                            notifJobAlerts = notifJobAlerts,
                            notifAppUpdates = notifAppUpdates,
                            cloudSyncEnabled = cloudLearningSyncEnabled,
                            onToggleNotifStudyReminders = { superAppViewModel.setNotifStudyReminders(it) },
                            onToggleNotifJobAlerts = { superAppViewModel.setNotifJobAlerts(it) },
                            onToggleNotifAppUpdates = { superAppViewModel.setNotifAppUpdates(it) },
                            onToggleCloudSync = { superAppViewModel.setCloudLearningSyncEnabled(it) }
                        )
                    }

                    composable(AppRoutes.PRIVACY_CENTER) {
                        PrivacyCenterScreen(
                            aiMemoryEnabled = aiMemoryEnabled,
                            aiMemoryNotes = aiMemoryNotes,
                            userEmail = userProfile?.email.orEmpty(),
                            onToggleAiMemory = { superAppViewModel.setAiMemoryEnabled(it) },
                            onSaveAiMemoryNotes = { superAppViewModel.setAiMemoryNotes(it) },
                            onBuildBackupJson = { superAppViewModel.buildLocalBackupJson() },
                            onClearLocalWorkspaces = { superAppViewModel.clearAllLocalWorkspaceData() },
                            onDeleteAccount = { onSuccess, onError ->
                                mainViewModel.deleteOwnAccount(onDeleted = onSuccess, onError = onError)
                            },
                            onAccountDeletedSignOut = {
                                scope.launch { prefs.clearUserSessionData() }
                                signOut(credentialManager, scope)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.SUJAT_ALI_COLLEGE) {
                        SujatAliCollegeScreen(
                            config = collegeProfile,
                            sections = collegeSections,
                            isBackendAdmin = canCustomizeCollege,
                            onBackClick = { navController.popBackStack() },
                            onCustomizeClick = {
                                if (isAdminAuthorized || isCollegeModerator) {
                                    navController.navigate(AppRoutes.ADMIN_COLLEGE_EDITOR)
                                } else {
                                    navController.navigate(AppRoutes.ADMIN_PASSWORD)
                                }
                            },
                            currentUserId = currentUserId,
                            currentUserProfile = userProfile,
                            collegePosts = collegePosts,
                            activePostComments = activePostComments,
                            isSubmittingPost = isSubmittingCollegePost,
                            onCreatePost = { category, text, imageUrl, onSuccess ->
                                mainViewModel.createCollegePost(category, text, imageUrl, onSuccess)
                            },
                            onToggleLikePost = { post -> mainViewModel.toggleLikeCollegePost(post) },
                            onTogglePinPost = { post -> mainViewModel.togglePinCollegePost(post) },
                            onDeletePost = { postId -> mainViewModel.deleteCollegePost(postId) },
                            onOpenPostComments = { postId -> mainViewModel.openPostComments(postId) },
                            onClosePostComments = { mainViewModel.closePostComments() },
                            onAddPostComment = { postId, text, onSuccess ->
                                mainViewModel.addCollegePostComment(postId, text, onSuccess)
                            },
                            onDeletePostComment = { postId, commentId ->
                                mainViewModel.deleteCollegePostComment(postId, commentId)
                            },
                            onReportPost = { post, reason, details ->
                                mainViewModel.reportCollegePost(post, reason, details)
                            }
                        )
                    }

                    composable(AppRoutes.CAMPUS_BOOK) {
                        val bookmarkedPostIds = remember(bookmarks) {
                            bookmarks.filter { it.itemType == "college_post" }.map { it.targetId }.toSet()
                        }
                        val activePostIdForComments by mainViewModel.activePostIdForComments.collectAsStateWithLifecycle()
                        CampusBookScreen(
                            currentUserId = currentUserId,
                            currentUserProfile = userProfile,
                            canModerate = canCustomizeCollege,
                            posts = collegePosts,
                            stories = campusStories,
                            friendships = campusFriendships,
                            notifications = campusNotifications,
                            directoryUsers = chatDirectoryUsers,
                            activePostIdForComments = activePostIdForComments,
                            activePostComments = activePostComments,
                            bookmarkedPostIds = bookmarkedPostIds,
                            unreadChatCount = totalUnreadChatCount,
                            isSubmittingPost = isSubmittingCampusPost,
                            isSubmittingStory = isSubmittingCampusStory,
                            onBackClick = { navigateTopTab(AppRoutes.HOME) },
                            showBackButton = false,
                            onOpenMessenger = { navController.navigate(AppRoutes.USER_CHAT_LIST) },
                            onMessageUser = { partner ->
                                chatViewModel.openChatWithUser(partner, userProfile) { chatId ->
                                    navController.navigate(AppRoutes.userChatRoom(chatId))
                                }
                            },
                            onEditProfile = { navigateTopTab(AppRoutes.PROFILE) },
                            onCreatePost = { category, text, imageUrl, bgStyle, feeling, pollOptions, hashtags, threadItems, quotedPost, onSuccess ->
                                campusBookViewModel.createSocialPost(
                                    profile = userProfile,
                                    category = category,
                                    text = text,
                                    imageUrl = imageUrl,
                                    bgStyle = bgStyle,
                                    feeling = feeling,
                                    pollOptions = pollOptions,
                                    hashtags = hashtags,
                                    threadItems = threadItems,
                                    quotedPost = quotedPost,
                                    onSuccess = onSuccess
                                )
                            },
                            onEditPost = { postId, category, text, bgStyle, feeling, hashtags, threadItems, onSuccess ->
                                campusBookViewModel.editSocialPost(
                                    postId = postId,
                                    category = category,
                                    text = text,
                                    bgStyle = bgStyle,
                                    feeling = feeling,
                                    hashtags = hashtags,
                                    threadItems = threadItems,
                                    onSuccess = onSuccess
                                )
                            },
                            onEchoRepost = { post ->
                                campusBookViewModel.toggleEchoRepost(post, userProfile)
                            },
                            onVotePoll = { post, optionIndex ->
                                campusBookViewModel.voteOnPoll(post, optionIndex)
                            },
                            onReactToPost = { post, emoji ->
                                campusBookViewModel.reactToPost(post, emoji, userProfile)
                            },
                            onSharePost = { post ->
                                campusBookViewModel.recordPostShare(post.id)
                            },
                            onToggleBookmarkPost = { post ->
                                mainViewModel.toggleBookmark(
                                    itemType = "college_post",
                                    targetId = post.id,
                                    title = post.authorName.ifBlank { "Solución পোস্ট" },
                                    subtitle = post.text.take(80).ifBlank { post.authorDept }
                                )
                            },
                            onTogglePinPost = { post -> mainViewModel.togglePinCollegePost(post) },
                            onDeletePost = { postId -> mainViewModel.deleteCollegePost(postId) },
                            onReportPost = { post, reason, details ->
                                mainViewModel.reportCollegePost(post, reason, details)
                            },
                            onOpenComments = { postId -> mainViewModel.openPostComments(postId) },
                            onCloseComments = { mainViewModel.closePostComments() },
                            onAddComment = { post, commentText, onSuccess ->
                                campusBookViewModel.addSocialComment(post, userProfile, commentText, onSuccess)
                            },
                            onDeleteComment = { postId, commentId ->
                                mainViewModel.deleteCollegePostComment(postId, commentId)
                            },
                            onCreateStory = { text, imageUrl, bgStyle, onSuccess ->
                                campusBookViewModel.createStory(userProfile, text, imageUrl, bgStyle, onSuccess)
                            },
                            onMarkStoryViewed = { storyId ->
                                campusBookViewModel.markStoryViewed(storyId)
                            },
                            onDeleteStory = { storyId ->
                                campusBookViewModel.deleteStory(storyId)
                            },
                            onSendFriendRequest = { target ->
                                campusBookViewModel.sendFriendRequest(userProfile, target)
                            },
                            onAcceptFriendRequest = { req ->
                                campusBookViewModel.acceptFriendRequest(req, userProfile)
                            },
                            onRemoveFriendship = { pairId, msg ->
                                campusBookViewModel.removeFriendship(pairId, msg)
                            },
                            onMarkNotificationRead = { notifId ->
                                campusBookViewModel.markNotificationRead(notifId)
                            },
                            onMarkAllNotificationsRead = {
                                campusBookViewModel.markAllNotificationsRead()
                            }
                        )
                    }

                    composable(AppRoutes.FOOTBALL_CENTER) {
                        val footballRepo = remember { FootballRepository() }
                        val liveSportsRepo = remember { LiveSportsRepository() }
                        val footballViewModel: FootballViewModel = viewModel(
                            key = "football_center",
                            factory = object : ViewModelProvider.Factory {
                                @Suppress("UNCHECKED_CAST")
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    return FootballViewModel(
                                        repository = footballRepo,
                                        prefs = prefs,
                                        liveSportsRepo = liveSportsRepo,
                                        firestoreRepo = firestoreRepo
                                    ) as T
                                }
                            }
                        )
                        FootballCenterScreen(
                            viewModel = footballViewModel,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.JOB_CIRCULARS) {
                        JobCircularsScreen(
                            viewModel = superAppViewModel,
                            studentName = userProfile?.displayName.orEmpty(),
                            studentDepartment = userProfile?.selectedDepartmentName.orEmpty(),
                            onBackClick = { navController.popBackStack() },
                            onAskAiPrep = { prompt -> navigateToAiSolverWithPrompt(prompt) }
                        )
                    }

                    composable(AppRoutes.NEWS_AND_GK) {
                        NewsAndCurrentAffairsScreen(
                            viewModel = superAppViewModel,
                            onBackClick = { navController.popBackStack() },
                            onAskAi = { prompt -> navigateToAiSolverWithPrompt(prompt) }
                        )
                    }

                    composable(AppRoutes.PC_KEYBOARD_LAB) {
                        PcKeyboardLabScreen(
                            progress = keyboardProgress,
                            onSaveProgress = { superAppViewModel.saveKeyboardProgress(it) },
                            onBackClick = { navController.popBackStack() },
                            onOpenComputerSkills = { navController.navigate(AppRoutes.COMPUTER_SKILLS) }
                        )
                    }

                    composable(AppRoutes.COMPUTER_SKILLS) {
                        ComputerSkillsCenterScreen(
                            completedSkillIds = completedComputerSkills,
                            onToggleComplete = { skillId -> superAppViewModel.toggleComputerSkillCompleted(skillId) },
                            onOpenKeyboardLab = { navController.navigate(AppRoutes.PC_KEYBOARD_LAB) },
                            onAskAiTopic = { prompt -> navigateToAiSolverWithPrompt(prompt) },
                            onBackClick = { navController.popBackStack() },
                            learnerName = userProfile?.displayName?.takeIf { it.isNotBlank() } ?: "Solución Learner",
                            bestWpm = keyboardProgress.bestWpm
                        )
                    }

                    composable(
                        route = AppRoutes.DAILY_SUPER_TOOLS,
                        arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                    ) { backStackEntry ->
                        val tabArg = backStackEntry.arguments?.getInt("tab") ?: 0
                        DailySuperToolsScreen(
                            viewModel = superAppViewModel,
                            initialTab = tabArg,
                            onOpenSuperHub = { navController.navigate(AppRoutes.superHub()) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = AppRoutes.SUPER_HUB,
                        arguments = listOf(
                            navArgument("category") { type = NavType.StringType; defaultValue = "all" },
                            navArgument("toolId") { type = NavType.StringType; defaultValue = "" }
                        )
                    ) { backStackEntry ->
                        val catArg = backStackEntry.arguments?.getString("category") ?: "all"
                        val toolArg = backStackEntry.arguments?.getString("toolId") ?: ""
                        HundredFeaturesHubScreen(
                            viewModel = superAppViewModel,
                            initialCategoryKey = catArg,
                            initialToolId = toolArg,
                            onOpenDailyToolsTab = { tab -> navController.navigate(AppRoutes.dailySuperTools(tab)) },
                            onOpenJobCircularsHub = { navController.navigate(AppRoutes.JOB_CIRCULARS) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.USER_CHAT_LIST) {
                        UserChatListScreen(
                            currentUserId = currentUserId,
                            chats = myChats,
                            directoryUsers = chatDirectoryUsers,
                            isOpeningChat = isOpeningChat,
                            onBackClick = { navController.popBackStack() },
                            onOpenThread = { thread ->
                                chatViewModel.openChatById(thread.id)
                                navController.navigate(AppRoutes.userChatRoom(thread.id))
                            },
                            onStartChatWithUser = { partner ->
                                chatViewModel.openChatWithUser(partner, userProfile) { chatId ->
                                    navController.navigate(AppRoutes.userChatRoom(chatId))
                                }
                            },
                            publicGroups = publicGroups,
                            onJoinPublicGroup = { group ->
                                chatViewModel.joinPublicGroup(group.id, userProfile) { chatId ->
                                    navController.navigate(AppRoutes.userChatRoom(chatId))
                                }
                            },
                            onCreateGroupChat = { groupName, groupDesc, groupPhoto, isPublic, members ->
                                chatViewModel.createGroupChat(
                                    groupName = groupName,
                                    members = members,
                                    myProfile = userProfile,
                                    groupDescription = groupDesc,
                                    groupPhoto = groupPhoto,
                                    isPublic = isPublic
                                ) { chatId ->
                                    navController.navigate(AppRoutes.userChatRoom(chatId))
                                }
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.USER_CHAT_ROOM,
                        arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
                        LaunchedEffect(chatId) {
                            if (chatId.isNotBlank()) {
                                chatViewModel.openChatById(chatId)
                            }
                        }
                        DisposableEffect(chatId) {
                            onDispose {
                                chatViewModel.closeActiveChat()
                            }
                        }
                        val partnerUid = activeChatThread?.partnerUid(currentUserId).orEmpty()
                        val partnerProfile = chatDirectoryUsers.firstOrNull { it.userId == partnerUid }
                        val myDisplayName = userProfile?.displayName?.takeIf { it.isNotBlank() } ?: "NU Student"
                        UserChatRoomScreen(
                            currentUserId = currentUserId,
                            thread = activeChatThread,
                            partnerProfile = partnerProfile,
                            messages = activeChatMessages,
                            replyingTo = chatReplyingTo,
                            pendingImageDataUri = chatPendingImage,
                            isProcessingImage = isProcessingChatImage,
                            isSending = isSendingChatMessage,
                            onBackClick = {
                                chatViewModel.closeActiveChat()
                                navController.popBackStack()
                            },
                            onComposerTextChanged = { chatViewModel.onComposerTextChanged(it) },
                            onAttachPhotoUri = { uri -> chatViewModel.attachPhotoUri(context, uri) },
                            onClearPendingPhoto = { chatViewModel.clearPendingImage() },
                            onSelectReply = { chatViewModel.setReplyingTo(it) },
                            onSendMessage = { text -> chatViewModel.sendMessage(myDisplayName, text) },
                            onMarkRead = { chatViewModel.markActiveChatRead() },
                            onDeleteMessageForAll = { msgId -> chatViewModel.deleteMessageForEveryone(msgId) },
                            onToggleBlock = { chatViewModel.toggleBlockPartner() },
                            onReportUser = { reason, details -> chatViewModel.reportPartner(reason, details) },
                            directoryUsers = chatDirectoryUsers,
                            myChatBlock = myChatBlock,
                            onSendVoiceMessage = { audioUri, durationSec ->
                                chatViewModel.sendVoiceMessage(myDisplayName, audioUri, durationSec)
                            },
                            onAddGroupMembers = { members -> chatViewModel.addGroupMembers(members) },
                            onLeaveGroup = {
                                chatViewModel.leaveActiveGroup { navController.popBackStack() }
                            },
                            onReportSpecificUser = { targetUid, targetName, reason, details ->
                                chatViewModel.reportUserById(targetUid, targetName, reason, details)
                            },
                            onToggleReaction = { msg, emoji ->
                                chatViewModel.toggleMessageReaction(msg, emoji)
                            }
                        )
                    }

                    composable(AppRoutes.ABOUT_DEVELOPER) {
                        AboutDeveloperScreen(
                            onBack = { navController.popBackStack() },
                            developerProfile = developerProfile,
                            appBranding = appBranding
                        )
                    }

                    composable(AppRoutes.ADMIN_PASSWORD) {
                        LaunchedEffect(isAdminAuthorized) {
                            if (isAdminAuthorized) {
                                navController.navigate(AppRoutes.ADMIN_DASHBOARD) {
                                    popUpTo(AppRoutes.ADMIN_PASSWORD) { inclusive = true }
                                }
                            }
                        }
                        AdminPasswordScreen(
                            isBackendAdminAccount = isAdminAccount,
                            hasPinConfigured = hasPinConfigured,
                            lockoutState = lockoutState,
                            isVerifying = isAdminVerifying,
                            authError = adminAuthError,
                            onBack = { navController.popBackStack() },
                            onRefreshStatus = { adminViewModel.refreshAdminStatus() },
                            onVerifyPin = { adminViewModel.verifyAndUnlock(it) },
                            onInitializePin = { adminViewModel.initializeBackendPin(it) },
                            onClearError = { adminViewModel.clearAuthError() },
                            isCollegeModerator = isCollegeModerator || adminViewModel.isCollegeModerator.collectAsStateWithLifecycle().value,
                            onOpenCollegeModeratorEditor = {
                                navController.navigate(AppRoutes.ADMIN_COLLEGE_EDITOR) {
                                    popUpTo(AppRoutes.ADMIN_PASSWORD) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(AppRoutes.ADMIN_DASHBOARD) {
                        LaunchedEffect(isAdminAuthorized) {
                            if (!isAdminAuthorized) {
                                navController.popBackStack()
                            }
                        }
                        val reportsState by adminViewModel.reports.collectAsStateWithLifecycle()
                        val purchaseRequestsState by adminViewModel.purchaseRequests.collectAsStateWithLifecycle()
                        val adminLogs by adminViewModel.adminLogs.collectAsStateWithLifecycle()
                        val usageSummary by adminViewModel.adminUsageSummary.collectAsStateWithLifecycle()
                        val adminDepartments by adminViewModel.adminDepartments.collectAsStateWithLifecycle()
                        val adminSubjects by adminViewModel.adminSubjects.collectAsStateWithLifecycle()
                        val adminPdfs by adminViewModel.adminPdfs.collectAsStateWithLifecycle()
                        val adminAuthPolicy by adminViewModel.authPolicy.collectAsStateWithLifecycle()
                        val appVersionInfo by adminViewModel.appVersionInfo.collectAsStateWithLifecycle()
                        val apkVerification by adminViewModel.apkVerification.collectAsStateWithLifecycle()
                        val isMotherAdmin by adminViewModel.isMotherAdmin.collectAsStateWithLifecycle()
                        val adminMembers by adminViewModel.adminMembers.collectAsStateWithLifecycle()
                        val liveChannelsConfig by adminViewModel.liveChannelsConfig.collectAsStateWithLifecycle()
                        val openReportsCount = (reportsState as? UiState.Success)?.data?.count { it.status == "open" } ?: 0
                        val pendingPurchasesCount = (purchaseRequestsState as? UiState.Success)?.data?.count { it.status == "pending" } ?: 0
                        AdminDashboardScreen(
                            departmentsCount = adminDepartments.size,
                            subjectsCount = adminSubjects.size,
                            pdfsCount = adminPdfs.size,
                            openReportsCount = openReportsCount,
                            remoteConfig = aiRemoteConfig,
                            adminLogs = adminLogs,
                            onBack = { navController.popBackStack() },
                            onLockPanel = {
                                adminViewModel.lockAdminPanel()
                                navController.popBackStack()
                            },
                            onSeedCatalog = { adminViewModel.seedStarterCatalog() },
                            onSaveAiConfig = { adminViewModel.saveAiConfig(it) },
                            onNavigatePdfUpload = { navController.navigate(AppRoutes.ADMIN_PDF_UPLOAD) },
                            onNavigateContentEditor = { navController.navigate(AppRoutes.ADMIN_CONTENT_EDITOR) },
                            onNavigateAnnouncements = { navController.navigate(AppRoutes.ADMIN_ANNOUNCEMENTS) },
                            onNavigateReports = { navController.navigate(AppRoutes.ADMIN_REPORTS) },
                            developerProfile = developerProfile,
                            onSaveDeveloperProfile = { adminViewModel.saveDeveloperProfile(it) },
                            pendingPurchasesCount = pendingPurchasesCount,
                            onNavigateAiLimits = { navController.navigate(AppRoutes.ADMIN_LIMIT_MANAGEMENT) },
                            onNavigateCollegeEditor = { navController.navigate(AppRoutes.ADMIN_COLLEGE_EDITOR) },
                            userUsageSummary = usageSummary,
                            onSeedAllPdfs = { adminViewModel.seedAllHonoursPdfs() },
                            authPolicy = adminAuthPolicy,
                            onSaveAuthPolicy = { adminViewModel.saveAuthPolicy(it) },
                            appVersionInfo = appVersionInfo,
                            apkVerification = apkVerification,
                            onVerifyApkUrl = { url -> adminViewModel.verifyApkDownloadUrl(url) },
                            onToggleAppUpdateEnabled = { enabled -> adminViewModel.toggleAppUpdateEnabled(enabled) },
                            onPublishAppUpdate = { code, name, url, notes, force, enabled ->
                                adminViewModel.publishAppVersionUpdate(code, name, url, notes, force, enabled)
                            },
                            isMotherAdmin = isMotherAdmin,
                            currentAdminEmail = adminViewModel.currentAdminEmail,
                            adminMembers = adminMembers,
                            onSaveAdminMember = { email, name, note, active ->
                                adminViewModel.saveAdminMember(email, name, note, active)
                            },
                            onDeleteAdminMember = { email ->
                                adminViewModel.deleteAdminMember(email)
                            },
                            appBranding = appBranding,
                            onSaveAppBranding = { adminViewModel.saveAppBranding(it) },
                            onPublishFullAppUpdate = { code, name, url, notes, force, enabled, minCode, webUrl, playUrl, sha ->
                                adminViewModel.publishAppVersionUpdate(
                                    versionCode = code,
                                    versionName = name,
                                    downloadUrl = url,
                                    releaseNotes = notes,
                                    forceUpdate = force,
                                    updateEnabled = enabled,
                                    minSupportedVersionCode = minCode,
                                    websiteApkUrl = webUrl,
                                    playStoreUrl = playUrl,
                                    sha256Checksum = sha
                                )
                            },
                            liveChannelsConfig = liveChannelsConfig,
                            onSaveLiveChannelsConfig = { adminViewModel.saveLiveSportsChannels(it) },
                            onNavigateSmsManagement = { navController.navigate(AppRoutes.ADMIN_SMS_MANAGEMENT) }
                        )
                    }

                    composable(AppRoutes.ADMIN_PDF_UPLOAD) {
                        val adminDepartments by adminViewModel.adminDepartments.collectAsStateWithLifecycle()
                        val adminPdfs by adminViewModel.adminPdfs.collectAsStateWithLifecycle()
                        val adminUploadProgress by adminViewModel.pdfUploadProgress.collectAsStateWithLifecycle()
                        AdminPdfUploadScreen(
                            departments = adminDepartments,
                            pdfs = adminPdfs,
                            onBack = { navController.popBackStack() },
                            onUploadPdf = { pdf, uri -> adminViewModel.uploadPdfResource(pdf, uri) },
                            onDeletePdf = { adminViewModel.deletePdf(it) },
                            uploadProgress = adminUploadProgress
                        )
                    }

                    composable(AppRoutes.ADMIN_CONTENT_EDITOR) {
                        val adminDepartments by adminViewModel.adminDepartments.collectAsStateWithLifecycle()
                        val adminSubjects by adminViewModel.adminSubjects.collectAsStateWithLifecycle()
                        val adminChapters by adminViewModel.adminChapters.collectAsStateWithLifecycle()
                        val adminQuestions by adminViewModel.adminQuestions.collectAsStateWithLifecycle()
                        AdminContentEditorScreen(
                            departments = adminDepartments,
                            subjects = adminSubjects,
                            chapters = adminChapters,
                            questions = adminQuestions,
                            onBack = { navController.popBackStack() },
                            onSaveDepartment = { adminViewModel.saveDepartment(it) },
                            onDeleteDepartment = { adminViewModel.deleteDepartment(it) },
                            onSaveSubject = { adminViewModel.saveSubject(it) },
                            onDeleteSubject = { adminViewModel.deleteSubject(it) },
                            onSaveChapter = { adminViewModel.saveChapter(it) },
                            onSaveQuestion = { adminViewModel.saveQuestion(it) },
                            onDeleteChapter = { adminViewModel.deleteChapter(it) },
                            onDeleteQuestion = { adminViewModel.deleteQuestion(it) }
                        )
                    }

                    composable(AppRoutes.ADMIN_ANNOUNCEMENTS) {
                        val adminAnnouncements by adminViewModel.adminAnnouncements.collectAsStateWithLifecycle()
                        AdminAnnouncementScreen(
                            announcements = adminAnnouncements,
                            onBack = { navController.popBackStack() },
                            onSaveAnnouncement = { adminViewModel.saveAnnouncement(it) },
                            onDeleteAnnouncement = { adminViewModel.deleteAnnouncement(it) }
                        )
                    }

                    composable(AppRoutes.ADMIN_REPORTS) {
                        val reportsState by adminViewModel.reports.collectAsStateWithLifecycle()
                        val activeChatBlocks by adminViewModel.activeChatBlocks.collectAsStateWithLifecycle()
                        AdminReportScreen(
                            reportsState = reportsState,
                            onBack = { navController.popBackStack() },
                            onUpdateReport = { id, st, note -> adminViewModel.updateReportStatus(id, st, note) },
                            activeBlocks = activeChatBlocks,
                            onBlockUser = { targetUid, durationMinutes, reason, reportId ->
                                adminViewModel.blockReportedChatUser(targetUid, durationMinutes, reason, reportId)
                            },
                            onUnblockUser = { targetUid, reportId ->
                                adminViewModel.unblockReportedChatUser(targetUid, reportId)
                            }
                        )
                    }

                    composable(AppRoutes.ADMIN_LIMIT_MANAGEMENT) {
                        val limitConfig by adminViewModel.aiLimitConfig.collectAsStateWithLifecycle()
                        val purchaseRequestsState by adminViewModel.purchaseRequests.collectAsStateWithLifecycle()
                        AdminAiLimitScreen(
                            config = limitConfig,
                            purchaseRequestsState = purchaseRequestsState,
                            onBack = { navController.popBackStack() },
                            onSaveConfig = { adminViewModel.saveAiLimitConfig(it) },
                            onReviewRequest = { id, approve, note ->
                                adminViewModel.reviewPurchaseRequest(id, approve, note)
                            }
                        )
                    }

                    composable(AppRoutes.ADMIN_COLLEGE_EDITOR) {
                        val modStatus by adminViewModel.collegeModeratorStatus.collectAsStateWithLifecycle()
                        val hasCollegeAccess = isAdminAuthorized || isCollegeModerator || (modStatus == true)
                        LaunchedEffect(isAdminAuthorized, isCollegeModerator, modStatus) {
                            if (!isAdminAuthorized && !isCollegeModerator && modStatus == false) {
                                navController.popBackStack()
                            }
                        }
                        if (!hasCollegeAccess && modStatus == null) {
                            LoadingStateBox("কলেজ কাস্টমাইজার লোড হচ্ছে...")
                        } else if (hasCollegeAccess) {
                            val adminCollegeProfile by adminViewModel.collegeProfile.collectAsStateWithLifecycle()
                            val adminCollegeSections by adminViewModel.adminCollegeSections.collectAsStateWithLifecycle()
                            val moderators by adminViewModel.collegeModerators.collectAsStateWithLifecycle()
                            AdminCollegeEditorScreen(
                                config = adminCollegeProfile,
                                sections = adminCollegeSections,
                                onBack = { navController.popBackStack() },
                                onPreviewCollege = { navController.navigate(AppRoutes.SUJAT_ALI_COLLEGE) },
                                onSaveProfile = { adminViewModel.saveCollegeProfile(it) },
                                onSaveSection = { adminViewModel.saveCollegeSection(it) },
                                onDeleteSection = { adminViewModel.deleteCollegeSection(it) },
                                onMoveSection = { index, dir -> adminViewModel.moveCollegeSection(index, dir) },
                                onToggleSectionStatus = { adminViewModel.toggleCollegeSectionStatus(it) },
                                onSeedStarterTemplate = { adminViewModel.seedCollegeStarterData() },
                                isMainAdmin = isBackendAdmin && isAdminAuthorized,
                                moderators = moderators,
                                onSaveModerator = { email, name, note, active ->
                                    adminViewModel.saveCollegeModerator(email, name, note, active)
                                },
                                onDeleteModerator = { email -> adminViewModel.deleteCollegeModerator(email) }
                            )
                        }
                    }

                    composable(
                        route = AppRoutes.SMS_PLATFORM_HUB,
                        arguments = listOf(navArgument("tab") { type = NavType.StringType; defaultValue = "SEND_SMS" })
                    ) { backStackEntry ->
                        val rawTab = backStackEntry.arguments?.getString("tab") ?: "SEND_SMS"
                        val initialTab = SmsHubTab.entries.firstOrNull { it.name == rawTab } ?: SmsHubTab.SEND_SMS
                        SmsPlatformHubShell(
                            viewModel = smsViewModel,
                            initialTab = initialTab,
                            onBackClick = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onOpenChat = { navController.navigate(AppRoutes.USER_CHAT_LIST) },
                            onOpenProfile = { navigateTopTab(AppRoutes.PROFILE) }
                        )
                    }

                    composable(AppRoutes.ADMIN_SMS_MANAGEMENT) {
                        val canAccessSmsAdmin = isBackendAdmin && isAdminAuthorized
                        LaunchedEffect(canAccessSmsAdmin) {
                            if (!canAccessSmsAdmin) {
                                navController.popBackStack()
                            }
                        }
                        if (canAccessSmsAdmin) {
                            val usageSummary by adminViewModel.adminUsageSummary.collectAsStateWithLifecycle()
                            AdminSmsManagementScreen(
                                smsViewModel = smsViewModel,
                                totalUsersCount = usageSummary.totalUsers,
                                isOnline = isOnline,
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LoadingStateBox("অ্যাডমিন অনুমোদন যাচাই হচ্ছে...")
                        }
                    }
                }
            }
        }
    }

    if (showBuyLimitPrompt) {
        AiLimitPurchaseSheet(
            quota = aiQuotaState,
            config = aiLimitConfig,
            myRequests = myPurchaseRequests,
            onDismiss = { aiViewModel.dismissBuyLimitPrompt() },
                onSubmitRequest = { pkgTitle, credits, price, method, sender, trx ->
                    mainViewModel.submitAiLimitPurchaseRequest(
                        packageTitle = pkgTitle,
                        creditsAmount = credits,
                        priceBdt = price,
                        paymentMethod = method,
                        senderNumber = sender,
                        transactionId = trx
                    )
                }
            )
        }

        val liveUpdatePrompt = updatePromptInfo
        if (liveUpdatePrompt != null && liveUpdatePrompt.updateAvailable) {
            val canDismissPrompt = !liveUpdatePrompt.forceUpdate || isAdminAccount
            AlertDialog(
                onDismissRequest = {
                    if (canDismissPrompt) {
                        mainViewModel.dismissUpdatePrompt()
                    }
                },
                icon = {
                    Icon(
                        Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Text(
                        text = "নতুন আপডেট চলে এসেছে! (v${liveUpdatePrompt.latestVersionName})",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = liveUpdatePrompt.releaseNotes.ifBlank {
                                "অ্যাপের নতুন ভার্সন প্রকাশিত হয়েছে। সর্বশেষ ফিচার ও দ্রুত পারফরম্যান্সের জন্য এখনই আপডেট করুন।"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (liveUpdatePrompt.sha256Checksum.isNotBlank()) {
                            Text(
                                text = "SHA-256: ${liveUpdatePrompt.sha256Checksum}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "টিপস: আপডেট বাটনে চাপলে সরাসরি Downloads ফোল্ডারে সেভ হবে। Xiaomi/MIUI ফোনে 'packageInfo is null (33)' দেখালে File Manager > Download থেকে APK ইনস্টল করুন বা Settings > Apps > Package Installer > Clear Data দিন।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (liveUpdatePrompt.playStoreUrl.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    UpdateChecker.openApkDownloadExternally(
                                        context = context,
                                        url = liveUpdatePrompt.playStoreUrl
                                    )
                                },
                                modifier = Modifier.testTag("auto_update_play_store_button")
                            ) {
                                Text("Google Play Store দিয়ে আপডেট করুন")
                            }
                        }
                        TextButton(
                            onClick = {
                                UpdateChecker.openApkDownloadExternally(
                                    context = context,
                                    url = liveUpdatePrompt.websiteApkUrl.ifBlank { liveUpdatePrompt.downloadUrl }
                                )
                            },
                            modifier = Modifier.testTag("auto_update_chrome_fallback_button")
                        ) {
                            Text("অথবা Chrome / অফিসিয়াল ওয়েবসাইটে খুলুন")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            UpdateChecker.enqueueApkViaSystemDownloadManager(
                                context = context,
                                url = liveUpdatePrompt.downloadUrl,
                                versionName = liveUpdatePrompt.latestVersionName
                            )
                        },
                        modifier = Modifier.testTag("auto_update_download_button")
                    ) {
                        Text("এখনই আপডেট করুন")
                    }
                },
                dismissButton = {
                    if (canDismissPrompt) {
                        TextButton(
                            onClick = { mainViewModel.dismissUpdatePrompt() },
                            modifier = Modifier.testTag("auto_update_later_button")
                        ) {
                            Text(if (liveUpdatePrompt.forceUpdate && isAdminAccount) "পরে (Admin)" else "পরে করবো")
                        }
                    }
                }
            )
        }
    }
