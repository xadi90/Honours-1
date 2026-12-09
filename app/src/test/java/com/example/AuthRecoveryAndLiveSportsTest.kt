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
import com.example.data.model.ArenaBottomNavTab
import com.example.data.model.ArenaCategoryFilter
import com.example.data.model.ArenaStatusFilter
import com.example.data.model.LiveBroadcastChannel
import com.example.data.model.LiveSportsChannelsConfig
import com.example.data.model.MatchState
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
    fun liveSportsRepositoryParsesCricketF1M3uAndHighlightsAccurately() {
        val repo = LiveSportsRepository()
        val cricketJson = """
            {
              "events": [
                {
                  "id": "crk_901",
                  "date": "2026-12-09T09:00:00Z",
                  "competitions": [
                    {
                      "series": { "title": "Trans-Tasman Trophy" },
                      "format": { "abbreviation": "Test" },
                      "venue": { "fullName": "MCG", "address": { "city": "Melbourne" } },
                      "broadcasts": [{ "names": ["T Sports", "RabbitholeBD"] }],
                      "situation": { "lastPlayText": "Australia 185/3" },
                      "status": {
                        "summary": "Live - Day 2",
                        "type": { "state": "in", "detail": "Live" }
                      },
                      "competitors": [
                        {
                          "homeAway": "home",
                          "team": { "displayName": "Australia", "abbreviation": "AUS" },
                          "linescores": [{ "runs": "185", "wickets": "3", "overs": "54.2" }]
                        },
                        {
                          "homeAway": "away",
                          "team": { "displayName": "New Zealand", "abbreviation": "NZ" },
                          "linescores": [{ "runs": "290", "wickets": "10", "overs": "88.0" }]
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
        assertEquals("Trans-Tasman Trophy", match.seriesName)
        assertEquals(MatchState.LIVE, match.matchState)
        assertEquals("185/3 (54.2)", match.homeScore)
        assertEquals("290/10 (88.0)", match.awayScore)

        val m3uPlaylist = """
            #EXTM3U
            #EXTINF:-1 tvg-logo="https://img.example.com/fifa.png" group-title="Football",FIFA+ Live
            #EXTVLCOPT:http-user-agent=SolucionSportsAgent/1.0
            #EXTVLCOPT:http-referrer=https://plus.fifa.com/
            https://live.example.com/fifa/index.m3u8
            #EXTINF:-1 group-title="Sports",Insecure HTTP Stream
            http://insecure.example.com/stream.m3u8
        """.trimIndent()
        val parsedTv = repo.parseM3uSportsChannels(m3uPlaylist)
        assertEquals(1, parsedTv.size)
        assertEquals("FIFA+ Live", parsedTv.first().title)
        assertEquals("https://live.example.com/fifa/index.m3u8", parsedTv.first().hlsStreamUrl)
        assertEquals("SolucionSportsAgent/1.0", parsedTv.first().userAgent)
        assertEquals("https://plus.fifa.com/", parsedTv.first().referrer)

        val highlightsJson = """
            {
              "articles": [
                {
                  "id": "hl_1",
                  "headline": "Bangladesh thrilling last-ball win highlights",
                  "description": "Full match recap",
                  "published": "2026-12-09T08:00:00Z",
                  "images": [{ "url": "https://img.example.com/thumb.jpg" }],
                  "video": [
                    {
                      "duration": 135,
                      "links": {
                        "source": {
                          "HLS": { "href": "https://cdn.example.com/hl.m3u8" }
                        }
                      }
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val highlights = repo.parseHighlightsNewsJson(highlightsJson, "Cricket")
        assertEquals(1, highlights.size)
        assertEquals("https://cdn.example.com/hl.m3u8", highlights.first().videoStreamUrl)
        assertEquals("2:15", highlights.first().durationLabel)

        val f1Json = """
            {
              "leagues": [{ "name": "Formula 1" }],
              "events": [
                {
                  "id": "f1_1",
                  "shortName": "Abu Dhabi GP",
                  "date": "2026-12-09T14:00:00Z",
                  "competitions": [
                    {
                      "circuit": { "fullName": "Yas Marina Circuit" },
                      "status": { "type": { "state": "in", "shortDetail": "Lap 42/58" } },
                      "competitors": [
                        { "athlete": { "displayName": "Max Verstappen" } },
                        { "athlete": { "displayName": "Lando Norris" } }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val f1List = repo.parseGenericEspnSportScoreboard(f1Json, sportCode = "racing", defaultSeries = "F1")
        assertEquals(1, f1List.size)
        assertEquals("Max Verstappen", f1List.first().homeName)
        assertEquals(MatchState.LIVE, f1List.first().matchState)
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
    fun footballCenterRendersSportzfyArenaAndNavigatesTvModeCategoriesHighlights() {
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

        // Sportzfy Arena Home: circular category rings + Recent/Live/Upcoming pills
        composeRule.onNodeWithTag("sports_circle_${ArenaCategoryFilter.ALL.name}").assertIsDisplayed()
        composeRule.onNodeWithTag("sports_circle_${ArenaCategoryFilter.CRICKET.name}").performClick()
        composeRule.onNodeWithTag("arena_status_${ArenaStatusFilter.LIVE.name}").performClick()

        // Switch to TV Mode bottom tab
        composeRule.onNodeWithTag("sports_nav_${ArenaBottomNavTab.TV_MODE.name}").performClick()
        composeRule.onNodeWithTag("live_channels_list").assertIsDisplayed()
        composeRule.onNodeWithTag("custom_hls_url_input").assertIsDisplayed()
        composeRule.onNodeWithTag("custom_hls_play_btn").assertIsDisplayed()
        composeRule.onNodeWithText("T Sports Live (Bangladesh)", substring = true).assertIsDisplayed()

        // Switch to Categories bottom tab -> preserves Football Center subtabs
        composeRule.onNodeWithTag("sports_nav_${ArenaBottomNavTab.CATEGORIES.name}").performClick()
        composeRule.onNodeWithTag("football_tab_0").assertIsDisplayed()

        // Switch to Highlights bottom tab
        composeRule.onNodeWithTag("sports_nav_${ArenaBottomNavTab.HIGHLIGHTS.name}").performClick()
        composeRule.onNodeWithTag("arena_highlights_list").assertIsDisplayed()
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
