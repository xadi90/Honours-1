package com.example.data.repository

import com.example.core.AppSecurityGuard
import com.example.data.model.CompetitionGroup
import com.example.data.model.FootballDateOption
import com.example.data.model.FootballLeague
import com.example.data.model.FootballMatch
import com.example.data.model.FootballMatchSummary
import com.example.data.model.FootballNewsItem
import com.example.data.model.FootballPlayerDetail
import com.example.data.model.FootballStandingRow
import com.example.data.model.FootballTeamDirectoryItem
import com.example.data.model.FootballTeamInfo
import com.example.data.model.FootballTeamRoster
import com.example.data.model.HeadToHeadGame
import com.example.data.model.MatchLineupPlayer
import com.example.data.model.MatchLineupTeam
import com.example.data.model.MatchScorerPreview
import com.example.data.model.MatchStatItem
import com.example.data.model.MatchState
import com.example.data.model.MatchTimelineEvent
import com.example.data.model.PlayerStatBox
import com.example.data.model.SquadPlayerItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class FootballRepository(
    private val httpClient: OkHttpClient = defaultClient()
) {

    companion object {
        const val ALL_LEAGUES_SLUG = "all"

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        val curatedLeagues: List<FootballLeague> = listOf(
            FootballLeague("all", "সব ম্যাচ (All Leagues)", "সব লিগ", "বিশ্বব্যাপী", supportsStandings = false, badgeEmoji = "🌍", group = CompetitionGroup.ALL),
            // Club Leagues
            FootballLeague("eng.1", "English Premier League", "Premier League", "ইংল্যান্ড", supportsStandings = true, badgeEmoji = "🏴󠁧󠁢󠁥󠁮󠁧󠁿", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("esp.1", "Spanish La Liga", "La Liga", "স্পেন", supportsStandings = true, badgeEmoji = "🇪🇸", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ita.1", "Italian Serie A", "Serie A", "ইতালি", supportsStandings = true, badgeEmoji = "🇮🇹", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ger.1", "German Bundesliga", "Bundesliga", "জার্মানি", supportsStandings = true, badgeEmoji = "🇩🇪", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("fra.1", "French Ligue 1", "Ligue 1", "ফ্রান্স", supportsStandings = true, badgeEmoji = "🇫🇷", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("ksa.1", "Saudi Pro League", "Saudi League", "সৌদি আরব", supportsStandings = true, badgeEmoji = "🇸🇦", group = CompetitionGroup.CLUB_LEAGUES),
            FootballLeague("usa.1", "Major League Soccer", "MLS", "যুক্তরাষ্ট্র", supportsStandings = true, badgeEmoji = "🇺🇸", group = CompetitionGroup.CLUB_LEAGUES),
            // Continental & Domestic Cups
            FootballLeague("uefa.champions", "UEFA Champions League", "UCL", "ইউরোপ", supportsStandings = true, badgeEmoji = "🏆", group = CompetitionGroup.CUPS),
            FootballLeague("uefa.europa", "UEFA Europa League", "Europa", "ইউরোপ", supportsStandings = true, badgeEmoji = "🟠", group = CompetitionGroup.CUPS),
            FootballLeague("uefa.europa.conf", "UEFA Conference League", "Conference", "ইউরোপ", supportsStandings = true, badgeEmoji = "🟢", group = CompetitionGroup.CUPS),
            FootballLeague("afc.champ", "AFC Champions League Elite", "AFC Champions", "এশিয়া", supportsStandings = true, badgeEmoji = "🌏", group = CompetitionGroup.CUPS),
            FootballLeague("conmebol.libertadores", "Copa Libertadores", "Libertadores", "দ. আমেরিকা", supportsStandings = true, badgeEmoji = "🌎", group = CompetitionGroup.CUPS),
            FootballLeague("eng.fa", "English FA Cup", "FA Cup", "ইংল্যান্ড কাপ", supportsStandings = false, badgeEmoji = "🏅", group = CompetitionGroup.CUPS),
            FootballLeague("eng.league_cup", "Carabao Cup (EFL)", "Carabao Cup", "ইংল্যান্ড কাপ", supportsStandings = false, badgeEmoji = "🏆", group = CompetitionGroup.CUPS),
            FootballLeague("esp.copa_del_rey", "Copa del Rey", "Copa del Rey", "স্পেন কাপ", supportsStandings = false, badgeEmoji = "👑", group = CompetitionGroup.CUPS),
            FootballLeague("ita.coppa_italia", "Coppa Italia", "Coppa Italia", "ইতালি কাপ", supportsStandings = false, badgeEmoji = "🇮🇹", group = CompetitionGroup.CUPS),
            FootballLeague("ger.dfb_pokal", "DFB-Pokal", "DFB Pokal", "জার্মানি কাপ", supportsStandings = false, badgeEmoji = "🇩🇪", group = CompetitionGroup.CUPS),
            // National Teams & International Competitions
            FootballLeague("fifa.world", "FIFA World Cup", "World Cup", "ন্যাশনাল বিশ্বকাপ", supportsStandings = true, badgeEmoji = "🏆", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.friendly", "International Friendlies", "Int'l Friendly", "ন্যাশনাল প্রীতি", supportsStandings = false, badgeEmoji = "🏳️", group = CompetitionGroup.NATIONAL),
            FootballLeague("uefa.nations", "UEFA Nations League", "Nations League", "ন্যাশনাল ইউরোপ", supportsStandings = true, badgeEmoji = "🇪🇺", group = CompetitionGroup.NATIONAL),
            FootballLeague("uefa.euro", "UEFA European Championship", "UEFA Euro", "ন্যাশনাল ইউরো", supportsStandings = true, badgeEmoji = "🇪🇺", group = CompetitionGroup.NATIONAL),
            FootballLeague("conmebol.america", "Copa America", "Copa America", "ন্যাশনাল দ. আমেরিকা", supportsStandings = true, badgeEmoji = "🌎", group = CompetitionGroup.NATIONAL),
            FootballLeague("afc.cup", "AFC Asian Cup", "Asian Cup", "ন্যাশনাল এশিয়া", supportsStandings = true, badgeEmoji = "🌏", group = CompetitionGroup.NATIONAL),
            FootballLeague("caf.nations", "Africa Cup of Nations", "AFCON", "ন্যাশনাল আফ্রিকা", supportsStandings = true, badgeEmoji = "🌍", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.uefa", "WCQ Europe (UEFA)", "WCQ Europe", "বিশ্বকাপ বাছাই", supportsStandings = true, badgeEmoji = "🌐", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.conmebol", "WCQ South America", "WCQ CONMEBOL", "বিশ্বকাপ বাছাই", supportsStandings = true, badgeEmoji = "🌐", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.afc", "WCQ Asia (AFC)", "WCQ Asia", "এশিয়া বাছাই", supportsStandings = true, badgeEmoji = "🌏", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.caf", "WCQ Africa (CAF)", "WCQ Africa", "আফ্রিকা বাছাই", supportsStandings = true, badgeEmoji = "🌍", group = CompetitionGroup.NATIONAL),
            FootballLeague("fifa.worldq.concacaf", "WCQ CONCACAF", "WCQ North Am.", "বিশ্বকাপ বাছাই", supportsStandings = true, badgeEmoji = "🌎", group = CompetitionGroup.NATIONAL)
        )

        private val allFeedLeagueSlugs = curatedLeagues
            .filter { it.slug != ALL_LEAGUES_SLUG }
            .map { it.slug }

        val nationalDirectorySlugs = listOf(
            "fifa.world",
            "fifa.friendly",
            "uefa.nations",
            "conmebol.america",
            "fifa.worldq.afc",
            "fifa.worldq.uefa",
            "fifa.worldq.conmebol"
        )

        val clubDirectoryLeagues = curatedLeagues.filter {
            it.group == CompetitionGroup.CLUB_LEAGUES || it.slug == "uefa.champions"
        }

        fun buildPlayerHeadshotFallback(athleteId: String): String {
            val clean = athleteId.trim()
            if (clean.isEmpty() || !clean.all { it.isDigit() }) return ""
            return "https://a.espncdn.com/i/headshots/soccer/players/full/$clean.png"
        }

        fun buildDateOptions(daysBack: Int = 3, daysAhead: Int = 4): List<FootballDateOption> {
            val apiFmt = SimpleDateFormat("yyyyMMdd", Locale.US)
            val subFmt = SimpleDateFormat("d MMM", Locale.getDefault())
            val dayNameFmt = SimpleDateFormat("EEE", Locale.getDefault())
            val list = mutableListOf<FootballDateOption>()
            for (offset in -daysBack..daysAhead) {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                val date = cal.time
                val shortLabel = when (offset) {
                    -1 -> "গতকাল"
                    0 -> "আজ"
                    1 -> "আগামীকাল"
                    else -> dayNameFmt.format(date)
                }
                list.add(
                    FootballDateOption(
                        apiDate = apiFmt.format(date),
                        shortLabel = shortLabel,
                        subLabel = subFmt.format(date),
                        isToday = offset == 0
                    )
                )
            }
            return list
        }
    }

    suspend fun fetchScoreboard(leagueSlug: String, apiDate: String): Result<List<FootballMatch>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetSlugs = if (leagueSlug == ALL_LEAGUES_SLUG) {
                    allFeedLeagueSlugs
                } else {
                    listOf(leagueSlug)
                }

                val collected = supervisorScope {
                    targetSlugs.map { slug ->
                        async {
                            runCatching {
                                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/scoreboard?dates=$apiDate&limit=100"
                                val body = fetchHttpsJson(url)
                                if (body != null) parseScoreboardJson(body, slug) else emptyList()
                            }.getOrDefault(emptyList())
                        }
                    }.awaitAll().flatten()
                }

                collected
                    .distinctBy { it.id }
                    .sortedWith(
                        compareBy<FootballMatch>(
                            { stateSortOrder(it.matchState) },
                            { it.sortEpochMs },
                            { it.leagueName }
                        )
                    )
            }
        }

    suspend fun fetchMatchSummary(leagueSlug: String, matchId: String, fallbackMatch: FootballMatch): Result<FootballMatchSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeLeague = leagueSlug.ifBlank { "eng.1" }
                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/summary?event=$matchId"
                val body = fetchHttpsJson(url)
                    ?: throw IllegalStateException("ম্যাচের বিস্তারিত তথ্য লোড করা যায়নি।")
                parseMatchSummaryJson(body, safeLeague, fallbackMatch)
            }
        }

    suspend fun fetchStandings(leagueSlug: String): Result<Pair<String, List<FootballStandingRow>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeLeague = if (leagueSlug == ALL_LEAGUES_SLUG) "eng.1" else leagueSlug
                val url = "https://site.web.api.espn.com/apis/v2/sports/soccer/$safeLeague/standings?level=3"
                val body = fetchHttpsJson(url)
                    ?: throw IllegalStateException("পয়েন্ট টেবিল লোড করা যায়নি।")
                parseStandingsJson(body, safeLeague)
            }
        }

    suspend fun fetchNews(leagueSlug: String): Result<List<FootballNewsItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetSlugs = if (leagueSlug == ALL_LEAGUES_SLUG) {
                    listOf("uefa.champions", "eng.1", "esp.1", "fifa.world")
                } else {
                    listOf(leagueSlug)
                }

                val articles = supervisorScope {
                    targetSlugs.map { slug ->
                        async {
                            runCatching {
                                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/news?limit=15"
                                val body = fetchHttpsJson(url)
                                if (body != null) parseNewsJson(body) else emptyList()
                            }.getOrDefault(emptyList())
                        }
                    }.awaitAll().flatten()
                }
                articles.distinctBy { it.headline.lowercase() }.take(30)
            }
        }

    suspend fun fetchTeamsDirectory(nationalOnly: Boolean, clubLeagueSlug: String = "eng.1"): Result<List<FootballTeamDirectoryItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val slugs = if (nationalOnly) nationalDirectorySlugs else listOf(clubLeagueSlug)
                val items = supervisorScope {
                    slugs.map { slug ->
                        async {
                            runCatching {
                                val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/$slug/teams?limit=120"
                                val body = fetchHttpsJson(url)
                                if (body != null) parseTeamsDirectoryJson(body, slug, isNational = nationalOnly) else emptyList()
                            }.getOrDefault(emptyList())
                        }
                    }.awaitAll().flatten()
                }
                items.distinctBy { it.id.ifBlank { it.name.lowercase() } }
                    .sortedBy { it.name }
            }
        }

    suspend fun fetchTeamRoster(leagueSlug: String, teamId: String, fallbackName: String = "", fallbackLogo: String = ""): Result<FootballTeamRoster> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeLeague = leagueSlug.ifBlank { "eng.1" }
                val (teamBody, rosterBody) = supervisorScope {
                    val tJob = async { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/teams/$teamId") }
                    val rJob = async { fetchHttpsJson("https://site.api.espn.com/apis/site/v2/sports/soccer/$safeLeague/teams/$teamId/roster") }
                    tJob.await() to rJob.await()
                }
                val combinedSource = rosterBody ?: teamBody
                    ?: throw IllegalStateException("টিম ও স্কোয়াডের তথ্য পাওয়া যায়নি।")
                parseTeamRosterJson(
                    rosterJsonStr = combinedSource,
                    teamJsonStr = teamBody,
                    leagueSlug = safeLeague,
                    teamId = teamId,
                    fallbackName = fallbackName,
                    fallbackLogo = fallbackLogo
                )
            }
        }

    suspend fun fetchPlayerDetail(
        athleteId: String,
        leagueSlug: String,
        seedName: String = "",
        seedPhoto: String = "",
        seedPosition: String = "",
        seedJersey: String = "",
        seedTeamName: String = "",
        seedTeamLogo: String = "",
        seedMatchStats: List<PlayerStatBox> = emptyList()
    ): Result<FootballPlayerDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val safeLeague = leagueSlug.ifBlank { "eng.1" }
            val (commonBody, overviewBody) = supervisorScope {
                val cJob = async {
                    fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/athletes/$athleteId")
                        ?: fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$safeLeague/athletes/$athleteId")
                }
                val oJob = async {
                    fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/$safeLeague/athletes/$athleteId/overview")
                        ?: fetchHttpsJson("https://site.web.api.espn.com/apis/common/v3/sports/soccer/athletes/$athleteId/overview")
                }
                cJob.await() to oJob.await()
            }

            if (commonBody == null && overviewBody == null) {
                return@runCatching FootballPlayerDetail(
                    athleteId = athleteId,
                    leagueSlug = safeLeague,
                    fullName = seedName,
                    displayName = seedName,
                    jersey = seedJersey,
                    position = seedPosition,
                    headshotUrl = seedPhoto.ifBlank { AppSecurityGuard.sanitizeHttpsUrl(buildPlayerHeadshotFallback(athleteId)).orEmpty() },
                    teamName = seedTeamName,
                    teamLogoUrl = seedTeamLogo,
                    matchStats = seedMatchStats
                )
            }

            parsePlayerDetailJson(
                commonJsonStr = commonBody,
                overviewJsonStr = overviewBody,
                athleteId = athleteId,
                leagueSlug = safeLeague,
                seedName = seedName,
                seedPhoto = seedPhoto,
                seedPosition = seedPosition,
                seedJersey = seedJersey,
                seedTeamName = seedTeamName,
                seedTeamLogo = seedTeamLogo,
                seedMatchStats = seedMatchStats
            )
        }
    }

    private fun fetchHttpsJson(rawUrl: String): String? {
        val safeUrl = AppSecurityGuard.sanitizeHttpsUrl(rawUrl) ?: return null
        val request = Request.Builder()
            .url(safeUrl)
            .header("Accept", "application/json")
            .header("User-Agent", "HonoursSolutionAndroid/1.0")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }

    private fun stateSortOrder(state: MatchState): Int = when (state) {
        MatchState.LIVE -> 0
        MatchState.UPCOMING -> 1
        MatchState.FINISHED -> 2
    }

    internal fun parseScoreboardJson(jsonStr: String, leagueSlug: String): List<FootballMatch> {
        val root = JSONObject(jsonStr)
        val leaguesArr = root.optJSONArray("leagues")
        val leagueObj = leaguesArr?.optJSONObject(0)
        val curatedLeague = curatedLeagues.firstOrNull { it.slug == leagueSlug }
        val leagueName = leagueObj?.optString("name")?.takeIf { it.isNotBlank() }
            ?: curatedLeague?.name
            ?: leagueSlug
        val leagueLogoUrl = leagueObj?.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
            .let { AppSecurityGuard.sanitizeHttpsUrl(it).orEmpty() }
        val compGroup = curatedLeague?.group ?: CompetitionGroup.CLUB_LEAGUES

        val events = root.optJSONArray("events") ?: return emptyList()
        val matches = mutableListOf<FootballMatch>()

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val matchId = ev.optString("id").trim()
            if (matchId.isEmpty()) continue
            val dateIso = ev.optString("date").trim()
            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
            val match = parseCompetitionToMatch(
                matchId = matchId,
                dateIso = dateIso,
                comp = comp,
                leagueSlug = leagueSlug,
                leagueName = leagueName,
                leagueLogoUrl = leagueLogoUrl,
                competitionGroup = compGroup
            )
            if (match != null) matches.add(match)
        }
        return matches
    }

    private fun parseCompetitionToMatch(
        matchId: String,
        dateIso: String,
        comp: JSONObject,
        leagueSlug: String,
        leagueName: String,
        leagueLogoUrl: String,
        competitionGroup: CompetitionGroup
    ): FootballMatch? {
        val competitors = comp.optJSONArray("competitors") ?: return null
        if (competitors.length() < 2) return null

        var home = FootballTeamInfo()
        var away = FootballTeamInfo()

        for (j in 0 until competitors.length()) {
            val c = competitors.optJSONObject(j) ?: continue
            val teamObj = c.optJSONObject("team") ?: JSONObject()
            val rawLogo = teamObj.optString("logo").ifBlank {
                teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
            }
            val safeLogo = AppSecurityGuard.sanitizeHttpsUrl(rawLogo).orEmpty()
            val info = FootballTeamInfo(
                id = teamObj.optString("id", c.optString("id")),
                name = teamObj.optString("displayName").ifBlank { teamObj.optString("name", "Team") },
                shortName = teamObj.optString("shortDisplayName").ifBlank {
                    teamObj.optString("abbreviation").ifBlank { teamObj.optString("displayName") }
                },
                logoUrl = safeLogo,
                score = c.optString("score", "").trim(),
                winner = c.optBoolean("winner", false),
                recentForm = c.optString("form", "").trim()
            )
            if (c.optString("homeAway") == "away") {
                away = info
            } else if (home.name.isEmpty()) {
                home = info
            } else {
                away = info
            }
        }

        val statusObj = comp.optJSONObject("status")
        val statusType = statusObj?.optJSONObject("type")
        val stateCode = statusType?.optString("state")?.lowercase().orEmpty()
        val matchState = when (stateCode) {
            "in" -> MatchState.LIVE
            "post" -> MatchState.FINISHED
            else -> MatchState.UPCOMING
        }
        val displayClock = statusObj?.optString("displayClock").orEmpty().trim()
        val shortDetail = statusType?.optString("shortDetail")
            ?.takeIf { it.isNotBlank() }
            ?: statusType?.optString("description").orEmpty()

        val venueObj = comp.optJSONObject("venue")
        val venueName = venueObj?.optString("fullName").orEmpty()
        val venueCity = venueObj?.optJSONObject("address")?.optString("city").orEmpty()

        val broadcasts = comp.optJSONArray("broadcasts")
        val broadcastNames = mutableListOf<String>()
        if (broadcasts != null) {
            for (b in 0 until broadcasts.length()) {
                val bObj = broadcasts.optJSONObject(b) ?: continue
                val namesArr = bObj.optJSONArray("names")
                if (namesArr != null) {
                    for (n in 0 until namesArr.length()) {
                        namesArr.optString(n).takeIf { it.isNotBlank() }?.let { broadcastNames.add(it) }
                    }
                }
            }
        }

        val scorers = mutableListOf<MatchScorerPreview>()
        val detailsArr = comp.optJSONArray("details")
        if (detailsArr != null) {
            for (d in 0 until detailsArr.length()) {
                val dObj = detailsArr.optJSONObject(d) ?: continue
                val isGoal = dObj.optBoolean("scoringPlay", false)
                val isRed = dObj.optBoolean("redCard", false)
                if (!isGoal && !isRed) continue
                val clockStr = dObj.optJSONObject("clock")?.optString("displayValue").orEmpty()
                val teamId = dObj.optJSONObject("team")?.optString("id").orEmpty()
                val athleteObj = dObj.optJSONArray("athletesInvolved")?.optJSONObject(0)
                val athleteId = athleteObj?.optString("id").orEmpty()
                val athleteName = athleteObj?.optString("shortName")
                    ?.ifBlank { athleteObj.optString("displayName") }
                    .orEmpty()
                val photo = extractAthletePhoto(athleteObj, athleteId)
                if (athleteName.isNotBlank()) {
                    scorers.add(
                        MatchScorerPreview(
                            playerName = athleteName,
                            playerId = athleteId,
                            playerPhotoUrl = photo,
                            clock = clockStr,
                            teamId = teamId,
                            isOwnGoal = dObj.optBoolean("ownGoal", false),
                            isPenalty = dObj.optBoolean("penaltyKick", false),
                            isRedCard = isRed && !isGoal
                        )
                    )
                }
            }
        }

        val epochMs = parseIsoEpoch(dateIso)
        val kickoffLabel = formatLocalKickoff(epochMs)

        return FootballMatch(
            id = matchId,
            leagueSlug = leagueSlug,
            leagueName = leagueName,
            leagueLogoUrl = leagueLogoUrl,
            competitionGroup = competitionGroup,
            startTimeIso = dateIso,
            localKickoffLabel = kickoffLabel,
            matchState = matchState,
            statusDetail = shortDetail,
            displayClock = displayClock,
            homeTeam = home,
            awayTeam = away,
            venueName = venueName,
            venueCity = venueCity,
            broadcastLabel = broadcastNames.distinct().take(2).joinToString(", "),
            scorers = scorers,
            sortEpochMs = epochMs
        )
    }

    internal fun parseMatchSummaryJson(
        jsonStr: String,
        leagueSlug: String,
        fallbackMatch: FootballMatch
    ): FootballMatchSummary {
        val root = JSONObject(jsonStr)
        val header = root.optJSONObject("header")
        val comp = header?.optJSONArray("competitions")?.optJSONObject(0)
        val refreshedMatch = if (comp != null) {
            parseCompetitionToMatch(
                matchId = fallbackMatch.id,
                dateIso = header.optString("date", fallbackMatch.startTimeIso),
                comp = comp,
                leagueSlug = leagueSlug,
                leagueName = header.optJSONObject("league")?.optString("name")
                    ?.takeIf { it.isNotBlank() } ?: fallbackMatch.leagueName,
                leagueLogoUrl = fallbackMatch.leagueLogoUrl,
                competitionGroup = fallbackMatch.competitionGroup
            ) ?: fallbackMatch
        } else {
            fallbackMatch
        }

        val statsList = parseStatsFromBoxscore(root, refreshedMatch.homeTeam.id, refreshedMatch.awayTeam.id)
        val timeline = parseTimelineEvents(root, refreshedMatch)
        val lineups = parseRosters(root)
        val h2h = parseHeadToHead(root)

        val gameInfo = root.optJSONObject("gameInfo")
        val venueName = gameInfo?.optJSONObject("venue")?.optString("fullName")?.takeIf { it.isNotBlank() }
            ?: refreshedMatch.venueName
        val venueCity = gameInfo?.optJSONObject("venue")?.optJSONObject("address")?.optString("city")
            ?.takeIf { it.isNotBlank() } ?: refreshedMatch.venueCity
        val attendanceInt = gameInfo?.optInt("attendance", 0) ?: 0
        val attendanceLabel = if (attendanceInt > 0) "%,d".format(Locale.US, attendanceInt) else ""
        val refName = gameInfo?.optJSONArray("officials")?.optJSONObject(0)?.optString("displayName").orEmpty()

        return FootballMatchSummary(
            match = refreshedMatch.copy(venueName = venueName, venueCity = venueCity),
            stats = statsList,
            timeline = timeline,
            lineups = lineups,
            headToHead = h2h,
            attendance = attendanceLabel,
            refereeName = refName
        )
    }

    private fun parseStatsFromBoxscore(
        root: JSONObject,
        homeTeamId: String,
        awayTeamId: String
    ): List<MatchStatItem> {
        val teams = root.optJSONObject("boxscore")?.optJSONArray("teams") ?: return emptyList()
        if (teams.length() < 2) return emptyList()

        val teamStatsMap = mutableMapOf<String, Map<String, Pair<String, Double>>>()
        var firstId = ""
        var secondId = ""

        for (i in 0 until teams.length()) {
            val tObj = teams.optJSONObject(i) ?: continue
            val tId = tObj.optJSONObject("team")?.optString("id").orEmpty()
            if (i == 0) firstId = tId else secondId = tId
            val statsArr = tObj.optJSONArray("statistics") ?: JSONArray()
            val map = linkedMapOf<String, Pair<String, Double>>()
            for (s in 0 until statsArr.length()) {
                val sObj = statsArr.optJSONObject(s) ?: continue
                val key = sObj.optString("name").ifBlank { sObj.optString("label") }
                val disp = sObj.optString("displayValue", "0")
                val num = disp.replace("%", "").trim().toDoubleOrNull() ?: 0.0
                if (key.isNotBlank()) map[key] = disp to num
            }
            teamStatsMap[tId] = map
        }

        val hStats = teamStatsMap[homeTeamId] ?: teamStatsMap[firstId] ?: return emptyList()
        val aStats = teamStatsMap[awayTeamId] ?: teamStatsMap[secondId] ?: return emptyList()

        val desiredStats = listOf(
            "possessionPct" to "বল দখল (%)",
            "totalShots" to "মোট শট",
            "shotsOnTarget" to "টার্গেটে শট",
            "wonCorners" to "কর্নার কিক",
            "foulsCommitted" to "ফাউল",
            "offsides" to "অফসাইড",
            "yellowCards" to "হলুদ কার্ড",
            "redCards" to "লাল কার্ড",
            "saves" to "গোলকিপার সেভ",
            "passPct" to "পাস অ্যাকুরেসি (%)"
        )

        val result = mutableListOf<MatchStatItem>()
        for ((key, bnLabel) in desiredStats) {
            val hPair = hStats[key]
            val aPair = aStats[key]
            if (hPair == null && aPair == null) continue
            val hVal = hPair?.first ?: "0"
            val aVal = aPair?.first ?: "0"
            val hNum = hPair?.second ?: 0.0
            val aNum = aPair?.second ?: 0.0
            val total = hNum + aNum
            val frac = if (total > 0.0) (hNum / total).toFloat().coerceIn(0.05f, 0.95f) else 0.5f
            result.add(MatchStatItem(bnLabel, hVal, aVal, frac))
        }
        return result
    }

    private fun parseTimelineEvents(root: JSONObject, match: FootballMatch): List<MatchTimelineEvent> {
        val eventsArr = root.optJSONArray("keyEvents") ?: return emptyList()
        val list = mutableListOf<MatchTimelineEvent>()
        for (i in 0 until eventsArr.length()) {
            val ev = eventsArr.optJSONObject(i) ?: continue
            val clock = ev.optJSONObject("clock")?.optString("displayValue").orEmpty()
            val typeObj = ev.optJSONObject("type")
            val typeText = typeObj?.optString("text").orEmpty()
            val lowerType = typeText.lowercase()
            val teamObj = ev.optJSONObject("team")
            val teamId = teamObj?.optString("id").orEmpty()
            val teamName = teamObj?.optString("displayName").orEmpty()
            val participants = ev.optJSONArray("participants")
            val athlete1 = participants?.optJSONObject(0)?.optJSONObject("athlete")
            val athlete2 = participants?.optJSONObject(1)?.optJSONObject("athlete")
            val p1 = athlete1?.optString("displayName").orEmpty()
            val p1Id = athlete1?.optString("id").orEmpty()
            val p1Photo = extractAthletePhoto(athlete1, p1Id)
            val p2 = athlete2?.optString("displayName").orEmpty()

            val isGoal = ev.optBoolean("scoringPlay", false) || "goal" in lowerType
            val isRed = ev.optBoolean("redCard", false) || "red card" in lowerType
            val isYellow = ev.optBoolean("yellowCard", false) || "yellow card" in lowerType
            val isSub = "substitution" in lowerType

            val kind = when {
                isGoal -> "goal"
                isRed -> "red_card"
                isYellow -> "yellow_card"
                isSub -> "substitution"
                else -> "other"
            }

            if (kind == "other" && clock.isBlank()) continue

            val primary = when {
                isGoal && p1.isNotBlank() -> "$p1 ($typeText)"
                isSub && p1.isNotBlank() && p2.isNotBlank() -> "আউট: $p2 → ইন: $p1"
                p1.isNotBlank() -> "$p1 • $typeText"
                else -> ev.optString("shortText").ifBlank { ev.optString("text", typeText) }
            }
            val secondary = if (isGoal && p2.isNotBlank()) "অ্যাসিস্ট: $p2" else ev.optString("text").takeIf { it != primary }.orEmpty()

            list.add(
                MatchTimelineEvent(
                    id = ev.optString("id", "ev_$i"),
                    clock = clock.ifBlank { "•" },
                    teamId = teamId,
                    teamName = teamName.ifBlank {
                        when (teamId) {
                            match.homeTeam.id -> match.homeTeam.shortName
                            match.awayTeam.id -> match.awayTeam.shortName
                            else -> ""
                        }
                    },
                    eventType = kind,
                    primaryText = primary,
                    secondaryText = secondary,
                    primaryPlayerId = p1Id,
                    primaryPlayerName = p1,
                    primaryPlayerPhotoUrl = p1Photo
                )
            )
        }
        return list
    }

    private fun parseRosters(root: JSONObject): List<MatchLineupTeam> {
        val rostersArr = root.optJSONArray("rosters") ?: return emptyList()
        val result = mutableListOf<MatchLineupTeam>()
        for (i in 0 until rostersArr.length()) {
            val rObj = rostersArr.optJSONObject(i) ?: continue
            val teamObj = rObj.optJSONObject("team") ?: continue
            val teamId = teamObj.optString("id")
            val teamName = teamObj.optString("displayName").ifBlank { teamObj.optString("shortDisplayName", "Team") }
            val teamLogo = AppSecurityGuard.sanitizeHttpsUrl(
                teamObj.optString("logo").ifBlank { teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty() }
            ).orEmpty()
            val formation = rObj.optString("formation").ifBlank { "XI" }
            val playersArr = rObj.optJSONArray("roster") ?: JSONArray()
            val starters = mutableListOf<MatchLineupPlayer>()
            val subs = mutableListOf<MatchLineupPlayer>()

            for (p in 0 until playersArr.length()) {
                val pObj = playersArr.optJSONObject(p) ?: continue
                val athlete = pObj.optJSONObject("athlete") ?: continue
                val athleteId = athlete.optString("id").trim()
                val fullName = athlete.optString("displayName").ifBlank { athlete.optString("shortName", "") }
                val shortName = athlete.optString("shortName").ifBlank {
                    fullName.substringAfterLast(' ').ifBlank { fullName }
                }
                val posObj = pObj.optJSONObject("position")
                val statsArr = pObj.optJSONArray("stats") ?: JSONArray()
                val playerStatMap = mutableMapOf<String, String>()
                for (stIdx in 0 until statsArr.length()) {
                    val sObj = statsArr.optJSONObject(stIdx) ?: continue
                    val sName = sObj.optString("name").lowercase()
                    val sDisp = sObj.optString("displayValue", sObj.optString("value", "0"))
                    if (sName.isNotBlank()) playerStatMap[sName] = sDisp
                }

                val headshotUrl = extractAthletePhoto(athlete, athleteId)
                val flagUrl = AppSecurityGuard.sanitizeHttpsUrl(
                    athlete.optJSONObject("flag")?.optString("href").orEmpty()
                ).orEmpty()

                val player = MatchLineupPlayer(
                    athleteId = athleteId,
                    name = fullName,
                    shortName = shortName,
                    jersey = pObj.optString("jersey", ""),
                    position = posObj?.optString("abbreviation").orEmpty(),
                    positionName = posObj?.optString("displayName").orEmpty(),
                    headshotUrl = headshotUrl,
                    nationality = athlete.optString("citizenship", ""),
                    flagUrl = flagUrl,
                    formationPlace = pObj.optInt("formationPlace", 0),
                    isStarter = pObj.optBoolean("starter", false),
                    isCaptain = pObj.optBoolean("captain", false),
                    subbedInOut = when {
                        pObj.optBoolean("subbedIn", false) -> "ইন"
                        pObj.optBoolean("subbedOut", false) -> "আউট"
                        else -> ""
                    },
                    goals = playerStatMap["totalgoals"]?.toIntOrNull()
                        ?: playerStatMap["goals"]?.toIntOrNull() ?: 0,
                    assists = playerStatMap["goalassists"]?.toIntOrNull()
                        ?: playerStatMap["assists"]?.toIntOrNull() ?: 0,
                    yellowCards = playerStatMap["yellowcards"]?.toIntOrNull() ?: 0,
                    redCards = playerStatMap["redcards"]?.toIntOrNull() ?: 0,
                    shots = playerStatMap["totalshots"]?.toIntOrNull() ?: 0,
                    shotsOnTarget = playerStatMap["shotsontarget"]?.toIntOrNull() ?: 0,
                    saves = playerStatMap["saves"]?.toIntOrNull() ?: 0,
                    rating = playerStatMap["rating"].orEmpty()
                )
                if (player.name.isNotBlank()) {
                    if (player.isStarter) starters.add(player) else subs.add(player)
                }
            }
            if (starters.isNotEmpty() || subs.isNotEmpty()) {
                result.add(
                    MatchLineupTeam(
                        teamId = teamId,
                        teamName = teamName,
                        teamLogoUrl = teamLogo,
                        formation = formation,
                        starters = starters.sortedBy { if (it.formationPlace > 0) it.formationPlace else 99 },
                        substitutes = subs
                    )
                )
            }
        }
        return result
    }

    private fun extractAthletePhoto(athleteObj: JSONObject?, athleteId: String): String {
        val explicitHref = athleteObj?.optJSONObject("headshot")?.optString("href").orEmpty()
        val safeExplicit = AppSecurityGuard.sanitizeHttpsUrl(explicitHref).orEmpty()
        if (safeExplicit.isNotEmpty()) return safeExplicit
        val fallback = buildPlayerHeadshotFallback(athleteId)
        return AppSecurityGuard.sanitizeHttpsUrl(fallback).orEmpty()
    }

    private fun parseHeadToHead(root: JSONObject): List<HeadToHeadGame> {
        val h2hArr = root.optJSONArray("headToHeadGames") ?: return emptyList()
        val items = mutableListOf<HeadToHeadGame>()
        for (i in 0 until h2hArr.length()) {
            val group = h2hArr.optJSONObject(i) ?: continue
            val events = group.optJSONArray("events") ?: continue
            for (e in 0 until events.length()) {
                val ev = events.optJSONObject(e) ?: continue
                val dateIso = ev.optString("gameDate", ev.optString("date", ""))
                val score = ev.optString("score", "")
                val homeName = ev.optString("homeTeamName", ev.optString("opponentName", ""))
                val awayName = ev.optString("awayTeamName", "")
                val leagueName = ev.optString("leagueName", "")
                val epoch = parseIsoEpoch(dateIso)
                val dateLabel = if (epoch > 0L) {
                    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(epoch)
                } else {
                    dateIso.take(10)
                }
                if (score.isNotBlank() || homeName.isNotBlank()) {
                    items.add(
                        HeadToHeadGame(
                            dateLabel = dateLabel,
                            homeName = homeName,
                            awayName = awayName,
                            scoreLabel = score,
                            competition = leagueName
                        )
                    )
                }
            }
        }
        return items.take(10)
    }

    internal fun parseStandingsJson(jsonStr: String, leagueSlug: String): Pair<String, List<FootballStandingRow>> {
        val root = JSONObject(jsonStr)
        val leagueTitle = root.optString("name")
            .ifBlank { curatedLeagues.firstOrNull { it.slug == leagueSlug }?.name ?: leagueSlug }
        val children = root.optJSONArray("children")
        val standingsContainer = if (children != null && children.length() > 0) {
            children.optJSONObject(0)?.optJSONObject("standings")
        } else {
            root.optJSONObject("standings")
        }
        val entries = standingsContainer?.optJSONArray("entries") ?: return leagueTitle to emptyList()
        val rows = mutableListOf<FootballStandingRow>()

        for (i in 0 until entries.length()) {
            val entry = entries.optJSONObject(i) ?: continue
            val teamObj = entry.optJSONObject("team") ?: continue
            val logoUrl = teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                .let { AppSecurityGuard.sanitizeHttpsUrl(it).orEmpty() }
            val note = entry.optJSONObject("note")?.optString("description").orEmpty()
            val statsArr = entry.optJSONArray("stats") ?: JSONArray()

            val statsByKey = mutableMapOf<String, Int>()
            for (s in 0 until statsArr.length()) {
                val st = statsArr.optJSONObject(s) ?: continue
                val key = st.optString("name").lowercase()
                val abbr = st.optString("abbreviation").lowercase()
                val valueInt = st.optDouble("value", Double.NaN).let {
                    if (it.isNaN()) st.optString("displayValue").toIntOrNull() ?: 0 else it.toInt()
                }
                if (key.isNotBlank()) statsByKey[key] = valueInt
                if (abbr.isNotBlank()) statsByKey[abbr] = valueInt
            }

            rows.add(
                FootballStandingRow(
                    rank = statsByKey["rank"] ?: (i + 1),
                    teamId = teamObj.optString("id"),
                    teamName = teamObj.optString("displayName").ifBlank { teamObj.optString("name", "Club") },
                    teamShortName = teamObj.optString("shortDisplayName").ifBlank { teamObj.optString("abbreviation") },
                    teamLogoUrl = logoUrl,
                    played = statsByKey["gamesplayed"] ?: statsByKey["gp"] ?: 0,
                    won = statsByKey["wins"] ?: statsByKey["w"] ?: 0,
                    drawn = statsByKey["ties"] ?: statsByKey["d"] ?: 0,
                    lost = statsByKey["losses"] ?: statsByKey["l"] ?: 0,
                    goalsFor = statsByKey["pointsfor"] ?: statsByKey["gf"] ?: 0,
                    goalsAgainst = statsByKey["pointsagainst"] ?: statsByKey["ga"] ?: 0,
                    goalDifference = statsByKey["pointdifferential"] ?: statsByKey["gd"] ?: 0,
                    points = statsByKey["points"] ?: statsByKey["p"] ?: statsByKey["pts"] ?: 0,
                    qualificationNote = note
                )
            )
        }
        return leagueTitle to rows.sortedBy { it.rank }
    }

    internal fun parseNewsJson(jsonStr: String): List<FootballNewsItem> {
        val root = JSONObject(jsonStr)
        val articles = root.optJSONArray("articles") ?: return emptyList()
        val list = mutableListOf<FootballNewsItem>()

        for (i in 0 until articles.length()) {
            val art = articles.optJSONObject(i) ?: continue
            val headline = art.optString("headline").trim()
            if (headline.isEmpty()) continue
            val description = art.optString("description").trim()
            val images = art.optJSONArray("images")
            val rawImg = images?.optJSONObject(0)?.optString("url").orEmpty()
            val safeImg = AppSecurityGuard.sanitizeHttpsUrl(rawImg).orEmpty()
            val webUrl = art.optJSONObject("links")?.optJSONObject("web")?.optString("href").orEmpty()
            val safeArticleUrl = AppSecurityGuard.sanitizeHttpsUrl(webUrl).orEmpty()
            val publishedIso = art.optString("published", "")
            val epoch = parseIsoEpoch(publishedIso)
            val publishedLabel = if (epoch > 0L) {
                SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()).format(epoch)
            } else {
                ""
            }
            val byline = art.optString("byline").ifBlank { "ESPN Football" }

            list.add(
                FootballNewsItem(
                    id = art.optString("dataSourceIdentifier", "news_$i"),
                    headline = headline,
                    description = description,
                    imageUrl = safeImg,
                    articleUrl = safeArticleUrl,
                    publishedLabel = publishedLabel,
                    sourceLabel = byline
                )
            )
        }
        return list
    }

    internal fun parseTeamsDirectoryJson(
        jsonStr: String,
        leagueSlug: String,
        isNational: Boolean
    ): List<FootballTeamDirectoryItem> {
        val root = JSONObject(jsonStr)
        val sportLeague = root.optJSONArray("sports")
            ?.optJSONObject(0)
            ?.optJSONArray("leagues")
            ?.optJSONObject(0)
        val leagueName = sportLeague?.optString("name")?.takeIf { it.isNotBlank() }
            ?: curatedLeagues.firstOrNull { it.slug == leagueSlug }?.name
            ?: leagueSlug
        val teamsArr = sportLeague?.optJSONArray("teams") ?: root.optJSONArray("teams") ?: return emptyList()
        val list = mutableListOf<FootballTeamDirectoryItem>()

        for (i in 0 until teamsArr.length()) {
            val wrapper = teamsArr.optJSONObject(i) ?: continue
            val tObj = wrapper.optJSONObject("team") ?: wrapper
            val id = tObj.optString("id").trim()
            val name = tObj.optString("displayName").ifBlank { tObj.optString("name") }.trim()
            if (id.isEmpty() || name.isEmpty()) continue
            val logo = AppSecurityGuard.sanitizeHttpsUrl(
                tObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                    ?: tObj.optString("logo")
            ).orEmpty()
            list.add(
                FootballTeamDirectoryItem(
                    id = id,
                    name = name,
                    shortName = tObj.optString("shortDisplayName").ifBlank { name },
                    abbreviation = tObj.optString("abbreviation").orEmpty(),
                    logoUrl = logo,
                    leagueSlug = leagueSlug,
                    leagueName = leagueName,
                    isNationalTeam = isNational
                )
            )
        }
        return list
    }

    internal fun parseTeamRosterJson(
        rosterJsonStr: String,
        teamJsonStr: String?,
        leagueSlug: String,
        teamId: String,
        fallbackName: String = "",
        fallbackLogo: String = ""
    ): FootballTeamRoster {
        val rRoot = JSONObject(rosterJsonStr)
        val tRoot = teamJsonStr?.let { runCatching { JSONObject(it) }.getOrNull() }
        val teamObj = tRoot?.optJSONObject("team") ?: rRoot.optJSONObject("team") ?: JSONObject()

        val teamName = teamObj.optString("displayName")
            .ifBlank { teamObj.optString("name") }
            .ifBlank { fallbackName }
            .ifBlank { "Team" }
        val shortName = teamObj.optString("shortDisplayName").ifBlank { teamName }
        val logoUrl = AppSecurityGuard.sanitizeHttpsUrl(
            teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                ?: teamObj.optString("logo")
        ).orEmpty().ifBlank { fallbackLogo }

        val recordSummary = teamObj.optJSONObject("record")
            ?.optJSONArray("items")
            ?.optJSONObject(0)
            ?.optString("summary")
            .orEmpty()
        val standingSummary = teamObj.optString("standingSummary").orEmpty()
        val venueName = teamObj.optJSONObject("franchise")?.optJSONObject("venue")?.optString("fullName")
            .orEmpty()
        val nextMatchLabel = teamObj.optJSONArray("nextEvent")
            ?.optJSONObject(0)
            ?.optString("shortName")
            .orEmpty()

        val players = mutableListOf<SquadPlayerItem>()
        val athletesArr = rRoot.optJSONArray("athletes") ?: JSONArray()
        for (i in 0 until athletesArr.length()) {
            val node = athletesArr.optJSONObject(i) ?: continue
            // ESPN roster sometimes groups by position (`items`) or lists athletes flatly
            val nestedItems = node.optJSONArray("items")
            if (nestedItems != null) {
                val groupTitle = node.optString("position", "")
                for (j in 0 until nestedItems.length()) {
                    val pObj = nestedItems.optJSONObject(j) ?: continue
                    parseSquadPlayer(pObj, groupTitle)?.let { players.add(it) }
                }
            } else {
                parseSquadPlayer(node, "")?.let { players.add(it) }
            }
        }

        val curatedLeague = curatedLeagues.firstOrNull { it.slug == leagueSlug }
        return FootballTeamRoster(
            teamId = teamId,
            teamName = teamName,
            shortName = shortName,
            logoUrl = logoUrl,
            leagueSlug = leagueSlug,
            leagueName = curatedLeague?.name ?: leagueSlug,
            isNationalTeam = curatedLeague?.group == CompetitionGroup.NATIONAL,
            recordSummary = recordSummary,
            standingSummary = standingSummary,
            venueName = venueName,
            nextMatchLabel = nextMatchLabel,
            players = players
        )
    }

    private fun parseSquadPlayer(pObj: JSONObject, groupPos: String): SquadPlayerItem? {
        val id = pObj.optString("id").trim()
        val fullName = pObj.optString("fullName").ifBlank { pObj.optString("displayName") }.trim()
        if (fullName.isEmpty()) return null
        val displayName = pObj.optString("displayName").ifBlank { fullName }
        val posObj = pObj.optJSONObject("position")
        val posAbbr = posObj?.optString("abbreviation").orEmpty()
        val posName = posObj?.optString("displayName").orEmpty().ifBlank { groupPos }
        val posGroup = normalizePositionGroup(posAbbr.ifBlank { posName })
        val ageInt = pObj.optInt("age", 0)
        val height = pObj.optString("displayHeight", "")
        val weight = pObj.optString("displayWeight", "")
        val nationality = pObj.optString("citizenship")
            .ifBlank { pObj.optJSONObject("birthPlace")?.optString("country").orEmpty() }
        val flagUrl = AppSecurityGuard.sanitizeHttpsUrl(
            pObj.optJSONObject("flag")?.optString("href").orEmpty()
        ).orEmpty()
        val headshotUrl = extractAthletePhoto(pObj, id)

        val statsSummary = extractCompactStatsFromJson(pObj.optJSONObject("statistics"))
        return SquadPlayerItem(
            athleteId = id,
            fullName = fullName,
            displayName = displayName,
            jersey = pObj.optString("jersey", ""),
            positionGroup = posGroup,
            positionAbbr = posAbbr.ifBlank { posGroup.take(3).uppercase() },
            headshotUrl = headshotUrl,
            age = if (ageInt > 0) "$ageInt" else "",
            height = height,
            weight = weight,
            nationality = nationality,
            flagUrl = flagUrl,
            statsSummary = statsSummary
        )
    }

    private fun normalizePositionGroup(raw: String): String {
        val upper = raw.uppercase()
        return when {
            upper.startsWith("G") || "GOAL" in upper -> "গোলকিপার (GK)"
            upper.contains("D") || "BACK" in upper || "DEF" in upper -> "ডিফেন্ডার (DEF)"
            upper.contains("M") || "MID" in upper -> "মিডফিল্ডার (MID)"
            upper.contains("F") || "ST" in upper || "W" in upper || "FORW" in upper -> "ফরোয়ার্ড (FWD)"
            else -> "অন্যান্য"
        }
    }

    private fun extractCompactStatsFromJson(statsObj: JSONObject?): String {
        val categories = statsObj?.optJSONObject("splits")?.optJSONArray("categories") ?: return ""
        val parts = mutableListOf<String>()
        for (c in 0 until categories.length()) {
            val stats = categories.optJSONObject(c)?.optJSONArray("stats") ?: continue
            for (s in 0 until stats.length()) {
                val st = stats.optJSONObject(s) ?: continue
                val key = st.optString("name").lowercase()
                val disp = st.optString("displayValue", "")
                if (disp.isBlank()) continue
                when (key) {
                    "appearances" -> parts.add("ম্যাচ $disp")
                    "totalgoals" -> parts.add("গোল $disp")
                    "goalassists" -> parts.add("অ্যাসিস্ট $disp")
                }
            }
        }
        return parts.distinct().take(3).joinToString(" • ")
    }

    internal fun parsePlayerDetailJson(
        commonJsonStr: String?,
        overviewJsonStr: String?,
        athleteId: String,
        leagueSlug: String,
        seedName: String,
        seedPhoto: String,
        seedPosition: String,
        seedJersey: String,
        seedTeamName: String,
        seedTeamLogo: String,
        seedMatchStats: List<PlayerStatBox>
    ): FootballPlayerDetail {
        val cRoot = commonJsonStr?.let { runCatching { JSONObject(it) }.getOrNull() }
        val oRoot = overviewJsonStr?.let { runCatching { JSONObject(it) }.getOrNull() }
        val ath = cRoot?.optJSONObject("athlete") ?: cRoot ?: JSONObject()

        val fullName = ath.optString("fullName").ifBlank { ath.optString("displayName") }.ifBlank { seedName }
        val displayName = ath.optString("displayName").ifBlank { fullName }
        val jersey = ath.optString("jersey").ifBlank { seedJersey }
        val pos = ath.optJSONObject("position")?.optString("displayName")
            ?.ifBlank { ath.optJSONObject("position")?.optString("abbreviation") }
            ?.ifBlank { seedPosition }
            ?: seedPosition
        val headshotUrl = extractAthletePhoto(ath, athleteId).ifBlank { seedPhoto }

        val teamObj = ath.optJSONObject("team")
        val teamId = teamObj?.optString("id").orEmpty()
        val teamName = teamObj?.optString("displayName")?.ifBlank { teamObj.optString("name") }
            ?.ifBlank { seedTeamName }
            ?: seedTeamName
        val teamLogoUrl = AppSecurityGuard.sanitizeHttpsUrl(
            (teamObj?.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                ?: teamObj?.optString("logo")).orEmpty()
        ).orEmpty().ifBlank { seedTeamLogo }

        val citizenship = ath.optString("citizenship").ifBlank {
            ath.optJSONObject("birthPlace")?.optString("country").orEmpty()
        }
        val flagUrl = AppSecurityGuard.sanitizeHttpsUrl(
            ath.optJSONObject("flag")?.optString("href").orEmpty()
        ).orEmpty()

        val ageInt = ath.optInt("age", 0)
        val age = if (ageInt > 0) "$ageInt বছর" else ""
        val dobRaw = ath.optString("dateOfBirth", "")
        val dob = if (dobRaw.length >= 10) dobRaw.take(10) else ""
        val bp = ath.optJSONObject("birthPlace")
        val birthplace = listOfNotNull(
            bp?.optString("city")?.takeIf { it.isNotBlank() },
            bp?.optString("country")?.takeIf { it.isNotBlank() }
        ).joinToString(", ")
        val height = ath.optString("displayHeight", "")
        val weight = ath.optString("displayWeight", "")

        val bioBoxes = buildList {
            if (citizenship.isNotBlank()) add(PlayerStatBox("দেশ / ন্যাশনাল", citizenship))
            if (age.isNotBlank()) add(PlayerStatBox("বয়স", age))
            if (dob.isNotBlank()) add(PlayerStatBox("জন্ম তারিখ", dob))
            if (birthplace.isNotBlank()) add(PlayerStatBox("জন্মস্থান", birthplace))
            if (height.isNotBlank()) add(PlayerStatBox("উচ্চতা", height))
            if (weight.isNotBlank()) add(PlayerStatBox("ওজন", weight))
            if (pos.isNotBlank()) add(PlayerStatBox("পজিশন", pos))
            if (jersey.isNotBlank()) add(PlayerStatBox("জার্সি নম্বর", "#$jersey"))
        }

        // Parse season statistics from overview or athlete stats
        val seasonBoxes = mutableListOf<PlayerStatBox>()
        var seasonLabel = ""
        val ovStats = oRoot?.optJSONObject("statistics") ?: ath.optJSONObject("statistics")
        if (ovStats != null) {
            seasonLabel = ovStats.optString("displayName", "চলতি মৌসুম")
            val names = ovStats.optJSONArray("names")
            val labels = ovStats.optJSONArray("displayNames") ?: ovStats.optJSONArray("labels")
            val splits = ovStats.optJSONArray("splits")
            val vals = splits?.optJSONObject(0)?.optJSONArray("stats")
            if (names != null && vals != null) {
                val statMapping = mapOf(
                    "appearances" to "ম্যাচ খেলেছেন",
                    "subins" to "বদলি হিসেবে",
                    "goals" to "গোল",
                    "totalgoals" to "গোল",
                    "goalassists" to "অ্যাসিস্ট",
                    "assists" to "অ্যাসিস্ট",
                    "totalshots" to "মোট শট",
                    "shotsontarget" to "অন টার্গেট",
                    "yellowcards" to "হলুদ কার্ড",
                    "redcards" to "লাল কার্ড",
                    "foulscommitted" to "ফাউল",
                    "saves" to "সেভ (GK)",
                    "goalsconceded" to "হজম করা গোল"
                )
                for (i in 0 until minOf(names.length(), vals.length())) {
                    val key = names.optString(i).lowercase()
                    val v = vals.optString(i)
                    if (v.isBlank()) continue
                    val bnLabel = statMapping[key] ?: labels?.optString(i)?.takeIf { it.isNotBlank() } ?: continue
                    seasonBoxes.add(PlayerStatBox(bnLabel, v))
                }
            }
        }

        return FootballPlayerDetail(
            athleteId = athleteId,
            leagueSlug = leagueSlug,
            fullName = fullName,
            displayName = displayName,
            jersey = jersey,
            position = pos,
            headshotUrl = headshotUrl,
            teamId = teamId,
            teamName = teamName,
            teamLogoUrl = teamLogoUrl,
            citizenship = citizenship,
            flagUrl = flagUrl,
            age = age,
            dateOfBirth = dob,
            birthplace = birthplace,
            height = height,
            weight = weight,
            seasonLabel = seasonLabel,
            bioItems = bioBoxes,
            seasonStats = seasonBoxes.distinctBy { it.label }.take(10),
            matchStats = seedMatchStats
        )
    }

    private fun parseIsoEpoch(iso: String): Long {
        if (iso.isBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(iso)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return 0L
    }

    private fun formatLocalKickoff(epochMs: Long): String {
        if (epochMs <= 0L) return ""
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(epochMs)
    }
}
