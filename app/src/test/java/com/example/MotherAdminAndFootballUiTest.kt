package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.example.data.model.AdminMember
import com.example.data.model.AdminUserDirectoryEntry
import com.example.data.model.AdminUserUsageSummary
import com.example.data.model.AiRemoteConfig
import com.example.data.model.FootballLeague
import com.example.data.model.FootballMatch
import com.example.data.model.FootballPlayerDetail
import com.example.data.model.FootballStandingRow
import com.example.data.model.FootballTeamInfo
import com.example.data.model.MatchLineupPlayer
import com.example.data.model.MatchLineupTeam
import com.example.data.model.MatchScorerPreview
import com.example.data.model.MatchState
import com.example.data.model.PlayerAchievementItem
import com.example.data.model.PlayerStatBox
import com.example.data.catalog.NuHonoursBookCatalog
import com.example.data.model.Department
import com.example.data.model.FootballMatchSummary
import com.example.data.model.FootballTeamRoster
import com.example.data.model.SquadPlayerItem
import com.example.data.model.TeamScheduleItem
import com.example.data.model.UiState
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.football.FootballMatchCard
import com.example.ui.screens.football.FootballMatchDetailSheet
import com.example.ui.screens.football.FootballPitchFormationView
import com.example.ui.screens.football.FootballPlayerDetailSheet
import com.example.ui.screens.football.FootballStandingsTab
import com.example.ui.screens.football.FootballTeamSquadSheet
import com.example.ui.screens.library.DepartmentPdfScreen
import com.example.ui.screens.library.FullBookReaderScreen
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
class MotherAdminAndFootballUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun motherAdminCanAddToggleDeleteAdminsAndPromoteFromUserDirectory() {
        var addedEmail = ""
        var addedName = ""
        var addedActive = false
        var deletedEmail = ""
        val existingMember = AdminMember(
            email = "partner.admin@gmail.com",
            displayName = "Partner Admin",
            note = "Full Access Partner",
            active = true,
            addedByEmail = "xadiahmed7@gmail.com"
        )
        val directoryUser = AdminUserDirectoryEntry(
            userId = "usr_1",
            displayName = "Tariq Hasan",
            email = "tariq.nu@gmail.com",
            selectedDepartmentName = "রাষ্ট্রবিজ্ঞান",
            selectedYear = 3L
        )
        val summary = AdminUserUsageSummary(
            totalUsers = 1,
            activeTodayCount = 1,
            activeLast7DaysCount = 1,
            newUsersLast7DaysCount = 1,
            users = listOf(directoryUser)
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                AdminDashboardScreen(
                    departmentsCount = 22,
                    subjectsCount = 12,
                    pdfsCount = 96,
                    openReportsCount = 0,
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
                    isMotherAdmin = true,
                    currentAdminEmail = "xadiahmed7@gmail.com",
                    adminMembers = listOf(existingMember),
                    onSaveAdminMember = { email, name, _, active ->
                        addedEmail = email
                        addedName = name
                        addedActive = active
                    },
                    onDeleteAdminMember = { email -> deletedEmail = email }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("admin_team_management_card", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("mother_admin_badge_card", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("admin_member_card_partner.admin@gmail.com", useUnmergedTree = true).assertExists()

        // Add new full-access admin by Gmail
        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("admin_member_email_input"))
        composeRule.onNodeWithTag("admin_member_email_input")
            .performTextInput("new.coadmin@gmail.com")
        composeRule.onNodeWithTag("admin_member_name_input")
            .performTextInput("Sub Admin")
        composeRule.onNodeWithTag("admin_member_add_button")
            .performClick()
        composeRule.waitForIdle()

        assertEquals("new.coadmin@gmail.com", addedEmail)
        assertEquals("Sub Admin", addedName)
        assertTrue(addedActive)

        composeRule.onNodeWithTag("delete_admin_partner.admin@gmail.com")
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        assertEquals("partner.admin@gmail.com", deletedEmail)

        // Expand user directory and 1-tap promote Tariq Hasan
        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("admin_user_directory_toggle"))
        composeRule.onNodeWithTag("admin_user_directory_toggle")
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("promote_user_admin_tariq.nu@gmail.com"))
        composeRule.onNodeWithTag("promote_user_admin_tariq.nu@gmail.com")
            .performClick()
        composeRule.waitForIdle()
        assertEquals("tariq.nu@gmail.com", addedEmail)
        assertTrue(addedActive)
    }

