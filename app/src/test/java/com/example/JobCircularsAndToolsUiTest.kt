package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.model.AttendanceCourse
import com.example.ui.screens.career.JobAgeAndGuideTabContent
import com.example.ui.screens.career.SmartCvBuilderTabContent
import com.example.ui.screens.home.HomeDashboardScreen
import com.example.ui.screens.tools.ClassAttendanceTabContent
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
class JobCircularsAndToolsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeDashboard_displaysCareerNewsAndDailyToolCardsAndTriggersCallbacks() {
        var jobsClicked = false
        var newsClicked = false
        var dailyTabClicked = -1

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
                    onJobCircularsClick = { jobsClicked = true },
                    onNewsAndGkClick = { newsClicked = true },
                    onDailyToolsClick = { dailyTabClicked = it }
                )
            }
        }

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_job_circulars_card"))
        composeRule.onNodeWithTag("home_job_circulars_card").assertIsDisplayed().performClick()
        assertTrue(jobsClicked)

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(hasTestTag("home_news_gk_card"))
        composeRule.onNodeWithTag("home_news_gk_card").assertIsDisplayed().performClick()
        assertTrue(newsClicked)

        composeRule.onNodeWithTag("home_daily_tools_card").assertIsDisplayed().performClick()
        assertEquals(0, dailyTabClicked)
    }

    @Test
    fun jobAgeCalculator_rendersLiveEligibilityOnDateChange() {
        composeRule.setContent {
            HonoursSolutionTheme {
                JobAgeAndGuideTabContent(onAskAiPrep = {})
            }
        }

        composeRule.onNodeWithTag("job_age_birth_input").performTextReplacement("1999-01-10")
        composeRule.onNodeWithTag("job_age_cutoff_input").performTextReplacement("2026-12-05")
        composeRule.onNodeWithTag("job_age_result_card").assertIsDisplayed()
        composeRule.onNodeWithText("মোট বয়স: 27 বছর 10 মাস 25 দিন", substring = true).assertIsDisplayed()
    }

    @Test
    fun attendanceTracker_displaysPercentageAndTriggersActions() {
        var addedName = ""
        var recordedPresent = false
        val sampleCourse = AttendanceCourse("att_1", "PS-201 Comparative Politics", attended = 3, totalClasses = 4)

        composeRule.setContent {
            HonoursSolutionTheme {
                ClassAttendanceTabContent(
                    courses = listOf(sampleCourse),
                    onAddCourse = { addedName = it },
                    onRecordAttendance = { _, present -> recordedPresent = present },
                    onDeleteCourse = {}
                )
            }
        }

        composeRule.onNodeWithTag("attendance_card_att_1").assertIsDisplayed()
        composeRule.onNodeWithText("75.0%", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("+ উপস্থিত").performClick()
        assertTrue(recordedPresent)

        composeRule.onNodeWithTag("attendance_course_input").performTextReplacement("Public Admin")
        composeRule.onNodeWithTag("add_attendance_course_btn").performClick()
        assertEquals("Public Admin", addedName)
    }

    @Test
    fun smartCvBuilder_rendersLiveFormattedPreview() {
        composeRule.setContent {
            HonoursSolutionTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SmartCvBuilderTabContent(
                        initialName = "Tamim Iqbal",
                        initialDepartment = "Political Science"
                    )
                }
            }
        }

        composeRule.onNodeWithText("নাম / Name: Tamim Iqbal", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("copy_cv_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("share_cv_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun homeDashboard_rendersCustomBrandingAndNewDailyToolTiles() {
        var clickedTab = -1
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
                    onDailyToolsClick = { clickedTab = it },
                    appBranding = com.example.data.model.AppBrandingConfig(
                        appName = "My Custom NU Library",
                        appTagline = "Custom Tagline"
                    )
                )
            }
        }

        composeRule.onNodeWithTag("home_app_name").assertIsDisplayed()
        composeRule.onNodeWithText("My Custom NU Library").assertIsDisplayed()

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(androidx.compose.ui.test.hasText("আয়-ব্যয় ও মেস হিসাব"))
        composeRule.onNodeWithText("আয়-ব্যয় ও মেস হিসাব").assertIsDisplayed().performClick()
        assertEquals(4, clickedTab)

        composeRule.onNode(androidx.compose.ui.test.hasScrollAction())
            .performScrollToNode(androidx.compose.ui.test.hasText("BCS ভোকাবুলারি"))
        composeRule.onNodeWithText("BCS ভোকাবুলারি").assertIsDisplayed().performClick()
        assertEquals(5, clickedTab)
    }
}

