package com.example

import com.example.data.model.FootballMatch
import com.example.data.model.MatchState
import com.example.data.repository.FootballRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FootballRepositoryUnitTest {

    private val repo = FootballRepository()

    @Test
    fun parseScoreboardJson_parsesLiveAndFinishedMatchesWithScorers() {
        val sampleJson = """
            {
              "leagues": [
                {
                  "name": "English Premier League",
                  "logos": [{"href": "https://a.espncdn.com/i/leaguelogos/soccer/500/23.png"}]
                }
              ],
              "events": [
                {
                  "id": "704512",
                  "date": "2026-11-30T15:00Z",
                  "competitions": [
                    {
                      "venue": {
                        "fullName": "Anfield",
                        "address": {"city": "Liverpool"}
                      },
                      "broadcasts": [{"names": ["Star Sports"]}],
                      "status": {
                        "displayClock": "67'",
                        "type": {
                          "state": "in",
                          "shortDetail": "67'"
                        }
                      },
                      "competitors": [
                        {
                          "homeAway": "home",
                          "score": "2",
                          "winner": false,
                          "form": "WWWDW",
                          "team": {
                            "id": "364",
                            "displayName": "Liverpool",
                            "shortDisplayName": "Liverpool",
                            "logo": "https://a.espncdn.com/i/teamlogos/soccer/500/364.png"
                          }
                        },
                        {
                          "homeAway": "away",
                          "score": "1",
                          "winner": false,
                          "form": "WLDDW",
                          "team": {
                            "id": "359",
                            "displayName": "Arsenal",
                            "shortDisplayName": "Arsenal",
                            "logo": "https://a.espncdn.com/i/teamlogos/soccer/500/359.png"
                          }
                        }
                      ],
                      "details": [
                        {
                          "scoringPlay": true,
                          "clock": {"displayValue": "24'"},
                          "team": {"id": "364"},
                          "athletesInvolved": [{"shortName": "M. Salah"}]
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val matches = repo.parseScoreboardJson(sampleJson, "eng.1")
        assertEquals(1, matches.size)
        val match = matches.first()
        assertEquals("704512", match.id)
        assertEquals("English Premier League", match.leagueName)
        assertEquals(MatchState.LIVE, match.matchState)
        assertEquals("67'", match.displayClock)
        assertEquals("Liverpool", match.homeTeam.name)
        assertEquals("2", match.homeTeam.score)
        assertEquals("Arsenal", match.awayTeam.name)
        assertEquals("1", match.awayTeam.score)
        assertEquals("Anfield", match.venueName)
        assertEquals("Star Sports", match.broadcastLabel)
        assertEquals(1, match.scorers.size)
        assertEquals("M. Salah", match.scorers.first().playerName)
    }

    @Test
    fun parseScoreboardJson_stripsUnsafeNonHttpsTeamLogos() {
        val sampleJson = """
            {
              "events": [
                {
                  "id": "999",
                  "date": "2026-11-30T19:00Z",
                  "competitions": [
                    {
                      "status": {"type": {"state": "pre", "shortDetail": "7:00 PM"}},
                      "competitors": [
                        {
                          "homeAway": "home",
                          "score": "0",
                          "team": {"id": "1", "displayName": "Club A", "logo": "http://insecure.example.com/a.png"}
                        },
                        {
                          "homeAway": "away",
                          "score": "0",
                          "team": {"id": "2", "displayName": "Club B", "logo": "https://127.0.0.1/b.png"}
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val matches = repo.parseScoreboardJson(sampleJson, "esp.1")
        assertEquals(1, matches.size)
        assertEquals("", matches.first().homeTeam.logoUrl)
        assertEquals("", matches.first().awayTeam.logoUrl)
    }

    @Test
    fun parseMatchSummaryJson_extractsStatsTimelineAndLineups() {
        val summaryJson = """
            {
              "boxscore": {
                "teams": [
                  {
                    "team": {"id": "10", "displayName": "Barcelona"},
                    "statistics": [
                      {"name": "possessionPct", "displayValue": "62%"},
                      {"name": "totalShots", "displayValue": "15"}
                    ]
                  },
                  {
                    "team": {"id": "20", "displayName": "Real Madrid"},
                    "statistics": [
                      {"name": "possessionPct", "displayValue": "38%"},
                      {"name": "totalShots", "displayValue": "9"}
                    ]
                  }
                ]
              },
              "keyEvents": [
                {
                  "id": "ev_1",
                  "scoringPlay": true,
                  "clock": {"displayValue": "41'"},
                  "type": {"text": "Goal"},
                  "team": {"id": "10", "displayName": "Barcelona"},
                  "participants": [
                    {"athlete": {"displayName": "Lamine Yamal"}},
                    {"athlete": {"displayName": "Pedri"}}
                  ]
                }
              ],
              "rosters": [
                {
                  "team": {"id": "10", "displayName": "Barcelona"},
                  "formation": "4-3-3",
                  "roster": [
                    {
                      "jersey": "19",
                      "starter": true,
                      "captain": false,
                      "position": {"abbreviation": "RW"},
                      "athlete": {"displayName": "Lamine Yamal"}
                    },
                    {
                      "jersey": "11",
                      "starter": false,
                      "subbedIn": true,
                      "position": {"abbreviation": "FW"},
                      "athlete": {"displayName": "Raphinha"}
                    }
                  ]
                }
              ],
              "gameInfo": {
                "attendance": 81500,
                "officials": [{"displayName": "Mateu Lahoz"}]
              }
            }
        """.trimIndent()

        val fallback = FootballMatch(id = "5001", leagueSlug = "esp.1", leagueName = "La Liga")
        val summary = repo.parseMatchSummaryJson(summaryJson, "esp.1", fallback)
        assertEquals(2, summary.stats.size)
        assertEquals("62%", summary.stats.first().homeValue)
        assertEquals(1, summary.timeline.size)
        assertEquals("goal", summary.timeline.first().eventType)
        assertTrue(summary.timeline.first().primaryText.contains("Lamine Yamal"))
        assertEquals("অ্যাসিস্ট: Pedri", summary.timeline.first().secondaryText)
        assertEquals(1, summary.lineups.size)
        assertEquals("4-3-3", summary.lineups.first().formation)
        assertEquals(1, summary.lineups.first().starters.size)
        assertEquals(1, summary.lineups.first().substitutes.size)
        assertEquals("81,500", summary.attendance)
        assertEquals("Mateu Lahoz", summary.refereeName)
    }

    @Test
    fun parseStandingsAndNewsJson_parsesRowsAndSanitizesLinks() {
        val standingsJson = """
            {
              "name": "UEFA Champions League",
              "children": [
                {
                  "standings": {
                    "entries": [
                      {
                        "team": {
                          "id": "100",
                          "displayName": "Liverpool",
                          "shortDisplayName": "Liverpool",
                          "logos": [{"href": "https://a.espncdn.com/i/teamlogos/soccer/500/364.png"}]
                        },
                        "stats": [
                          {"name": "rank", "value": 1},
                          {"name": "gamesPlayed", "value": 5},
                          {"name": "wins", "value": 5},
                          {"name": "ties", "value": 0},
                          {"name": "losses", "value": 0},
                          {"name": "pointDifferential", "value": 11},
                          {"name": "points", "value": 15}
                        ]
                      }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val (title, rows) = repo.parseStandingsJson(standingsJson, "uefa.champions")
        assertEquals("UEFA Champions League", title)
        assertEquals(1, rows.size)
        assertEquals(15, rows.first().points)
        assertEquals(11, rows.first().goalDifference)

        val newsJson = """
            {
              "articles": [
                {
                  "dataSourceIdentifier": "art1",
                  "headline": "Champions League Matchday Recap",
                  "description": "Top European clubs delivered thrilling wins.",
                  "published": "2026-11-30T10:00:00Z",
                  "byline": "ESPN",
                  "images": [{"url": "https://a.espncdn.com/photo/hero.jpg"}],
                  "links": {"web": {"href": "http://insecure.example.com/article"}}
                }
              ]
            }
        """.trimIndent()

        val articles = repo.parseNewsJson(newsJson)
        assertEquals(1, articles.size)
        assertEquals("https://a.espncdn.com/photo/hero.jpg", articles.first().imageUrl)
        assertEquals("", articles.first().articleUrl) // http:// blocked by AppSecurityGuard
    }
}
