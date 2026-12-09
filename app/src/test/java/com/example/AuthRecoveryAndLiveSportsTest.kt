package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.PreferencesManager
import com.example.core.isExplicitUserCancellation
import com.example.core.isReauthOrPlayServicesCredentialError
import com.example.data.model.AiRemoteConfig
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveSportsChannelsConfig
import com.example.data.model.MatchState
import com.example.data.model.SportsHubDiscipline
import com.example.data.repository.FootballRepository
import com.example.data.repository.LiveSportsRepository
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.football.FootballCenterScreen
import com.example.ui.theme.HonoursSolutionTheme
import com.example.ui.viewmodel.FootballViewModel
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class AuthRecoveryAndLiveSportsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun authHelperDistinguishesReauthFailure16FromUserCancel() {
        assertFalse(isExplicitUserCancellation("[16] Account reauth failed."))
        assertFalse(isExplicitUserCancellation("Developer console not configured [28444]"))
        assertTrue(isExplicitUserCancellation("activity is cancelled by the user."))
        assertTrue(isExplicitUserCancellation("User canceled the sign-in flow"))

        assertTrue(
            isReauthOrPlayServicesCredentialError(
                IllegalStateException("[16] Account reauth failed.")
            )
        )
        assertFalse(
            isReauthOrPlayServicesCredentialError(
                IllegalStateException("User clicked back")
            )
        )
    }

    @Test
    fun liveSportsRepositoryParsesCricketAndBasketballJsonAccurately() {
        val repo = LiveSportsRepository()
        val cricketJson = """
            {
              "events": [
                {
                  "id": "crk_901",
                  "date": "2026-12-09T09:00:00Z",
                  "competitions": [
                    {
                      "series": { "title": "Bangladesh vs India T20I Series" },
                      "format": { "abbreviation": "T20I" },
                      "venue": { "fullName": "Sher-e-Bangla National Stadium", "address": { "city": "Dhaka" } },
                      "broadcasts": [{ "names": ["T Sports", "RabbitholeBD"] }],
                      "situation": { "lastPlayText": "Bangladesh need 24 runs from 18 balls" },
                      "status": {
                        "summary": "Live - 17.0 overs",
                        "type": { "state": "in", "detail": "Live" }
                      },
                      "competitors": [
                        {
                          "homeAway": "home",
                          "team": { "displayName": "Bangladesh", "abbreviation": "BAN" },
                          "linescores": [{ "runs": "148", "wickets": "4", "overs": "17.0" }]
                        },
                        {
                          "homeAway": "away",
                          "team": { "displayName": "India", "abbreviation": "IND" },
                          "linescores": [{ "runs": "171", "wickets": "6", "overs": "20.0" }]
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val cricketList = repo.parseCricketScoreboardJson(cricketJson)
        assertEquals(1, cricketList.size)
        val match = cricketList.first()
        assertEquals("Bangladesh vs India T20I Series", match.seriesName)
        assertEquals("T20I", match.formatLabel)
        assertEquals(MatchState.LIVE, match.matchState)
        assertEquals("148/4 (17.0)", match.homeScore)
        assertEquals("171/6 (20.0)", match.awayScore)
        assertEquals("Bangladesh need 24 runs from 18 balls", match.situationNote)
        assertTrue(match.broadcastLabel.contains("T Sports"))

        val nbaJson = """
            {
              "leagues": [{ "name": "NBA" }],
              "events": [
                {
                  "id": "nba_77",
                  "date": "2026-12-09T23:00:00Z",
                  "competitions": [
                    {
                      "venue": { "fullName": "TD Garden" },
                      "status": { "type": { "state": "in", "shortDetail": "Q3 04:12" } },
                      "competitors": [
                        { "homeAway": "home", "team": { "displayName": "Boston Celtics", "abbreviation": "BOS" }, "score": "88" },
                        { "homeAway": "away", "team": { "displayName": "LA Lakers", "abbreviation": "LAL" }, "score": "84" }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val nbaList = repo.parseGenericEspnSportScoreboard(nbaJson, sportCode = "basketball", defaultSeries = "NBA")
        assertEquals(1, nbaList.size)
        assertEquals("Boston Celtics", nbaList.first().homeName)
        assertEquals("88", nbaList.first().homeScore)
        assertEquals(MatchState.LIVE, nbaList.first().matchState)
    }

    @Test
    fun authScreenDisplaysPrimaryGoogleButtonCleanly() {
        composeRule.setContent {
            HonoursSolutionTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
    }

    @Test
    fun footballCenterSwitchesDisciplinesToLiveTvAndCustomHlsInput() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val emptyJsonClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{\"events\":[]}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val viewModel = FootballViewModel(
            repository = FootballRepository(httpClient = emptyJsonClient),
            prefs = PreferencesManager(context),
            liveSportsRepo = LiveSportsRepository(httpClient = emptyJsonClient),
            firestoreRepo = null
        )

        composeRule.setContent {
            HonoursSolutionTheme {
                FootballCenterScreen(viewModel = viewModel, onBackClick = {})
            }
        }

        // Default Football discipline preserves tabs
        composeRule.onNodeWithTag("football_tab_0").assertIsDisplayed()
        composeRule.onNodeWithTag("sports_discipline_${SportsHubDiscipline.CRICKET.name}").performClick()
        composeRule.onNodeWithTag("sports_discipline_${SportsHubDiscipline.LIVE_TV.name}").performClick()

        composeRule.onNodeWithTag("live_channels_list").assertIsDisplayed()
        composeRule.onNodeWithTag("custom_hls_url_input").assertIsDisplayed()
        composeRule.onNodeWithTag("custom_hls_play_btn").assertIsDisplayed()
        composeRule.onNodeWithText("T Sports Live (Bangladesh)", substring = true).assertIsDisplayed()
    }

    @Test
    fun adminDashboardCanPublishLiveSportsChannelConfig() {
        var savedConfig: LiveSportsChannelsConfig? = null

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
                    liveChannelsConfig = LiveSportsChannelsConfig(
                        channels = listOf(
                            LiveBroadcastChannel(
                                id = "existing_1",
                                title = "T Sports BD",
                                officialPortalUrl = "https://www.tsports.com"
                            )
                        )
                    ),
                    onSaveLiveChannelsConfig = { savedConfig = it }
                )
            }
        }

        composeRule.onNodeWithTag("admin_dashboard_list")
            .performScrollToNode(hasTestTag("admin_live_channels_card"))
        composeRule.onNodeWithTag("admin_live_channel_title_input").performTextInput("World Cup Live Stream")
        composeRule.onNodeWithTag("admin_live_channel_hls_input").performTextInput("https://cdn.example.com/live/match.m3u8")
        composeRule.onNodeWithTag("admin_live_channel_save_btn").performClick()

        val saved = savedConfig
        assertTrue(saved != null)
        assertTrue(saved!!.channels.any { it.title == "World Cup Live Stream" && it.hlsStreamUrl == "https://cdn.example.com/live/match.m3u8" })
    }
}
