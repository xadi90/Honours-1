package com.example

import com.example.data.model.CompetitionGroup
import com.example.data.model.FootballMatch
import com.example.data.model.MatchState
import com.example.data.model.PlayerStatBox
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
    fun curatedLeagues_includesNationalTeamCompetitions() {
        val nationalLeagues = FootballRepository.curatedLeagues.filter {
            it.group == CompetitionGroup.NATIONAL
        }
        assertTrue(nationalLeagues.any { it.slug == "fifa.world" })
        assertTrue(nationalLeagues.any { it.slug == "fifa.friendly" })
        assertTrue(nationalLeagues.any { it.slug == "uefa.nations" })
        assertTrue(nationalLeagues.any { it.slug == "conmebol.america" })
        assertTrue(nationalLeagues.any { it.slug == "afc.cup" })
        assertTrue(FootballRepository.nationalDirectorySlugs.contains("fifa.world"))
    }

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
                          "athletesInvolved": [{"id": "173896", "shortName": "M. Salah"}]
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
        assertEquals("173896", match.scorers.first().playerId)
        assertEquals(
            "https://a.espncdn.com/i/headshots/soccer/players/full/173896.png",
            match.scorers.first().playerPhotoUrl
        )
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
    fun parseMatchSummaryJson_extractsStatsTimelineLineupsAndPlayerPhotos() {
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
                    {
                      "athlete": {
                        "id": "345001",
                        "displayName": "Lamine Yamal",
                        "headshot": {"href": "https://a.espncdn.com/i/headshots/soccer/players/full/345001.png"}
                      }
                    },
                    {"athlete": {"id": "290001", "displayName": "Pedri"}}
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
                      "captain": true,
                      "formationPlace": 11,
                      "position": {"abbreviation": "RW", "displayName": "Right Winger"},
                      "athlete": {
                        "id": "345001",
                        "displayName": "Lamine Yamal",
                        "citizenship": "Spain",
                        "flag": {"href": "https://a.espncdn.com/i/teamlogos/countries/500/esp.png"},
                        "headshot": {"href": "https://a.espncdn.com/i/headshots/soccer/players/full/345001.png"}
                      },
                      "stats": [
                        {"name": "totalGoals", "displayValue": "1"},
                        {"name": "goalAssists", "displayValue": "1"},
                        {"name": "yellowCards", "displayValue": "0"},
                        {"name": "saves", "displayValue": "0"},
                        {"name": "rating", "displayValue": "8.7"}
                      ]
                    },
                    {
                      "jersey": "11",
                      "starter": false,
                      "subbedIn": true,
                      "position": {"abbreviation": "FW"},
                      "athlete": {"id": "255123", "displayName": "Raphinha"}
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
        assertEquals("345001", summary.timeline.first().primaryPlayerId)
        assertEquals(
            "https://a.espncdn.com/i/headshots/soccer/players/full/345001.png",
            summary.timeline.first().primaryPlayerPhotoUrl
        )
        assertEquals(1, summary.lineups.size)
        assertEquals("4-3-3", summary.lineups.first().formation)
        assertEquals(1, summary.lineups.first().starters.size)
        assertEquals(1, summary.lineups.first().substitutes.size)

        val starter = summary.lineups.first().starters.first()
        assertEquals("345001", starter.athleteId)
        assertEquals("Spain", starter.nationality)
        assertEquals(11, starter.formationPlace)
        assertTrue(starter.isCaptain)
        assertEquals(1, starter.goals)
        assertEquals(1, starter.assists)
        assertEquals("8.7", starter.rating)

        val sub = summary.lineups.first().substitutes.first()
        assertEquals(
            "https://a.espncdn.com/i/headshots/soccer/players/full/255123.png",
            sub.headshotUrl
        )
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

    @Test
    fun parseTeamsDirectoryJson_parsesNationalTeamsAndStripsUnsafeLogos() {
        val teamsJson = """
            {
              "sports": [
                {
                  "leagues": [
                    {
                      "name": "FIFA World Cup",
                      "teams": [
                        {
                          "team": {
                            "id": "202",
                            "displayName": "Argentina",
                            "shortDisplayName": "ARG",
                            "abbreviation": "ARG",
                            "logos": [{"href": "https://a.espncdn.com/i/teamlogos/countries/500/arg.png"}]
                          }
                        },
                        {
                          "team": {
                            "id": "205",
                            "displayName": "Brazil",
                            "shortDisplayName": "BRA",
                            "abbreviation": "BRA",
                            "logos": [{"href": "http://insecure.example.com/bra.png"}]
                          }
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val teams = repo.parseTeamsDirectoryJson(teamsJson, "fifa.world", isNational = true)
        assertEquals(2, teams.size)
        assertEquals("Argentina", teams[0].name)
        assertTrue(teams[0].isNationalTeam)
        assertEquals("https://a.espncdn.com/i/teamlogos/countries/500/arg.png", teams[0].logoUrl)
        assertEquals("Brazil", teams[1].name)
        assertEquals("", teams[1].logoUrl)
    }

    @Test
    fun parseTeamRosterJson_parsesGroupedSquadWithPhotosAndVenue() {
        val teamJson = """
            {
              "team": {
                "id": "202",
                "displayName": "Argentina",
                "shortDisplayName": "ARG",
                "logos": [{"href": "https://a.espncdn.com/i/teamlogos/countries/500/arg.png"}],
                "record": {"items": [{"summary": "9-1-2"}]},
                "standingSummary": "1st in CONMEBOL",
                "franchise": {"venue": {"fullName": "Estadio Monumental"}},
                "nextEvent": [{"shortName": "ARG vs BRA"}]
              }
            }
        """.trimIndent()
        val rosterJson = """
            {
              "athletes": [
                {
                  "position": "Goalkeeper",
                  "items": [
                    {
                      "id": "188901",
                      "fullName": "Emiliano Martinez",
                      "displayName": "E. Martinez",
                      "jersey": "23",
                      "age": 33,
                      "displayHeight": "6'5\"",
                      "displayWeight": "194 lbs",
                      "citizenship": "Argentina",
                      "position": {"abbreviation": "GK", "displayName": "Goalkeeper"},
                      "flag": {"href": "https://a.espncdn.com/i/teamlogos/countries/500/arg.png"},
                      "headshot": {"href": "https://a.espncdn.com/i/headshots/soccer/players/full/188901.png"},
                      "statistics": {
                        "splits": {
                          "categories": [
                            {"stats": [{"name": "appearances", "displayValue": "12"}]}
                          ]
                        }
                      }
                    }
                  ]
                },
                {
                  "id": "45843",
                  "fullName": "Lionel Messi",
                  "displayName": "Lionel Messi",
                  "jersey": "10",
                  "age": 38,
                  "citizenship": "Argentina",
                  "position": {"abbreviation": "FW", "displayName": "Forward"},
                  "statistics": {
                    "splits": {
                      "categories": [
                        {
                          "stats": [
                            {"name": "appearances", "displayValue": "10"},
                            {"name": "totalGoals", "displayValue": "8"},
                            {"name": "goalAssists", "displayValue": "5"}
                          ]
                        }
                      ]
                    }
                  }
                }
              ]
            }
        """.trimIndent()

        val roster = repo.parseTeamRosterJson(
            rosterJsonStr = rosterJson,
            teamJsonStr = teamJson,
            leagueSlug = "fifa.world",
            teamId = "202"
        )
        assertEquals("Argentina", roster.teamName)
        assertTrue(roster.isNationalTeam)
        assertEquals("9-1-2", roster.recordSummary)
        assertEquals("Estadio Monumental", roster.venueName)
        assertEquals("ARG vs BRA", roster.nextMatchLabel)
        assertEquals(2, roster.players.size)

        val gk = roster.players[0]
        assertEquals("গোলকিপার (GK)", gk.positionGroup)
        assertEquals("23", gk.jersey)
        assertEquals("33", gk.age)
        assertEquals("ম্যাচ 12", gk.statsSummary)

        val fwd = roster.players[1]
        assertEquals("ফরোয়ার্ড (FWD)", fwd.positionGroup)
        assertEquals("https://a.espncdn.com/i/headshots/soccer/players/full/45843.png", fwd.headshotUrl)
        assertEquals("ম্যাচ 10 • গোল 8 • অ্যাসিস্ট 5", fwd.statsSummary)
    }

    @Test
    fun parsePlayerDetailJson_extractsFullBioAndSeasonStats() {
        val commonJson = """
            {
              "athlete": {
                "id": "45843",
                "fullName": "Lionel Andres Messi",
                "displayName": "Lionel Messi",
                "jersey": "10",
                "age": 38,
                "dateOfBirth": "1987-06-24T07:00Z",
                "displayHeight": "5'7\"",
                "displayWeight": "148 lbs",
                "citizenship": "Argentina",
                "birthPlace": {"city": "Rosario", "country": "Argentina"},
                "position": {"displayName": "Forward", "abbreviation": "FW"},
                "flag": {"href": "https://a.espncdn.com/i/teamlogos/countries/500/arg.png"},
                "headshot": {"href": "https://a.espncdn.com/i/headshots/soccer/players/full/45843.png"},
                "team": {
                  "id": "202",
                  "displayName": "Argentina",
                  "logos": [{"href": "https://a.espncdn.com/i/teamlogos/countries/500/arg.png"}]
                }
              }
            }
        """.trimIndent()
        val overviewJson = """
            {
              "statistics": {
                "displayName": "2026 International Season",
                "names": ["appearances", "totalGoals", "goalAssists"],
                "displayNames": ["Appearances", "Goals", "Assists"],
                "splits": [
                  {"stats": ["10", "9", "6"]}
                ]
              }
            }
        """.trimIndent()

        val detail = repo.parsePlayerDetailJson(
            commonJsonStr = commonJson,
            overviewJsonStr = overviewJson,
            athleteId = "45843",
            leagueSlug = "fifa.world",
            seedName = "L. Messi",
            seedPhoto = "",
            seedPosition = "FW",
            seedJersey = "10",
            seedTeamName = "Argentina",
            seedTeamLogo = "",
            seedMatchStats = listOf(PlayerStatBox("ম্যাচে গোল", "2"))
        )

        assertEquals("Lionel Andres Messi", detail.fullName)
        assertEquals("Argentina", detail.citizenship)
        assertEquals("38 বছর", detail.age)
        assertEquals("1987-06-24", detail.dateOfBirth)
        assertEquals("Rosario, Argentina", detail.birthplace)
        assertEquals("5'7\"", detail.height)
        assertEquals("2026 International Season", detail.seasonLabel)
        assertEquals(3, detail.seasonStats.size)
        assertEquals("গোল", detail.seasonStats[1].label)
        assertEquals("9", detail.seasonStats[1].value)
        assertEquals(1, detail.matchStats.size)
        assertTrue("Expected computed season rating to be populated", detail.rating.isNotBlank())
    }

    @Test
    fun computePerformanceRating_calculatesMatchRatingsWhenEspnOmitsRating() {
        assertEquals("8.7", FootballRepository.computePerformanceRating("8.7", 1, 0, 0, 0, 1, 1, 0, isStarter = true, playedInMatch = true, subbedIn = false))
        val scorerRating = FootballRepository.computePerformanceRating("", 2, 1, 0, 0, 4, 3, 0, isStarter = true, playedInMatch = true, subbedIn = false)
        assertTrue("Goal+Assist starter rating should be high: $scorerRating", (scorerRating.toDoubleOrNull() ?: 0.0) >= 8.5)
        val benchUnused = FootballRepository.computePerformanceRating("", 0, 0, 0, 0, 0, 0, 0, isStarter = false, playedInMatch = false, subbedIn = false)
        assertEquals("", benchUnused)
    }

    @Test
    fun parsePlayerSearchJson_andWikipediaSearchJson_parsePlayersCleanly() {
        val espnSearchJson = """
            {
              "items": [
                {
                  "id": "45843",
                  "sport": "soccer",
                  "displayName": "Lionel Messi",
                  "shortName": "L. Messi",
                  "jersey": "10",
                  "position": {"displayName": "Forward"},
                  "teamRelationships": [
                    {"core": {"displayName": "Inter Miami CF"}}
                  ]
                },
                {
                  "id": "999",
                  "sport": "basketball",
                  "displayName": "LeBron James"
                }
              ]
            }
        """.trimIndent()
        val espnPlayers = repo.parsePlayerSearchJson(espnSearchJson)
        assertEquals(1, espnPlayers.size)
        assertEquals("Lionel Messi", espnPlayers[0].fullName)
        assertEquals("Inter Miami CF", espnPlayers[0].teamName)
        assertEquals("https://a.espncdn.com/i/headshots/soccer/players/full/45843.png", espnPlayers[0].headshotUrl)

        val wikiSearchJson = """
            {
              "query": {
                "pages": [
                  {
                    "title": "Jamal Bhuyan",
                    "description": "Bangladeshi footballer (born 1990)",
                    "thumbnail": {"source": "https://upload.wikimedia.org/wikipedia/commons/thumb/j/jb.jpg"}
                  },
                  {
                    "title": "Lionel Messi (song)",
                    "description": "2023 pop song"
                  }
                ]
              }
            }
        """.trimIndent()
        val wikiPlayers = repo.parseWikipediaSearchJson(wikiSearchJson)
        assertEquals(1, wikiPlayers.size)
        assertEquals("wiki:Jamal Bhuyan", wikiPlayers[0].athleteId)
        assertEquals("https://upload.wikimedia.org/wikipedia/commons/thumb/j/jb.jpg", wikiPlayers[0].headshotUrl)
    }

    @Test
    fun parseWikipediaHonoursWikitext_extractsClubInternationalAndIndividualAwards() {
        val wikitext = """
            === Club ===
            ;[[FC Barcelona|Barcelona]]
            * [[La Liga]]: [[2004–05 La Liga|2004–05]], [[2005–06 La Liga|2005–06]]
            * [[UEFA Champions League]]: 2005–06, 2008–09, 2010–11, 2014–15

            === International ===
            ;Argentina
            * [[FIFA World Cup]]: [[2022 FIFA World Cup|2022]]
            * [[Copa América]]: 2021, 2024

            === Individual ===
            * [[Ballon d'Or]]: 2009, 2010, 2011, 2012, 2015, 2019, 2021, 2023
        """.trimIndent()

        val achievements = repo.parseWikipediaHonoursWikitext(wikitext)
        assertEquals(5, achievements.size)
        assertTrue(achievements.any { it.category == "ক্লাব শিরোপা" && it.title.contains("La Liga") && it.title.contains("Barcelona") })
        assertTrue(achievements.any { it.category == "আন্তর্জাতিক শিরোপা" && it.title.contains("FIFA World Cup") && it.detail.contains("2022") })
        assertTrue(achievements.any { it.category == "ব্যক্তিগত অ্যাওয়ার্ড" && it.title.contains("Ballon d'Or") })
    }

    @Test
    fun parseMatchSummaryJson_preservesScheduleDateAndTimeForUpcomingFixtures() {
        val summaryJson = """
            {
              "header": {
                "league": {"name": "UEFA Champions League"},
                "competitions": [
                  {
                    "date": "2026-12-10T20:00Z",
                    "status": {"type": {"state": "pre", "shortDetail": "Dec 10, 8:00 PM"}},
                    "competitors": [
                      {"homeAway": "home", "score": "0", "team": {"id": "86", "displayName": "Real Madrid"}},
                      {"homeAway": "away", "score": "0", "team": {"id": "81", "displayName": "Man City"}}
                    ]
                  }
                ]
              },
              "gameInfo": {"venue": {"fullName": "Santiago Bernabeu"}}
            }
        """.trimIndent()
        val fallback = FootballMatch(
            id = "8801",
            leagueSlug = "uefa.champions",
            leagueName = "UEFA Champions League",
            localKickoffLabel = "10 Dec, 2:00 AM",
            localDateLabel = "10 Dec"
        )
        val summary = repo.parseMatchSummaryJson(summaryJson, "uefa.champions", fallback)
        assertTrue(summary.match.localKickoffLabel.isNotBlank())
        assertTrue(summary.match.localDateLabel.isNotBlank())
        assertEquals("Santiago Bernabeu", summary.match.venueName)
        assertEquals("Real Madrid", summary.match.homeTeam.name)
    }

    @Test
    fun parseTeamScheduleJson_parsesUpcomingAndCompletedFixtures() {
        val scheduleJson = """
            {
              "events": [
                {
                  "id": "sc_1",
                  "shortName": "BAR vs RMA",
                  "date": "2026-12-14T20:00Z",
                  "league": {"abbreviation": "LAL"},
                  "competitions": [
                    {
                      "status": {"type": {"state": "pre", "completed": false, "shortDetail": "14 Dec"}},
                      "competitors": [
                        {"homeAway": "home", "score": ""},
                        {"homeAway": "away", "score": ""}
                      ]
                    }
                  ]
                },
                {
                  "id": "sc_2",
                  "shortName": "ATM vs BAR",
                  "date": "2026-11-29T20:00Z",
                  "league": {"abbreviation": "LAL"},
                  "competitions": [
                    {
                      "status": {"type": {"state": "post", "completed": true, "shortDetail": "FT"}},
                      "competitors": [
                        {"homeAway": "home", "score": "1"},
                        {"homeAway": "away", "score": "3"}
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val items = repo.parseTeamScheduleJson(scheduleJson)
        assertEquals(2, items.size)
        assertEquals("BAR vs RMA", items[0].shortName)
        assertEquals("LAL", items[0].leagueName)
        assertEquals(false, items[0].isCompleted)
        assertTrue(items[0].dateTimeLabel.isNotBlank())
        assertEquals("ATM vs BAR", items[1].shortName)
        assertEquals(true, items[1].isCompleted)
        assertEquals("1 - 3", items[1].scoreLabel)
    }

    @Test
    fun computeCareerHonoursRating_returnsRealisticRatingWhenMatchRatingAbsent() {
        val eliteRating = FootballRepository.computeCareerHonoursRating(
            achievementsCount = 25,
            hasInternationalCap = true
        )
        val ratingDouble = eliteRating.toDoubleOrNull() ?: 0.0
        assertTrue("Expected honours rating >= 8.0 for decorated player, got $eliteRating", ratingDouble >= 8.0)
        assertEquals("", FootballRepository.computeCareerHonoursRating(achievementsCount = 0, hasInternationalCap = false))
    }

    @Test
    fun parseAllScoreboardJson_handlesNullLeagueMetadataObjectScoresAndMapsLeaguesCleanly() {
        val allJson = """
            {
              "leagues": [
                {
                  "name": null,
                  "slug": null
                }
              ],
              "events": [
                {
                  "id": "401879213",
                  "uid": "s:600~l:700~e:401879213",
                  "date": "2026-12-05T15:00Z",
                  "season": {"slug": "2026-27-english-premier-league"},
                  "competitions": [
                    {
                      "status": {"type": {"state": "in", "shortDetail": "54'"}},
                      "competitors": [
                        {
                          "homeAway": "home",
                          "score": {"displayValue": "2"},
                          "team": {"id": "363", "displayName": "Chelsea", "shortDisplayName": "CHE"}
                        },
                        {
                          "homeAway": "away",
                          "score": {"displayValue": "1"},
                          "team": {"id": "364", "displayName": "Liverpool", "shortDisplayName": "LIV"}
                        }
                      ]
                    }
                  ]
                },
                {
                  "id": "401879999",
                  "uid": "s:600~l:9999~e:401879999",
                  "date": "2026-12-05T18:00Z",
                  "season": {"slug": "2026-27-international-friendly"},
                  "competitions": [
                    {
                      "status": {"type": {"state": "pre", "shortDetail": "6:00 PM"}},
                      "competitors": [
                        {"homeAway": "home", "score": "0", "team": {"id": "202", "displayName": "Argentina"}},
                        {"homeAway": "away", "score": "0", "team": {"id": "205", "displayName": "Brazil"}}
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val matches = repo.parseAllScoreboardJson(allJson)
        assertEquals(2, matches.size)

        val epl = matches[0]
        assertEquals("eng.1", epl.leagueSlug)
        assertEquals("English Premier League", epl.leagueName)
        assertEquals("2", epl.homeTeam.score)
        assertEquals("1", epl.awayTeam.score)
        assertEquals(CompetitionGroup.CLUB_LEAGUES, epl.competitionGroup)

        val friendly = matches[1]
        assertEquals("league.9999", friendly.leagueSlug)
        assertTrue(friendly.leagueName.isNotBlank() && !friendly.leagueName.contains("null", ignoreCase = true))
        assertEquals(CompetitionGroup.NATIONAL, friendly.competitionGroup)
    }

    @Test
    fun userAgentForUrl_routesBrowserUaToEspnAndWikiUaToWikimedia() {
        assertEquals(
            FootballRepository.BROWSER_USER_AGENT,
            FootballRepository.userAgentForUrl("https://site.api.espn.com/apis/site/v2/sports/soccer/all/scoreboard")
        )
        assertEquals(
            FootballRepository.BROWSER_USER_AGENT,
            FootballRepository.userAgentForUrl("https://a.espncdn.com/i/teamlogos/soccer/500/364.png")
        )
        assertEquals(
            FootballRepository.WIKIMEDIA_USER_AGENT,
            FootballRepository.userAgentForUrl("https://en.wikipedia.org/w/api.php?action=query")
        )
        assertEquals(
            FootballRepository.WIKIMEDIA_USER_AGENT,
            FootballRepository.userAgentForUrl("https://thumb.wikimedia.org/wikipedia/commons/thumb/a.jpg")
        )
    }
}