    @Test
    fun appointedAdminSeesFullDashboardNoticeWithoutAdminManagementMutationControls() {
        composeRule.setContent {
            HonoursSolutionTheme {
                AdminDashboardScreen(
                    departmentsCount = 22,
                    subjectsCount = 12,
                    pdfsCount = 96,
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
                    userUsageSummary = AdminUserUsageSummary(totalUsers = 55),
                    isMotherAdmin = false,
                    currentAdminEmail = "co.admin@gmail.com",
                    adminMembers = emptyList()
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("appointed_admin_access_notice", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("admin_member_email_input").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_member_add_button").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("admin_seed_all_pdfs_button"))
        composeRule.onNodeWithTag("admin_seed_all_pdfs_button", useUnmergedTree = true).assertExists()
    }

    @Test
    fun adminCanToggleAppUpdateFeatureOnAndOff() {
        var latestToggle: Boolean? = null

        composeRule.setContent {
            HonoursSolutionTheme {
                AdminDashboardScreen(
                    departmentsCount = 22,
                    subjectsCount = 12,
                    pdfsCount = 96,
                    openReportsCount = 0,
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
                    appVersionInfo = mapOf("updateEnabled" to true, "versionCode" to 42, "versionName" to "1.0.42"),
                    onToggleAppUpdateEnabled = { enabled -> latestToggle = enabled },
                    isMotherAdmin = true
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("admin_update_enabled_switch"))
        composeRule.onNodeWithText("আপডেট পপ-আপ ফিচার: চালু (ON)", useUnmergedTree = true).assertExists()

        composeRule.onNodeWithTag("admin_update_enabled_switch").performClick()
        composeRule.waitForIdle()

        assertEquals(false, latestToggle)
        composeRule.onNodeWithText("আপডেট পপ-আপ ফিচার: বন্ধ (OFF)", useUnmergedTree = true).assertExists()
    }

    @Test
    fun redesignedFootballCardsAndPitchRenderCleanly() {
        val sampleMatch = FootballMatch(
            id = "m_7001",
            leagueSlug = "eng.1",
            leagueName = "Premier League",
            matchState = MatchState.LIVE,
            displayClock = "72'",
            statusDetail = "72'",
            broadcastLabel = "Star Sports Select",
            homeTeam = FootballTeamInfo(id = "364", name = "Liverpool", shortName = "LIV", score = "3"),
            awayTeam = FootballTeamInfo(id = "359", name = "Arsenal", shortName = "ARS", score = "1"),
            scorers = listOf(
                MatchScorerPreview(
                    playerName = "M. Salah",
                    playerId = "173896",
                    clock = "24'",
                    teamId = "364"
                )
            )
        )
        val lineup = MatchLineupTeam(
            teamId = "364",
            teamName = "Liverpool",
            formation = "4-3-3",
            starters = listOf(
                MatchLineupPlayer(athleteId = "1", name = "Alisson", jersey = "1", position = "GK", formationPlace = 1, isStarter = true, rating = "7.8"),
                MatchLineupPlayer(athleteId = "2", name = "Van Dijk", jersey = "4", position = "CB", formationPlace = 4, isStarter = true, isCaptain = true, rating = "8.1"),
                MatchLineupPlayer(athleteId = "3", name = "M. Salah", jersey = "11", position = "RW", formationPlace = 11, isStarter = true, goals = 2, rating = "9.1")
            ),
            substitutes = emptyList()
        )

        var favClicked = false
        var pitchPlayerClicked = ""

        composeRule.setContent {
            HonoursSolutionTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    FootballMatchCard(
                        match = sampleMatch,
                        isFavorite = true,
                        onToggleFavorite = { favClicked = true },
                        onClick = {}
                    )
                    FootballPitchFormationView(
                        lineupTeam = lineup,
                        onPlayerClick = { pitchPlayerClicked = it.name }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("football_match_card_m_7001", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("72'", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("Star Sports Select", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("football_fav_btn_m_7001").performClick()
        assertTrue(favClicked)

        composeRule.onNodeWithTag("pitch_player_3").performClick()
        assertEquals("M. Salah", pitchPlayerClicked)
    }

    @Test
    fun footballStandingsTabRendersCompactPointsTableCleanly() {
        val standingRows = listOf(
            FootballStandingRow(
                rank = 1,
                teamId = "364",
                teamName = "Liverpool",
                teamShortName = "LIV",
                teamLogoUrl = "",
                played = 14,
                won = 11,
                drawn = 2,
                lost = 1,
                goalsFor = 31,
                goalsAgainst = 12,
                goalDifference = 19,
                points = 35
            )
        )
        val leagues = listOf(
            FootballLeague(
                slug = "eng.1",
                name = "English Premier League",
                shortName = "EPL",
                regionLabel = "England",
                supportsStandings = true
            )
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                FootballStandingsTab(
                    leagues = leagues,
                    selectedLeagueSlug = "eng.1",
                    standingsTitle = "Premier League Table",
                    standingsState = UiState.Success(standingRows),
                    onSelectLeague = {},
                    onTeamClick = {},
                    onRetry = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("standings_league_chip_eng.1", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("LIV", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("35", useUnmergedTree = true).assertExists()
    }

    @Test
    fun footballPlayerDetailSheetShowsRatingAndAchievementsCleanly() {
        val playerDetail = FootballPlayerDetail(
            athleteId = "45843",
            leagueSlug = "fifa.world",
            fullName = "Lionel Messi",
            displayName = "Lionel Messi",
            teamName = "Argentina",
            position = "Forward",
            jersey = "10",
            age = "38 বছর",
            citizenship = "Argentina",
            rating = "9.2",
            bioItems = listOf(PlayerStatBox("উচ্চতা", "5'7\""), PlayerStatBox("বয়স", "38 বছর")),
            seasonStats = listOf(PlayerStatBox("ম্যাচ", "10"), PlayerStatBox("গোল", "9")),
            achievements = listOf(
                PlayerAchievementItem(
                    category = "আন্তর্জাতিক শিরোপা",
                    title = "FIFA World Cup • Argentina",
                    detail = "2022"
                )
            )
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                FootballPlayerDetailSheet(
                    state = UiState.Success(playerDetail),
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("player_detail_close", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("player_detail_rating_pill", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("9.2", substring = true, useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("player_achievements_header", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("FIFA World Cup • Argentina", useUnmergedTree = true).assertExists()
    }

    @Test
    fun footballMatchDetailAndTeamSquadSheetsShowMatchDateScheduleAndRatings() {
        val upcomingMatch = FootballMatch(
            id = "m_sched_1",
            leagueSlug = "esp.1",
            leagueName = "La Liga",
            matchState = MatchState.UPCOMING,
            localKickoffLabel = "14 Dec, 1:30 AM",
            localDateLabel = "14 Dec",
            venueName = "Camp Nou",
            homeTeam = FootballTeamInfo(id = "83", name = "Barcelona", shortName = "BAR"),
            awayTeam = FootballTeamInfo(id = "86", name = "Real Madrid", shortName = "RMA")
        )
        val summary = FootballMatchSummary(
            match = upcomingMatch,
            isPartialFallback = true
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                FootballMatchDetailSheet(
                    match = upcomingMatch,
                    detailState = UiState.Success(summary),
                    isFavorite = false,
                    onToggleFavorite = {},
                    onRefresh = {},
                    onTeamClick = { _, _, _, _ -> },
                    onPlayerFromLineupClick = { _, _, _, _ -> },
                    onPlayerFromTimelineClick = { _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("কবে খেলা / সময়", substring = true, useUnmergedTree = true).assertExists()
        composeRule.onAllNodesWithText("14 Dec, 1:30 AM", substring = true, useUnmergedTree = true)
            .onFirst()
            .assertExists()
        composeRule.onNodeWithText("Camp Nou", useUnmergedTree = true).assertExists()
    }

    @Test
    fun footballTeamSquadSheetRendersUpcomingScheduleRowAndSquadPlayers() {
        val roster = FootballTeamRoster(
            teamId = "83",
            teamName = "Barcelona",
            leagueSlug = "esp.1",
            leagueName = "La Liga",
            scheduleMatches = listOf(
                TeamScheduleItem(
                    matchId = "sc_next",
                    leagueName = "LAL",
                    shortName = "BAR vs RMA",
                    dateTimeLabel = "14 Dec, 1:30 AM",
                    statusDetail = "14 Dec",
                    isCompleted = false
                )
            ),
            players = listOf(
                SquadPlayerItem(
                    athleteId = "345001",
                    fullName = "Lamine Yamal",
                    displayName = "Lamine Yamal",
                    jersey = "19",
                    positionGroup = "ফরোয়ার্ড (FWD)",
                    positionAbbr = "RW",
                    rating = "8.7"
                )
            )
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                FootballTeamSquadSheet(
                    state = UiState.Success(roster),
                    onDismiss = {},
                    onPlayerClick = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("team_schedule_row", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("BAR vs RMA", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("14 Dec, 1:30 AM", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("Lamine Yamal", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("8.7", useUnmergedTree = true).assertExists()
    }

    @Test
    fun nuLibraryDepartmentGridShowsBookCodesAndChapterCountsCorrectly() {
        val mgmtBooks = NuHonoursBookCatalog.allHonoursBooks.filter {
            it.departmentId == "management" && it.yearNumber == 1L
        }
        val dept = Department(
            id = "management",
            nameBn = "ব্যবস্থাপনা",
            nameEn = "Department of Management"
        )
        val firstBook = mgmtBooks.first { it.courseCode == "212601" }
        val accBook = mgmtBooks.first { it.courseCode == "212605" }

        composeRule.setContent {
            HonoursSolutionTheme {
                DepartmentPdfScreen(
                    department = dept,
                    initialYear = 1,
                    pdfs = mgmtBooks,
                    downloadStates = emptyMap(),
                    isDownloadedCheck = { false },
                    offlineRefreshTick = 0,
                    onBackClick = {},
                    onOpenPdfReader = {},
                    onDownloadPdf = {},
                    onCancelDownload = {},
                    onOpenFullBook = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("download_all_year_pdfs_btn", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("nu_book_card_${firstBook.id}", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("বিষয় কোডঃ ২১২৬০১", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("nu_book_chapter_count_${firstBook.id}", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("মোট অধ্যায় সংখ্যা ৬", substring = true, useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("বিষয় কোডঃ ২১২৬০৫", useUnmergedTree = true).assertExists()
        composeRule.onAllNodesWithText("হিসাববিজ্ঞান নীতিমালা", useUnmergedTree = true)
            .onFirst()
            .assertExists()
        composeRule.onNodeWithTag("nu_book_chapter_count_${accBook.id}", useUnmergedTree = true).assertExists()
    }

    @Test
    fun fullBookReaderScreenShowsChapterIndexWithSubChaptersAndOpensReadingView() {
        val accBook = NuHonoursBookCatalog.allHonoursBooks.first {
            it.departmentId == "management" && it.courseCode == "212605"
        }

        composeRule.setContent {
            HonoursSolutionTheme {
                FullBookReaderScreen(
                    pdf = accBook,
                    isBookmarked = false,
                    getInitialChapter = { 0 },
                    onSaveChapterProgress = { _, _ -> },
                    onRecordRecentPdf = {},
                    onToggleBookmark = { _, _ -> },
                    onOpenPdfReader = {},
                    onAskAi = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nu_chapter_index_list", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("বিষয় কোডঃ ২১২৬০৫", substring = true, useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("nu_chapter_index_list")
            .performScrollToNode(hasTestTag("chapter_index_row_6"))
        composeRule.onNodeWithText("অধ্যায়-৭.১", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("chapter_index_row_6").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("মূল পাঠ ও বিস্তারিত আলোচনা", useUnmergedTree = true).assertExists()
    }
}

