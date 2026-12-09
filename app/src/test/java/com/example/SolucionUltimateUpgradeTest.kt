package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.core.DocumentParserUtils
import com.example.core.KeyboardLabEngine
import com.example.core.KeyboardLabProgress
import com.example.data.model.AiAssistantMode
import com.example.data.model.AiMessage
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.AiResponseStyle
import com.example.ui.components.AiChatMarkdownRenderer
import com.example.ui.components.MarkdownBlock
import com.example.ui.components.MarkdownParser
import com.example.ui.screens.ai.AiConversationalWorkspace
import com.example.ui.screens.keyboard.ComputerSkillsCatalog
import com.example.ui.screens.keyboard.ComputerSkillsCenterScreen
import com.example.ui.screens.keyboard.PcKeyboardLabScreen
import com.example.ui.theme.HonoursSolutionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SolucionUltimateUpgradeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun keyboardLabEngine_computesMetricsAndSerializesProgressCleanly() {
        val wpm = KeyboardLabEngine.computeWpm(correctChars = 250, elapsedMs = 60_000L)
        val cpm = KeyboardLabEngine.computeCpm(totalTypedChars = 260, elapsedMs = 60_000L)
        val acc = KeyboardLabEngine.computeAccuracyPercent(correctChars = 95, totalTypedChars = 100)

        assertEquals(50, wpm)
        assertEquals(260, cpm)
        assertEquals(95, acc)

        assertTrue(KeyboardLabEngine.courses.size >= 9)
        assertTrue(KeyboardLabEngine.shortcutChallenges.size >= 15)
        assertTrue(KeyboardLabEngine.mainCompactRows.isNotEmpty())
        assertTrue(KeyboardLabEngine.numpadRows.isNotEmpty())

        val recorded = KeyboardLabEngine.recordSession(
            current = KeyboardLabProgress(),
            wpm = wpm,
            cpm = cpm,
            accuracyPercent = acc,
            durationSec = 60,
            wordsTyped = 50,
            modeLabel = "60s Test",
            missedChars = mapOf("k" to 2),
            completedLessonId = "l1"
        )
        val json = KeyboardLabEngine.serializeProgress(recorded)
        val parsed = KeyboardLabEngine.parseProgress(json)

        assertEquals(50, parsed.bestWpm)
        assertEquals(1, parsed.totalSessions)
        assertEquals(2, parsed.weakKeys["k"])
        assertTrue(parsed.completedLessonIds.contains("l1"))
        assertEquals("60s Test", parsed.history.first().modeLabel)
    }

    @Test
    fun documentParserUtils_extractsDocxXmlTextCleanly() {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("word/document.xml"))
            val xml = """
                <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
                  <w:body>
                    <w:p><w:r><w:t>Hello Solución AI Super App</w:t></w:r></w:p>
                    <w:p><w:r><w:t>PC Keyboard Lab &amp; Computer Skills</w:t></w:r></w:p>
                  </w:body>
                </w:document>
            """.trimIndent()
            zos.write(xml.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        val extracted = DocumentParserUtils.parseDocxText(ByteArrayInputStream(baos.toByteArray()))
        assertTrue(extracted.contains("Hello Solución AI Super App"))
        assertTrue(extracted.contains("PC Keyboard Lab"))
    }

    @Test
    fun markdownParser_parsesHeadingsListsTablesAndFencedCode() {
        val sample = """
            # Solución Guide
            Here is a **bold** summary with `inlineCode`.
            
            - First step
            - Second step
            
            | Mode | Speed |
            | --- | --- |
            | Flash | Instant |
            
            ```kotlin
            println("Solución")
            ```
        """.trimIndent()

        val blocks = MarkdownParser.parse(sample)
        assertTrue(blocks.any { it is MarkdownBlock.Heading && it.text == "Solución Guide" })
        assertTrue(blocks.any { it is MarkdownBlock.BulletItem && it.text == "First step" })
        assertTrue(blocks.any { it is MarkdownBlock.TableBlock && it.headers == listOf("Mode", "Speed") })
        assertTrue(blocks.any { it is MarkdownBlock.CodeBlock && it.language == "kotlin" && it.code.contains("println") })

        composeRule.setContent {
            HonoursSolutionTheme {
                AiChatMarkdownRenderer(markdown = sample)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Solución Guide").assertIsDisplayed()
        composeRule.onNodeWithTag("markdown_copy_code_button").assertIsDisplayed()
    }

    @Test
    fun pcKeyboardLabScreen_togglesLayoutRegistersKeypressAndSwitchesTabs() {
        composeRule.setContent {
            HonoursSolutionTheme {
                PcKeyboardLabScreen(
                    progress = KeyboardLabProgress(bestWpm = 42, avgAccuracy = 96),
                    onSaveProgress = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pc_key_A").assertIsDisplayed()
        composeRule.onNodeWithTag("pc_key_A").performClick()
        composeRule.onNodeWithTag("keyboard_layout_toggle").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("keyboard_tabs_row")
            .performScrollToNode(hasTestTag("keyboard_tab_shortcuts"))
        composeRule.onNodeWithTag("keyboard_tab_shortcuts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Shortcuts").assertIsDisplayed()

        composeRule.onNodeWithTag("keyboard_tabs_row")
            .performScrollToNode(hasTestTag("keyboard_tab_analytics"))
        composeRule.onNodeWithTag("keyboard_tab_analytics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Typing Performance & Heatmap").assertIsDisplayed()
        composeRule.onNodeWithText("42").assertIsDisplayed()
    }

    @Test
    fun computerSkillsCenterScreen_displays23ModulesWithProgrammingAndGatedCertificate() {
        var toggledId = ""
        assertEquals(23, ComputerSkillsCatalog.modules.size)
        assertTrue(ComputerSkillsCatalog.modules.any { it.id == "cs_programming_basics" })
        assertTrue(ComputerSkillsCatalog.modules.any { it.id == "cs_html_css" })
        assertTrue(ComputerSkillsCatalog.modules.any { it.id == "cs_python_basics" })
        composeRule.setContent {
            HonoursSolutionTheme {
                ComputerSkillsCenterScreen(
                    completedSkillIds = setOf("cs_basics"),
                    onToggleComplete = { toggledId = it },
                    onOpenKeyboardLab = {},
                    onAskAiTopic = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("computer_skills_list")
            .performScrollToNode(hasTestTag("computer_skill_card_cs_basics"))
        composeRule.onNodeWithText("Practical Steps:", substring = true).assertExists()
        composeRule.onNodeWithText("Practice Keys", substring = true).assertExists()

        composeRule.onNodeWithTag("computer_skill_complete_cs_basics").performClick()
        assertEquals("cs_basics", toggledId)

        composeRule.onNodeWithTag("computer_skills_list")
            .performScrollToNode(hasTestTag("computer_skill_card_cs_windows_os"))
        composeRule.onNodeWithTag("computer_skill_card_cs_windows_os").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Practical Steps:", substring = true).assertExists()
    }

    @Test
    fun aiConversationalWorkspace_rendersMarkdownChatStopButtonAndModes() {
        var sentPrompt = ""
        var sentMode: AiAssistantMode? = null
        var stopped = false

        composeRule.setContent {
            HonoursSolutionTheme {
                AiConversationalWorkspace(
                    conversations = emptyList(),
                    activeConversationId = null,
                    activeMessages = listOf(
                        AiMessage(id = "u1", role = "user", text = "Explain Kotlin Flow"),
                        AiMessage(id = "m1", role = "model", text = "## Kotlin Flow\nStreams values asynchronously.")
                    ),
                    streamingText = "```kotlin\nflowOf(1, 2)\n```",
                    isStreaming = true,
                    chatError = null,
                    isOnline = true,
                    remoteConfig = AiRemoteConfig(allowUserModelSwitch = true),
                    aiQuotaState = AiQuotaState(freeLimit = 10, usedCount = 1),
                    selectedModelId = "gemini-4-hydrogen",
                    selectedResponseStyle = AiResponseStyle.BALANCED,
                    aiMemoryEnabled = true,
                    aiMemoryNotes = "",
                    customInstructions = "",
                    attachedImages = emptyList(),
                    attachedDocuments = emptyList(),
                    isParsingDocument = false,
                    onBackClick = null,
                    onSwitchToStructuredExam = {},
                    onOpenBrainStudio = {},
                    onSelectConversation = {},
                    onRenameConversation = { _, _ -> },
                    onDeleteConversation = {},
                    onSelectModel = {},
                    onSelectResponseStyle = {},
                    onToggleMemory = {},
                    onSaveCustomInstructions = {},
                    onAttachImages = {},
                    onClearImages = {},
                    onAttachDocumentUri = {},
                    onRemoveDocument = {},
                    onSendMessage = { prompt, mode ->
                        sentPrompt = prompt
                        sentMode = mode
                    },
                    onStopGeneration = { stopped = true },
                    onEditAndResend = { _, _, _ -> },
                    onOpenBuyLimit = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Kotlin Flow").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_chat_stop_button").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_chat_stop_button").performClick()
        assertTrue(stopped)

        composeRule.onNodeWithTag("ai_mode_chip_coding_expert").performClick()
        composeRule.onNodeWithTag("ai_chat_input").performTextReplacement("Refactor function")
        // Verify input updates cleanly without crashing and no hardcoded academic template labels forced
        assertEquals("", sentPrompt)
        assertTrue(sentMode == null)
    }

    @Test
    fun homeDashboard_spotlightsFlagshipStudiosAndCoreHubsCleanly() {
        var keyboardOpened = false
        var skillsOpened = false

        composeRule.setContent {
            HonoursSolutionTheme {
                com.example.ui.screens.home.HomeDashboardScreen(
                    profile = null,
                    subjects = emptyList(),
                    pdfs = emptyList(),
                    announcements = emptyList(),
                    recentPdfIds = emptyList(),
                    recentSubjectIds = emptyList(),
                    bookmarksCount = 0,
                    onOpenDrawer = {},
                    onSearchClick = {},
                    onAiSolverClick = {},
                    onPoliticalScienceClick = {},
                    onYearClick = {},
                    onPdfLibraryClick = {},
                    onPreviousQuestionsClick = {},
                    onSuggestionsClick = {},
                    onMcqPracticeClick = {},
                    onModelTestClick = {},
                    onBookmarksClick = {},
                    onDownloadsClick = {},
                    onSubjectClick = {},
                    onPdfClick = {},
                    onAboutDeveloperClick = {},
                    onKeyboardLabClick = { keyboardOpened = true },
                    onComputerSkillsClick = { skillsOpened = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_search_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("home_ai_solver_banner").assertIsDisplayed()

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_keyboard_lab_card"))
        composeRule.onNodeWithTag("home_keyboard_lab_card").assertIsDisplayed().performClick()
        assertTrue(keyboardOpened)

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_computer_skills_card"))
        composeRule.onNodeWithTag("home_computer_skills_card").assertIsDisplayed().performClick()
        assertTrue(skillsOpened)

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_100_super_hub_card"))
        composeRule.onNodeWithTag("home_100_super_hub_card").assertIsDisplayed()

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_all_dept_pdf_card"))
        composeRule.onNodeWithTag("home_all_dept_pdf_card").assertIsDisplayed()

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_campus_book_card"))
        composeRule.onNodeWithTag("home_campus_book_card").assertIsDisplayed()
        composeRule.onNodeWithText("CampusBook").assertDoesNotExist()
    }

    @Test
    fun solucionSocialScreen_rendersSolucionHeaderAndSubTabsCleanly() {
        composeRule.setContent {
            HonoursSolutionTheme {
                com.example.ui.screens.social.CampusBookScreen(
                    currentUserId = "u_test",
                    currentUserProfile = null,
                    canModerate = false,
                    posts = emptyList(),
                    stories = emptyList(),
                    friendships = emptyList(),
                    notifications = emptyList(),
                    directoryUsers = emptyList(),
                    activePostIdForComments = null,
                    activePostComments = emptyList(),
                    bookmarkedPostIds = emptySet(),
                    unreadChatCount = 0,
                    isSubmittingPost = false,
                    isSubmittingStory = false,
                    onBackClick = {},
                    showBackButton = false,
                    onOpenMessenger = {},
                    onMessageUser = {},
                    onEditProfile = {},
                    onCreatePost = { _, _, _, _, _, _, _, _, _, _ -> },
                    onEditPost = { _, _, _, _, _, _, _, _ -> },
                    onVotePoll = { _, _ -> },
                    onReactToPost = { _, _ -> },
                    onSharePost = {},
                    onToggleBookmarkPost = {},
                    onTogglePinPost = {},
                    onDeletePost = {},
                    onReportPost = { _, _, _ -> },
                    onOpenComments = {},
                    onCloseComments = {},
                    onAddComment = { _, _, _ -> },
                    onDeleteComment = { _, _ -> },
                    onCreateStory = { _, _, _, _ -> },
                    onMarkStoryViewed = {},
                    onDeleteStory = {},
                    onSendFriendRequest = {},
                    onAcceptFriendRequest = {},
                    onRemoveFriendship = { _, _ -> },
                    onMarkNotificationRead = {},
                    onMarkAllNotificationsRead = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("solucion_social_header_title").assertIsDisplayed()
        composeRule.onNodeWithText("Solución").assertIsDisplayed()
        composeRule.onNodeWithText("CampusBook").assertDoesNotExist()
        composeRule.onNodeWithTag("campus_book_back_btn").assertDoesNotExist()
        composeRule.onNodeWithTag("campus_tab_feed").assertIsDisplayed()
        composeRule.onNodeWithTag("campus_tab_discover").assertIsDisplayed()
        composeRule.onNodeWithTag("campus_tab_friends").assertIsDisplayed()
        composeRule.onNodeWithTag("campus_tab_notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("campus_tab_profile").assertIsDisplayed()
    }

    @Test
    fun keyboardLab_avroBanglaTransliterationAndExcelShortcutsAndSpeedDurationsWork() {
        assertEquals("আমি বাংলা", KeyboardLabEngine.transliterateAvroPhonetic("ami bangla"))
        assertTrue(KeyboardLabEngine.shortcutChallenges.any { it.category == "Excel" && it.id == "sc_excel_format" })
        assertTrue(KeyboardLabEngine.speedTestPromptForDuration(600).isNotBlank())

        val recorded = KeyboardLabEngine.recordSession(
            current = KeyboardLabProgress(),
            wpm = 45,
            cpm = 230,
            accuracyPercent = 94,
            durationSec = 180,
            wordsTyped = 135,
            modeLabel = "3m Test",
            missedChars = mapOf("k" to 2),
            errorCount = 7
        )
        val parsed = KeyboardLabEngine.parseProgress(KeyboardLabEngine.serializeProgress(recorded))
        assertEquals(7, parsed.history.first().errorCount)
    }

    @Test
    fun pcKeyboardLabScreen_speedTestDurationsAndBanglaAvroLabInteractive() {
        composeRule.setContent {
            HonoursSolutionTheme {
                PcKeyboardLabScreen(
                    progress = KeyboardLabProgress(bestWpm = 38, avgAccuracy = 93),
                    onSaveProgress = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("keyboard_tabs_row")
            .performScrollToNode(hasTestTag("keyboard_tab_speed"))
        composeRule.onNodeWithTag("keyboard_tab_speed").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("speed_test_duration_60").assertExists()
        composeRule.onNodeWithTag("speed_test_duration_180").assertExists()
        composeRule.onNodeWithTag("speed_test_duration_300").assertExists()
        composeRule.onNodeWithTag("speed_test_duration_600").assertExists()
        composeRule.onNodeWithTag("speed_test_duration_custom").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("custom_speed_duration_input").performTextReplacement("90")
        composeRule.onNodeWithTag("custom_speed_duration_apply").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("keyboard_tabs_row")
            .performScrollToNode(hasTestTag("keyboard_tab_bangla"))
        composeRule.onNodeWithTag("keyboard_tab_bangla").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bangla_avro_input").performTextReplacement("ami bangla")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bangla_avro_preview").assertTextContains("আমি বাংলা", substring = true)
    }

    @Test
    fun computerSkillsCenter_certificateLockedUntilAll23ModulesCompleted() {
        val allIds = ComputerSkillsCatalog.modules.map { it.id }.toSet()
        composeRule.setContent {
            HonoursSolutionTheme {
                ComputerSkillsCenterScreen(
                    completedSkillIds = allIds,
                    onToggleComplete = {},
                    onOpenKeyboardLab = {},
                    onAskAiTopic = {},
                    onBackClick = {},
                    learnerName = "Test Learner",
                    bestWpm = 52
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("computer_skills_list")
            .performScrollToNode(hasTestTag("computer_skills_certificate_card"))
        composeRule.onNodeWithTag("computer_skills_certificate_button").assertExists()
        composeRule.onNodeWithText("23/23", substring = true).assertExists()
    }

    @Test
    fun aiCatalog_andUpdateChecker_andPrivacyCenter_andSmartProfileVerifyCleanly() {
        assertEquals("gemini-4-hydrogen", com.example.data.model.AiModelCatalog.geminiModels.first().id)
        assertTrue(AiAssistantMode.entries.contains(AiAssistantMode.TRANSLATION_ASSISTANT))
        assertTrue(com.example.data.model.AiModelCatalog.externalProviderSlots(AiRemoteConfig()).isEmpty())

        val forcedByMin = kotlinx.coroutines.runBlocking {
            com.example.core.UpdateChecker.checkForUpdates(
                remoteVersionCode = 999,
                remoteVersionName = "2.5.0",
                remoteNotes = "Security upgrade",
                remoteDownloadUrl = "https://honourssolution.com/downloads/Solucion.apk",
                remoteForceUpdate = false,
                remoteUpdateEnabled = true,
                remoteMinSupportedVersionCode = 999,
                remotePlayStoreUrl = "https://play.google.com/store/apps/details?id=com.aistudio.honourssolution.kqxmzn",
                remoteSha256Checksum = "abc123def456"
            )
        }
        assertTrue(forcedByMin.updateAvailable)
        assertTrue(forcedByMin.forceUpdate)
        assertEquals("abc123def456", forcedByMin.sha256Checksum)
        assertTrue(forcedByMin.playStoreUrl.startsWith("https://play.google.com/"))

        composeRule.setContent {
            HonoursSolutionTheme {
                com.example.ui.screens.profile.PrivacyCenterScreen(
                    aiMemoryEnabled = true,
                    aiMemoryNotes = "",
                    userEmail = "learner@example.com",
                    onToggleAiMemory = {},
                    onSaveAiMemoryNotes = {},
                    onBuildBackupJson = { "{}" },
                    onClearLocalWorkspaces = {},
                    onDeleteAccount = { _, _ -> },
                    onAccountDeletedSignOut = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        val privacyList = composeRule.onAllNodes(hasScrollAction()).onFirst()
        privacyList.performScrollToNode(hasTestTag("ai_data_disclosure_card"))
        composeRule.onNodeWithTag("ai_data_disclosure_card").assertExists()
        privacyList.performScrollToNode(hasTestTag("permissions_disclosure_card"))
        composeRule.onNodeWithTag("permissions_disclosure_card").assertExists()
        privacyList.performScrollToNode(hasTestTag("privacy_policy_card"))
        composeRule.onNodeWithTag("privacy_policy_card").assertExists()
        privacyList.performScrollToNode(hasTestTag("terms_of_service_card"))
        composeRule.onNodeWithTag("terms_of_service_card").assertExists()
    }

    @Test
    fun smartDashboard_rendersLearningProgressAndAchievementsCleanly() {
        composeRule.setContent {
            HonoursSolutionTheme {
                com.example.ui.screens.profile.ProfileScreen(
                    profile = com.example.data.model.UserProfile(
                        userId = "u1",
                        displayName = "Xadi Learner",
                        email = "learner@example.com"
                    ),
                    departments = emptyList(),
                    bookmarksCount = 3,
                    savedAnswersCount = 4,
                    testResults = emptyList(),
                    isBackendAdmin = false,
                    onSavePreferences = { _, _, _, _, _ -> },
                    onOpenDownloads = {},
                    onOpenSettings = {},
                    onOpenAdminPanel = {},
                    onOpenAboutDeveloper = {},
                    onSignOut = {},
                    keyboardProgress = KeyboardLabProgress(bestWpm = 48, avgAccuracy = 95, totalSessions = 4),
                    completedSkillsCount = 12,
                    totalSkillsCount = 23,
                    conversationsCount = 5,
                    cloudSyncEnabled = true
                )
            }
        }
        composeRule.waitForIdle()
        val profileList = composeRule.onAllNodes(hasScrollAction()).onFirst()
        profileList.performScrollToNode(hasTestTag("profile_learning_progress_card"))
        composeRule.onNodeWithTag("profile_learning_progress_card").assertExists()
        composeRule.onNodeWithTag("profile_sync_learning_button").assertExists()
        profileList.performScrollToNode(hasTestTag("profile_achievements_card"))
        composeRule.onNodeWithTag("profile_achievements_card").assertExists()
    }
}


