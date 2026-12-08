package com.example

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import com.example.core.QrCodeMatrixEncoder
import com.example.core.UnitCategory
import com.example.core.UniversalUtilityEngine
import com.example.data.catalog.SuperBrainCategory
import com.example.data.catalog.UniversalSuperBrainCatalog
import com.example.data.model.AiQuotaState
import com.example.data.model.AiRemoteConfig
import com.example.data.model.UiState
import com.example.ui.screens.ai.SolucionAiBrainStudioScreen
import com.example.ui.screens.explore.ExploreScreen
import com.example.ui.screens.profile.PrivacyCenterScreen
import com.example.ui.theme.HonoursSolutionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class SolucionPhaseCDTests {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `universal utility engine evaluates scientific math and handles division by zero`() {
        val precedence = UniversalUtilityEngine.evaluateScientificMath("2 + 3 * 4^2").getOrThrow()
        assertEquals(50.0, precedence, 1e-6)

        val trigSqrt = UniversalUtilityEngine.evaluateScientificMath("sin(30) + sqrt(16)").getOrThrow()
        assertEquals(4.5, trigSqrt, 1e-6)

        val fact = UniversalUtilityEngine.evaluateScientificMath("fact(5)").getOrThrow()
        assertEquals(120.0, fact, 1e-6)

        val divZero = UniversalUtilityEngine.evaluateScientificMath("10 / (5 - 5)")
        assertTrue(divZero.isFailure)
    }

    @Test
    fun `universal utility engine converts length temp and digital data accurately`() {
        val km = UniversalUtilityEngine.convertUniversalUnit(UnitCategory.LENGTH, "Meter (m)", "Kilometer (km)", 1500.0)
        assertEquals(1.5, km, 1e-6)

        val fahr = UniversalUtilityEngine.convertUniversalUnit(UnitCategory.TEMPERATURE, "Celsius (°C)", "Fahrenheit (°F)", 100.0)
        assertEquals(212.0, fahr, 1e-6)

        val kelvin = UniversalUtilityEngine.convertUniversalUnit(UnitCategory.TEMPERATURE, "Celsius (°C)", "Kelvin (K)", 0.0)
        assertEquals(273.15, kelvin, 1e-6)

        val mb = UniversalUtilityEngine.convertUniversalUnit(UnitCategory.DIGITAL, "Gigabyte (GB)", "Megabyte (MB)", 2.0)
        assertEquals(2048.0, mb, 1e-6)
    }

    @Test
    fun `universal utility engine converts csv to json and ranks decision options`() {
        val csv = "name,score\nAlice,95\nBob,80"
        val json = UniversalUtilityEngine.csvToJson(csv).getOrThrow()
        assertTrue(json.contains("\"Alice\""))
        assertTrue(json.contains("95"))

        val roundTripCsv = UniversalUtilityEngine.jsonToCsv(json).getOrThrow()
        assertTrue(roundTripCsv.contains("name,score"))
        assertTrue(roundTripCsv.contains("Bob"))

        val ranking = UniversalUtilityEngine.calculateDecisionRanking(
            criteria = listOf("Impact" to 3.0, "Effort" to 1.0),
            options = listOf(
                "Option A" to listOf(6.0, 8.0),
                "Option B" to listOf(9.5, 6.0)
            )
        )
        assertEquals("Option B", ranking.first().first)
    }

    @Test
    fun `qr code matrix encoder generates deterministic scannable matrix and bitmap`() {
        val matrix = QrCodeMatrixEncoder.encode("https://solucion.app/verify")
        assertTrue(matrix.size >= 21)
        assertEquals(matrix.size, matrix[0].size)
        // Top-left 7x7 finder border modules must be dark
        for (i in 0 until 7) {
            assertTrue(matrix[0][i])
            assertTrue(matrix[6][i])
            assertTrue(matrix[i][0])
            assertTrue(matrix[i][6])
        }
        val bmp = QrCodeMatrixEncoder.renderBitmap("https://solucion.app/verify", sizePx = 320)
        assertTrue(bmp.width >= 200)
        assertEquals(bmp.width, bmp.height)
    }

    @Test
    fun `universal super brain catalog has 220 distinct features across 12 categories`() {
        assertEquals(12, SuperBrainCategory.entries.size)
        assertEquals(220, UniversalSuperBrainCatalog.allFeatures.size)
        assertEquals(220, UniversalSuperBrainCatalog.allFeatures.map { it.id }.distinct().size)
    }

    @Test
    fun `explore screen searches qr generator and invoice builder cleanly`() {
        composeRule.setContent {
            HonoursSolutionTheme {
                ExploreScreen(
                    favoriteIds = emptySet(),
                    recentIds = emptyList(),
                    onFeatureClick = {},
                    onToggleFavorite = {},
                    onOpenSuperHub = {},
                    onOpenFootballCenter = {},
                    onOpenJobCirculars = {},
                    onOpenNewsAndGk = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explore_cat_all").assertIsDisplayed()
        composeRule.onNodeWithTag("explore_search_input").performTextReplacement("QR Code")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explore_screen_list")
            .performScrollToNode(hasTestTag("explore_feature_qr_code_generator"))
        composeRule.onNodeWithTag("explore_feature_qr_code_generator").assertIsDisplayed()

        composeRule.onNodeWithTag("explore_search_input").performTextReplacement("Invoice")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explore_screen_list")
            .performScrollToNode(hasTestTag("explore_feature_invoice_generator"))
        composeRule.onNodeWithTag("explore_feature_invoice_generator").assertIsDisplayed()
    }

    @Test
    fun `solucion ai brain studio submits prompt and voice input control exists`() {
        var submittedPrompt = ""
        composeRule.setContent {
            HonoursSolutionTheme {
                SolucionAiBrainStudioScreen(
                    featureId = "universal_ai",
                    universalBrainState = UiState.Idle,
                    streamingText = "",
                    attachedImages = emptyList(),
                    aiQuotaState = AiQuotaState(),
                    remoteConfig = AiRemoteConfig(),
                    isOnline = true,
                    aiMemoryEnabled = true,
                    aiMemoryNotes = "Prefer concise steps",
                    isFavorite = false,
                    onToggleFavorite = {},
                    onToggleMemory = {},
                    onAttachImages = {},
                    onClearImages = {},
                    onRunPrompt = { prompt, _, _, _, _, _ -> submittedPrompt = prompt },
                    onClearOutput = {},
                    onOpenBuyLimit = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_studio_voice_button").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_studio_prompt_input").performTextInput("Summarize modern microservices")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_brain_studio_list")
            .performScrollToNode(hasTestTag("ai_studio_run_button"))
        composeRule.onNodeWithTag("ai_studio_run_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Summarize modern microservices", submittedPrompt)
    }

    @Test
    fun `privacy center toggles memory and requires DELETE confirmation for account deletion`() {
        var memoryEnabled = true
        var deleteCalled = false

        composeRule.setContent {
            HonoursSolutionTheme {
                PrivacyCenterScreen(
                    aiMemoryEnabled = memoryEnabled,
                    aiMemoryNotes = "Initial note",
                    userEmail = "xadi@example.com",
                    onToggleAiMemory = { memoryEnabled = it },
                    onSaveAiMemoryNotes = {},
                    onBuildBackupJson = { "{}" },
                    onClearLocalWorkspaces = {},
                    onDeleteAccount = { onSuccess, _ ->
                        deleteCalled = true
                        onSuccess()
                    },
                    onAccountDeletedSignOut = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("privacy_ai_memory_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_export_backup_button").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("privacy_delete_account_button"))
        composeRule.onNodeWithTag("privacy_delete_account_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Delete Permanently"))
        composeRule.onNodeWithText("Delete Permanently").assertIsNotEnabled()
        composeRule.onNodeWithTag("delete_account_confirm_input").performTextInput("DELETE")
        composeRule.waitForIdle()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Delete Permanently"))
        composeRule.onNodeWithText("Delete Permanently").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertTrue(deleteCalled)
    }

    @Test
    fun `admin dashboard analytics row computes engagement percentage and avg ai per user`() {
        val summary = com.example.data.model.AdminUserUsageSummary(
            totalUsers = 50,
            activeTodayCount = 20,
            activeLast7DaysCount = 40,
            newUsersLast7DaysCount = 5,
            totalAiQueriesUsed = 125L
        )
        composeRule.setContent {
            HonoursSolutionTheme {
                com.example.ui.screens.admin.AdminDashboardScreen(
                    departmentsCount = 22,
                    subjectsCount = 12,
                    pdfsCount = 90,
                    openReportsCount = 2,
                    remoteConfig = AiRemoteConfig(),
                    adminLogs = emptyList(),
                    onBack = {},
                    onLockPanel = {},
                    onSeedCatalog = {},
                    onSaveAiConfig = {},
                    onNavigatePdfUpload = {},
                    onNavigateContentEditor = {},
                    onNavigateAnnouncements = {},
                    onNavigateReports = {},
                    userUsageSummary = summary,
                    appVersionInfo = mapOf("updateEnabled" to true)
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("admin_analytics_kpis_row"))
        composeRule.onNodeWithTag("admin_analytics_kpis_row", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("80%", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("2.5", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("সক্রিয়", useUnmergedTree = true).assertExists()
    }
}
