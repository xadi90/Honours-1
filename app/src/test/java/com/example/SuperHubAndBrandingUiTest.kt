package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.core.PreferencesManager
import com.example.data.model.AppBrandingConfig
import com.example.data.model.DeveloperProfileConfig
import com.example.data.repository.SuperAppRepository
import com.example.ui.screens.home.HomeDashboardScreen
import com.example.ui.screens.profile.AboutDeveloperScreen
import com.example.ui.screens.superhub.HundredFeaturesHubScreen
import com.example.ui.theme.HonoursSolutionTheme
import com.example.ui.viewmodel.SuperAppViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class SuperHubAndBrandingUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutDeveloperScreen_displaysCustomAppNameAndTagline() {
        composeRule.setContent {
            HonoursSolutionTheme {
                AboutDeveloperScreen(
                    onBack = {},
                    developerProfile = DeveloperProfileConfig(),
                    appBranding = AppBrandingConfig(
                        appName = "Solución",
                        appTagline = "Learn • Solve • Excel"
                    )
                )
            }
        }

        composeRule.onNodeWithTag("about_app_logo").assertIsDisplayed()
        composeRule.onNodeWithTag("about_app_name")
            .assertIsDisplayed()
            .assertTextEquals("Solución")
        composeRule.onNodeWithText("Learn • Solve • Excel").assertIsDisplayed()
    }

    @Test
    fun hundredFeaturesHubScreen_searchesCategoriesAndOpensWorkspace() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val vm = SuperAppViewModel(SuperAppRepository(), PreferencesManager(context))

        composeRule.setContent {
            HonoursSolutionTheme {
                HundredFeaturesHubScreen(
                    viewModel = vm,
                    onOpenDailyToolsTab = {},
                    onOpenJobCircularsHub = {},
                    onBackClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("super_hub_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("super_hub_category_row")
            .performScrollToNode(hasTestTag("super_hub_cat_land_units"))
        composeRule.onNodeWithTag("super_hub_cat_land_units").performClick()
        composeRule.onNodeWithTag("super_hub_list")
            .performScrollToNode(hasTestTag("super_hub_tool_land_irregular"))
        composeRule.onNodeWithTag("super_hub_tool_land_irregular").assertIsDisplayed()

        // Search specifically for bKash / Nagad cash-out fee after switching back to All
        composeRule.onNodeWithTag("super_hub_category_row")
            .performScrollToNode(hasTestTag("super_hub_cat_all"))
        composeRule.onNodeWithTag("super_hub_cat_all").performClick()
        composeRule.onNodeWithTag("super_hub_list")
            .performScrollToNode(hasTestTag("super_hub_search_input"))
        composeRule.onNodeWithTag("super_hub_search_input").performTextReplacement("বিকাশ")
        composeRule.onNodeWithTag("super_hub_list")
            .performScrollToNode(hasTestTag("super_hub_tool_mfs_cashout_fee"))
        composeRule.onNodeWithTag("super_hub_tool_mfs_cashout_fee").assertIsDisplayed().performClick()

        // Workspace view renders for mfs_cashout_fee
        composeRule.onNodeWithText("bKash প্রিয় (১.৪৯%)").assertIsDisplayed()
        composeRule.onNodeWithText("চার্জ: ৳ 92.50", substring = true).assertIsDisplayed()
    }

    @Test
    fun homeDashboard_displays100SuperHubCardAndQuickChipsRouteProperly() {
        var clickedCategory = ""
        var clickedTool = ""

        composeRule.setContent {
            HonoursSolutionTheme {
                HomeDashboardScreen(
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
                    onSuperHubClick = { cat, id ->
                        clickedCategory = cat
                        clickedTool = id
                    },
                    appBranding = AppBrandingConfig(appName = "Solución")
                )
            }
        }

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("home_100_super_hub_card"))
        composeRule.onNodeWithTag("home_100_super_hub_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_hub_chip_land_units").assertIsDisplayed().performClick()
        assertEquals("land_units", clickedCategory)
        assertEquals("", clickedTool)
    }
}
